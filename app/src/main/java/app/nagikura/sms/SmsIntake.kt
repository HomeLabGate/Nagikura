// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.sms

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Telephony
import androidx.core.content.ContextCompat
import app.nagikura.AppContainer
import app.nagikura.NagikuraApplication
import app.nagikura.data.local.FinanceDao
import app.nagikura.data.local.SmsDraftEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/** Returns an encrypted queue draft only when it was newly inserted. */
internal suspend fun insertDraft(
    dao: FinanceDao,
    sender: String,
    body: String,
    receivedAtMillis: Long,
    sentAtMillis: Long = receivedAtMillis,
): SmsDraftEntity? {
    val parsed = SmsParsers.parse(sender, body, receivedAtMillis) ?: return null
    val day = parsed.date.toEpochDay()
    val fingerprint = SmsParsers.fingerprint(sender, parsed, sentAtMillis)
    if (dao.hasSmsDraft(receivedAtMillis, SmsParsers.fingerprint(sender, parsed))) {
        return null
    }
    val draft = SmsDraftEntity(
        sender = sender,
        bank = parsed.bank,
        type = parsed.type,
        amountMinor = parsed.amountMinor,
        currency = parsed.currency,
        accountHint = parsed.accountHint,
        balanceMinor = parsed.balanceMinor,
        dateEpochDay = day,
        receivedAtMillis = receivedAtMillis,
        fingerprint = fingerprint,
        duplicate = dao.hasSmsMatch(parsed.type, parsed.currency, parsed.amountMinor, day),
    )
    val id = dao.insertSmsDraft(draft)
    return if (id > 0) draft.copy(id = id) else null
}

/**
 * Catches new bank SMS into the review queue. Only known bank senders are parsed,
 * and only while the setting is on. Drafts only; never a transaction.
 */
class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_SMS) !=
            PackageManager.PERMISSION_GRANTED
        ) return
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        val pending = goAsync()
        val appContext = context.applicationContext
        Thread {
            try {
                val container = (appContext as NagikuraApplication).container
                runBlocking {
                    val settings = container.settingsRepository.settings.first()
                    if (!settings.smsReceiveEnabled) return@runBlocking
                    messages.groupBy { it.originatingAddress ?: "" }
                        .forEach { (sender, parts) ->
                            val body = parts.joinToString("") { it.messageBody ?: "" }
                            val draft = insertDraft(
                                container.financeDao, sender, body, parts.first().timestampMillis,
                            )
                            if (draft != null && settings.smsAlertsEnabled) {
                                SmsAlerts.show(
                                    appContext, container.financeDao, draft, settings.lockEnabled,
                                )
                            }
                        }
                }
            } catch (_: Exception) {
                // No message, parser data, or financial information is logged.
            } finally {
                pending.finish()
            }
        }.start()
    }
}

data class ImportResult(val imported: Int, val skippedDuplicates: Int, val scanned: Int)

/** One-time import of old bank SMS. Safe to re-run: fingerprints skip duplicates. */
object SmsImport {
    suspend fun import(
        context: Context,
        container: AppContainer,
        fromMillis: Long,
        toMillis: Long,
        onProgress: (Int) -> Unit = {},
    ): ImportResult {
        val dao = container.financeDao
        var imported = 0
        var skipped = 0
        var scanned = 0
        val cursor = context.contentResolver.query(
            Telephony.Sms.Inbox.CONTENT_URI,
            arrayOf(Telephony.Sms.ADDRESS, Telephony.Sms.BODY, Telephony.Sms.DATE,
                Telephony.Sms.DATE_SENT),
            "${Telephony.Sms.DATE} BETWEEN ? AND ?",
            arrayOf(fromMillis.toString(), toMillis.toString()),
            "${Telephony.Sms.DATE} ASC",
        )
        cursor?.use {
            val addressIndex = it.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
            val bodyIndex = it.getColumnIndexOrThrow(Telephony.Sms.BODY)
            val dateIndex = it.getColumnIndexOrThrow(Telephony.Sms.DATE)
            val sentIndex = it.getColumnIndexOrThrow(Telephony.Sms.DATE_SENT)
            while (it.moveToNext()) {
                scanned++
                if (scanned % 50 == 0) onProgress(scanned)
                val sender = it.getString(addressIndex) ?: continue
                val body = it.getString(bodyIndex) ?: continue
                val date = it.getLong(dateIndex)
                val sent = it.getLong(sentIndex).takeIf { value -> value > 0 } ?: date
                if (insertDraft(dao, sender, body, date, sent) != null) {
                    imported++
                } else if (SmsParsers.parse(sender, body, date) != null) {
                    skipped++
                }
            }
        }
        onProgress(scanned)
        return ImportResult(imported, skipped, scanned)
    }
}
