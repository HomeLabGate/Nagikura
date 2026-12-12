// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.date

import java.time.DayOfWeek
import java.time.LocalDate

/**
 * A date in the Jalali (Solar Hijri) calendar.
 *
 * Conversion uses the arithmetic Jalali calendar: the year breaks below mark where the
 * 33-year leap cycle restarts, which fixes both leap years and the Gregorian date of
 * 1 Farvardin. No date library is involved, so results are the same on every device.
 * Supported Jalali years are [MIN_YEAR] to [MAX_YEAR], far beyond any finance record.
 */
data class JalaliDate(val year: Int, val month: Int, val day: Int) : Comparable<JalaliDate> {
    init {
        require(year in MIN_YEAR..MAX_YEAR) { "Jalali year out of range: $year" }
        require(month in 1..12) { "Jalali month out of range: $month" }
        require(day in 1..lengthOfMonth(year, month)) {
            "Jalali day out of range: $year-$month-$day"
        }
    }

    val dayOfWeek: DayOfWeek
        get() = toGregorian().dayOfWeek

    fun toGregorian(): LocalDate {
        val newYear = LocalDate.of(year + 621, 3, farvardinFirstMarchDay(year))
        return newYear.plusDays((dayOfYear() - 1).toLong())
    }

    fun dayOfYear(): Int {
        var total = day
        for (earlierMonth in 1 until month) {
            total += lengthOfMonth(year, earlierMonth)
        }
        return total
    }

    fun plusDays(days: Long): JalaliDate = fromGregorian(toGregorian().plusDays(days))

    /** Moves by whole months, clamping the day to the target month (31 Shahrivar + 1 = 30 Mehr). */
    fun plusMonths(months: Long): JalaliDate {
        val monthIndex = (year.toLong() * 12 + (month - 1)) + months
        val newYear = Math.floorDiv(monthIndex, 12L).toInt()
        val newMonth = Math.floorMod(monthIndex, 12L).toInt() + 1
        val newDay = minOf(day, lengthOfMonth(newYear, newMonth))
        return JalaliDate(newYear, newMonth, newDay)
    }

    override fun compareTo(other: JalaliDate): Int =
        compareValuesBy(this, other, JalaliDate::year, JalaliDate::month, JalaliDate::day)

    companion object {
        const val MIN_YEAR = 1
        const val MAX_YEAR = 3177

        // Years where the 33-year leap cycle restarts in the arithmetic Jalali calendar.
        private val YEAR_BREAKS = intArrayOf(
            -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181,
            1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178,
        )

        fun fromGregorian(date: LocalDate): JalaliDate {
            var jalaliYear = date.year - 621
            var newYear = LocalDate.of(date.year, 3, farvardinFirstMarchDay(jalaliYear))
            if (date.isBefore(newYear)) {
                jalaliYear -= 1
                newYear = LocalDate.of(
                    jalaliYear + 621,
                    3,
                    farvardinFirstMarchDay(jalaliYear),
                )
            }
            // The first six months have 31 days (186 total), the next five have 30.
            val offset = (date.toEpochDay() - newYear.toEpochDay()).toInt()
            return if (offset < 186) {
                JalaliDate(jalaliYear, 1 + offset / 31, offset % 31 + 1)
            } else {
                val rest = offset - 186
                JalaliDate(jalaliYear, 7 + rest / 30, rest % 30 + 1)
            }
        }

        fun isLeapYear(year: Int): Boolean = leapCyclePosition(year) == 0

        fun lengthOfYear(year: Int): Int = if (isLeapYear(year)) 366 else 365

        fun lengthOfMonth(year: Int, month: Int): Int = when {
            month in 1..6 -> 31
            month in 7..11 -> 30
            month == 12 -> if (isLeapYear(year)) 30 else 29
            else -> throw IllegalArgumentException("Jalali month out of range: $month")
        }

        /**
         * Years since the last leap year (0 when [year] itself is leap), and, through
         * [farvardinFirstMarchDay], where the year starts. Both come from one walk over
         * [YEAR_BREAKS] counting leap days in the Jalali and Gregorian calendars.
         */
        private fun leapCyclePosition(year: Int): Int = jalaliYearInfo(year).first

        private fun farvardinFirstMarchDay(year: Int): Int = jalaliYearInfo(year).second

        private fun jalaliYearInfo(year: Int): Pair<Int, Int> {
            require(year in MIN_YEAR..MAX_YEAR) { "Jalali year out of range: $year" }
            val gregorianYear = year + 621
            var leapJalali = -14
            var previousBreak = YEAR_BREAKS[0]
            var jump = 0
            for (index in 1 until YEAR_BREAKS.size) {
                val yearBreak = YEAR_BREAKS[index]
                jump = yearBreak - previousBreak
                if (year < yearBreak) break
                leapJalali += jump / 33 * 8 + (jump % 33) / 4
                previousBreak = yearBreak
            }
            var yearsIntoCycle = year - previousBreak
            leapJalali += yearsIntoCycle / 33 * 8 + ((yearsIntoCycle % 33) + 3) / 4
            if (jump % 33 == 4 && jump - yearsIntoCycle == 4) {
                leapJalali += 1
            }
            val leapGregorian = gregorianYear / 4 -
                ((gregorianYear / 100 + 1) * 3) / 4 - 150
            val marchDay = 20 + leapJalali - leapGregorian
            if (jump - yearsIntoCycle < 6) {
                yearsIntoCycle = yearsIntoCycle - jump + (jump + 4) / 33 * 33
            }
            var leapPosition = ((yearsIntoCycle + 1) % 33 - 1) % 4
            if (leapPosition == -1) {
                leapPosition = 4
            }
            return leapPosition to marchDay
        }
    }
}

fun LocalDate.toJalaliDate(): JalaliDate = JalaliDate.fromGregorian(this)
