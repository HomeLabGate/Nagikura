// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.design

import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/** The six core values each Liquid Glass palette defines, copied from the guide PDF. */
data class PaletteCore(
    val background: String,
    val surface: String,
    val primary: String,
    val secondary: String,
    val accent: String,
    val highlight: String,
)

data class NkPalette(
    val id: String,
    val name: String,
    val description: String,
    val light: PaletteCore,
    val dark: PaletteCore,
)

/**
 * Full token set for one palette in one appearance: the palette core plus the guide's
 * shared material and semantic tokens (identical across themes).
 */
data class NkThemeTokens(
    val background: Color,
    val surface: Color,
    val surfaceSecondary: Color,
    val glassFill: Color,
    val glassFillStrong: Color,
    val glassBorder: Color,
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val highlight: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val divider: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val information: Color,
    val disabled: Color,
    val focusRing: Color,
    val dark: Boolean,
)

/** Kakehashi base values, kept as the reference the shapes/spacing/type come from. */
object KakehashiBase {
    val background = Color(0xFF000000)
    val surface = Color(0xFF0B0B0C)
    val surfaceHigh = Color(0xFF1D1C1D)
    val ink = Color(0xFFF2F0EB)
    val muted = Color(0xFF9A9A9E)
    val faint = Color(0xFF89898E)
    val accent = Color(0xFFE8E1D4)
    val teal = Color(0xFF2DD4BF)
    val danger = Color(0xFFFF453A)
    val line = Color(0xFF26262A)
}

/** Kakehashi radii, spacing and touch targets, in dp. */
object NkSpacing {
    const val screenHorizontal = 18
    const val screenVertical = 10
    const val cardRadius = 20
    const val buttonRadius = 16
    const val inputRadius = 14
    const val chipRadius = 999
    const val dockRadius = 32
    const val minTouchTarget = 48
}

/** Kakehashi type sizes, in sp. */
object NkTypeScale {
    const val screenTitle = 28
    const val appTitle = 23
    const val body = 16
    const val secondary = 14
    const val caption = 12
    const val label = 11
}

internal fun hexColor(hex: String): Color {
    val value = hex.removePrefix("#").toLong(16)
    return Color(0xFF000000 or value)
}

fun NkPalette.tokens(dark: Boolean): NkThemeTokens {
    val core = if (dark) this.dark else light
    return if (dark) {
        NkThemeTokens(
            background = hexColor(core.background),
            surface = hexColor(core.surface),
            surfaceSecondary = hexColor("#101010"),
            glassFill = Color(0x0DFFFFFF),
            glassFillStrong = Color(0x17FFFFFF),
            glassBorder = Color(0x24FFFFFF),
            primary = hexColor(core.primary),
            secondary = hexColor(core.secondary),
            accent = hexColor(core.accent),
            highlight = hexColor(core.highlight),
            textPrimary = hexColor("#F5F5F7"),
            textSecondary = hexColor("#A1A1AA"),
            textMuted = hexColor("#71717A"),
            divider = hexColor("#252525"),
            success = hexColor("#00FF00"),
            warning = hexColor("#FBBF24"),
            danger = hexColor("#FF0000"),
            information = hexColor("#60A5FA"),
            disabled = hexColor("#52525B"),
            focusRing = hexColor("#A5B4FC"),
            dark = true,
        )
    } else {
        NkThemeTokens(
            background = hexColor(core.background),
            surface = hexColor(core.surface),
            surfaceSecondary = hexColor(core.highlight),
            glassFill = hexColor(core.surface).copy(alpha = .60f),
            glassFillStrong = hexColor(core.surface).copy(alpha = .85f),
            glassBorder = hexColor(core.surface).copy(alpha = .80f),
            primary = hexColor(core.primary),
            secondary = hexColor(core.secondary),
            accent = hexColor(core.accent),
            highlight = hexColor(core.highlight),
            textPrimary = hexColor("#191C27"),
            textSecondary = hexColor("#656B78"),
            textMuted = hexColor("#858B99"),
            divider = hexColor("#E4E7EF"),
            success = hexColor("#007A00"),
            warning = hexColor("#B45309"),
            danger = hexColor("#B00000"),
            information = hexColor("#1D4ED8"),
            disabled = hexColor("#A1A1AA"),
            focusRing = hexColor("#6366F1"),
            dark = false,
        )
    }
}

/** WCAG contrast ratio between two opaque colors, 1.0 to 21.0. */
fun contrastRatio(first: Color, second: Color): Double {
    val lighter = max(relativeLuminance(first), relativeLuminance(second))
    val darker = min(relativeLuminance(first), relativeLuminance(second))
    return (lighter + 0.05) / (darker + 0.05)
}

private fun relativeLuminance(color: Color): Double {
    fun channel(value: Float): Double {
        val v = value.toDouble()
        return if (v <= 0.03928) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
    }
    return 0.2126 * channel(color.red) + 0.7152 * channel(color.green) +
        0.0722 * channel(color.blue)
}
