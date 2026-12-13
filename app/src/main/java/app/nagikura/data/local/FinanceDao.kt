// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {
    @Query("SELECT * FROM accounts ORDER BY archived, name")
    fun accounts(): Flow<List<AccountEntity>>

    @Insert suspend fun insertAccount(account: AccountEntity): Long
    @Update suspend fun updateAccount(account: AccountEntity)
    @Delete suspend fun deleteAccount(account: AccountEntity)

    @Query("SELECT * FROM categories ORDER BY kind, sortOrder, id")
    fun categories(): Flow<List<CategoryEntity>>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun categoryCount(): Int

    @Insert suspend fun insertCategory(category: CategoryEntity): Long
    @Insert suspend fun insertCategories(categories: List<CategoryEntity>)
    @Update suspend fun updateCategory(category: CategoryEntity)
    @Delete suspend fun deleteCategory(category: CategoryEntity)

    @Query("SELECT * FROM transactions ORDER BY dateEpochDay DESC, id DESC")
    fun transactions(): Flow<List<TransactionEntity>>

    @Insert suspend fun insertTransaction(transaction: TransactionEntity): Long
    @Update suspend fun updateTransaction(transaction: TransactionEntity)
    @Delete suspend fun deleteTransaction(transaction: TransactionEntity)

    @Query("SELECT * FROM budgets ORDER BY currency, id")
    fun budgets(): Flow<List<BudgetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(budget: BudgetEntity): Long

    @Update suspend fun updateBudget(budget: BudgetEntity)
    @Delete suspend fun deleteBudget(budget: BudgetEntity)

    @Query("SELECT * FROM recurring_rules ORDER BY nextDueEpochDay")
    fun recurring(): Flow<List<RecurringEntity>>

    @Insert suspend fun insertRecurring(rule: RecurringEntity): Long
    @Update suspend fun updateRecurring(rule: RecurringEntity)
    @Delete suspend fun deleteRecurring(rule: RecurringEntity)

    @Query("SELECT * FROM savings_goals ORDER BY id")
    fun goals(): Flow<List<GoalEntity>>

    @Insert suspend fun insertGoal(goal: GoalEntity): Long
    @Update suspend fun updateGoal(goal: GoalEntity)
    @Delete suspend fun deleteGoal(goal: GoalEntity)

    @Query("SELECT * FROM debts ORDER BY startEpochDay DESC, id DESC")
    fun debts(): Flow<List<DebtEntity>>

    @Insert suspend fun insertDebt(debt: DebtEntity): Long
    @Update suspend fun updateDebt(debt: DebtEntity)
    @Delete suspend fun deleteDebt(debt: DebtEntity)

    @Query(
        """
        UPDATE debts SET paidMinor = paidMinor + :amountMinor,
            paidInstallments = CASE WHEN installmentAmountMinor > 0
                THEN MIN(installmentCount, (paidMinor + :amountMinor) / installmentAmountMinor)
                ELSE paidInstallments END
        WHERE id = :id AND :amountMinor > 0 AND :amountMinor <= amountMinor - paidMinor
        """,
    )
    suspend fun recordDebtPayment(id: Long, amountMinor: Long): Int

    @Query("SELECT * FROM people ORDER BY name")
    fun people(): Flow<List<PersonEntity>>

    @Insert suspend fun insertPerson(person: PersonEntity): Long
    @Delete suspend fun deletePerson(person: PersonEntity)

    @Query("SELECT * FROM split_expenses ORDER BY dateEpochDay DESC, id DESC")
    fun splits(): Flow<List<SplitExpenseEntity>>

    @Query("SELECT * FROM split_shares")
    fun splitShares(): Flow<List<SplitShareEntity>>

    @Insert suspend fun insertSplit(split: SplitExpenseEntity): Long
    @Insert suspend fun insertSplitShares(shares: List<SplitShareEntity>)
    @Update suspend fun updateSplit(split: SplitExpenseEntity)
    @Query("UPDATE split_shares SET settled = 1 WHERE splitId = :splitId")
    suspend fun settleSplitShares(splitId: Long)

    @Query("SELECT * FROM sms_drafts ORDER BY receivedAtMillis DESC")
    fun smsDrafts(): Flow<List<SmsDraftEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSmsDraft(draft: SmsDraftEntity): Long

    @Update suspend fun updateSmsDraft(draft: SmsDraftEntity)
    @Delete suspend fun deleteSmsDraft(draft: SmsDraftEntity)

    @Query("SELECT * FROM sms_drafts WHERE id = :id")
    suspend fun smsDraft(id: Long): SmsDraftEntity?

    @Query("SELECT * FROM accounts WHERE archived = 0 AND currency = :currency ORDER BY id LIMIT 2")
    suspend fun quickAddAccounts(currency: String): List<AccountEntity>

    @Query("""
        SELECT EXISTS(SELECT 1 FROM transactions WHERE type = :type AND currency = :currency
            AND amountMinor = :amount AND dateEpochDay = :day)
    """)
    suspend fun hasSmsMatch(type: String, currency: String, amount: Long, day: Long): Boolean

    @Query("""
        SELECT EXISTS(SELECT 1 FROM sms_drafts
            WHERE receivedAtMillis = :received AND fingerprint = :fingerprint)
    """)
    suspend fun hasSmsDraft(received: Long, fingerprint: String): Boolean

    @Transaction
    suspend fun saveSmsDraft(
        id: Long,
        accountId: Long,
        categoryId: Long?,
        amount: Long,
        day: Long,
        quickAdd: Boolean = false,
        expectedFingerprint: String? = null,
    ): Boolean {
        val draft = smsDraft(id) ?: return false
        if (expectedFingerprint != null && expectedFingerprint != draft.fingerprint) return false
        if (amount <= 0 || draft.type !in setOf("INCOME", "EXPENSE")) return false
        val account = allAccounts().firstOrNull { it.id == accountId } ?: return false
        if (account.archived || account.currency != draft.currency) return false
        if (categoryId != null && allCategories().none {
            it.id == categoryId && !it.archived && it.kind == draft.type
        }) return false
        if (quickAdd) {
            val eligible = quickAddAccounts(draft.currency).singleOrNull()?.id == accountId
            if (!eligible || draft.duplicate || hasSmsMatch(draft.type, draft.currency, amount, day)) {
                return false
            }
        }
        insertTransaction(
            TransactionEntity(
                type = draft.type,
                amountMinor = amount,
                currency = draft.currency,
                accountId = accountId,
                categoryId = categoryId,
                dateEpochDay = day,
                note = draft.bank,
            ),
        )
        deleteSmsDraft(draft)
        return true
    }

    @Query("SELECT fingerprint FROM sms_drafts")
    suspend fun smsFingerprints(): List<String>

    // One-shot reads for backup export.
    @Query("SELECT * FROM accounts") suspend fun allAccounts(): List<AccountEntity>
    @Query("SELECT * FROM categories") suspend fun allCategories(): List<CategoryEntity>
    @Query("SELECT * FROM transactions") suspend fun allTransactions(): List<TransactionEntity>
    @Query("SELECT * FROM budgets") suspend fun allBudgets(): List<BudgetEntity>
    @Query("SELECT * FROM recurring_rules") suspend fun allRecurring(): List<RecurringEntity>
    @Query("SELECT * FROM savings_goals") suspend fun allGoals(): List<GoalEntity>
    @Query("SELECT * FROM debts") suspend fun allDebts(): List<DebtEntity>
    @Query("SELECT * FROM people") suspend fun allPeople(): List<PersonEntity>
    @Query("SELECT * FROM split_expenses") suspend fun allSplits(): List<SplitExpenseEntity>
    @Query("SELECT * FROM split_shares") suspend fun allSplitShares(): List<SplitShareEntity>
    @Query("SELECT * FROM sms_drafts") suspend fun allSmsDrafts(): List<SmsDraftEntity>

    @Query("DELETE FROM split_shares") suspend fun clearSplitShares()
    @Query("DELETE FROM split_expenses") suspend fun clearSplits()
    @Query("DELETE FROM sms_drafts") suspend fun clearSmsDrafts()
    @Query("DELETE FROM transactions") suspend fun clearTransactions()
    @Query("DELETE FROM budgets") suspend fun clearBudgets()
    @Query("DELETE FROM recurring_rules") suspend fun clearRecurring()
    @Query("DELETE FROM savings_goals") suspend fun clearGoals()
    @Query("DELETE FROM debts") suspend fun clearDebts()
    @Query("DELETE FROM people") suspend fun clearPeople()
    @Query("DELETE FROM categories") suspend fun clearCategories()
    @Query("DELETE FROM accounts") suspend fun clearAccounts()

    @Insert suspend fun insertAccounts(items: List<AccountEntity>)
    @Insert suspend fun insertTransactions(items: List<TransactionEntity>)
    @Insert suspend fun insertBudgets(items: List<BudgetEntity>)
    @Insert suspend fun insertRecurringRules(items: List<RecurringEntity>)
    @Insert suspend fun insertGoals(items: List<GoalEntity>)
    @Insert suspend fun insertDebts(items: List<DebtEntity>)
    @Insert suspend fun insertPeople(items: List<PersonEntity>)
    @Insert suspend fun insertSplits(items: List<SplitExpenseEntity>)
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSmsDrafts(items: List<SmsDraftEntity>)
}
