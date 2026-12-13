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
import app.nagikura.date.JalaliDate
import app.nagikura.date.toJalaliDate
import java.time.LocalDate

object FinanceLogic {

    /** Balance of one account: opening plus income, minus expense, transfers both ways. */
    fun accountBalance(account: AccountEntity, transactions: List<TransactionEntity>): Long {
        var balance = account.openingBalanceMinor
        transactions.forEach { tx ->
            when (tx.type) {
                TransactionType.INCOME.name ->
                    if (tx.accountId == account.id) balance += tx.amountMinor
                TransactionType.EXPENSE.name ->
                    if (tx.accountId == account.id) balance -= tx.amountMinor
                TransactionType.TRANSFER.name -> {
                    if (tx.accountId == account.id) balance -= tx.amountMinor
                    if (tx.destinationAccountId == account.id) balance += tx.amountMinor
                }
            }
        }
        return balance
    }

    /** Totals keyed by currency. Currencies are never mixed or converted. */
    fun totalsPerCurrency(
        accounts: List<AccountEntity>,
        transactions: List<TransactionEntity>,
    ): Map<String, Long> = accounts
        .filter { !it.archived }
        .groupBy { it.currency }
        .mapValues { (_, group) -> group.sumOf { accountBalance(it, transactions) } }

    /** Null when valid, otherwise a short reason key for the UI. */
    fun validateTransaction(
        type: TransactionType,
        amountMinor: Long,
        account: AccountEntity?,
        destination: AccountEntity?,
        category: CategoryEntity?,
    ): String? = when {
        account == null -> "account"
        amountMinor <= 0 -> "amount"
        type == TransactionType.TRANSFER && destination == null -> "destination"
        type == TransactionType.TRANSFER && destination?.id == account.id -> "destination"
        type == TransactionType.TRANSFER &&
            destination?.currency != account.currency -> "cross_currency"
        type != TransactionType.TRANSFER && category == null -> "category"
        type == TransactionType.INCOME && category?.kind != "INCOME" -> "category"
        type == TransactionType.EXPENSE && category?.kind != "EXPENSE" -> "category"
        else -> null
    }

    data class TransactionFilter(
        val query: String = "",
        val type: String? = null,
        val accountId: Long? = null,
        val categoryId: Long? = null,
        val currency: String? = null,
        val fromEpochDay: Long? = null,
        val toEpochDay: Long? = null,
    )

    fun filterTransactions(
        transactions: List<TransactionEntity>,
        accounts: List<AccountEntity>,
        categories: List<CategoryEntity>,
        categoryDisplayName: (CategoryEntity) -> String,
        filter: TransactionFilter,
    ): List<TransactionEntity> {
        val accountNames = accounts.associate { it.id to it.name }
        val categoryNames = categories.associate { it.id to categoryDisplayName(it) }
        val query = normalizeSearch(filter.query)
        return transactions.filter { tx ->
            (filter.type == null || tx.type == filter.type) &&
                (filter.accountId == null || tx.accountId == filter.accountId ||
                    tx.destinationAccountId == filter.accountId) &&
                (filter.categoryId == null || tx.categoryId == filter.categoryId) &&
                (filter.currency == null || tx.currency == filter.currency) &&
                (filter.fromEpochDay == null || tx.dateEpochDay >= filter.fromEpochDay) &&
                (filter.toEpochDay == null || tx.dateEpochDay <= filter.toEpochDay) &&
                (query.isEmpty() ||
                    normalizeSearch(tx.note).contains(query) ||
                    normalizeSearch(accountNames[tx.accountId] ?: "").contains(query) ||
                    normalizeSearch(
                        tx.destinationAccountId?.let { accountNames[it] } ?: "",
                    ).contains(query) ||
                    normalizeSearch(
                        tx.categoryId?.let { categoryNames[it] } ?: "",
                    ).contains(query))
        }
    }

    /** Search folding: case, Persian/Arabic digits and Arabic-keyboard letters. */
    fun normalizeSearch(text: String): String = Money.normalizeDigits(text)
        .lowercase()
        .replace('ي', 'ی')
        .replace('ك', 'ک')
        .trim()

    /** Year-month of a date in the chosen calendar, as (year, month). */
    fun calendarMonth(date: LocalDate, calendar: AppCalendar): Pair<Int, Int> =
        when (calendar) {
            AppCalendar.JALALI -> date.toJalaliDate().let { it.year to it.month }
            AppCalendar.GREGORIAN -> date.year to date.monthValue
        }

    /** Inclusive epoch-day range covering one calendar month. */
    fun monthRange(year: Int, month: Int, calendar: AppCalendar): LongRange =
        when (calendar) {
            AppCalendar.JALALI -> {
                val first = JalaliDate(year, month, 1).toGregorian()
                val last = JalaliDate(year, month, JalaliDate.lengthOfMonth(year, month))
                    .toGregorian()
                first.toEpochDay()..last.toEpochDay()
            }
            AppCalendar.GREGORIAN -> {
                val first = LocalDate.of(year, month, 1)
                first.toEpochDay()..first.plusMonths(1).minusDays(1).toEpochDay()
            }
        }

    /** Expenses counted toward a budget in one calendar month. */
    fun budgetSpent(
        budget: BudgetEntity,
        transactions: List<TransactionEntity>,
        year: Int,
        month: Int,
    ): Long {
        val calendar = AppCalendar.fromStored(budget.calendar) ?: AppCalendar.GREGORIAN
        val range = monthRange(year, month, calendar)
        return transactions
            .filter {
                it.type == TransactionType.EXPENSE.name &&
                    it.categoryId == budget.categoryId &&
                    it.currency == budget.currency &&
                    it.dateEpochDay in range
            }
            .sumOf { it.amountMinor }
    }

    enum class BudgetStatus { OK, WARNING, OVER }

    fun budgetStatus(spentMinor: Long, limitMinor: Long): BudgetStatus = when {
        limitMinor <= 0 -> BudgetStatus.OVER
        spentMinor > limitMinor -> BudgetStatus.OVER
        spentMinor * 100 >= limitMinor * 80 -> BudgetStatus.WARNING
        else -> BudgetStatus.OK
    }

    fun progressFraction(doneMinor: Long, targetMinor: Long): Float =
        if (targetMinor <= 0) 0f else (doneMinor.toFloat() / targetMinor).coerceIn(0f, 1f)

    fun progressPercent(doneMinor: Long, targetMinor: Long): Int =
        if (targetMinor <= 0) 0 else ((doneMinor * 100) / targetMinor).toInt()

    /** Next due date after [from], honouring the rule calendar's month lengths. */
    fun nextDue(rule: RecurringEntity, from: LocalDate): LocalDate {
        val calendar = AppCalendar.fromStored(rule.calendar) ?: AppCalendar.GREGORIAN
        return when (rule.frequency) {
            "WEEKLY" -> from.plusWeeks(1)
            "YEARLY" -> when (calendar) {
                AppCalendar.JALALI -> from.toJalaliDate().plusMonths(12).toGregorian()
                AppCalendar.GREGORIAN -> from.plusYears(1)
            }
            else -> when (calendar) {
                AppCalendar.JALALI -> from.toJalaliDate().plusMonths(1).toGregorian()
                AppCalendar.GREGORIAN -> from.plusMonths(1)
            }
        }
    }

    /** When to remind: [daysBefore] days before due, at 09:00 local. */
    fun reminderDate(due: LocalDate, daysBefore: Int): LocalDate =
        due.minusDays(daysBefore.coerceAtLeast(0).toLong())

    fun goalProgress(goal: GoalEntity): Float =
        progressFraction(goal.savedMinor, goal.targetMinor)

    data class LoanBalances(val toRepay: Long = 0, val toReceive: Long = 0)

    fun loanBalances(debts: List<DebtEntity>): Map<String, LoanBalances> =
        debts.filter { debtRemaining(it) > 0 && it.direction in listOf("I_OWE", "OWES_ME") }
            .groupBy { it.currency }
            .mapValues { (_, rows) ->
                LoanBalances(
                    rows.filter { it.direction == "I_OWE" }.sumOf(::debtRemaining),
                    rows.filter { it.direction == "OWES_ME" }.sumOf(::debtRemaining),
                )
            }

    fun debtPaymentFits(debt: DebtEntity, amount: Long): Boolean =
        amount > 0 && amount <= debtRemaining(debt)

    fun debtRemaining(debt: DebtEntity): Long =
        (debt.amountMinor - debt.paidMinor).coerceAtLeast(0)

    /** Installment due dates from the start, monthly in the debt calendar. */
    fun installmentSchedule(debt: DebtEntity): List<LocalDate> {
        if (debt.installmentCount <= 0) return emptyList()
        val calendar = AppCalendar.fromStored(debt.calendar) ?: AppCalendar.GREGORIAN
        val start = LocalDate.ofEpochDay(debt.startEpochDay)
        return List(debt.installmentCount) { index ->
            when (calendar) {
                AppCalendar.JALALI ->
                    start.toJalaliDate().plusMonths(index.toLong()).toGregorian()
                AppCalendar.GREGORIAN -> start.plusMonths(index.toLong())
            }
        }
    }

    /**
     * Equal split with no lost minor units: the remainder goes one unit at a time
     * to the first participants.
     */
    fun equalShares(totalMinor: Long, participantIds: List<Long>): Map<Long, Long> {
        if (participantIds.isEmpty()) return emptyMap()
        val base = totalMinor / participantIds.size
        var remainder = totalMinor - base * participantIds.size
        return participantIds.associateWith {
            val extra = if (remainder > 0) 1L else 0L
            if (remainder > 0) remainder--
            base + extra
        }
    }

    /**
     * Net balance per person per currency from unsettled splits. Positive means the
     * person is owed money; the payer fronted the total.
     */
    fun splitBalances(
        splits: List<SplitExpenseEntity>,
        shares: List<SplitShareEntity>,
    ): Map<Pair<Long, String>, Long> {
        val balances = mutableMapOf<Pair<Long, String>, Long>()
        val sharesBySplit = shares.groupBy { it.splitId }
        splits.filter { !it.settled }.forEach { split ->
            val splitShares = sharesBySplit[split.id].orEmpty().filter { !it.settled }
            splitShares.forEach { share ->
                if (share.personId != split.payerPersonId) {
                    val debtorKey = share.personId to split.currency
                    balances[debtorKey] = (balances[debtorKey] ?: 0) - share.shareMinor
                    val payerKey = split.payerPersonId to split.currency
                    balances[payerKey] = (balances[payerKey] ?: 0) + share.shareMinor
                }
            }
        }
        return balances.filterValues { it != 0L }
    }

    data class MonthTotals(val year: Int, val month: Int, val income: Long, val expense: Long)

    fun reportByMonth(
        transactions: List<TransactionEntity>,
        currency: String,
        calendar: AppCalendar,
        fromEpochDay: Long,
        toEpochDay: Long,
    ): List<MonthTotals> = transactions
        .filter {
            it.currency == currency && it.dateEpochDay in fromEpochDay..toEpochDay &&
                it.type != TransactionType.TRANSFER.name
        }
        .groupBy { calendarMonth(LocalDate.ofEpochDay(it.dateEpochDay), calendar) }
        .map { (yearMonth, group) ->
            MonthTotals(
                year = yearMonth.first,
                month = yearMonth.second,
                income = group.filter { it.type == "INCOME" }.sumOf { it.amountMinor },
                expense = group.filter { it.type == "EXPENSE" }.sumOf { it.amountMinor },
            )
        }
        .sortedWith(compareBy({ it.year }, { it.month }))

    fun reportByCategory(
        transactions: List<TransactionEntity>,
        currency: String,
        fromEpochDay: Long,
        toEpochDay: Long,
    ): Map<Long?, Long> = transactions
        .filter {
            it.currency == currency && it.dateEpochDay in fromEpochDay..toEpochDay &&
                it.type == TransactionType.EXPENSE.name
        }
        .groupBy { it.categoryId }
        .mapValues { (_, group) -> group.sumOf { it.amountMinor } }

    fun reportByAccount(
        transactions: List<TransactionEntity>,
        currency: String,
        fromEpochDay: Long,
        toEpochDay: Long,
    ): Map<Long, Pair<Long, Long>> = transactions
        .filter {
            it.currency == currency && it.dateEpochDay in fromEpochDay..toEpochDay &&
                it.type != TransactionType.TRANSFER.name
        }
        .groupBy { it.accountId }
        .mapValues { (_, group) ->
            group.filter { it.type == "INCOME" }.sumOf { it.amountMinor } to
                group.filter { it.type == "EXPENSE" }.sumOf { it.amountMinor }
        }

    /** Bar height fraction for chart scaling; empty data scales to zero. */
    fun chartFraction(value: Long, maxValue: Long): Float =
        if (maxValue <= 0) 0f else (value.toFloat() / maxValue).coerceIn(0f, 1f)
}
