// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.nagikura.R
import app.nagikura.data.local.AccountEntity
import app.nagikura.data.local.AccountType
import app.nagikura.data.local.CategoryEntity
import app.nagikura.design.GlassMode
import app.nagikura.design.LocalNkTokens
import app.nagikura.design.NkButton
import app.nagikura.design.NkCard
import app.nagikura.design.NkEmptyState
import app.nagikura.design.NkListRow
import app.nagikura.design.NkSectionTitle
import app.nagikura.design.NkTextField
import app.nagikura.finance.DefaultCategories
import app.nagikura.finance.FinanceLogic
import app.nagikura.finance.FinanceState
import app.nagikura.finance.FinanceViewModel
import app.nagikura.finance.Money
import java.time.LocalDate

@Composable
fun HomeScreen(
    env: UiEnv,
    state: FinanceState,
    onAddTransaction: () -> Unit,
    onAccounts: () -> Unit,
) {
    val tokens = LocalNkTokens.current
    val totals = FinanceLogic.totalsPerCurrency(state.accounts, state.transactions)
    val today = LocalDate.now()
    val monthRange = FinanceLogic.calendarMonth(today, env.calendar).let { (y, m) ->
        FinanceLogic.monthRange(y, m, env.calendar)
    }
    ScreenColumn {
        NkCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = env.date(today),
                    style = MaterialTheme.typography.labelLarge,
                    color = tokens.textSecondary,
                )
                NkSectionTitle(stringResource(R.string.total_balance))
                if (totals.isEmpty()) {
                    Text(
                        stringResource(R.string.need_account_first),
                        color = tokens.textSecondary,
                    )
                } else {
                    totals.toSortedMap().forEach { (currency, total) ->
                        Text(
                            text = env.money(total, currency),
                            style = MaterialTheme.typography.headlineMedium,
                            color = tokens.textPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
        if (state.accounts.none { !it.archived }) {
            NkButton(
                text = stringResource(R.string.view_accounts),
                onClick = onAccounts,
                modifier = Modifier.fillMaxWidth(),
                testTag = "home_accounts",
            )
        } else {
            NkButton(
                text = stringResource(R.string.add_transaction),
                onClick = onAddTransaction,
                modifier = Modifier.fillMaxWidth(),
                testTag = "home_add_transaction",
                icon = R.drawable.nav_add,
            )
            NkButton(
                text = stringResource(R.string.view_accounts),
                onClick = onAccounts,
                modifier = Modifier.fillMaxWidth(),
                primary = false,
                testTag = "home_accounts",
            )
        }
        NkSectionTitle(stringResource(R.string.this_month))
        val monthTx = state.transactions.filter { it.dateEpochDay in monthRange }
        if (monthTx.isEmpty()) {
            NkEmptyState(stringResource(R.string.empty_list))
        } else {
            monthTx.groupBy { it.currency }.forEach { (currency, group) ->
                val income = group.filter { it.type == "INCOME" }.sumOf { it.amountMinor }
                val expense = group.filter { it.type == "EXPENSE" }.sumOf { it.amountMinor }
                NkListRow(
                    title = stringResource(R.string.income),
                    trailing = env.money(income, currency, signed = true),
                    trailingColor = tokens.success,
                )
                NkListRow(
                    title = stringResource(R.string.expense),
                    trailing = env.money(-expense, currency, signed = true),
                    trailingColor = tokens.danger,
                )
            }
        }
        NkSectionTitle(stringResource(R.string.recent_transactions))
        if (state.transactions.isEmpty()) {
            NkEmptyState(stringResource(R.string.empty_list))
        } else {
            state.transactions.take(10).forEach { tx ->
                TransactionRow(env, state, tx, onClick = null)
            }
        }
    }
}

@Composable
fun AccountsScreen(
    env: UiEnv,
    state: FinanceState,
    glassMode: GlassMode,
    viewModel: FinanceViewModel,
) {
    var editing by remember { mutableStateOf<AccountEntity?>(null) }
    var adding by remember { mutableStateOf(false) }
    var showCategories by remember { mutableStateOf(false) }
    ScreenColumn {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NkButton(
                text = stringResource(R.string.add_account),
                onClick = { adding = true },
                modifier = Modifier.weight(1f),
                testTag = "add_account",
            )
            NkButton(
                text = stringResource(R.string.categories_title),
                onClick = { showCategories = !showCategories },
                primary = false,
                modifier = Modifier.weight(1f),
            )
        }
        val totals = FinanceLogic.totalsPerCurrency(state.accounts, state.transactions)
        totals.forEach { (currency, total) ->
            NkListRow(
                title = stringResource(R.string.total_balance),
                subtitle = currency,
                trailing = env.money(total, currency),
            )
        }
        if (state.accounts.isEmpty()) NkEmptyState(stringResource(R.string.empty_list))
        state.accounts.forEach { account ->
            val balance = FinanceLogic.accountBalance(account, state.transactions)
            NkListRow(
                title = account.name,
                subtitle = accountTypeLabel(account.type) +
                    if (account.archived) {
                        " · " + stringResource(R.string.archived)
                    } else {
                        ""
                    },
                trailing = env.money(balance, account.currency),
                onClick = { editing = account },
            )
        }
        if (showCategories) {
            CategoriesSection(state, glassMode, viewModel)
        }
        Spacer(modifier = Modifier.height(72.dp))
    }
    if (adding) {
        AccountForm(env, glassMode, null, onDismiss = { adding = false }) { account ->
            viewModel.saveAccount(account)
            adding = false
        }
    }
    editing?.let { account ->
        AccountForm(
            env = env,
            glassMode = glassMode,
            existing = account,
            onDismiss = { editing = null },
            onArchiveToggle = {
                viewModel.archiveAccount(account, !account.archived)
                editing = null
            },
        ) { updated ->
            viewModel.saveAccount(updated)
            editing = null
        }
    }
}

@Composable
private fun accountTypeLabel(type: String): String = stringResource(
    when (type) {
        AccountType.BANK_CARD.name -> R.string.account_bank_card
        AccountType.WALLET.name -> R.string.account_wallet
        else -> R.string.account_cash
    },
)

@Composable
private fun AccountForm(
    env: UiEnv,
    glassMode: GlassMode,
    existing: AccountEntity?,
    onDismiss: () -> Unit,
    onArchiveToggle: (() -> Unit)? = null,
    onSave: (AccountEntity) -> Unit,
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var type by remember { mutableStateOf(existing?.type ?: AccountType.CASH.name) }
    var currency by remember { mutableStateOf(existing?.currency ?: "IRR") }
    var opening by remember {
        mutableStateOf(
            existing?.let { Money.minorToPlain(it.openingBalanceMinor, it.currency) } ?: "0",
        )
    }
    var error by remember { mutableStateOf(false) }
    FormDialog(
        title = stringResource(
            if (existing == null) R.string.add_account else R.string.edit_account,
        ),
        glassMode = glassMode,
        onDismiss = onDismiss,
        errorText = if (error) stringResource(R.string.invalid_input) else null,
        onSave = {
            val code = currency.trim().uppercase()
            val openingMinor = Money.parseToMinor(opening, code)
            if (name.isBlank() || !Money.isValidCurrency(code) || openingMinor == null) {
                error = true
            } else {
                onSave(
                    AccountEntity(
                        id = existing?.id ?: 0,
                        name = name.trim(),
                        type = type,
                        currency = code,
                        openingBalanceMinor = openingMinor,
                        archived = existing?.archived ?: false,
                    ),
                )
            }
        },
    ) {
        NkTextField(name, { name = it }, stringResource(R.string.name), testTag = "account_name")
        ChipSelector(
            options = listOf(
                AccountType.CASH.name to stringResource(R.string.account_cash),
                AccountType.BANK_CARD.name to stringResource(R.string.account_bank_card),
                AccountType.WALLET.name to stringResource(R.string.account_wallet),
            ),
            selectedId = type,
            onSelect = { type = it },
        )
        NkTextField(currency, { currency = it }, stringResource(R.string.currency))
        NkTextField(
            opening,
            { opening = it },
            stringResource(R.string.opening_balance),
            keyboardType = KeyboardType.Decimal,
        )
        if (onArchiveToggle != null && existing != null) {
            NkButton(
                text = stringResource(
                    if (existing.archived) R.string.unarchive else R.string.archive,
                ),
                onClick = onArchiveToggle,
                primary = false,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun CategoriesSection(
    state: FinanceState,
    glassMode: GlassMode,
    viewModel: FinanceViewModel,
) {
    var adding by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<CategoryEntity?>(null) }
    NkSectionTitle(stringResource(R.string.categories_title))
    NkButton(
        text = stringResource(R.string.add_category),
        onClick = { adding = true },
        modifier = Modifier.fillMaxWidth(),
    )
    listOf("INCOME", "EXPENSE").forEach { kind ->
        NkSectionTitle(
            stringResource(if (kind == "INCOME") R.string.income else R.string.expense),
        )
        state.categories.filter { it.kind == kind }.forEach { category ->
            NkListRow(
                title = categoryDisplayName(category),
                subtitle = listOfNotNull(
                    category.iconName,
                    if (category.archived) stringResource(R.string.archived) else null,
                ).joinToString(" · ").ifEmpty { null },
                onClick = { editing = category },
            )
        }
    }
    if (adding) {
        CategoryForm(glassMode, null, onDismiss = { adding = false }) { category ->
            viewModel.saveCategory(category)
            adding = false
        }
    }
    editing?.let { category ->
        CategoryForm(
            glassMode = glassMode,
            existing = category,
            onDismiss = { editing = null },
            onMove = { direction ->
                viewModel.moveCategory(category, direction)
                editing = null
            },
            onArchiveToggle = {
                viewModel.saveCategory(category.copy(archived = !category.archived))
                editing = null
            },
        ) { updated ->
            viewModel.saveCategory(updated)
            editing = null
        }
    }
}

@Composable
private fun CategoryForm(
    glassMode: GlassMode,
    existing: CategoryEntity?,
    onDismiss: () -> Unit,
    onMove: ((Int) -> Unit)? = null,
    onArchiveToggle: (() -> Unit)? = null,
    onSave: (CategoryEntity) -> Unit,
) {
    val existingName = existing?.let { categoryDisplayName(it) } ?: ""
    var name by remember { mutableStateOf(existingName) }
    var kind by remember { mutableStateOf(existing?.kind ?: "EXPENSE") }
    var icon by remember { mutableStateOf(existing?.iconName ?: "") }
    var error by remember { mutableStateOf(false) }
    FormDialog(
        title = stringResource(
            if (existing == null) R.string.add_category else R.string.rename,
        ),
        glassMode = glassMode,
        onDismiss = onDismiss,
        errorText = if (error) stringResource(R.string.invalid_input) else null,
        onSave = {
            if (name.isBlank()) {
                error = true
            } else if (existing == null) {
                onSave(
                    CategoryEntity(
                        name = name.trim(),
                        kind = kind,
                        iconName = icon.trim().ifEmpty { null },
                        sortOrder = Int.MAX_VALUE / 2,
                    ),
                )
            } else {
                val renamed = if (name.trim() == existingName) {
                    existing
                } else {
                    DefaultCategories.renamed(existing, name.trim())
                }
                onSave(renamed.copy(iconName = icon.trim().ifEmpty { null }))
            }
        },
    ) {
        NkTextField(name, { name = it }, stringResource(R.string.name))
        if (existing == null) {
            ChipSelector(
                options = listOf(
                    "EXPENSE" to stringResource(R.string.expense),
                    "INCOME" to stringResource(R.string.income),
                ),
                selectedId = kind,
                onSelect = { kind = it },
            )
        }
        NkTextField(icon, { icon = it }, stringResource(R.string.icon_name))
        if (onMove != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NkButton(
                    text = stringResource(R.string.move_up),
                    onClick = { onMove(-1) },
                    primary = false,
                    modifier = Modifier.weight(1f),
                )
                NkButton(
                    text = stringResource(R.string.move_down),
                    onClick = { onMove(1) },
                    primary = false,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        if (onArchiveToggle != null && existing != null) {
            NkButton(
                text = stringResource(
                    if (existing.archived) R.string.unarchive else R.string.archive,
                ),
                onClick = onArchiveToggle,
                primary = false,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
