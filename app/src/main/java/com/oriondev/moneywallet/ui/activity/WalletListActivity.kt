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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.FragmentContainerView
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.fragment.multipanel.WalletMultiPanelFragment
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.view.theme.ITheme

/**
 * Wallet management activity hosting the M3 Expressive Compose [WalletMultiPanelFragment].
 */
class WalletListActivity : ThemedActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AndroidView(
                factory = { ctx ->
                    FragmentContainerView(ctx).apply {
                        id = R.id.fragment_container
                        val existing = supportFragmentManager.findFragmentByTag(TAG_FRAGMENT_WALLET_LIST)
                        if (existing == null && !supportFragmentManager.isStateSaved) {
                            supportFragmentManager.beginTransaction()
                                .replace(id, WalletMultiPanelFragment(), TAG_FRAGMENT_WALLET_LIST)
                                .commitNow()
                        }
                    }
                }
            )
        }
    }

    override fun getColorBehindStatusBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }

    override fun getColorBehindNavigationBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }

    companion object {
        private const val TAG_FRAGMENT_WALLET_LIST = "WalletListActivity::WalletMultiPanelFragment"
    }
}
