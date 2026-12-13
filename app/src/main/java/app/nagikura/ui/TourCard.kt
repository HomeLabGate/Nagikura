// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.nagikura.R
import app.nagikura.design.LocalNkTokens
import app.nagikura.design.NkButton
import app.nagikura.design.NkCard
import app.nagikura.design.NkSpacing

internal data class TourStep(val tab: String, val title: Int, val detail: Int)

internal val tourSteps = listOf(
    TourStep("home", R.string.tab_home, R.string.tour_home),
    TourStep("transactions", R.string.tab_activity, R.string.tour_activity),
    TourStep("plan", R.string.tab_plan, R.string.tour_plan),
    TourStep("reports", R.string.reports_title, R.string.tour_reports),
    TourStep("more", R.string.more_people, R.string.tour_people),
    TourStep("more", R.string.sms_title, R.string.tour_sms),
    TourStep("more", R.string.settings_title, R.string.tour_settings),
)

@Composable
internal fun TourCard(index: Int, onSkip: () -> Unit, onNext: () -> Unit) {
    val step = tourSteps[index]
    val tokens = LocalNkTokens.current
    NkCard(
        modifier = Modifier
            .padding(horizontal = NkSpacing.screenHorizontal.dp)
            .testTag("guide_tour"),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                stringResource(R.string.tour_progress, index + 1, tourSteps.size),
                style = MaterialTheme.typography.labelMedium,
                color = tokens.textSecondary,
            )
            Column(
                modifier = Modifier.heightIn(max = 96.dp).verticalScroll(rememberScrollState()),
            ) {
                Text(
                    stringResource(step.title),
                    style = MaterialTheme.typography.titleMedium,
                    color = tokens.textPrimary,
                )
                Text(stringResource(step.detail), color = tokens.textSecondary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NkButton(stringResource(R.string.tour_skip), onSkip, Modifier.weight(1f),
                    primary = false, testTag = "tour_skip")
                NkButton(
                    stringResource(
                        if (index == tourSteps.lastIndex) R.string.tour_done else R.string.tour_next,
                    ),
                    onNext, Modifier.weight(1f), testTag = "tour_next",
                )
            }
        }
    }
}
