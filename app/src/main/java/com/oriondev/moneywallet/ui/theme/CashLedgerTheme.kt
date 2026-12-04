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
import android.content.res.Resources
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import com.google.android.material.color.utilities.Hct
import com.google.android.material.color.utilities.SchemeTonalSpot
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import java.util.concurrent.ConcurrentHashMap

/** Material Amber 500 default seed used to derive the app-wide M3 Tonal Spot color scheme. */
const val AMBER_SEED_COLOR_ARGB: Int = 0xFFFFC107.toInt()

/** Official Material Color Utilities contrast level for High Contrast (WCAG AAA 7:1+ targets). */
const val HIGH_CONTRAST_LEVEL: Double = 1.0

/** Minimum contrast ratio required for WCAG AAA text and high-contrast boundaries. */
const val WCAG_AAA_CONTRAST_RATIO: Double = 7.0

/**
 * Theme-independent semantic financial colors meeting WCAG AAA (7:1+) contrast against both
 * `surfaceContainerLowest` cards and `surface` backgrounds.
 */
val LightIncomeColor: Color = Color(0xFF0D5B2B)
val LightExpenseColor: Color = Color(0xFF8E1919)
val DarkIncomeColor: Color = Color(0xFF93D4A5)
val DarkExpenseColor: Color = Color(0xFFF8B5AF)

@Immutable
data class CashLedgerSemanticColors(
    val incomeColor: Color,
    val expenseColor: Color
)

val LocalCashLedgerColors = staticCompositionLocalOf {
    CashLedgerSemanticColors(
        incomeColor = LightIncomeColor,
        expenseColor = LightExpenseColor
    )
}

val MaterialTheme.semanticColors: CashLedgerSemanticColors
    @Composable
    @ReadOnlyComposable
    get() = LocalCashLedgerColors.current

fun cashLedgerSemanticColors(isDark: Boolean): CashLedgerSemanticColors {
    return if (isDark) {
        CashLedgerSemanticColors(
            incomeColor = DarkIncomeColor,
            expenseColor = DarkExpenseColor
        )
    } else {
        CashLedgerSemanticColors(
            incomeColor = LightIncomeColor,
            expenseColor = LightExpenseColor
        )
    }
}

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
 * Extracts the wallpaper-derived seed color on Android 12+ so Material You Dynamic Color is
 * adapted through Tonal Spot High Contrast (`contrastLevel = 1.0`).
 */
@RequiresApi(Build.VERSION_CODES.S)
fun resolveDynamicSeedColor(
    context: Context,
    isDark: Boolean = false
): Int {
    val systemSeed = try {
        ContextCompat.getColor(context, android.R.color.system_accent1_500)
    } catch (_: Resources.NotFoundException) {
        0
    }
    if (systemSeed != 0) {
        return systemSeed
    }
    return try {
        val dynamicScheme = if (isDark) {
            dynamicDarkColorScheme(context)
        } else {
            dynamicLightColorScheme(context)
        }
        dynamicScheme.primary.toArgb()
    } catch (_: RuntimeException) {
        AMBER_SEED_COLOR_ARGB
    }
}

/**
 * Resolves a Material Design 3 **Tonal Spot (High Contrast)** [ColorScheme] generated from
 * Android 12+ Dynamic Color (when enabled), the selected preset palette seed, or [ThemeEngine]'s
 * custom/preview color.
 */
fun buildM3ColorScheme(
    context: Context,
    theme: ITheme,
    isDarkOverride: Boolean? = null
): ColorScheme {
    val resolvedDark = isDarkOverride ?: theme.isDark
    val isDeepDark = theme.mode == ThemeEngine.Mode.DEEP_DARK
    val seedColor = if (theme is ThemeEngine) {
        theme.resolveSeedColor(context, resolvedDark)
    } else {
        theme.colorPrimary
    }
    return buildTonalSpotM3ColorScheme(
        seedColorArgb = seedColor,
        isDark = resolvedDark,
        isDeepDark = isDeepDark,
        contrastLevel = HIGH_CONTRAST_LEVEL
    )
}

private const val MAX_SCHEME_CACHE_SIZE = 16

private data class TonalSpotSchemeCacheKey(
    val seedColorArgb: Int,
    val isDark: Boolean,
    val isDeepDark: Boolean,
    val contrastLevel: Double
)

private val tonalSpotSchemeCache = ConcurrentHashMap<TonalSpotSchemeCacheKey, ColorScheme>()

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val CashLedgerMotionScheme: MotionScheme = MotionScheme.expressive()

/**
 * Generates an official Material Design 3 **Tonal Spot** [ColorScheme] (`SchemeTonalSpot`) from
 * [seedColorArgb] at [contrastLevel] (defaulting to [HIGH_CONTRAST_LEVEL] = `1.0`, shifting
 * primary, container, surface, and outline roles to meet WCAG AAA 7:1+ contrast ratios).
 */
@SuppressLint("RestrictedApi")
fun buildTonalSpotM3ColorScheme(
    seedColorArgb: Int = AMBER_SEED_COLOR_ARGB,
    isDark: Boolean,
    isDeepDark: Boolean = false,
    contrastLevel: Double = HIGH_CONTRAST_LEVEL
): ColorScheme {
    val cacheKey = TonalSpotSchemeCacheKey(seedColorArgb, isDark, isDeepDark, contrastLevel)
    tonalSpotSchemeCache[cacheKey]?.let { return it }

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
    val surfaceAdjusted = if (isDeepDark) {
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
    if (contrastLevel < HIGH_CONTRAST_LEVEL) {
        if (tonalSpotSchemeCache.size >= MAX_SCHEME_CACHE_SIZE) {
            tonalSpotSchemeCache.clear()
        }
        tonalSpotSchemeCache[cacheKey] = surfaceAdjusted
        return surfaceAdjusted
    }
    val primarySurfaces = listOf(
        surfaceAdjusted.surface,
        surfaceAdjusted.surfaceContainerLowest,
        surfaceAdjusted.surfaceContainer
    )
    val highContrastScheme = surfaceAdjusted.copy(
        onPrimary = ensureAaaForeground(
            foreground = surfaceAdjusted.onPrimary,
            backgrounds = listOf(surfaceAdjusted.primary),
            preferLighter = !isDark
        ),
        onPrimaryContainer = ensureAaaForeground(
            foreground = surfaceAdjusted.onPrimaryContainer,
            backgrounds = listOf(surfaceAdjusted.primaryContainer),
            preferLighter = !isDark
        ),
        onSurface = ensureAaaForeground(
            foreground = surfaceAdjusted.onSurface,
            backgrounds = primarySurfaces,
            preferLighter = isDark
        ),
        outline = ensureAaaForeground(
            foreground = surfaceAdjusted.outline,
            backgrounds = primarySurfaces,
            preferLighter = isDark
        )
    )
    if (tonalSpotSchemeCache.size >= MAX_SCHEME_CACHE_SIZE) {
        tonalSpotSchemeCache.clear()
    }
    tonalSpotSchemeCache[cacheKey] = highContrastScheme
    return highContrastScheme
}

@SuppressLint("RestrictedApi")
private fun ensureAaaForeground(
    foreground: Color,
    backgrounds: List<Color>,
    preferLighter: Boolean
): Color {
    val fgArgb = foreground.toArgb()
    if (backgrounds.all { ColorUtils.calculateContrast(fgArgb, it.toArgb()) >= WCAG_AAA_CONTRAST_RATIO }) {
        return foreground
    }
    val hct = Hct.fromInt(fgArgb)
    var low = if (preferLighter) hct.tone else 0.0
    var high = if (preferLighter) 100.0 else hct.tone
    var bestTone = if (preferLighter) 100.0 else 0.0
    repeat(20) {
        val mid = (low + high) * 0.5
        val candidate = Hct.from(hct.hue, hct.chroma, mid).toInt()
        val passes = backgrounds.all {
            ColorUtils.calculateContrast(candidate, it.toArgb()) >= WCAG_AAA_CONTRAST_RATIO
        }
        if (passes) {
            bestTone = mid
            if (preferLighter) {
                high = mid
            } else {
                low = mid
            }
        } else {
            if (preferLighter) {
                low = mid
            } else {
                high = mid
            }
        }
    }
    return Color(Hct.from(hct.hue, hct.chroma, bestTone).toInt())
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

/**
 * Pure Jetpack Compose Material Design 3 theme wrapper for Cash Ledger.
 * Enforces Tonal Spot with High Contrast (`contrastLevel = 1.0`), supports Android 12+
 * Dynamic Color or curated preset palettes, and exposes theme-independent semantic
 * financial tokens (`incomeColor`, `expenseColor`) via [CompositionLocalProvider].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CashLedgerTheme(
    darkTheme: Boolean? = null,
    dynamicColor: Boolean? = null,
    palette: ThemePalette? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val settings by ThemePreferencesStore.state.collectAsState()
    val systemDark = isSystemInDarkTheme()
    val resolvedDark = darkTheme ?: when (settings.mode) {
        AppThemeMode.SYSTEM_DEFAULT -> systemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
    val useDynamic = (dynamicColor ?: settings.useDynamicColor) &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val resolvedPalette = palette ?: settings.palette
    val colorScheme = remember(context, resolvedDark, useDynamic, resolvedPalette) {
        val seedColor = if (useDynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            resolveDynamicSeedColor(context, resolvedDark)
        } else {
            resolvedPalette.seedColorArgb
        }
        buildTonalSpotM3ColorScheme(
            seedColorArgb = seedColor,
            isDark = resolvedDark,
            contrastLevel = HIGH_CONTRAST_LEVEL
        )
    }
    val semanticColors = remember(resolvedDark) {
        cashLedgerSemanticColors(isDark = resolvedDark)
    }
    CompositionLocalProvider(LocalCashLedgerColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CashLedgerTypography,
            motionScheme = CashLedgerMotionScheme,
            content = content
        )
    }
}

/**
 * Overload driven by [ITheme] / [ThemeEngine] for Activities and Fragments hosting Compose content.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CashLedgerTheme(
    theme: ITheme,
    themeVersion: Int = 0,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val resolvedDark = if (theme.mode == ThemeEngine.Mode.SYSTEM_DEFAULT) {
        systemDark
    } else {
        theme.isDark
    }
    val engine = theme as? ThemeEngine
    val seedColor = if (engine != null) {
        engine.resolveSeedColor(context, resolvedDark)
    } else {
        theme.colorPrimary
    }
    val isDeepDark = theme.mode == ThemeEngine.Mode.DEEP_DARK
    val colorScheme = remember(
        themeVersion,
        seedColor,
        resolvedDark,
        isDeepDark
    ) {
        buildTonalSpotM3ColorScheme(
            seedColorArgb = seedColor,
            isDark = resolvedDark,
            isDeepDark = isDeepDark,
            contrastLevel = HIGH_CONTRAST_LEVEL
        )
    }
    val semanticColors = remember(resolvedDark) {
        cashLedgerSemanticColors(isDark = resolvedDark)
    }
    CompositionLocalProvider(LocalCashLedgerColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CashLedgerTypography,
            motionScheme = CashLedgerMotionScheme,
            content = content
        )
    }
}
