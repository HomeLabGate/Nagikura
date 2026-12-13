// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.design

import androidx.compose.foundation.background
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Glass choice: manual translucent fills with hairline borders (no blur library).
 * Compose blur only blurs a composable's own content, and a backdrop-capture library
 * is not worth a dependency for navigation chrome; the guide's glass fills over the
 * true-black or soft background read the same, and fallback is the opaque surface.
 */
enum class GlassMode { GLASS, OPAQUE }

fun glassMode(
    reducedTransparency: Boolean,
    batterySaver: Boolean,
    blurAvailable: Boolean = true,
): GlassMode = if (reducedTransparency || batterySaver || !blurAvailable) {
    GlassMode.OPAQUE
} else {
    GlassMode.GLASS
}

@Composable
fun Modifier.glassSurface(
    mode: GlassMode,
    radius: Int = NkSpacing.cardRadius,
    strong: Boolean = false,
): Modifier {
    val tokens = LocalNkTokens.current
    val shape = RoundedCornerShape(radius.dp)
    val fill = when {
        mode == GlassMode.OPAQUE -> tokens.surface
        strong -> tokens.glassFillStrong
        else -> tokens.glassFill
    }
    return this
        .clip(shape)
        .background(fill)
        .border(1.dp, tokens.glassBorder, shape)
}

/** An inline page title; the dock and overlays carry the glass treatment. */
@Composable
fun NkTopBar(
    title: String,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val tokens = LocalNkTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = NkSpacing.screenHorizontal.dp,
                vertical = NkSpacing.screenVertical.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            color = tokens.textPrimary,
            style = MaterialTheme.typography.headlineSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        actions()
    }
}

data class DockItem(val id: String, val label: String, val icon: Int? = null)

@Composable
fun NkGlassDock(
    items: List<DockItem>,
    selectedId: String,
    mode: GlassMode,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNkTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .glassSurface(mode, radius = NkSpacing.dockRadius, strong = true)
            .padding(6.dp)
            .testTag("glass_dock")
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items.forEach { item ->
            val selected = item.id == selectedId
            val fill by animateColorAsState(
                if (selected) tokens.highlight else Color.Transparent,
                label = "dockSelection",
            )
            val ink = if (selected) tokens.primary else tokens.textSecondary
            Column(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = NkSpacing.minTouchTarget.dp)
                    .clip(RoundedCornerShape(NkSpacing.buttonRadius.dp))
                    .background(fill)
                    .selectable(selected = selected, role = Role.Tab) { onSelect(item.id) }
                    .padding(vertical = 6.dp)
                    .testTag("dock_${item.id}"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
            ) {
                item.icon?.let {
                    Icon(painterResource(it), null, Modifier.size(20.dp), tint = ink)
                }
                Text(
                    text = item.label,
                    color = ink,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    fontSize = NkTypeScale.label.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
fun NkGlassPanel(
    mode: GlassMode,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .glassSurface(mode, strong = true)
            .padding(16.dp),
    ) { content() }
}

/** Frosted surface for dialogs and sheets. */
@Composable
fun NkGlassDialogSurface(
    mode: GlassMode,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .glassSurface(mode, strong = true)
            .padding(20.dp),
    ) { content() }
}
