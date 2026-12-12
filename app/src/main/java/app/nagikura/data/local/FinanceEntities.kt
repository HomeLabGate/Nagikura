// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Account types from task 009. */
enum class AccountType { CASH, BANK_CARD, WALLET }

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String,
    val currency: String,
    val openingBalanceMinor: Long,
    val archived: Boolean = false,
)

/**
 * Default categories store a string key (nameKey) so they follow the UI language;
 * user-created or renamed categories store the typed name and clear the key.
 */
@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String = "",
    val nameKey: String? = null,
    val kind: String,
    val iconName: String? = null,
    val sortOrder: Int = 0,
    val archived: Boolean = false,
)

enum class TransactionType { INCOME, EXPENSE, TRANSFER }

@Entity(
    tableName = "transactions",
    indices = [Index("accountId"), Index("categoryId"), Index("dateEpochDay")],
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val amountMinor: Long,
    val currency: String,
    val accountId: Long,
    val categoryId: Long? = null,
    val destinationAccountId: Long? = null,
    val dateEpochDay: Long,
    val note: String = "",
)

@Entity(
    tableName = "budgets",
    indices = [Index(value = ["categoryId", "currency", "startYear", "startMonth"], unique = true)],
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: Long,
    val currency: String,
    val monthlyLimitMinor: Long,
    val startYear: Int,
    val startMonth: Int,
    val calendar: String,
)

@Entity(tableName = "recurring_rules")
data class RecurringEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String,
    val amountMinor: Long,
    val currency: String,
    val accountId: Long,
    val categoryId: Long? = null,
    val frequency: String,
    val nextDueEpochDay: Long,
    val endEpochDay: Long? = null,
    val calendar: String,
    val active: Boolean = true,
)

@Entity(tableName = "savings_goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val targetMinor: Long,
    val savedMinor: Long = 0,
    val currency: String,
    val accountId: Long? = null,
    val targetEpochDay: Long? = null,
)

@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val person: String,
    val direction: String,
    val amountMinor: Long,
    val paidMinor: Long = 0,
    val currency: String,
    val startEpochDay: Long,
    val installmentCount: Int = 0,
    val installmentAmountMinor: Long = 0,
    val paidInstallments: Int = 0,
    val calendar: String,
)

@Entity(tableName = "people")
data class PersonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
)

@Entity(tableName = "split_expenses")
data class SplitExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val totalMinor: Long,
    val currency: String,
    val payerPersonId: Long,
    val dateEpochDay: Long,
    val settled: Boolean = false,
)

@Entity(tableName = "split_shares", indices = [Index("splitId"), Index("personId")])
data class SplitShareEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val splitId: Long,
    val personId: Long,
    val shareMinor: Long,
    val settled: Boolean = false,
)

/** A parsed bank SMS waiting for the user. Never a transaction until confirmed. */
@Entity(tableName = "sms_drafts", indices = [Index("fingerprint", unique = true)])
data class SmsDraftEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String,
    val bank: String,
    val type: String,
    val amountMinor: Long,
    val currency: String,
    val accountHint: String? = null,
    val balanceMinor: Long? = null,
    val dateEpochDay: Long,
    val receivedAtMillis: Long,
    val fingerprint: String,
    val duplicate: Boolean = false,
)
