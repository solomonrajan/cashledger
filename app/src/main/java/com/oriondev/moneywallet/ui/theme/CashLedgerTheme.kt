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

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.google.android.material.color.utilities.Hct
import com.google.android.material.color.utilities.SchemeTonalSpot
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine

/** Material Amber 500 default seed used to derive the app-wide M3 Tonal Spot color scheme. */
const val AMBER_SEED_COLOR_ARGB: Int = 0xFFFFC107.toInt()

/** Official Material Color Utilities contrast level for High Contrast (WCAG AAA 7:1+ targets). */
const val HIGH_CONTRAST_LEVEL: Double = 1.0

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
 * Resolves a Material Design 3 **Tonal Spot (High Contrast)** [ColorScheme] generated from an
 * Amber seed (`#FFC107`) by default, or from [ThemeEngine]'s custom/preview primary color when
 * explicitly overridden in Settings.
 */
@Suppress("UNUSED_PARAMETER")
fun buildM3ColorScheme(context: Context, theme: ITheme): ColorScheme {
    val isDeepDark = theme.mode == ThemeEngine.Mode.DEEP_DARK
    val seedColor = if (theme is ThemeEngine) {
        theme.resolveSeedColor()
    } else {
        theme.colorPrimary
    }
    return buildTonalSpotM3ColorScheme(
        seedColorArgb = seedColor,
        isDark = theme.isDark,
        isDeepDark = isDeepDark,
        contrastLevel = HIGH_CONTRAST_LEVEL
    )
}

/**
 * Generates an official Material Design 3 **Tonal Spot** [ColorScheme] (`SchemeTonalSpot`) from
 * [seedColorArgb] at [contrastLevel] (defaulting to [HIGH_CONTRAST_LEVEL] = `1.0`, shifting
 * primary/container roles to higher-contrast tones to meet WCAG AAA 7:1+ contrast ratios).
 */
@SuppressLint("RestrictedApi")
fun buildTonalSpotM3ColorScheme(
    seedColorArgb: Int = AMBER_SEED_COLOR_ARGB,
    isDark: Boolean,
    isDeepDark: Boolean = false,
    contrastLevel: Double = HIGH_CONTRAST_LEVEL
): ColorScheme {
    val scheme = SchemeTonalSpot(Hct.fromInt(seedColorArgb), isDark, contrastLevel)
    val base = if (isDark) {
        darkColorScheme(
            primary = Color(scheme.primary),
            onPrimary = Color(scheme.onPrimary),
            primaryContainer = Color(scheme.primaryContainer),
            onPrimaryContainer = Color(scheme.onPrimaryContainer),
            inversePrimary = Color(scheme.inversePrimary),
            secondary = Color(scheme.secondary),
            onSecondary = Color(scheme.onSecondary),
            secondaryContainer = Color(scheme.secondaryContainer),
            onSecondaryContainer = Color(scheme.onSecondaryContainer),
            tertiary = Color(scheme.tertiary),
            onTertiary = Color(scheme.onTertiary),
            tertiaryContainer = Color(scheme.tertiaryContainer),
            onTertiaryContainer = Color(scheme.onTertiaryContainer),
            background = Color(scheme.background),
            onBackground = Color(scheme.onBackground),
            surface = Color(scheme.surface),
            onSurface = Color(scheme.onSurface),
            surfaceVariant = Color(scheme.surfaceVariant),
            onSurfaceVariant = Color(scheme.onSurfaceVariant),
            surfaceTint = Color(scheme.surfaceTint),
            inverseSurface = Color(scheme.inverseSurface),
            inverseOnSurface = Color(scheme.inverseOnSurface),
            error = Color(scheme.error),
            onError = Color(scheme.onError),
            errorContainer = Color(scheme.errorContainer),
            onErrorContainer = Color(scheme.onErrorContainer),
            outline = Color(scheme.outline),
            outlineVariant = Color(scheme.outlineVariant),
            scrim = Color(scheme.scrim),
            surfaceBright = Color(scheme.surfaceBright),
            surfaceDim = Color(scheme.surfaceDim),
            surfaceContainer = Color(scheme.surfaceContainer),
            surfaceContainerHigh = Color(scheme.surfaceContainerHigh),
            surfaceContainerHighest = Color(scheme.surfaceContainerHighest),
            surfaceContainerLow = Color(scheme.surfaceContainerLow),
            surfaceContainerLowest = Color(scheme.surfaceContainerLowest)
        )
    } else {
        lightColorScheme(
            primary = Color(scheme.primary),
            onPrimary = Color(scheme.onPrimary),
            primaryContainer = Color(scheme.primaryContainer),
            onPrimaryContainer = Color(scheme.onPrimaryContainer),
            inversePrimary = Color(scheme.inversePrimary),
            secondary = Color(scheme.secondary),
            onSecondary = Color(scheme.onSecondary),
            secondaryContainer = Color(scheme.secondaryContainer),
            onSecondaryContainer = Color(scheme.onSecondaryContainer),
            tertiary = Color(scheme.tertiary),
            onTertiary = Color(scheme.onTertiary),
            tertiaryContainer = Color(scheme.tertiaryContainer),
            onTertiaryContainer = Color(scheme.onTertiaryContainer),
            background = Color(scheme.background),
            onBackground = Color(scheme.onBackground),
            surface = Color(scheme.surface),
            onSurface = Color(scheme.onSurface),
            surfaceVariant = Color(scheme.surfaceVariant),
            onSurfaceVariant = Color(scheme.onSurfaceVariant),
            surfaceTint = Color(scheme.surfaceTint),
            inverseSurface = Color(scheme.inverseSurface),
            inverseOnSurface = Color(scheme.inverseOnSurface),
            error = Color(scheme.error),
            onError = Color(scheme.onError),
            errorContainer = Color(scheme.errorContainer),
            onErrorContainer = Color(scheme.onErrorContainer),
            outline = Color(scheme.outline),
            outlineVariant = Color(scheme.outlineVariant),
            scrim = Color(scheme.scrim),
            surfaceBright = Color(scheme.surfaceBright),
            surfaceDim = Color(scheme.surfaceDim),
            surfaceContainer = Color(scheme.surfaceContainer),
            surfaceContainerHigh = Color(scheme.surfaceContainerHigh),
            surfaceContainerHighest = Color(scheme.surfaceContainerHighest),
            surfaceContainerLow = Color(scheme.surfaceContainerLow),
            surfaceContainerLowest = Color(scheme.surfaceContainerLowest)
        )
    }
    return if (isDeepDark) {
        base.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = lerp(base.surfaceContainerLow, Color.Black, 0.45f),
            surfaceContainer = lerp(base.surfaceContainer, Color.Black, 0.40f),
            surfaceContainerHigh = lerp(base.surfaceContainerHigh, Color.Black, 0.35f),
            surfaceContainerHighest = lerp(base.surfaceContainerHighest, Color.Black, 0.30f)
        )
    } else {
        base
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
