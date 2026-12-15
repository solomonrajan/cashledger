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
import com.oriondev.moneywallet.storage.preference.CurrentWalletController
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.MainActivity
import com.oriondev.moneywallet.ui.activity.MainNavigationHost
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity
import com.oriondev.moneywallet.ui.activity.NewEditTransactionActivity
import com.oriondev.moneywallet.ui.activity.NewEditTransferActivity
import com.oriondev.moneywallet.ui.activity.WalletListActivity
import com.oriondev.moneywallet.ui.screen.DashboardPeriod
import com.oriondev.moneywallet.ui.screen.OverviewDashboardLoader
import com.oriondev.moneywallet.ui.screen.OverviewDashboardScreen
import com.oriondev.moneywallet.ui.screen.OverviewDashboardUiState
import com.oriondev.moneywallet.ui.screen.TransactionComposeData
import com.oriondev.moneywallet.ui.screen.rememberFinancialAppearanceConfig
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine

class OverviewDashboardFragment : Fragment(), CurrentWalletController, ThemeEngine.ThemeObserver {

    private var mObserverContext: Context? = null
    private var mCurrentWalletObserver: BroadcastReceiver? = null
    private var mLastFormattingSignature: String = TransactionComposeData.currentFormattingSignature()

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)
    private var mSelectedPeriod by mutableStateOf(DashboardPeriod.THIS_MONTH)
    private var mUiState by mutableStateOf(OverviewDashboardUiState())
    private var mShowWalletSelector by mutableStateOf(false)
    private var mHideAmounts by mutableStateOf(false)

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
        if (savedInstanceState != null) {
            val ordinal = savedInstanceState.getInt(SS_PERIOD_ORDINAL, DashboardPeriod.THIS_MONTH.ordinal)
            mSelectedPeriod = DashboardPeriod.entries.getOrElse(ordinal) { DashboardPeriod.THIS_MONTH }
            mHideAmounts = savedInstanceState.getBoolean(SS_HIDE_AMOUNTS, false)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        LoaderManager.getInstance(this).initLoader(LOADER_DASHBOARD, null, mLoaderCallbacks)

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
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
                val onPeriodSelectedCb = remember(this) { { period: DashboardPeriod -> selectPeriod(period) } }
                val onToggleHideAmountsCb = remember(this) { { mHideAmounts = !mHideAmounts } }
                val onOpenNetWorthOverviewCb = remember(this) {
                    {
                        (activity as? MainNavigationHost)?.navigateToAllWalletsOverview()
                            ?: navigateToSection(MainActivity.ID_SECTION_OVERVIEW)
                    }
                }
                val onOpenRecurrencesCb = remember(this) {
                    { navigateToSection(MainActivity.ID_SECTION_RECURRENCES) }
                }
                val onOpenDebtsCb = remember(this) {
                    { navigateToSection(MainActivity.ID_SECTION_DEBTS) }
                }
                val onOpenBudgetsCb = remember(this) {
                    { navigateToSection(MainActivity.ID_SECTION_BUDGETS) }
                }
                val onOpenAccountsCb = remember(this) {
                    { mShowWalletSelector = true }
                }
                val onAddTransactionCb = remember(this) { { launchNewTransaction() } }
                val onAddTransferCb = remember(this) { { launchNewTransfer() } }

                CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                    val appearance = rememberFinancialAppearanceConfig(mTheme, themeVersion = mThemeVersion)
                    OverviewDashboardScreen(
                        uiState = mUiState,
                        appearance = appearance,
                        showWalletSelector = mShowWalletSelector,
                        hideAmounts = mHideAmounts,
                        onDismissWalletSelector = onDismissWalletSelectorCb,
                        onSelectWallet = onSelectWalletCb,
                        onManageWalletsClick = onManageWalletsCb,
                        onPeriodSelected = onPeriodSelectedCb,
                        onToggleHideAmounts = onToggleHideAmountsCb,
                        onOpenNetWorthOverview = onOpenNetWorthOverviewCb,
                        onOpenRecurrencesClick = onOpenRecurrencesCb,
                        onOpenAccountsClick = onOpenAccountsCb,
                        onOpenDebtsClick = onOpenDebtsCb,
                        onOpenBudgetsClick = onOpenBudgetsCb,
                        onAddTransactionClick = onAddTransactionCb,
                        onAddTransferClick = onAddTransferCb
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val sig = TransactionComposeData.currentFormattingSignature()
        if (sig != mLastFormattingSignature) {
            mLastFormattingSignature = sig
            refreshDashboard()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(SS_PERIOD_ORDINAL, mSelectedPeriod.ordinal)
        outState.putBoolean(SS_HIDE_AMOUNTS, mHideAmounts)
    }

    override fun onThemeChanged(theme: ITheme) {
        mTheme = theme
        mThemeVersion++
    }

    override fun onCurrentWalletChanged(walletId: Long) {
        onCurrentWalletChanged(walletId, null)
    }

    override fun onCurrentWalletChanged(walletId: Long, walletName: String?) {
        mUiState = mUiState.copy(isRefreshing = true)
        LoaderManager.getInstance(this).restartLoader(LOADER_DASHBOARD, null, mLoaderCallbacks)
    }

    private fun refreshDashboard() {
        mUiState = mUiState.copy(isRefreshing = true)
        LoaderManager.getInstance(this).restartLoader(LOADER_DASHBOARD, null, mLoaderCallbacks)
    }

    private fun navigateToSection(sectionId: Int) {
        (activity as? MainNavigationHost)?.navigateToSection(sectionId)
    }

    private fun selectPeriod(period: DashboardPeriod) {
        if (mSelectedPeriod == period) {
            return
        }
        mSelectedPeriod = period
        mUiState = mUiState.copy(selectedPeriod = period, isRefreshing = true)
        LoaderManager.getInstance(this).restartLoader(LOADER_DASHBOARD, null, mLoaderCallbacks)
    }

    private fun launchNewTransaction() {
        val intent = Intent(activity, NewEditTransactionActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
            putExtra(NewEditTransactionActivity.TYPE, NewEditTransactionActivity.TYPE_STANDARD)
            putExtra(NewEditTransactionActivity.AUTO_OPEN_CALCULATOR, true)
        }
        startActivity(intent)
    }

    private fun launchNewTransfer() {
        val intent = Intent(activity, NewEditTransferActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
            putExtra(NewEditTransferActivity.AUTO_OPEN_CALCULATOR, true)
        }
        startActivity(intent)
    }

    private val mLoaderCallbacks = object : LoaderManager.LoaderCallbacks<OverviewDashboardUiState> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<OverviewDashboardUiState> {
            return OverviewDashboardLoader(requireContext(), mSelectedPeriod)
        }

        override fun onLoadFinished(
            loader: Loader<OverviewDashboardUiState>,
            data: OverviewDashboardUiState?
        ) {
            if (data != null) {
                mUiState = data
            } else {
                mUiState = mUiState.copy(isInitialLoading = false, isRefreshing = false)
            }
        }

        override fun onLoaderReset(loader: Loader<OverviewDashboardUiState>) = Unit
    }

    companion object {
        private const val LOADER_DASHBOARD = 201
        private const val SS_PERIOD_ORDINAL = "OverviewDashboardFragment::PeriodOrdinal"
        private const val SS_HIDE_AMOUNTS = "OverviewDashboardFragment::HideAmounts"
    }
}
