// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.date

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.calendarDataStore by preferencesDataStore(name = "calendar_settings")

class CalendarRepository internal constructor(context: Context) {
    private val applicationContext = context.applicationContext

    /** The user's choice, or null while the language-based default still applies. */
    val storedCalendar: Flow<AppCalendar?> =
        applicationContext.calendarDataStore.data.map { preferences ->
            AppCalendar.fromStored(preferences[CALENDAR_PREFERENCE])
        }

    suspend fun setCalendar(calendar: AppCalendar) {
        applicationContext.calendarDataStore.edit { preferences ->
            preferences[CALENDAR_PREFERENCE] = calendar.storedValue
        }
    }

    companion object {
        private val CALENDAR_PREFERENCE = stringPreferencesKey("calendar")
    }
}
