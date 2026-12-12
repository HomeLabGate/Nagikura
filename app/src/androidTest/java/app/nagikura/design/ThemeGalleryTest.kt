// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.design

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import app.nagikura.settings.Appearance
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ThemeGalleryTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun selectingThemeMarksItInDarkAppearance() {
        val selected = mutableStateOf(NkPalettes.default.id)
        composeRule.setContent {
            NkTheme(NkPalettes.byId(selected.value), Appearance.OLED_DARK) {
                ThemePicker(
                    selectedThemeId = selected.value,
                    dark = true,
                    onSelect = { selected.value = it },
                )
            }
        }
        composeRule.onNodeWithTag("theme_emerald-capital").assertIsDisplayed()
        composeRule.onNodeWithTag("theme_obsidian-wealth").performScrollTo().performClick()
        assertEquals("obsidian-wealth", selected.value)
    }

    @Test
    fun galleryRendersInLightAppearance() {
        composeRule.setContent {
            NkTheme(NkPalettes.default, Appearance.LIGHT) {
                DesignGallery(mode = GlassMode.OPAQUE)
            }
        }
        composeRule.onNodeWithTag("design_gallery").assertIsDisplayed()
        composeRule.onNodeWithTag("glass_dock").assertIsDisplayed()
    }
}
