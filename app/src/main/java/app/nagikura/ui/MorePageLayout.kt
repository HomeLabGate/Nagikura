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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import app.nagikura.R
import app.nagikura.design.LocalNkTokens
import app.nagikura.design.NkSectionTitle
import app.nagikura.design.NkSpacing
import app.nagikura.design.NkPalette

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
    )),
    MoreGroup(R.string.settings_title, listOf(
        MorePage(
            "appearance", R.string.appearance_title,
            R.string.more_appearance_hint, R.drawable.more_settings,
        ),
        MorePage(
            "themes", R.string.theme_title,
            R.string.more_themes_hint, R.drawable.more_tag,
        ),
        MorePage(
            "preferences", R.string.preferences_title,
            R.string.more_preferences_hint, R.drawable.more_settings,
        ),
        MorePage(
            "privacy", R.string.settings_privacy,
            R.string.more_privacy_hint, R.drawable.more_tag,
        ),
        MorePage(
            "about", R.string.about_title,
            R.string.more_about_hint, R.drawable.more_message,
        ),
    )),
)

@Composable
internal fun MorePageLayout(
    listState: LazyListState,
    expanded: List<String>,
    onToggle: (String) -> Unit,
    palettes: List<NkPalette>,
    themeRow: @Composable (NkPalette) -> Unit,
    sectionBody: @Composable (String) -> Unit,
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().testTag("more_overview"),
        contentPadding = PaddingValues(
            horizontal = NkSpacing.screenHorizontal.dp,
            vertical = NkSpacing.screenVertical.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        moreGroups.forEach { group ->
            item(key = "more_group_${group.title}") {
                NkSectionTitle(stringResource(group.title), Modifier.padding(top = 4.dp))
            }
            group.pages.forEach { page ->
                val open = page.id in expanded
                item(key = "more_link_${page.id}") {
                    MoreLink(page, open, onToggle)
                }
                if (open && page.id == "themes") {
                    items(palettes, key = { "more_theme_${it.id}" }) { palette ->
                        themeRow(palette)
                    }
                } else if (open) {
                    item(key = "more_content_${page.id}") {
                        Column(
                            modifier = Modifier.fillMaxWidth().testTag("more_body_${page.id}"),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) { sectionBody(page.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreLink(page: MorePage, expanded: Boolean, onToggle: (String) -> Unit) {
    val tokens = LocalNkTokens.current
    val status = stringResource(if (expanded) R.string.more_expanded else R.string.more_collapsed)
    Row(
        modifier = Modifier.fillMaxWidth()
            .heightIn(min = NkSpacing.minTouchTarget.dp)
            .clip(RoundedCornerShape(NkSpacing.cardRadius.dp))
            .background(if (expanded) tokens.surfaceSecondary else tokens.surface)
            .clickable(role = Role.Button) { onToggle(page.id) }
            .semantics { stateDescription = status }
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
        val direction = if (expanded) 180f else 0f
        Icon(
            painterResource(R.drawable.nav_chevron), null,
            Modifier.size(16.dp).rotate(direction), tint = tokens.textSecondary,
        )
    }
}
