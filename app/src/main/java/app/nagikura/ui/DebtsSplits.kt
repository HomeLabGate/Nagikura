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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.nagikura.R
import app.nagikura.data.local.DebtEntity
import app.nagikura.data.local.SplitExpenseEntity
import app.nagikura.design.GlassMode
import app.nagikura.design.LocalNkTokens
import app.nagikura.design.NkButton
import app.nagikura.design.NkCard
import app.nagikura.design.NkEmptyState
import app.nagikura.design.NkListRow
import app.nagikura.design.NkSectionTitle
import app.nagikura.design.NkTextField
import app.nagikura.finance.FinanceLogic
import app.nagikura.finance.FinanceState
import app.nagikura.finance.FinanceViewModel
import app.nagikura.finance.Money
import java.time.LocalDate

@Composable
fun DebtsSection(
    env: UiEnv,
    state: FinanceState,
    glassMode: GlassMode,
    viewModel: FinanceViewModel,
) {
    val tokens = LocalNkTokens.current
    var adding by rememberSaveable { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf<DebtEntity?>(null) }
    NkSectionTitle(stringResource(R.string.debts_title))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NkButton(
            text = stringResource(R.string.i_borrowed),
            onClick = { adding = "I_OWE" },
            modifier = Modifier.weight(1f),
        )
        NkButton(
            text = stringResource(R.string.i_lent),
            onClick = { adding = "OWES_ME" },
            primary = false,
            modifier = Modifier.weight(1f),
        )
    }
    Text(
        stringResource(R.string.loan_tracker_hint),
        style = MaterialTheme.typography.bodySmall,
        color = tokens.textSecondary,
    )
    if (state.debts.isEmpty()) NkEmptyState(stringResource(R.string.empty_loans))
    FinanceLogic.loanBalances(state.debts).toSortedMap().forEach { (code, totals) ->
        LoanBalanceCard(env, code, totals)
    }
    state.debts.sortedBy { FinanceLogic.debtRemaining(it) == 0L }.forEach { debt ->
        val remaining = FinanceLogic.debtRemaining(debt)
        NkCard(onClick = { editing = debt }) {
            Column {
                Text(text = debt.person, color = tokens.textPrimary)
                Text(
                    text = stringResource(
                        if (debt.direction == "I_OWE") R.string.i_borrowed else R.string.i_lent,
                    ) + " · " + env.date(LocalDate.ofEpochDay(debt.startEpochDay)),
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (remaining == 0L) stringResource(R.string.loan_settled) else
                        stringResource(
                            R.string.loan_amount_remaining,
                            env.money(remaining, debt.currency),
                            env.money(debt.amountMinor, debt.currency),
                        ),
                    color = if (remaining == 0L) tokens.success else tokens.textPrimary,
                )
                if (debt.installmentCount > 0) {
                    Text(
                        text = stringResource(
                            R.string.paid_count,
                            env.digits(debt.paidInstallments.toString()),
                            env.digits(debt.installmentCount.toString()),
                        ) + " · " + env.money(
                            debt.installmentAmountMinor,
                            debt.currency,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textSecondary,
                    )
                    val schedule = FinanceLogic.installmentSchedule(debt)
                    schedule.getOrNull(debt.paidInstallments)?.let { next ->
                        Text(
                            text = stringResource(R.string.next_due) + ": " + env.date(next),
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.textMuted,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                ProgressBar(
                    FinanceLogic.progressFraction(debt.paidMinor, debt.amountMinor),
                    tokens.primary,
                )
            }
        }
    }
    adding?.let { direction ->
        DebtForm(env, glassMode, null, direction, onDismiss = { adding = null }) { debt ->
            viewModel.saveDebt(debt)
            adding = null
        }
    }
    editing?.let { debt ->
        DebtForm(
            env = env,
            glassMode = glassMode,
            existing = debt,
            initialDirection = debt.direction,
            onDismiss = { editing = null },
            onRecordPayment = { amount ->
                viewModel.recordDebtPayment(debt, amount)
                editing = null
            },
            onDelete = {
                viewModel.deleteDebt(debt)
                editing = null
            },
        ) { updated ->
            viewModel.saveDebt(updated)
            editing = null
        }
    }
}

@Composable
private fun DebtForm(
    env: UiEnv,
    glassMode: GlassMode,
    existing: DebtEntity?,
    initialDirection: String,
    onDismiss: () -> Unit,
    onRecordPayment: ((Long) -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    onSave: (DebtEntity) -> Unit,
) {
    var person by remember { mutableStateOf(existing?.person ?: "") }
    val direction = initialDirection
    val recordedPaid = existing?.paidMinor ?: 0L
    var installmentsExpanded by rememberSaveable {
        mutableStateOf((existing?.installmentCount ?: 0) > 0)
    }
    var confirmingDelete by rememberSaveable { mutableStateOf(false) }
    var paymentError by remember { mutableStateOf(false) }
    var amount by remember {
        mutableStateOf(
            existing?.let { Money.minorToPlain(it.amountMinor, it.currency) } ?: "",
        )
    }
    var currency by remember { mutableStateOf(existing?.currency ?: env.defaultCurrency()) }
    var dateText by remember {
        mutableStateOf(
            env.dateNumeric(
                existing?.let { LocalDate.ofEpochDay(it.startEpochDay) } ?: LocalDate.now(),
            ),
        )
    }
    var installmentCount by remember {
        mutableStateOf(existing?.installmentCount?.takeIf { it > 0 }?.toString() ?: "")
    }
    var installmentAmount by remember {
        mutableStateOf(
            existing?.takeIf { it.installmentAmountMinor > 0 }
                ?.let { Money.minorToPlain(it.installmentAmountMinor, it.currency) } ?: "",
        )
    }
    var payment by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    FormDialog(
        title = stringResource(
            if (direction == "I_OWE") R.string.i_borrowed else R.string.i_lent,
        ),
        glassMode = glassMode,
        onDismiss = onDismiss,
        errorText = if (error) stringResource(R.string.invalid_input) else null,
        onSave = {
            val code = currency.trim().uppercase()
            val amountMinor = Money.parseToMinor(amount, code)
            val date = env.parseDate(dateText)
            val count = if (!installmentsExpanded || installmentCount.isBlank()) {
                0
            } else {
                Money.normalizeDigits(installmentCount).toIntOrNull() ?: -1
            }
            val each = if (!installmentsExpanded || installmentAmount.isBlank()) {
                0L
            } else {
                Money.parseToMinor(installmentAmount, code) ?: -1L
            }
            if (person.isBlank() || !Money.isValidCurrency(code) ||
                amountMinor == null || amountMinor <= 0 || date == null ||
                amountMinor < recordedPaid || count < 0 || each < 0 ||
                ((count > 0) != (each > 0))
            ) {
                error = true
            } else {
                onSave(
                    DebtEntity(
                        id = existing?.id ?: 0,
                        person = person.trim(),
                        direction = direction,
                        amountMinor = amountMinor,
                        paidMinor = recordedPaid,
                        currency = code,
                        startEpochDay = date.toEpochDay(),
                        installmentCount = count,
                        installmentAmountMinor = each,
                        paidInstallments = if (each > 0) {
                            minOf(count.toLong(), recordedPaid / each).toInt()
                        } else 0,
                        calendar = env.calendar.storedValue,
                    ),
                )
            }
        },
    ) {
        NkTextField(
            person, { person = it },
            stringResource(
                if (direction == "I_OWE") R.string.borrowed_from else R.string.lent_to,
            ),
        )
        NkTextField(
            amount,
            { amount = it },
            stringResource(R.string.amount),
            keyboardType = KeyboardType.Decimal,
        )
        CurrencyPicker(env, glassMode, currency, { currency = it }, enabled = recordedPaid == 0L)
        NkTextField(dateText, { dateText = it }, stringResource(R.string.date))
        NkButton(
            text = stringResource(
                if (installmentsExpanded) R.string.loan_hide_installments
                else R.string.loan_add_installments,
            ),
            onClick = { installmentsExpanded = !installmentsExpanded },
            primary = false,
            modifier = Modifier.fillMaxWidth(),
        )
        if (installmentsExpanded) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NkTextField(
                installmentCount,
                { installmentCount = it },
                stringResource(R.string.installment_count),
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f),
            )
            NkTextField(
                installmentAmount,
                { installmentAmount = it },
                stringResource(R.string.installment_amount),
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.weight(1f),
            )
        }
        if (onRecordPayment != null && existing != null &&
            FinanceLogic.debtRemaining(existing) > 0
        ) {
            NkTextField(
                payment,
                { payment = it; paymentError = false },
                stringResource(R.string.record_payment),
                keyboardType = KeyboardType.Decimal,
            )
            NkButton(
                text = stringResource(R.string.record_payment),
                onClick = {
                    val parsed = Money.parseToMinor(payment, existing.currency)
                    if (parsed == null || !FinanceLogic.debtPaymentFits(existing, parsed)) {
                        paymentError = true
                    } else {
                        onRecordPayment(parsed)
                    }
                },
                primary = false,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (paymentError) {
            Text(
                stringResource(R.string.loan_payment_invalid),
                color = LocalNkTokens.current.danger,
            )
        }
        if (onDelete != null) {
            NkButton(
                text = stringResource(R.string.delete),
                onClick = { confirmingDelete = true },
                primary = false,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
    if (confirmingDelete && onDelete != null) {
        ConfirmDialog(
            text = stringResource(R.string.loan_delete_confirm),
            onDismiss = { confirmingDelete = false },
            onConfirm = { confirmingDelete = false; onDelete() },
        )
    }

}

@Composable
fun SplitsSection(
    env: UiEnv,
    state: FinanceState,
    glassMode: GlassMode,
    viewModel: FinanceViewModel,
) {
    var addingPerson by remember { mutableStateOf(false) }
    var addingSplit by remember { mutableStateOf(false) }
    NkSectionTitle(stringResource(R.string.splits_title))
    NkSectionTitle(stringResource(R.string.people_title))
    if (state.people.isEmpty()) NkEmptyState(stringResource(R.string.empty_list))
    state.people.forEach { person ->
        NkListRow(title = person.name)
    }
    NkButton(
        text = stringResource(R.string.add_person),
        onClick = { addingPerson = true },
        primary = false,
        modifier = Modifier.fillMaxWidth(),
    )
    NkSectionTitle(stringResource(R.string.balances))
    val balances = FinanceLogic.splitBalances(state.splits, state.splitShares)
    if (balances.isEmpty()) {
        NkEmptyState(stringResource(R.string.settled))
    } else {
        balances.forEach { (key, balance) ->
            val person = state.people.firstOrNull { it.id == key.first }
            NkListRow(
                title = if (balance > 0) {
                    stringResource(R.string.person_owes_you, person?.name ?: "")
                } else {
                    stringResource(R.string.you_owe_person, person?.name ?: "")
                },
                trailing = env.money(
                    kotlin.math.abs(balance),
                    key.second,
                ),
            )
        }
    }
    NkButton(
        text = stringResource(R.string.add_split),
        onClick = { addingSplit = true },
        modifier = Modifier.fillMaxWidth(),
    )
    state.splits.forEach { split ->
        val payer = state.people.firstOrNull { it.id == split.payerPersonId }
        NkListRow(
            title = split.title,
            subtitle = stringResource(R.string.payer) + ": " + (payer?.name ?: "") +
                " · " + env.date(LocalDate.ofEpochDay(split.dateEpochDay)) +
                if (split.settled) " · " + stringResource(R.string.settled) else "",
            trailing = env.money(split.totalMinor, split.currency),
        )
        if (!split.settled) {
            NkButton(
                text = stringResource(R.string.settle_up),
                onClick = { viewModel.settleSplit(split) },
                primary = false,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
    if (addingPerson) {
        PersonForm(glassMode, onDismiss = { addingPerson = false }) { name ->
            viewModel.savePerson(name)
            addingPerson = false
        }
    }
    if (addingSplit) {
        SplitForm(env, state, glassMode, onDismiss = { addingSplit = false }) { split, shares ->
            viewModel.saveSplit(split, shares)
            addingSplit = false
        }
    }
}

@Composable
private fun PersonForm(
    glassMode: GlassMode,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    FormDialog(
        title = stringResource(R.string.add_person),
        glassMode = glassMode,
        onDismiss = onDismiss,
        errorText = if (error) stringResource(R.string.invalid_input) else null,
        onSave = {
            if (name.isBlank()) error = true else onSave(name.trim())
        },
    ) {
        NkTextField(name, { name = it }, stringResource(R.string.name))
    }
}

@Composable
private fun SplitForm(
    env: UiEnv,
    state: FinanceState,
    glassMode: GlassMode,
    onDismiss: () -> Unit,
    onSave: (SplitExpenseEntity, Map<Long, Long>) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var total by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf(env.defaultCurrency()) }
    var payerId by remember { mutableStateOf(state.people.firstOrNull()?.id) }
    var mode by remember { mutableStateOf("EQUAL") }
    val participants = remember { mutableStateMapOf<Long, Boolean>() }
    val customShares = remember { mutableStateMapOf<Long, String>() }
    var dateText by remember { mutableStateOf(env.dateNumeric(LocalDate.now())) }
    var error by remember { mutableStateOf(false) }
    FormDialog(
        title = stringResource(R.string.add_split),
        glassMode = glassMode,
        onDismiss = onDismiss,
        errorText = if (error) stringResource(R.string.invalid_input) else null,
        onSave = {
            val code = currency.trim().uppercase()
            val totalMinor = Money.parseToMinor(total, code)
            val date = env.parseDate(dateText)
            val participantIds = participants.filterValues { it }.keys.toList()
            val shares: Map<Long, Long>? = when {
                totalMinor == null || participantIds.isEmpty() -> null
                mode == "EQUAL" -> FinanceLogic.equalShares(totalMinor, participantIds)
                else -> {
                    val parsed = participantIds.map { id ->
                        id to Money.parseToMinor(customShares[id] ?: "", code)
                    }
                    if (parsed.any { it.second == null }) {
                        null
                    } else {
                        parsed.associate { it.first to (it.second ?: 0L) }
                    }
                }
            }
            if (title.isBlank() || !Money.isValidCurrency(code) ||
                totalMinor == null || totalMinor <= 0 || date == null ||
                payerId == null || shares == null ||
                shares.values.sum() != totalMinor
            ) {
                error = true
            } else {
                onSave(
                    SplitExpenseEntity(
                        title = title.trim(),
                        totalMinor = totalMinor,
                        currency = code,
                        payerPersonId = payerId ?: 0,
                        dateEpochDay = date.toEpochDay(),
                    ),
                    shares,
                )
            }
        },
    ) {
        NkTextField(title, { title = it }, stringResource(R.string.name))
        NkTextField(
            total,
            { total = it },
            stringResource(R.string.amount),
            keyboardType = KeyboardType.Decimal,
        )
        CurrencyPicker(env, glassMode, currency, { currency = it })
        NkSectionTitle(stringResource(R.string.payer))
        ChipSelector(
            options = state.people.map { it.id.toString() to it.name },
            selectedId = payerId?.toString(),
            onSelect = { payerId = it.toLongOrNull() },
        )
        ChipSelector(
            options = listOf(
                "EQUAL" to stringResource(R.string.split_equal),
                "CUSTOM" to stringResource(R.string.split_custom),
            ),
            selectedId = mode,
            onSelect = { mode = it },
        )
        NkSectionTitle(stringResource(R.string.participants))
        state.people.forEach { person ->
            val included = participants[person.id] == true
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                app.nagikura.design.NkChip(
                    text = person.name,
                    selected = included,
                    onClick = { participants[person.id] = !included },
                )
            }
            if (included && mode == "CUSTOM") {
                NkTextField(
                    value = customShares[person.id] ?: "",
                    onValueChange = { customShares[person.id] = it },
                    label = stringResource(R.string.split_share_amount, person.name),
                    keyboardType = KeyboardType.Decimal,
                )
            }
        }
        NkTextField(dateText, { dateText = it }, stringResource(R.string.date))
    }
}
