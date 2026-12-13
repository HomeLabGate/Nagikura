// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.finance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import app.nagikura.data.local.AccountEntity
import app.nagikura.data.local.BudgetEntity
import app.nagikura.data.local.CategoryEntity
import app.nagikura.data.local.DebtEntity
import app.nagikura.data.local.FinanceDao
import app.nagikura.data.local.GoalEntity
import app.nagikura.data.local.PersonEntity
import app.nagikura.data.local.RecurringEntity
import app.nagikura.data.local.SmsDraftEntity
import app.nagikura.data.local.SplitExpenseEntity
import app.nagikura.data.local.SplitShareEntity
import app.nagikura.data.local.TransactionEntity
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FinanceState(
    val accounts: List<AccountEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val budgets: List<BudgetEntity> = emptyList(),
    val recurring: List<RecurringEntity> = emptyList(),
    val goals: List<GoalEntity> = emptyList(),
    val debts: List<DebtEntity> = emptyList(),
    val people: List<PersonEntity> = emptyList(),
    val splits: List<SplitExpenseEntity> = emptyList(),
    val splitShares: List<SplitShareEntity> = emptyList(),
    val smsDrafts: List<SmsDraftEntity> = emptyList(),
)

class FinanceViewModel(private val dao: FinanceDao) : ViewModel() {

    val state: StateFlow<FinanceState> = combine(
        dao.accounts(),
        dao.categories(),
        dao.transactions(),
        dao.budgets(),
        dao.recurring(),
        dao.goals(),
        dao.debts(),
        dao.people(),
        dao.splits(),
        dao.splitShares(),
        dao.smsDrafts(),
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        FinanceState(
            accounts = values[0] as List<AccountEntity>,
            categories = values[1] as List<CategoryEntity>,
            transactions = values[2] as List<TransactionEntity>,
            budgets = values[3] as List<BudgetEntity>,
            recurring = values[4] as List<RecurringEntity>,
            goals = values[5] as List<GoalEntity>,
            debts = values[6] as List<DebtEntity>,
            people = values[7] as List<PersonEntity>,
            splits = values[8] as List<SplitExpenseEntity>,
            splitShares = values[9] as List<SplitShareEntity>,
            smsDrafts = values[10] as List<SmsDraftEntity>,
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, FinanceState())

    init {
        viewModelScope.launch {
            if (dao.categoryCount() == 0) dao.insertCategories(DefaultCategories.seed())
        }
    }

    fun saveAccount(account: AccountEntity) = viewModelScope.launch {
        if (account.id == 0L) dao.insertAccount(account) else dao.updateAccount(account)
    }

    fun archiveAccount(account: AccountEntity, archived: Boolean) = viewModelScope.launch {
        dao.updateAccount(account.copy(archived = archived))
    }

    fun saveCategory(category: CategoryEntity) = viewModelScope.launch {
        if (category.id == 0L) dao.insertCategory(category) else dao.updateCategory(category)
    }

    fun moveCategory(category: CategoryEntity, direction: Int) = viewModelScope.launch {
        val siblings = state.value.categories
            .filter { it.kind == category.kind }
            .sortedWith(compareBy({ it.sortOrder }, { it.id }))
        val index = siblings.indexOfFirst { it.id == category.id }
        val target = index + direction
        if (index < 0 || target !in siblings.indices) return@launch
        val other = siblings[target]
        dao.updateCategory(category.copy(sortOrder = other.sortOrder))
        dao.updateCategory(other.copy(sortOrder = category.sortOrder))
    }

    fun saveTransaction(transaction: TransactionEntity) = viewModelScope.launch {
        if (transaction.id == 0L) {
            dao.insertTransaction(transaction)
        } else {
            dao.updateTransaction(transaction)
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) = viewModelScope.launch {
        dao.deleteTransaction(transaction)
    }

    fun saveBudget(budget: BudgetEntity) = viewModelScope.launch {
        if (budget.id == 0L) dao.upsertBudget(budget) else dao.updateBudget(budget)
    }

    fun deleteBudget(budget: BudgetEntity) = viewModelScope.launch { dao.deleteBudget(budget) }

    fun saveRecurring(rule: RecurringEntity) = viewModelScope.launch {
        if (rule.id == 0L) dao.insertRecurring(rule) else dao.updateRecurring(rule)
    }

    fun deleteRecurring(rule: RecurringEntity) = viewModelScope.launch {
        dao.deleteRecurring(rule)
    }

    /** Marking paid creates the transaction and advances the next due date. */
    fun markRecurringPaid(rule: RecurringEntity) = viewModelScope.launch {
        val due = LocalDate.ofEpochDay(rule.nextDueEpochDay)
        dao.insertTransaction(
            TransactionEntity(
                type = rule.type,
                amountMinor = rule.amountMinor,
                currency = rule.currency,
                accountId = rule.accountId,
                categoryId = rule.categoryId,
                dateEpochDay = rule.nextDueEpochDay,
                note = rule.name,
            ),
        )
        val next = FinanceLogic.nextDue(rule, due)
        val ended = rule.endEpochDay != null && next.toEpochDay() > rule.endEpochDay
        dao.updateRecurring(
            rule.copy(nextDueEpochDay = next.toEpochDay(), active = !ended),
        )
    }

    fun saveGoal(goal: GoalEntity) = viewModelScope.launch {
        if (goal.id == 0L) dao.insertGoal(goal) else dao.updateGoal(goal)
    }

    fun addToGoal(goal: GoalEntity, amountMinor: Long) = viewModelScope.launch {
        dao.updateGoal(goal.copy(savedMinor = goal.savedMinor + amountMinor))
    }

    fun deleteGoal(goal: GoalEntity) = viewModelScope.launch { dao.deleteGoal(goal) }

    fun saveDebt(debt: DebtEntity) = viewModelScope.launch {
        if (debt.id == 0L) dao.insertDebt(debt) else dao.updateDebt(debt)
    }

    fun recordDebtPayment(debt: DebtEntity, amountMinor: Long) = viewModelScope.launch {
        val paidInstallments = if (debt.installmentAmountMinor > 0) {
            minOf(
                debt.installmentCount,
                ((debt.paidMinor + amountMinor) / debt.installmentAmountMinor).toInt(),
            )
        } else {
            debt.paidInstallments
        }
        dao.updateDebt(
            debt.copy(
                paidMinor = debt.paidMinor + amountMinor,
                paidInstallments = paidInstallments,
            ),
        )
    }

    fun deleteDebt(debt: DebtEntity) = viewModelScope.launch { dao.deleteDebt(debt) }

    fun savePerson(name: String) = viewModelScope.launch {
        dao.insertPerson(PersonEntity(name = name))
    }

    fun saveSplit(split: SplitExpenseEntity, shares: Map<Long, Long>) =
        viewModelScope.launch {
            val splitId = dao.insertSplit(split)
            dao.insertSplitShares(
                shares.map { (personId, share) ->
                    SplitShareEntity(splitId = splitId, personId = personId, shareMinor = share)
                },
            )
        }

    fun settleSplit(split: SplitExpenseEntity) = viewModelScope.launch {
        dao.settleSplitShares(split.id)
        dao.updateSplit(split.copy(settled = true))
    }

    fun dismissSmsDraft(draft: SmsDraftEntity) = viewModelScope.launch {
        dao.deleteSmsDraft(draft)
    }

    /** Confirming a draft is the only way it becomes a transaction. */
    fun confirmSmsDraft(draft: SmsDraftEntity, accountId: Long, categoryId: Long?) =
        viewModelScope.launch {
            dao.insertTransaction(
                TransactionEntity(
                    type = draft.type,
                    amountMinor = draft.amountMinor,
                    currency = draft.currency,
                    accountId = accountId,
                    categoryId = categoryId,
                    dateEpochDay = draft.dateEpochDay,
                    note = draft.bank,
                ),
            )
            dao.deleteSmsDraft(draft)
        }

    fun updateSmsDraft(draft: SmsDraftEntity) = viewModelScope.launch {
        dao.updateSmsDraft(draft)
    }
}

class FinanceViewModelFactory(
    private val dao: FinanceDao,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(FinanceViewModel::class.java)) {
            "Unsupported ViewModel type"
        }
        return FinanceViewModel(dao) as T
    }
}
