// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.nagikura.R
import app.nagikura.data.local.TransactionEntity
import app.nagikura.data.local.TransactionType
import app.nagikura.design.GlassMode
import app.nagikura.design.LocalNkTokens
import app.nagikura.design.NkButton
import app.nagikura.design.NkEmptyState
import app.nagikura.design.NkListRow
import app.nagikura.design.NkSpacing
import app.nagikura.design.NkSectionTitle
import app.nagikura.design.NkTextField
import app.nagikura.finance.FinanceLogic
import app.nagikura.finance.FinanceState
import app.nagikura.finance.FinanceViewModel
import app.nagikura.finance.Money
import java.time.LocalDate

@Composable
fun TransactionRow(
    env: UiEnv,
    state: FinanceState,
    tx: TransactionEntity,
    onClick: (() -> Unit)?,
) {
    val tokens = LocalNkTokens.current
    val account = state.accounts.firstOrNull { it.id == tx.accountId }
    val category = state.categories.firstOrNull { it.id == tx.categoryId }
    val title = when (tx.type) {
        TransactionType.TRANSFER.name -> {
            val destination = state.accounts.firstOrNull { it.id == tx.destinationAccountId }
            "${account?.name ?: ""} → ${destination?.name ?: ""}"
        }
        else -> category?.let { categoryDisplayName(it) } ?: tx.type
    }
    val signed = when (tx.type) {
        TransactionType.INCOME.name -> tx.amountMinor
        TransactionType.EXPENSE.name -> -tx.amountMinor
        else -> tx.amountMinor
    }
    NkListRow(
        title = title,
        subtitle = listOf(
            env.date(LocalDate.ofEpochDay(tx.dateEpochDay)),
            account?.name ?: "",
            tx.note,
        ).filter { it.isNotEmpty() }.joinToString(" · "),
        trailing = env.money(signed, tx.currency, signed = tx.type != "TRANSFER"),
        trailingColor = when (tx.type) {
            TransactionType.INCOME.name -> tokens.success
            TransactionType.EXPENSE.name -> tokens.danger
            else -> tokens.information
        },
        onClick = onClick,
    )
}

@Composable
fun TransactionsScreen(
    env: UiEnv,
    state: FinanceState,
    glassMode: GlassMode,
    viewModel: FinanceViewModel,
    showAddForm: Boolean,
    onAddFormShown: () -> Unit,
) {
    var adding by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<TransactionEntity?>(null) }
    var deleting by remember { mutableStateOf<TransactionEntity?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var typeFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var accountFilter by rememberSaveable { mutableStateOf<Long?>(null) }
    var categoryFilter by rememberSaveable { mutableStateOf<Long?>(null) }
    var currencyFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var fromText by rememberSaveable { mutableStateOf("") }
    var toText by rememberSaveable { mutableStateOf("") }
    var filtersOpen by rememberSaveable { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(showAddForm) {
        if (showAddForm) {
            adding = true
            onAddFormShown()
        }
    }
    // Category names for search need composition; resolve them here.
    val categoryNames = state.categories.associate { it.id to categoryDisplayName(it) }
    val filtered = FinanceLogic.filterTransactions(
        transactions = state.transactions,
        accounts = state.accounts,
        categories = state.categories,
        categoryDisplayName = { categoryNames[it.id] ?: it.name },
        filter = FinanceLogic.TransactionFilter(
            query = query,
            type = typeFilter,
            accountId = accountFilter,
            categoryId = categoryFilter,
            currency = currencyFilter,
            fromEpochDay = env.parseDate(fromText)?.toEpochDay(),
            toEpochDay = env.parseDate(toText)?.toEpochDay(),
        ),
    )
    val groups = remember(filtered) { filtered.groupBy { it.dateEpochDay } }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = NkSpacing.screenHorizontal.dp,
            vertical = NkSpacing.screenVertical.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "controls") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NkButton(
                    text = stringResource(R.string.add_transaction),
                    onClick = { adding = true },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "add_transaction",
                )
                NkTextField(query, { query = it }, stringResource(R.string.search))
                val count = listOfNotNull(typeFilter, accountFilter, categoryFilter, currencyFilter)
                    .size + listOf(fromText, toText).count { it.isNotBlank() }
                NkButton(
                    text = when {
                        filtersOpen -> stringResource(R.string.hide_filters)
                        count > 0 -> stringResource(
                            R.string.active_filters, env.digits(count.toString()),
                        )
                        else -> stringResource(R.string.filters_title)
                    },
                    onClick = { filtersOpen = !filtersOpen },
                    primary = false,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "activity_filters",
                )
                if (filtersOpen) {
                    ChipSelector(
                        options = listOf("all" to stringResource(R.string.all)) +
                            TransactionType.entries.map { it.name to typeLabel(it.name) },
                        selectedId = typeFilter ?: "all",
                        onSelect = { typeFilter = if (it == "all") null else it },
                    )
                    if (state.accounts.isNotEmpty()) {
                        ChipSelector(
                            options = listOf("all" to stringResource(R.string.all)) +
                                state.accounts.map { it.id.toString() to it.name },
                            selectedId = accountFilter?.toString() ?: "all",
                            onSelect = { accountFilter = it.toLongOrNull() },
                        )
                    }
                    if (state.categories.isNotEmpty()) {
                        ChipSelector(
                            options = listOf("all" to stringResource(R.string.all)) +
                                state.categories.filter { !it.archived }
                                    .map { it.id.toString() to (categoryNames[it.id] ?: it.name) },
                            selectedId = categoryFilter?.toString() ?: "all",
                            onSelect = { categoryFilter = it.toLongOrNull() },
                        )
                    }
                    val currencies = state.accounts.map { it.currency }.distinct()
                    if (currencies.size > 1) {
                        ChipSelector(
                            options = listOf("all" to stringResource(R.string.all)) +
                                currencies.map { it to it },
                            selectedId = currencyFilter ?: "all",
                            onSelect = { currencyFilter = if (it == "all") null else it },
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NkTextField(
                            fromText,
                            { fromText = it },
                            stringResource(R.string.filter_from),
                            modifier = Modifier.weight(1f),
                        )
                        NkTextField(
                            toText,
                            { toText = it },
                            stringResource(R.string.filter_to),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
        if (filtered.isEmpty()) {
            item(key = "empty") { NkEmptyState(stringResource(R.string.no_results)) }
        } else {
            groups.forEach { (epochDay, group) ->
                item(key = "day_$epochDay") {
                    NkSectionTitle(env.date(LocalDate.ofEpochDay(epochDay)))
                }
                items(group, key = { it.id }) { tx ->
                    TransactionRow(env, state, tx, onClick = { editing = tx })
                }
            }
        }
    }
    if (adding) {
        TransactionForm(env, state, glassMode, null, onDismiss = { adding = false }) { tx ->
            viewModel.saveTransaction(tx)
            adding = false
        }
    }
    editing?.let { tx ->
        TransactionForm(
            env = env,
            state = state,
            glassMode = glassMode,
            existing = tx,
            onDismiss = { editing = null },
            onDelete = {
                deleting = tx
                editing = null
            },
        ) { updated ->
            viewModel.saveTransaction(updated)
            editing = null
        }
    }
    deleting?.let { tx ->
        ConfirmDialog(
            text = stringResource(R.string.delete_transaction_confirm),
            onDismiss = { deleting = null },
            onConfirm = {
                viewModel.deleteTransaction(tx)
                deleting = null
            },
        )
    }
}

@Composable
private fun typeLabel(type: String): String = stringResource(
    when (type) {
        TransactionType.INCOME.name -> R.string.income
        TransactionType.TRANSFER.name -> R.string.transfer
        else -> R.string.expense
    },
)

@Composable
fun TransactionForm(
    env: UiEnv,
    state: FinanceState,
    glassMode: GlassMode,
    existing: TransactionEntity?,
    onDismiss: () -> Unit,
    onDelete: (() -> Unit)? = null,
    onSave: (TransactionEntity) -> Unit,
) {
    val activeAccounts = state.accounts.filter { !it.archived || it.id == existing?.accountId }
    var type by remember { mutableStateOf(existing?.type ?: TransactionType.EXPENSE.name) }
    var accountId by remember {
        mutableStateOf(existing?.accountId ?: activeAccounts.firstOrNull()?.id)
    }
    var destinationId by remember { mutableStateOf(existing?.destinationAccountId) }
    var categoryId by remember { mutableStateOf(existing?.categoryId) }
    var amount by remember {
        mutableStateOf(
            existing?.let { Money.minorToPlain(it.amountMinor, it.currency) } ?: "",
        )
    }
    var dateText by remember {
        mutableStateOf(
            env.dateNumeric(
                existing?.let { LocalDate.ofEpochDay(it.dateEpochDay) } ?: LocalDate.now(),
            ),
        )
    }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    val account = state.accounts.firstOrNull { it.id == accountId }
    val categories = state.categories.filter {
        it.kind == type && (!it.archived || it.id == existing?.categoryId)
    }
    FormDialog(
        title = stringResource(
            if (existing == null) R.string.add_transaction else R.string.edit_transaction,
        ),
        glassMode = glassMode,
        onDismiss = onDismiss,
        errorText = error,
        onSave = {
            val destination = state.accounts.firstOrNull { it.id == destinationId }
            val category = state.categories.firstOrNull { it.id == categoryId }
            val amountMinor = account?.let { Money.parseToMinor(amount, it.currency) }
            val date = env.parseDate(dateText)
            val problem = when {
                account == null -> "account"
                amountMinor == null -> "amount"
                date == null -> "date"
                else -> FinanceLogic.validateTransaction(
                    TransactionType.valueOf(type),
                    amountMinor,
                    account,
                    destination,
                    category,
                )
            }
            if (problem != null || account == null || amountMinor == null || date == null) {
                error = if (problem == "cross_currency") {
                    // Resolved below through a string resource holder.
                    CROSS_CURRENCY_MARKER
                } else {
                    INVALID_MARKER
                }
            } else {
                onSave(
                    TransactionEntity(
                        id = existing?.id ?: 0,
                        type = type,
                        amountMinor = amountMinor,
                        currency = account.currency,
                        accountId = account.id,
                        categoryId = if (type == "TRANSFER") null else categoryId,
                        destinationAccountId = if (type == "TRANSFER") destinationId else null,
                        dateEpochDay = date.toEpochDay(),
                        note = note.trim(),
                    ),
                )
            }
        },
    ) {
        if (activeAccounts.isEmpty()) {
            NkEmptyState(stringResource(R.string.need_account_first))
        }
        ChipSelector(
            options = TransactionType.entries.map { it.name to typeLabel(it.name) },
            selectedId = type,
            onSelect = {
                type = it
                categoryId = null
            },
        )
        NkSectionTitle(
            stringResource(
                if (type == "TRANSFER") R.string.from_account else R.string.account,
            ),
        )
        ChipSelector(
            options = activeAccounts.map { it.id.toString() to "${it.name} ${it.currency}" },
            selectedId = accountId?.toString(),
            onSelect = { accountId = it.toLongOrNull() },
        )
        if (type == "TRANSFER") {
            NkSectionTitle(stringResource(R.string.to_account))
            ChipSelector(
                options = activeAccounts.filter { it.id != accountId }
                    .map { it.id.toString() to "${it.name} ${it.currency}" },
                selectedId = destinationId?.toString(),
                onSelect = { destinationId = it.toLongOrNull() },
            )
        } else {
            NkSectionTitle(stringResource(R.string.category))
            ChipSelector(
                options = categories.map { it.id.toString() to categoryDisplayName(it) },
                selectedId = categoryId?.toString(),
                onSelect = { categoryId = it.toLongOrNull() },
            )
        }
        NkTextField(
            amount,
            { amount = it },
            stringResource(R.string.amount),
            keyboardType = KeyboardType.Decimal,
            testTag = "transaction_amount",
        )
        NkTextField(dateText, { dateText = it }, stringResource(R.string.date))
        NkTextField(note, { note = it }, stringResource(R.string.note))
        if (error == CROSS_CURRENCY_MARKER) {
            ErrorText(stringResource(R.string.cross_currency_transfer))
        } else if (error == INVALID_MARKER) {
            ErrorText(stringResource(R.string.invalid_input))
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

private const val CROSS_CURRENCY_MARKER = "cross_currency"
private const val INVALID_MARKER = "invalid"

@Composable
private fun ErrorText(text: String) {
    val tokens = LocalNkTokens.current
    androidx.compose.material3.Text(text = text, color = tokens.danger)
}
