// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.intro

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import app.nagikura.R
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CalligraphyTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun brushWritesLeftThenRightAndStampsTheSealLast() {
        val progress = mutableFloatStateOf(.27f)
        compose.setContent {
            Image(
                painter = painterResource(R.drawable.ic_nagikura_calligraphy),
                contentDescription = null,
                modifier = Modifier.width(240.dp)
                    .aspectRatio(360f / 218.37f)
                    .background(Color.Black)
                    .brushReveal { progress.floatValue }
                    .testTag("brush_frame"),
            )
        }
        val early = readFrame()
        assertTrue(early.left > 0 && early.right == 0 && early.seal == 0)

        compose.runOnIdle { progress.floatValue = .92f }
        val late = readFrame()
        assertTrue(late.left >= early.left && late.right > 0 && late.seal == 0)

        compose.runOnIdle { progress.floatValue = 1f }
        val complete = readFrame()
        assertTrue(complete.right >= late.right && complete.seal > 0)
        assertTrue(late.left + late.right > (complete.left + complete.right) * .85f)
    }

    private fun readFrame(): Ink {
        val pixels = compose.onNodeWithTag("brush_frame").captureToImage().toPixelMap()
        var left = 0
        var right = 0
        var seal = 0
        for (y in 0 until pixels.height) {
            for (x in 0 until pixels.width) {
                val color = pixels[x, y]
                if (color.green > .6f && color.blue > .45f) {
                    if (x < pixels.width * .515f) left++ else right++
                }
                if (color.red > .4f && color.red > color.green * 1.7f) seal++
            }
        }
        return Ink(left, right, seal)
    }

    private data class Ink(val left: Int, val right: Int, val seal: Int)
}
