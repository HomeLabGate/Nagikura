// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import app.nagikura.date.AppCalendar
import app.nagikura.date.CalendarViewModel
import app.nagikura.date.CalendarViewModelFactory
import app.nagikura.language.AppLanguage
import app.nagikura.language.LanguageScreen
import app.nagikura.language.LanguageViewModel
import app.nagikura.language.LanguageViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as NagikuraApplication).container
        val systemLocales = List(resources.configuration.locales.size()) { index ->
            resources.configuration.locales[index]
        }
        setContent {
            val languageViewModel: LanguageViewModel = viewModel(
                factory = LanguageViewModelFactory(container.languageRepository),
            )
            val calendarViewModel: CalendarViewModel = viewModel(
                factory = CalendarViewModelFactory(
                    container.calendarRepository,
                    languageViewModel.language,
                    systemLocales,
                ),
            )
            val selectedLanguage by languageViewModel.language.collectAsState()
            val selectedCalendar by calendarViewModel.calendar.collectAsState()
            NagikuraApp(
                selectedLanguage = selectedLanguage,
                onLanguageSelected = languageViewModel::selectLanguage,
                selectedCalendar = selectedCalendar,
                onCalendarSelected = calendarViewModel::selectCalendar,
            )
        }
    }
}

@Composable
private fun NagikuraApp(
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    selectedCalendar: AppCalendar,
    onCalendarSelected: (AppCalendar) -> Unit,
) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Color.Black,
            onBackground = Color.White,
            surface = Color.Black,
            onSurface = Color.White,
        ),
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            LanguageScreen(
                selectedLanguage = selectedLanguage,
                onLanguageSelected = onLanguageSelected,
                selectedCalendar = selectedCalendar,
                onCalendarSelected = onCalendarSelected,
            )
        }
    }
}
