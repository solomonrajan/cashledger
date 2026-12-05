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

package com.oriondev.moneywallet.ui.fragment.singlepanel

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.loader.app.LoaderManager
import androidx.loader.content.Loader
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.storage.preference.CurrentWalletController
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.BackupListActivity
import com.oriondev.moneywallet.ui.activity.CalendarActivity
import com.oriondev.moneywallet.ui.activity.ImportExportActivity
import com.oriondev.moneywallet.ui.activity.MainActivity
import com.oriondev.moneywallet.ui.activity.MainNavigationHost
import com.oriondev.moneywallet.ui.activity.SearchActivity
import com.oriondev.moneywallet.ui.activity.WalletListActivity
import com.oriondev.moneywallet.ui.screen.HomeWalletLedgerResult
import com.oriondev.moneywallet.ui.screen.InsightsHubRowItem
import com.oriondev.moneywallet.ui.screen.InsightsHubScreen
import com.oriondev.moneywallet.ui.screen.InsightsHubSection
import com.oriondev.moneywallet.ui.screen.InsightsHubUiState
import com.oriondev.moneywallet.ui.screen.ObservingAsyncLoader
import com.oriondev.moneywallet.ui.screen.TransactionComposeData
import com.oriondev.moneywallet.ui.screen.rememberFinancialAppearanceConfig
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine

class InsightsHubFragment : Fragment(), CurrentWalletController, ThemeEngine.ThemeObserver {

    private var mObserverContext: Context? = null
    private var mCurrentWalletObserver: BroadcastReceiver? = null

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)
    private var mCurrentWalletId by mutableStateOf(PreferenceManager.NO_CURRENT_WALLET)
    private var mLedger by mutableStateOf(HomeWalletLedgerResult(emptyList(), null))
    private var mShowWalletSelector by mutableStateOf(false)

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mObserverContext = context.applicationContext
        mCurrentWalletObserver = PreferenceManager.registerCurrentWalletObserver(context, this)
        ThemeEngine.registerObserver(this)
    }

    override fun onDetach() {
        val observerContext = mObserverContext
        val observer = mCurrentWalletObserver
        if (observerContext != null && observer != null) {
            PreferenceManager.unregisterCurrentWalletObserver(observerContext, observer)
        }
        mCurrentWalletObserver = null
        mObserverContext = null
        ThemeEngine.unregisterObserver(this)
        super.onDetach()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mTheme = ThemeEngine.getTheme()
        mCurrentWalletId = PreferenceManager.getCurrentWallet()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        LoaderManager.getInstance(this).initLoader(LOADER_WALLETS, null, mWalletCallbacks)

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val sections = remember(this) { buildSections() }
                val onOpenWalletSelectorCb = remember(this) { { mShowWalletSelector = true } }
                val onDismissWalletSelectorCb = remember(this) { { mShowWalletSelector = false } }
                val onSelectWalletCb = remember(this) {
                    { walletId: Long, walletName: String? ->
                        mShowWalletSelector = false
                        activity?.let { act -> PreferenceManager.setCurrentWallet(act, walletId, walletName) }
                        Unit
                    }
                }
                val onManageWalletsCb = remember(this) {
                    {
                        mShowWalletSelector = false
                        startActivity(Intent(activity, WalletListActivity::class.java))
                    }
                }

                CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                    val appearance = rememberFinancialAppearanceConfig(mTheme, themeVersion = mThemeVersion)
                    val activeWallet = mLedger.wallets.firstOrNull { it.id == mCurrentWalletId }
                    InsightsHubScreen(
                        uiState = InsightsHubUiState(
                            currentWalletId = mCurrentWalletId,
                            activeWallet = activeWallet,
                            wallets = mLedger.wallets,
                            totalWalletMoney = mLedger.totalMoney,
                            sections = sections
                        ),
                        appearance = appearance,
                        showWalletSelector = mShowWalletSelector,
                        onOpenWalletSelector = onOpenWalletSelectorCb,
                        onDismissWalletSelector = onDismissWalletSelectorCb,
                        onSelectWallet = onSelectWalletCb,
                        onManageWalletsClick = onManageWalletsCb
                    )
                }
            }
        }
    }

    private fun buildSections(): List<InsightsHubSection> {
        return listOf(
            InsightsHubSection(
                titleRes = R.string.insights_hub_section_analytics,
                items = listOf(
                    InsightsHubRowItem(
                        key = "reports",
                        titleRes = R.string.insights_hub_reports_title,
                        subtitleRes = R.string.insights_hub_reports_subtitle,
                        iconRes = R.drawable.ic_equalizer_24dp,
                        onClick = { navigateTo(MainActivity.ID_SECTION_OVERVIEW) }
                    ),
                    InsightsHubRowItem(
                        key = "calendar",
                        titleRes = R.string.title_activity_calendar,
                        iconRes = R.drawable.ic_calendar_black_24dp,
                        onClick = { startActivity(Intent(activity, CalendarActivity::class.java)) }
                    ),
                    InsightsHubRowItem(
                        key = "search",
                        titleRes = R.string.action_search,
                        iconRes = R.drawable.ic_search_black_24dp,
                        onClick = { startActivity(Intent(activity, SearchActivity::class.java)) }
                    ),
                    InsightsHubRowItem(
                        key = "categories",
                        titleRes = R.string.menu_category,
                        iconRes = R.drawable.ic_table_large_24dp,
                        onClick = { navigateTo(MainActivity.ID_SECTION_CATEGORIES) }
                    )
                )
            ),
            InsightsHubSection(
                titleRes = R.string.drawer_section_planning,
                items = listOf(
                    InsightsHubRowItem(
                        key = "budgets",
                        titleRes = R.string.menu_budget,
                        iconRes = R.drawable.ic_budget_24dp,
                        onClick = { navigateTo(MainActivity.ID_SECTION_BUDGETS) }
                    ),
                    InsightsHubRowItem(
                        key = "savings",
                        titleRes = R.string.menu_saving,
                        iconRes = R.drawable.ic_saving_24dp,
                        onClick = { navigateTo(MainActivity.ID_SECTION_SAVINGS) }
                    ),
                    InsightsHubRowItem(
                        key = "debts",
                        titleRes = R.string.menu_debt,
                        iconRes = R.drawable.ic_debt_24dp,
                        onClick = { navigateTo(MainActivity.ID_SECTION_DEBTS) }
                    ),
                    InsightsHubRowItem(
                        key = "recurrences",
                        titleRes = R.string.menu_recurrences,
                        iconRes = R.drawable.ic_restore_24dp,
                        onClick = { navigateTo(MainActivity.ID_SECTION_RECURRENCES) }
                    )
                )
            ),
            InsightsHubSection(
                titleRes = R.string.drawer_section_organize,
                items = listOf(
                    InsightsHubRowItem(
                        key = "events",
                        titleRes = R.string.menu_event,
                        iconRes = R.drawable.ic_assistant_photo_24dp,
                        onClick = { navigateTo(MainActivity.ID_SECTION_EVENTS) }
                    ),
                    InsightsHubRowItem(
                        key = "models",
                        titleRes = R.string.menu_models,
                        iconRes = R.drawable.ic_bookmark_black_24dp,
                        onClick = { navigateTo(MainActivity.ID_SECTION_MODELS) }
                    ),
                    InsightsHubRowItem(
                        key = "places",
                        titleRes = R.string.menu_place,
                        iconRes = R.drawable.ic_place_24dp,
                        onClick = { navigateTo(MainActivity.ID_SECTION_PLACES) }
                    ),
                    InsightsHubRowItem(
                        key = "people",
                        titleRes = R.string.menu_people,
                        iconRes = R.drawable.ic_people_black_24dp,
                        onClick = { navigateTo(MainActivity.ID_SECTION_PEOPLE) }
                    )
                )
            ),
            InsightsHubSection(
                titleRes = R.string.insights_hub_app_data,
                items = listOf(
                    InsightsHubRowItem(
                        key = "wallets",
                        titleRes = R.string.insights_hub_wallets,
                        iconRes = R.drawable.ic_icon_account_balance_wallet,
                        onClick = { startActivity(Intent(activity, WalletListActivity::class.java)) }
                    ),
                    InsightsHubRowItem(
                        key = "backup",
                        titleRes = R.string.insights_hub_backup,
                        iconRes = R.drawable.ic_sd_24dp,
                        onClick = { startActivity(Intent(activity, BackupListActivity::class.java)) }
                    ),
                    InsightsHubRowItem(
                        key = "import_export",
                        titleRes = R.string.insights_hub_import_export,
                        iconRes = R.drawable.ic_share_black_24dp,
                        onClick = { startActivity(Intent(activity, ImportExportActivity::class.java)) }
                    ),
                    InsightsHubRowItem(
                        key = "settings",
                        titleRes = R.string.menu_setting,
                        iconRes = R.drawable.ic_settings_24dp,
                        onClick = { navigateTo(MainActivity.ID_SECTION_SETTING) }
                    )
                )
            )
        )
    }

    private fun navigateTo(sectionId: Int) {
        (activity as? MainNavigationHost)?.navigateToSection(sectionId)
    }

    override fun onThemeChanged(theme: ITheme) {
        mTheme = theme
        mThemeVersion++
    }

    override fun onCurrentWalletChanged(walletId: Long) {
        mCurrentWalletId = walletId
    }

    override fun onCurrentWalletChanged(walletId: Long, walletName: String?) {
        mCurrentWalletId = walletId
    }

    private val mWalletCallbacks = object : LoaderManager.LoaderCallbacks<HomeWalletLedgerResult> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<HomeWalletLedgerResult> {
            return HubWalletLoader(requireContext())
        }

        override fun onLoadFinished(loader: Loader<HomeWalletLedgerResult>, data: HomeWalletLedgerResult?) {
            if (data != null) {
                mLedger = data
            }
        }

        override fun onLoaderReset(loader: Loader<HomeWalletLedgerResult>) = Unit
    }

    private class HubWalletLoader(context: Context) : ObservingAsyncLoader<HomeWalletLedgerResult>(context) {
        override fun loadInBackground(): HomeWalletLedgerResult {
            return TransactionComposeData.loadWalletLedger(context.contentResolver)
        }
    }

    companion object {
        private const val LOADER_WALLETS = 202
    }
}
