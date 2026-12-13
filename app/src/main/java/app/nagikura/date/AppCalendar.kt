// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.date

import app.nagikura.language.AppLanguage
import java.time.DayOfWeek
import java.util.Locale

/** The calendar dates are shown and typed in. Stored dates stay calendar-independent. */
enum class AppCalendar(val storedValue: String, val firstDayOfWeek: DayOfWeek) {
    JALALI(storedValue = "jalali", firstDayOfWeek = DayOfWeek.SATURDAY),
    GREGORIAN(storedValue = "gregorian", firstDayOfWeek = DayOfWeek.MONDAY),
    ;

    /** Weekday order for calendar grids, starting at [firstDayOfWeek]. */
    val orderedWeekDays: List<DayOfWeek>
        get() = List(7) { offset -> firstDayOfWeek.plus(offset.toLong()) }

    companion object {
        /** The stored choice, or null when the user has not chosen and the default applies. */
        fun fromStored(value: String?): AppCalendar? =
            entries.firstOrNull { it.storedValue == value }

        /** Jalali for Persian, Gregorian otherwise, until the user picks a calendar. */
        fun defaultFor(language: AppLanguage, systemLocales: List<Locale>): AppCalendar =
            if (language.usesPersian(systemLocales)) JALALI else GREGORIAN
    }
}
