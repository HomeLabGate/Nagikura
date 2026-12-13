// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.design

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.LayoutDirection
import app.nagikura.R
import app.nagikura.settings.Appearance
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DockMotionTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun selectedPillPassesThroughTheSpaceBetweenTabs() {
        val selected = mutableStateOf("home")
        val palette = NkPalettes.default
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                NkTheme(palette, Appearance.OLED_DARK) {
                    NkGlassDock(
                        items = listOf(
                            DockItem("home", "Home", R.drawable.nav_home),
                            DockItem("reports", "Reports", R.drawable.nav_reports),
                        ),
                        selectedId = selected.value,
                        mode = GlassMode.OPAQUE,
                        onSelect = { selected.value = it },
                    )
                }
            }
        }
        val green = palette.tokens(dark = true).highlight.toArgb()
        val initial = centerOfPill(green)
        assertCapsuleShape(green)
        compose.mainClock.autoAdvance = false
        compose.runOnIdle { selected.value = "reports" }
        compose.mainClock.advanceTimeBy(96)
        val moving = centerOfPill(green)
        compose.mainClock.advanceTimeBy(600)
        val landed = centerOfPill(green)
        assertTrue("pill should move across the gap", moving > initial && moving < landed)
    }

    private fun assertCapsuleShape(color: Int) {
        val pixels = compose.onNodeWithTag("glass_dock").captureToImage().toPixelMap()
        fun widthOfPill(y: Int): Int {
            val xs = (0 until pixels.width).filter { pixels[it, y].toArgb() == color }
            return if (xs.isEmpty()) 0 else xs.last() - xs.first() + 1
        }
        val rows = (0 until pixels.height).filter { widthOfPill(it) > 0 }
        assertTrue(rows.isNotEmpty())
        val height = rows.last() - rows.first() + 1
        val middle = widthOfPill(rows.first() + height / 2)
        val top = widthOfPill(rows.first() + height / 10)
        assertTrue("the pill should visibly taper at its cap", middle - top > height / 4)
    }

    private fun centerOfPill(color: Int): Int {
        val pixels = compose.onNodeWithTag("glass_dock").captureToImage().toPixelMap()
        val y = pixels.height / 2
        val xs = (0 until pixels.width).filter { pixels[it, y].toArgb() == color }
        assertTrue("pill not drawn", xs.isNotEmpty())
        return (xs.first() + xs.last()) / 2
    }
}
