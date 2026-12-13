// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.backup

import app.nagikura.data.local.AccountEntity
import app.nagikura.data.local.CategoryEntity
import app.nagikura.data.local.TransactionEntity
import app.nagikura.date.AppCalendar
import app.nagikura.date.NagikuraDates
import app.nagikura.finance.Money
import app.nagikura.language.AppLanguage
import java.time.LocalDate
import java.util.Locale

/** CSV export with a UTF-8 BOM so Persian opens correctly in spreadsheets. */
object CsvExport {
    val BOM: ByteArray = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte())

    fun escape(field: String): String =
        if (field.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"" + field.replace("\"", "\"\"") + "\""
        } else {
            field
        }

    fun build(
        transactions: List<TransactionEntity>,
        accounts: List<AccountEntity>,
        categoryName: (CategoryEntity) -> String,
        categories: List<CategoryEntity>,
        calendar: AppCalendar,
        language: AppLanguage,
        systemLocales: List<Locale>,
    ): ByteArray {
        val accountNames = accounts.associate { it.id to it.name }
        val categoryNames = categories.associate { it.id to categoryName(it) }
        val lines = mutableListOf(
            "date,iso_date,type,amount,currency,account,category,note",
        )
        transactions.forEach { tx ->
            val date = LocalDate.ofEpochDay(tx.dateEpochDay)
            lines += listOf(
                NagikuraDates.formatNumeric(date, calendar, language, systemLocales),
                date.toString(),
                tx.type.lowercase(),
                Money.minorToPlain(tx.amountMinor, tx.currency),
                tx.currency,
                accountNames[tx.accountId] ?: "",
                tx.categoryId?.let { categoryNames[it] } ?: "",
                tx.note,
            ).joinToString(",") { escape(it) }
        }
        return BOM + lines.joinToString("\r\n").toByteArray(Charsets.UTF_8)
    }
}
