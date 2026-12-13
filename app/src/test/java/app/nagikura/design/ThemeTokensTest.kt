// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.design

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeTokensTest {
    @Test
    fun `twenty palettes with complete tokens and black dark backgrounds`() {
        assertEquals(20, NkPalettes.all.size)
        assertEquals(20, NkPalettes.all.map { it.id }.distinct().size)
        NkPalettes.all.forEach { palette ->
            val dark = palette.tokens(dark = true)
            val light = palette.tokens(dark = false)
            assertEquals(Color.Black, dark.background)
            assertTrue(light.background != Color.Black)
        }
        assertEquals("emerald-capital", NkPalettes.default.id)
        assertEquals("#087F5B", NkPalettes.default.light.primary)
        assertEquals("#48D6A0", NkPalettes.default.dark.primary)
    }

    @Test
    fun `semantic colors identical across themes`() {
        val first = NkPalettes.all.first()
        NkPalettes.all.forEach { palette ->
            listOf(true, false).forEach { dark ->
                val tokens = palette.tokens(dark)
                val reference = first.tokens(dark)
                assertEquals(reference.success, tokens.success)
                assertEquals(reference.warning, tokens.warning)
                assertEquals(reference.danger, tokens.danger)
                assertEquals(reference.information, tokens.information)
                assertEquals(reference.disabled, tokens.disabled)
                assertEquals(reference.focusRing, tokens.focusRing)
            }
        }
    }

    @Test
    fun `text primary contrast at least 4_5 to 1 in every palette and mode`() {
        val failures = mutableListOf<String>()
        NkPalettes.all.forEach { palette ->
            listOf(true, false).forEach { dark ->
                val tokens = palette.tokens(dark)
                val ratio = contrastRatio(tokens.textPrimary, tokens.background)
                if (ratio < 4.5) failures += "${palette.id} dark=$dark ratio=$ratio"
            }
        }
        assertTrue("Contrast failures: $failures", failures.isEmpty())
    }

    @Test
    fun `warm light mode and finance colors stay readable`() {
        val light = NkPalettes.default.tokens(dark = false)
        val dark = NkPalettes.default.tokens(dark = true)
        assertEquals(Color(0xFFF4EDE1), light.background)
        assertEquals(Color(0xFFFAF5EA), light.surface)
        assertEquals(Color.Green, dark.success)
        assertEquals(Color.Red, dark.danger)
        for (theme in listOf(light, dark)) {
            for (ink in listOf(theme.success, theme.danger)) {
                assertTrue(contrastRatio(ink, theme.background) >= 4.5)
                assertTrue(contrastRatio(ink, theme.surface) >= 4.5)
            }
        }
    }

    @Test
    fun `glass falls back when reduced transparency or battery saver`() {
        assertEquals(GlassMode.GLASS, glassMode(false, false))
        assertEquals(GlassMode.OPAQUE, glassMode(true, false))
        assertEquals(GlassMode.OPAQUE, glassMode(false, true))
        assertEquals(GlassMode.OPAQUE, glassMode(false, false, blurAvailable = false))
    }
}
