// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.design

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.nagikura.R

@Composable
fun NkSectionMenu(
    label: String,
    options: List<Pair<String, String>>,
    selectedId: String,
    onSelect: (String) -> Unit,
    tag: String = "section_menu",
) {
    var expanded by remember { mutableStateOf(false) }
    var anchorWidth by remember { mutableStateOf(0) }
    val shape = RoundedCornerShape(NkSpacing.buttonRadius.dp)
    val tokens = LocalNkTokens.current
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth()
                .onSizeChanged { anchorWidth = it.width }
                .testTag(tag)
                .semantics { contentDescription = label },
            shape = shape,
            border = BorderStroke(1.dp, tokens.divider),
        ) {
            Text(
                options.firstOrNull { it.first == selectedId }?.second ?: label,
                modifier = Modifier.weight(1f),
                color = tokens.textPrimary,
            )
            val rotation = animateFloatAsState(if (expanded) 180f else 0f, label = "menuChevron")
            Icon(
                painterResource(R.drawable.nav_chevron), null,
                Modifier.size(18.dp).graphicsLayer { rotationZ = rotation.value },
                tint = tokens.textSecondary,
            )
        }
        DropdownMenu(
            expanded = expanded && anchorWidth > 0,
            modifier = Modifier.width(with(LocalDensity.current) { anchorWidth.toDp() })
                .testTag("${tag}_popup"),
            shape = shape,
            onDismissRequest = { expanded = false },
            containerColor = tokens.surface,
        ) {
            options.forEach { (id, title) ->
                val active = id == selectedId
                DropdownMenuItem(
                    text = {
                        val color = if (active) tokens.primary else tokens.textPrimary
                        Text(title, color = color)
                    },
                    onClick = {
                        expanded = false
                        onSelect(id)
                    },
                    modifier = Modifier.fillMaxWidth()
                        .testTag("section_option_$id")
                        .semantics { selected = active },
                )
            }
        }
    }
}

/** Animate only the incoming route; the outgoing route cannot intercept a tap. */
@Composable
fun NkRouteFade(content: @Composable () -> Unit) {
    var entered by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (entered) 1f else .72f,
        animationSpec = tween(160),
        label = "routeFade",
    )
    LaunchedEffect(Unit) { entered = true }
    Box(Modifier.graphicsLayer { this.alpha = alpha }) { content() }
}
