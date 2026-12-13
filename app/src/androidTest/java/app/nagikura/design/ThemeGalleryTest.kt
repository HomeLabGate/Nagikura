// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.design

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import app.nagikura.settings.Appearance
import app.nagikura.ui.MorePageLayout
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
                MorePageLayout(
                    listState = rememberLazyListState(),
                    expanded = listOf("themes"),
                    onToggle = {},
                    palettes = NkPalettes.all,
                    themeRow = { palette ->
                        ThemePreviewCard(
                            palette = palette,
                            dark = true,
                            selected = palette.id == selected.value,
                            onClick = { selected.value = palette.id },
                        )
                    },
                    sectionBody = {},
                )
            }
        }
        composeRule.onNodeWithTag("more_overview")
            .performScrollToNode(hasTestTag("theme_obsidian-wealth"))
        composeRule.onNodeWithTag("theme_obsidian-wealth").performClick()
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
