// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.finance

import app.nagikura.data.local.DebtEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EverydayMoneyTest {
    @Test
    fun currencyPickerKeepsTomanRialAndCustomCodesDistinct() {
        val codes = CurrencyCatalog.codes(setOf("ZED", "USD"))
        assertTrue(codes.containsAll(listOf("IRT", "IRR", "AZN", "USD", "ZED")))
        assertEquals(codes.distinct(), codes)
        assertTrue(Money.isValidCurrency("zed"))
        assertFalse(Money.isValidCurrency("US1"))
        assertFalse(Money.isValidCurrency("XXX"))
        assertEquals(1200L, Money.parseToMinor("۱۲۰۰", "IRT"))
        assertEquals(1200L, Money.parseToMinor("۱۲۰۰", "IRR"))
        assertEquals(125L, Money.parseToMinor("1.25", "USD"))
        assertEquals(125L, Money.parseToMinor("1.25", "ZED"))
        assertNull(Money.parseToMinor("1.25", "IRT"))
        assertNull(Money.parseToMinor("92233720368547759", "USD"))
    }

    @Test
    fun loanBalancesStaySeparateByCurrencyAndDirection() {
        val borrowed = loan("I_OWE", "AZN", amount = 100, paid = 20)
        val lent = loan("OWES_ME", "AZN", amount = 50, paid = 10)
        val otherCurrency = loan("I_OWE", "IRT", amount = 90, paid = 0)
        val settled = loan("OWES_ME", "USD", amount = 25, paid = 25)
        val result = FinanceLogic.loanBalances(listOf(borrowed, lent, otherCurrency, settled))
        assertEquals(
            mapOf("AZN" to FinanceLogic.LoanBalances(80, 40),
                "IRT" to FinanceLogic.LoanBalances(90, 0)),
            result,
        )
        assertTrue(FinanceLogic.debtPaymentFits(borrowed, 80))
        assertFalse(FinanceLogic.debtPaymentFits(borrowed, 81))
        assertFalse(FinanceLogic.debtPaymentFits(borrowed, 0))
        assertFalse(FinanceLogic.debtPaymentFits(settled, 1))
    }

    private fun loan(direction: String, currency: String, amount: Long, paid: Long) = DebtEntity(
        person = "Sample contact",
        direction = direction,
        amountMinor = amount,
        paidMinor = paid,
        currency = currency,
        startEpochDay = 0,
        calendar = "GREGORIAN",
    )
}
