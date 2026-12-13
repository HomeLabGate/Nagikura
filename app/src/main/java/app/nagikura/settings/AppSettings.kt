// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class Appearance(val storedValue: String) {
    LIGHT("light"),
    OLED_DARK("oled_dark"),
    SYSTEM("system"),
    ;

    /** Whether the OLED dark tokens apply, given the device night mode. */
    fun isDark(systemDark: Boolean): Boolean = when (this) {
        LIGHT -> false
        OLED_DARK -> true
        SYSTEM -> systemDark
    }

    companion object {
        fun fromStored(value: String?): Appearance =
            entries.firstOrNull { it.storedValue == value } ?: OLED_DARK
    }
}

/** Non-financial preferences. Financial data lives only in the encrypted database. */
data class AppSettings(
    val themeId: String = "emerald-capital",
    val appearance: Appearance = Appearance.OLED_DARK,
    val reducedTransparency: Boolean = false,
    val smsReceiveEnabled: Boolean = false,
    val smsAlertsEnabled: Boolean = false,
    val tourSeen: Boolean = false,
    val reminderDaysBefore: Int = 1,
    val lockEnabled: Boolean = false,
    val lockDelayMinutes: Int = 0,
    val pinSalt: String = "",
    val pinHash: String = "",
)

private val Context.settingsDataStore by preferencesDataStore(name = "app_settings")

class SettingsRepository internal constructor(context: Context) {
    private val applicationContext = context.applicationContext

    val settings: Flow<AppSettings> = applicationContext.settingsDataStore.data.map { prefs ->
        AppSettings(
            themeId = prefs[THEME] ?: "emerald-capital",
            appearance = Appearance.fromStored(prefs[APPEARANCE]),
            reducedTransparency = prefs[REDUCED_TRANSPARENCY] ?: false,
            smsReceiveEnabled = prefs[SMS_RECEIVE] ?: false,
            smsAlertsEnabled = prefs[SMS_ALERTS] ?: false,
            tourSeen = prefs[TOUR_SEEN] ?: false,
            reminderDaysBefore = prefs[REMINDER_DAYS] ?: 1,
            lockEnabled = prefs[LOCK_ENABLED] ?: false,
            lockDelayMinutes = prefs[LOCK_DELAY] ?: 0,
            pinSalt = prefs[PIN_SALT] ?: "",
            pinHash = prefs[PIN_HASH] ?: "",
        )
    }

    suspend fun update(transform: (AppSettings) -> AppSettings) {
        applicationContext.settingsDataStore.edit { prefs ->
            val current = AppSettings(
                themeId = prefs[THEME] ?: "emerald-capital",
                appearance = Appearance.fromStored(prefs[APPEARANCE]),
                reducedTransparency = prefs[REDUCED_TRANSPARENCY] ?: false,
                smsReceiveEnabled = prefs[SMS_RECEIVE] ?: false,
                smsAlertsEnabled = prefs[SMS_ALERTS] ?: false,
                tourSeen = prefs[TOUR_SEEN] ?: false,
                reminderDaysBefore = prefs[REMINDER_DAYS] ?: 1,
                lockEnabled = prefs[LOCK_ENABLED] ?: false,
                lockDelayMinutes = prefs[LOCK_DELAY] ?: 0,
                pinSalt = prefs[PIN_SALT] ?: "",
                pinHash = prefs[PIN_HASH] ?: "",
            )
            val next = transform(current)
            prefs[THEME] = next.themeId
            prefs[APPEARANCE] = next.appearance.storedValue
            prefs[REDUCED_TRANSPARENCY] = next.reducedTransparency
            prefs[SMS_RECEIVE] = next.smsReceiveEnabled
            prefs[SMS_ALERTS] = next.smsAlertsEnabled
            prefs[TOUR_SEEN] = next.tourSeen
            prefs[REMINDER_DAYS] = next.reminderDaysBefore
            prefs[LOCK_ENABLED] = next.lockEnabled
            prefs[LOCK_DELAY] = next.lockDelayMinutes
            prefs[PIN_SALT] = next.pinSalt
            prefs[PIN_HASH] = next.pinHash
        }
    }

    companion object {
        private val THEME = stringPreferencesKey("theme_id")
        private val APPEARANCE = stringPreferencesKey("appearance")
        private val REDUCED_TRANSPARENCY = booleanPreferencesKey("reduced_transparency")
        private val SMS_ALERTS = booleanPreferencesKey("sms_alerts_enabled")
        private val TOUR_SEEN = booleanPreferencesKey("tour_seen_v030")
        private val SMS_RECEIVE = booleanPreferencesKey("sms_receive_enabled")
        private val REMINDER_DAYS = intPreferencesKey("reminder_days_before")
        private val LOCK_ENABLED = booleanPreferencesKey("lock_enabled")
        private val LOCK_DELAY = intPreferencesKey("lock_delay_minutes")
        private val PIN_SALT = stringPreferencesKey("pin_salt")
        private val PIN_HASH = stringPreferencesKey("pin_hash")
    }
}
