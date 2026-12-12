// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.intro

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IntroTest {
    @Test
    fun `intro shows on first launch and when replayed only`() {
        assertTrue(shouldShowIntro(introSeen = false, replayRequested = false))
        assertFalse(shouldShowIntro(introSeen = true, replayRequested = false))
        assertTrue(shouldShowIntro(introSeen = true, replayRequested = true))
    }
}
