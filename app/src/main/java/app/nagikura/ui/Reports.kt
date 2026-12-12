// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.nagikura.R
import app.nagikura.date.NagikuraDates
import app.nagikura.design.LocalNkTokens
import app.nagikura.design.NkCard
import app.nagikura.design.NkEmptyState
import app.nagikura.design.NkListRow
import app.nagikura.design.NkSectionTitle
import app.nagikura.design.NkTextField
import app.nagikura.finance.FinanceLogic
import app.nagikura.finance.FinanceState
import java.time.LocalDate

/** One bar in a chart, with its label and formatted value for readability. */
data class ChartBar(
    val label: String,
    val value: Long,
    val valueText: String,
    val color: Color,
)

/** Compose-drawn bar chart; labels and values stay readable, RTL follows layout. */
@Composable
fun NkBarChart(bars: List<ChartBar>, modifier: Modifier = Modifier) {
    val tokens = LocalNkTokens.current
    if (bars.isEmpty()) {
        NkEmptyState(stringResource(R.string.empty_list), modifier)
        return
    }
    val maxValue = bars.maxOf { it.value }
    Column(modifier = modifier.testTag("bar_chart")) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
        ) {
            val slot = size.width / bars.size
            val barWidth = slot * 0.55f
            bars.forEachIndexed { index, bar ->
                val fraction = FinanceLogic.chartFraction(bar.value, maxValue)
                val barHeight = (size.height - 8f) * fraction
                drawRoundRect(
                    color = bar.color,
                    topLeft = Offset(
                        x = index * slot + (slot - barWidth) / 2f,
                        y = size.height - barHeight,
                    ),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(6f, 6f),
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        bars.forEach { bar ->
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = bar.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = bar.valueText,
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textPrimary,
                )
            }
        }
    }
}

@Composable
fun ReportsSection(env: UiEnv, state: FinanceState) {
    val tokens = LocalNkTokens.current
    val currencies = state.accounts.map { it.currency }.distinct()
    var currency by remember { mutableStateOf(currencies.firstOrNull() ?: "IRR") }
    if (currency !in currencies && currencies.isNotEmpty()) currency = currencies.first()
    val today = LocalDate.now()
    var fromText by remember {
        mutableStateOf(env.dateNumeric(today.minusMonths(5).withDayOfMonth(1)))
    }
    var toText by remember { mutableStateOf(env.dateNumeric(today)) }
    val from = env.parseDate(fromText)?.toEpochDay() ?: Long.MIN_VALUE
    val to = env.parseDate(toText)?.toEpochDay() ?: Long.MAX_VALUE
    NkSectionTitle(stringResource(R.string.reports_title))
    if (currencies.isNotEmpty()) {
        ChipSelector(
            options = currencies.map { it to it },
            selectedId = currency,
            onSelect = { currency = it },
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NkTextField(
            fromText,
            { fromText = it },
            stringResource(R.string.period_from),
            modifier = Modifier.weight(1f),
        )
        NkTextField(
            toText,
            { toText = it },
            stringResource(R.string.period_to),
            modifier = Modifier.weight(1f),
        )
    }
    val byMonth = FinanceLogic.reportByMonth(
        state.transactions,
        currency,
        env.calendar,
        from,
        to,
    )
    NkSectionTitle(stringResource(R.string.report_by_month))
    if (byMonth.isEmpty()) {
        NkEmptyState(stringResource(R.string.empty_list))
    } else {
        NkCard {
            NkBarChart(
                bars = byMonth.flatMap { month ->
                    val label = NagikuraDates.monthName(
                        env.calendar,
                        month.month,
                        env.language,
                        env.systemLocales,
                    ) + " " + env.digits(month.year.toString())
                    listOf(
                        ChartBar(
                            label = label + " · " + stringResource(R.string.income),
                            value = month.income,
                            valueText = env.money(month.income, currency),
                            color = tokens.success,
                        ),
                        ChartBar(
                            label = label + " · " + stringResource(R.string.expense),
                            value = month.expense,
                            valueText = env.money(month.expense, currency),
                            color = tokens.danger,
                        ),
                    )
                },
            )
        }
    }
    NkSectionTitle(stringResource(R.string.report_by_category))
    val byCategory = FinanceLogic.reportByCategory(state.transactions, currency, from, to)
    if (byCategory.isEmpty()) {
        NkEmptyState(stringResource(R.string.empty_list))
    } else {
        NkCard {
            NkBarChart(
                bars = byCategory.entries
                    .sortedByDescending { it.value }
                    .map { (categoryId, total) ->
                        val category = state.categories.firstOrNull { it.id == categoryId }
                        ChartBar(
                            label = category?.let { categoryDisplayName(it) } ?: "",
                            value = total,
                            valueText = env.money(total, currency),
                            color = tokens.primary,
                        )
                    },
            )
        }
    }
    NkSectionTitle(stringResource(R.string.report_by_account))
    val byAccount = FinanceLogic.reportByAccount(state.transactions, currency, from, to)
    if (byAccount.isEmpty()) {
        NkEmptyState(stringResource(R.string.empty_list))
    } else {
        byAccount.forEach { (accountId, totals) ->
            val account = state.accounts.firstOrNull { it.id == accountId }
            NkListRow(
                title = account?.name ?: "",
                subtitle = stringResource(R.string.income) + ": " +
                    env.money(totals.first, currency),
                trailing = env.money(-totals.second, currency, signed = true),
                trailingColor = tokens.danger,
            )
        }
        NkCard {
            NkBarChart(
                bars = byAccount.entries.map { (accountId, totals) ->
                    val account = state.accounts.firstOrNull { it.id == accountId }
                    ChartBar(
                        label = account?.name ?: "",
                        value = totals.second,
                        valueText = env.money(totals.second, currency),
                        color = tokens.secondary,
                    )
                },
            )
        }
    }
    Box(modifier = Modifier.height(4.dp))
}
