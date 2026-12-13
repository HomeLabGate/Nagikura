// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FinanceDaoTest {
    private lateinit var database: NagikuraDatabase
    private lateinit var dao: FinanceDao

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, NagikuraDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.financeDao()
    }

    @After
    fun tearDown() = database.close()

    @Test
    fun accountCategoryTransactionCrudAndArchive() = runBlocking {
        val accountId = dao.insertAccount(
            AccountEntity(name = "Cash", type = "CASH", currency = "IRR", openingBalanceMinor = 100),
        )
        val categoryId = dao.insertCategory(
            CategoryEntity(nameKey = "cat_food", kind = "EXPENSE"),
        )
        val txId = dao.insertTransaction(
            TransactionEntity(
                type = "EXPENSE",
                amountMinor = 40,
                currency = "IRR",
                accountId = accountId,
                categoryId = categoryId,
                dateEpochDay = 20000,
            ),
        )
        assertEquals(1, dao.transactions().first().size)
        dao.updateAccount(dao.accounts().first().first().copy(archived = true))
        assertTrue(dao.accounts().first().first().archived)
        // Archived accounts keep their history.
        assertEquals(1, dao.transactions().first().size)
        dao.deleteTransaction(dao.transactions().first().first { it.id == txId })
        assertEquals(0, dao.transactions().first().size)
    }

    @Test
    fun budgetUniquePerCategoryCurrencyMonthAndSmsDraftDedupe() = runBlocking {
        val categoryId = dao.insertCategory(
            CategoryEntity(nameKey = "cat_food", kind = "EXPENSE"),
        )
        dao.upsertBudget(BudgetEntity(0, categoryId, "IRR", 1000, 1405, 9, "jalali"))
        dao.upsertBudget(BudgetEntity(0, categoryId, "IRR", 2000, 1405, 9, "jalali"))
        assertEquals(1, dao.budgets().first().size)
        assertEquals(2000L, dao.budgets().first().first().monthlyLimitMinor)

        val draft = SmsDraftEntity(
            sender = "BankMellat",
            bank = "Mellat",
            type = "EXPENSE",
            amountMinor = 100,
            currency = "IRR",
            dateEpochDay = 20000,
            receivedAtMillis = 1,
            fingerprint = "synthetic-fingerprint",
        )
        assertTrue(dao.insertSmsDraft(draft) > 0)
        assertEquals(-1L, dao.insertSmsDraft(draft))
        assertEquals(1, dao.smsDrafts().first().size)
    }

    @Test
    fun goalDebtSplitRoundTrip() = runBlocking {
        dao.insertGoal(GoalEntity(name = "Trip", targetMinor = 1000, currency = "IRR"))
        dao.insertDebt(
            DebtEntity(
                person = "Sara",
                direction = "I_OWE",
                amountMinor = 500,
                currency = "IRR",
                startEpochDay = 20000,
                calendar = "jalali",
            ),
        )
        val personId = dao.insertPerson(PersonEntity(name = "Sara"))
        val splitId = dao.insertSplit(
            SplitExpenseEntity(
                title = "Dinner",
                totalMinor = 100,
                currency = "IRR",
                payerPersonId = personId,
                dateEpochDay = 20000,
            ),
        )
        dao.insertSplitShares(
            listOf(SplitShareEntity(splitId = splitId, personId = personId, shareMinor = 100)),
        )
        assertEquals(1, dao.goals().first().size)
        assertEquals(1, dao.debts().first().size)
        assertEquals(1, dao.splitShares().first().size)
    }
}
