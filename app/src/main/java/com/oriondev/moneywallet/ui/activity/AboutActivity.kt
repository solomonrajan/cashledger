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

package com.oriondev.moneywallet.ui.activity

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.fragment.single.AboutScreenRoute
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine

/**
 * About screen host rendered directly with Jetpack Compose Material Design 3 Expressive.
 */
class AboutActivity : ThemedActivity() {

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mTheme = ThemeEngine.getTheme()
        val fillsWindow = resources.getBoolean(R.bool.panel_fills_window)
        setContent {
            CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                ExpressiveScaffold(
                    title = stringResource(id = R.string.title_activity_about),
                    isDark = mTheme.isDark,
                    onNavigateBack = { finish() }
                ) { innerPadding ->
                    AboutScreenRoute(
                        isDark = mTheme.isDark,
                        fillsWindow = fillsWindow,
                        contentPadding = innerPadding
                    )
                }
            }
        }
    }

    override fun onThemeSetup(theme: ITheme) {
        super.onThemeSetup(theme)
        mTheme = theme
        mThemeVersion++
    }

    override fun getColorBehindStatusBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }

    override fun getColorBehindNavigationBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }
}
