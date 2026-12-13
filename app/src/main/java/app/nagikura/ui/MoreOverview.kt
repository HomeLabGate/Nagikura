// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.nagikura.R
import app.nagikura.design.LocalNkTokens
import app.nagikura.design.NkSectionTitle
import app.nagikura.design.NkSpacing

internal data class MorePage(val id: String, val title: Int, val detail: Int, val icon: Int)
internal data class MoreGroup(val title: Int, val pages: List<MorePage>)

internal val moreGroups = listOf(
    MoreGroup(R.string.more_wallet, listOf(
        MorePage(
            "accounts", R.string.tab_accounts,
            R.string.more_accounts_hint, R.drawable.more_wallet,
        ),
        MorePage(
            "categories", R.string.categories_title,
            R.string.more_categories_hint, R.drawable.more_tag,
        ),
    )),
    MoreGroup(R.string.more_people, listOf(
        MorePage(
            "debts", R.string.debts_title,
            R.string.more_debts_hint, R.drawable.more_debts,
        ),
        MorePage(
            "splits", R.string.splits_title,
            R.string.more_splits_hint, R.drawable.more_people,
        ),
    )),
    MoreGroup(R.string.more_setup, listOf(
        MorePage(
            "sms", R.string.sms_title,
            R.string.more_sms_hint, R.drawable.more_message,
        ),
        MorePage(
            "settings", R.string.settings_title,
            R.string.more_settings_hint, R.drawable.more_settings,
        ),
    )),
)

@Composable
internal fun MoreOverview(onSelect: (String) -> Unit) {
    val tokens = LocalNkTokens.current
    ScreenColumn(Modifier.testTag("more_overview")) {
        moreGroups.forEach { group ->
            NkSectionTitle(stringResource(group.title))
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(NkSpacing.cardRadius.dp))
                    .background(tokens.surface),
            ) {
                group.pages.forEachIndexed { index, page ->
                    if (index != 0) HorizontalDivider(
                        modifier = Modifier.padding(start = 62.dp, end = 14.dp),
                        color = tokens.divider,
                    )
                    MoreLink(page, onSelect)
                }
            }
        }
    }
}

@Composable
private fun MoreLink(page: MorePage, onSelect: (String) -> Unit) {
    val tokens = LocalNkTokens.current
    Row(
        modifier = Modifier.fillMaxWidth()
            .heightIn(min = NkSpacing.minTouchTarget.dp)
            .clickable(role = Role.Button) { onSelect(page.id) }
            .testTag("more_${page.id}")
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(tokens.highlight),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(page.icon), null, Modifier.size(19.dp), tint = tokens.primary)
        }
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(page.title),
                color = tokens.textPrimary,
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                stringResource(page.detail),
                color = tokens.textSecondary,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        val direction = if (LocalLayoutDirection.current == LayoutDirection.Ltr) -90f else 90f
        Icon(
            painterResource(R.drawable.nav_chevron), null,
            Modifier.size(16.dp).rotate(direction), tint = tokens.textSecondary,
        )
    }
}
