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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.ComposeView
import androidx.core.graphics.ColorUtils
import androidx.fragment.app.FragmentActivity
import androidx.test.core.app.ApplicationProvider
import com.google.android.material.color.utilities.Hct
import com.google.android.material.color.utilities.SchemeTonalSpot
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
            palette = mOriginalSettings.palette
        )
        Unit
    }

    @SuppressLint("RestrictedApi")
    @Test
    fun allCuratedPalettesEnforceTonalSpotHighContrastAndWcgAaaInLightAndDark() {
        for (palette in ThemePalette.entries) {
            for (isDark in listOf(false, true)) {
                val scheme = buildTonalSpotM3ColorScheme(
                    seedColorArgb = palette.seedColorArgb,
                    isDark = isDark,
                    contrastLevel = HIGH_CONTRAST_LEVEL
                )
                val expectedTonalSpot = SchemeTonalSpot(
                    Hct.fromInt(palette.seedColorArgb),
                    isDark,
                    HIGH_CONTRAST_LEVEL
                )
                assertEquals(
                    "Palette ${palette.name} (dark=$isDark) must use SchemeTonalSpot primary",
                    expectedTonalSpot.primary,
                    scheme.primary.toArgb()
                )
                assertEquals(
                    "Palette ${palette.name} (dark=$isDark) must use SchemeTonalSpot primaryContainer",
                    expectedTonalSpot.primaryContainer,
                    scheme.primaryContainer.toArgb()
                )

                val primaryContrast = ColorUtils.calculateContrast(
                    scheme.onPrimary.toArgb(),
                    scheme.primary.toArgb()
                )
                val containerContrast = ColorUtils.calculateContrast(
                    scheme.onPrimaryContainer.toArgb(),
                    scheme.primaryContainer.toArgb()
                )
                assertTrue(
                    "${palette.name} (dark=$isDark) primary contrast=$primaryContrast < 7.0",
                    primaryContrast >= WCAG_AAA_CONTRAST_RATIO
                )
                assertTrue(
                    "${palette.name} (dark=$isDark) primaryContainer contrast=$containerContrast < 7.0",
                    containerContrast >= WCAG_AAA_CONTRAST_RATIO
                )

                val surfaces = listOf(
                    scheme.surface,
                    scheme.surfaceContainerLowest,
                    scheme.surfaceContainer
                )
                for (surface in surfaces) {
                    val onSurfaceContrast = ColorUtils.calculateContrast(
                        scheme.onSurface.toArgb(),
                        surface.toArgb()
                    )
                    val outlineContrast = ColorUtils.calculateContrast(
                        scheme.outline.toArgb(),
                        surface.toArgb()
                    )
                    assertTrue(
                        "${palette.name} (dark=$isDark) onSurface contrast=$onSurfaceContrast < 7.0",
                        onSurfaceContrast >= WCAG_AAA_CONTRAST_RATIO
                    )
                    assertTrue(
                        "${palette.name} (dark=$isDark) outline contrast=$outlineContrast < 7.0",
                        outlineContrast >= WCAG_AAA_CONTRAST_RATIO
                    )
                }
            }
        }
    }

    @Test
    fun semanticFinancialColorsAreThemeIndependentAndMeetHighContrast() {
        val lightSemantics = cashLedgerSemanticColors(isDark = false)
        val darkSemantics = cashLedgerSemanticColors(isDark = true)

        for (palette in ThemePalette.entries) {
            val lightScheme = buildTonalSpotM3ColorScheme(
                seedColorArgb = palette.seedColorArgb,
                isDark = false,
                contrastLevel = HIGH_CONTRAST_LEVEL
            )
            val darkScheme = buildTonalSpotM3ColorScheme(
                seedColorArgb = palette.seedColorArgb,
                isDark = true,
                contrastLevel = HIGH_CONTRAST_LEVEL
            )

            for (surface in listOf(lightScheme.surfaceContainerLowest, lightScheme.surface)) {
                val incomeContrast = ColorUtils.calculateContrast(
                    lightSemantics.incomeColor.toArgb(),
                    surface.toArgb()
                )
                val expenseContrast = ColorUtils.calculateContrast(
                    lightSemantics.expenseColor.toArgb(),
                    surface.toArgb()
                )
                assertTrue(
                    "Light income contrast=$incomeContrast < 7.0 for ${palette.name}",
                    incomeContrast >= WCAG_AAA_CONTRAST_RATIO
                )
                assertTrue(
                    "Light expense contrast=$expenseContrast < 7.0 for ${palette.name}",
                    expenseContrast >= WCAG_AAA_CONTRAST_RATIO
                )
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
                assertTrue(
                    "Dark income contrast=$incomeContrast < 7.0 for ${palette.name}",
                    incomeContrast >= WCAG_AAA_CONTRAST_RATIO
                )
                assertTrue(
                    "Dark expense contrast=$expenseContrast < 7.0 for ${palette.name}",
                    expenseContrast >= WCAG_AAA_CONTRAST_RATIO
                )
            }
        }

        // Verify dark semantic colors are softer/desaturated compared to pure saturated channels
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
    fun themePreferencesPersistInDataStoreAndSyncThemeEngine() = runBlocking {
        val persisted = ThemePreferencesStore.updateSettings(
            context = mContext,
            mode = AppThemeMode.DARK,
            useDynamicColor = false,
            palette = ThemePalette.FOREST_SAGE_GREEN
        )
        assertEquals(AppThemeMode.DARK, persisted.mode)
        assertFalse(persisted.useDynamicColor)
        assertEquals(ThemePalette.FOREST_SAGE_GREEN, persisted.palette)

        val readBack = ThemePreferencesStore.readPersistedState(mContext)
        assertEquals(persisted, readBack)
        assertEquals(ThemeEngine.Mode.DARK, ThemeEngine.getTheme().mode)
        assertEquals(
            ThemePalette.FOREST_SAGE_GREEN.seedColorArgb,
            (ThemeEngine.getTheme() as ThemeEngine).resolveSeedColor(mContext, isDarkOverride = true)
        )

        val lightBlue = ThemePreferencesStore.updateSettings(
            context = mContext,
            mode = AppThemeMode.LIGHT,
            useDynamicColor = false,
            palette = ThemePalette.COOL_BLUE_SLATE
        )
        assertEquals(lightBlue, ThemePreferencesStore.readPersistedState(mContext))
        assertEquals(ThemeEngine.Mode.LIGHT, ThemeEngine.getTheme().mode)
        assertEquals(
            ThemePalette.COOL_BLUE_SLATE.seedColorArgb,
            (ThemeEngine.getTheme() as ThemeEngine).resolveSeedColor(mContext, isDarkOverride = false)
        )
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.S])
    fun dynamicColorOnAndroid12AdaptsThroughTonalSpotHighContrast() = runBlocking {
        ThemePreferencesStore.updateSettings(
            context = mContext,
            mode = AppThemeMode.LIGHT,
            useDynamicColor = true,
            palette = ThemePalette.WARM_AMBER_SAND
        )
        val engine = ThemeEngine.getTheme() as ThemeEngine
        assertTrue(engine.isDynamicColorEnabled)

        val scheme = buildM3ColorScheme(mContext, engine, isDarkOverride = false)
        val primaryContrast = ColorUtils.calculateContrast(
            scheme.onPrimary.toArgb(),
            scheme.primary.toArgb()
        )
        val outlineContrast = ColorUtils.calculateContrast(
            scheme.outline.toArgb(),
            scheme.surface.toArgb()
        )
        assertTrue("Dynamic primary contrast=$primaryContrast < 7.0", primaryContrast >= WCAG_AAA_CONTRAST_RATIO)
        assertTrue("Dynamic outline contrast=$outlineContrast < 7.0", outlineContrast >= WCAG_AAA_CONTRAST_RATIO)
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

    @Test
    fun conciseThemeModeAndPaletteLabelsResolveCleanly() {
        assertEquals("System", mContext.getString(AppThemeMode.SYSTEM_DEFAULT.labelRes))
        assertEquals("Light", mContext.getString(AppThemeMode.LIGHT.labelRes))
        assertEquals("Dark", mContext.getString(AppThemeMode.DARK.labelRes))

        assertEquals("Cool Blue", mContext.getString(ThemePalette.COOL_BLUE_SLATE.titleRes))
        assertEquals("Warm Amber", mContext.getString(ThemePalette.WARM_AMBER_SAND.titleRes))
        assertEquals("Forest Green", mContext.getString(ThemePalette.FOREST_SAGE_GREEN.titleRes))
    }
}
