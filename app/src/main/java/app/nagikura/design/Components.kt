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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun NkCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val tokens = LocalNkTokens.current
    val shape = RoundedCornerShape(NkSpacing.cardRadius.dp)
    var boxModifier = modifier
        .fillMaxWidth()
        .clip(shape)
        .background(tokens.surface)
        .border(1.dp, tokens.divider, shape)
    if (onClick != null) boxModifier = boxModifier.clickable(role = Role.Button) { onClick() }
    Box(modifier = boxModifier.padding(16.dp)) { content() }
}

@Composable
fun NkButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    enabled: Boolean = true,
    testTag: String? = null,
    icon: Int? = null,
) {
    val tokens = LocalNkTokens.current
    val shape = RoundedCornerShape(NkSpacing.buttonRadius.dp)
    val background = when {
        !enabled -> tokens.disabled
        primary -> tokens.primary
        else -> tokens.surfaceSecondary
    }
    val foreground = when {
        !enabled -> tokens.textPrimary
        primary -> if (tokens.dark) Color.Black else Color.White
        else -> tokens.textPrimary
    }
    var boxModifier = modifier
        .defaultMinSize(minHeight = NkSpacing.minTouchTarget.dp)
        .clip(shape)
        .background(background)
    if (!primary) boxModifier = boxModifier.border(1.dp, tokens.divider, shape)
    if (enabled) boxModifier = boxModifier.clickable(role = Role.Button) { onClick() }
    if (testTag != null) boxModifier = boxModifier.testTag(testTag)
    Box(
        modifier = boxModifier.padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            icon?.let { Icon(painterResource(it), null, Modifier.size(18.dp), tint = foreground) }
            Text(text = text, color = foreground, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun NkChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null,
) {
    val tokens = LocalNkTokens.current
    val shape = RoundedCornerShape(NkSpacing.chipRadius.dp)
    var boxModifier = modifier
        .defaultMinSize(minHeight = NkSpacing.minTouchTarget.dp)
        .clip(shape)
        .background(if (selected) tokens.highlight else tokens.surface)
        .border(1.dp, if (selected) tokens.primary else tokens.divider, shape)
        .clickable(role = Role.RadioButton) { onClick() }
    if (testTag != null) boxModifier = boxModifier.testTag(testTag)
    Box(
        modifier = boxModifier.padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (selected) tokens.primary else tokens.textSecondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
    }
}

@Composable
fun NkTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    testTag: String? = null,
) {
    val tokens = LocalNkTokens.current
    var fieldModifier = modifier.fillMaxWidth()
    if (testTag != null) fieldModifier = fieldModifier.testTag(testTag)
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = singleLine,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(NkSpacing.inputRadius.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = tokens.primary,
            unfocusedBorderColor = tokens.divider,
            focusedLabelColor = tokens.primary,
            unfocusedLabelColor = tokens.textSecondary,
            focusedTextColor = tokens.textPrimary,
            unfocusedTextColor = tokens.textPrimary,
            cursorColor = tokens.primary,
        ),
        modifier = fieldModifier,
    )
}

@Composable
fun NkSectionTitle(text: String, modifier: Modifier = Modifier) {
    val tokens = LocalNkTokens.current
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = tokens.textPrimary,
        modifier = modifier.padding(vertical = 8.dp),
    )
}

@Composable
fun NkEmptyState(text: String, modifier: Modifier = Modifier) {
    val tokens = LocalNkTokens.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, color = tokens.textMuted)
    }
}

@Composable
fun NkListRow(
    title: String,
    subtitle: String? = null,
    trailing: String? = null,
    trailingColor: Color? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNkTokens.current
    NkCard(modifier = modifier, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, color = tokens.textPrimary, fontWeight = FontWeight.Medium)
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textSecondary,
                    )
                }
            }
            if (trailing != null) {
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = trailing,
                    color = trailingColor ?: tokens.textPrimary,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
fun NkChipRow(
    options: List<Pair<String, String>>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { (id, label) ->
            NkChip(text = label, selected = id == selectedId, onClick = { onSelect(id) })
        }
    }
}
