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

package com.oriondev.moneywallet.ui.fragment.singlepanel

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import androidx.fragment.app.Fragment
import androidx.loader.app.LoaderManager
import androidx.loader.content.Loader
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.background.OverviewDataLoader
import com.oriondev.moneywallet.model.Group
import com.oriondev.moneywallet.model.OverviewData
import com.oriondev.moneywallet.model.OverviewSetting
import com.oriondev.moneywallet.picker.OverviewSettingPicker
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.preference.CurrentWalletController
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.PeriodDetailActivity
import com.oriondev.moneywallet.ui.activity.WalletListActivity
import com.oriondev.moneywallet.ui.screen.HomeWalletLedgerResult
import com.oriondev.moneywallet.ui.screen.ObservingAsyncLoader
import com.oriondev.moneywallet.ui.screen.OverviewAnalyticsScreen
import com.oriondev.moneywallet.ui.screen.TransactionComposeData
import com.oriondev.moneywallet.ui.screen.rememberFinancialAppearanceConfig
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import java.util.Date

/**
 * Analytics / Overview screen implemented exclusively in Jetpack Compose with Material Design 3 Expressive.
 */
class OverviewSinglePanelFragment :
    Fragment(),
    OverviewSettingPicker.Controller,
    LoaderManager.LoaderCallbacks<OverviewData>,
    CurrentWalletController,
    ThemeEngine.ThemeObserver {

    private var mOverviewSettingPicker: OverviewSettingPicker? = null
    private var mBroadcastReceiver: BroadcastReceiver? = null
    private var mObserverContext: Context? = null

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)
    private var mCurrentWalletId by mutableLongStateOf(PreferenceManager.NO_CURRENT_WALLET)
    private var mWalletTitle by mutableStateOf("")
    private var mLedger by mutableStateOf(HomeWalletLedgerResult(emptyList(), null))

    internal val currentTitle: String
        get() = mWalletTitle
    private var mOverviewData by mutableStateOf<OverviewData?>(null)
    private var mIsLoading by mutableStateOf(true)
    private var mShowWalletSelector by mutableStateOf(false)

    private val isAllWalletsMode: Boolean
        get() = arguments?.getBoolean(ARG_ALL_WALLETS, false) == true

    internal fun resolveTitleRes(): Int = getTitleRes()

    internal fun isShowingCurrentWallet(): Boolean = showsCurrentWallet()

    @StringRes
    private fun getTitleRes(): Int {
        return if (isAllWalletsMode) R.string.overview_all_wallets_title else R.string.menu_overview
    }

    private fun showsCurrentWallet(): Boolean = !isAllWalletsMode

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mObserverContext = context.applicationContext
        mBroadcastReceiver = PreferenceManager.registerCurrentWalletObserver(context, this)
        ThemeEngine.registerObserver(this)
    }

    override fun onDetach() {
        val receiver = mBroadcastReceiver
        val act = mObserverContext
        if (receiver != null && act != null) {
            PreferenceManager.unregisterCurrentWalletObserver(act, receiver)
        }
        ThemeEngine.unregisterObserver(this)
        mBroadcastReceiver = null
        mObserverContext = null
        super.onDetach()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mTheme = ThemeEngine.getTheme()
        mCurrentWalletId = PreferenceManager.getCurrentWallet()
        mWalletTitle = resolveInitialWalletTitle(null)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mOverviewSettingPicker = OverviewSettingPicker.createPicker(childFragmentManager, TAG_SETTING_PICKER)
        LoaderManager.getInstance(this).initLoader(LOADER_OVERVIEW_DATA, null, this)
        LoaderManager.getInstance(this).initLoader(LOADER_WALLETS, null, mWalletCallbacks)

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val activeWallet = remember(mLedger.wallets, mCurrentWalletId) {
                    mLedger.wallets.firstOrNull { it.id == mCurrentWalletId }
                }
                CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                    val appearance = rememberFinancialAppearanceConfig(mTheme, themeVersion = mThemeVersion)
                    OverviewAnalyticsScreen(
                        title = stringResource(id = getTitleRes()),
                        subtitle = if (!isAllWalletsMode) mWalletTitle.takeIf { it.isNotBlank() } else null,
                        allWalletsMode = isAllWalletsMode,
                        currentWalletId = mCurrentWalletId,
                        activeWallet = activeWallet,
                        wallets = mLedger.wallets,
                        totalWalletMoney = mLedger.totalMoney,
                        overviewData = mOverviewData,
                        isLoading = mIsLoading,
                        appearance = appearance,
                        showWalletSelector = mShowWalletSelector,
                        onOpenWalletSelector = { mShowWalletSelector = true },
                        onDismissWalletSelector = { mShowWalletSelector = false },
                        onSelectWallet = { walletId, walletName ->
                            mShowWalletSelector = false
                            activity?.let { act -> PreferenceManager.setCurrentWallet(act, walletId, walletName) }
                        },
                        onManageWalletsClick = {
                            mShowWalletSelector = false
                            startActivity(Intent(activity, WalletListActivity::class.java))
                        },
                        onOpenSettingsClick = {
                            mOverviewSettingPicker?.showPicker()
                        },
                        onPeriodClick = { periodMoney ->
                            val intent = Intent(activity, PeriodDetailActivity::class.java).apply {
                                putExtra(PeriodDetailActivity.START_DATE, periodMoney.startDate)
                                putExtra(PeriodDetailActivity.END_DATE, periodMoney.endDate)
                            }
                            startActivity(intent)
                        },
                        onNavigateBack = {
                            @Suppress("DEPRECATION")
                            activity?.onBackPressed()
                        }
                    )
                }
            }
        }
    }

    override fun onOverviewSettingChanged(tag: String?, overviewSetting: OverviewSetting?) {
        mIsLoading = true
        LoaderManager.getInstance(this).restartLoader(LOADER_OVERVIEW_DATA, null, this)
    }

    override fun onCreateLoader(id: Int, args: Bundle?): Loader<OverviewData> {
        val setting = mOverviewSettingPicker?.currentSettings ?: OverviewSetting(
            Date(),
            Date(),
            Group.DAILY,
            OverviewSetting.CashFlow.NET_INCOMES
        )
        return OverviewDataLoader(requireContext(), setting, mAllWallets = isAllWalletsMode)
    }

    override fun onLoadFinished(loader: Loader<OverviewData>, data: OverviewData?) {
        mOverviewData = data
        mIsLoading = false
    }

    override fun onLoaderReset(loader: Loader<OverviewData>) = Unit

    override fun onCurrentWalletChanged(walletId: Long) {
        onCurrentWalletChanged(walletId, null)
    }

    override fun onCurrentWalletChanged(walletId: Long, walletName: String?) {
        mCurrentWalletId = walletId
        if (!isAllWalletsMode) {
            mWalletTitle = resolveInitialWalletTitle(walletName)
            if (isAdded) {
                mIsLoading = true
                LoaderManager.getInstance(this).restartLoader(LOADER_OVERVIEW_DATA, null, this)
            }
        }
    }

    private fun resolveInitialWalletTitle(walletName: String?): String {
        if (isAllWalletsMode) {
            return getString(R.string.overview_all_wallets_title)
        }
        return when {
            mCurrentWalletId == PreferenceManager.TOTAL_WALLET_ID -> getString(R.string.total_wallet_name)
            mCurrentWalletId == PreferenceManager.NO_CURRENT_WALLET -> getString(R.string.menu_overview)
            !walletName.isNullOrBlank() -> walletName
            else -> context?.let { TransactionComposeData.resolveWalletTitle(it, mCurrentWalletId) }
                ?: getString(R.string.menu_overview)
        }
    }

    private fun resolveLoadedWalletTitle(data: HomeWalletLedgerResult): String {
        if (isAllWalletsMode) {
            return getString(R.string.overview_all_wallets_title)
        }
        return when (mCurrentWalletId) {
            PreferenceManager.TOTAL_WALLET_ID -> getString(R.string.total_wallet_name)
            PreferenceManager.NO_CURRENT_WALLET -> getString(R.string.menu_overview)
            else -> data.wallets.firstOrNull { it.id == mCurrentWalletId }?.name
                ?: mWalletTitle.ifBlank { getString(R.string.menu_overview) }
        }
    }

    override fun onThemeChanged(theme: ITheme) {
        mTheme = theme
        mThemeVersion++
    }

    private val mWalletCallbacks = object : LoaderManager.LoaderCallbacks<HomeWalletLedgerResult> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<HomeWalletLedgerResult> {
            return ObservingAsyncLoader(
                context = requireContext(),
                uris = listOf(DataContentProvider.CONTENT_WALLETS)
            ) { TransactionComposeData.loadWalletLedger(requireContext().contentResolver) }
        }

        override fun onLoadFinished(loader: Loader<HomeWalletLedgerResult>, data: HomeWalletLedgerResult) {
            mLedger = data
            if (!isAllWalletsMode) {
                mWalletTitle = resolveLoadedWalletTitle(data)
            }
        }

        override fun onLoaderReset(loader: Loader<HomeWalletLedgerResult>) = Unit
    }

    companion object {
        private const val LOADER_OVERVIEW_DATA = 34848
        private const val LOADER_WALLETS = 34849
        private const val TAG_SETTING_PICKER = "OverviewSinglePanelFragment::Tag::OverviewSettingPicker"
        private const val ARG_ALL_WALLETS = "OverviewSinglePanelFragment::Arg::AllWallets"

        fun newInstance(allWallets: Boolean = false): OverviewSinglePanelFragment {
            return OverviewSinglePanelFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(ARG_ALL_WALLETS, allWallets)
                }
            }
        }
    }
}
