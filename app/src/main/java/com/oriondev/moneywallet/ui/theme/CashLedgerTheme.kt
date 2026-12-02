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
import android.os.Build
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
import androidx.core.content.ContextCompat
import com.google.android.material.color.DynamicColors
import com.google.android.material.color.utilities.Hct
import com.google.android.material.color.utilities.SchemeVibrant
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine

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
 * Resolves a Material Design 3 **Vibrant** [ColorScheme] (high-chroma primary palette with bold
 * accents) seeded from Android 12+ dynamic wallpaper color when no custom primary color is set,
 * or from [ThemeEngine]'s primary color otherwise.
 */
fun buildM3ColorScheme(context: Context, theme: ITheme): ColorScheme {
    val isDeepDark = theme.mode == ThemeEngine.Mode.DEEP_DARK
    val seedColor = if (theme is ThemeEngine) {
        theme.resolveVibrantSeedColor()
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && DynamicColors.isDynamicColorAvailable()) {
        runCatching {
            ContextCompat.getColor(context, android.R.color.system_accent1_500)
        }.getOrElse { theme.colorPrimary }
    } else {
        theme.colorPrimary
    }
    return buildVibrantM3ColorScheme(
        seedColorArgb = seedColor,
        isDark = theme.isDark,
        isDeepDark = isDeepDark
    )
}

/**
 * Generates an official Material Design 3 **Vibrant** [ColorScheme] (`SchemeVibrant`) from
 * [seedColorArgb], maximizing colorfulness in the primary palette and tinting surfaces and
 * accents accordingly.
 */
@SuppressLint("RestrictedApi")
fun buildVibrantM3ColorScheme(
    seedColorArgb: Int,
    isDark: Boolean,
    isDeepDark: Boolean = false
): ColorScheme {
    val vibrant = SchemeVibrant(Hct.fromInt(seedColorArgb), isDark, 0.0)
    val base = if (isDark) {
        darkColorScheme(
            primary = Color(vibrant.primary),
            onPrimary = Color(vibrant.onPrimary),
            primaryContainer = Color(vibrant.primaryContainer),
            onPrimaryContainer = Color(vibrant.onPrimaryContainer),
            inversePrimary = Color(vibrant.inversePrimary),
            secondary = Color(vibrant.secondary),
            onSecondary = Color(vibrant.onSecondary),
            secondaryContainer = Color(vibrant.secondaryContainer),
            onSecondaryContainer = Color(vibrant.onSecondaryContainer),
            tertiary = Color(vibrant.tertiary),
            onTertiary = Color(vibrant.onTertiary),
            tertiaryContainer = Color(vibrant.tertiaryContainer),
            onTertiaryContainer = Color(vibrant.onTertiaryContainer),
            background = Color(vibrant.background),
            onBackground = Color(vibrant.onBackground),
            surface = Color(vibrant.surface),
            onSurface = Color(vibrant.onSurface),
            surfaceVariant = Color(vibrant.surfaceVariant),
            onSurfaceVariant = Color(vibrant.onSurfaceVariant),
            surfaceTint = Color(vibrant.surfaceTint),
            inverseSurface = Color(vibrant.inverseSurface),
            inverseOnSurface = Color(vibrant.inverseOnSurface),
            error = Color(vibrant.error),
            onError = Color(vibrant.onError),
            errorContainer = Color(vibrant.errorContainer),
            onErrorContainer = Color(vibrant.onErrorContainer),
            outline = Color(vibrant.outline),
            outlineVariant = Color(vibrant.outlineVariant),
            scrim = Color(vibrant.scrim),
            surfaceBright = Color(vibrant.surfaceBright),
            surfaceDim = Color(vibrant.surfaceDim),
            surfaceContainer = Color(vibrant.surfaceContainer),
            surfaceContainerHigh = Color(vibrant.surfaceContainerHigh),
            surfaceContainerHighest = Color(vibrant.surfaceContainerHighest),
            surfaceContainerLow = Color(vibrant.surfaceContainerLow),
            surfaceContainerLowest = Color(vibrant.surfaceContainerLowest)
        )
    } else {
        lightColorScheme(
            primary = Color(vibrant.primary),
            onPrimary = Color(vibrant.onPrimary),
            primaryContainer = Color(vibrant.primaryContainer),
            onPrimaryContainer = Color(vibrant.onPrimaryContainer),
            inversePrimary = Color(vibrant.inversePrimary),
            secondary = Color(vibrant.secondary),
            onSecondary = Color(vibrant.onSecondary),
            secondaryContainer = Color(vibrant.secondaryContainer),
            onSecondaryContainer = Color(vibrant.onSecondaryContainer),
            tertiary = Color(vibrant.tertiary),
            onTertiary = Color(vibrant.onTertiary),
            tertiaryContainer = Color(vibrant.tertiaryContainer),
            onTertiaryContainer = Color(vibrant.onTertiaryContainer),
            background = Color(vibrant.background),
            onBackground = Color(vibrant.onBackground),
            surface = Color(vibrant.surface),
            onSurface = Color(vibrant.onSurface),
            surfaceVariant = Color(vibrant.surfaceVariant),
            onSurfaceVariant = Color(vibrant.onSurfaceVariant),
            surfaceTint = Color(vibrant.surfaceTint),
            inverseSurface = Color(vibrant.inverseSurface),
            inverseOnSurface = Color(vibrant.inverseOnSurface),
            error = Color(vibrant.error),
            onError = Color(vibrant.onError),
            errorContainer = Color(vibrant.errorContainer),
            onErrorContainer = Color(vibrant.onErrorContainer),
            outline = Color(vibrant.outline),
            outlineVariant = Color(vibrant.outlineVariant),
            scrim = Color(vibrant.scrim),
            surfaceBright = Color(vibrant.surfaceBright),
            surfaceDim = Color(vibrant.surfaceDim),
            surfaceContainer = Color(vibrant.surfaceContainer),
            surfaceContainerHigh = Color(vibrant.surfaceContainerHigh),
            surfaceContainerHighest = Color(vibrant.surfaceContainerHighest),
            surfaceContainerLow = Color(vibrant.surfaceContainerLow),
            surfaceContainerLowest = Color(vibrant.surfaceContainerLowest)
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
