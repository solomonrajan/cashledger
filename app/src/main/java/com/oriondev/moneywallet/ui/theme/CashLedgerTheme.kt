/*
 * Copyright (c) 2026 solomonrajan.
 *
 * This file is part of MoneyWallet.
 *
 * MoneyWallet is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * MoneyWallet is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with MoneyWallet.  If not, see <http://www.gnu.org/licenses/>.
 */

package com.oriondev.moneywallet.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.google.android.material.color.DynamicColors
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.ui.view.theme.Util

val GoogleSansFontFamily = FontFamily(
    Font(R.font.google_sans)
)

val GoogleSansCodeFontFamily = FontFamily(
    Font(R.font.google_sans_code_regular, FontWeight.Normal),
    Font(R.font.google_sans_code_bold, FontWeight.Bold)
)

private val BaseTypography = Typography()

val CashLedgerTypography = Typography(
    displayLarge = BaseTypography.displayLarge.copy(fontFamily = GoogleSansFontFamily),
    displayMedium = BaseTypography.displayMedium.copy(fontFamily = GoogleSansFontFamily),
    displaySmall = BaseTypography.displaySmall.copy(fontFamily = GoogleSansFontFamily),
    headlineLarge = BaseTypography.headlineLarge.copy(fontFamily = GoogleSansFontFamily),
    headlineMedium = BaseTypography.headlineMedium.copy(fontFamily = GoogleSansFontFamily),
    headlineSmall = BaseTypography.headlineSmall.copy(fontFamily = GoogleSansFontFamily),
    titleLarge = BaseTypography.titleLarge.copy(fontFamily = GoogleSansFontFamily),
    titleMedium = BaseTypography.titleMedium.copy(fontFamily = GoogleSansFontFamily),
    titleSmall = BaseTypography.titleSmall.copy(fontFamily = GoogleSansFontFamily),
    bodyLarge = BaseTypography.bodyLarge.copy(fontFamily = GoogleSansFontFamily),
    bodyMedium = BaseTypography.bodyMedium.copy(fontFamily = GoogleSansFontFamily),
    bodySmall = BaseTypography.bodySmall.copy(fontFamily = GoogleSansFontFamily),
    labelLarge = BaseTypography.labelLarge.copy(fontFamily = GoogleSansFontFamily),
    labelMedium = BaseTypography.labelMedium.copy(fontFamily = GoogleSansFontFamily),
    labelSmall = BaseTypography.labelSmall.copy(fontFamily = GoogleSansFontFamily)
)

/**
 * Resolves a Material Design 3 [ColorScheme] that honors Android 12+ wallpaper-based
 * dynamic color when available and falls back to a tonal palette derived from [ThemeEngine].
 */
fun buildM3ColorScheme(context: Context, theme: ITheme): ColorScheme {
    val isDeepDark = theme.mode == ThemeEngine.Mode.DEEP_DARK
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && DynamicColors.isDynamicColorAvailable()) {
        val dynamic = runCatching {
            if (theme.isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }.getOrNull()
        if (dynamic != null) {
            return if (isDeepDark) {
                dynamic.copy(
                    background = Color.Black,
                    surface = Color.Black,
                    surfaceContainerLowest = Color.Black,
                    surfaceContainerLow = Color(0xFF0E0E11),
                    surfaceContainer = Color(0xFF16161A),
                    surfaceContainerHigh = Color(0xFF1E1E24),
                    surfaceContainerHighest = Color(0xFF26262E)
                )
            } else {
                dynamic
            }
        }
    }

    val primary = Color(theme.colorPrimary)
    val accent = Color(theme.colorAccent)
    val onPrimary = if (Util.isColorLight(theme.colorPrimary)) Color(0xFF1B1B1F) else Color.White

    return if (theme.isDark) {
        val baseSurface = if (isDeepDark) Color.Black else Color(0xFF121316)
        val primaryTonal = lerp(primary, Color.White, 0.35f)
        val containerDark = lerp(primary, baseSurface, 0.72f)
        val secondaryContainerDark = lerp(primary, Color(0xFF1F222A), 0.78f)
        darkColorScheme(
            primary = primaryTonal,
            onPrimary = Color(0xFF0E1A2B),
            primaryContainer = containerDark,
            onPrimaryContainer = lerp(primary, Color.White, 0.85f),
            secondary = lerp(accent, Color.White, 0.35f),
            onSecondary = Color(0xFF2B1010),
            secondaryContainer = secondaryContainerDark,
            onSecondaryContainer = Color(0xFFE3E7F0),
            tertiary = lerp(accent, Color.White, 0.45f),
            onTertiary = Color(0xFF2B1010),
            background = baseSurface,
            onBackground = Color(0xFFE6E6EA),
            surface = baseSurface,
            onSurface = Color(0xFFE6E6EA),
            surfaceVariant = if (isDeepDark) Color(0xFF1E1F24) else Color(0xFF26282F),
            onSurfaceVariant = Color(0xFFC4C6D0),
            surfaceContainerLowest = baseSurface,
            surfaceContainerLow = if (isDeepDark) Color(0xFF0D0E12) else Color(0xFF191B20),
            surfaceContainer = if (isDeepDark) Color(0xFF14151A) else Color(0xFF1F2127),
            surfaceContainerHigh = if (isDeepDark) Color(0xFF1B1D23) else Color(0xFF272930),
            surfaceContainerHighest = if (isDeepDark) Color(0xFF23252C) else Color(0xFF31333B),
            outline = Color(0xFF8E9099),
            outlineVariant = Color(0xFF44474F),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF93000A),
            onErrorContainer = Color(0xFFFFDAD6)
        )
    } else {
        val primaryContainerLight = lerp(primary, Color.White, 0.82f)
        val secondaryContainerLight = lerp(primary, Color(0xFFF3F4F9), 0.86f)
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainerLight,
            onPrimaryContainer = lerp(primary, Color.Black, 0.65f),
            secondary = accent,
            onSecondary = if (Util.isColorLight(theme.colorAccent)) Color(0xFF1B1B1F) else Color.White,
            secondaryContainer = secondaryContainerLight,
            onSecondaryContainer = Color(0xFF1A1C22),
            tertiary = accent,
            onTertiary = Color.White,
            background = Color(0xFFFAF9FD),
            onBackground = Color(0xFF1A1B20),
            surface = Color(0xFFFAF9FD),
            onSurface = Color(0xFF1A1B20),
            surfaceVariant = Color(0xFFE1E2EC),
            onSurfaceVariant = Color(0xFF44474F),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = Color(0xFFF4F3F8),
            surfaceContainer = Color(0xFFEEEDF4),
            surfaceContainerHigh = Color(0xFFE8E7EE),
            surfaceContainerHighest = Color(0xFFE2E2E9),
            outline = Color(0xFF74777F),
            outlineVariant = Color(0xFFC4C6D0),
            error = Color(0xFFBA1A1A),
            onError = Color.White,
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002)
        )
    }
}

/**
 * Background canvas behind Material 3 segmented list cards.
 * Uses a tinted tonal container in light mode so `surfaceContainerLowest` cards stand out,
 * and `surface` in dark mode so `surfaceContainer` cards stand out.
 */
fun segmentedListCanvasColor(colorScheme: ColorScheme, isDark: Boolean): Color {
    return if (isDark) colorScheme.surface else colorScheme.surfaceContainer
}

/**
 * Default container color for an unselected Material 3 segmented list item.
 */
fun segmentedListItemColor(colorScheme: ColorScheme, isDark: Boolean): Color {
    return if (isDark) colorScheme.surfaceContainer else colorScheme.surfaceContainerLowest
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CashLedgerTheme(
    theme: ITheme = ThemeEngine.getTheme(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = remember(
        context,
        theme.mode,
        theme.colorPrimary,
        theme.colorAccent,
        theme.isDark
    ) {
        buildM3ColorScheme(context, theme)
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = CashLedgerTypography,
        motionScheme = MotionScheme.expressive(),
        content = content
    )
}
