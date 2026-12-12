// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.nagikura.R
import app.nagikura.settings.Appearance

@Composable
fun AppearancePicker(
    selected: Appearance,
    onSelect: (Appearance) -> Unit,
) {
    NkSectionTitle(stringResource(R.string.appearance_title))
    NkChipRow(
        options = listOf(
            Appearance.LIGHT.storedValue to stringResource(R.string.appearance_light),
            Appearance.OLED_DARK.storedValue to stringResource(R.string.appearance_oled),
            Appearance.SYSTEM.storedValue to stringResource(R.string.appearance_system),
        ),
        selectedId = selected.storedValue,
        onSelect = { id -> onSelect(Appearance.fromStored(id)) },
    )
}

@Composable
fun ReducedTransparencyRow(
    enabled: Boolean,
    onChange: (Boolean) -> Unit,
) {
    val tokens = LocalNkTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.reduced_transparency),
            color = tokens.textPrimary,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = enabled, onCheckedChange = onChange)
    }
}

/** Preview cards, not color dots: surface, button, text hierarchy and swatches. */
@Composable
fun ThemePicker(
    selectedThemeId: String,
    dark: Boolean,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    NkSectionTitle(stringResource(R.string.theme_title))
    LazyColumn(
        modifier = modifier.testTag("theme_picker"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(NkPalettes.all, key = { it.id }) { palette ->
            ThemePreviewCard(
                palette = palette,
                dark = dark,
                selected = palette.id == selectedThemeId,
                onClick = { onSelect(palette.id) },
            )
        }
    }
}

@Composable
private fun ThemePreviewCard(
    palette: NkPalette,
    dark: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val preview = palette.tokens(dark)
    val shape = RoundedCornerShape(NkSpacing.cardRadius.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(preview.background)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) preview.primary else preview.divider,
                shape = shape,
            )
            .clickable(role = Role.RadioButton) { onClick() }
            .padding(16.dp)
            .testTag("theme_${palette.id}"),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = palette.name,
                color = preview.textPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            if (selected) {
                Text(
                    text = stringResource(R.string.selected_label),
                    color = preview.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = palette.description,
            style = MaterialTheme.typography.bodySmall,
            color = preview.textSecondary,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(preview.surface)
                .border(1.dp, preview.divider, RoundedCornerShape(14.dp))
                .padding(12.dp),
        ) {
            Column {
                Text(text = stringResource(R.string.gallery_sample), color = preview.textPrimary)
                Text(
                    text = stringResource(R.string.gallery_secondary),
                    style = MaterialTheme.typography.bodySmall,
                    color = preview.textSecondary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(NkSpacing.buttonRadius.dp))
                            .background(preview.primary)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.gallery_button),
                            color = if (dark) preview.background else preview.surface,
                        )
                    }
                    listOf(preview.primary, preview.secondary, preview.accent).forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(color),
                        )
                    }
                }
            }
        }
    }
}

/** Base and glass components in the current theme, for checking both appearances. */
@Composable
fun DesignGallery(mode: GlassMode, modifier: Modifier = Modifier) {
    val tokens = LocalNkTokens.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("design_gallery"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        NkSectionTitle(stringResource(R.string.gallery_title))
        NkGlassTopBar(title = stringResource(R.string.app_name), mode = mode)
        NkCard {
            Column {
                Text(text = stringResource(R.string.gallery_sample), color = tokens.textPrimary)
                Text(
                    text = stringResource(R.string.gallery_secondary),
                    color = tokens.textSecondary,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NkButton(text = stringResource(R.string.gallery_button), onClick = {})
            NkButton(text = stringResource(R.string.cancel), onClick = {}, primary = false)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NkChip(text = stringResource(R.string.selected_label), selected = true, onClick = {})
            NkChip(text = stringResource(R.string.all), selected = false, onClick = {})
        }
        NkTextField(value = "", onValueChange = {}, label = stringResource(R.string.search))
        NkGlassPanel(mode = mode) {
            Text(text = stringResource(R.string.gallery_sample), color = tokens.textPrimary)
        }
        NkGlassDialogSurface(mode = mode) {
            Text(text = stringResource(R.string.gallery_sample), color = tokens.textPrimary)
        }
        NkGlassDock(
            items = listOf(
                DockItem("home", stringResource(R.string.tab_home)),
                DockItem("more", stringResource(R.string.tab_more)),
            ),
            selectedId = "home",
            mode = mode,
            onSelect = {},
        )
    }
}
