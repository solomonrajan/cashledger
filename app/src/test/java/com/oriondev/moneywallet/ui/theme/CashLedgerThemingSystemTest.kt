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
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.ComposeView
import androidx.core.graphics.ColorUtils
import androidx.fragment.app.FragmentActivity
import androidx.test.core.app.ApplicationProvider
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.ui.activity.MainActivity
import com.oriondev.moneywallet.ui.fragment.multipanel.SettingMultiPanelFragment
import com.oriondev.moneywallet.ui.fragment.secondary.UserInterfaceSettingFragment
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class CashLedgerThemingSystemTest {

    private lateinit var mContext: Context
    private lateinit var mOriginalSettings: ThemeSettingsState

    @Before
    fun setUp() {
        mContext = ApplicationProvider.getApplicationContext()
        mOriginalSettings = ThemePreferencesStore.state.value
    }

    @After
    fun tearDown() = runBlocking {
        ThemeEngine.clearPreview()
        ThemePreferencesStore.updateSettings(
            context = mContext,
            mode = mOriginalSettings.mode,
            useDynamicColor = mOriginalSettings.useDynamicColor,
            paletteStyle = mOriginalSettings.paletteStyle
        )
        Unit
    }

    @Test
    fun googleNeutralFallbackPaletteUsesExactWhiteLightGreyAndGoogleBlueTokens() {
        val light = buildGoogleNeutralM3ColorScheme(isDark = false)
        assertEquals(Color(0xFFFFFFFF), light.background)
        assertEquals(Color(0xFFFAFAFA), light.surface)
        assertEquals(Color(0xFFFFFFFF), light.surfaceBright)
        assertEquals(Color(0xFFFFFFFF), light.surfaceContainerLowest)
        assertEquals(Color(0xFFF8F9FA), light.surfaceContainerLow)
        assertEquals(Color(0xFFF1F3F4), light.surfaceContainer)
        assertEquals(Color(0xFFEBEBEB), light.surfaceContainerHigh)
        assertEquals(Color(0xFFE6E6E6), light.surfaceContainerHighest)
        assertEquals(Color(0xFFDEDEDE), light.surfaceDim)
        assertEquals(Color(0xFF202124), light.onSurface)
        assertEquals(Color(0xFF5F6368), light.onSurfaceVariant)
        assertEquals(Color(0xFFDADCE0), light.outlineVariant)
        assertEquals(Color(0xFF80868B), light.outline)
        assertEquals(Color(0xFF1A73E8), light.primary)
        assertEquals(Color(0xFFE8F0FE), light.primaryContainer)
        assertEquals(Color(0xFFE8F0FE), light.secondaryContainer)

        val dark = buildGoogleNeutralM3ColorScheme(isDark = true)
        for (scheme in listOf(light, dark)) {
            val primaryContrast = ColorUtils.calculateContrast(
                scheme.onPrimary.toArgb(),
                scheme.primary.toArgb()
            )
            val containerContrast = ColorUtils.calculateContrast(
                scheme.onPrimaryContainer.toArgb(),
                scheme.primaryContainer.toArgb()
            )
            assertTrue("Primary contrast=$primaryContrast < 4.5", primaryContrast >= 4.5)
            assertTrue("Container contrast=$containerContrast < 4.5", containerContrast >= 4.5)

            for (surface in listOf(scheme.background, scheme.surface, scheme.surfaceContainerLowest, scheme.surfaceContainer)) {
                val onSurfaceContrast = ColorUtils.calculateContrast(
                    scheme.onSurface.toArgb(),
                    surface.toArgb()
                )
                assertTrue(
                    "onSurface contrast=$onSurfaceContrast < 7.0",
                    onSurfaceContrast >= WCAG_AAA_CONTRAST_RATIO
                )
            }
        }
    }

    @Test
    fun semanticFinancialColorsAreThemeIndependentAndMeetHighContrast() {
        val lightSemantics = cashLedgerSemanticColors(isDark = false)
        val darkSemantics = cashLedgerSemanticColors(isDark = true)

        val lightScheme = buildGoogleNeutralM3ColorScheme(isDark = false)
        val darkScheme = buildGoogleNeutralM3ColorScheme(isDark = true)

        for (surface in listOf(lightScheme.background, lightScheme.surfaceContainerLowest, lightScheme.surface)) {
            val incomeContrast = ColorUtils.calculateContrast(
                lightSemantics.incomeColor.toArgb(),
                surface.toArgb()
            )
            val expenseContrast = ColorUtils.calculateContrast(
                lightSemantics.expenseColor.toArgb(),
                surface.toArgb()
            )
            assertTrue("Light income contrast=$incomeContrast < 7.0", incomeContrast >= WCAG_AAA_CONTRAST_RATIO)
            assertTrue("Light expense contrast=$expenseContrast < 7.0", expenseContrast >= WCAG_AAA_CONTRAST_RATIO)
        }

        for (surface in listOf(
            darkScheme.surfaceContainerLowest,
            darkScheme.surface,
            darkScheme.surfaceContainer
        )) {
            val incomeContrast = ColorUtils.calculateContrast(
                darkSemantics.incomeColor.toArgb(),
                surface.toArgb()
            )
            val expenseContrast = ColorUtils.calculateContrast(
                darkSemantics.expenseColor.toArgb(),
                surface.toArgb()
            )
            assertTrue("Dark income contrast=$incomeContrast < 7.0", incomeContrast >= WCAG_AAA_CONTRAST_RATIO)
            assertTrue("Dark expense contrast=$expenseContrast < 7.0", expenseContrast >= WCAG_AAA_CONTRAST_RATIO)
        }

        val darkIncomeHsl = FloatArray(3)
        val darkExpenseHsl = FloatArray(3)
        ColorUtils.colorToHSL(darkSemantics.incomeColor.toArgb(), darkIncomeHsl)
        ColorUtils.colorToHSL(darkSemantics.expenseColor.toArgb(), darkExpenseHsl)
        assertTrue("Dark income should be muted sage/mint", darkIncomeHsl[1] < 0.70f)
        assertTrue("Dark expense should be soft coral/red", darkExpenseHsl[1] < 0.85f)
        assertTrue("Dark income should be in green hue range", darkIncomeHsl[0] in 100f..170f)
        assertTrue(
            "Dark expense should be in red/coral hue range",
            darkExpenseHsl[0] <= 25f || darkExpenseHsl[0] >= 340f
        )
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.S])
    fun themePreferencesPersistInDataStoreAndSyncThemeEngine() = runBlocking {
        val persisted = ThemePreferencesStore.updateSettings(
            context = mContext,
            mode = AppThemeMode.DARK,
            useDynamicColor = false
        )
        assertEquals(AppThemeMode.DARK, persisted.mode)
        assertFalse(persisted.useDynamicColor)

        val readBack = ThemePreferencesStore.readPersistedState(mContext)
        assertEquals(persisted, readBack)
        assertEquals(ThemeEngine.Mode.DARK, ThemeEngine.getTheme().mode)
        val disabledDark = buildM3ColorScheme(mContext, ThemeEngine.getTheme(), isDarkOverride = false)
        assertEquals(Color(0xFF1A73E8), disabledDark.primary)
        assertEquals(Color(0xFFFFFFFF), disabledDark.background)

        val lightDynamic = ThemePreferencesStore.updateSettings(
            context = mContext,
            mode = AppThemeMode.LIGHT,
            useDynamicColor = true
        )
        assertEquals(lightDynamic, ThemePreferencesStore.readPersistedState(mContext))
        assertEquals(ThemeEngine.Mode.LIGHT, ThemeEngine.getTheme().mode)
        assertTrue((ThemeEngine.getTheme() as ThemeEngine).isDynamicColorEnabled)
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.S])
    fun dynamicColorOnAndroid12UsesStandardReadableContrastAndUnifiedCanvas() = runBlocking {
        ThemePreferencesStore.updateSettings(
            context = mContext,
            mode = AppThemeMode.LIGHT,
            useDynamicColor = true
        )
        val engine = ThemeEngine.getTheme() as ThemeEngine
        assertTrue(engine.isDynamicColorEnabled)

        val scheme = buildM3ColorScheme(mContext, engine, isDarkOverride = false)
        val primaryContrast = ColorUtils.calculateContrast(
            scheme.onPrimary.toArgb(),
            scheme.primary.toArgb()
        )
        val primaryContainerContrast = ColorUtils.calculateContrast(
            scheme.onPrimaryContainer.toArgb(),
            scheme.primaryContainer.toArgb()
        )
        val secondaryContainerContrast = ColorUtils.calculateContrast(
            scheme.onSecondaryContainer.toArgb(),
            scheme.secondaryContainer.toArgb()
        )
        val onSurfaceContrast = ColorUtils.calculateContrast(
            scheme.onSurface.toArgb(),
            scheme.background.toArgb()
        )
        assertTrue("Dynamic primary contrast=$primaryContrast < 4.5", primaryContrast >= 4.5)
        assertTrue("Dynamic primaryContainer contrast=$primaryContainerContrast < 4.5", primaryContainerContrast >= 4.5)
        assertTrue("Dynamic secondaryContainer contrast=$secondaryContainerContrast < 4.5", secondaryContainerContrast >= 4.5)
        assertTrue("Dynamic onSurface vs background contrast=$onSurfaceContrast < 4.5", onSurfaceContrast >= 4.5)

        val neutralLight = buildGoogleNeutralM3ColorScheme(isDark = false)
        val pageCanvas = segmentedListCanvasColor(neutralLight, isDark = false)
        assertEquals(neutralLight.background, pageCanvas)
        assertFalse(
            "Page canvas should differ from bottom navigation bar surfaceContainer",
            pageCanvas == neutralLight.surfaceContainer
        )
    }

    @Test
    fun userInterfaceSettingFragmentRendersWithPureComposeView() {
        val controller = Robolectric.buildActivity(FragmentActivity::class.java).setup()
        try {
            val activity = controller.get()
            val fragment = UserInterfaceSettingFragment()
            activity.supportFragmentManager
                .beginTransaction()
                .add(android.R.id.content, fragment)
                .commitNow()

            assertTrue(
                "UserInterfaceSettingFragment must render a ComposeView root without legacy Preferences XML",
                fragment.view is ComposeView
            )
        } finally {
            controller.close()
        }
    }

    @Test
    fun settingMultiPanelFragmentUsesSurfaceTopAppBarAndMatchesCanvasSystemBars() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        try {
            val activity = controller.get()
            activity.onDrawerSectionSelected(MainActivity.ID_SECTION_SETTING)
            activity.supportFragmentManager.executePendingTransactions()

            val settingsFragment = activity.supportFragmentManager.findFragmentById(R.id.fragment_container)
            assertTrue(settingsFragment is SettingMultiPanelFragment)
            assertTrue(
                "SettingMultiPanelFragment must render a ComposeView root with surface-matched M3 TopAppBar",
                settingsFragment?.view is ComposeView
            )

            val theme = ThemeEngine.getTheme()
            val expectedCanvas = segmentedListCanvasColor(buildM3ColorScheme(activity, theme), theme.isDark).toArgb()
            assertEquals(expectedCanvas, activity.resolveColorBehindStatusBar(theme))
            assertEquals(expectedCanvas, activity.resolveColorBehindNavigationBar(theme))
        } finally {
            controller.close()
        }
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Test
    fun conciseThemeModeLabelsAndExpressiveTypographyResolveCleanly() {
        assertEquals("System", mContext.getString(AppThemeMode.SYSTEM_DEFAULT.labelRes))
        assertEquals("Light", mContext.getString(AppThemeMode.LIGHT.labelRes))
        assertEquals("Dark", mContext.getString(AppThemeMode.DARK.labelRes))
        assertEquals("Fruit Salad", mContext.getString(DynamicPaletteStyle.FRUIT_SALAD.labelRes))
        assertEquals("Expressive", mContext.getString(DynamicPaletteStyle.EXPRESSIVE.labelRes))
        assertEquals("Tonal Spot", mContext.getString(DynamicPaletteStyle.TONAL_SPOT.labelRes))
        assertEquals(DynamicPaletteStyle.FRUIT_SALAD, ThemeSettingsState().paletteStyle)
        assertEquals(GoogleSansFlexDisplayFontFamily, CashLedgerTypography.displaySmallEmphasized.fontFamily)
        assertEquals(GoogleSansFlexHeadlineFontFamily, CashLedgerTypography.titleLarge.fontFamily)
        assertEquals(GoogleSansFlexEmphasizedFontFamily, CashLedgerTypography.labelLargeEmphasized.fontFamily)
        assertEquals(GoogleSansFlexBodyFontFamily, CashLedgerTypography.bodyMedium.fontFamily)
        assertFalse(CashLedgerTypography.displaySmallEmphasized.fontFamily == GoogleSansCodeFontFamily)
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.S])
    fun fruitSaladAndExpressiveDynamicPalettesMatchAcrossComposeAndThemeEngine() = runBlocking {
        ThemePreferencesStore.updateSettings(
            context = mContext,
            mode = AppThemeMode.LIGHT,
            useDynamicColor = true,
            paletteStyle = DynamicPaletteStyle.FRUIT_SALAD
        )
        val engine = ThemeEngine.getTheme() as ThemeEngine
        assertEquals(DynamicPaletteStyle.FRUIT_SALAD, engine.dynamicPaletteStyle)

        val fruitSaladFromEngine = buildM3ColorScheme(mContext, engine, isDarkOverride = false)
        val fruitSaladFromCompose = buildDynamicM3ColorScheme(
            context = mContext,
            isDark = false,
            paletteStyle = DynamicPaletteStyle.FRUIT_SALAD
        )
        assertEquals(fruitSaladFromCompose, fruitSaladFromEngine)

        val fruitPrimaryHue = FloatArray(3).also {
            ColorUtils.colorToHSL(fruitSaladFromCompose.primaryContainer.toArgb(), it)
        }
        val fruitTertiaryHue = FloatArray(3).also {
            ColorUtils.colorToHSL(fruitSaladFromCompose.tertiaryContainer.toArgb(), it)
        }
        assertFalse(
            "Fruit Salad should provide playful multi-hue primaryContainer vs tertiaryContainer",
            fruitSaladFromCompose.primaryContainer == fruitSaladFromCompose.tertiaryContainer &&
                fruitPrimaryHue[0] == fruitTertiaryHue[0]
        )

        val tonalSpotScheme = buildDynamicM3ColorScheme(
            context = mContext,
            isDark = false,
            paletteStyle = DynamicPaletteStyle.TONAL_SPOT
        )
        assertFalse(
            "Fruit Salad scheme must differ from legacy Tonal Spot",
            fruitSaladFromCompose.primaryContainer == tonalSpotScheme.primaryContainer &&
                fruitSaladFromCompose.tertiaryContainer == tonalSpotScheme.tertiaryContainer
        )

        ThemePreferencesStore.updateSettings(
            context = mContext,
            mode = AppThemeMode.DARK,
            useDynamicColor = true,
            paletteStyle = DynamicPaletteStyle.EXPRESSIVE
        )
        assertEquals(DynamicPaletteStyle.EXPRESSIVE, engine.dynamicPaletteStyle)
        val expressiveDarkEngine = buildM3ColorScheme(mContext, engine, isDarkOverride = true)
        val expressiveDarkCompose = buildDynamicM3ColorScheme(
            context = mContext,
            isDark = true,
            paletteStyle = DynamicPaletteStyle.EXPRESSIVE
        )
        assertEquals(expressiveDarkCompose, expressiveDarkEngine)

        for (scheme in listOf(fruitSaladFromCompose, expressiveDarkCompose)) {
            val onSurfaceContrast = ColorUtils.calculateContrast(
                scheme.onSurface.toArgb(),
                scheme.background.toArgb()
            )
            val onPrimaryContainerContrast = ColorUtils.calculateContrast(
                scheme.onPrimaryContainer.toArgb(),
                scheme.primaryContainer.toArgb()
            )
            assertTrue("Contrast $onSurfaceContrast < 4.5", onSurfaceContrast >= 4.5)
            assertTrue("Container contrast $onPrimaryContainerContrast < 4.5", onPrimaryContainerContrast >= 4.5)
        }
    }
}
