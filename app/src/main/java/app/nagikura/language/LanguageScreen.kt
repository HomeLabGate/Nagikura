// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.language

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.nagikura.R
import app.nagikura.date.AppCalendar
import app.nagikura.date.NagikuraDates
import java.time.LocalDate

@Composable
internal fun LanguageScreen(
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    selectedCalendar: AppCalendar = AppCalendar.GREGORIAN,
    onCalendarSelected: (AppCalendar) -> Unit = {},
) {
    val configuration = LocalConfiguration.current
    val systemLocales = List(configuration.locales.size()) { index ->
        configuration.locales[index]
    }
    val layoutDirection = if (selectedLanguage.usesRtl(systemLocales)) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge,
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.language_setting_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("language_options"),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppLanguage.entries.forEach { language ->
                    FilterChip(
                        selected = language == selectedLanguage,
                        onClick = { onLanguageSelected(language) },
                        label = { Text(text = languageLabel(language)) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("language_option_${language.storedValue}"),
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(
                    R.string.language_digit_preview,
                    selectedLanguage.localizeDigits("0123456789", systemLocales),
                ),
                modifier = Modifier.testTag("language_digit_preview"),
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.calendar_setting_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("calendar_options"),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppCalendar.entries.forEach { calendar ->
                    FilterChip(
                        selected = calendar == selectedCalendar,
                        onClick = { onCalendarSelected(calendar) },
                        label = { Text(text = calendarLabel(calendar)) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("calendar_option_${calendar.storedValue}"),
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(
                    R.string.calendar_date_preview,
                    NagikuraDates.format(
                        LocalDate.now(),
                        selectedCalendar,
                        selectedLanguage,
                        systemLocales,
                    ),
                ),
                modifier = Modifier.testTag("calendar_date_preview"),
            )
        }
    }
}

@Composable
private fun calendarLabel(calendar: AppCalendar): String = stringResource(
    when (calendar) {
        AppCalendar.JALALI -> R.string.calendar_jalali
        AppCalendar.GREGORIAN -> R.string.calendar_gregorian
    },
)

@Composable
private fun languageLabel(language: AppLanguage): String = stringResource(
    when (language) {
        AppLanguage.SYSTEM -> R.string.language_system
        AppLanguage.ENGLISH -> R.string.language_english
        AppLanguage.PERSIAN -> R.string.language_persian
    },
)
