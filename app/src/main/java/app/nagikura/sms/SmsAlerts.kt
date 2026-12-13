// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.sms

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.ContextCompat
import app.nagikura.MainActivity
import app.nagikura.NagikuraApplication
import app.nagikura.R
import app.nagikura.data.local.AccountEntity
import app.nagikura.data.local.FinanceDao
import app.nagikura.data.local.SmsDraftEntity
import app.nagikura.finance.Money
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

internal object SmsAlerts {
    const val REVIEW_DRAFT = "review_sms_draft"
    const val CHANNEL_ID = "bank_sms_drafts"
    private const val NOTIFICATION_ID = 1
    private const val TAG_PREFIX = "bank-sms-"
    private const val PENDING_FLAGS = PendingIntent.FLAG_IMMUTABLE or
        PendingIntent.FLAG_UPDATE_CURRENT

    fun cancel(context: Context, id: Long) {
        context.getSystemService(NotificationManager::class.java)
            .cancel(tag(id), NOTIFICATION_ID)
    }

    fun cancelAll(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.activeNotifications.filter { it.tag?.startsWith(TAG_PREFIX) == true }
            .forEach { manager.cancel(it.tag, it.id) }
    }

    internal suspend fun quickAccount(
        dao: FinanceDao,
        draft: SmsDraftEntity,
        lockEnabled: Boolean,
    ): AccountEntity? {
        if (lockEnabled || draft.duplicate ||
            !SmsParsers.isRecognizedSender(draft.sender, draft.bank) ||
            dao.hasSmsMatch(draft.type, draft.currency, draft.amountMinor, draft.dateEpochDay)
        ) return null
        return dao.quickAddAccounts(draft.currency).singleOrNull()
    }

    suspend fun show(context: Context, dao: FinanceDao, draft: SmsDraftEntity, locked: Boolean) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return
        val manager = context.getSystemService(NotificationManager::class.java)
        if (!manager.areNotificationsEnabled()) return
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.sms_alert_channel),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply { lockscreenVisibility = Notification.VISIBILITY_SECRET },
        )
        manager.notify(tag(draft.id), NOTIFICATION_ID,
            build(context, draft, quickAccount(dao, draft, locked)))
    }

    internal fun build(
        context: Context,
        draft: SmsDraftEntity,
        account: AccountEntity?,
    ): Notification {
        val reviewIntent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .setData(Uri.fromParts("nagikura-sms-review", draft.id.toString(), null))
            .putExtra(REVIEW_DRAFT, draft.id)
        val review = PendingIntent.getActivity(context, 0, reviewIntent, PENDING_FLAGS)
        val notification = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.more_message)
            .setContentTitle(context.getString(R.string.sms_alert_title))
            .setContentText(context.getString(R.string.sms_alert_review_hint))
            .setVisibility(Notification.VISIBILITY_SECRET)
            .setAutoCancel(true)
            .setContentIntent(review)
            .addAction(Notification.Action.Builder(
                null, context.getString(R.string.sms_review), review,
            ).build())
        if (account != null) {
            val direction = context.getString(
                if (draft.type == "INCOME") R.string.income else R.string.expense,
            )
            val detail = context.getString(
                R.string.sms_alert_amount, direction,
                Money.minorToPlain(draft.amountMinor, draft.currency), draft.currency,
            )
            notification.setContentText(detail)
            val addIntent = Intent(context, SmsQuickAddReceiver::class.java)
                .setData(Uri.fromParts("nagikura-sms-add", draft.id.toString(), null))
                .putExtra("draft", draft.id)
                .putExtra("account", account.id)
                .putExtra("fingerprint", draft.fingerprint)
            val add = PendingIntent.getBroadcast(context, 0, addIntent, PENDING_FLAGS)
            notification.addAction(Notification.Action.Builder(
                null, context.getString(R.string.sms_quick_add), add,
            ).setAuthenticationRequired(true).build())
        }
        return notification.build()
    }

    private fun tag(id: Long) = "$TAG_PREFIX$id"
}

/** Non-exported; only the explicit, immutable notification action can invoke it. */
class SmsQuickAddReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra("draft", -1)
        val accountId = intent.getLongExtra("account", -1)
        val fingerprint = intent.getStringExtra("fingerprint") ?: return
        if (id <= 0 || accountId <= 0) return
        val pending = goAsync()
        val app = context.applicationContext as NagikuraApplication
        Thread {
            try {
                runBlocking {
                    val settings = app.container.settingsRepository.settings.first()
                    if (!settings.smsReceiveEnabled || !settings.smsAlertsEnabled ||
                        ContextCompat.checkSelfPermission(app, Manifest.permission.RECEIVE_SMS) !=
                        PackageManager.PERMISSION_GRANTED
                    ) {
                        SmsAlerts.cancel(app, id)
                        return@runBlocking
                    }
                    val dao = app.container.financeDao
                    val draft = dao.smsDraft(id)
                    if (draft == null || draft.fingerprint != fingerprint) {
                        SmsAlerts.cancel(app, id)
                        return@runBlocking
                    }
                    val account = SmsAlerts.quickAccount(dao, draft, settings.lockEnabled)
                    if (account?.id == accountId && dao.saveSmsDraft(
                            id, accountId, null, draft.amountMinor, draft.dateEpochDay,
                            quickAdd = true, expectedFingerprint = fingerprint,
                        )
                    ) {
                        SmsAlerts.cancel(app, id)
                    } else {
                        SmsAlerts.show(app, dao, draft, settings.lockEnabled)
                    }
                }
            } catch (_: Exception) {
                // Keep the review draft intact if quick add cannot finish.
            } finally {
                pending.finish()
            }
        }.start()
    }
}
