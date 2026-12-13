// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.finance

import java.util.Currency

internal object CurrencyCatalog {
    private val common = listOf("IRT", "IRR", "USD", "AZN", "EUR", "GBP", "TRY", "AED")
    private val deviceCodes by lazy {
        Currency.getAvailableCurrencies()
            .filter { it.defaultFractionDigits in 0..3 }
            .map { it.currencyCode }
            .sorted()
    }

    fun codes(inUse: Set<String>): List<String> =
        (common + inUse.filter(::isCode).sorted() + deviceCodes).distinct()

    fun isCode(code: String): Boolean = code.length == 3 &&
        code.all { it in 'A'..'Z' || it in 'a'..'z' }
}
