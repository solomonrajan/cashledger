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
import android.database.Cursor
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.Fragment
import androidx.loader.app.LoaderManager
import androidx.loader.content.Loader
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Attachment
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.database.SQLiteDataException
import com.oriondev.moneywallet.storage.preference.CurrentWalletController
import com.oriondev.moneywallet.storage.preference.PreferenceManager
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
import com.oriondev.moneywallet.ui.view.calendar.MonthView
import com.oriondev.moneywallet.ui.view.calendar.OnDateSelectedListener
import com.oriondev.moneywallet.ui.view.calendar.TimelineView
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.DateFormatter
import com.oriondev.moneywallet.utils.DateUtils
import java.util.Calendar
import java.util.Collections
import java.util.concurrent.Executor
import java.util.concurrent.Executors

/**
 * M3 Expressive Compose Calendar screen showing a scrollable monthly/daily timeline strip above
 * segmented transaction rows and a responsive two-pane detail panel.
 */
class CalendarMultiPanelFragment :
    Fragment(),
    MonthView.OnMonthSelectedListener,
    OnDateSelectedListener,
    TimelineView.OnMonthScrolledListener,
    LoaderManager.LoaderCallbacks<List<TransactionRowItem>>,
    CurrentWalletController,
    ThemeEngine.ThemeObserver {

    private var currentWalletObserver: BroadcastReceiver? = null
    private var observerContext: Context? = null

    private var monthView: MonthView? = null
    private var timelineView: TimelineView? = null

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    private var mSelectedYear by mutableIntStateOf(0)
    private var mSelectedMonth by mutableIntStateOf(0)
    private var mSelectedDay by mutableIntStateOf(1)

    private var mRows by mutableStateOf<List<TransactionRowItem>>(emptyList())
    private var mIsLoading by mutableStateOf(true)
    private var mMarkedDays by mutableStateOf<Set<Int>>(emptySet())
    private var mWalletTitle by mutableStateOf("")

    private var mActiveTransactionId by mutableLongStateOf(0L)
    private var mIsDetailOpenOnCompact by mutableStateOf(false)
    private var mDetailState by mutableStateOf<TransactionDetailUi?>(null)
    private var mIsDetailLoading by mutableStateOf(false)
    private var mDialogState by mutableStateOf<TransactionDialogState>(TransactionDialogState.None)
    private var mDeletingSingleId: Long? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        observerContext = context.applicationContext
        currentWalletObserver = PreferenceManager.registerCurrentWalletObserver(context, this)
        ThemeEngine.registerObserver(this)
    }

    override fun onDetach() {
        currentWalletObserver?.let { receiver ->
            observerContext?.let { ctx ->
                PreferenceManager.unregisterCurrentWalletObserver(ctx, receiver)
            }
        }
        currentWalletObserver = null
        observerContext = null
        ThemeEngine.unregisterObserver(this)
        super.onDetach()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val calendar = Calendar.getInstance()
        if (savedInstanceState != null && savedInstanceState.containsKey(STATE_SELECTED_YEAR)) {
            mSelectedYear = savedInstanceState.getInt(STATE_SELECTED_YEAR)
            mSelectedMonth = savedInstanceState.getInt(STATE_SELECTED_MONTH)
            mSelectedDay = savedInstanceState.getInt(STATE_SELECTED_DAY)
        } else {
            mSelectedYear = calendar.get(Calendar.YEAR)
            mSelectedMonth = calendar.get(Calendar.MONTH)
            mSelectedDay = calendar.get(Calendar.DAY_OF_MONTH)
        }
        if (savedInstanceState != null) {
            mActiveTransactionId = savedInstanceState.getLong(STATE_ACTIVE_TX_ID, 0L)
            mIsDetailOpenOnCompact = savedInstanceState.getBoolean(STATE_DETAIL_OPEN, false)
        }
        mWalletTitle = context?.let {
            TransactionComposeData.resolveWalletTitle(it, PreferenceManager.getCurrentWallet())
        }.orEmpty()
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
                    val itemSurface = segmentedListItemColor(colorScheme, mTheme.isDark)
                    val formattedSelectedDate = DateFormatter.getFormattedDate(
                        DateUtils.getDate(mSelectedYear, mSelectedMonth, mSelectedDay)
                    )
                    val subtitle = if (mWalletTitle.isNotBlank()) {
                        "$mWalletTitle • $formattedSelectedDate"
                    } else {
                        formattedSelectedDate
                    }

                    FlatTransactionBrowseScreen(
                        title = stringResource(id = R.string.title_activity_calendar),
                        subtitle = subtitle,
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
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .padding(bottom = 8.dp),
                                shape = RoundedCornerShape(24.dp),
                                color = itemSurface
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                ) {
                                    AndroidView(
                                        factory = { ctx ->
                                            MonthView(ctx).apply {
                                                monthView = this
                                                setFirstDate(1900, Calendar.JANUARY)
                                                setOnMonthSelectedListener(this@CalendarMultiPanelFragment)
                                            }
                                        },
                                        update = { mv ->
                                            mv.setDefaultColor(colorScheme.onSurfaceVariant.toArgb())
                                            mv.setColorBeforeSelection(colorScheme.onSurfaceVariant.toArgb())
                                            mv.setColorSelected(colorScheme.primary.toArgb())
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                    )
                                    HorizontalDivider(
                                        color = colorScheme.outlineVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                    AndroidView(
                                        factory = { ctx ->
                                            TimelineView(ctx).apply {
                                                timelineView = this
                                                setFirstDate(1900, Calendar.JANUARY, 1)
                                                setLastDate(2100, Calendar.DECEMBER, 31)
                                                bindTimelineStrip(this, mSelectedYear, mSelectedMonth, mSelectedDay)
                                            }
                                        },
                                        update = { tv ->
                                            tv.setDayLabelColor(colorScheme.onSurfaceVariant.toArgb())
                                            tv.setDateLabelColor(colorScheme.onSurface.toArgb())
                                            tv.setDateLabelSelectedColor(colorScheme.primary.toArgb())
                                            tv.setMarkedDays(mMarkedDays)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(72.dp)
                                    )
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
        LoaderManager.getInstance(this).initLoader(MARKED_DAYS_LOADER_ID, null, markedDaysCallbacks)
        if (mActiveTransactionId > 0L) {
            mIsDetailLoading = true
            LoaderManager.getInstance(this).initLoader(DETAIL_LOADER_ID, null, detailCallbacks)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        val tv = timelineView
        if (tv != null) {
            outState.putInt(STATE_SELECTED_YEAR, tv.getSelectedYear())
            outState.putInt(STATE_SELECTED_MONTH, tv.getSelectedMonth())
            outState.putInt(STATE_SELECTED_DAY, tv.getSelectedDay())
        } else {
            outState.putInt(STATE_SELECTED_YEAR, mSelectedYear)
            outState.putInt(STATE_SELECTED_MONTH, mSelectedMonth)
            outState.putInt(STATE_SELECTED_DAY, mSelectedDay)
        }
        outState.putLong(STATE_ACTIVE_TX_ID, mActiveTransactionId)
        outState.putBoolean(STATE_DETAIL_OPEN, mIsDetailOpenOnCompact)
    }

    override fun onThemeChanged(theme: ITheme) {
        mTheme = theme
        mThemeVersion += 1
    }

    private fun bindTimelineStrip(tv: TimelineView, year: Int, month: Int, day: Int) {
        tv.setSelectedDate(year, month, day)
        tv.setOnDateSelectedListener(this)
        tv.setOnMonthScrolledListener(this)
        onDateSelected(year, month, day, tv.getSelectedPosition())
    }

    override fun onMonthSelected(year: Int, month: Int, index: Int) {
        timelineView?.setSelectedDate(year, month, 1)
    }

    override fun onDateSelected(year: Int, month: Int, day: Int, index: Int) {
        monthView?.setSelectedMonth(year, month, false, true)
        mSelectedYear = year
        mSelectedMonth = month
        mSelectedDay = day
        mIsLoading = true
        loadTransactions(year, month, day)
    }

    override fun onMonthScrolled(year: Int, month: Int) {
        val mv = monthView ?: return
        if (year == mv.getSelectedYear() && month == mv.getSelectedMonth()) {
            return
        }
        mv.setSelectedMonth(year, month, false, true)
    }

    override fun onCurrentWalletChanged(walletId: Long) {
        val tv = timelineView ?: return
        mWalletTitle = context?.let { TransactionComposeData.resolveWalletTitle(it, walletId) }.orEmpty()
        mIsLoading = true
        loadTransactions(tv.getSelectedYear(), tv.getSelectedMonth(), tv.getSelectedDay())
        loadMarkedDays()
    }

    override fun onCreateLoader(id: Int, args: Bundle?): Loader<List<TransactionRowItem>> {
        val year = args?.getInt(ARG_SELECTED_YEAR) ?: mSelectedYear
        val month = args?.getInt(ARG_SELECTED_MONTH) ?: mSelectedMonth
        val day = args?.getInt(ARG_SELECTED_DAY) ?: mSelectedDay
        return DayTransactionsLoader(requireContext(), year, month, day)
    }

    override fun onLoadFinished(loader: Loader<List<TransactionRowItem>>, data: List<TransactionRowItem>?) {
        mRows = data ?: emptyList()
        mIsLoading = false
    }

    override fun onLoaderReset(loader: Loader<List<TransactionRowItem>>) {
        mRows = emptyList()
    }

    private val markedDaysCallbacks = object : LoaderManager.LoaderCallbacks<Set<Int>> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<Set<Int>> {
            return MarkedDaysLoader(requireContext())
        }

        override fun onLoadFinished(loader: Loader<Set<Int>>, data: Set<Int>?) {
            val marked = data ?: Collections.emptySet()
            mMarkedDays = marked
            timelineView?.setMarkedDays(marked)
        }

        override fun onLoaderReset(loader: Loader<Set<Int>>) {
            mMarkedDays = Collections.emptySet()
            timelineView?.setMarkedDays(Collections.emptySet())
        }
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

    private fun loadTransactions(year: Int, month: Int, day: Int) {
        if (!isAdded) {
            return
        }
        val arguments = Bundle().apply {
            putInt(ARG_SELECTED_YEAR, year)
            putInt(ARG_SELECTED_MONTH, month)
            putInt(ARG_SELECTED_DAY, day)
        }
        LoaderManager.getInstance(this).restartLoader(DEFAULT_LOADER_ID, arguments, this)
    }

    private fun loadMarkedDays() {
        if (!isAdded) {
            return
        }
        LoaderManager.getInstance(this).restartLoader(MARKED_DAYS_LOADER_ID, null, markedDaysCallbacks)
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
        val mainHandler = Handler(Looper.getMainLooper())
        sBackgroundExecutor.execute {
            var error: SQLiteDataException? = null
            try {
                resolver.delete(uri, null, null)
            } catch (e: SQLiteDataException) {
                error = e
            }
            mainHandler.post {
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

    private class DayTransactionsLoader(
        context: Context,
        private val year: Int,
        private val month: Int,
        private val day: Int
    ) : ObservingAsyncLoader<List<TransactionRowItem>>(context) {

        override fun loadInBackground(): List<TransactionRowItem> {
            val date = DateUtils.getDate(year, month, day)
            val selection = "${walletSelection()} AND DATE(${Contract.Transaction.DATE}) == DATE('${DateUtils.getSQLDateString(date)}')"
            val sortOrder = "${Contract.Transaction.DATE} DESC"
            return context.contentResolver.query(
                DataContentProvider.CONTENT_TRANSACTIONS,
                null,
                selection,
                null,
                sortOrder
            )?.use { cursor ->
                TransactionComposeData.readFlatTransactions(cursor)
            } ?: emptyList()
        }
    }

    private class MarkedDaysLoader(
        context: Context
    ) : ObservingAsyncLoader<Set<Int>>(context) {

        override fun loadInBackground(): Set<Int> {
            return context.contentResolver.query(
                DataContentProvider.CONTENT_TRANSACTIONS,
                MARKED_DAYS_PROJECTION,
                walletSelection(),
                null,
                null
            )?.use { cursor ->
                readDays(cursor)
            } ?: Collections.emptySet()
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
        private const val ARG_SELECTED_YEAR = "CalendarMultiPanelFragment::Arguments::Year"
        private const val ARG_SELECTED_MONTH = "CalendarMultiPanelFragment::Arguments::Month"
        private const val ARG_SELECTED_DAY = "CalendarMultiPanelFragment::Arguments::Day"

        private const val STATE_SELECTED_YEAR = "CalendarMultiPanelFragment::State::Year"
        private const val STATE_SELECTED_MONTH = "CalendarMultiPanelFragment::State::Month"
        private const val STATE_SELECTED_DAY = "CalendarMultiPanelFragment::State::Day"
        private const val STATE_ACTIVE_TX_ID = "CalendarMultiPanelFragment::State::ActiveTxId"
        private const val STATE_DETAIL_OPEN = "CalendarMultiPanelFragment::State::DetailOpen"

        private const val DEFAULT_LOADER_ID = 4834
        private const val MARKED_DAYS_LOADER_ID = 4835
        private const val DETAIL_LOADER_ID = 4836

        private const val COLUMN_DAY = "day"
        const val NO_DAY: Int = -1

        private val sBackgroundExecutor: Executor by lazy {
            Executors.newSingleThreadExecutor { runnable ->
                Thread(runnable, "CalendarTxWorker")
            }
        }

        private val MARKED_DAYS_PROJECTION = arrayOf(
            "DISTINCT DATE(${Contract.Transaction.DATE}) AS $COLUMN_DAY"
        )

        @JvmStatic
        fun dayKey(date: String?): Int {
            if (date == null || date.length != 10) {
                return NO_DAY
            }
            return TimelineView.dayKey(
                date.substring(0, 4).toInt(),
                date.substring(5, 7).toInt() - 1,
                date.substring(8, 10).toInt()
            )
        }

        private fun walletSelection(): String {
            val currentWallet = PreferenceManager.getCurrentWallet()
            if (currentWallet == PreferenceManager.TOTAL_WALLET_ID) {
                return "${Contract.Transaction.WALLET_COUNT_IN_TOTAL} = 1"
            }
            return "${Contract.Transaction.WALLET_ID} = $currentWallet"
        }

        private fun readDays(cursor: Cursor?): Set<Int> {
            if (cursor == null) {
                return Collections.emptySet()
            }
            val days: MutableSet<Int> = HashSet(cursor.count)
            val index = cursor.getColumnIndexOrThrow(COLUMN_DAY)
            cursor.moveToPosition(-1)
            while (cursor.moveToNext()) {
                val day = dayKey(cursor.getString(index))
                if (day != NO_DAY) {
                    days.add(day)
                }
            }
            return days
        }
    }
}
