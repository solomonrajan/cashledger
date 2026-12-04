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

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.loader.app.LoaderManager
import androidx.loader.content.Loader
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Attachment
import com.oriondev.moneywallet.model.Category
import com.oriondev.moneywallet.model.Group
import com.oriondev.moneywallet.model.Money
import com.oriondev.moneywallet.model.Wallet
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.database.SQLiteDataException
import com.oriondev.moneywallet.storage.preference.CurrentWalletController
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.storage.wrapper.TransactionHeaderCursor
import com.oriondev.moneywallet.storage.wrapper.TransferHeaderCursor
import com.oriondev.moneywallet.ui.activity.CalendarActivity
import com.oriondev.moneywallet.ui.activity.CategoryPickerActivity
import com.oriondev.moneywallet.ui.activity.DrawerController
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity
import com.oriondev.moneywallet.ui.activity.NewEditTransactionActivity
import com.oriondev.moneywallet.ui.activity.NewEditTransferActivity
import com.oriondev.moneywallet.ui.activity.NewEditWalletActivity
import com.oriondev.moneywallet.ui.activity.PeriodDetailActivity
import com.oriondev.moneywallet.ui.activity.SearchActivity
import com.oriondev.moneywallet.ui.activity.WalletListActivity
import com.oriondev.moneywallet.ui.fragment.base.NavigableFragment
import com.oriondev.moneywallet.ui.fragment.base.TransactionSelectionMode
import com.oriondev.moneywallet.ui.screen.FinancialAppearanceConfig
import com.oriondev.moneywallet.ui.screen.HomeDetailTarget
import com.oriondev.moneywallet.ui.screen.HomeDialogState
import com.oriondev.moneywallet.ui.screen.HomeDialogs
import com.oriondev.moneywallet.ui.screen.HomeTransactionsScreen
import com.oriondev.moneywallet.ui.screen.HomeTransactionsUiState
import com.oriondev.moneywallet.ui.screen.HomeWalletLedgerResult
import com.oriondev.moneywallet.ui.screen.ObservingAsyncLoader
import com.oriondev.moneywallet.ui.screen.TransactionComposeData
import com.oriondev.moneywallet.ui.screen.TransactionDetailUi
import com.oriondev.moneywallet.ui.screen.TransactionDialogState
import com.oriondev.moneywallet.ui.screen.TransactionPeriodGroup
import com.oriondev.moneywallet.ui.screen.TransactionRowItem
import com.oriondev.moneywallet.ui.screen.TransferDetailUi
import com.oriondev.moneywallet.ui.screen.TransferPeriodGroup
import com.oriondev.moneywallet.ui.screen.TransferRowItem
import com.oriondev.moneywallet.ui.screen.WalletListState
import com.oriondev.moneywallet.ui.screen.rememberFinancialAppearanceConfig
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.DateUtils
import java.util.Date
import java.util.concurrent.Executor
import java.util.concurrent.Executors

/**
 * Home page Transactions & Transfers section implemented in Jetpack Compose with Material Design 3.
 */
class TransactionMultiPanelViewPagerFragment :
    Fragment(),
    NavigableFragment,
    CurrentWalletController,
    ThemeEngine.ThemeObserver {

    private data class HomeTransactionsLoadResult(
        val walletTitle: String,
        val groups: List<TransactionPeriodGroup>,
        @StringRes val emptyMessageRes: Int
    )

    private data class HomeTransfersLoadResult(
        val groups: List<TransferPeriodGroup>,
        @StringRes val emptyMessageRes: Int
    )

    private data class HomeDetailLoadResult(
        val target: HomeDetailTarget,
        val transactionDetail: TransactionDetailUi?,
        val transferDetail: TransferDetailUi?
    )

    private var mCurrentWalletObserver: BroadcastReceiver? = null
    private var mObserverContext: Context? = null
    private var mLastGroupType: Group = PreferenceManager.getCurrentGroupType()
    private var mLastFormattingSignature: String = TransactionComposeData.currentFormattingSignature()

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mWalletTitle by mutableStateOf("")
    private var mCurrentWalletId by mutableLongStateOf(PreferenceManager.getCurrentWallet())
    private var mCurrentTab: Int = 0
    private var mThemeVersion by mutableIntStateOf(0)

    private var mTransactionGroups by mutableStateOf<List<TransactionPeriodGroup>>(emptyList())
    private var mCollapsedPeriods by mutableStateOf<Set<String>>(emptySet())
    private var mIsTransactionsInitialLoading by mutableStateOf(true)
    private var mIsTransactionsRefreshing by mutableStateOf(false)
    private var mTransactionsEmptyMessageRes by mutableIntStateOf(R.string.message_no_transaction_found)

    private var mTransferGroups by mutableStateOf<List<TransferPeriodGroup>>(emptyList())
    private var mIsTransfersInitialLoading by mutableStateOf(true)
    private var mIsTransfersRefreshing by mutableStateOf(false)
    private var mTransfersEmptyMessageRes by mutableIntStateOf(R.string.message_no_transfer_found)

    private var mSelectedTransactionIds by mutableStateOf<Set<Long>>(emptySet())
    private var mDetailTarget by mutableStateOf<HomeDetailTarget>(HomeDetailTarget.None)
    private var mIsDetailOpenOnCompact by mutableStateOf(false)
    private var mTransactionDetail by mutableStateOf<TransactionDetailUi?>(null)
    private var mTransferDetail by mutableStateOf<TransferDetailUi?>(null)
    private var mIsDetailLoading by mutableStateOf(false)
    private var mWallets by mutableStateOf<List<Wallet>>(emptyList())
    private var mTotalWalletMoney by mutableStateOf<Money?>(null)
    private var mDialogState by mutableStateOf<HomeDialogState>(HomeDialogState.None)
    private var mDeletingTransactionId: Long? = null
    private var mDeletingTransferId: Long? = null

    val currentTitle: String
        get() = mWalletTitle

    private val mCategoryPickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            @Suppress("DEPRECATION")
            val category = result.data?.getParcelableExtra<Category>(CategoryPickerActivity.RESULT_CATEGORY)
            if (category != null) {
                onCategoryPicked(category)
            }
        }
    }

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
        mWalletTitle = resolveInitialWalletTitle(null)
        mCollapsedPeriods = PreferenceManager.getCollapsedPeriods()

        if (savedInstanceState != null) {
            mCurrentTab = savedInstanceState.getInt(SS_CURRENT_TAB, 0)
            mIsDetailOpenOnCompact = savedInstanceState.getBoolean(SS_DETAIL_OPEN_COMPACT, false)
            val savedKind = savedInstanceState.getInt(SS_DETAIL_KIND, DETAIL_KIND_NONE)
            val savedDetailId = savedInstanceState.getLong(SS_DETAIL_ID, 0L)
            mDetailTarget = when {
                savedKind == DETAIL_KIND_TRANSACTION && savedDetailId > 0L -> HomeDetailTarget.Transaction(savedDetailId)
                savedKind == DETAIL_KIND_TRANSFER && savedDetailId > 0L -> HomeDetailTarget.Transfer(savedDetailId)
                else -> HomeDetailTarget.None
            }
            val savedSelection = savedInstanceState.getLongArray(SS_SELECTED_IDS)
            if (savedSelection != null) {
                mSelectedTransactionIds = savedSelection.toSet()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val loaderManager = LoaderManager.getInstance(this)
        loaderManager.initLoader(LOADER_TRANSACTIONS, null, mTransactionsCallbacks)
        loaderManager.initLoader(LOADER_TRANSFERS, null, mTransfersCallbacks)
        loaderManager.initLoader(LOADER_WALLETS, null, mWalletsCallbacks)
        if (mDetailTarget !is HomeDetailTarget.None) {
            mIsDetailLoading = true
            loaderManager.initLoader(LOADER_DETAIL, null, mDetailCallbacks)
        }
        updateDrawerLockMode()

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val onTabChangedCb = remember(this) { { page: Int -> handleTabChanged(page) } }
                val onOpenDrawerCb = remember(this) { { (activity as? DrawerController)?.openDrawer() ?: Unit } }
                val onSearchClickCb = remember(this) { { startActivity(Intent(activity, SearchActivity::class.java)) } }
                val onCalendarClickCb = remember(this) { { startActivity(Intent(activity, CalendarActivity::class.java)) } }
                val onOpenWalletSelectorCb = remember(this) { { mDialogState = HomeDialogState.WalletSelector } }
                val onSelectCurrentWalletCb = remember(this) {
                    { walletId: Long, walletName: String? ->
                        mDialogState = HomeDialogState.None
                        selectCurrentWallet(walletId, walletName)
                    }
                }
                val onFabClickCb = remember(this) { { page: Int -> handleFabClick(page) } }
                val onRefreshTransactionsCb = remember(this) { { refreshTransactions() } }
                val onRefreshTransfersCb = remember(this) { { refreshTransfers() } }
                val onTogglePeriodCb = remember(this) { { key: String -> togglePeriod(key) } }
                val onPeriodReportClickCb = remember(this) { { startDate: Date, endDate: Date -> openPeriodReport(startDate, endDate) } }
                val onTransactionClickCb = remember(this) { { item: TransactionRowItem -> handleTransactionClick(item) } }
                val onTransactionLongClickCb = remember(this) { { item: TransactionRowItem -> handleTransactionLongClick(item) } }
                val onTransferClickCb = remember(this) { { item: TransferRowItem -> openDetail(HomeDetailTarget.Transfer(item.id)) } }
                val onClearSelectionCb = remember(this) { { clearSelection() } }
                val onSelectAllCb = remember(this) { { selectAll() } }
                val onRequestDeleteSelectedCb = remember(this) {
                    {
                        if (mSelectedTransactionIds.isNotEmpty()) {
                            mDialogState = HomeDialogState.TransactionDialog(
                                TransactionDialogState.ConfirmDeleteSelected(mSelectedTransactionIds.size)
                            )
                        }
                    }
                }
                val onConfirmDeleteSelectedCb = remember(this) { { deleteSelectedTransactions() } }
                val onRequestMoveSelectedCb = remember(this) {
                    {
                        mDialogState = HomeDialogState.TransactionDialog(TransactionDialogState.WalletPicker)
                    }
                }
                val onWalletPickedCb = remember(this) { { wallet: Wallet -> handleWalletPicked(wallet) } }
                val onConfirmMoveCb = remember(this) { { confirm: TransactionDialogState.ConfirmMove -> executeConfirmedMove(confirm) } }
                val onNewWalletClickCb = remember(this) {
                    {
                        mDialogState = HomeDialogState.None
                        startActivity(Intent(activity, NewEditWalletActivity::class.java))
                    }
                }
                val onManageWalletsClickCb = remember(this) {
                    {
                        openManageWallets()
                    }
                }
                val onRequestChangeCategorySelectedCb = remember(this) { { launchCategoryPicker() } }
                val onRequestDeleteSingleTransactionCb = remember(this) {
                    { id: Long ->
                        if (mDeletingTransactionId != id) {
                            mDialogState = HomeDialogState.TransactionDialog(
                                TransactionDialogState.ConfirmDeleteSingle(id)
                            )
                        }
                    }
                }
                val onConfirmDeleteSingleTransactionCb = remember(this) { { id: Long -> deleteSingleTransaction(id) } }
                val onEditTransactionCb = remember(this) { { id: Long -> openEditTransaction(id) } }
                val onDuplicateTransactionCb = remember(this) { { id: Long -> openDuplicateTransaction(id) } }
                val onRequestDeleteTransferCb = remember(this) {
                    { id: Long ->
                        if (mDeletingTransferId != id) {
                            mDialogState = HomeDialogState.ConfirmDeleteTransfer(id)
                        }
                    }
                }
                val onConfirmDeleteTransferCb = remember(this) { { id: Long -> deleteSingleTransfer(id) } }
                val onEditTransferCb = remember(this) { { id: Long -> openEditTransfer(id) } }
                val onCloseDetailCb = remember(this) { { closeDetail() } }
                val onAttachmentClickCb = remember(this) {
                    { attachment: Attachment ->
                        activity?.let { act -> Attachment.openAttachment(act, attachment) }
                        Unit
                    }
                }
                val onDismissDialogCb = remember(this) { { mDialogState = HomeDialogState.None } }

                CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                    val appearance = rememberFinancialAppearanceConfig(mTheme, themeVersion = mThemeVersion)
                    Box(modifier = Modifier.fillMaxSize()) {
                        HomeContentHost(
                            appearance = appearance,
                            onTabChanged = onTabChangedCb,
                            onOpenDrawer = onOpenDrawerCb,
                            onSearchClick = onSearchClickCb,
                            onCalendarClick = onCalendarClickCb,
                            onOpenWalletSelector = onOpenWalletSelectorCb,
                            onFabClick = onFabClickCb,
                            onRefreshTransactions = onRefreshTransactionsCb,
                            onRefreshTransfers = onRefreshTransfersCb,
                            onTogglePeriod = onTogglePeriodCb,
                            onPeriodReportClick = onPeriodReportClickCb,
                            onTransactionClick = onTransactionClickCb,
                            onTransactionLongClick = onTransactionLongClickCb,
                            onTransferClick = onTransferClickCb,
                            onClearSelection = onClearSelectionCb,
                            onSelectAll = onSelectAllCb,
                            onRequestDeleteSelected = onRequestDeleteSelectedCb,
                            onRequestMoveSelected = onRequestMoveSelectedCb,
                            onRequestChangeCategorySelected = onRequestChangeCategorySelectedCb,
                            onRequestDeleteSingleTransaction = onRequestDeleteSingleTransactionCb,
                            onEditTransaction = onEditTransactionCb,
                            onDuplicateTransaction = onDuplicateTransactionCb,
                            onRequestDeleteTransfer = onRequestDeleteTransferCb,
                            onEditTransfer = onEditTransferCb,
                            onCloseDetail = onCloseDetailCb,
                            onAttachmentClick = onAttachmentClickCb
                        )
                        HomeDialogsHost(
                            appearance = appearance,
                            onDismissDialog = onDismissDialogCb,
                            onSelectCurrentWallet = onSelectCurrentWalletCb,
                            onConfirmDeleteSingleTransaction = onConfirmDeleteSingleTransactionCb,
                            onConfirmDeleteSelected = onConfirmDeleteSelectedCb,
                            onWalletPicked = onWalletPickedCb,
                            onConfirmMove = onConfirmMoveCb,
                            onNewWalletClick = onNewWalletClickCb,
                            onManageWalletsClick = onManageWalletsClickCb,
                            onConfirmDeleteTransfer = onConfirmDeleteTransferCb
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun HomeContentHost(
        appearance: FinancialAppearanceConfig,
        onTabChanged: (Int) -> Unit,
        onOpenDrawer: () -> Unit,
        onSearchClick: () -> Unit,
        onCalendarClick: () -> Unit,
        onOpenWalletSelector: () -> Unit,
        onFabClick: (Int) -> Unit,
        onRefreshTransactions: () -> Unit,
        onRefreshTransfers: () -> Unit,
        onTogglePeriod: (String) -> Unit,
        onPeriodReportClick: (Date, Date) -> Unit,
        onTransactionClick: (TransactionRowItem) -> Unit,
        onTransactionLongClick: (TransactionRowItem) -> Unit,
        onTransferClick: (TransferRowItem) -> Unit,
        onClearSelection: () -> Unit,
        onSelectAll: () -> Unit,
        onRequestDeleteSelected: () -> Unit,
        onRequestMoveSelected: () -> Unit,
        onRequestChangeCategorySelected: () -> Unit,
        onRequestDeleteSingleTransaction: (Long) -> Unit,
        onEditTransaction: (Long) -> Unit,
        onDuplicateTransaction: (Long) -> Unit,
        onRequestDeleteTransfer: (Long) -> Unit,
        onEditTransfer: (Long) -> Unit,
        onCloseDetail: () -> Unit,
        onAttachmentClick: (Attachment) -> Unit
    ) {
        val activeWallet by remember {
            derivedStateOf { mWallets.firstOrNull { it.id == mCurrentWalletId } }
        }
        val uiState = HomeTransactionsUiState(
            currentWalletId = mCurrentWalletId,
            walletTitle = mWalletTitle,
            activeWallet = activeWallet,
            transactionGroups = mTransactionGroups,
            collapsedPeriods = mCollapsedPeriods,
            isTransactionsInitialLoading = mIsTransactionsInitialLoading,
            isTransactionsRefreshing = mIsTransactionsRefreshing,
            transactionsEmptyMessageRes = mTransactionsEmptyMessageRes,
            transferGroups = mTransferGroups,
            isTransfersInitialLoading = mIsTransfersInitialLoading,
            isTransfersRefreshing = mIsTransfersRefreshing,
            transfersEmptyMessageRes = mTransfersEmptyMessageRes,
            selectedTransactionIds = mSelectedTransactionIds,
            detailTarget = mDetailTarget,
            isDetailOpenOnCompact = mIsDetailOpenOnCompact,
            transactionDetail = mTransactionDetail,
            transferDetail = mTransferDetail,
            isDetailLoading = mIsDetailLoading
        )
        HomeTransactionsScreen(
            uiState = uiState,
            appearance = appearance,
            initialTab = mCurrentTab,
            onTabChanged = onTabChanged,
            onOpenDrawer = onOpenDrawer,
            onSearchClick = onSearchClick,
            onCalendarClick = onCalendarClick,
            onOpenWalletSelector = onOpenWalletSelector,
            onFabClick = onFabClick,
            onRefreshTransactions = onRefreshTransactions,
            onRefreshTransfers = onRefreshTransfers,
            onTogglePeriod = onTogglePeriod,
            onPeriodReportClick = onPeriodReportClick,
            onTransactionClick = onTransactionClick,
            onTransactionLongClick = onTransactionLongClick,
            onTransferClick = onTransferClick,
            onClearSelection = onClearSelection,
            onSelectAll = onSelectAll,
            onRequestDeleteSelected = onRequestDeleteSelected,
            onRequestMoveSelected = onRequestMoveSelected,
            onRequestChangeCategorySelected = onRequestChangeCategorySelected,
            onRequestDeleteSingleTransaction = onRequestDeleteSingleTransaction,
            onEditTransaction = onEditTransaction,
            onDuplicateTransaction = onDuplicateTransaction,
            onRequestDeleteTransfer = onRequestDeleteTransfer,
            onEditTransfer = onEditTransfer,
            onCloseDetail = onCloseDetail,
            onAttachmentClick = onAttachmentClick
        )
    }

    @Composable
    private fun HomeDialogsHost(
        appearance: FinancialAppearanceConfig,
        onDismissDialog: () -> Unit,
        onSelectCurrentWallet: (Long, String?) -> Unit,
        onConfirmDeleteSingleTransaction: (Long) -> Unit,
        onConfirmDeleteSelected: () -> Unit,
        onWalletPicked: (Wallet) -> Unit,
        onConfirmMove: (TransactionDialogState.ConfirmMove) -> Unit,
        onNewWalletClick: () -> Unit,
        onManageWalletsClick: () -> Unit,
        onConfirmDeleteTransfer: (Long) -> Unit
    ) {
        val dialogState = mDialogState
        if (dialogState == HomeDialogState.None) {
            return
        }
        val walletListState = remember(mWallets) { WalletListState(mWallets) }
        HomeDialogs(
            dialogState = dialogState,
            currentWalletId = mCurrentWalletId,
            walletListState = walletListState,
            totalWalletMoney = mTotalWalletMoney,
            appearance = appearance,
            onDismiss = onDismissDialog,
            onSelectCurrentWallet = onSelectCurrentWallet,
            onConfirmDeleteSingleTransaction = onConfirmDeleteSingleTransaction,
            onConfirmDeleteSelected = onConfirmDeleteSelected,
            onWalletPicked = onWalletPicked,
            onConfirmMove = onConfirmMove,
            onNewWalletClick = onNewWalletClick,
            onManageWalletsClick = onManageWalletsClick,
            onConfirmDeleteTransfer = onConfirmDeleteTransfer
        )
    }

    override fun onResume() {
        super.onResume()
        val storedCollapsed = PreferenceManager.getCollapsedPeriods()
        if (storedCollapsed != mCollapsedPeriods) {
            mCollapsedPeriods = storedCollapsed
            retainVisibleSelectedIds()
        }
        val groupType = PreferenceManager.getCurrentGroupType()
        val formattingSig = TransactionComposeData.currentFormattingSignature()
        if (groupType != mLastGroupType || formattingSig != mLastFormattingSignature) {
            mLastGroupType = groupType
            mLastFormattingSignature = formattingSig
            refreshTransactions()
            refreshTransfers()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(SS_CURRENT_TAB, mCurrentTab)
        outState.putBoolean(SS_DETAIL_OPEN_COMPACT, mIsDetailOpenOnCompact)
        when (val target = mDetailTarget) {
            HomeDetailTarget.None -> {
                outState.putInt(SS_DETAIL_KIND, DETAIL_KIND_NONE)
                outState.putLong(SS_DETAIL_ID, 0L)
            }
            is HomeDetailTarget.Transaction -> {
                outState.putInt(SS_DETAIL_KIND, DETAIL_KIND_TRANSACTION)
                outState.putLong(SS_DETAIL_ID, target.id)
            }
            is HomeDetailTarget.Transfer -> {
                outState.putInt(SS_DETAIL_KIND, DETAIL_KIND_TRANSFER)
                outState.putLong(SS_DETAIL_ID, target.id)
            }
        }
        outState.putLongArray(SS_SELECTED_IDS, mSelectedTransactionIds.toLongArray())
    }

    override fun onThemeChanged(theme: ITheme) {
        mTheme = theme
        mThemeVersion++
    }

    override fun onCurrentWalletChanged(walletId: Long) {
        onCurrentWalletChanged(walletId, null)
    }

    override fun onCurrentWalletChanged(walletId: Long, walletName: String?) {
        clearSelection()
        mCurrentWalletId = walletId
        if (!isAdded) {
            return
        }
        mWalletTitle = resolveInitialWalletTitle(walletName)
        mIsTransactionsInitialLoading = true
        mIsTransfersInitialLoading = true
        val loaderManager = LoaderManager.getInstance(this)
        loaderManager.restartLoader(LOADER_TRANSACTIONS, null, mTransactionsCallbacks)
        loaderManager.restartLoader(LOADER_TRANSFERS, null, mTransfersCallbacks)
    }

    private fun selectCurrentWallet(walletId: Long, walletName: String?) {
        val ctx = context ?: return
        mCurrentWalletId = walletId
        PreferenceManager.setCurrentWallet(ctx, walletId, walletName)
    }

    internal fun openManageWallets() {
        mDialogState = HomeDialogState.None
        activity?.let { act ->
            startActivity(Intent(act, WalletListActivity::class.java))
        }
    }

    override fun navigateBack(): Boolean {
        if (!isExpandedLayout() && mIsDetailOpenOnCompact && mDetailTarget !is HomeDetailTarget.None) {
            closeDetail()
            return true
        }
        if (mSelectedTransactionIds.isNotEmpty()) {
            clearSelection()
            return true
        }
        return false
    }

    private fun isExpandedLayout(): Boolean {
        return resources.configuration.screenWidthDp >= 840
    }

    private fun updateDrawerLockMode() {
        val locked = !isExpandedLayout() && mIsDetailOpenOnCompact && mDetailTarget !is HomeDetailTarget.None
        (activity as? DrawerController)?.setDrawerLockMode(
            if (locked) DrawerLayout.LOCK_MODE_LOCKED_CLOSED else DrawerLayout.LOCK_MODE_UNLOCKED
        )
    }

    private fun handleTabChanged(page: Int) {
        if (mCurrentTab != page) {
            mCurrentTab = page
            clearSelection()
        }
    }

    private fun handleFabClick(page: Int) {
        val intent = when (page) {
            0 -> Intent(activity, NewEditTransactionActivity::class.java).apply {
                putExtra(NewEditTransactionActivity.AUTO_OPEN_CALCULATOR, true)
            }
            1 -> Intent(activity, NewEditTransferActivity::class.java)
            else -> return
        }
        intent.putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
        startActivity(intent)
    }

    private fun refreshTransactions() {
        mIsTransactionsRefreshing = true
        LoaderManager.getInstance(this).restartLoader(LOADER_TRANSACTIONS, null, mTransactionsCallbacks)
    }

    private fun refreshTransfers() {
        mIsTransfersRefreshing = true
        LoaderManager.getInstance(this).restartLoader(LOADER_TRANSFERS, null, mTransfersCallbacks)
    }

    private fun togglePeriod(key: String) {
        val updated = HashSet(PreferenceManager.getCollapsedPeriods())
        if (!updated.remove(key)) {
            updated.add(key)
        }
        PreferenceManager.setCollapsedPeriods(updated)
        mCollapsedPeriods = updated
        retainVisibleSelectedIds()
    }

    private fun openPeriodReport(startDate: Date, endDate: Date) {
        val intent = Intent(activity, PeriodDetailActivity::class.java).apply {
            putExtra(PeriodDetailActivity.START_DATE, startDate)
            putExtra(PeriodDetailActivity.END_DATE, endDate)
        }
        startActivity(intent)
    }

    private fun handleTransactionClick(item: TransactionRowItem) {
        if (mSelectedTransactionIds.isNotEmpty()) {
            if (item.isSelectable) {
                toggleSelection(item.id)
            }
        } else {
            openDetail(HomeDetailTarget.Transaction(item.id))
        }
    }

    private fun handleTransactionLongClick(item: TransactionRowItem) {
        if (!item.isSelectable) {
            return
        }
        if (!mSelectedTransactionIds.contains(item.id)) {
            mSelectedTransactionIds = mSelectedTransactionIds + item.id
        }
    }

    private fun toggleSelection(id: Long) {
        mSelectedTransactionIds = if (mSelectedTransactionIds.contains(id)) {
            mSelectedTransactionIds - id
        } else {
            mSelectedTransactionIds + id
        }
    }

    private fun clearSelection() {
        if (mSelectedTransactionIds.isNotEmpty()) {
            mSelectedTransactionIds = emptySet()
        }
    }

    private fun selectAll() {
        val allVisible = HashSet<Long>()
        for (group in mTransactionGroups) {
            if (!mCollapsedPeriods.contains(group.header.key)) {
                for (tx in group.transactions) {
                    if (tx.isSelectable) {
                        allVisible.add(tx.id)
                    }
                }
            }
        }
        mSelectedTransactionIds = allVisible
    }

    private fun retainVisibleSelectedIds() {
        if (mSelectedTransactionIds.isEmpty()) {
            return
        }
        val visibleIds = HashSet<Long>()
        for (group in mTransactionGroups) {
            if (!mCollapsedPeriods.contains(group.header.key)) {
                for (tx in group.transactions) {
                    visibleIds.add(tx.id)
                }
            }
        }
        val filtered = mSelectedTransactionIds.intersect(visibleIds)
        if (filtered != mSelectedTransactionIds) {
            mSelectedTransactionIds = filtered
        }
    }

    private fun openDetail(target: HomeDetailTarget) {
        mDetailTarget = target
        mIsDetailOpenOnCompact = true
        mIsDetailLoading = true
        updateDrawerLockMode()
        LoaderManager.getInstance(this).restartLoader(LOADER_DETAIL, null, mDetailCallbacks)
    }

    private fun closeDetail() {
        mIsDetailOpenOnCompact = false
        mDetailTarget = HomeDetailTarget.None
        mTransactionDetail = null
        mTransferDetail = null
        mIsDetailLoading = false
        updateDrawerLockMode()
    }

    private fun openEditTransaction(id: Long) {
        if (id <= 0L || mDeletingTransactionId == id) {
            return
        }
        val intent = Intent(activity, NewEditTransactionActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.EDIT_ITEM)
            putExtra(NewEditItemActivity.ID, id)
        }
        startActivity(intent)
    }

    private fun openDuplicateTransaction(id: Long) {
        if (id <= 0L || mDeletingTransactionId == id) {
            return
        }
        val intent = Intent(activity, NewEditTransactionActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
            putExtra(NewEditTransactionActivity.DUPLICATE_ID, id)
        }
        startActivity(intent)
    }

    private fun openEditTransfer(id: Long) {
        if (id <= 0L || mDeletingTransferId == id) {
            return
        }
        val intent = Intent(activity, NewEditTransferActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.EDIT_ITEM)
            putExtra(NewEditItemActivity.ID, id)
        }
        startActivity(intent)
    }

    private fun deleteSingleTransaction(id: Long) {
        mDialogState = HomeDialogState.None
        if (id <= 0L) {
            return
        }
        val act = activity ?: return
        mDeletingTransactionId = id
        val resolver = act.applicationContext.contentResolver
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_TRANSACTIONS, id)
        sBackgroundExecutor.execute {
            var error: SQLiteDataException? = null
            try {
                resolver.delete(uri, null, null)
            } catch (e: SQLiteDataException) {
                error = e
            }
            sMainHandler.post {
                if (view == null) {
                    return@post
                }
                mDeletingTransactionId = null
                val exception = error
                if (exception != null) {
                    if (exception.errorCode == Contract.ErrorCode.TRANSACTION_USED_IN_TRANSFER) {
                        mDialogState = HomeDialogState.TransactionDialog(
                            TransactionDialogState.ErrorMessage(
                                R.string.title_error,
                                getString(R.string.message_error_delete_transaction_of_transfer)
                            )
                        )
                    }
                    return@post
                }
                val target = mDetailTarget
                if (target is HomeDetailTarget.Transaction && target.id == id) {
                    closeDetail()
                }
            }
        }
    }

    private fun deleteSingleTransfer(id: Long) {
        mDialogState = HomeDialogState.None
        if (id <= 0L) {
            return
        }
        val act = activity ?: return
        mDeletingTransferId = id
        val resolver = act.applicationContext.contentResolver
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_TRANSFERS, id)
        sBackgroundExecutor.execute {
            try {
                resolver.delete(uri, null, null)
            } finally {
                sMainHandler.post {
                    if (view == null) {
                        return@post
                    }
                    mDeletingTransferId = null
                    val target = mDetailTarget
                    if (target is HomeDetailTarget.Transfer && target.id == id) {
                        closeDetail()
                    }
                }
            }
        }
    }

    private fun deleteSelectedTransactions() {
        mDialogState = HomeDialogState.None
        val ids = mSelectedTransactionIds.toLongArray()
        if (ids.isEmpty()) {
            return
        }
        val act = activity ?: return
        val resolver = act.applicationContext.contentResolver
        clearSelection()
        sBackgroundExecutor.execute {
            val refused = TransactionSelectionMode.deleteTransactions(resolver, ids)
            sMainHandler.post {
                if (view == null) {
                    return@post
                }
                val target = mDetailTarget
                if (target is HomeDetailTarget.Transaction && ids.contains(target.id) && !refused.contains(target.id)) {
                    closeDetail()
                }
                if (refused.isNotEmpty()) {
                    mDialogState = HomeDialogState.TransactionDialog(
                        TransactionDialogState.ErrorMessage(
                            R.string.title_error,
                            getString(R.string.message_error_delete_transaction_of_transfer)
                        )
                    )
                }
            }
        }
    }

    private fun handleWalletPicked(wallet: Wallet) {
        mDialogState = HomeDialogState.None
        val ids = mSelectedTransactionIds.toLongArray()
        if (ids.isEmpty()) {
            return
        }
        val act = activity ?: return
        val iso = wallet.currency?.iso
        val res = act.resources
        val resolver = act.applicationContext.contentResolver
        sBackgroundExecutor.execute {
            val message = TransactionSelectionMode.buildMoveMessage(
                res,
                resolver,
                ids,
                wallet.id,
                wallet.name,
                iso
            )
            sMainHandler.post {
                if (view == null) {
                    return@post
                }
                if (!TransactionSelectionMode.isSameSelection(mSelectedTransactionIds.toLongArray(), ids)) {
                    showSelectionChangedToast()
                    return@post
                }
                mDialogState = HomeDialogState.TransactionDialog(
                    TransactionDialogState.ConfirmMove(wallet, message, ids)
                )
            }
        }
    }

    private fun executeConfirmedMove(confirm: TransactionDialogState.ConfirmMove) {
        mDialogState = HomeDialogState.None
        if (!TransactionSelectionMode.isSameSelection(mSelectedTransactionIds.toLongArray(), confirm.snapshotIds)) {
            showSelectionChangedToast()
            return
        }
        val act = activity ?: return
        clearSelection()
        val resolver = act.applicationContext.contentResolver
        val iso = confirm.wallet.currency?.iso
        sBackgroundExecutor.execute {
            val refused = TransactionSelectionMode.moveTransactions(
                resolver,
                confirm.snapshotIds,
                confirm.wallet.id,
                iso
            )
            val skipped = TransactionSelectionMode.SkippedRows(refused, 0)
            sMainHandler.post {
                if (view == null) {
                    return@post
                }
                val message = TransactionSelectionMode.buildSkippedMessage(resources, skipped)
                if (message != null) {
                    mDialogState = HomeDialogState.TransactionDialog(
                        TransactionDialogState.ErrorMessage(R.string.title_error, message)
                    )
                }
            }
        }
    }

    private fun launchCategoryPicker() {
        val intent = Intent(activity, CategoryPickerActivity::class.java).apply {
            putExtra(CategoryPickerActivity.SHOW_SUB_CATEGORIES, true)
            putExtra(CategoryPickerActivity.SHOW_SYSTEM_CATEGORIES, false)
        }
        mCategoryPickerLauncher.launch(intent)
    }

    private fun onCategoryPicked(category: Category) {
        val ids = mSelectedTransactionIds.toLongArray()
        if (ids.isEmpty()) {
            return
        }
        val act = activity ?: return
        val res = act.resources
        val resolver = act.applicationContext.contentResolver
        sBackgroundExecutor.execute {
            val message = TransactionSelectionMode.buildCategoryMessage(res, resolver, ids, category)
            sMainHandler.post {
                if (view == null) {
                    return@post
                }
                if (!TransactionSelectionMode.isSameSelection(mSelectedTransactionIds.toLongArray(), ids)) {
                    showSelectionChangedToast()
                    return@post
                }
                mDialogState = HomeDialogState.TransactionDialog(
                    TransactionDialogState.ConfirmCategory(
                        categoryName = category.name ?: "",
                        message = message,
                        onConfirm = { executeConfirmedCategoryChange(category, ids) }
                    )
                )
            }
        }
    }

    private fun executeConfirmedCategoryChange(category: Category, snapshotIds: LongArray) {
        mDialogState = HomeDialogState.None
        if (!TransactionSelectionMode.isSameSelection(mSelectedTransactionIds.toLongArray(), snapshotIds)) {
            showSelectionChangedToast()
            return
        }
        val act = activity ?: return
        clearSelection()
        val resolver = act.applicationContext.contentResolver
        sBackgroundExecutor.execute {
            val skipped = TransactionSelectionMode.changeCategory(resolver, snapshotIds, category)
            sMainHandler.post {
                if (view == null) {
                    return@post
                }
                val message = TransactionSelectionMode.buildSkippedMessage(resources, skipped)
                if (message != null) {
                    mDialogState = HomeDialogState.TransactionDialog(
                        TransactionDialogState.ErrorMessage(R.string.title_error, message)
                    )
                }
            }
        }
    }

    private fun showSelectionChangedToast() {
        context?.let {
            Toast.makeText(it, R.string.message_selection_changed_nothing_changed, Toast.LENGTH_SHORT).show()
        }
    }

    private fun resolveInitialWalletTitle(walletName: String?): String {
        val walletId = PreferenceManager.getCurrentWallet()
        return when {
            walletId == PreferenceManager.TOTAL_WALLET_ID -> getString(R.string.total_wallet_name)
            walletId == PreferenceManager.NO_CURRENT_WALLET -> getString(R.string.menu_transaction)
            !walletName.isNullOrBlank() -> walletName
            else -> getString(R.string.menu_transaction)
        }
    }

    private val mTransactionsCallbacks = object : LoaderManager.LoaderCallbacks<HomeTransactionsLoadResult> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<HomeTransactionsLoadResult> {
            return HomeTransactionsLoader(requireContext())
        }

        override fun onLoadFinished(
            loader: Loader<HomeTransactionsLoadResult>,
            data: HomeTransactionsLoadResult?
        ) {
            if (data != null) {
                mCurrentWalletId = PreferenceManager.getCurrentWallet()
                mWalletTitle = data.walletTitle
                mTransactionGroups = data.groups
                mTransactionsEmptyMessageRes = data.emptyMessageRes
            }
            mIsTransactionsInitialLoading = false
            mIsTransactionsRefreshing = false
            retainVisibleSelectedIds()
        }

        override fun onLoaderReset(loader: Loader<HomeTransactionsLoadResult>) = Unit
    }

    private val mTransfersCallbacks = object : LoaderManager.LoaderCallbacks<HomeTransfersLoadResult> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<HomeTransfersLoadResult> {
            return HomeTransfersLoader(requireContext())
        }

        override fun onLoadFinished(
            loader: Loader<HomeTransfersLoadResult>,
            data: HomeTransfersLoadResult?
        ) {
            if (data != null) {
                mTransferGroups = data.groups
                mTransfersEmptyMessageRes = data.emptyMessageRes
            }
            mIsTransfersInitialLoading = false
            mIsTransfersRefreshing = false
        }

        override fun onLoaderReset(loader: Loader<HomeTransfersLoadResult>) = Unit
    }

    private val mDetailCallbacks = object : LoaderManager.LoaderCallbacks<HomeDetailLoadResult> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<HomeDetailLoadResult> {
            return HomeDetailLoader(requireContext(), mDetailTarget)
        }

        override fun onLoadFinished(
            loader: Loader<HomeDetailLoadResult>,
            data: HomeDetailLoadResult?
        ) {
            mIsDetailLoading = false
            if (data == null || data.target != mDetailTarget) {
                return
            }
            when (data.target) {
                HomeDetailTarget.None -> Unit
                is HomeDetailTarget.Transaction -> {
                    if (data.transactionDetail == null) {
                        closeDetail()
                    } else {
                        mTransactionDetail = data.transactionDetail
                        mTransferDetail = null
                    }
                }
                is HomeDetailTarget.Transfer -> {
                    if (data.transferDetail == null) {
                        closeDetail()
                    } else {
                        mTransferDetail = data.transferDetail
                        mTransactionDetail = null
                    }
                }
            }
        }

        override fun onLoaderReset(loader: Loader<HomeDetailLoadResult>) {
            mTransactionDetail = null
            mTransferDetail = null
        }
    }

    private val mWalletsCallbacks = object : LoaderManager.LoaderCallbacks<HomeWalletLedgerResult> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<HomeWalletLedgerResult> {
            return WalletLedgerLoader(requireContext())
        }

        override fun onLoadFinished(loader: Loader<HomeWalletLedgerResult>, data: HomeWalletLedgerResult?) {
            mWallets = data?.wallets ?: emptyList()
            mTotalWalletMoney = data?.totalMoney
        }

        override fun onLoaderReset(loader: Loader<HomeWalletLedgerResult>) {
            mWallets = emptyList()
            mTotalWalletMoney = null
        }
    }

    private class HomeTransactionsLoader(context: Context) : ObservingAsyncLoader<HomeTransactionsLoadResult>(context) {

        override fun loadInBackground(): HomeTransactionsLoadResult {
            val resolver = context.contentResolver
            val currentWallet = PreferenceManager.getCurrentWallet()
            val walletTitle = TransactionComposeData.resolveWalletTitle(context, currentWallet)
            val baseWalletSelection = transactionWalletSelection(currentWallet)
            val selection = "$baseWalletSelection AND DATETIME(${Contract.Transaction.DATE}) <= DATETIME('now', 'localtime')"
            val sortOrder = "${Contract.Transaction.DATE} DESC"
            val groupType = PreferenceManager.getCurrentGroupType()

            var groups: List<TransactionPeriodGroup> = emptyList()
            resolver.query(DataContentProvider.CONTENT_TRANSACTIONS, null, selection, null, sortOrder)?.use { rawCursor ->
                if (rawCursor.count > 0) {
                    TransactionHeaderCursor(rawCursor, groupType, null, null).use { cursor ->
                        groups = TransactionComposeData.readGroupedTransactions(cursor, context)
                    }
                }
            }

            val emptyRes = if (groups.isEmpty()) {
                val future = resolver.query(
                    DataContentProvider.CONTENT_TRANSACTIONS,
                    arrayOf(Contract.Transaction.DATE),
                    baseWalletSelection,
                    null,
                    sortOrder
                )?.use { cursor -> isTransactionDatedAhead(cursor) } ?: false
                if (future) R.string.message_no_transaction_found_future else R.string.message_no_transaction_found
            } else {
                R.string.message_no_transaction_found
            }

            return HomeTransactionsLoadResult(
                walletTitle = walletTitle,
                groups = groups,
                emptyMessageRes = emptyRes
            )
        }
    }

    private class HomeTransfersLoader(context: Context) : ObservingAsyncLoader<HomeTransfersLoadResult>(context) {

        override fun loadInBackground(): HomeTransfersLoadResult {
            val resolver = context.contentResolver
            val currentWallet = PreferenceManager.getCurrentWallet()
            val baseWalletSelection = transferWalletSelection(currentWallet)
            val selection = "$baseWalletSelection AND DATETIME(${Contract.Transfer.DATE}) <= DATETIME('now', 'localtime')"
            val sortOrder = "${Contract.Transfer.DATE} DESC"
            val groupType = PreferenceManager.getCurrentGroupType()

            var groups: List<TransferPeriodGroup> = emptyList()
            resolver.query(DataContentProvider.CONTENT_TRANSFERS, null, selection, null, sortOrder)?.use { rawCursor ->
                if (rawCursor.count > 0) {
                    TransferHeaderCursor(rawCursor, groupType).use { cursor ->
                        groups = TransactionComposeData.readGroupedTransfers(cursor, context)
                    }
                }
            }

            val emptyRes = if (groups.isEmpty()) {
                val future = resolver.query(
                    DataContentProvider.CONTENT_TRANSFERS,
                    arrayOf(Contract.Transfer.DATE),
                    baseWalletSelection,
                    null,
                    sortOrder
                )?.use { cursor -> isTransferDatedAhead(cursor) } ?: false
                if (future) R.string.message_no_transfer_found_future else R.string.message_no_transfer_found
            } else {
                R.string.message_no_transfer_found
            }

            return HomeTransfersLoadResult(
                groups = groups,
                emptyMessageRes = emptyRes
            )
        }
    }

    private class HomeDetailLoader(
        context: Context,
        private val target: HomeDetailTarget
    ) : ObservingAsyncLoader<HomeDetailLoadResult>(context) {

        override fun loadInBackground(): HomeDetailLoadResult {
            return when (target) {
                HomeDetailTarget.None -> HomeDetailLoadResult(target, null, null)
                is HomeDetailTarget.Transaction -> HomeDetailLoadResult(
                    target = target,
                    transactionDetail = TransactionComposeData.loadTransactionDetail(context.contentResolver, target.id),
                    transferDetail = null
                )
                is HomeDetailTarget.Transfer -> HomeDetailLoadResult(
                    target = target,
                    transactionDetail = null,
                    transferDetail = TransactionComposeData.loadTransferDetail(context.contentResolver, target.id)
                )
            }
        }
    }

    private class WalletLedgerLoader(context: Context) : ObservingAsyncLoader<HomeWalletLedgerResult>(context) {

        override fun loadInBackground(): HomeWalletLedgerResult {
            return TransactionComposeData.loadWalletLedger(context.contentResolver)
        }
    }

    companion object {
        private const val SS_CURRENT_TAB = "TransactionMultiPanelViewPagerFragment::SavedState::CurrentTab"
        private const val SS_DETAIL_KIND = "TransactionMultiPanelViewPagerFragment::SavedState::DetailKind"
        private const val SS_DETAIL_ID = "TransactionMultiPanelViewPagerFragment::SavedState::DetailId"
        private const val SS_DETAIL_OPEN_COMPACT = "TransactionMultiPanelViewPagerFragment::SavedState::DetailOpenCompact"
        private const val SS_SELECTED_IDS = "TransactionMultiPanelViewPagerFragment::SavedState::SelectedIds"

        private const val DETAIL_KIND_NONE = 0
        private const val DETAIL_KIND_TRANSACTION = 1
        private const val DETAIL_KIND_TRANSFER = 2

        private const val LOADER_TRANSACTIONS = 201
        private const val LOADER_TRANSFERS = 202
        private const val LOADER_DETAIL = 203
        private const val LOADER_WALLETS = 204

        private val sBackgroundExecutor: Executor = Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "HomeTransactionsWorker")
        }
        private val sMainHandler = Handler(Looper.getMainLooper())

        private fun transactionWalletSelection(currentWallet: Long): String {
            return if (currentWallet == PreferenceManager.TOTAL_WALLET_ID) {
                "${Contract.Transaction.WALLET_COUNT_IN_TOTAL} = 1"
            } else {
                "${Contract.Transaction.WALLET_ID} = $currentWallet"
            }
        }

        private fun transferWalletSelection(currentWallet: Long): String {
            return if (currentWallet == PreferenceManager.TOTAL_WALLET_ID) {
                "(${Contract.Transfer.TRANSACTION_FROM_WALLET_COUNT_IN_TOTAL} = 1 OR " +
                    "${Contract.Transfer.TRANSACTION_TO_WALLET_COUNT_IN_TOTAL} = 1)"
            } else {
                "(${Contract.Transfer.TRANSACTION_FROM_WALLET_ID} = $currentWallet OR " +
                    "${Contract.Transfer.TRANSACTION_TO_WALLET_ID} = $currentWallet)"
            }
        }

        private fun isTransactionDatedAhead(cursor: Cursor): Boolean {
            if (!cursor.moveToFirst()) {
                return false
            }
            val date = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transaction.DATE))
            return date != null && date > DateUtils.getSQLDateTimeString(Date())
        }

        private fun isTransferDatedAhead(cursor: Cursor): Boolean {
            if (!cursor.moveToFirst()) {
                return false
            }
            val date = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.DATE))
            return date != null && date > DateUtils.getSQLDateTimeString(Date())
        }
    }
}
