// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.finance

import app.nagikura.data.local.AccountEntity
import app.nagikura.data.local.BudgetEntity
import app.nagikura.data.local.CategoryEntity
import app.nagikura.data.local.DebtEntity
import app.nagikura.data.local.GoalEntity
import app.nagikura.data.local.RecurringEntity
import app.nagikura.data.local.SplitExpenseEntity
import app.nagikura.data.local.SplitShareEntity
import app.nagikura.data.local.TransactionEntity
import app.nagikura.data.local.TransactionType
import app.nagikura.date.AppCalendar
import app.nagikura.language.AppLanguage
import java.time.LocalDate
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FinanceLogicTest {
    private val cash = AccountEntity(1, "Cash", "CASH", "IRR", 1000)
    private val card = AccountEntity(2, "Card", "BANK_CARD", "IRR", 0)
    private val dollars = AccountEntity(3, "Dollars", "WALLET", "USD", 500)
    private val food = CategoryEntity(1, nameKey = "cat_food", kind = "EXPENSE")
    private val salary = CategoryEntity(2, nameKey = "cat_salary", kind = "INCOME")

    private fun tx(
        type: String,
        amount: Long,
        account: Long = 1,
        category: Long? = 1,
        destination: Long? = null,
        date: LocalDate = LocalDate.of(2026, 12, 13),
        currency: String = "IRR",
        note: String = "",
    ) = TransactionEntity(
        type = type,
        amountMinor = amount,
        currency = currency,
        accountId = account,
        categoryId = category,
        destinationAccountId = destination,
        dateEpochDay = date.toEpochDay(),
        note = note,
    )

    @Test
    fun `balances and per currency totals never mix currencies`() {
        val transactions = listOf(
            tx("INCOME", 5000, category = 2),
            tx("EXPENSE", 1500),
            tx("TRANSFER", 1000, destination = 2, category = null),
        )
        assertEquals(3500L, FinanceLogic.accountBalance(cash, transactions))
        assertEquals(1000L, FinanceLogic.accountBalance(card, transactions))
        val totals = FinanceLogic.totalsPerCurrency(
            listOf(cash, card, dollars),
            transactions,
        )
        assertEquals(4500L, totals["IRR"])
        assertEquals(500L, totals["USD"])
    }

    @Test
    fun `transfer validation refuses cross currency`() {
        assertEquals(
            "cross_currency",
            FinanceLogic.validateTransaction(
                TransactionType.TRANSFER, 100, cash, dollars, null,
            ),
        )
        assertNull(
            FinanceLogic.validateTransaction(
                TransactionType.TRANSFER, 100, cash, card, null,
            ),
        )
        assertNull(
            FinanceLogic.validateTransaction(
                TransactionType.EXPENSE, 100, cash, null, food,
            ),
        )
        assertEquals(
            "category",
            FinanceLogic.validateTransaction(
                TransactionType.INCOME, 100, cash, null, food,
            ),
        )
    }

    @Test
    fun `default categories seed by key and rename sticks`() {
        val seed = DefaultCategories.seed()
        assertTrue(seed.all { it.nameKey != null })
        assertEquals(2, seed.count { it.kind == "INCOME" })
        assertTrue(seed.count { it.kind == "EXPENSE" } >= 8)
        val renamed = DefaultCategories.renamed(seed.first(), "My name")
        assertEquals("My name", renamed.name)
        assertNull(renamed.nameKey)
    }

    @Test
    fun `filters combine and search finds Persian text`() {
        val transactions = listOf(
            tx("EXPENSE", 100, note = "خرید نان"),
            tx("EXPENSE", 200, account = 2, note = "taxi"),
            tx("INCOME", 300, category = 2, note = "salary"),
        )
        val names = mapOf(1L to "Food", 2L to "Salary")
        fun filter(f: FinanceLogic.TransactionFilter) = FinanceLogic.filterTransactions(
            transactions,
            listOf(cash, card),
            listOf(food, salary),
            { names[it.id] ?: it.name },
            f,
        )
        assertEquals(1, filter(FinanceLogic.TransactionFilter(query = "نان")).size)
        assertEquals(2, filter(FinanceLogic.TransactionFilter(query = "food")).size)
        assertEquals(
            1,
            filter(
                FinanceLogic.TransactionFilter(type = "EXPENSE", accountId = 2),
            ).size,
        )
        assertEquals(
            0,
            filter(
                FinanceLogic.TransactionFilter(
                    fromEpochDay = LocalDate.of(2027, 1, 1).toEpochDay(),
                ),
            ).size,
        )
    }

    @Test
    fun `budget spent across Jalali month boundary and thresholds`() {
        // Azar 1405 runs 2026-11-22..2026-12-21.
        val budget = BudgetEntity(1, 1, "IRR", 1000, 1405, 9, "jalali")
        val transactions = listOf(
            tx("EXPENSE", 400, date = LocalDate.of(2026, 12, 21)),
            tx("EXPENSE", 900, date = LocalDate.of(2026, 12, 22)),
            tx("INCOME", 500, category = 2, date = LocalDate.of(2026, 12, 1)),
            tx("EXPENSE", 100, currency = "USD", date = LocalDate.of(2026, 12, 1)),
        )
        assertEquals(400L, FinanceLogic.budgetSpent(budget, transactions, 1405, 9))
        assertEquals(
            FinanceLogic.BudgetStatus.OK,
            FinanceLogic.budgetStatus(799, 1000),
        )
        assertEquals(
            FinanceLogic.BudgetStatus.WARNING,
            FinanceLogic.budgetStatus(800, 1000),
        )
        assertEquals(
            FinanceLogic.BudgetStatus.OVER,
            FinanceLogic.budgetStatus(1001, 1000),
        )
    }

    @Test
    fun `recurring next due handles month ends and Jalali months`() {
        fun rule(calendar: String, frequency: String) = RecurringEntity(
            name = "Rent",
            type = "EXPENSE",
            amountMinor = 100,
            currency = "IRR",
            accountId = 1,
            categoryId = 1,
            frequency = frequency,
            nextDueEpochDay = 0,
            calendar = calendar,
        )
        assertEquals(
            LocalDate.of(2026, 2, 28),
            FinanceLogic.nextDue(rule("gregorian", "MONTHLY"), LocalDate.of(2026, 1, 31)),
        )
        // 31 Shahrivar 1405 = 2026-09-22; +1 Jalali month = 30 Mehr = 2026-10-22.
        assertEquals(
            LocalDate.of(2026, 10, 22),
            FinanceLogic.nextDue(rule("jalali", "MONTHLY"), LocalDate.of(2026, 9, 22)),
        )
        assertEquals(
            LocalDate.of(2026, 12, 20),
            FinanceLogic.nextDue(rule("jalali", "WEEKLY"), LocalDate.of(2026, 12, 13)),
        )
        assertEquals(
            LocalDate.of(2026, 12, 10),
            FinanceLogic.reminderDate(LocalDate.of(2026, 12, 13), 3),
        )
    }

    @Test
    fun `goal debt and installment progress`() {
        val goal = GoalEntity(1, "Trip", 1000, 250, "IRR")
        assertEquals(0.25f, FinanceLogic.goalProgress(goal))
        val debt = DebtEntity(
            id = 1,
            person = "Sara",
            direction = "I_OWE",
            amountMinor = 1200,
            paidMinor = 300,
            currency = "IRR",
            startEpochDay = LocalDate.of(2026, 1, 31).toEpochDay(),
            installmentCount = 3,
            installmentAmountMinor = 400,
            paidInstallments = 0,
            calendar = "gregorian",
        )
        assertEquals(900L, FinanceLogic.debtRemaining(debt))
        assertEquals(
            listOf(
                LocalDate.of(2026, 1, 31),
                LocalDate.of(2026, 2, 28),
                LocalDate.of(2026, 3, 31),
            ),
            FinanceLogic.installmentSchedule(debt),
        )
    }

    @Test
    fun `split rounding loses no minor units and balances settle`() {
        val shares = FinanceLogic.equalShares(100, listOf(1L, 2L, 3L))
        assertEquals(100L, shares.values.sum())
        assertEquals(mapOf(1L to 34L, 2L to 33L, 3L to 33L), shares)
        val split = SplitExpenseEntity(1, "Dinner", 100, "IRR", 1, 0)
        val shareEntities = shares.map { (person, share) ->
            SplitShareEntity(splitId = 1, personId = person, shareMinor = share)
        }
        val balances = FinanceLogic.splitBalances(listOf(split), shareEntities)
        assertEquals(66L, balances[1L to "IRR"])
        assertEquals(-33L, balances[2L to "IRR"])
        assertEquals(
            emptyMap<Pair<Long, String>, Long>(),
            FinanceLogic.splitBalances(
                listOf(split.copy(settled = true)),
                shareEntities,
            ),
        )
    }

    @Test
    fun `reports aggregate per currency and calendar month`() {
        val transactions = listOf(
            tx("INCOME", 1000, category = 2, date = LocalDate.of(2026, 12, 13)),
            tx("EXPENSE", 400, date = LocalDate.of(2026, 12, 13)),
            tx("EXPENSE", 100, date = LocalDate.of(2026, 11, 25)),
            tx("EXPENSE", 999, currency = "USD", date = LocalDate.of(2026, 12, 13)),
            tx("TRANSFER", 500, destination = 2, category = null),
        )
        val from = LocalDate.of(2026, 11, 1).toEpochDay()
        val to = LocalDate.of(2026, 12, 31).toEpochDay()
        val jalali = FinanceLogic.reportByMonth(
            transactions, "IRR", AppCalendar.JALALI, from, to,
        )
        // Both November 25 and December 13, 2026 fall in Azar 1405.
        assertEquals(1, jalali.size)
        assertEquals(1405 to 9, jalali.first().year to jalali.first().month)
        assertEquals(1000L, jalali.first().income)
        assertEquals(500L, jalali.first().expense)
        assertEquals(
            500L,
            FinanceLogic.reportByCategory(transactions, "IRR", from, to)[1L],
        )
        assertEquals(
            1000L to 500L,
            FinanceLogic.reportByAccount(transactions, "IRR", from, to)[1L],
        )
        assertEquals(0.5f, FinanceLogic.chartFraction(50, 100))
        assertEquals(0f, FinanceLogic.chartFraction(50, 0))
    }

    @Test
    fun `uncategorized expenses reconcile with period totals`() {
        val date = LocalDate.of(2026, 12, 13)
        val day = date.toEpochDay()
        val transactions = listOf(
            tx("EXPENSE", 400, date = date),
            tx("EXPENSE", 100, category = null, date = date),
            tx("EXPENSE", 20, date = date.minusDays(1)),
            tx("EXPENSE", 200, currency = "USD", date = date),
            tx("TRANSFER", 300, destination = 2, category = null, date = date),
        )
        val categories = FinanceLogic.reportByCategory(transactions, "IRR", day, day)
        assertEquals(100L, categories[null])
        val month = FinanceLogic.reportByMonth(
            transactions, "IRR", AppCalendar.GREGORIAN, day, day,
        ).single()
        assertEquals(month.expense, categories.values.sum())
        assertEquals(500L, month.expense)
    }

    @Test
    fun `money parsing and formatting per currency`() {
        assertEquals(12500L, Money.parseToMinor("۱۲,۵۰۰", "IRR"))
        assertEquals(1250L, Money.parseToMinor("12.50", "USD"))
        assertNull(Money.parseToMinor("12.345", "USD"))
        assertNull(Money.parseToMinor("abc", "USD"))
        assertEquals("12.50", Money.minorToPlain(1250, "USD"))
        assertEquals(
            "1,250 IRR",
            Money.format(1250, "IRR", AppLanguage.ENGLISH, listOf(Locale.ENGLISH)),
        )
        assertTrue(
            Money.format(1250, "IRR", AppLanguage.PERSIAN, listOf(Locale.ENGLISH))
                .contains("۱"),
        )
    }
}
