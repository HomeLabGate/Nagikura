// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.sms

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SmsParserTest {
    private val received = 1_766_000_000_000L

    @Test
    fun `synthetic Mellat withdrawal parses`() {
        val parsed = SmsParsers.parse(
            sender = "BankMellat",
            body = "بانک ملت\nبرداشت از حساب ****1234\nمبلغ ۱,۵۰۰,۰۰۰ ریال\n" +
                "موجودی ۹,۰۰۰,۰۰۰ ریال\n1405/09/22",
            receivedAtMillis = received,
        )
        assertNotNull(parsed)
        assertEquals("Mellat", parsed?.bank)
        assertEquals("EXPENSE", parsed?.type)
        assertEquals(1_500_000L, parsed?.amountMinor)
        assertEquals(9_000_000L, parsed?.balanceMinor)
        assertEquals(LocalDate.of(2026, 12, 13), parsed?.date)
    }

    @Test
    fun `synthetic deposit in toman converts to rials`() {
        val parsed = SmsParsers.parse(
            sender = "603799",
            body = "بانک ملی ایران واریز به حساب مبلغ 250,000 تومان موجودی 1,000,000 تومان",
            receivedAtMillis = received,
        )
        assertEquals("Melli", parsed?.bank)
        assertEquals("INCOME", parsed?.type)
        assertEquals(2_500_000L, parsed?.amountMinor)
        assertEquals(10_000_000L, parsed?.balanceMinor)
    }

    @Test
    fun `each major bank signature is recognized`() {
        val samples = mapOf(
            "Saderat" to "بانک صادرات برداشت مبلغ 100,000 ریال",
            "Tejarat" to "بانک تجارت خرید مبلغ 100,000 ریال",
            "Sepah" to "بانک سپه واریز مبلغ 100,000 ریال",
            "Parsian" to "بانک پارسیان پرداخت مبلغ 100,000 ریال",
            "Pasargad" to "بانک پاسارگاد برداشت مبلغ 100,000 ریال",
            "Ayandeh" to "بانک آینده واریز مبلغ 100,000 ریال",
            "Resalat" to "بانک رسالت برداشت مبلغ 100,000 ریال",
            "Keshavarzi" to "بانک کشاورزی واریز مبلغ 100,000 ریال",
            "Maskan" to "بانک مسکن پرداخت مبلغ 100,000 ریال",
            "Saman" to "بانک سامان خرید مبلغ 100,000 ریال",
            "Refah" to "بانک رفاه واریز مبلغ 100,000 ریال",
        )
        samples.forEach { (bank, body) ->
            val parsed = SmsParsers.parse("unknown-sender", body, received)
            assertEquals(bank, parsed?.bank)
            assertEquals(100_000L, parsed?.amountMinor)
        }
    }

    @Test
    fun `unknown and malformed messages are not parsed and never crash`() {
        assertNull(SmsParsers.parse("friend", "hello, lunch at 1?", received))
        assertNull(SmsParsers.parse("BankMellat", "بانک ملت", received))
        assertNull(SmsParsers.parse("BankMellat", "", received))
        assertNull(SmsParsers.parse("", "مبلغ ریال برداشت", received))
        assertFalse(SmsParsers.isKnownBankSender("friend", "see you soon"))
        assertTrue(SmsParsers.isKnownBankSender("BankMellat", "anything"))
    }

    @Test
    fun `fingerprint and duplicate detection are stable`() {
        val body = "بانک ملت برداشت مبلغ 100,000 ریال 1405/09/22"
        val first = SmsParsers.parse("BankMellat", body, received)
        val second = SmsParsers.parse("BankMellat", body, received + 1000)
        assertNotNull(first)
        assertEquals(
            SmsParsers.fingerprint("BankMellat", first!!),
            SmsParsers.fingerprint("BankMellat", second!!),
        )
        assertTrue(
            SmsParsers.looksDuplicate(
                first,
                listOf(
                    Triple("EXPENSE", 100_000L, LocalDate.of(2026, 12, 13).toEpochDay()),
                ),
            ),
        )
        assertFalse(SmsParsers.looksDuplicate(first, emptyList()))
    }
    @Test
    fun `OTP and balance-only texts cannot become drafts`() {
        assertNull(SmsParsers.parse("BankMellat", "خرید: رمز پویا 2468 مبلغ 500 ریال", received))
        assertNull(SmsParsers.parse("BankMellat", "برداشت موجودی: 6,000 ریال", received))
    }

    @Test
    fun `irrelevant mentions and sender substrings are not trusted`() {
        assertNull(SmsParsers.parse("notmellat", "amount 7 rial withdrawal", received))
        assertNull(SmsParsers.parse("friend", "I saw بانک ملت خرید مبلغ 500 ریال", received))
        assertTrue(SmsParsers.isRecognizedSender("BankMellat", "Mellat"))
        assertFalse(SmsParsers.isRecognizedSender("BankMellat", "Melli"))
    }

    @Test
    fun `same amount twice in a day can produce two drafts`() {
        val parsed = requireNotNull(SmsParsers.parse(
            "BankMellat", "برداشت مبلغ 1,000 ریال", received,
        ))
        assertFalse(SmsParsers.fingerprint("BankMellat", parsed, received) ==
            SmsParsers.fingerprint("BankMellat", parsed, received + 30000))
        assertEquals(SmsParsers.fingerprint("BankMellat", parsed, received),
            SmsParsers.fingerprint("BankMellat", parsed, received))
    }

    @Test
    fun `toman conversion cannot overflow`() {
        assertNull(SmsNormalization.amountToRials(Long.MAX_VALUE.toString(), "toman"))
    }

}
