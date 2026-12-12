// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.language

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import app.nagikura.R
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LanguageScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun languageOptionsMirrorInPersian() {
        val language = mutableStateOf(AppLanguage.ENGLISH)
        composeRule.setContent {
            MaterialTheme {
                LanguageScreen(language.value, onLanguageSelected = { language.value = it })
            }
        }
        val systemLtr = composeRule.onNodeWithTag("language_option_system").getBoundsInRoot()
        val persianLtr = composeRule.onNodeWithTag("language_option_fa").getBoundsInRoot()
        assertTrue(systemLtr.left < persianLtr.left)

        composeRule.onNodeWithTag("language_option_fa").performClick()
        val systemRtl = composeRule.onNodeWithTag("language_option_system").getBoundsInRoot()
        val persianRtl = composeRule.onNodeWithTag("language_option_fa").getBoundsInRoot()
        assertTrue(systemRtl.left > persianRtl.left)
    }

    @Test
    fun persianDigitPreviewIsRendered() {
        composeRule.setContent {
            MaterialTheme {
                LanguageScreen(selectedLanguage = AppLanguage.PERSIAN, onLanguageSelected = {})
            }
        }

        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val expected = context.getString(R.string.language_digit_preview, "۰۱۲۳۴۵۶۷۸۹")
        composeRule.onNodeWithTag("language_digit_preview")
            .assertIsDisplayed()
            .assertTextEquals(expected)
    }
}
