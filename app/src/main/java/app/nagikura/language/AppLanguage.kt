// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.language

import java.util.Locale

enum class AppLanguage(val storedValue: String, val localeTag: String?) {
    SYSTEM(storedValue = "system", localeTag = null),
    ENGLISH(storedValue = "en", localeTag = "en"),
    PERSIAN(storedValue = "fa", localeTag = "fa"),
    ;

    fun usesRtl(systemLocales: List<Locale>): Boolean = when (this) {
        SYSTEM -> systemLocales.firstOrNull()?.language?.let { it in RTL_LANGUAGES } == true
        ENGLISH -> false
        PERSIAN -> true
    }

    fun usesPersian(systemLocales: List<Locale>): Boolean = when (this) {
        SYSTEM -> systemLocales.firstOrNull()?.language == PERSIAN_LOCALE.language
        ENGLISH -> false
        PERSIAN -> true
    }

    fun localizeDigits(text: String, systemLocales: List<Locale>): String {
        val language = when (this) {
            SYSTEM -> systemLocales.firstOrNull()?.language
            ENGLISH -> Locale.ENGLISH.language
            PERSIAN -> PERSIAN_LOCALE.language
        }
        val zeroDigit = when (language) {
            PERSIAN_LOCALE.language -> '۰'
            ARABIC_LOCALE.language -> '٠'
            else -> '0'
        }
        return buildString(text.length) {
            text.forEach { character ->
                if (character in '0'..'9') {
                    append(zeroDigit + (character - '0'))
                } else {
                    append(character)
                }
            }
        }
    }

    companion object {
        private val PERSIAN_LOCALE = Locale.forLanguageTag("fa")
        private val ARABIC_LOCALE = Locale.forLanguageTag("ar")
        private val RTL_LANGUAGES = setOf(
            "ar", "ckb", "fa", "he", "iw", "ps", "sd", "ug", "ur", "yi",
        )

        fun fromStored(value: String?): AppLanguage =
            entries.firstOrNull { it.storedValue == value } ?: SYSTEM
    }
}
