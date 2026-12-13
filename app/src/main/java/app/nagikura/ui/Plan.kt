// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.nagikura.R
import app.nagikura.data.local.BudgetEntity
import app.nagikura.data.local.GoalEntity
import app.nagikura.data.local.RecurringEntity
import app.nagikura.design.GlassMode
import app.nagikura.design.LocalNkTokens
import app.nagikura.design.NkButton
import app.nagikura.design.NkCard
import app.nagikura.design.NkEmptyState
import app.nagikura.design.NkListRow
import app.nagikura.design.NkSectionMenu
import app.nagikura.design.NkRouteFade
import app.nagikura.design.NkSpacing
import app.nagikura.design.NkSectionTitle
import app.nagikura.design.NkTextField
import app.nagikura.finance.FinanceLogic
import app.nagikura.finance.FinanceState
import app.nagikura.finance.FinanceViewModel
import app.nagikura.finance.Money
import java.time.LocalDate

@Composable
fun ProgressBar(fraction: Float, color: Color) {
    val tokens = LocalNkTokens.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(tokens.surfaceSecondary),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .height(10.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(color),
        )
    }
}

@Composable
fun PlanScreen(
    env: UiEnv,
    state: FinanceState,
    glassMode: GlassMode,
    viewModel: FinanceViewModel,
) {
    var section by rememberSaveable { mutableStateOf("budgets") }
    Column {
        Box(Modifier.padding(horizontal = NkSpacing.screenHorizontal.dp)) {
            NkSectionMenu(
                label = stringResource(R.string.choose_section),
                options = listOf(
                    "budgets" to stringResource(R.string.budgets_title),
                    "bills" to stringResource(R.string.recurring_title),
                    "goals" to stringResource(R.string.goals_title),
                ),
                selectedId = section,
                onSelect = { section = it },
            )
        }
        key(section) {
            NkRouteFade {
                ScreenColumn {
                    when (section) {
                        "bills" -> RecurringSection(env, state, glassMode, viewModel)
                        "goals" -> GoalsSection(env, state, glassMode, viewModel)
                        else -> BudgetsSection(env, state, glassMode, viewModel)
                    }
                }
            }
        }
    }
}

@Composable
private fun BudgetsSection(
    env: UiEnv,
    state: FinanceState,
    glassMode: GlassMode,
    viewModel: FinanceViewModel,
) {
    val tokens = LocalNkTokens.current
    var adding by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<BudgetEntity?>(null) }
    NkSectionTitle(stringResource(R.string.budgets_title))
    NkButton(
        text = stringResource(R.string.add_budget),
        onClick = { adding = true },
        modifier = Modifier.fillMaxWidth(),
    )
    if (state.budgets.isEmpty()) NkEmptyState(stringResource(R.string.empty_list))
    state.budgets.groupBy { it.currency }.forEach { (currency, budgets) ->
        NkSectionTitle(currency)
        budgets.forEach { budget ->
            val category = state.categories.firstOrNull { it.id == budget.categoryId }
            val budgetCalendar = app.nagikura.date.AppCalendar.fromStored(budget.calendar)
                ?: env.calendar
            val (year, month) = FinanceLogic.calendarMonth(
                LocalDate.now(),
                budgetCalendar,
            )
            val spent = FinanceLogic.budgetSpent(budget, state.transactions, year, month)
            val status = FinanceLogic.budgetStatus(spent, budget.monthlyLimitMinor)
            val statusText = stringResource(
                when (status) {
                    FinanceLogic.BudgetStatus.OK -> R.string.budget_ok
                    FinanceLogic.BudgetStatus.WARNING -> R.string.budget_warning
                    FinanceLogic.BudgetStatus.OVER -> R.string.budget_over
                },
            )
            val statusColor = when (status) {
                FinanceLogic.BudgetStatus.OK -> tokens.success
                FinanceLogic.BudgetStatus.WARNING -> tokens.warning
                FinanceLogic.BudgetStatus.OVER -> tokens.danger
            }
            NkCard(onClick = { editing = budget }) {
                Column {
                    Text(
                        text = category?.let { categoryDisplayName(it) } ?: "",
                        color = tokens.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(
                            R.string.budget_spent,
                            env.money(spent, currency),
                            env.money(budget.monthlyLimitMinor, currency),
                            env.digits(
                                FinanceLogic.progressPercent(
                                    spent,
                                    budget.monthlyLimitMinor,
                                ).toString(),
                            ),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ProgressBar(
                        FinanceLogic.progressFraction(spent, budget.monthlyLimitMinor),
                        statusColor,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    // Status in words and a symbol, never color alone.
                    Text(
                        text = when (status) {
                            FinanceLogic.BudgetStatus.OK -> "✓ $statusText"
                            FinanceLogic.BudgetStatus.WARNING -> "⚠ $statusText"
                            FinanceLogic.BudgetStatus.OVER -> "✕ $statusText"
                        },
                        color = statusColor,
                    )
                }
            }
        }
    }
    if (adding) {
        BudgetForm(env, state, glassMode, null, onDismiss = { adding = false }) { budget ->
            viewModel.saveBudget(budget)
            adding = false
        }
    }
    editing?.let { budget ->
        BudgetForm(
            env = env,
            state = state,
            glassMode = glassMode,
            existing = budget,
            onDismiss = { editing = null },
            onDelete = {
                viewModel.deleteBudget(budget)
                editing = null
            },
        ) { updated ->
            viewModel.saveBudget(updated)
            editing = null
        }
    }
}

@Composable
private fun BudgetForm(
    env: UiEnv,
    state: FinanceState,
    glassMode: GlassMode,
    existing: BudgetEntity?,
    onDismiss: () -> Unit,
    onDelete: (() -> Unit)? = null,
    onSave: (BudgetEntity) -> Unit,
) {
    val expenseCategories = state.categories.filter { it.kind == "EXPENSE" && !it.archived }
    var categoryId by remember {
        mutableStateOf(existing?.categoryId ?: expenseCategories.firstOrNull()?.id)
    }
    var currency by remember { mutableStateOf(existing?.currency ?: "IRR") }
    var limit by remember {
        mutableStateOf(
            existing?.let { Money.minorToPlain(it.monthlyLimitMinor, it.currency) } ?: "",
        )
    }
    val (nowYear, nowMonth) = FinanceLogic.calendarMonth(LocalDate.now(), env.calendar)
    var startMonth by remember {
        mutableStateOf(
            existing?.let { "${it.startYear}-${it.startMonth.toString().padStart(2, '0')}" }
                ?: "$nowYear-${nowMonth.toString().padStart(2, '0')}",
        )
    }
    var error by remember { mutableStateOf(false) }
    FormDialog(
        title = stringResource(
            if (existing == null) R.string.add_budget else R.string.edit_budget,
        ),
        glassMode = glassMode,
        onDismiss = onDismiss,
        errorText = if (error) stringResource(R.string.invalid_input) else null,
        onSave = {
            val code = currency.trim().uppercase()
            val limitMinor = Money.parseToMinor(limit, code)
            val parts = Money.normalizeDigits(startMonth).split("-")
            val year = parts.getOrNull(0)?.toIntOrNull()
            val month = parts.getOrNull(1)?.toIntOrNull()
            if (categoryId == null || !Money.isValidCurrency(code) ||
                limitMinor == null || limitMinor <= 0 ||
                year == null || month == null || month !in 1..12
            ) {
                error = true
            } else {
                onSave(
                    BudgetEntity(
                        id = existing?.id ?: 0,
                        categoryId = categoryId ?: 0,
                        currency = code,
                        monthlyLimitMinor = limitMinor,
                        startYear = year,
                        startMonth = month,
                        calendar = env.calendar.storedValue,
                    ),
                )
            }
        },
    ) {
        NkSectionTitle(stringResource(R.string.category))
        ChipSelector(
            options = expenseCategories.map {
                it.id.toString() to categoryDisplayName(it)
            },
            selectedId = categoryId?.toString(),
            onSelect = { categoryId = it.toLongOrNull() },
        )
        NkTextField(currency, { currency = it }, stringResource(R.string.currency))
        NkTextField(
            limit,
            { limit = it },
            stringResource(R.string.monthly_limit),
            keyboardType = KeyboardType.Decimal,
        )
        NkTextField(startMonth, { startMonth = it }, stringResource(R.string.start_month))
        if (onDelete != null) {
            NkButton(
                text = stringResource(R.string.delete),
                onClick = onDelete,
                primary = false,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun RecurringSection(
    env: UiEnv,
    state: FinanceState,
    glassMode: GlassMode,
    viewModel: FinanceViewModel,
) {
    var adding by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<RecurringEntity?>(null) }
    NkSectionTitle(stringResource(R.string.recurring_title))
    NkButton(
        text = stringResource(R.string.add_recurring),
        onClick = { adding = true },
        modifier = Modifier.fillMaxWidth(),
    )
    val upcoming = state.recurring.filter { it.active }
    if (upcoming.isEmpty()) NkEmptyState(stringResource(R.string.empty_list))
    NkSectionTitle(stringResource(R.string.upcoming))
    upcoming.forEach { rule ->
        NkListRow(
            title = rule.name,
            subtitle = stringResource(R.string.next_due) + ": " +
                env.date(LocalDate.ofEpochDay(rule.nextDueEpochDay)) + " · " +
                frequencyLabel(rule.frequency),
            trailing = env.money(
                if (rule.type == "INCOME") rule.amountMinor else -rule.amountMinor,
                rule.currency,
                signed = true,
            ),
            onClick = { editing = rule },
        )
        NkButton(
            text = stringResource(R.string.mark_paid),
            onClick = { viewModel.markRecurringPaid(rule) },
            primary = false,
            modifier = Modifier.fillMaxWidth(),
        )
    }
    if (adding) {
        RecurringForm(env, state, glassMode, null, onDismiss = { adding = false }) { rule ->
            viewModel.saveRecurring(rule)
            adding = false
        }
    }
    editing?.let { rule ->
        RecurringForm(
            env = env,
            state = state,
            glassMode = glassMode,
            existing = rule,
            onDismiss = { editing = null },
            onDelete = {
                viewModel.deleteRecurring(rule)
                editing = null
            },
        ) { updated ->
            viewModel.saveRecurring(updated)
            editing = null
        }
    }
}

@Composable
private fun frequencyLabel(frequency: String): String = stringResource(
    when (frequency) {
        "WEEKLY" -> R.string.freq_weekly
        "YEARLY" -> R.string.freq_yearly
        else -> R.string.freq_monthly
    },
)

@Composable
private fun RecurringForm(
    env: UiEnv,
    state: FinanceState,
    glassMode: GlassMode,
    existing: RecurringEntity?,
    onDismiss: () -> Unit,
    onDelete: (() -> Unit)? = null,
    onSave: (RecurringEntity) -> Unit,
) {
    val accounts = state.accounts.filter { !it.archived }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var type by remember { mutableStateOf(existing?.type ?: "EXPENSE") }
    var accountId by remember {
        mutableStateOf(existing?.accountId ?: accounts.firstOrNull()?.id)
    }
    var categoryId by remember { mutableStateOf(existing?.categoryId) }
    var amount by remember {
        mutableStateOf(
            existing?.let { Money.minorToPlain(it.amountMinor, it.currency) } ?: "",
        )
    }
    var frequency by remember { mutableStateOf(existing?.frequency ?: "MONTHLY") }
    var dueText by remember {
        mutableStateOf(
            env.dateNumeric(
                existing?.let { LocalDate.ofEpochDay(it.nextDueEpochDay) } ?: LocalDate.now(),
            ),
        )
    }
    var endText by remember {
        mutableStateOf(
            existing?.endEpochDay?.let { env.dateNumeric(LocalDate.ofEpochDay(it)) } ?: "",
        )
    }
    var error by remember { mutableStateOf(false) }
    val account = state.accounts.firstOrNull { it.id == accountId }
    val categories = state.categories.filter { it.kind == type && !it.archived }
    FormDialog(
        title = stringResource(R.string.add_recurring),
        glassMode = glassMode,
        onDismiss = onDismiss,
        errorText = if (error) stringResource(R.string.invalid_input) else null,
        onSave = {
            val amountMinor = account?.let { Money.parseToMinor(amount, it.currency) }
            val due = env.parseDate(dueText)
            val end = if (endText.isBlank()) null else env.parseDate(endText)
            if (name.isBlank() || account == null || amountMinor == null ||
                amountMinor <= 0 || due == null ||
                (endText.isNotBlank() && end == null) || categoryId == null
            ) {
                error = true
            } else {
                onSave(
                    RecurringEntity(
                        id = existing?.id ?: 0,
                        name = name.trim(),
                        type = type,
                        amountMinor = amountMinor,
                        currency = account.currency,
                        accountId = account.id,
                        categoryId = categoryId,
                        frequency = frequency,
                        nextDueEpochDay = due.toEpochDay(),
                        endEpochDay = end?.toEpochDay(),
                        calendar = env.calendar.storedValue,
                        active = existing?.active ?: true,
                    ),
                )
            }
        },
    ) {
        NkTextField(name, { name = it }, stringResource(R.string.name))
        ChipSelector(
            options = listOf(
                "EXPENSE" to stringResource(R.string.expense),
                "INCOME" to stringResource(R.string.income),
            ),
            selectedId = type,
            onSelect = {
                type = it
                categoryId = null
            },
        )
        NkSectionTitle(stringResource(R.string.account))
        ChipSelector(
            options = accounts.map { it.id.toString() to "${it.name} ${it.currency}" },
            selectedId = accountId?.toString(),
            onSelect = { accountId = it.toLongOrNull() },
        )
        NkSectionTitle(stringResource(R.string.category))
        ChipSelector(
            options = categories.map { it.id.toString() to categoryDisplayName(it) },
            selectedId = categoryId?.toString(),
            onSelect = { categoryId = it.toLongOrNull() },
        )
        NkTextField(
            amount,
            { amount = it },
            stringResource(R.string.amount),
            keyboardType = KeyboardType.Decimal,
        )
        NkSectionTitle(stringResource(R.string.frequency))
        ChipSelector(
            options = listOf(
                "WEEKLY" to stringResource(R.string.freq_weekly),
                "MONTHLY" to stringResource(R.string.freq_monthly),
                "YEARLY" to stringResource(R.string.freq_yearly),
            ),
            selectedId = frequency,
            onSelect = { frequency = it },
        )
        NkTextField(dueText, { dueText = it }, stringResource(R.string.next_due))
        NkTextField(endText, { endText = it }, stringResource(R.string.end_date))
        if (onDelete != null) {
            NkButton(
                text = stringResource(R.string.delete),
                onClick = onDelete,
                primary = false,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun GoalsSection(
    env: UiEnv,
    state: FinanceState,
    glassMode: GlassMode,
    viewModel: FinanceViewModel,
) {
    val tokens = LocalNkTokens.current
    var adding by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<GoalEntity?>(null) }
    NkSectionTitle(stringResource(R.string.goals_title))
    NkButton(
        text = stringResource(R.string.add_goal),
        onClick = { adding = true },
        modifier = Modifier.fillMaxWidth(),
    )
    if (state.goals.isEmpty()) NkEmptyState(stringResource(R.string.empty_list))
    state.goals.forEach { goal ->
        val reached = goal.savedMinor >= goal.targetMinor && goal.targetMinor > 0
        NkCard(onClick = { editing = goal }) {
            Column {
                Row {
                    Text(
                        text = goal.name,
                        color = tokens.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    if (reached) {
                        Text(
                            text = "✓ " + stringResource(R.string.goal_reached),
                            color = tokens.success,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(
                        R.string.goal_progress,
                        env.money(goal.savedMinor, goal.currency),
                        env.money(goal.targetMinor, goal.currency),
                        env.digits(
                            FinanceLogic.progressPercent(
                                goal.savedMinor,
                                goal.targetMinor,
                            ).toString(),
                        ),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary,
                )
                goal.targetEpochDay?.let { epochDay ->
                    Text(
                        text = env.date(LocalDate.ofEpochDay(epochDay)),
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textMuted,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                ProgressBar(FinanceLogic.goalProgress(goal), tokens.primary)
            }
        }
    }
    if (adding) {
        GoalForm(env, state, glassMode, null, onDismiss = { adding = false }) { goal ->
            viewModel.saveGoal(goal)
            adding = false
        }
    }
    editing?.let { goal ->
        GoalForm(
            env = env,
            state = state,
            glassMode = glassMode,
            existing = goal,
            onDismiss = { editing = null },
            onAddMoney = { amount ->
                viewModel.addToGoal(goal, amount)
                editing = null
            },
            onDelete = {
                viewModel.deleteGoal(goal)
                editing = null
            },
        ) { updated ->
            viewModel.saveGoal(updated)
            editing = null
        }
    }
}

@Composable
private fun GoalForm(
    env: UiEnv,
    state: FinanceState,
    glassMode: GlassMode,
    existing: GoalEntity?,
    onDismiss: () -> Unit,
    onAddMoney: ((Long) -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    onSave: (GoalEntity) -> Unit,
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var target by remember {
        mutableStateOf(
            existing?.let { Money.minorToPlain(it.targetMinor, it.currency) } ?: "",
        )
    }
    var currency by remember { mutableStateOf(existing?.currency ?: "IRR") }
    var accountId by remember { mutableStateOf(existing?.accountId) }
    var targetDate by remember {
        mutableStateOf(
            existing?.targetEpochDay?.let { env.dateNumeric(LocalDate.ofEpochDay(it)) } ?: "",
        )
    }
    var addAmount by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    FormDialog(
        title = stringResource(R.string.add_goal),
        glassMode = glassMode,
        onDismiss = onDismiss,
        errorText = if (error) stringResource(R.string.invalid_input) else null,
        onSave = {
            val code = currency.trim().uppercase()
            val targetMinor = Money.parseToMinor(target, code)
            val date = if (targetDate.isBlank()) null else env.parseDate(targetDate)
            if (name.isBlank() || !Money.isValidCurrency(code) ||
                targetMinor == null || targetMinor <= 0 ||
                (targetDate.isNotBlank() && date == null)
            ) {
                error = true
            } else {
                onSave(
                    GoalEntity(
                        id = existing?.id ?: 0,
                        name = name.trim(),
                        targetMinor = targetMinor,
                        savedMinor = existing?.savedMinor ?: 0,
                        currency = code,
                        accountId = accountId,
                        targetEpochDay = date?.toEpochDay(),
                    ),
                )
            }
        },
    ) {
        NkTextField(name, { name = it }, stringResource(R.string.name))
        NkTextField(
            target,
            { target = it },
            stringResource(R.string.target_amount),
            keyboardType = KeyboardType.Decimal,
        )
        NkTextField(currency, { currency = it }, stringResource(R.string.currency))
        NkSectionTitle(stringResource(R.string.linked_account))
        ChipSelector(
            options = listOf("none" to stringResource(R.string.none)) +
                state.accounts.filter { !it.archived }
                    .map { it.id.toString() to it.name },
            selectedId = accountId?.toString() ?: "none",
            onSelect = { accountId = it.toLongOrNull() },
        )
        NkTextField(targetDate, { targetDate = it }, stringResource(R.string.target_date))
        if (onAddMoney != null && existing != null) {
            NkTextField(
                addAmount,
                { addAmount = it },
                stringResource(R.string.add_money),
                keyboardType = KeyboardType.Decimal,
            )
            NkButton(
                text = stringResource(R.string.add_money),
                onClick = {
                    val parsed = Money.parseToMinor(addAmount, existing.currency)
                    if (parsed == null || parsed <= 0) error = true else onAddMoney(parsed)
                },
                primary = false,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (onDelete != null) {
            NkButton(
                text = stringResource(R.string.delete),
                onClick = onDelete,
                primary = false,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
