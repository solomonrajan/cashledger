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
import com.oriondev.moneywallet.ui.activity.CalculatorActivity
import com.oriondev.moneywallet.ui.activity.CalendarActivity
import com.oriondev.moneywallet.ui.activity.ImportExportActivity
import com.oriondev.moneywallet.ui.activity.MainActivity
import com.oriondev.moneywallet.ui.activity.MainNavigationHost
import com.oriondev.moneywallet.ui.activity.NewEditBudgetActivity
import com.oriondev.moneywallet.ui.activity.NewEditDebtActivity
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity
import com.oriondev.moneywallet.ui.activity.NewEditSavingActivity
import com.oriondev.moneywallet.ui.activity.NewEditTransactionActivity
import com.oriondev.moneywallet.ui.activity.NewEditTransferActivity
import com.oriondev.moneywallet.ui.activity.SearchActivity
import com.oriondev.moneywallet.ui.activity.TransactionListActivity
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
import java.util.Date

class OverviewDashboardFragment : Fragment(), CurrentWalletController, ThemeEngine.ThemeObserver {

    private var mObserverContext: Context? = null
    private var mCurrentWalletObserver: BroadcastReceiver? = null
    private var mLastFormattingSignature: String = TransactionComposeData.currentFormattingSignature()

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)
    private var mSelectedPeriod by mutableStateOf(DashboardPeriod.THIS_MONTH)
    private var mUiState by mutableStateOf(OverviewDashboardUiState())
    private var mShowWalletSelector by mutableStateOf(false)
    private var mShowQuickActionsSheet by mutableStateOf(false)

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
                val onRefreshCb = remember(this) { { refreshDashboard() } }
                val onSearchClickCb = remember(this) { { startActivity(Intent(activity, SearchActivity::class.java)) } }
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
                val onPeriodSelectedCb = remember(this) { { period: DashboardPeriod -> selectPeriod(period) } }
                val onCategoryClickCb = remember(this) {
                    { categoryId: Long, startDate: Date, endDate: Date ->
                        openCategoryTransactions(categoryId, startDate, endDate)
                    }
                }
                val onAddExpenseCb = remember(this) { { launchNewTransaction() } }
                val onTransferCb = remember(this) { { launchNewTransfer() } }
                val onCalculatorCb = remember(this) { { startActivity(Intent(activity, CalculatorActivity::class.java)) } }
                val onExportCb = remember(this) { { startActivity(Intent(activity, ImportExportActivity::class.java)) } }
                val onOpenQuickSheetCb = remember(this) { { mShowQuickActionsSheet = true } }
                val onDismissQuickSheetCb = remember(this) { { mShowQuickActionsSheet = false } }
                val onNewIncomeCb = remember(this) { { launchNewTransaction() } }
                val onNewBudgetCb = remember(this) { { launchNewItem(NewEditBudgetActivity::class.java) } }
                val onNewSavingCb = remember(this) { { launchNewItem(NewEditSavingActivity::class.java) } }
                val onNewDebtCb = remember(this) { { launchNewItem(NewEditDebtActivity::class.java) } }
                val onCalendarCb = remember(this) { { startActivity(Intent(activity, CalendarActivity::class.java)) } }
                val onSeeAllTxCb = remember(this) {
                    {
                        (activity as? MainNavigationHost)?.navigateToSection(MainActivity.ID_SECTION_TRANSACTIONS)
                            ?: startActivity(Intent(activity, TransactionListActivity::class.java))
                    }
                }
                val onRecentTxClickCb = remember(this) { { id: Long -> openEditTransaction(id) } }
                val onSpendingInsightsCb = remember(this) {
                    {
                        (activity as? MainNavigationHost)?.navigateToSection(MainActivity.ID_SECTION_OVERVIEW)
                            ?: Unit
                    }
                }

                CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                    val appearance = rememberFinancialAppearanceConfig(mTheme, themeVersion = mThemeVersion)
                    OverviewDashboardScreen(
                        uiState = mUiState,
                        appearance = appearance,
                        showWalletSelector = mShowWalletSelector,
                        showQuickActionsSheet = mShowQuickActionsSheet,
                        onRefresh = onRefreshCb,
                        onSearchClick = onSearchClickCb,
                        onOpenWalletSelector = onOpenWalletSelectorCb,
                        onDismissWalletSelector = onDismissWalletSelectorCb,
                        onSelectWallet = onSelectWalletCb,
                        onManageWalletsClick = onManageWalletsCb,
                        onPeriodSelected = onPeriodSelectedCb,
                        onCategoryClick = onCategoryClickCb,
                        onAddExpenseClick = onAddExpenseCb,
                        onTransferClick = onTransferCb,
                        onCalculatorClick = onCalculatorCb,
                        onExportClick = onExportCb,
                        onOpenQuickActionsSheet = onOpenQuickSheetCb,
                        onDismissQuickActionsSheet = onDismissQuickSheetCb,
                        onNewIncomeClick = onNewIncomeCb,
                        onNewBudgetClick = onNewBudgetCb,
                        onNewSavingClick = onNewSavingCb,
                        onNewDebtClick = onNewDebtCb,
                        onCalendarClick = onCalendarCb,
                        onSeeAllTransactionsClick = onSeeAllTxCb,
                        onRecentTransactionClick = onRecentTxClickCb,
                        onSpendingInsightsClick = onSpendingInsightsCb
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

    private fun selectPeriod(period: DashboardPeriod) {
        if (mSelectedPeriod == period) {
            return
        }
        mSelectedPeriod = period
        mUiState = mUiState.copy(selectedPeriod = period, isRefreshing = true)
        LoaderManager.getInstance(this).restartLoader(LOADER_DASHBOARD, null, mLoaderCallbacks)
    }

    private fun openCategoryTransactions(categoryId: Long, startDate: Date, endDate: Date) {
        val intent = Intent(activity, TransactionListActivity::class.java).apply {
            putExtra(TransactionListActivity.CATEGORY_ID, categoryId)
            putExtra(TransactionListActivity.START_DATE, startDate)
            putExtra(TransactionListActivity.END_DATE, endDate)
        }
        startActivity(intent)
    }

    private fun launchNewTransaction() {
        val intent = Intent(activity, NewEditTransactionActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
            putExtra(NewEditTransactionActivity.TYPE, NewEditTransactionActivity.TYPE_STANDARD)
        }
        startActivity(intent)
    }

    private fun launchNewTransfer() {
        val intent = Intent(activity, NewEditTransferActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
        }
        startActivity(intent)
    }

    private fun launchNewItem(activityClass: Class<*>) {
        val intent = Intent(activity, activityClass).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
        }
        startActivity(intent)
    }

    private fun openEditTransaction(id: Long) {
        if (id <= 0L) {
            return
        }
        val intent = Intent(activity, NewEditTransactionActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.EDIT_ITEM)
            putExtra(NewEditItemActivity.ID, id)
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
    }
}
