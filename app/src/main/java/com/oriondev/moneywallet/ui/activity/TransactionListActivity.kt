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

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.database.ContentObserver
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.loader.app.LoaderManager
import androidx.loader.content.AsyncTaskLoader
import androidx.loader.content.Loader
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Attachment
import com.oriondev.moneywallet.model.Category
import com.oriondev.moneywallet.model.CurrencyUnit
import com.oriondev.moneywallet.model.Group
import com.oriondev.moneywallet.model.Money
import com.oriondev.moneywallet.model.Wallet
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.database.SQLiteDataException
import com.oriondev.moneywallet.storage.preference.CurrentWalletController
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.storage.wrapper.TransactionHeaderCursor
import com.oriondev.moneywallet.ui.activity.base.BaseActivity
import com.oriondev.moneywallet.ui.fragment.base.TransactionSelectionMode
import com.oriondev.moneywallet.ui.screen.TransactionDetailUi
import com.oriondev.moneywallet.ui.screen.TransactionDialogState
import com.oriondev.moneywallet.ui.screen.TransactionListScreen
import com.oriondev.moneywallet.ui.screen.TransactionListUiState
import com.oriondev.moneywallet.ui.screen.TransactionPeriodGroup
import com.oriondev.moneywallet.ui.screen.TransactionPeriodHeaderItem
import com.oriondev.moneywallet.ui.screen.TransactionRowItem
import com.oriondev.moneywallet.ui.screen.TransactionSplitLineUi
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.CurrencyManager
import com.oriondev.moneywallet.utils.DateFormatter
import com.oriondev.moneywallet.utils.DateUtils
import com.oriondev.moneywallet.utils.IconLoader
import com.oriondev.moneywallet.utils.Utils
import java.util.Date
import java.util.concurrent.Executor
import java.util.concurrent.Executors

/**
 * Created by andrea on 04/04/18.
 */
class TransactionListActivity : BaseActivity(), CurrentWalletController {

    enum class FilterType {
        CATEGORY,
        DEBT,
        BUDGET,
        SAVING,
        EVENT,
        PLACE,
        PERSON
    }

    private data class FilterConfig(
        val type: FilterType?,
        val itemId: Long,
        val startDate: Date?,
        val endDate: Date?
    )

    private data class TransactionListLoadResult(
        val walletTitle: String,
        val groups: List<TransactionPeriodGroup>,
        @StringRes val emptyMessageRes: Int
    )

    private var mFilterConfig = FilterConfig(null, 0L, null, null)
    private var mCurrentWalletObserver: BroadcastReceiver? = null
    private var mLastGroupType: Group = PreferenceManager.getCurrentGroupType()

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mTitle by mutableStateOf("")
    private var mFilterLabel by mutableStateOf<String?>(null)
    private var mGroups by mutableStateOf<List<TransactionPeriodGroup>>(emptyList())
    private var mCollapsedPeriods by mutableStateOf<Set<String>>(emptySet())
    private var mIsInitialLoading by mutableStateOf(true)
    private var mIsRefreshing by mutableStateOf(false)
    private var mEmptyMessageRes by mutableStateOf(R.string.message_no_transaction_found)
    private var mSelectedIds by mutableStateOf<Set<Long>>(emptySet())
    private var mActiveTransactionId by mutableLongStateOf(0L)
    private var mIsDetailOpenOnCompact by mutableStateOf(false)
    private var mDetailState by mutableStateOf<TransactionDetailUi?>(null)
    private var mIsDetailLoading by mutableStateOf(false)
    private var mWallets by mutableStateOf<List<Wallet>>(emptyList())
    private var mDialogState by mutableStateOf<TransactionDialogState>(TransactionDialogState.None)
    private var mDeletingSingleId: Long? = null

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mFilterConfig = parseFilterConfig(intent)
        mTitle = resolveInitialWalletTitle(null)
        mFilterLabel = buildDateFilterLabel(mFilterConfig.startDate, mFilterConfig.endDate)
        mCollapsedPeriods = PreferenceManager.getCollapsedPeriods()

        if (savedInstanceState != null) {
            mActiveTransactionId = savedInstanceState.getLong(SS_ACTIVE_TRANSACTION_ID, 0L)
            mIsDetailOpenOnCompact = savedInstanceState.getBoolean(SS_DETAIL_OPEN_COMPACT, false)
            val savedSelection = savedInstanceState.getLongArray(SS_SELECTED_IDS)
            if (savedSelection != null) {
                mSelectedIds = savedSelection.toSet()
            }
        }

        mCurrentWalletObserver = PreferenceManager.registerCurrentWalletObserver(this, this)

        val loaderManager = LoaderManager.getInstance(this)
        loaderManager.initLoader(LOADER_TRANSACTIONS, null, mTransactionsCallbacks)
        loaderManager.initLoader(LOADER_WALLETS, null, mWalletsCallbacks)
        if (mActiveTransactionId > 0L) {
            mIsDetailLoading = true
            loaderManager.initLoader(LOADER_DETAIL, null, mDetailCallbacks)
        }

        setContent {
            CashLedgerTheme(theme = mTheme) {
                val uiState = TransactionListUiState(
                    title = mTitle,
                    filterLabel = mFilterLabel,
                    groups = mGroups,
                    collapsedPeriods = mCollapsedPeriods,
                    isInitialLoading = mIsInitialLoading,
                    isRefreshing = mIsRefreshing,
                    emptyMessageRes = mEmptyMessageRes,
                    selectedIds = mSelectedIds,
                    activeTransactionId = mActiveTransactionId,
                    isDetailOpenOnCompact = mIsDetailOpenOnCompact,
                    detailState = mDetailState,
                    isDetailLoading = mIsDetailLoading,
                    wallets = mWallets
                )
                TransactionListScreen(
                    uiState = uiState,
                    dialogState = mDialogState,
                    theme = mTheme,
                    onBackClick = { finish() },
                    onRefresh = { refreshTransactions() },
                    onTogglePeriod = { key -> togglePeriod(key) },
                    onTransactionClick = { item -> handleTransactionClick(item) },
                    onTransactionLongClick = { item -> handleTransactionLongClick(item) },
                    onClearSelection = { clearSelection() },
                    onSelectAll = { selectAll() },
                    onRequestDeleteSelected = {
                        if (mSelectedIds.isNotEmpty()) {
                            mDialogState = TransactionDialogState.ConfirmDeleteSelected(mSelectedIds.size)
                        }
                    },
                    onConfirmDeleteSelected = { deleteSelectedTransactions() },
                    onRequestMoveSelected = {
                        mDialogState = TransactionDialogState.WalletPicker
                    },
                    onWalletPicked = { wallet -> handleWalletPicked(wallet) },
                    onConfirmMove = { confirm -> executeConfirmedMove(confirm) },
                    onNewWalletClick = {
                        mDialogState = TransactionDialogState.None
                        startActivity(Intent(this, NewEditWalletActivity::class.java))
                    },
                    onRequestChangeCategorySelected = { launchCategoryPicker() },
                    onRequestDeleteSingle = { id ->
                        if (mDeletingSingleId != id) {
                            mDialogState = TransactionDialogState.ConfirmDeleteSingle(id)
                        }
                    },
                    onConfirmDeleteSingle = { id -> deleteSingleTransaction(id) },
                    onEditTransaction = { id -> openEditTransaction(id) },
                    onDuplicateTransaction = { id -> openDuplicateTransaction(id) },
                    onCloseDetail = { closeDetail() },
                    onAttachmentClick = { attachment -> Attachment.openAttachment(this, attachment) },
                    onDismissDialog = { mDialogState = TransactionDialogState.None }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val storedCollapsed = PreferenceManager.getCollapsedPeriods()
        if (storedCollapsed != mCollapsedPeriods) {
            mCollapsedPeriods = storedCollapsed
            retainVisibleSelectedIds()
        }
        val groupType = PreferenceManager.getCurrentGroupType()
        if (groupType != mLastGroupType) {
            mLastGroupType = groupType
            refreshTransactions()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(SS_ACTIVE_TRANSACTION_ID, mActiveTransactionId)
        outState.putBoolean(SS_DETAIL_OPEN_COMPACT, mIsDetailOpenOnCompact)
        outState.putLongArray(SS_SELECTED_IDS, mSelectedIds.toLongArray())
    }

    override fun onDestroy() {
        mCurrentWalletObserver?.let { PreferenceManager.unregisterCurrentWalletObserver(this, it) }
        mCurrentWalletObserver = null
        super.onDestroy()
    }

    override fun onThemeSetup(theme: ITheme) {
        mTheme = theme
        super.onThemeSetup(theme)
    }

    override fun getColorBehindStatusBar(theme: ITheme): Int {
        return buildM3ColorScheme(this, theme).surface.toArgb()
    }

    override fun getColorBehindNavigationBar(theme: ITheme): Int {
        return buildM3ColorScheme(this, theme).surface.toArgb()
    }

    override fun onCurrentWalletChanged(walletId: Long) {
        onCurrentWalletChanged(walletId, null)
    }

    override fun onCurrentWalletChanged(walletId: Long, walletName: String?) {
        clearSelection()
        mTitle = resolveInitialWalletTitle(walletName)
        mIsInitialLoading = true
        LoaderManager.getInstance(this).restartLoader(LOADER_TRANSACTIONS, null, mTransactionsCallbacks)
    }

    private fun refreshTransactions() {
        mIsRefreshing = true
        LoaderManager.getInstance(this).restartLoader(LOADER_TRANSACTIONS, null, mTransactionsCallbacks)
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

    private fun handleTransactionClick(item: TransactionRowItem) {
        if (mSelectedIds.isNotEmpty()) {
            if (item.isSelectable) {
                toggleSelection(item.id)
            }
        } else {
            openDetail(item.id)
        }
    }

    private fun handleTransactionLongClick(item: TransactionRowItem) {
        if (!item.isSelectable) {
            return
        }
        if (!mSelectedIds.contains(item.id)) {
            mSelectedIds = mSelectedIds + item.id
        }
    }

    private fun toggleSelection(id: Long) {
        mSelectedIds = if (mSelectedIds.contains(id)) {
            mSelectedIds - id
        } else {
            mSelectedIds + id
        }
    }

    private fun clearSelection() {
        if (mSelectedIds.isNotEmpty()) {
            mSelectedIds = emptySet()
        }
    }

    private fun selectAll() {
        val allVisible = HashSet<Long>()
        for (group in mGroups) {
            if (!mCollapsedPeriods.contains(group.header.key)) {
                for (tx in group.transactions) {
                    if (tx.isSelectable) {
                        allVisible.add(tx.id)
                    }
                }
            }
        }
        mSelectedIds = allVisible
    }

    private fun retainVisibleSelectedIds() {
        if (mSelectedIds.isEmpty()) {
            return
        }
        val visibleIds = HashSet<Long>()
        for (group in mGroups) {
            if (!mCollapsedPeriods.contains(group.header.key)) {
                for (tx in group.transactions) {
                    visibleIds.add(tx.id)
                }
            }
        }
        val filtered = mSelectedIds.intersect(visibleIds)
        if (filtered != mSelectedIds) {
            mSelectedIds = filtered
        }
    }

    private fun openDetail(transactionId: Long) {
        mActiveTransactionId = transactionId
        mIsDetailOpenOnCompact = true
        mIsDetailLoading = true
        LoaderManager.getInstance(this).restartLoader(LOADER_DETAIL, null, mDetailCallbacks)
    }

    private fun closeDetail() {
        mIsDetailOpenOnCompact = false
        mActiveTransactionId = 0L
        mDetailState = null
        mIsDetailLoading = false
    }

    private fun openEditTransaction(id: Long) {
        if (id <= 0L || mDeletingSingleId == id) {
            return
        }
        val intent = Intent(this, NewEditTransactionActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.EDIT_ITEM)
            putExtra(NewEditItemActivity.ID, id)
        }
        startActivity(intent)
    }

    private fun openDuplicateTransaction(id: Long) {
        if (id <= 0L || mDeletingSingleId == id) {
            return
        }
        val intent = Intent(this, NewEditTransactionActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
            putExtra(NewEditTransactionActivity.DUPLICATE_ID, id)
        }
        startActivity(intent)
    }

    private fun deleteSingleTransaction(id: Long) {
        mDialogState = TransactionDialogState.None
        if (id <= 0L) {
            return
        }
        mDeletingSingleId = id
        val resolver = applicationContext.contentResolver
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_TRANSACTIONS, id)
        sBackgroundExecutor.execute {
            var error: SQLiteDataException? = null
            try {
                resolver.delete(uri, null, null)
            } catch (e: SQLiteDataException) {
                error = e
            }
            sMainHandler.post {
                if (isFinishing || isDestroyed) {
                    return@post
                }
                mDeletingSingleId = null
                val exception = error
                if (exception != null) {
                    if (exception.errorCode == Contract.ErrorCode.TRANSACTION_USED_IN_TRANSFER) {
                        mDialogState = TransactionDialogState.ErrorMessage(
                            R.string.title_error,
                            getString(R.string.message_error_delete_transaction_of_transfer)
                        )
                    }
                    return@post
                }
                if (mActiveTransactionId == id) {
                    closeDetail()
                }
            }
        }
    }

    private fun deleteSelectedTransactions() {
        mDialogState = TransactionDialogState.None
        val ids = mSelectedIds.toLongArray()
        if (ids.isEmpty()) {
            return
        }
        val resolver = applicationContext.contentResolver
        clearSelection()
        sBackgroundExecutor.execute {
            val refused = TransactionSelectionMode.deleteTransactions(resolver, ids)
            sMainHandler.post {
                if (isFinishing || isDestroyed) {
                    return@post
                }
                val activeId = mActiveTransactionId
                if (activeId > 0L && ids.contains(activeId) && !refused.contains(activeId)) {
                    closeDetail()
                }
                if (refused.isNotEmpty()) {
                    mDialogState = TransactionDialogState.ErrorMessage(
                        R.string.title_error,
                        getString(R.string.message_error_delete_transaction_of_transfer)
                    )
                }
            }
        }
    }

    private fun handleWalletPicked(wallet: Wallet) {
        mDialogState = TransactionDialogState.None
        val ids = mSelectedIds.toLongArray()
        if (ids.isEmpty()) {
            return
        }
        val iso = wallet.currency?.iso
        val resources = resources
        val resolver = applicationContext.contentResolver
        sBackgroundExecutor.execute {
            val message = TransactionSelectionMode.buildMoveMessage(
                resources,
                resolver,
                ids,
                wallet.id,
                wallet.name,
                iso
            )
            sMainHandler.post {
                if (isFinishing || isDestroyed) {
                    return@post
                }
                if (!TransactionSelectionMode.isSameSelection(mSelectedIds.toLongArray(), ids)) {
                    showSelectionChangedToast()
                    return@post
                }
                mDialogState = TransactionDialogState.ConfirmMove(wallet, message, ids)
            }
        }
    }

    private fun executeConfirmedMove(confirm: TransactionDialogState.ConfirmMove) {
        mDialogState = TransactionDialogState.None
        val currentIds = mSelectedIds.toLongArray()
        if (!TransactionSelectionMode.isSameSelection(currentIds, confirm.snapshotIds)) {
            showSelectionChangedToast()
            return
        }
        clearSelection()
        val resolver = applicationContext.contentResolver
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
                if (isFinishing || isDestroyed) {
                    return@post
                }
                val message = TransactionSelectionMode.buildSkippedMessage(resources, skipped)
                if (message != null) {
                    mDialogState = TransactionDialogState.ErrorMessage(R.string.title_error, message)
                }
            }
        }
    }

    private fun launchCategoryPicker() {
        val intent = Intent(this, CategoryPickerActivity::class.java).apply {
            putExtra(CategoryPickerActivity.SHOW_SUB_CATEGORIES, true)
            putExtra(CategoryPickerActivity.SHOW_SYSTEM_CATEGORIES, false)
        }
        mCategoryPickerLauncher.launch(intent)
    }

    private fun onCategoryPicked(category: Category) {
        val ids = mSelectedIds.toLongArray()
        if (ids.isEmpty()) {
            return
        }
        val resources = resources
        val resolver = applicationContext.contentResolver
        sBackgroundExecutor.execute {
            val message = TransactionSelectionMode.buildCategoryMessage(resources, resolver, ids, category)
            sMainHandler.post {
                if (isFinishing || isDestroyed) {
                    return@post
                }
                if (!TransactionSelectionMode.isSameSelection(mSelectedIds.toLongArray(), ids)) {
                    showSelectionChangedToast()
                    return@post
                }
                mDialogState = TransactionDialogState.ConfirmCategory(
                    categoryName = category.name ?: "",
                    message = message,
                    onConfirm = { executeConfirmedCategoryChange(category, ids) }
                )
            }
        }
    }

    private fun executeConfirmedCategoryChange(category: Category, snapshotIds: LongArray) {
        mDialogState = TransactionDialogState.None
        if (!TransactionSelectionMode.isSameSelection(mSelectedIds.toLongArray(), snapshotIds)) {
            showSelectionChangedToast()
            return
        }
        clearSelection()
        val resolver = applicationContext.contentResolver
        sBackgroundExecutor.execute {
            val skipped = TransactionSelectionMode.changeCategory(resolver, snapshotIds, category)
            sMainHandler.post {
                if (isFinishing || isDestroyed) {
                    return@post
                }
                val message = TransactionSelectionMode.buildSkippedMessage(resources, skipped)
                if (message != null) {
                    mDialogState = TransactionDialogState.ErrorMessage(R.string.title_error, message)
                }
            }
        }
    }

    private fun showSelectionChangedToast() {
        Toast.makeText(this, R.string.message_selection_changed_nothing_changed, Toast.LENGTH_SHORT).show()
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

    private fun buildDateFilterLabel(startDate: Date?, endDate: Date?): String? {
        return when {
            startDate != null && endDate != null -> DateFormatter.getDateRange(this, startDate, endDate)
            startDate != null -> DateFormatter.getFormattedDate(startDate)
            endDate != null -> DateFormatter.getFormattedDate(endDate)
            else -> null
        }
    }

    private val mTransactionsCallbacks = object : LoaderManager.LoaderCallbacks<TransactionListLoadResult> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<TransactionListLoadResult> {
            return TransactionListLoader(this@TransactionListActivity, mFilterConfig)
        }

        override fun onLoadFinished(
            loader: Loader<TransactionListLoadResult>,
            data: TransactionListLoadResult?
        ) {
            if (data != null) {
                mTitle = data.walletTitle
                mGroups = data.groups
                mEmptyMessageRes = data.emptyMessageRes
            }
            mIsInitialLoading = false
            mIsRefreshing = false
            retainVisibleSelectedIds()
        }

        override fun onLoaderReset(loader: Loader<TransactionListLoadResult>) {
            // immutable data kept until replacement load finishes
        }
    }

    private val mDetailCallbacks = object : LoaderManager.LoaderCallbacks<TransactionDetailUi?> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<TransactionDetailUi?> {
            return TransactionDetailLoader(this@TransactionListActivity, mActiveTransactionId)
        }

        override fun onLoadFinished(loader: Loader<TransactionDetailUi?>, data: TransactionDetailUi?) {
            mIsDetailLoading = false
            if (mActiveTransactionId > 0L) {
                if (data == null) {
                    closeDetail()
                } else {
                    mDetailState = data
                }
            }
        }

        override fun onLoaderReset(loader: Loader<TransactionDetailUi?>) {
            mDetailState = null
        }
    }

    private val mWalletsCallbacks = object : LoaderManager.LoaderCallbacks<List<Wallet>> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<List<Wallet>> {
            return ActiveWalletsLoader(this@TransactionListActivity)
        }

        override fun onLoadFinished(loader: Loader<List<Wallet>>, data: List<Wallet>?) {
            mWallets = data ?: emptyList()
        }

        override fun onLoaderReset(loader: Loader<List<Wallet>>) {
            mWallets = emptyList()
        }
    }

    private abstract class ObservingAsyncLoader<T>(context: Context) : AsyncTaskLoader<T>(context) {

        private var mCachedResult: T? = null
        private var mObserverRegistered = false
        private val mObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                onContentChanged()
            }
        }

        override fun onStartLoading() {
            val cached = mCachedResult
            if (cached != null) {
                deliverResult(cached)
            }
            if (!mObserverRegistered) {
                context.contentResolver.registerContentObserver(
                    DataContentProvider.CONTENT_ALL,
                    true,
                    mObserver
                )
                mObserverRegistered = true
            }
            if (takeContentChanged() || mCachedResult == null) {
                forceLoad()
            }
        }

        override fun deliverResult(data: T?) {
            mCachedResult = data
            if (isStarted) {
                super.deliverResult(data)
            }
        }

        override fun onStopLoading() {
            cancelLoad()
        }

        override fun onReset() {
            super.onReset()
            onStopLoading()
            mCachedResult = null
            if (mObserverRegistered) {
                context.contentResolver.unregisterContentObserver(mObserver)
                mObserverRegistered = false
            }
        }
    }

    private class TransactionListLoader(
        context: Context,
        private val filter: FilterConfig
    ) : ObservingAsyncLoader<TransactionListLoadResult>(context) {

        override fun loadInBackground(): TransactionListLoadResult {
            val resolver = context.contentResolver
            val currentWallet = PreferenceManager.getCurrentWallet()
            val walletTitle = resolveWalletTitle(currentWallet)
            val uri = buildItemTransactionsUri(filter)

            val selection: String
            val selectionArgs: Array<String>?
            if (currentWallet == PreferenceManager.TOTAL_WALLET_ID) {
                selection = "${Contract.Transaction.WALLET_COUNT_IN_TOTAL} = 1 AND " +
                    "DATETIME(${Contract.Transaction.DATE}) <= DATETIME('now', 'localtime')"
                selectionArgs = null
            } else {
                selection = "${Contract.Transaction.WALLET_ID} = ? AND " +
                    "DATETIME(${Contract.Transaction.DATE}) <= DATETIME('now', 'localtime')"
                selectionArgs = arrayOf(currentWallet.toString())
            }
            val dateRange = buildDateRangeSelection(filter.startDate, filter.endDate)
            val fullSelection = if (dateRange != null) "$selection AND $dateRange" else selection
            val sortOrder = "${Contract.Transaction.DATE} DESC"
            val groupType = PreferenceManager.getCurrentGroupType()

            val groups = ArrayList<TransactionPeriodGroup>()
            resolver.query(uri, null, fullSelection, selectionArgs, sortOrder)?.use { rawCursor ->
                if (rawCursor.count > 0) {
                    val headerCursor = TransactionHeaderCursor(
                        rawCursor,
                        groupType,
                        filter.startDate,
                        filter.endDate
                    )
                    headerCursor.use { cursor ->
                        readGroupedTransactions(cursor, groups)
                    }
                }
            }

            val emptyRes = if (groups.isEmpty()) {
                queryHiddenTransactionsDescription(uri, dateRange, currentWallet)
            } else {
                R.string.message_no_transaction_found
            }

            return TransactionListLoadResult(
                walletTitle = walletTitle,
                groups = groups,
                emptyMessageRes = emptyRes
            )
        }

        private fun resolveWalletTitle(walletId: Long): String {
            return when (walletId) {
                PreferenceManager.TOTAL_WALLET_ID -> context.getString(R.string.total_wallet_name)
                PreferenceManager.NO_CURRENT_WALLET -> context.getString(R.string.menu_transaction)
                else -> {
                    val walletUri = ContentUris.withAppendedId(DataContentProvider.CONTENT_WALLETS, walletId)
                    context.contentResolver.query(
                        walletUri,
                        arrayOf(Contract.Wallet.NAME),
                        null,
                        null,
                        null
                    )?.use { cursor ->
                        Utils.readWalletName(cursor)
                    } ?: context.getString(R.string.menu_transaction)
                }
            }
        }

        private fun readGroupedTransactions(
            cursor: TransactionHeaderCursor,
            outGroups: MutableList<TransactionPeriodGroup>
        ) {
            val idxType = cursor.getColumnIndexOrThrow(TransactionHeaderCursor.COLUMN_ITEM_TYPE)
            val idxStart = cursor.getColumnIndexOrThrow(TransactionHeaderCursor.COLUMN_HEADER_START_DATE)
            val idxEnd = cursor.getColumnIndexOrThrow(TransactionHeaderCursor.COLUMN_HEADER_END_DATE)
            val idxMoney = cursor.getColumnIndexOrThrow(TransactionHeaderCursor.COLUMN_HEADER_MONEY)
            val idxIncome = cursor.getColumnIndexOrThrow(TransactionHeaderCursor.COLUMN_HEADER_INCOME)
            val idxExpense = cursor.getColumnIndexOrThrow(TransactionHeaderCursor.COLUMN_HEADER_EXPENSE)
            val idxGroupType = cursor.getColumnIndexOrThrow(TransactionHeaderCursor.COLUMN_HEADER_GROUP_TYPE)

            val idxTxId = cursor.getColumnIndexOrThrow(Contract.Transaction.ID)
            val idxTxType = cursor.getColumnIndexOrThrow(Contract.Transaction.TYPE)
            val idxTxDirection = cursor.getColumnIndexOrThrow(Contract.Transaction.DIRECTION)
            val idxCatName = cursor.getColumnIndexOrThrow(Contract.Transaction.CATEGORY_NAME)
            val idxCatIcon = cursor.getColumnIndexOrThrow(Contract.Transaction.CATEGORY_ICON)
            val idxTxDesc = cursor.getColumnIndexOrThrow(Contract.Transaction.DESCRIPTION)
            val idxTxDate = cursor.getColumnIndexOrThrow(Contract.Transaction.DATE)
            val idxTxMoney = cursor.getColumnIndexOrThrow(Contract.Transaction.MONEY)
            val idxCurrency = cursor.getColumnIndexOrThrow(Contract.Transaction.WALLET_CURRENCY)
            val idxSplit = cursor.getColumnIndex(Contract.Transaction.SPLIT_CATEGORIES)

            var currentHeader: TransactionPeriodHeaderItem? = null
            var currentItems = ArrayList<TransactionRowItem>()

            for (pos in 0 until cursor.count) {
                cursor.moveToPosition(pos)
                if (cursor.getInt(idxType) == TransactionHeaderCursor.TYPE_HEADER) {
                    val prevHeader = currentHeader
                    if (prevHeader != null) {
                        outGroups.add(TransactionPeriodGroup(prevHeader, currentItems))
                    }
                    val startString = cursor.getString(idxStart) ?: ""
                    val endString = cursor.getString(idxEnd) ?: ""
                    val groupType = cursor.getInt(idxGroupType)
                    currentHeader = TransactionPeriodHeaderItem(
                        key = "$groupType:$startString",
                        startDate = if (startString.isNotEmpty()) DateUtils.getDateFromSQLDateTimeString(startString) else Date(),
                        endDate = if (endString.isNotEmpty()) DateUtils.getDateFromSQLDateTimeString(endString) else Date(),
                        netMoney = Money.parse(cursor.getString(idxMoney)),
                        incomeMoney = Money.parse(cursor.getString(idxIncome)),
                        expenseMoney = Money.parse(cursor.getString(idxExpense))
                    )
                    currentItems = ArrayList()
                } else {
                    val dateStr = cursor.getString(idxTxDate)
                    val date = if (dateStr != null) DateUtils.getDateFromSQLDateTimeString(dateStr) else null
                    val currencyIso = cursor.getString(idxCurrency)
                    val row = TransactionRowItem(
                        id = cursor.getLong(idxTxId),
                        type = cursor.getInt(idxTxType),
                        direction = cursor.getInt(idxTxDirection),
                        categoryName = cursor.getString(idxCatName) ?: "",
                        categoryIcon = IconLoader.parse(cursor.getString(idxCatIcon)),
                        description = cursor.getString(idxTxDesc) ?: "",
                        date = date,
                        currency = if (currencyIso != null) CurrencyManager.getCurrency(currencyIso) else null,
                        money = cursor.getLong(idxTxMoney),
                        splitCategories = if (idxSplit != -1) cursor.getInt(idxSplit) else 0
                    )
                    currentItems.add(row)
                }
            }
            val lastHeader = currentHeader
            if (lastHeader != null) {
                outGroups.add(TransactionPeriodGroup(lastHeader, currentItems))
            }
        }

        @StringRes
        private fun queryHiddenTransactionsDescription(
            uri: Uri,
            dateRange: String?,
            currentWallet: Long
        ): Int {
            var otherWallets = false
            var future = false
            val now = DateUtils.getSQLDateTimeString(Date())
            context.contentResolver.query(uri, HIDDEN_PROJECTION, dateRange, null, null)?.use { cursor ->
                val idxWalletId = cursor.getColumnIndexOrThrow(Contract.Transaction.WALLET_ID)
                val idxCountInTotal = cursor.getColumnIndexOrThrow(Contract.Transaction.WALLET_COUNT_IN_TOTAL)
                val idxDate = cursor.getColumnIndexOrThrow(Contract.Transaction.DATE)
                var i = 0
                while (i < cursor.count && !(otherWallets && future)) {
                    cursor.moveToPosition(i)
                    val inSelectedWallet = if (currentWallet == PreferenceManager.TOTAL_WALLET_ID) {
                        cursor.getInt(idxCountInTotal) == 1
                    } else {
                        cursor.getLong(idxWalletId) == currentWallet
                    }
                    if (!inSelectedWallet) {
                        otherWallets = true
                    } else {
                        val date = cursor.getString(idxDate)
                        future = future or (date != null && date > now)
                    }
                    i++
                }
            }
            return when {
                otherWallets && future -> R.string.message_no_transaction_found_other_wallets_and_future
                otherWallets -> R.string.message_no_transaction_found_other_wallets
                future -> R.string.message_no_transaction_found_future
                else -> R.string.message_no_transaction_found
            }
        }
    }

    private class TransactionDetailLoader(
        context: Context,
        private val transactionId: Long
    ) : ObservingAsyncLoader<TransactionDetailUi?>(context) {

        override fun loadInBackground(): TransactionDetailUi? {
            if (transactionId <= 0L) {
                return null
            }
            val resolver = context.contentResolver
            val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_TRANSACTIONS, transactionId)

            var type = NewEditTransactionActivity.TYPE_STANDARD
            var direction = Contract.Direction.EXPENSE
            var currency: CurrencyUnit? = null
            var money = 0L
            var description: String? = null
            var categoryName: String? = null
            var categoryIcon: com.oriondev.moneywallet.model.Icon? = null
            var date: Date? = null
            var walletName: String? = null
            var eventName: String? = null
            var placeName: String? = null
            var note: String? = null
            var confirmed = false
            var countInTotal = false
            var splitCounted = false
            var found = false

            resolver.query(uri, arrayOf("*"), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    found = true
                    val iso = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transaction.WALLET_CURRENCY))
                    currency = if (iso != null) CurrencyManager.getCurrency(iso) else null
                    type = cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Transaction.TYPE))
                    direction = cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Transaction.DIRECTION))
                    money = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Transaction.MONEY))
                    description = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transaction.DESCRIPTION))
                    categoryName = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transaction.CATEGORY_NAME))
                    val iconIndex = cursor.getColumnIndex(Contract.Transaction.CATEGORY_ICON)
                    categoryIcon = if (iconIndex != -1) IconLoader.parse(cursor.getString(iconIndex)) else null
                    val splitIndex = cursor.getColumnIndex(Contract.Transaction.SPLIT_CATEGORIES)
                    splitCounted = splitIndex != -1 && cursor.getInt(splitIndex) > 0
                    val dateStr = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transaction.DATE))
                    date = if (dateStr != null) DateUtils.getDateFromSQLDateTimeString(dateStr) else null
                    walletName = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transaction.WALLET_NAME))
                    eventName = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transaction.EVENT_NAME))
                    placeName = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transaction.PLACE_NAME))
                    note = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transaction.NOTE))
                    confirmed = cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Transaction.CONFIRMED)) == 1
                    countInTotal = cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Transaction.COUNT_IN_TOTAL)) == 1
                }
            }

            if (!found) {
                return null
            }

            val peopleBuilder = StringBuilder()
            resolver.query(Uri.withAppendedPath(uri, "people"), arrayOf("*"), null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndexOrThrow(Contract.Person.NAME)
                var index = 0
                while (cursor.moveToPosition(index)) {
                    if (index > 0) {
                        peopleBuilder.append(", ")
                    }
                    peopleBuilder.append(cursor.getString(nameIndex))
                    index++
                }
            }
            val peopleNames = if (peopleBuilder.isNotEmpty()) peopleBuilder.toString() else null

            val attachments = ArrayList<Attachment>()
            val attachmentProjection = arrayOf(
                Contract.Attachment.ID,
                Contract.Attachment.FILE,
                Contract.Attachment.NAME,
                Contract.Attachment.TYPE,
                Contract.Attachment.SIZE
            )
            resolver.query(Uri.withAppendedPath(uri, "attachments"), attachmentProjection, null, null, null)?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(Contract.Attachment.ID)
                val fileIdx = cursor.getColumnIndexOrThrow(Contract.Attachment.FILE)
                val nameIdx = cursor.getColumnIndexOrThrow(Contract.Attachment.NAME)
                val typeIdx = cursor.getColumnIndexOrThrow(Contract.Attachment.TYPE)
                val sizeIdx = cursor.getColumnIndexOrThrow(Contract.Attachment.SIZE)
                while (cursor.moveToNext()) {
                    attachments.add(
                        Attachment(
                            cursor.getLong(idIdx),
                            cursor.getString(fileIdx),
                            cursor.getString(nameIdx),
                            cursor.getString(typeIdx),
                            cursor.getLong(sizeIdx)
                        )
                    )
                }
            }

            val splitLines = ArrayList<TransactionSplitLineUi>()
            val splitProjection = arrayOf(
                Contract.TransactionSplit.CATEGORY_NAME,
                Contract.TransactionSplit.MONEY,
                Contract.TransactionSplit.NOTE
            )
            resolver.query(Uri.withAppendedPath(uri, "splits"), splitProjection, null, null, null)?.use { cursor ->
                val catIdx = cursor.getColumnIndexOrThrow(Contract.TransactionSplit.CATEGORY_NAME)
                val moneyIdx = cursor.getColumnIndexOrThrow(Contract.TransactionSplit.MONEY)
                val noteIdx = cursor.getColumnIndexOrThrow(Contract.TransactionSplit.NOTE)
                while (cursor.moveToNext()) {
                    splitLines.add(
                        TransactionSplitLineUi(
                            category = cursor.getString(catIdx),
                            money = cursor.getLong(moneyIdx),
                            note = cursor.getString(noteIdx)
                        )
                    )
                }
            }

            return TransactionDetailUi(
                id = transactionId,
                type = type,
                direction = direction,
                currency = currency,
                money = money,
                description = description,
                categoryName = categoryName,
                categoryIcon = categoryIcon,
                date = date,
                walletName = walletName,
                eventName = eventName,
                peopleNames = peopleNames,
                placeName = placeName,
                note = note,
                confirmed = confirmed,
                countInTotal = countInTotal,
                splitLines = splitLines,
                splitCounted = splitCounted,
                attachments = attachments
            )
        }
    }

    private class ActiveWalletsLoader(context: Context) : ObservingAsyncLoader<List<Wallet>>(context) {

        override fun loadInBackground(): List<Wallet> {
            val wallets = ArrayList<Wallet>()
            val projection = arrayOf(
                Contract.Wallet.ID,
                Contract.Wallet.NAME,
                Contract.Wallet.ICON,
                Contract.Wallet.CURRENCY,
                Contract.Wallet.COUNT_IN_TOTAL,
                Contract.Wallet.START_MONEY,
                Contract.Wallet.TOTAL_MONEY
            )
            val selection = "${Contract.Wallet.ARCHIVED} = 0"
            val sortOrder = "${Contract.Wallet.INDEX} ASC, ${Contract.Wallet.NAME} ASC"
            context.contentResolver.query(
                DataContentProvider.CONTENT_WALLETS,
                projection,
                selection,
                null,
                sortOrder
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(Contract.Wallet.ID)
                val nameIdx = cursor.getColumnIndexOrThrow(Contract.Wallet.NAME)
                val iconIdx = cursor.getColumnIndexOrThrow(Contract.Wallet.ICON)
                val currencyIdx = cursor.getColumnIndexOrThrow(Contract.Wallet.CURRENCY)
                val startMoneyIdx = cursor.getColumnIndexOrThrow(Contract.Wallet.START_MONEY)
                val totalMoneyIdx = cursor.getColumnIndexOrThrow(Contract.Wallet.TOTAL_MONEY)
                while (cursor.moveToNext()) {
                    val iso = cursor.getString(currencyIdx)
                    wallets.add(
                        Wallet(
                            cursor.getLong(idIdx),
                            cursor.getString(nameIdx),
                            IconLoader.parse(cursor.getString(iconIdx)),
                            if (iso != null) CurrencyManager.getCurrency(iso) else null,
                            cursor.getLong(startMoneyIdx),
                            cursor.getLong(totalMoneyIdx)
                        )
                    )
                }
            }
            return wallets
        }
    }

    companion object {
        const val START_DATE = "TransactionListActivity::Arguments::StartDate"
        const val END_DATE = "TransactionListActivity::Arguments::EndDate"

        const val CATEGORY_ID = "TransactionListActivity::Arguments::CategoryId"
        const val DEBT_ID = "TransactionListActivity::Arguments::DebtId"
        const val BUDGET_ID = "TransactionListActivity::Arguments::BudgetId"
        const val SAVING_ID = "TransactionListActivity::Arguments::SavingId"
        const val EVENT_ID = "TransactionListActivity::Arguments::EventId"
        const val PLACE_ID = "TransactionListActivity::Arguments::PlaceId"
        const val PERSON_ID = "TransactionListActivity::Arguments::PersonId"

        private const val SS_ACTIVE_TRANSACTION_ID = "TransactionListActivity::SavedState::ActiveId"
        private const val SS_DETAIL_OPEN_COMPACT = "TransactionListActivity::SavedState::DetailOpenCompact"
        private const val SS_SELECTED_IDS = "TransactionListActivity::SavedState::SelectedIds"

        private const val LOADER_TRANSACTIONS = 101
        private const val LOADER_DETAIL = 102
        private const val LOADER_WALLETS = 103

        private val HIDDEN_PROJECTION = arrayOf(
            Contract.Transaction.WALLET_ID,
            Contract.Transaction.WALLET_COUNT_IN_TOTAL,
            Contract.Transaction.DATE
        )

        private val sBackgroundExecutor: Executor = Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "TransactionListWorker")
        }
        private val sMainHandler = Handler(Looper.getMainLooper())

        private fun parseFilterConfig(intent: Intent?): FilterConfig {
            if (intent == null) {
                return FilterConfig(null, 0L, null, null)
            }
            var type: FilterType? = null
            var itemId = 0L
            when {
                intent.hasExtra(CATEGORY_ID) -> {
                    type = FilterType.CATEGORY
                    itemId = intent.getLongExtra(CATEGORY_ID, 0L)
                }
                intent.hasExtra(DEBT_ID) -> {
                    type = FilterType.DEBT
                    itemId = intent.getLongExtra(DEBT_ID, 0L)
                }
                intent.hasExtra(BUDGET_ID) -> {
                    type = FilterType.BUDGET
                    itemId = intent.getLongExtra(BUDGET_ID, 0L)
                }
                intent.hasExtra(SAVING_ID) -> {
                    type = FilterType.SAVING
                    itemId = intent.getLongExtra(SAVING_ID, 0L)
                }
                intent.hasExtra(EVENT_ID) -> {
                    type = FilterType.EVENT
                    itemId = intent.getLongExtra(EVENT_ID, 0L)
                }
                intent.hasExtra(PLACE_ID) -> {
                    type = FilterType.PLACE
                    itemId = intent.getLongExtra(PLACE_ID, 0L)
                }
                intent.hasExtra(PERSON_ID) -> {
                    type = FilterType.PERSON
                    itemId = intent.getLongExtra(PERSON_ID, 0L)
                }
            }
            @Suppress("DEPRECATION")
            val startDate = intent.getSerializableExtra(START_DATE) as? Date
            @Suppress("DEPRECATION")
            val endDate = intent.getSerializableExtra(END_DATE) as? Date
            return FilterConfig(type, itemId, startDate, endDate)
        }

        private fun buildItemTransactionsUri(filter: FilterConfig): Uri {
            val baseUri = DataContentProvider.CONTENT_TRANSACTIONS
            val type = filter.type ?: return baseUri
            val itemId = filter.itemId
            val uri = when (type) {
                FilterType.CATEGORY -> ContentUris.withAppendedId(DataContentProvider.CONTENT_CATEGORIES, itemId)
                FilterType.DEBT -> ContentUris.withAppendedId(DataContentProvider.CONTENT_DEBTS, itemId)
                FilterType.BUDGET -> ContentUris.withAppendedId(DataContentProvider.CONTENT_BUDGETS, itemId)
                FilterType.SAVING -> ContentUris.withAppendedId(DataContentProvider.CONTENT_SAVINGS, itemId)
                FilterType.EVENT -> ContentUris.withAppendedId(DataContentProvider.CONTENT_EVENTS, itemId)
                FilterType.PLACE -> ContentUris.withAppendedId(DataContentProvider.CONTENT_PLACES, itemId)
                FilterType.PERSON -> ContentUris.withAppendedId(DataContentProvider.CONTENT_PEOPLE, itemId)
            }
            return Uri.withAppendedPath(uri, "transactions")
        }

        private fun buildDateRangeSelection(startDate: Date?, endDate: Date?): String? {
            val builder = StringBuilder()
            if (startDate != null) {
                builder.append("DATETIME(").append(Contract.Transaction.DATE).append(") >= DATETIME('")
                    .append(DateUtils.getSQLDateTimeString(startDate)).append("')")
            }
            if (endDate != null) {
                if (builder.isNotEmpty()) {
                    builder.append(" AND ")
                }
                builder.append("DATETIME(").append(Contract.Transaction.DATE).append(") <= DATETIME('")
                    .append(DateUtils.getSQLDateTimeString(endDate)).append("')")
            }
            return if (builder.isNotEmpty()) builder.toString() else null
        }
    }
}
