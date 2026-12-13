// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.reminders

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import app.nagikura.MainActivity
import app.nagikura.R
import app.nagikura.data.local.RecurringEntity
import app.nagikura.finance.FinanceLogic
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

object ReminderScheduler {
    const val CHANNEL_ID = "bill_reminders"
    private const val EXTRA_NAME = "rule_name"
    private const val EXTRA_DUE = "due_text"

    /** Schedules one alarm per active rule, [daysBefore] days ahead at 09:00. */
    fun scheduleAll(context: Context, rules: List<RecurringEntity>, daysBefore: Int) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val now = System.currentTimeMillis()
        rules.filter { it.active }.forEach { rule ->
            val due = LocalDate.ofEpochDay(rule.nextDueEpochDay)
            val remindDate = FinanceLogic.reminderDate(due, daysBefore)
            val triggerAt = remindDate
                .atTime(LocalTime.of(9, 0))
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
            val intent = Intent(context, ReminderReceiver::class.java).apply {
                putExtra(EXTRA_NAME, rule.name)
                putExtra(EXTRA_DUE, due.toString())
            }
            val pending = PendingIntent.getBroadcast(
                context,
                rule.id.toInt(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            if (triggerAt > now) {
                // Inexact alarms need no special permission and are fine for bills.
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pending,
                )
            } else {
                alarmManager.cancel(pending)
            }
        }
    }

    fun notify(context: Context, name: String, dueText: String) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.reminders_title),
                NotificationManager.IMPORTANCE_DEFAULT,
            ),
        )
        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(context.getString(R.string.reminder_notification_title))
            .setContentText(
                context.getString(R.string.reminder_notification_body, name, dueText),
            )
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        try {
            manager.notify(name.hashCode(), notification)
        } catch (e: SecurityException) {
            // No notification permission: upcoming bills still show in the app.
        }
    }

    fun notifyBudgetWarning(context: Context, categoryName: String) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.reminders_title),
                NotificationManager.IMPORTANCE_DEFAULT,
            ),
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(context.getString(R.string.budget_notification_title))
            .setContentText(
                context.getString(R.string.budget_notification_body, categoryName),
            )
            .setAutoCancel(true)
            .build()
        try {
            manager.notify(categoryName.hashCode() + 1, notification)
        } catch (e: SecurityException) {
            // Optional notification; the in-app warning still shows.
        }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val name = intent.getStringExtra("rule_name") ?: return
        val due = intent.getStringExtra("due_text") ?: ""
        ReminderScheduler.notify(context, name, due)
    }
}

/** Re-arms bill reminders after reboot from the encrypted database. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pending = goAsync()
        val appContext = context.applicationContext
        Thread {
            try {
                val container = (appContext as app.nagikura.NagikuraApplication).container
                kotlinx.coroutines.runBlocking {
                    val rules = container.financeDao.allRecurring()
                    val settings = container.settingsRepository.settings.first()
                    ReminderScheduler.scheduleAll(
                        appContext,
                        rules,
                        settings.reminderDaysBefore,
                    )
                }
            } finally {
                pending.finish()
            }
        }.start()
    }
}
