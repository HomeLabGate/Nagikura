// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.backup

import app.nagikura.data.local.AccountEntity
import app.nagikura.data.local.CategoryEntity
import app.nagikura.data.local.TransactionEntity
import app.nagikura.date.AppCalendar
import app.nagikura.language.AppLanguage
import java.time.LocalDate
import java.util.Locale
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupCsvTest {
    @Test
    fun `encryption round trip and wrong passphrase fails safely`() {
        val plain = "synthetic backup payload".toByteArray(Charsets.UTF_8)
        val encrypted = BackupCrypto.encrypt(plain, "correct horse".toCharArray())
        assertArrayEquals(
            plain,
            BackupCrypto.decrypt(encrypted, "correct horse".toCharArray()),
        )
        assertNull(BackupCrypto.decrypt(encrypted, "wrong".toCharArray()))
        assertNull(BackupCrypto.decrypt(byteArrayOf(1, 2, 3), "x".toCharArray()))
        val corrupt = encrypted.copyOf()
        corrupt[corrupt.lastIndex] = (corrupt[corrupt.lastIndex] + 1).toByte()
        assertNull(BackupCrypto.decrypt(corrupt, "correct horse".toCharArray()))
    }

    @Test
    fun `csv has bom escaping and both date forms`() {
        assertEquals("\"a,\"\"b\"\"\"", CsvExport.escape("a,\"b\""))
        assertEquals("plain", CsvExport.escape("plain"))
        val bytes = CsvExport.build(
            transactions = listOf(
                TransactionEntity(
                    type = "EXPENSE",
                    amountMinor = 1500,
                    currency = "IRR",
                    accountId = 1,
                    categoryId = 1,
                    dateEpochDay = LocalDate.of(2026, 12, 13).toEpochDay(),
                    note = "خرید, نان",
                ),
            ),
            accounts = listOf(AccountEntity(1, "Cash", "CASH", "IRR", 0)),
            categoryName = { "Food" },
            categories = listOf(CategoryEntity(1, nameKey = "cat_food", kind = "EXPENSE")),
            calendar = AppCalendar.JALALI,
            language = AppLanguage.PERSIAN,
            systemLocales = listOf(Locale.ENGLISH),
        )
        assertTrue(bytes.copyOfRange(0, 3).contentEquals(CsvExport.BOM))
        val text = bytes.copyOfRange(3, bytes.size).toString(Charsets.UTF_8)
        assertTrue(text.contains("2026-12-13"))
        assertTrue(text.contains("۱۴۰۵"))
        assertTrue(text.contains("\"خرید, نان\""))
    }
}
