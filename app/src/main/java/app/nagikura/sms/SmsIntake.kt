// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import app.nagikura.NagikuraApplication
import app.nagikura.data.local.SmsDraftEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/** Turns a parsed SMS into a review-queue draft. Returns true when inserted. */
suspend fun insertDraft(
    container: app.nagikura.AppContainer,
    sender: String,
    body: String,
    receivedAtMillis: Long,
): Boolean {
    val parsed = SmsParsers.parse(sender, body, receivedAtMillis) ?: return false
    val existing = container.financeDao.allTransactions().map {
        Triple(it.type, it.amountMinor, it.dateEpochDay)
    }
    val draft = SmsDraftEntity(
        sender = sender,
        bank = parsed.bank,
        type = parsed.type,
        amountMinor = parsed.amountMinor,
        currency = parsed.currency,
        accountHint = parsed.accountHint,
        balanceMinor = parsed.balanceMinor,
        dateEpochDay = parsed.date.toEpochDay(),
        receivedAtMillis = receivedAtMillis,
        fingerprint = SmsParsers.fingerprint(sender, parsed),
        duplicate = SmsParsers.looksDuplicate(parsed, existing),
    )
    return container.financeDao.insertSmsDraft(draft) != -1L
}

/**
 * Catches new bank SMS into the review queue. Only known bank senders are parsed,
 * and only while the setting is on. Drafts only; never a transaction.
 */
class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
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
                            if (SmsParsers.isKnownBankSender(sender, body)) {
                                insertDraft(
                                    container,
                                    sender,
                                    body,
                                    parts.first().timestampMillis,
                                )
                            }
                        }
                }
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
        container: app.nagikura.AppContainer,
        fromMillis: Long,
        toMillis: Long,
        onProgress: (Int) -> Unit = {},
    ): ImportResult {
        var imported = 0
        var skipped = 0
        var scanned = 0
        val cursor = context.contentResolver.query(
            Telephony.Sms.Inbox.CONTENT_URI,
            arrayOf(Telephony.Sms.ADDRESS, Telephony.Sms.BODY, Telephony.Sms.DATE),
            "${Telephony.Sms.DATE} BETWEEN ? AND ?",
            arrayOf(fromMillis.toString(), toMillis.toString()),
            "${Telephony.Sms.DATE} ASC",
        )
        cursor?.use {
            val addressIndex = it.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
            val bodyIndex = it.getColumnIndexOrThrow(Telephony.Sms.BODY)
            val dateIndex = it.getColumnIndexOrThrow(Telephony.Sms.DATE)
            while (it.moveToNext()) {
                scanned++
                if (scanned % 50 == 0) onProgress(scanned)
                val sender = it.getString(addressIndex) ?: continue
                val body = it.getString(bodyIndex) ?: continue
                val date = it.getLong(dateIndex)
                if (!SmsParsers.isKnownBankSender(sender, body)) continue
                if (insertDraft(container, sender, body, date)) {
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
