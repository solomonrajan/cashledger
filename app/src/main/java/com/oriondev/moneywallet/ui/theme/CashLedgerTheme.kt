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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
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
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import com.google.android.material.color.utilities.DynamicScheme
import com.google.android.material.color.utilities.Hct
import com.google.android.material.color.utilities.SchemeExpressive
import com.google.android.material.color.utilities.SchemeFruitSalad
import com.google.android.material.color.utilities.SchemeTonalSpot
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import java.util.concurrent.ConcurrentHashMap

/** Google Blue primary action seed used when Dynamic Color is disabled or unavailable. */
const val GOOGLE_BLUE_SEED_COLOR_ARGB: Int = 0xFF1A73E8.toInt()

/** Legacy Material Amber 500 seed preserved for compatibility with Tonal Spot tests. */
const val AMBER_SEED_COLOR_ARGB: Int = 0xFFFFC107.toInt()

/** Google Neutral Light palette tokens (white-first with light-grey surfaces & Google Blue). */
private val GoogleLightPrimary = Color(0xFF1A73E8)
private val GoogleLightOnPrimary = Color(0xFFFFFFFF)
private val GoogleLightPrimaryContainer = Color(0xFFE8F0FE)
private val GoogleLightOnPrimaryContainer = Color(0xFF174EA6)
private val GoogleLightInversePrimary = Color(0xFF8AB4F8)
private val GoogleLightSecondary = Color(0xFF5F6368)
private val GoogleLightOnSecondary = Color(0xFFFFFFFF)
private val GoogleLightSecondaryContainer = Color(0xFFE8F0FE)
private val GoogleLightOnSecondaryContainer = Color(0xFF174EA6)
private val GoogleLightTertiary = Color(0xFF1E8E3E)
private val GoogleLightOnTertiary = Color(0xFFFFFFFF)
private val GoogleLightTertiaryContainer = Color(0xFFE6F4EA)
private val GoogleLightOnTertiaryContainer = Color(0xFF0D652D)
private val GoogleLightBackground = Color(0xFFFFFFFF)
private val GoogleLightOnBackground = Color(0xFF202124)
private val GoogleLightSurface = Color(0xFFFAFAFA)
private val GoogleLightOnSurface = Color(0xFF202124)
private val GoogleLightSurfaceVariant = Color(0xFFF1F3F4)
private val GoogleLightOnSurfaceVariant = Color(0xFF5F6368)
private val GoogleLightInverseSurface = Color(0xFF202124)
private val GoogleLightInverseOnSurface = Color(0xFFF8F9FA)
private val GoogleLightError = Color(0xFFD93025)
private val GoogleLightOnError = Color(0xFFFFFFFF)
private val GoogleLightErrorContainer = Color(0xFFFCE8E6)
private val GoogleLightOnErrorContainer = Color(0xFFA50E0E)
private val GoogleLightOutline = Color(0xFF80868B)
private val GoogleLightOutlineVariant = Color(0xFFDADCE0)
private val GoogleLightSurfaceBright = Color(0xFFFFFFFF)
private val GoogleLightSurfaceContainerLowest = Color(0xFFFFFFFF)
private val GoogleLightSurfaceContainerLow = Color(0xFFF8F9FA)
private val GoogleLightSurfaceContainer = Color(0xFFF1F3F4)
private val GoogleLightSurfaceContainerHigh = Color(0xFFEBEBEB)
private val GoogleLightSurfaceContainerHighest = Color(0xFFE6E6E6)
private val GoogleLightSurfaceDim = Color(0xFFDEDEDE)

/** Google Neutral Dark palette tokens used in dark mode when Dynamic Color is off. */
private val GoogleDarkPrimary = Color(0xFF8AB4F8)
private val GoogleDarkOnPrimary = Color(0xFF062E6F)
private val GoogleDarkPrimaryContainer = Color(0xFF174EA6)
private val GoogleDarkOnPrimaryContainer = Color(0xFFD2E3FC)
private val GoogleDarkInversePrimary = Color(0xFF1A73E8)
private val GoogleDarkSecondary = Color(0xFF9AA0A6)
private val GoogleDarkOnSecondary = Color(0xFF202124)
private val GoogleDarkSecondaryContainer = Color(0xFF1A3B6E)
private val GoogleDarkOnSecondaryContainer = Color(0xFFD2E3FC)
private val GoogleDarkTertiary = Color(0xFF81C995)
private val GoogleDarkOnTertiary = Color(0xFF0A3818)
private val GoogleDarkTertiaryContainer = Color(0xFF0D652D)
private val GoogleDarkOnTertiaryContainer = Color(0xFFCEEAD6)
private val GoogleDarkBackground = Color(0xFF131314)
private val GoogleDarkOnBackground = Color(0xFFE8EAED)
private val GoogleDarkSurface = Color(0xFF131314)
private val GoogleDarkOnSurface = Color(0xFFE8EAED)
private val GoogleDarkSurfaceVariant = Color(0xFF28292C)
private val GoogleDarkOnSurfaceVariant = Color(0xFF9AA0A6)
private val GoogleDarkInverseSurface = Color(0xFFE8EAED)
private val GoogleDarkInverseOnSurface = Color(0xFF202124)
private val GoogleDarkError = Color(0xFFF28B82)
private val GoogleDarkOnError = Color(0xFF601410)
private val GoogleDarkErrorContainer = Color(0xFF8C1D18)
private val GoogleDarkOnErrorContainer = Color(0xFFFCE8E6)
private val GoogleDarkOutline = Color(0xFF80868B)
private val GoogleDarkOutlineVariant = Color(0xFF3C4043)
private val GoogleDarkSurfaceBright = Color(0xFF303134)
private val GoogleDarkSurfaceDim = Color(0xFF131314)
private val GoogleDarkSurfaceContainerLowest = Color(0xFF0E0E0F)
private val GoogleDarkSurfaceContainerLow = Color(0xFF1B1B1D)
private val GoogleDarkSurfaceContainer = Color(0xFF202124)
private val GoogleDarkSurfaceContainerHigh = Color(0xFF28292C)
private val GoogleDarkSurfaceContainerHighest = Color(0xFF303134)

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

@OptIn(ExperimentalTextApi::class)
private fun googleSansFlexVariableFont(
    weight: FontWeight,
    opticalSizeSp: Float,
    width: Float = 100f,
    roundness: Float = 40f,
    slant: Float = 0f
): Font = Font(
    resId = R.font.google_sans_flex_variable,
    weight = weight,
    style = FontStyle.Normal,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight.weight),
        FontVariation.opticalSizing(opticalSizeSp.sp),
        FontVariation.width(width),
        FontVariation.slant(slant),
        FontVariation.Setting("ROND", roundness)
    )
)

/** Wide, rounded optical-size hero display axis tuning for Google Sans Flex. */
val GoogleSansFlexDisplayFontFamily = FontFamily(
    googleSansFlexVariableFont(FontWeight.Medium, opticalSizeSp = 36f, width = 108f, roundness = 75f),
    googleSansFlexVariableFont(FontWeight.SemiBold, opticalSizeSp = 36f, width = 108f, roundness = 75f),
    googleSansFlexVariableFont(FontWeight.Bold, opticalSizeSp = 36f, width = 110f, roundness = 80f),
    googleSansFlexVariableFont(FontWeight.ExtraBold, opticalSizeSp = 36f, width = 112f, roundness = 85f)
)

/** Editorial headline Google Sans Flex axis tuning (`opsz` 24, rounded geometric feel). */
val GoogleSansFlexHeadlineFontFamily = FontFamily(
    googleSansFlexVariableFont(FontWeight.Normal, opticalSizeSp = 24f, width = 104f, roundness = 55f),
    googleSansFlexVariableFont(FontWeight.Medium, opticalSizeSp = 24f, width = 104f, roundness = 55f),
    googleSansFlexVariableFont(FontWeight.SemiBold, opticalSizeSp = 24f, width = 105f, roundness = 60f),
    googleSansFlexVariableFont(FontWeight.Bold, opticalSizeSp = 24f, width = 106f, roundness = 65f)
)

/** Expressive emphasized labels and interactive controls (`wdth` 106, high `ROND`). */
val GoogleSansFlexEmphasizedFontFamily = FontFamily(
    googleSansFlexVariableFont(FontWeight.Medium, opticalSizeSp = 18f, width = 104f, roundness = 65f),
    googleSansFlexVariableFont(FontWeight.SemiBold, opticalSizeSp = 18f, width = 106f, roundness = 70f),
    googleSansFlexVariableFont(FontWeight.Bold, opticalSizeSp = 18f, width = 108f, roundness = 75f),
    googleSansFlexVariableFont(FontWeight.ExtraBold, opticalSizeSp = 18f, width = 110f, roundness = 80f)
)

/** Subtle italic-slanted editorial accent (`slnt = -6`, rounded `ROND = 65`) for highlights. */
val GoogleSansFlexSlantedAccentFontFamily = FontFamily(
    googleSansFlexVariableFont(FontWeight.Normal, opticalSizeSp = 14f, width = 102f, roundness = 65f, slant = -6f),
    googleSansFlexVariableFont(FontWeight.Medium, opticalSizeSp = 14f, width = 102f, roundness = 65f, slant = -6f),
    googleSansFlexVariableFont(FontWeight.SemiBold, opticalSizeSp = 14f, width = 104f, roundness = 70f, slant = -6f)
)

/** Balanced body & UI reading configuration for Google Sans Flex (`opsz` 14, subtle roundness). */
val GoogleSansFlexBodyFontFamily = FontFamily(
    googleSansFlexVariableFont(FontWeight.Normal, opticalSizeSp = 14f, width = 100f, roundness = 35f),
    googleSansFlexVariableFont(FontWeight.Medium, opticalSizeSp = 14f, width = 100f, roundness = 40f),
    googleSansFlexVariableFont(FontWeight.SemiBold, opticalSizeSp = 14f, width = 101f, roundness = 45f),
    googleSansFlexVariableFont(FontWeight.Bold, opticalSizeSp = 14f, width = 102f, roundness = 50f)
)

val GoogleSansFontFamily = GoogleSansFlexBodyFontFamily

val GoogleSansCodeFontFamily = FontFamily(
    Font(R.font.google_sans_code_regular, FontWeight.Normal),
    Font(R.font.google_sans_code_bold, FontWeight.Bold)
)

private val BaseTypography = Typography()

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val CashLedgerExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
    largeIncreased = RoundedCornerShape(28.dp),
    extraLargeIncreased = RoundedCornerShape(36.dp),
    extraExtraLarge = RoundedCornerShape(48.dp)
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val CashLedgerTypography = Typography(
    displayLarge = BaseTypography.displayLarge.copy(fontFamily = GoogleSansFlexDisplayFontFamily),
    displayMedium = BaseTypography.displayMedium.copy(fontFamily = GoogleSansFlexDisplayFontFamily),
    displaySmall = BaseTypography.displaySmall.copy(fontFamily = GoogleSansFlexDisplayFontFamily),
    headlineLarge = BaseTypography.headlineLarge.copy(fontFamily = GoogleSansFlexHeadlineFontFamily),
    headlineMedium = BaseTypography.headlineMedium.copy(fontFamily = GoogleSansFlexHeadlineFontFamily),
    headlineSmall = BaseTypography.headlineSmall.copy(fontFamily = GoogleSansFlexHeadlineFontFamily),
    titleLarge = BaseTypography.titleLarge.copy(fontFamily = GoogleSansFlexHeadlineFontFamily),
    titleMedium = BaseTypography.titleMedium.copy(fontFamily = GoogleSansFlexHeadlineFontFamily),
    titleSmall = BaseTypography.titleSmall.copy(fontFamily = GoogleSansFlexEmphasizedFontFamily),
    bodyLarge = BaseTypography.bodyLarge.copy(fontFamily = GoogleSansFlexBodyFontFamily),
    bodyMedium = BaseTypography.bodyMedium.copy(fontFamily = GoogleSansFlexBodyFontFamily),
    bodySmall = BaseTypography.bodySmall.copy(fontFamily = GoogleSansFlexBodyFontFamily),
    labelLarge = BaseTypography.labelLarge.copy(fontFamily = GoogleSansFlexEmphasizedFontFamily),
    labelMedium = BaseTypography.labelMedium.copy(fontFamily = GoogleSansFlexBodyFontFamily),
    labelSmall = BaseTypography.labelSmall.copy(fontFamily = GoogleSansFlexBodyFontFamily),
    displayLargeEmphasized = BaseTypography.displayLargeEmphasized.copy(
        fontFamily = GoogleSansFlexDisplayFontFamily,
        fontWeight = FontWeight.Bold
    ),
    displayMediumEmphasized = BaseTypography.displayMediumEmphasized.copy(
        fontFamily = GoogleSansFlexDisplayFontFamily,
        fontWeight = FontWeight.Bold
    ),
    displaySmallEmphasized = BaseTypography.displaySmallEmphasized.copy(
        fontFamily = GoogleSansFlexDisplayFontFamily,
        fontWeight = FontWeight.Bold
    ),
    headlineLargeEmphasized = BaseTypography.headlineLargeEmphasized.copy(
        fontFamily = GoogleSansFlexDisplayFontFamily,
        fontWeight = FontWeight.Bold
    ),
    headlineMediumEmphasized = BaseTypography.headlineMediumEmphasized.copy(
        fontFamily = GoogleSansFlexDisplayFontFamily,
        fontWeight = FontWeight.Bold
    ),
    headlineSmallEmphasized = BaseTypography.headlineSmallEmphasized.copy(
        fontFamily = GoogleSansFlexHeadlineFontFamily,
        fontWeight = FontWeight.Bold
    ),
    titleLargeEmphasized = BaseTypography.titleLargeEmphasized.copy(
        fontFamily = GoogleSansFlexEmphasizedFontFamily,
        fontWeight = FontWeight.Bold
    ),
    titleMediumEmphasized = BaseTypography.titleMediumEmphasized.copy(
        fontFamily = GoogleSansFlexEmphasizedFontFamily,
        fontWeight = FontWeight.SemiBold
    ),
    titleSmallEmphasized = BaseTypography.titleSmallEmphasized.copy(
        fontFamily = GoogleSansFlexEmphasizedFontFamily,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLargeEmphasized = BaseTypography.bodyLargeEmphasized.copy(
        fontFamily = GoogleSansFlexBodyFontFamily,
        fontWeight = FontWeight.Medium
    ),
    bodyMediumEmphasized = BaseTypography.bodyMediumEmphasized.copy(
        fontFamily = GoogleSansFlexBodyFontFamily,
        fontWeight = FontWeight.Medium
    ),
    bodySmallEmphasized = BaseTypography.bodySmallEmphasized.copy(
        fontFamily = GoogleSansFlexBodyFontFamily,
        fontWeight = FontWeight.Medium
    ),
    labelLargeEmphasized = BaseTypography.labelLargeEmphasized.copy(
        fontFamily = GoogleSansFlexEmphasizedFontFamily,
        fontWeight = FontWeight.Bold
    ),
    labelMediumEmphasized = BaseTypography.labelMediumEmphasized.copy(
        fontFamily = GoogleSansFlexEmphasizedFontFamily,
        fontWeight = FontWeight.SemiBold
    ),
    labelSmallEmphasized = BaseTypography.labelSmallEmphasized.copy(
        fontFamily = GoogleSansFlexEmphasizedFontFamily,
        fontWeight = FontWeight.SemiBold
    )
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
        GOOGLE_BLUE_SEED_COLOR_ARGB
    }
}

/**
 * Builds the neutral white/light-grey + Google Blue (`#1A73E8`) Material 3 [ColorScheme]
 * used whenever Dynamic Color is disabled or unavailable.
 */
fun buildGoogleNeutralM3ColorScheme(
    isDark: Boolean,
    isDeepDark: Boolean = false
): ColorScheme {
    if (!isDark) {
        return lightColorScheme(
            primary = GoogleLightPrimary,
            onPrimary = GoogleLightOnPrimary,
            primaryContainer = GoogleLightPrimaryContainer,
            onPrimaryContainer = GoogleLightOnPrimaryContainer,
            inversePrimary = GoogleLightInversePrimary,
            secondary = GoogleLightSecondary,
            onSecondary = GoogleLightOnSecondary,
            secondaryContainer = GoogleLightSecondaryContainer,
            onSecondaryContainer = GoogleLightOnSecondaryContainer,
            tertiary = GoogleLightTertiary,
            onTertiary = GoogleLightOnTertiary,
            tertiaryContainer = GoogleLightTertiaryContainer,
            onTertiaryContainer = GoogleLightOnTertiaryContainer,
            background = GoogleLightBackground,
            onBackground = GoogleLightOnBackground,
            surface = GoogleLightSurface,
            onSurface = GoogleLightOnSurface,
            surfaceVariant = GoogleLightSurfaceVariant,
            onSurfaceVariant = GoogleLightOnSurfaceVariant,
            surfaceTint = GoogleLightPrimary,
            inverseSurface = GoogleLightInverseSurface,
            inverseOnSurface = GoogleLightInverseOnSurface,
            error = GoogleLightError,
            onError = GoogleLightOnError,
            errorContainer = GoogleLightErrorContainer,
            onErrorContainer = GoogleLightOnErrorContainer,
            outline = GoogleLightOutline,
            outlineVariant = GoogleLightOutlineVariant,
            scrim = Color.Black,
            surfaceBright = GoogleLightSurfaceBright,
            surfaceDim = GoogleLightSurfaceDim,
            surfaceContainer = GoogleLightSurfaceContainer,
            surfaceContainerHigh = GoogleLightSurfaceContainerHigh,
            surfaceContainerHighest = GoogleLightSurfaceContainerHighest,
            surfaceContainerLow = GoogleLightSurfaceContainerLow,
            surfaceContainerLowest = GoogleLightSurfaceContainerLowest
        )
    }
    val base = darkColorScheme(
        primary = GoogleDarkPrimary,
        onPrimary = GoogleDarkOnPrimary,
        primaryContainer = GoogleDarkPrimaryContainer,
        onPrimaryContainer = GoogleDarkOnPrimaryContainer,
        inversePrimary = GoogleDarkInversePrimary,
        secondary = GoogleDarkSecondary,
        onSecondary = GoogleDarkOnSecondary,
        secondaryContainer = GoogleDarkSecondaryContainer,
        onSecondaryContainer = GoogleDarkOnSecondaryContainer,
        tertiary = GoogleDarkTertiary,
        onTertiary = GoogleDarkOnTertiary,
        tertiaryContainer = GoogleDarkTertiaryContainer,
        onTertiaryContainer = GoogleDarkOnTertiaryContainer,
        background = GoogleDarkBackground,
        onBackground = GoogleDarkOnBackground,
        surface = GoogleDarkSurface,
        onSurface = GoogleDarkOnSurface,
        surfaceVariant = GoogleDarkSurfaceVariant,
        onSurfaceVariant = GoogleDarkOnSurfaceVariant,
        surfaceTint = GoogleDarkPrimary,
        inverseSurface = GoogleDarkInverseSurface,
        inverseOnSurface = GoogleDarkInverseOnSurface,
        error = GoogleDarkError,
        onError = GoogleDarkOnError,
        errorContainer = GoogleDarkErrorContainer,
        onErrorContainer = GoogleDarkOnErrorContainer,
        outline = GoogleDarkOutline,
        outlineVariant = GoogleDarkOutlineVariant,
        scrim = Color.Black,
        surfaceBright = GoogleDarkSurfaceBright,
        surfaceDim = GoogleDarkSurfaceDim,
        surfaceContainer = GoogleDarkSurfaceContainer,
        surfaceContainerHigh = GoogleDarkSurfaceContainerHigh,
        surfaceContainerHighest = GoogleDarkSurfaceContainerHighest,
        surfaceContainerLow = GoogleDarkSurfaceContainerLow,
        surfaceContainerLowest = GoogleDarkSurfaceContainerLowest
    )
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
 * Resolves the wallpaper-based Android 12+ Material You dynamic [ColorScheme] using the selected
 * Material 3 Expressive [paletteStyle] (`FRUIT_SALAD` by default for playful multi-hue color
 * harmony, `EXPRESSIVE`, or `TONAL_SPOT`), extracted from the device wallpaper seed so every
 * page shares one unified Material 3 Expressive palette.
 */
@RequiresApi(Build.VERSION_CODES.S)
fun buildDynamicM3ColorScheme(
    context: Context,
    isDark: Boolean,
    isDeepDark: Boolean = false,
    paletteStyle: DynamicPaletteStyle = DynamicPaletteStyle.FRUIT_SALAD
): ColorScheme {
    val seedColorArgb = resolveDynamicSeedColor(context, isDark)
    return buildExpressiveM3ColorScheme(
        seedColorArgb = seedColorArgb,
        isDark = isDark,
        isDeepDark = isDeepDark,
        paletteStyle = paletteStyle,
        contrastLevel = 0.0
    )
}

/**
 * Resolves the active Material Design 3 [ColorScheme]:
 * - Uses Android 12+ Material 3 Expressive Dynamic Color (`Fruit Salad`, `Expressive`, or `Tonal Spot`) when enabled.
 * - Uses a custom/preview seed via Tonal Spot when a custom preview color is active.
 * - Otherwise uses the Google neutral white/light-grey + Google Blue (`#1A73E8`) palette.
 */
fun buildM3ColorScheme(
    context: Context,
    theme: ITheme,
    isDarkOverride: Boolean? = null
): ColorScheme {
    val resolvedDark = isDarkOverride ?: theme.isDark
    val isDeepDark = theme.mode == ThemeEngine.Mode.DEEP_DARK
    if (theme is ThemeEngine) {
        return theme.buildColorScheme(context, resolvedDark, isDeepDark)
    }
    return buildGoogleNeutralM3ColorScheme(
        isDark = resolvedDark,
        isDeepDark = isDeepDark
    )
}

private const val MAX_SCHEME_CACHE_SIZE = 24

private data class ExpressiveSchemeCacheKey(
    val seedColorArgb: Int,
    val isDark: Boolean,
    val isDeepDark: Boolean,
    val paletteStyle: DynamicPaletteStyle,
    val contrastLevel: Double
)

private val expressiveSchemeCache = ConcurrentHashMap<ExpressiveSchemeCacheKey, ColorScheme>()

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val CashLedgerMotionScheme: MotionScheme = MotionScheme.expressive()

/**
 * Generates an official Material Design 3 **Tonal Spot** [ColorScheme] (`SchemeTonalSpot`) from
 * [seedColorArgb] at [contrastLevel] (defaulting to [HIGH_CONTRAST_LEVEL] = `1.0`).
 */
fun buildTonalSpotM3ColorScheme(
    seedColorArgb: Int = AMBER_SEED_COLOR_ARGB,
    isDark: Boolean,
    isDeepDark: Boolean = false,
    contrastLevel: Double = HIGH_CONTRAST_LEVEL
): ColorScheme {
    return buildExpressiveM3ColorScheme(
        seedColorArgb = seedColorArgb,
        isDark = isDark,
        isDeepDark = isDeepDark,
        paletteStyle = DynamicPaletteStyle.TONAL_SPOT,
        contrastLevel = contrastLevel
    )
}

/**
 * Generates an official Material Design 3 [ColorScheme] from [seedColorArgb] using the specified
 * [paletteStyle] (`SchemeFruitSalad`, `SchemeExpressive`, or `SchemeTonalSpot`) at [contrastLevel].
 */
@SuppressLint("RestrictedApi")
fun buildExpressiveM3ColorScheme(
    seedColorArgb: Int = GOOGLE_BLUE_SEED_COLOR_ARGB,
    isDark: Boolean,
    isDeepDark: Boolean = false,
    paletteStyle: DynamicPaletteStyle = DynamicPaletteStyle.FRUIT_SALAD,
    contrastLevel: Double = 0.0
): ColorScheme {
    val cacheKey = ExpressiveSchemeCacheKey(
        seedColorArgb = seedColorArgb,
        isDark = isDark,
        isDeepDark = isDeepDark,
        paletteStyle = paletteStyle,
        contrastLevel = contrastLevel
    )
    expressiveSchemeCache[cacheKey]?.let { return it }

    val hct = Hct.fromInt(seedColorArgb)
    val scheme: DynamicScheme = when (paletteStyle) {
        DynamicPaletteStyle.FRUIT_SALAD -> SchemeFruitSalad(hct, isDark, contrastLevel)
        DynamicPaletteStyle.EXPRESSIVE -> SchemeExpressive(hct, isDark, contrastLevel)
        DynamicPaletteStyle.TONAL_SPOT -> SchemeTonalSpot(hct, isDark, contrastLevel)
    }
    val base = scheme.toComposeColorScheme(isDark = isDark)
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
        if (expressiveSchemeCache.size >= MAX_SCHEME_CACHE_SIZE) {
            expressiveSchemeCache.clear()
        }
        expressiveSchemeCache[cacheKey] = surfaceAdjusted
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
    if (expressiveSchemeCache.size >= MAX_SCHEME_CACHE_SIZE) {
        expressiveSchemeCache.clear()
    }
    expressiveSchemeCache[cacheKey] = highContrastScheme
    return highContrastScheme
}

@SuppressLint("RestrictedApi")
private fun DynamicScheme.toComposeColorScheme(isDark: Boolean): ColorScheme {
    return if (isDark) {
        darkColorScheme(
            primary = Color(primary),
            onPrimary = Color(onPrimary),
            primaryContainer = Color(primaryContainer),
            onPrimaryContainer = Color(onPrimaryContainer),
            inversePrimary = Color(inversePrimary),
            secondary = Color(secondary),
            onSecondary = Color(onSecondary),
            secondaryContainer = Color(secondaryContainer),
            onSecondaryContainer = Color(onSecondaryContainer),
            tertiary = Color(tertiary),
            onTertiary = Color(onTertiary),
            tertiaryContainer = Color(tertiaryContainer),
            onTertiaryContainer = Color(onTertiaryContainer),
            background = Color(background),
            onBackground = Color(onBackground),
            surface = Color(surface),
            onSurface = Color(onSurface),
            surfaceVariant = Color(surfaceVariant),
            onSurfaceVariant = Color(onSurfaceVariant),
            surfaceTint = Color(surfaceTint),
            inverseSurface = Color(inverseSurface),
            inverseOnSurface = Color(inverseOnSurface),
            error = Color(error),
            onError = Color(onError),
            errorContainer = Color(errorContainer),
            onErrorContainer = Color(onErrorContainer),
            outline = Color(outline),
            outlineVariant = Color(outlineVariant),
            scrim = Color(scrim),
            surfaceBright = Color(surfaceBright),
            surfaceDim = Color(surfaceDim),
            surfaceContainer = Color(surfaceContainer),
            surfaceContainerHigh = Color(surfaceContainerHigh),
            surfaceContainerHighest = Color(surfaceContainerHighest),
            surfaceContainerLow = Color(surfaceContainerLow),
            surfaceContainerLowest = Color(surfaceContainerLowest)
        )
    } else {
        lightColorScheme(
            primary = Color(primary),
            onPrimary = Color(onPrimary),
            primaryContainer = Color(primaryContainer),
            onPrimaryContainer = Color(onPrimaryContainer),
            inversePrimary = Color(inversePrimary),
            secondary = Color(secondary),
            onSecondary = Color(onSecondary),
            secondaryContainer = Color(secondaryContainer),
            onSecondaryContainer = Color(onSecondaryContainer),
            tertiary = Color(tertiary),
            onTertiary = Color(onTertiary),
            tertiaryContainer = Color(tertiaryContainer),
            onTertiaryContainer = Color(onTertiaryContainer),
            background = Color(background),
            onBackground = Color(onBackground),
            surface = Color(surface),
            onSurface = Color(onSurface),
            surfaceVariant = Color(surfaceVariant),
            onSurfaceVariant = Color(onSurfaceVariant),
            surfaceTint = Color(surfaceTint),
            inverseSurface = Color(inverseSurface),
            inverseOnSurface = Color(inverseOnSurface),
            error = Color(error),
            onError = Color(onError),
            errorContainer = Color(errorContainer),
            onErrorContainer = Color(onErrorContainer),
            outline = Color(outline),
            outlineVariant = Color(outlineVariant),
            scrim = Color(scrim),
            surfaceBright = Color(surfaceBright),
            surfaceDim = Color(surfaceDim),
            surfaceContainer = Color(surfaceContainer),
            surfaceContainerHigh = Color(surfaceContainerHigh),
            surfaceContainerHighest = Color(surfaceContainerHighest),
            surfaceContainerLow = Color(surfaceContainerLow),
            surfaceContainerLowest = Color(surfaceContainerLowest)
        )
    }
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
 * Unified canvas background shared across all screens (`background`), keeping pages cleanly
 * separated from the bottom Material 3 Navigation Bar (`surfaceContainer`).
 */
@Suppress("UNUSED_PARAMETER")
fun segmentedListCanvasColor(colorScheme: ColorScheme, isDark: Boolean): Color {
    return colorScheme.background
}

/**
 * Default container color for an unselected Material 3 segmented list item against [segmentedListCanvasColor].
 */
fun segmentedListItemColor(colorScheme: ColorScheme, isDark: Boolean): Color {
    return if (isDark) colorScheme.surfaceContainer else colorScheme.surfaceContainerLow
}

/**
 * Pure Jetpack Compose Material Design 3 theme wrapper for Cash Ledger.
 * Uses Android 12+ Dynamic Color via Tonal Spot High Contrast (`contrastLevel = 1.0`) when enabled,
 * falls back to the Google neutral white/light-grey + Google Blue (`#1A73E8`) palette when disabled,
 * and exposes theme-independent semantic financial tokens (`incomeColor`, `expenseColor`) via
 * [CompositionLocalProvider].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CashLedgerTheme(
    darkTheme: Boolean? = null,
    dynamicColor: Boolean? = null,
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
    val paletteStyle = settings.paletteStyle
    val colorScheme = remember(context, resolvedDark, useDynamic, paletteStyle) {
        if (useDynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            buildDynamicM3ColorScheme(
                context = context,
                isDark = resolvedDark,
                paletteStyle = paletteStyle
            )
        } else {
            buildGoogleNeutralM3ColorScheme(isDark = resolvedDark)
        }
    }
    val semanticColors = remember(resolvedDark) {
        cashLedgerSemanticColors(isDark = resolvedDark)
    }
    CompositionLocalProvider(LocalCashLedgerColors provides semanticColors) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = CashLedgerMotionScheme,
            shapes = CashLedgerExpressiveShapes,
            typography = CashLedgerTypography,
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
    val settings by ThemePreferencesStore.state.collectAsState()
    val isDeepDark = theme.mode == ThemeEngine.Mode.DEEP_DARK
    val colorScheme = remember(
        themeVersion,
        theme,
        resolvedDark,
        isDeepDark,
        settings.mode,
        settings.useDynamicColor,
        settings.paletteStyle
    ) {
        if (engine != null) {
            engine.buildColorScheme(
                context = context,
                isDarkOverride = resolvedDark,
                isDeepDarkOverride = isDeepDark
            )
        } else {
            buildGoogleNeutralM3ColorScheme(
                isDark = resolvedDark,
                isDeepDark = isDeepDark
            )
        }
    }
    val semanticColors = remember(resolvedDark) {
        cashLedgerSemanticColors(isDark = resolvedDark)
    }
    CompositionLocalProvider(LocalCashLedgerColors provides semanticColors) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = CashLedgerMotionScheme,
            shapes = CashLedgerExpressiveShapes,
            typography = CashLedgerTypography,
            content = content
        )
    }
}
