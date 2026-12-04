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

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.loader.app.LoaderManager
import androidx.loader.content.Loader
import com.oriondev.moneywallet.background.IconGroupLoader
import com.oriondev.moneywallet.model.Icon
import com.oriondev.moneywallet.model.IconGroup
import com.oriondev.moneywallet.ui.activity.base.BaseActivity
import com.oriondev.moneywallet.ui.screen.IconCategoryGroupUi
import com.oriondev.moneywallet.ui.screen.IconListScreen
import com.oriondev.moneywallet.ui.screen.IconListUiState
import com.oriondev.moneywallet.ui.screen.buildIconCategoryGroups
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine

/**
 * Created by andrea on 03/02/18.
 */
class IconListActivity : BaseActivity(),
    LoaderManager.LoaderCallbacks<List<IconGroup>> {

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mGroups by mutableStateOf<List<IconCategoryGroupUi>>(emptyList())
    private var mIsInitialLoading by mutableStateOf(true)
    private var mIsRefreshing by mutableStateOf(false)
    private var mSearchQuery by mutableStateOf("")
    private var mSelectedCategory by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) {
            mSearchQuery = savedInstanceState.getString(SS_SEARCH_QUERY, "")
            mSelectedCategory = savedInstanceState.getString(SS_SELECTED_CATEGORY)
        }

        LoaderManager.getInstance(this).initLoader(ICON_LOADER_ID, null, this)

        setContent {
            CashLedgerTheme(theme = mTheme) {
                IconListScreen(
                    uiState = IconListUiState(
                        groups = mGroups,
                        isInitialLoading = mIsInitialLoading,
                        isRefreshing = mIsRefreshing
                    ),
                    searchQuery = mSearchQuery,
                    selectedCategory = mSelectedCategory,
                    onSearchQueryChange = { mSearchQuery = it },
                    onCategorySelected = { mSelectedCategory = it },
                    onRefresh = { refreshIcons() },
                    onIconClick = { icon -> selectIcon(icon) },
                    onBackClick = { finish() }
                )
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(SS_SEARCH_QUERY, mSearchQuery)
        outState.putString(SS_SELECTED_CATEGORY, mSelectedCategory)
    }

    override fun onThemeSetup(theme: ITheme) {
        mTheme = theme
        super.onThemeSetup(theme)
    }

    override fun getColorBehindStatusBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }

    override fun getColorBehindNavigationBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }

    private fun refreshIcons() {
        mIsRefreshing = true
        LoaderManager.getInstance(this).restartLoader(ICON_LOADER_ID, null, this)
    }

    private fun selectIcon(icon: Icon) {
        val intent = Intent().apply {
            putExtra(RESULT_ICON, icon)
        }
        setResult(RESULT_OK, intent)
        finish()
    }

    override fun onCreateLoader(id: Int, args: Bundle?): Loader<List<IconGroup>> {
        return IconGroupLoader(this)
    }

    override fun onLoadFinished(loader: Loader<List<IconGroup>>, iconGroups: List<IconGroup>?) {
        mGroups = buildIconCategoryGroups(iconGroups ?: emptyList())
        mIsInitialLoading = false
        mIsRefreshing = false
    }

    override fun onLoaderReset(loader: Loader<List<IconGroup>>) {
        // immutable data kept until replacement load finishes
    }

    companion object {
        const val RESULT_ICON = "IconListActivity::Result::SelectedIcon"

        private const val ICON_LOADER_ID = 46
        private const val SS_SEARCH_QUERY = "IconListActivity::SavedState::SearchQuery"
        private const val SS_SELECTED_CATEGORY = "IconListActivity::SavedState::SelectedCategory"
    }
}
