// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import app.nagikura.R
import app.nagikura.settings.Appearance

val LocalNkTokens = staticCompositionLocalOf<NkThemeTokens> {
    error("NkTheme not applied")
}

/**
 * Vazirmatn (SIL OFL 1.1, license in docs/licenses) covers Persian and Latin in one
 * family, so titles and body share it in both languages.
 */
val NkFontFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
)

private fun nkTypography(): Typography {
    fun style(size: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
        fontFamily = NkFontFamily,
        fontSize = size.sp,
        lineHeight = (size * 1.2f).sp,
        fontWeight = weight,
    )
    return Typography(
        headlineLarge = style(NkTypeScale.screenTitle, FontWeight.Bold),
        headlineMedium = style(NkTypeScale.appTitle, FontWeight.Bold),
        titleLarge = style(21, FontWeight.Medium),
        titleMedium = style(NkTypeScale.body, FontWeight.Medium),
        bodyLarge = style(NkTypeScale.body),
        bodyMedium = style(NkTypeScale.secondary),
        bodySmall = style(NkTypeScale.caption),
        labelLarge = style(NkTypeScale.secondary, FontWeight.Medium),
        labelMedium = style(NkTypeScale.caption, FontWeight.Medium),
        labelSmall = style(NkTypeScale.label, FontWeight.Bold),
    )
}

@Composable
fun NkTheme(
    palette: NkPalette,
    appearance: Appearance,
    content: @Composable () -> Unit,
) {
    val dark = appearance.isDark(isSystemInDarkTheme())
    val tokens = palette.tokens(dark)
    val scheme = if (dark) {
        darkColorScheme(
            primary = tokens.primary,
            onPrimary = Color.Black,
            secondary = tokens.secondary,
            onSecondary = Color.Black,
            tertiary = tokens.accent,
            background = tokens.background,
            onBackground = tokens.textPrimary,
            surface = tokens.surface,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.surfaceSecondary,
            onSurfaceVariant = tokens.textSecondary,
            outline = tokens.divider,
            error = tokens.danger,
        )
    } else {
        lightColorScheme(
            primary = tokens.primary,
            onPrimary = Color.White,
            secondary = tokens.secondary,
            onSecondary = Color.White,
            tertiary = tokens.accent,
            background = tokens.background,
            onBackground = tokens.textPrimary,
            surface = tokens.surface,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.surfaceSecondary,
            onSurfaceVariant = tokens.textSecondary,
            outline = tokens.divider,
            error = tokens.danger,
        )
    }
    CompositionLocalProvider(LocalNkTokens provides tokens) {
        MaterialTheme(colorScheme = scheme, typography = nkTypography(), content = content)
    }
}
