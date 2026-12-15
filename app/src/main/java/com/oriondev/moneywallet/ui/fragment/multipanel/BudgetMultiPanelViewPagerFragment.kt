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

package com.oriondev.moneywallet.ui.fragment.multipanel

import android.content.BroadcastReceiver
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.database.ContentObserver
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.loader.app.LoaderManager
import androidx.loader.content.Loader
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.preference.CurrentWalletController
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.NewEditBudgetActivity
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity
import com.oriondev.moneywallet.ui.activity.TransactionListActivity
import com.oriondev.moneywallet.ui.activity.WalletListActivity
import com.oriondev.moneywallet.ui.fragment.base.NavigableFragment
import com.oriondev.moneywallet.ui.screen.BudgetRowUi
import com.oriondev.moneywallet.ui.screen.BudgetsComposeLoader
import com.oriondev.moneywallet.ui.screen.BudgetsScreen
import com.oriondev.moneywallet.ui.screen.BudgetsUiState
import com.oriondev.moneywallet.ui.screen.HomeWalletLedgerResult
import com.oriondev.moneywallet.ui.screen.ObservingAsyncLoader
import com.oriondev.moneywallet.ui.screen.TransactionComposeData
import com.oriondev.moneywallet.ui.screen.rememberFinancialAppearanceConfig
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine

/**
 * Primary Budgets tab implemented exclusively in Jetpack Compose with Material Design 3 Expressive.
 */
class BudgetMultiPanelViewPagerFragment :
    Fragment(),
    NavigableFragment,
    CurrentWalletController,
    ThemeEngine.ThemeObserver {

    private var mObserverContext: Context? = null
    private var mCurrentWalletObserver: BroadcastReceiver? = null
    private var mDataObserver: ContentObserver? = null

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)
    private var mCurrentWalletId by mutableLongStateOf(PreferenceManager.NO_CURRENT_WALLET)
    private var mLedger by mutableStateOf(HomeWalletLedgerResult(emptyList(), null))
    private var mRunningBudgets by mutableStateOf<List<BudgetRowUi>>(emptyList())
    private var mExpiredBudgets by mutableStateOf<List<BudgetRowUi>>(emptyList())
    private var mSelectedTabIndex by mutableIntStateOf(0)
    private var mSelectedBudgetId by mutableLongStateOf(0L)
    private var mIsDetailOpenOnCompact by mutableStateOf(false)
    private var mIsLoading by mutableStateOf(true)
    private var mShowWalletSelector by mutableStateOf(false)

    override fun onAttach(context: Context) {
        super.onAttach(context)
        val appContext = context.applicationContext
        mObserverContext = appContext
        mCurrentWalletObserver = PreferenceManager.registerCurrentWalletObserver(context, this)
        ThemeEngine.registerObserver(this)
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                restartLoaders()
            }
        }
        mDataObserver = observer
        appContext.contentResolver.registerContentObserver(DataContentProvider.CONTENT_BUDGETS, true, observer)
        appContext.contentResolver.registerContentObserver(DataContentProvider.CONTENT_TRANSACTIONS, true, observer)
        appContext.contentResolver.registerContentObserver(DataContentProvider.CONTENT_WALLETS, true, observer)
    }

    override fun onDetach() {
        val observerContext = mObserverContext
        val walletObserver = mCurrentWalletObserver
        if (observerContext != null && walletObserver != null) {
            PreferenceManager.unregisterCurrentWalletObserver(observerContext, walletObserver)
        }
        mDataObserver?.let { observerContext?.contentResolver?.unregisterContentObserver(it) }
        mDataObserver = null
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
        LoaderManager.getInstance(this).initLoader(LOADER_BUDGETS, null, mBudgetCallbacks)
        LoaderManager.getInstance(this).initLoader(LOADER_WALLETS, null, mWalletCallbacks)

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val activeWallet = remember(mLedger.wallets, mCurrentWalletId) {
                    mLedger.wallets.firstOrNull { it.id == mCurrentWalletId }
                }
                CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                    val appearance = rememberFinancialAppearanceConfig(mTheme, themeVersion = mThemeVersion)
                    BudgetsScreen(
                        uiState = BudgetsUiState(
                            selectedTabIndex = mSelectedTabIndex,
                            currentWalletId = mCurrentWalletId,
                            activeWallet = activeWallet,
                            wallets = mLedger.wallets,
                            totalWalletMoney = mLedger.totalMoney,
                            runningBudgets = mRunningBudgets,
                            expiredBudgets = mExpiredBudgets,
                            selectedBudgetId = mSelectedBudgetId,
                            isDetailOpenOnCompact = mIsDetailOpenOnCompact,
                            isLoading = mIsLoading
                        ),
                        appearance = appearance,
                        showWalletSelector = mShowWalletSelector,
                        onSelectTab = { index ->
                            mSelectedTabIndex = index
                            mIsDetailOpenOnCompact = false
                        },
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
                        onBudgetClick = { id ->
                            mSelectedBudgetId = id
                            mIsDetailOpenOnCompact = true
                        },
                        onCloseDetailOnCompact = {
                            mIsDetailOpenOnCompact = false
                        },
                        onAddBudgetClick = {
                            startActivity(
                                Intent(activity, NewEditBudgetActivity::class.java).apply {
                                    putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
                                }
                            )
                        },
                        onShowTransactionsClick = { budgetId ->
                            startActivity(
                                Intent(activity, TransactionListActivity::class.java).apply {
                                    putExtra(TransactionListActivity.BUDGET_ID, budgetId)
                                }
                            )
                        },
                        onEditBudgetClick = { budgetId ->
                            startActivity(
                                Intent(activity, NewEditBudgetActivity::class.java).apply {
                                    putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.EDIT_ITEM)
                                    putExtra(NewEditItemActivity.ID, budgetId)
                                }
                            )
                        },
                        onDeleteBudgetConfirm = { budgetId ->
                            val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_BUDGETS, budgetId)
                            activity?.contentResolver?.delete(uri, null, null)
                            mIsDetailOpenOnCompact = false
                            if (mSelectedBudgetId == budgetId) {
                                mSelectedBudgetId = 0L
                            }
                            restartLoaders()
                        }
                    )
                }
            }
        }
    }

    override fun navigateBack(): Boolean {
        if (mIsDetailOpenOnCompact) {
            mIsDetailOpenOnCompact = false
            return true
        }
        return false
    }

    override fun onCurrentWalletChanged(walletId: Long) {
        onCurrentWalletChanged(walletId, null)
    }

    override fun onCurrentWalletChanged(walletId: Long, walletName: String?) {
        mCurrentWalletId = walletId
        restartLoaders()
    }

    override fun onThemeChanged(theme: ITheme) {
        mTheme = theme
        mThemeVersion++
    }

    private fun restartLoaders() {
        if (!isAdded) {
            return
        }
        LoaderManager.getInstance(this).restartLoader(LOADER_BUDGETS, null, mBudgetCallbacks)
        LoaderManager.getInstance(this).restartLoader(LOADER_WALLETS, null, mWalletCallbacks)
    }

    private val mBudgetCallbacks = object : LoaderManager.LoaderCallbacks<Pair<List<BudgetRowUi>, List<BudgetRowUi>>> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<Pair<List<BudgetRowUi>, List<BudgetRowUi>>> {
            return ObservingAsyncLoader(
                context = requireContext(),
                uris = listOf(DataContentProvider.CONTENT_BUDGETS)
            ) { BudgetsComposeLoader.load(requireContext()) }
        }

        override fun onLoadFinished(
            loader: Loader<Pair<List<BudgetRowUi>, List<BudgetRowUi>>>,
            data: Pair<List<BudgetRowUi>, List<BudgetRowUi>>
        ) {
            mRunningBudgets = data.first
            mExpiredBudgets = data.second
            mIsLoading = false
        }

        override fun onLoaderReset(loader: Loader<Pair<List<BudgetRowUi>, List<BudgetRowUi>>>) = Unit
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
        }

        override fun onLoaderReset(loader: Loader<HomeWalletLedgerResult>) = Unit
    }

    companion object {
        private const val LOADER_BUDGETS = 6811
        private const val LOADER_WALLETS = 6812
    }
}
