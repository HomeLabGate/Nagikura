// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import app.nagikura.R
import app.nagikura.design.LocalNkTokens
import app.nagikura.design.NkCard
import app.nagikura.finance.FinanceLogic

@Composable
internal fun LoanBalanceCard(env: UiEnv, currency: String, totals: FinanceLogic.LoanBalances) {
    val tokens = LocalNkTokens.current
    NkCard {
        Column(verticalArrangement = Arrangement.spacedBy(ReportSpacing.gap)) {
            Text(currency, style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
            Text(
                stringResource(R.string.loan_to_repay, env.money(totals.toRepay, currency)),
                color = tokens.textSecondary,
            )
            Text(
                stringResource(R.string.loan_to_receive, env.money(totals.toReceive, currency)),
                color = tokens.textSecondary,
            )
        }
    }
}
