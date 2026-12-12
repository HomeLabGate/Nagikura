// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.date

import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class JalaliDateTest {
    @Test
    fun knownDatesConvertInBothDirections() {
        val knownPairs = listOf(
            JalaliDate(1348, 10, 11) to LocalDate.of(1970, 1, 1),
            JalaliDate(1357, 11, 22) to LocalDate.of(1979, 2, 11),
            JalaliDate(1378, 10, 11) to LocalDate.of(2000, 1, 1),
            JalaliDate(1395, 1, 1) to LocalDate.of(2016, 3, 20),
            JalaliDate(1399, 1, 1) to LocalDate.of(2020, 3, 20),
            JalaliDate(1400, 1, 1) to LocalDate.of(2021, 3, 21),
            JalaliDate(1402, 1, 1) to LocalDate.of(2023, 3, 21),
            JalaliDate(1403, 1, 1) to LocalDate.of(2024, 3, 20),
            JalaliDate(1403, 12, 30) to LocalDate.of(2025, 3, 20),
            JalaliDate(1404, 1, 1) to LocalDate.of(2025, 3, 21),
            JalaliDate(1405, 9, 22) to LocalDate.of(2026, 12, 13),
        )
        knownPairs.forEach { (jalali, gregorian) ->
            assertEquals(gregorian, jalali.toGregorian())
            assertEquals(jalali, JalaliDate.fromGregorian(gregorian))
            assertEquals(jalali, gregorian.toJalaliDate())
        }
    }

    @Test
    fun everyDayRoundTripsAcrossTwentyYears() {
        var date = LocalDate.of(2015, 1, 1)
        val end = LocalDate.of(2035, 12, 31)
        while (!date.isAfter(end)) {
            assertEquals(date, JalaliDate.fromGregorian(date).toGregorian())
            date = date.plusDays(1)
        }
    }

    @Test
    fun leapYearsAndEsfandLength() {
        listOf(1395, 1399, 1403, 1408, 1412).forEach { year ->
            assertTrue("$year should be leap", JalaliDate.isLeapYear(year))
            assertEquals(30, JalaliDate.lengthOfMonth(year, 12))
            assertEquals(366, JalaliDate.lengthOfYear(year))
        }
        listOf(1400, 1401, 1402, 1404, 1405, 1406, 1407).forEach { year ->
            assertFalse("$year should not be leap", JalaliDate.isLeapYear(year))
            assertEquals(29, JalaliDate.lengthOfMonth(year, 12))
            assertEquals(365, JalaliDate.lengthOfYear(year))
        }
    }

    @Test
    fun monthLengthsAndBoundaries() {
        val lengths1404 = (1..12).map { month -> JalaliDate.lengthOfMonth(1404, month) }
        assertEquals(listOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 29), lengths1404)
        assertEquals(JalaliDate(1404, 7, 1), JalaliDate(1404, 6, 31).plusDays(1))
        assertEquals(JalaliDate(1404, 12, 1), JalaliDate(1404, 11, 30).plusDays(1))
        assertEquals(JalaliDate(1405, 1, 1), JalaliDate(1404, 12, 29).plusDays(1))
        assertEquals(JalaliDate(1404, 1, 1), JalaliDate(1403, 12, 30).plusDays(1))
        assertEquals(JalaliDate(1403, 12, 29), JalaliDate(1403, 12, 30).plusDays(-1))
    }

    @Test
    fun invalidDatesAreRejected() {
        listOf(
            Triple(1404, 12, 30),
            Triple(1405, 13, 1),
            Triple(1405, 0, 1),
            Triple(1405, 1, 0),
            Triple(1405, 7, 31),
            Triple(0, 1, 1),
        ).forEach { (year, month, day) ->
            try {
                JalaliDate(year, month, day)
                fail("Expected $year-$month-$day to be rejected")
            } catch (expected: IllegalArgumentException) {
                // Expected.
            }
        }
    }

    @Test
    fun plusMonthsClampsToShorterMonths() {
        assertEquals(JalaliDate(1405, 7, 30), JalaliDate(1405, 6, 31).plusMonths(1))
        assertEquals(JalaliDate(1406, 1, 29), JalaliDate(1405, 12, 29).plusMonths(1))
        assertEquals(JalaliDate(1404, 12, 29), JalaliDate(1403, 12, 30).plusMonths(12))
        assertEquals(JalaliDate(1404, 12, 29), JalaliDate(1405, 1, 31).plusMonths(-1))
    }

    @Test
    fun dayOfWeekMatchesGregorianDate() {
        assertEquals(DayOfWeek.SUNDAY, JalaliDate(1405, 9, 22).dayOfWeek)
        assertEquals(DayOfWeek.WEDNESDAY, JalaliDate(1403, 1, 1).dayOfWeek)
    }
}
