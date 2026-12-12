// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.nagikura.R
import app.nagikura.date.NagikuraDates
import app.nagikura.design.LocalNkTokens
import app.nagikura.design.NkCard
import app.nagikura.design.NkSpacing
import app.nagikura.finance.FinanceLogic

internal object ReportSpacing {
    val gap = 8.dp
    val section = 16.dp
    val rail = 6.dp
    val barWidth = 19.dp
    val monthWidth = 88.dp
    val plotHeight = 108.dp
    val baseline = 1.dp
}

@Composable
internal fun ReportSummary(env: UiEnv, currency: String, income: Long, expenses: Long) {
    val tokens = LocalNkTokens.current
    val net = income - expenses
    NkCard(Modifier.testTag("report_summary")) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(ReportSpacing.section),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(ReportSpacing.gap)) {
                Text(
                    stringResource(R.string.report_net_cash),
                    style = MaterialTheme.typography.labelLarge,
                    color = tokens.textSecondary,
                )
                Text(
                    env.money(net, currency, signed = true),
                    modifier = Modifier.testTag("report_net"),
                    color = when {
                        net > 0 -> tokens.success
                        net < 0 -> tokens.danger
                        else -> tokens.textPrimary
                    },
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    stringResource(R.string.report_net_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary,
                )
            }
            Box(Modifier.fillMaxWidth().height(ReportSpacing.baseline).background(tokens.divider))
            FlowTotals(env, currency, income, expenses)
        }
    }
}

@Composable
private fun FlowTotals(env: UiEnv, currency: String, income: Long, expenses: Long) {
    val tokens = LocalNkTokens.current
    Row(horizontalArrangement = Arrangement.spacedBy(ReportSpacing.gap)) {
        FlowMetric(
            stringResource(R.string.income),
            env.money(income, currency),
            tokens.success,
            Modifier.weight(1f),
        )
        FlowMetric(
            stringResource(R.string.expense),
            env.money(expenses, currency),
            tokens.danger,
            Modifier.weight(1f),
        )
    }
}

@Composable
private fun FlowMetric(label: String, value: String, color: Color, modifier: Modifier) {
    val tokens = LocalNkTokens.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(ReportSpacing.gap)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ReportSpacing.gap),
        ) {
            Box(Modifier.size(ReportSpacing.gap).background(color, CircleShape))
            Text(label, style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
        }
        Text(value, style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
    }
}

@Composable
internal fun MonthlyReport(
    env: UiEnv,
    currency: String,
    months: List<FinanceLogic.MonthTotals>,
) {
    val tokens = LocalNkTokens.current
    fun monthKey(month: FinanceLogic.MonthTotals) = month.year * 12 + month.month
    var selection by rememberSaveable(currency, env.calendar.name) { mutableStateOf<Int?>(null) }
    val current = months.firstOrNull { monthKey(it) == selection } ?: months.last()
    val max = months.maxOf { maxOf(it.income, it.expense) }
    fun monthName(item: FinanceLogic.MonthTotals) = NagikuraDates.monthName(
        env.calendar, item.month, env.language, env.systemLocales,
    )
    NkCard(Modifier.testTag("bar_chart")) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(ReportSpacing.section),
        ) {
            Text(
                stringResource(R.string.report_month, monthName(current),
                    env.digits(current.year.toString())),
                modifier = Modifier.testTag("report_month_selected"),
                color = tokens.textPrimary,
                style = MaterialTheme.typography.titleMedium,
            )
            FlowTotals(env, currency, current.income, current.expense)
            key(currency, env.calendar, monthKey(months.first()), monthKey(months.last())) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectableGroup(),
                    state = rememberLazyListState(initialFirstVisibleItemIndex = months.lastIndex),
                    horizontalArrangement = Arrangement.spacedBy(ReportSpacing.gap),
                ) {
                    items(months, key = ::monthKey) { month ->
                        val caption = stringResource(
                            R.string.report_month,
                            monthName(month),
                            env.digits(month.year.toString()),
                        )
                        val description = stringResource(
                            R.string.report_month_summary,
                            caption,
                            env.money(month.income, currency),
                            env.money(month.expense, currency),
                        )
                        val selected = monthKey(month) == monthKey(current)
                        Column(
                            modifier = Modifier
                                .width(ReportSpacing.monthWidth)
                                .heightIn(min = NkSpacing.minTouchTarget.dp)
                                .clip(RoundedCornerShape(NkSpacing.inputRadius.dp))
                                .background(if (selected) tokens.highlight else tokens.surface)
                                .selectable(selected, role = Role.RadioButton) {
                                    selection = monthKey(month)
                                }
                                .testTag("report_month_${month.year}_${month.month}")
                                .semantics { contentDescription = description }
                                .padding(ReportSpacing.gap),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Row(
                                modifier = Modifier.height(ReportSpacing.plotHeight),
                                horizontalArrangement = Arrangement.spacedBy(ReportSpacing.rail),
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                MonthBar(
                                    FinanceLogic.chartFraction(month.income, max),
                                    tokens.success,
                                )
                                MonthBar(
                                    FinanceLogic.chartFraction(month.expense, max),
                                    tokens.danger,
                                )
                            }
                            Box(
                                Modifier.fillMaxWidth().height(ReportSpacing.baseline)
                                    .background(tokens.divider),
                            )
                            Text(
                                text = monthName(month),
                                modifier = Modifier.padding(top = ReportSpacing.gap),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.textPrimary,
                            )
                            Text(
                                text = env.digits(month.year.toString()),
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.textSecondary,
                            )
                        }
                    }
                }
            }
            Text(
                stringResource(R.string.report_month_hint),
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textSecondary,
            )
        }
    }
}

@Composable
private fun MonthBar(fraction: Float, color: Color) {
    Box(
        Modifier.width(ReportSpacing.barWidth).fillMaxHeight(fraction)
            .background(color, CircleShape),
    )
}

@Composable
internal fun ReportBreakdownRow(
    label: String,
    value: String,
    fraction: Float,
    color: Color = LocalNkTokens.current.primary,
) {
    val tokens = LocalNkTokens.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ReportSpacing.rail),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ReportSpacing.gap),
        ) {
            Text(
                label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall,
                color = tokens.textSecondary,
            )
            Text(
                value, modifier = Modifier.weight(1f), textAlign = TextAlign.End,
                style = MaterialTheme.typography.bodySmall, color = tokens.textPrimary,
            )
        }
        Box(
            Modifier.fillMaxWidth().height(ReportSpacing.rail).clip(CircleShape)
                .background(tokens.divider),
        ) {
            Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(color, CircleShape))
        }
    }
}
