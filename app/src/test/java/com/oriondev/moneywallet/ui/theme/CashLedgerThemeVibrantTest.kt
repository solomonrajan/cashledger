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
class CashLedgerThemeVibrantTest {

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
    }

    @SuppressLint("RestrictedApi")
    @Test
    fun vibrantSchemeMaximizesPrimaryPaletteChromaOverTonalSpot() {
        val seed = android.graphics.Color.parseColor("#4285F4")
        val vibrantLight = buildVibrantM3ColorScheme(seedColorArgb = seed, isDark = false)
        val tonalSpotLight = SchemeTonalSpot(Hct.fromInt(seed), false, 0.0)

        val vibrantPrimaryChroma = Hct.fromInt(vibrantLight.primary.toArgb()).chroma
        val tonalSpotPrimaryChroma = Hct.fromInt(tonalSpotLight.primary).chroma
        assertTrue(
            "Expected Vibrant primary chroma ($vibrantPrimaryChroma) > TonalSpot ($tonalSpotPrimaryChroma)",
            vibrantPrimaryChroma > tonalSpotPrimaryChroma
        )
        assertTrue(
            "Expected Vibrant neutral surface chroma > TonalSpot neutral surface chroma",
            Hct.fromInt(vibrantLight.surfaceContainer.toArgb()).chroma >
                Hct.fromInt(tonalSpotLight.surfaceContainer).chroma
        )
    }

    @Test
    fun buildM3ColorSchemeFollowsVibrantPaletteAcrossModes() {
        ThemeEngine.setMode(ThemeEngine.Mode.LIGHT)
        val lightScheme = buildM3ColorScheme(mContext, ThemeEngine.getTheme())
        assertEquals(
            ThemeEngine.getTheme().drawerBackgroundColor,
            lightScheme.surfaceContainerLow.toArgb()
        )
        assertEquals(
            ThemeEngine.getTheme().colorWindowBackground,
            lightScheme.surfaceContainer.toArgb()
        )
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
