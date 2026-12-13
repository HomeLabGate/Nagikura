// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.date

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.nagikura.language.AppLanguage
import java.util.Locale
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CalendarViewModel(
    private val repository: CalendarRepository,
    language: StateFlow<AppLanguage>,
    systemLocales: List<Locale>,
) : ViewModel() {
    /** The stored choice, or the language-based default until the user chooses. */
    val calendar: StateFlow<AppCalendar> = combine(
        repository.storedCalendar,
        language,
    ) { stored, selectedLanguage ->
        stored ?: AppCalendar.defaultFor(selectedLanguage, systemLocales)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AppCalendar.defaultFor(language.value, systemLocales),
    )

    fun selectCalendar(calendar: AppCalendar) {
        viewModelScope.launch {
            repository.setCalendar(calendar)
        }
    }
}

class CalendarViewModelFactory(
    private val repository: CalendarRepository,
    private val language: StateFlow<AppLanguage>,
    private val systemLocales: List<Locale>,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(CalendarViewModel::class.java)) {
            "Unsupported ViewModel type"
        }
        return CalendarViewModel(repository, language, systemLocales) as T
    }
}
