// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.language

import android.app.LocaleManager
import android.content.Context
import android.os.LocaleList
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.languageDataStore by preferencesDataStore(name = "language_settings")

class LanguageRepository internal constructor(context: Context) {
    private val applicationContext = context.applicationContext
    private val localeManager = requireNotNull(
        applicationContext.getSystemService(LocaleManager::class.java),
    ) { "The per-app locale service is unavailable" }

    val language: Flow<AppLanguage> = applicationContext.languageDataStore.data.map { preferences ->
        AppLanguage.fromStored(preferences[LANGUAGE_PREFERENCE])
    }

    suspend fun setLanguage(language: AppLanguage) {
        applicationContext.languageDataStore.edit { preferences ->
            preferences[LANGUAGE_PREFERENCE] = language.storedValue
        }
        val locales = language.localeTag?.let(LocaleList::forLanguageTags)
            ?: LocaleList.getEmptyLocaleList()
        localeManager.setApplicationLocales(locales)
    }

    companion object {
        private val LANGUAGE_PREFERENCE = stringPreferencesKey("language")
    }
}
