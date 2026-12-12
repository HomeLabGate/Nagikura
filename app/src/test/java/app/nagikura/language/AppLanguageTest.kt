// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.language

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLanguageTest {
    private val englishLocales = listOf(Locale.ENGLISH)
    private val persianLocales = listOf(Locale.forLanguageTag("fa"))

    @Test
    fun storedValuesSelectExpectedLanguage() {
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromStored(null))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromStored("system"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromStored("en"))
        assertEquals(AppLanguage.PERSIAN, AppLanguage.fromStored("fa"))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromStored("unknown"))
    }

    @Test
    fun localeTagsSupportSystemAndExplicitLanguages() {
        assertNull(AppLanguage.SYSTEM.localeTag)
        assertEquals("en", AppLanguage.ENGLISH.localeTag)
        assertEquals("fa", AppLanguage.PERSIAN.localeTag)
    }

    @Test
    fun layoutDirectionFollowsSelectionAndSystemLocale() {
        assertTrue(AppLanguage.PERSIAN.usesRtl(englishLocales))
        assertFalse(AppLanguage.ENGLISH.usesRtl(persianLocales))
        assertTrue(AppLanguage.SYSTEM.usesRtl(persianLocales))
        assertFalse(AppLanguage.SYSTEM.usesRtl(englishLocales))
    }

    @Test
    fun digitsFollowSelectionAndSystemLocale() {
        assertEquals(
            "۰۱۲۳۴۵۶۷۸۹",
            AppLanguage.PERSIAN.localizeDigits("0123456789", englishLocales),
        )
        assertEquals(
            "0123456789",
            AppLanguage.ENGLISH.localizeDigits("0123456789", persianLocales),
        )
        assertEquals(
            "۰۱۲۳۴۵۶۷۸۹",
            AppLanguage.SYSTEM.localizeDigits("0123456789", persianLocales),
        )
    }
}
