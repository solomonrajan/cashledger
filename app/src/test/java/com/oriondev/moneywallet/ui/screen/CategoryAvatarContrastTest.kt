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

package com.oriondev.moneywallet.ui.screen

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CategoryAvatarContrastTest {

    @Test
    fun lightModeDarkensLowContrastYellowAndAmberIcons() {
        val lightCard = Color.White
        val lowContrastColors = listOf(
            Color(0xFFFFEB3B), // Material Yellow 500
            Color(0xFFFFC107), // Material Amber 500
            Color(0xFFCDDC39), // Material Lime 500
            Color(0xFF00BCD4)  // Material Cyan 500
        )

        for (raw in lowContrastColors) {
            val (bg, tint) = resolveAvatarColors(
                rawColor = raw,
                containerSurface = lightCard,
                isDarkSurface = false
            )
            val compositedBg = ColorUtils.compositeColors(bg.toArgb(), lightCard.toArgb())
            val contrast = ColorUtils.calculateContrast(tint.toArgb(), compositedBg)
            assertTrue("Expected contrast >= 4.5 for $raw, got $contrast", contrast >= 4.5)
        }
    }

    @Test
    fun darkModeLightensVeryDarkIconsAgainstDarkSurface() {
        val darkCard = Color(0xFF1F2127)
        val darkColors = listOf(
            Color(0xFF000000),
            Color(0xFF1A237E),
            Color(0xFF3E2723)
        )

        for (raw in darkColors) {
            val (bg, tint) = resolveAvatarColors(
                rawColor = raw,
                containerSurface = darkCard,
                isDarkSurface = true
            )
            val compositedBg = ColorUtils.compositeColors(bg.toArgb(), darkCard.toArgb())
            val contrast = ColorUtils.calculateContrast(tint.toArgb(), compositedBg)
            assertTrue("Expected contrast >= 4.5 for $raw on dark surface, got $contrast", contrast >= 4.5)
        }
    }
}
