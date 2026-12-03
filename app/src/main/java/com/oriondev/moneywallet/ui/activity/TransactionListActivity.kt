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
import androidx.loader.content.Loader
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Attachment
import com.oriondev.moneywallet.model.Category
import com.oriondev.moneywallet.model.Group
import com.oriondev.moneywallet.model.Wallet
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.database.SQLiteDataException
import com.oriondev.moneywallet.storage.preference.CurrentWalletController
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.storage.wrapper.TransactionHeaderCursor
import com.oriondev.moneywallet.ui.activity.base.BaseActivity
import com.oriondev.moneywallet.ui.fragment.base.TransactionSelectionMode
import com.oriondev.moneywallet.ui.screen.ObservingAsyncLoader
import com.oriondev.moneywallet.ui.screen.TransactionComposeData
import com.oriondev.moneywallet.ui.screen.TransactionDetailUi
import com.oriondev.moneywallet.ui.screen.TransactionDialogState
import com.oriondev.moneywallet.ui.screen.TransactionListScreen
import com.oriondev.moneywallet.ui.screen.TransactionListUiState
import com.oriondev.moneywallet.ui.screen.TransactionPeriodGroup
import com.oriondev.moneywallet.ui.screen.TransactionRowItem
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.DateFormatter
import com.oriondev.moneywallet.utils.DateUtils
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
    private var mLastFormattingSignature: String = TransactionComposeData.currentFormattingSignature()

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
        val formattingSig = TransactionComposeData.currentFormattingSignature()
        if (groupType != mLastGroupType || formattingSig != mLastFormattingSignature) {
            mLastGroupType = groupType
            mLastFormattingSignature = formattingSig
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
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }

    override fun getColorBehindNavigationBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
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

    private class TransactionListLoader(
        context: Context,
        private val filter: FilterConfig
    ) : ObservingAsyncLoader<TransactionListLoadResult>(context) {

        override fun loadInBackground(): TransactionListLoadResult {
            val resolver = context.contentResolver
            val currentWallet = PreferenceManager.getCurrentWallet()
            val walletTitle = TransactionComposeData.resolveWalletTitle(context, currentWallet)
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

            var groups: List<TransactionPeriodGroup> = emptyList()
            resolver.query(uri, null, fullSelection, selectionArgs, sortOrder)?.use { rawCursor ->
                if (rawCursor.count > 0) {
                    val headerCursor = TransactionHeaderCursor(
                        rawCursor,
                        groupType,
                        filter.startDate,
                        filter.endDate
                    )
                    headerCursor.use { cursor ->
                        groups = TransactionComposeData.readGroupedTransactions(cursor, context)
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
            return TransactionComposeData.loadTransactionDetail(context.contentResolver, transactionId)
        }
    }

    private class ActiveWalletsLoader(context: Context) : ObservingAsyncLoader<List<Wallet>>(context) {

        override fun loadInBackground(): List<Wallet> {
            return TransactionComposeData.loadActiveWallets(context.contentResolver)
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
