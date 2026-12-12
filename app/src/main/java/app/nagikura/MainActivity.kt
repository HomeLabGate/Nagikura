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
import app.nagikura.language.AppLanguage
import app.nagikura.language.LanguageScreen
import app.nagikura.language.LanguageViewModel
import app.nagikura.language.LanguageViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = (application as NagikuraApplication).container.languageRepository
        setContent {
            val languageViewModel: LanguageViewModel = viewModel(
                factory = LanguageViewModelFactory(repository),
            )
            val selectedLanguage by languageViewModel.language.collectAsState()
            NagikuraApp(
                selectedLanguage = selectedLanguage,
                onLanguageSelected = languageViewModel::selectLanguage,
            )
        }
    }
}

@Composable
private fun NagikuraApp(
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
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
            )
        }
    }
}
