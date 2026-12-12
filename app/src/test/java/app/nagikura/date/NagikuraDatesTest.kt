// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.date

import app.nagikura.language.AppLanguage
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NagikuraDatesTest {
    private val englishLocales = listOf(Locale.ENGLISH)
    private val persianLocales = listOf(Locale.forLanguageTag("fa"))
    private val date = LocalDate.of(2026, 12, 13)

    private fun format(calendar: AppCalendar, language: AppLanguage): String =
        NagikuraDates.format(date, calendar, language, englishLocales)

    private fun monthName(calendar: AppCalendar, month: Int, language: AppLanguage): String =
        NagikuraDates.monthName(calendar, month, language, englishLocales)

    @Test
    fun calendarDefaultsToJalaliForPersian() {
        val persian = AppCalendar.defaultFor(AppLanguage.PERSIAN, englishLocales)
        assertEquals(AppCalendar.JALALI, persian)
        assertEquals(AppCalendar.JALALI, AppCalendar.defaultFor(AppLanguage.SYSTEM, persianLocales))
        val gregorian = AppCalendar.defaultFor(AppLanguage.ENGLISH, persianLocales)
        assertEquals(AppCalendar.GREGORIAN, gregorian)
        val systemGregorian = AppCalendar.defaultFor(AppLanguage.SYSTEM, englishLocales)
        assertEquals(AppCalendar.GREGORIAN, systemGregorian)
        assertEquals(AppCalendar.JALALI, AppCalendar.fromStored("jalali"))
        assertEquals(AppCalendar.GREGORIAN, AppCalendar.fromStored("gregorian"))
        assertNull(AppCalendar.fromStored(null))
        assertNull(AppCalendar.fromStored("unknown"))
    }

    @Test
    fun jalaliWeekStartsOnSaturday() {
        assertEquals(DayOfWeek.SATURDAY, AppCalendar.JALALI.firstDayOfWeek)
        assertEquals(DayOfWeek.SATURDAY, AppCalendar.JALALI.orderedWeekDays.first())
        assertEquals(DayOfWeek.FRIDAY, AppCalendar.JALALI.orderedWeekDays.last())
        assertEquals(DayOfWeek.MONDAY, AppCalendar.GREGORIAN.firstDayOfWeek)
    }

    @Test
    fun formatsDatesInBothCalendarsAndLanguages() {
        assertEquals("22 Azar 1405", format(AppCalendar.JALALI, AppLanguage.ENGLISH))
        assertEquals("۲۲ آذر ۱۴۰۵", format(AppCalendar.JALALI, AppLanguage.PERSIAN))
        assertEquals("13 December 2026", format(AppCalendar.GREGORIAN, AppLanguage.ENGLISH))
        assertEquals("۱۳ دسامبر ۲۰۲۶", format(AppCalendar.GREGORIAN, AppLanguage.PERSIAN))
        val numeric = NagikuraDates.formatNumeric(
            date, AppCalendar.JALALI, AppLanguage.ENGLISH, englishLocales,
        )
        assertEquals("1405-09-22", numeric)
        val numericPersian = NagikuraDates.formatNumeric(
            date, AppCalendar.JALALI, AppLanguage.SYSTEM, persianLocales,
        )
        assertEquals("۱۴۰۵-۰۹-۲۲", numericPersian)
    }

    @Test
    fun monthNamesExistInBothLanguages() {
        assertEquals("Farvardin", monthName(AppCalendar.JALALI, 1, AppLanguage.ENGLISH))
        assertEquals("اسفند", monthName(AppCalendar.JALALI, 12, AppLanguage.PERSIAN))
        assertEquals("December", monthName(AppCalendar.GREGORIAN, 12, AppLanguage.ENGLISH))
        assertEquals("ژانویه", monthName(AppCalendar.GREGORIAN, 1, AppLanguage.PERSIAN))
    }

    @Test
    fun parsesTypedDatesInBothCalendars() {
        listOf("1405-09-22", "22/09/1405", "۱۴۰۵/۰۹/۲۲", "22 Azar 1405", "۲۲ آذر ۱۴۰۵")
            .forEach { text ->
                assertEquals(text, date, NagikuraDates.parseOrNull(text, AppCalendar.JALALI))
            }
        listOf(
            "2026-12-13", "13/12/2026", "13 December 2026",
            "December 13, 2026", "۱۳ دسامبر ۲۰۲۶",
        ).forEach { text ->
            assertEquals(text, date, NagikuraDates.parseOrNull(text, AppCalendar.GREGORIAN))
        }
    }

    @Test
    fun formattedDatesParseBack() {
        AppCalendar.entries.forEach { calendar ->
            listOf(AppLanguage.ENGLISH, AppLanguage.PERSIAN).forEach { language ->
                val formatted = format(calendar, language)
                assertEquals(date, NagikuraDates.parseOrNull(formatted, calendar))
            }
        }
    }

    @Test
    fun invalidTypedDatesReturnNull() {
        assertNull(NagikuraDates.parseOrNull("1404-12-30", AppCalendar.JALALI))
        assertNull(NagikuraDates.parseOrNull("1405-13-01", AppCalendar.JALALI))
        assertNull(NagikuraDates.parseOrNull("2023-02-29", AppCalendar.GREGORIAN))
        assertNull(NagikuraDates.parseOrNull("12/13/2026", AppCalendar.GREGORIAN))
        assertNull(NagikuraDates.parseOrNull("22 Azar", AppCalendar.JALALI))
        assertNull(NagikuraDates.parseOrNull("not a date", AppCalendar.JALALI))
        assertNull(NagikuraDates.parseOrNull("", AppCalendar.GREGORIAN))
    }
}
