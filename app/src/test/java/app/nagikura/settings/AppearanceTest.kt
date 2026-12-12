// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppearanceTest {
    @Test
    fun `system appearance follows device`() {
        assertTrue(Appearance.SYSTEM.isDark(systemDark = true))
        assertFalse(Appearance.SYSTEM.isDark(systemDark = false))
        assertTrue(Appearance.OLED_DARK.isDark(systemDark = false))
        assertFalse(Appearance.LIGHT.isDark(systemDark = true))
    }

    @Test
    fun `persisted values round trip with oled default`() {
        Appearance.entries.forEach {
            assertEquals(it, Appearance.fromStored(it.storedValue))
        }
        assertEquals(Appearance.OLED_DARK, Appearance.fromStored(null))
        assertEquals(Appearance.OLED_DARK, Appearance.fromStored("unknown"))
        assertEquals("emerald-capital", AppSettings().themeId)
    }
}
