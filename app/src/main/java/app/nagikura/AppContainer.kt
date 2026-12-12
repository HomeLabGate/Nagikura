// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura

import android.content.Context
import app.nagikura.data.local.FinanceDao
import app.nagikura.data.local.NagikuraDatabase
import app.nagikura.date.CalendarRepository
import app.nagikura.language.LanguageRepository
import app.nagikura.settings.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AppContainer(context: Context) {
    val languageRepository: LanguageRepository = LanguageRepository(context)
    val calendarRepository: CalendarRepository = CalendarRepository(context)
    val settingsRepository: SettingsRepository = SettingsRepository(context)

    private val appContext = context.applicationContext
    private val databaseLock = Any()
    @Volatile
    private var database: NagikuraDatabase? = null

    private val _financeDao = MutableStateFlow<FinanceDao?>(null)

    /** Emits once the encrypted database is open; opening happens off the main thread. */
    val financeDaoFlow: StateFlow<FinanceDao?> = _financeDao

    init {
        Thread {
            _financeDao.value = financeDao
        }.start()
    }

    val financeDao: FinanceDao
        get() = synchronized(databaseLock) {
            val db = database ?: NagikuraDatabase.create(appContext).also { database = it }
            db.financeDao()
        }
}
