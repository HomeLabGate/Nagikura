// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.intro

import org.junit.Assert.assertEquals
import org.junit.Test

class IntroTest {
    @Test
    fun inkAdvancesOneBrushAtATime() {
        assertEquals(0f, brushProgress(0f, 0, 4))
        assertEquals(1f, brushProgress(.375f, 0, 4))
        assertEquals(.5f, brushProgress(.375f, 1, 4))
        assertEquals(0f, brushProgress(.375f, 2, 4))
        assertEquals(1f, brushProgress(1f, 3, 4))
    }
}
