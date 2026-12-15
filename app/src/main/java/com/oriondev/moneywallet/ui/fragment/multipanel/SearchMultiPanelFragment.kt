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

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import androidx.loader.app.LoaderManager
import androidx.loader.content.Loader
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Attachment
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.database.SQLiteDataException
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity
import com.oriondev.moneywallet.ui.activity.NewEditTransactionActivity
import com.oriondev.moneywallet.ui.screen.FlatTransactionBrowseScreen
import com.oriondev.moneywallet.ui.screen.ObservingAsyncLoader
import com.oriondev.moneywallet.ui.screen.TransactionComposeData
import com.oriondev.moneywallet.ui.screen.TransactionDetailUi
import com.oriondev.moneywallet.ui.screen.TransactionDialogState
import com.oriondev.moneywallet.ui.screen.TransactionRowItem
import com.oriondev.moneywallet.ui.screen.rememberFinancialAppearanceConfig
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import java.util.concurrent.Executor
import java.util.concurrent.Executors

/**
 * M3 Expressive Compose transaction search screen with pill search bar, field filter chips,
 * segmented results, and two-pane detail panel.
 */
class SearchMultiPanelFragment :
    Fragment(),
    LoaderManager.LoaderCallbacks<List<TransactionRowItem>>,
    ThemeEngine.ThemeObserver {

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    private var mQuery by mutableStateOf("")
    private var mSearchFlags by mutableStateOf(List(7) { true })

    private var mRows by mutableStateOf<List<TransactionRowItem>>(emptyList())
    private var mIsLoading by mutableStateOf(true)

    private var mActiveTransactionId by mutableLongStateOf(0L)
    private var mIsDetailOpenOnCompact by mutableStateOf(false)
    private var mDetailState by mutableStateOf<TransactionDetailUi?>(null)
    private var mIsDetailLoading by mutableStateOf(false)
    private var mDialogState by mutableStateOf<TransactionDialogState>(TransactionDialogState.None)
    private var mDeletingSingleId: Long? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        ThemeEngine.registerObserver(this)
    }

    override fun onDetach() {
        ThemeEngine.unregisterObserver(this)
        super.onDetach()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) {
            val flags = savedInstanceState.getBooleanArray(SS_SEARCH_FLAGS)
            if (flags != null && flags.size == 7) {
                mSearchFlags = flags.toList()
            }
            mQuery = savedInstanceState.getString(SS_QUERY, "")
            mActiveTransactionId = savedInstanceState.getLong(SS_ACTIVE_TX_ID, 0L)
            mIsDetailOpenOnCompact = savedInstanceState.getBoolean(SS_DETAIL_OPEN, false)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val fragmentContext = requireContext()
        return ComposeView(fragmentContext).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                CashLedgerTheme(theme = mTheme) {
                    val appearance = rememberFinancialAppearanceConfig(
                        theme = mTheme,
                        themeVersion = mThemeVersion
                    )
                    val colorScheme = MaterialTheme.colorScheme
                    val fieldSurface = segmentedListItemColor(colorScheme, mTheme.isDark)
                    val filterLabels = listOf(
                        stringResource(id = R.string.hint_description),
                        stringResource(id = R.string.hint_category),
                        stringResource(id = R.string.hint_date),
                        stringResource(id = R.string.hint_money),
                        stringResource(id = R.string.hint_note),
                        stringResource(id = R.string.hint_event),
                        stringResource(id = R.string.hint_place)
                    )

                    FlatTransactionBrowseScreen(
                        title = stringResource(id = R.string.title_activity_search_transaction),
                        isDark = mTheme.isDark,
                        appearance = appearance,
                        rows = mRows,
                        isLoading = mIsLoading,
                        emptyMessageRes = R.string.message_no_transaction_found,
                        activeTransactionId = mActiveTransactionId,
                        isDetailOpenOnCompact = mIsDetailOpenOnCompact,
                        detailState = mDetailState,
                        isDetailLoading = mIsDetailLoading,
                        dialogState = mDialogState,
                        onNavigateBack = { activity?.finish() },
                        onCloseDetail = { closeDetail() },
                        onTransactionClick = { txId -> openDetail(txId) },
                        onEditTransaction = { txId -> openEditTransaction(txId) },
                        onDuplicateTransaction = { txId -> openDuplicateTransaction(txId) },
                        onRequestDeleteSingle = { txId ->
                            mDialogState = TransactionDialogState.ConfirmDeleteSingle(txId)
                        },
                        onConfirmDeleteSingle = { txId -> deleteSingleTransaction(txId) },
                        onAttachmentClick = { attachment ->
                            Attachment.openAttachment(requireContext(), attachment)
                        },
                        onDismissDialog = { mDialogState = TransactionDialogState.None },
                        topAccessory = {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = mQuery,
                                    onValueChange = { next ->
                                        mQuery = next
                                        restartSearchLoader()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    placeholder = {
                                        Text(
                                            text = stringResource(id = R.string.hint_search_something),
                                            maxLines = 1
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_search_black_24dp),
                                            contentDescription = null
                                        )
                                    },
                                    trailingIcon = {
                                        if (mQuery.isNotEmpty()) {
                                            IconButton(
                                                onClick = {
                                                    mQuery = ""
                                                    restartSearchLoader()
                                                }
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.ic_clear_black_24dp),
                                                    contentDescription = stringResource(id = android.R.string.cancel)
                                                )
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(28.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = fieldSurface,
                                        unfocusedContainerColor = fieldSurface,
                                        unfocusedBorderColor = colorScheme.outlineVariant.copy(alpha = 0.6f)
                                    )
                                )
                                LazyRow(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    itemsIndexed(filterLabels) { index, label ->
                                        val selected = mSearchFlags.getOrElse(index) { true }
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                val updated = mSearchFlags.toMutableList()
                                                updated[index] = !selected
                                                mSearchFlags = updated
                                                restartSearchLoader()
                                            },
                                            label = { Text(text = label) }
                                        )
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        LoaderManager.getInstance(this).initLoader(SEARCH_LOADER_ID, null, this)
        if (mActiveTransactionId > 0L) {
            mIsDetailLoading = true
            LoaderManager.getInstance(this).initLoader(DETAIL_LOADER_ID, null, detailCallbacks)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBooleanArray(SS_SEARCH_FLAGS, mSearchFlags.toBooleanArray())
        outState.putString(SS_QUERY, mQuery)
        outState.putLong(SS_ACTIVE_TX_ID, mActiveTransactionId)
        outState.putBoolean(SS_DETAIL_OPEN, mIsDetailOpenOnCompact)
    }

    override fun onThemeChanged(theme: ITheme) {
        mTheme = theme
        mThemeVersion += 1
    }

    override fun onCreateLoader(id: Int, args: Bundle?): Loader<List<TransactionRowItem>> {
        return SearchTransactionsLoader(requireContext(), mQuery, mSearchFlags.toBooleanArray())
    }

    override fun onLoadFinished(loader: Loader<List<TransactionRowItem>>, data: List<TransactionRowItem>?) {
        mRows = data ?: emptyList()
        mIsLoading = false
    }

    override fun onLoaderReset(loader: Loader<List<TransactionRowItem>>) {
        mRows = emptyList()
    }

    private val detailCallbacks = object : LoaderManager.LoaderCallbacks<TransactionDetailUi?> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<TransactionDetailUi?> {
            return TransactionDetailLoader(requireContext(), mActiveTransactionId)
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

    private fun restartSearchLoader() {
        if (!isAdded) {
            return
        }
        mIsLoading = true
        LoaderManager.getInstance(this).restartLoader(SEARCH_LOADER_ID, null, this)
    }

    private fun openDetail(transactionId: Long) {
        mActiveTransactionId = transactionId
        mIsDetailOpenOnCompact = true
        mIsDetailLoading = true
        LoaderManager.getInstance(this).restartLoader(DETAIL_LOADER_ID, null, detailCallbacks)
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
        val intent = Intent(requireContext(), NewEditTransactionActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.EDIT_ITEM)
            putExtra(NewEditItemActivity.ID, id)
        }
        startActivity(intent)
    }

    private fun openDuplicateTransaction(id: Long) {
        if (id <= 0L || mDeletingSingleId == id) {
            return
        }
        val intent = Intent(requireContext(), NewEditTransactionActivity::class.java).apply {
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
        val resolver = requireContext().applicationContext.contentResolver
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_TRANSACTIONS, id)
        sBackgroundExecutor.execute {
            var error: SQLiteDataException? = null
            try {
                resolver.delete(uri, null, null)
            } catch (e: SQLiteDataException) {
                error = e
            }
            sMainHandler.post {
                if (!isAdded) {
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

    private class SearchTransactionsLoader(
        context: Context,
        private val query: String,
        private val flags: BooleanArray
    ) : ObservingAsyncLoader<List<TransactionRowItem>>(context) {

        override fun loadInBackground(): List<TransactionRowItem> {
            val selectionBuilder = StringBuilder()
            val columns = arrayOf(
                Contract.Transaction.DESCRIPTION,
                Contract.Transaction.CATEGORY_NAME,
                Contract.Transaction.DATE,
                Contract.Transaction.MONEY,
                Contract.Transaction.NOTE,
                Contract.Transaction.EVENT_NAME,
                Contract.Transaction.PLACE_NAME
            )
            val arguments = ArrayList<String>()
            for (i in columns.indices) {
                if (flags.getOrElse(i) { false }) {
                    if (selectionBuilder.isNotEmpty()) {
                        selectionBuilder.append(" OR ")
                    }
                    selectionBuilder.append(columns[i]).append(" LIKE '%'||?||'%'")
                    arguments.add(query)
                }
            }
            val selection = if (selectionBuilder.isNotEmpty()) selectionBuilder.toString() else null
            val selectionArgs = if (arguments.isNotEmpty()) arguments.toTypedArray() else null
            val sortOrder = "${Contract.Transaction.DATE} DESC"
            return context.contentResolver.query(
                DataContentProvider.CONTENT_TRANSACTIONS,
                null,
                selection,
                selectionArgs,
                sortOrder
            )?.use { cursor ->
                TransactionComposeData.readFlatTransactions(cursor)
            } ?: emptyList()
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

    companion object {
        private const val SS_SEARCH_FLAGS = "SearchMultiPanelFragment::SavedState::SearchFlags"
        private const val SS_QUERY = "SearchMultiPanelFragment::SavedState::Query"
        private const val SS_ACTIVE_TX_ID = "SearchMultiPanelFragment::SavedState::ActiveTxId"
        private const val SS_DETAIL_OPEN = "SearchMultiPanelFragment::SavedState::DetailOpen"

        private const val SEARCH_LOADER_ID = 4901
        private const val DETAIL_LOADER_ID = 4902

        private val sBackgroundExecutor: Executor = Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "SearchTxWorker")
        }
        private val sMainHandler = Handler(Looper.getMainLooper())
    }
}
