// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.date

import app.nagikura.language.AppLanguage
import java.time.DateTimeException
import java.time.LocalDate
import java.util.Locale

/**
 * The one place dates become text and typed text becomes dates. Screens must not build
 * date strings themselves. Dates are stored calendar-independently as [LocalDate] (or its
 * epoch day); [AppCalendar] and [AppLanguage] only decide how a date is shown and typed.
 *
 * Month names live here rather than in strings.xml so formatting stays pure Kotlin and
 * unit-testable without a Context; every name exists in English and Persian.
 */
object NagikuraDates {
    private val JALALI_MONTHS_ENGLISH = listOf(
        "Farvardin", "Ordibehesht", "Khordad", "Tir", "Mordad", "Shahrivar",
        "Mehr", "Aban", "Azar", "Dey", "Bahman", "Esfand",
    )
    private val JALALI_MONTHS_PERSIAN = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند",
    )
    private val GREGORIAN_MONTHS_ENGLISH = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December",
    )
    private val GREGORIAN_MONTHS_PERSIAN = listOf(
        "ژانویه", "فوریه", "مارس", "آوریل", "مه", "ژوئن",
        "ژوئیه", "اوت", "سپتامبر", "اکتبر", "نوامبر", "دسامبر",
    )

    private val YEAR_FIRST = Regex("""^(\d{4})[-/. ](\d{1,2})[-/. ](\d{1,2})$""")
    private val DAY_FIRST = Regex("""^(\d{1,2})[-/. ](\d{1,2})[-/. ](\d{4})$""")
    private val DAY_MONTH_YEAR = Regex("""^(\d{1,2})\s+(.+?)\s+(\d{4})$""")
    private val MONTH_DAY_YEAR = Regex("""^(.+?)\s+(\d{1,2}),?\s+(\d{4})$""")

    fun monthName(
        calendar: AppCalendar,
        month: Int,
        language: AppLanguage,
        systemLocales: List<Locale>,
    ): String {
        require(month in 1..12) { "Month out of range: $month" }
        return monthNames(calendar, language.usesPersian(systemLocales))[month - 1]
    }

    /** Long form, for example "22 Azar 1405", "۲۲ آذر ۱۴۰۵" or "13 December 2026". */
    fun format(
        date: LocalDate,
        calendar: AppCalendar,
        language: AppLanguage,
        systemLocales: List<Locale>,
    ): String {
        val (year, month, day) = yearMonthDay(date, calendar)
        val monthName = monthName(calendar, month, language, systemLocales)
        return language.localizeDigits("$day $monthName $year", systemLocales)
    }

    /** Numeric year-month-day form, for example "1405-09-22" or "۱۴۰۵-۰۹-۲۲". */
    fun formatNumeric(
        date: LocalDate,
        calendar: AppCalendar,
        language: AppLanguage,
        systemLocales: List<Locale>,
    ): String {
        val (year, month, day) = yearMonthDay(date, calendar)
        val text = "%04d-%02d-%02d".format(Locale.ROOT, year, month, day)
        return language.localizeDigits(text, systemLocales)
    }

    /**
     * Parses a typed date in [calendar], or returns null when it is not a real date.
     * Accepts year-first and day-first numbers ("1405-09-22", "22/09/1405"), a month name
     * in English or Persian ("22 Azar 1405", "۲۲ آذر ۱۴۰۵", "December 13, 2026"), and
     * Latin, Persian or Arabic digits. Month-first numbers are rejected as ambiguous.
     */
    fun parseOrNull(text: String, calendar: AppCalendar): LocalDate? {
        val normalized = normalizeDigits(text).trim().replace(Regex("""\s+"""), " ")
        val yearMonthDay = YEAR_FIRST.matchEntire(normalized)?.let { match ->
            val (year, month, day) = match.destructured
            Triple(year.toInt(), month.toInt(), day.toInt())
        } ?: DAY_FIRST.matchEntire(normalized)?.let { match ->
            val (day, month, year) = match.destructured
            Triple(year.toInt(), month.toInt(), day.toInt())
        } ?: DAY_MONTH_YEAR.matchEntire(normalized)?.let { match ->
            val (day, monthName, year) = match.destructured
            monthNumber(calendar, monthName)?.let { month ->
                Triple(year.toInt(), month, day.toInt())
            }
        } ?: MONTH_DAY_YEAR.matchEntire(normalized)?.let { match ->
            val (monthName, day, year) = match.destructured
            monthNumber(calendar, monthName)?.let { month ->
                Triple(year.toInt(), month, day.toInt())
            }
        } ?: return null
        val (year, month, day) = yearMonthDay
        return try {
            when (calendar) {
                AppCalendar.JALALI -> JalaliDate(year, month, day).toGregorian()
                AppCalendar.GREGORIAN -> LocalDate.of(year, month, day)
            }
        } catch (invalid: IllegalArgumentException) {
            null
        } catch (invalid: DateTimeException) {
            null
        }
    }

    private fun yearMonthDay(date: LocalDate, calendar: AppCalendar): Triple<Int, Int, Int> =
        when (calendar) {
            AppCalendar.JALALI -> date.toJalaliDate().let { Triple(it.year, it.month, it.day) }
            AppCalendar.GREGORIAN -> Triple(date.year, date.monthValue, date.dayOfMonth)
        }

    private fun monthNames(calendar: AppCalendar, persian: Boolean): List<String> = when {
        calendar == AppCalendar.JALALI && persian -> JALALI_MONTHS_PERSIAN
        calendar == AppCalendar.JALALI -> JALALI_MONTHS_ENGLISH
        persian -> GREGORIAN_MONTHS_PERSIAN
        else -> GREGORIAN_MONTHS_ENGLISH
    }

    private fun monthNumber(calendar: AppCalendar, name: String): Int? {
        val wanted = name.trim().lowercase(Locale.ROOT)
        for (persian in listOf(false, true)) {
            val index = monthNames(calendar, persian)
                .indexOfFirst { it.lowercase(Locale.ROOT) == wanted }
            if (index >= 0) return index + 1
        }
        return null
    }

    private fun normalizeDigits(text: String): String = buildString(text.length) {
        text.forEach { character ->
            append(
                when (character) {
                    in '۰'..'۹' -> '0' + (character - '۰')
                    in '٠'..'٩' -> '0' + (character - '٠')
                    // Arabic-keyboard spellings of Persian month names.
                    'ي' -> 'ی'
                    'ك' -> 'ک'
                    else -> character
                },
            )
        }
    }
}
