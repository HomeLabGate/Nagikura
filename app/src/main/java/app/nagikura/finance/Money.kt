// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.finance

import app.nagikura.language.AppLanguage
import java.util.Currency
import java.util.Locale
import kotlin.math.abs

/**
 * Money is stored as minor units (Long) per currency code. Currencies are never
 * converted or mixed; every total is per currency.
 */
object Money {
    fun fractionDigits(currencyCode: String): Int {
        // The rial's ISO subunit is not used in practice; bank SMS and prices are
        // whole rials, so IRR amounts are stored as whole rials.
        if (currencyCode.uppercase(Locale.ROOT) in setOf("IRR", "IRT")) return 0
        return try {
            Currency.getInstance(currencyCode.uppercase(Locale.ROOT)).defaultFractionDigits
                .coerceIn(0, 3)
        } catch (e: IllegalArgumentException) {
            2
        }
    }

    fun isValidCurrency(currencyCode: String): Boolean =
        CurrencyCatalog.isCode(currencyCode) && currencyCode.uppercase(Locale.ROOT) != "XXX"

    /** Parses typed amounts like "12,500", "۱۲۵۰۰" or "12.50" into minor units. */
    fun parseToMinor(text: String, currencyCode: String): Long? {
        val normalized = normalizeDigits(text)
            .replace(",", "")
            .replace("٬", "")
            .replace(" ", "")
            .trim()
        if (normalized.isEmpty()) return null
        val negative = normalized.startsWith("-")
        val body = normalized.removePrefix("-").removePrefix("+")
        val parts = body.replace("٫", ".").split(".")
        if (parts.size > 2 || parts.any { it.isEmpty() || !it.all(Char::isDigit) }) return null
        val digits = fractionDigits(currencyCode)
        val whole = parts[0].toLongOrNull() ?: return null
        val fractionText = if (parts.size == 2) parts[1] else ""
        if (fractionText.length > digits) return null
        val fraction = fractionText.padEnd(digits, '0').toLongOrNull() ?: 0L
        var scale = 1L
        repeat(digits) { scale *= 10 }
        val minor = try {
            Math.addExact(Math.multiplyExact(whole, scale), fraction)
        } catch (_: ArithmeticException) {
            return null
        }
        return if (negative) -minor else minor
    }

    /** Plain editable text for a minor-unit amount, e.g. 1250 USD -> "12.50". */
    fun minorToPlain(minor: Long, currencyCode: String): String {
        val digits = fractionDigits(currencyCode)
        if (digits == 0) return minor.toString()
        var scale = 1L
        repeat(digits) { scale *= 10 }
        val sign = if (minor < 0) "-" else ""
        val whole = abs(minor) / scale
        val fraction = (abs(minor) % scale).toString().padStart(digits, '0')
        return "$sign$whole.$fraction"
    }

    /** Grouped display text with currency code, digits localized for the language. */
    fun format(
        minor: Long,
        currencyCode: String,
        language: AppLanguage,
        systemLocales: List<Locale>,
        signed: Boolean = false,
    ): String {
        val plain = minorToPlain(minor, currencyCode)
        val negative = plain.startsWith("-")
        val body = plain.removePrefix("-")
        val dot = body.indexOf('.')
        val whole = if (dot >= 0) body.substring(0, dot) else body
        val fraction = if (dot >= 0) body.substring(dot) else ""
        val grouped = whole.reversed().chunked(3).joinToString(",").reversed()
        val sign = when {
            negative -> "-"
            signed && minor > 0 -> "+"
            else -> ""
        }
        val text = "$sign$grouped$fraction ${currencyCode.uppercase()}"
        return language.localizeDigits(text, systemLocales)
    }

    fun normalizeDigits(text: String): String = buildString(text.length) {
        text.forEach { c ->
            append(
                when (c) {
                    in '۰'..'۹' -> '0' + (c - '۰')
                    in '٠'..'٩' -> '0' + (c - '٠')
                    else -> c
                },
            )
        }
    }
}
