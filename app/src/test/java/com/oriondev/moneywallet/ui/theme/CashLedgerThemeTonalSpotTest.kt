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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils
import androidx.test.core.app.ApplicationProvider
import com.google.android.material.color.utilities.Hct
import com.google.android.material.color.utilities.SchemeTonalSpot
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CashLedgerThemeTonalSpotTest {

    private lateinit var mContext: Context
    private lateinit var mOriginalMode: ThemeEngine.Mode

    @Before
    fun setUp() {
        mContext = ApplicationProvider.getApplicationContext()
        mOriginalMode = ThemeEngine.getTheme().mode
    }

    @After
    fun tearDown() {
        ThemeEngine.clearPreview()
        ThemeEngine.setMode(mOriginalMode)
        ThemePreferencesStore.setDynamicColorEnabled(
            mContext,
            ThemePreferencesStore.isDynamicColorSupported()
        )
    }

    @SuppressLint("RestrictedApi")
    @Test
    fun highContrastLightShiftsPrimaryAndContainerDeeperWithWhiteForegroundsAndWcgAaaContrast() {
        val highContrastLight = buildTonalSpotM3ColorScheme(
            seedColorArgb = AMBER_SEED_COLOR_ARGB,
            isDark = false,
            contrastLevel = HIGH_CONTRAST_LEVEL
        )
        val standardLight = SchemeTonalSpot(Hct.fromInt(AMBER_SEED_COLOR_ARGB), false, 0.0)
        val expectedHighContrast = SchemeTonalSpot(Hct.fromInt(AMBER_SEED_COLOR_ARGB), false, 1.0)

        assertEquals(expectedHighContrast.primary, highContrastLight.primary.toArgb())
        assertEquals(expectedHighContrast.onPrimary, highContrastLight.onPrimary.toArgb())
        assertEquals(expectedHighContrast.primaryContainer, highContrastLight.primaryContainer.toArgb())
        assertEquals(expectedHighContrast.onPrimaryContainer, highContrastLight.onPrimaryContainer.toArgb())

        assertTrue(
            "Expected high-contrast light primary tone < standard tone",
            Hct.fromInt(highContrastLight.primary.toArgb()).tone <
                Hct.fromInt(standardLight.primary).tone
        )
        assertTrue(
            "Expected high-contrast light primaryContainer tone < standard tone",
            Hct.fromInt(highContrastLight.primaryContainer.toArgb()).tone <
                Hct.fromInt(standardLight.primaryContainer).tone
        )

        assertEquals(Color.White, highContrastLight.onPrimary)
        assertEquals(Color.White, highContrastLight.onPrimaryContainer)

        val primaryContrast = ColorUtils.calculateContrast(
            highContrastLight.onPrimary.toArgb(),
            highContrastLight.primary.toArgb()
        )
        val containerContrast = ColorUtils.calculateContrast(
            highContrastLight.onPrimaryContainer.toArgb(),
            highContrastLight.primaryContainer.toArgb()
        )
        assertTrue("Expected primary AAA contrast >= 7.0, got $primaryContrast", primaryContrast >= 7.0)
        assertTrue("Expected primaryContainer AAA contrast >= 7.0, got $containerContrast", containerContrast >= 7.0)
    }

    @SuppressLint("RestrictedApi")
    @Test
    fun highContrastDarkMeetsWcgAaaContrastAcrossPrimaryAndSurfaceRoles() {
        val highContrastDark = buildTonalSpotM3ColorScheme(
            seedColorArgb = AMBER_SEED_COLOR_ARGB,
            isDark = true,
            contrastLevel = HIGH_CONTRAST_LEVEL
        )
        val expectedHighContrast = SchemeTonalSpot(Hct.fromInt(AMBER_SEED_COLOR_ARGB), true, 1.0)

        assertEquals(expectedHighContrast.primary, highContrastDark.primary.toArgb())
        assertEquals(expectedHighContrast.primaryContainer, highContrastDark.primaryContainer.toArgb())

        val primaryContrast = ColorUtils.calculateContrast(
            highContrastDark.onPrimary.toArgb(),
            highContrastDark.primary.toArgb()
        )
        val containerContrast = ColorUtils.calculateContrast(
            highContrastDark.onPrimaryContainer.toArgb(),
            highContrastDark.primaryContainer.toArgb()
        )
        val surfaceContrast = ColorUtils.calculateContrast(
            highContrastDark.onSurface.toArgb(),
            highContrastDark.surface.toArgb()
        )
        assertTrue("Expected dark primary AAA contrast >= 7.0, got $primaryContrast", primaryContrast >= 7.0)
        assertTrue("Expected dark primaryContainer AAA contrast >= 7.0, got $containerContrast", containerContrast >= 7.0)
        assertTrue("Expected dark surface AAA contrast >= 7.0, got $surfaceContrast", surfaceContrast >= 7.0)
    }

    @Test
    fun buildM3ColorSchemeFollowsGoogleNeutralAcrossModesWhenDynamicDisabled() {
        ThemePreferencesStore.setDynamicColorEnabled(mContext, false)
        val expectedLight = buildGoogleNeutralM3ColorScheme(isDark = false)
        ThemeEngine.setMode(ThemeEngine.Mode.LIGHT)
        val lightScheme = buildM3ColorScheme(mContext, ThemeEngine.getTheme())
        assertEquals(expectedLight.primary, lightScheme.primary)
        assertEquals(expectedLight.primaryContainer, lightScheme.primaryContainer)
        assertEquals(expectedLight.background, lightScheme.background)
        assertEquals(expectedLight.surface, lightScheme.surface)
        assertEquals(
            ThemeEngine.getTheme().drawerBackgroundColor,
            lightScheme.surfaceContainerLow.toArgb()
        )
        assertEquals(
            ThemeEngine.getTheme().colorWindowBackground,
            lightScheme.background.toArgb()
        )
        assertFalse(ThemeEngine.getTheme().colorWindowBackground == lightScheme.surfaceContainer.toArgb())
        assertFalse(lightScheme.surface == Color.Black)

        ThemeEngine.setMode(ThemeEngine.Mode.DARK)
        val darkScheme = buildM3ColorScheme(mContext, ThemeEngine.getTheme())
        assertEquals(
            ThemeEngine.getTheme().drawerSelectedItemColor,
            darkScheme.secondaryContainer.toArgb()
        )
        assertFalse(darkScheme.surface == Color.Black)

        ThemeEngine.setMode(ThemeEngine.Mode.DEEP_DARK)
        val deepDarkScheme = buildM3ColorScheme(mContext, ThemeEngine.getTheme())
        assertEquals(Color.Black, deepDarkScheme.background)
        assertEquals(Color.Black, deepDarkScheme.surface)
        assertEquals(Color.Black, deepDarkScheme.surfaceContainerLowest)
    }
}
