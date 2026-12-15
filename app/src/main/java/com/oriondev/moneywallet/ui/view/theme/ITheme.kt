/*
 * Copyright (c) 2018.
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

package com.oriondev.moneywallet.ui.view.theme

import androidx.core.graphics.ColorUtils

/**
 * This interface implements all the colors of a theme.
 */
interface ITheme {

    val colorPrimary: Int

    val colorPrimaryDark: Int

    val colorAccent: Int

    val mode: ThemeEngine.Mode

    val isDark: Boolean

    val textColorPrimary: Int

    val textColorSecondary: Int

    val textColorPrimaryInverse: Int

    val textColorSecondaryInverse: Int

    val colorCardBackground: Int

    val colorWindowForeground: Int

    val colorWindowBackground: Int

    val colorPrimaryContainer: Int
        get() = colorPrimary

    val colorOnPrimaryContainer: Int
        get() = getBestTextColor(colorPrimary)

    val colorSurfaceContainer: Int
        get() = colorCardBackground

    val colorSurfaceContainerLow: Int
        get() = colorCardBackground

    val colorOutlineVariant: Int
        get() = drawerDividerColor

    val colorRipple: Int

    val iconColor: Int

    val hintTextColor: Int

    val errorColor: Int

    val drawerBackgroundColor: Int

    val drawerIconColor: Int

    val drawerSelectedIconColor: Int

    val drawerTextColor: Int

    val drawerSelectedTextColor: Int

    val drawerSelectedItemColor: Int

    val drawerHeaderTextColor: Int
        get() = drawerTextColor

    val drawerSubtitleColor: Int
        get() = textColorSecondary

    val drawerDividerColor: Int
        get() = ColorUtils.setAlphaComponent(drawerTextColor, 0x1F)

    fun getBestColor(background: Int): Int

    fun getBestTextColor(background: Int): Int

    fun getBestHintColor(background: Int): Int

    fun getBestIconColor(background: Int): Int

    fun getVisibleColor(color: Int, fallback: Int): Int
}
