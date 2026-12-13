// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import app.nagikura.R
import app.nagikura.date.AppCalendar
import app.nagikura.date.JalaliDate
import app.nagikura.design.LocalNkTokens
import app.nagikura.design.NkCard
import app.nagikura.design.NkEmptyState
import app.nagikura.design.NkSectionTitle
import app.nagikura.design.NkTextField
import app.nagikura.finance.FinanceLogic
import app.nagikura.finance.FinanceState
import app.nagikura.design.NkSectionMenu
import java.time.LocalDate

@Composable
fun ReportsSection(
    env: UiEnv,
    state: FinanceState,
    today: LocalDate = LocalDate.now(),
    showTitle: Boolean = true,
) {
    val tokens = LocalNkTokens.current
    val balances = remember(state.debts) { FinanceLogic.loanBalances(state.debts) }
    val currencies = remember(state.accounts, state.transactions, balances) {
        (state.accounts.map { it.currency } + state.transactions.map { it.currency } +
            balances.keys)
            .distinct().sorted()
    }
    var preferredCurrency by rememberSaveable { mutableStateOf("") }
    val currency = preferredCurrency.takeIf { it in currencies } ?: currencies.firstOrNull()
    var fromText by rememberSaveable(env.calendar.name) {
        val start = if (env.calendar == AppCalendar.JALALI) {
            JalaliDate.fromGregorian(today).copy(day = 1).plusMonths(-5).toGregorian()
        } else {
            today.withDayOfMonth(1).minusMonths(5)
        }
        mutableStateOf(env.dateNumeric(start))
    }
    var toText by rememberSaveable(env.calendar.name) { mutableStateOf(env.dateNumeric(today)) }
    val from = env.parseDate(fromText)?.toEpochDay()
    val to = env.parseDate(toText)?.toEpochDay()

    if (showTitle) NkSectionTitle(stringResource(R.string.reports_title))
    if (currency == null) {
        NkEmptyState(stringResource(R.string.report_empty_period))
        return
    }
    NkCard {
        Column(verticalArrangement = Arrangement.spacedBy(ReportSpacing.gap)) {
            NkSectionMenu(
                label = stringResource(R.string.report_currency),
                options = currencies.map { it to it },
                selectedId = currency,
                onSelect = { preferredCurrency = it },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(ReportSpacing.gap)) {
                NkTextField(
                    fromText,
                    { fromText = it },
                    stringResource(R.string.period_from),
                    modifier = Modifier.weight(1f).testTag("report_from"),
                )
                NkTextField(
                    toText,
                    { toText = it },
                    stringResource(R.string.period_to),
                    modifier = Modifier.weight(1f).testTag("report_to"),
                )
            }
        }
    }
    if (from == null || to == null || from > to) {
        NkEmptyState(stringResource(R.string.report_invalid_period))
        return
    }
    val months = remember(state.transactions, currency, env.calendar, from, to) {
        FinanceLogic.reportByMonth(state.transactions, currency, env.calendar, from, to)
    }
    balances[currency]?.let { balancesForCurrency ->
        NkSectionTitle(stringResource(R.string.loan_current_balances))
        LoanBalanceCard(env, currency, balancesForCurrency)
        Text(
            stringResource(R.string.loan_balances_not_period),
            style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary,
        )
    }
    if (months.isEmpty()) {
        NkEmptyState(stringResource(R.string.report_empty_period))
        return
    }
    val income = months.sumOf { it.income }
    val expenses = months.sumOf { it.expense }
    // These are movements during the filter period, not account balances.
    ReportSummary(env, currency, income, expenses)

    NkSectionTitle(stringResource(R.string.report_by_month))
    MonthlyReport(env, currency, months)

    NkSectionTitle(stringResource(R.string.report_by_category))
    val categories = remember(state.transactions, currency, from, to) {
        FinanceLogic.reportByCategory(state.transactions, currency, from, to)
            .toList().sortedByDescending { it.second }
    }
    if (categories.isEmpty()) {
        NkEmptyState(stringResource(R.string.report_no_expenses))
    } else {
        NkCard(Modifier.testTag("report_categories")) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(ReportSpacing.section),
            ) {
                categories.forEach { (id, total) ->
                    val category = state.categories.firstOrNull { it.id == id }
                    val name = when {
                        category != null -> categoryDisplayName(category)
                        id == null -> stringResource(R.string.report_uncategorized)
                        else -> stringResource(R.string.report_unknown_category)
                    }
                    ReportBreakdownRow(
                        name,
                        env.money(total, currency),
                        FinanceLogic.chartFraction(total, expenses),
                    )
                }
            }
        }
    }

    NkSectionTitle(stringResource(R.string.report_by_account))
    val accounts = remember(state.transactions, currency, from, to) {
        FinanceLogic.reportByAccount(state.transactions, currency, from, to)
            .toList().sortedByDescending { maxOf(it.second.first, it.second.second) }
    }
    NkCard(Modifier.testTag("report_accounts")) {
        Column(verticalArrangement = Arrangement.spacedBy(ReportSpacing.section)) {
            val max = accounts.maxOfOrNull { maxOf(it.second.first, it.second.second) } ?: 0L
            accounts.forEach { (id, totals) ->
                val name = state.accounts.firstOrNull { it.id == id }?.name
                    ?: stringResource(R.string.report_unknown_account)
                Column(verticalArrangement = Arrangement.spacedBy(ReportSpacing.gap)) {
                    Text(
                        name,
                        style = MaterialTheme.typography.titleMedium,
                        color = tokens.textPrimary,
                    )
                    ReportBreakdownRow(
                        stringResource(R.string.income),
                        env.money(totals.first, currency),
                        FinanceLogic.chartFraction(totals.first, max),
                        tokens.success,
                    )
                    ReportBreakdownRow(
                        stringResource(R.string.expense),
                        env.money(totals.second, currency),
                        FinanceLogic.chartFraction(totals.second, max),
                        tokens.danger,
                    )
                }
            }
        }
    }
}
