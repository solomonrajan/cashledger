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
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import androidx.loader.app.LoaderManager
import androidx.loader.content.Loader
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.CurrencyUnit
import com.oriondev.moneywallet.model.Icon as MoneyWalletIcon
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.preference.CurrentWalletController
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity
import com.oriondev.moneywallet.ui.activity.NewEditSavingActivity
import com.oriondev.moneywallet.ui.activity.NewEditTransactionActivity
import com.oriondev.moneywallet.ui.activity.TransactionListActivity
import com.oriondev.moneywallet.ui.activity.WalletListActivity
import com.oriondev.moneywallet.ui.fragment.base.NavigableFragment
import com.oriondev.moneywallet.ui.screen.CategoryAvatar
import com.oriondev.moneywallet.ui.screen.EmptyDetailPlaceholder
import com.oriondev.moneywallet.ui.screen.FinancialAppearanceConfig
import com.oriondev.moneywallet.ui.screen.HomeWalletLedgerResult
import com.oriondev.moneywallet.ui.screen.HomeWalletSelectorSheet
import com.oriondev.moneywallet.ui.screen.ObservingAsyncLoader
import com.oriondev.moneywallet.ui.screen.TransactionComposeData
import com.oriondev.moneywallet.ui.screen.WalletListState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveConfirmDialog
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEmptyState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveFloatingActionButton
import com.oriondev.moneywallet.ui.screen.components.ExpressiveListRowCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveLoadingState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveTabBar
import com.oriondev.moneywallet.ui.screen.components.ExpressiveTwoPaneBody
import com.oriondev.moneywallet.ui.screen.components.expressivePressScale
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.screen.rememberFinancialAppearanceConfig
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.GoogleSansCodeFontFamily
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.CurrencyManager
import com.oriondev.moneywallet.utils.DateFormatter
import com.oriondev.moneywallet.utils.DateUtils
import com.oriondev.moneywallet.utils.IconLoader
import com.oriondev.moneywallet.utils.MoneyFormatter
import java.util.concurrent.Executor
import java.util.concurrent.Executors

@Immutable
private data class SavingRowUi(
    val id: Long,
    val icon: MoneyWalletIcon?,
    val description: String,
    val complete: Boolean,
    val currency: CurrencyUnit?,
    val currencySymbol: String,
    val targetMoneyFormatted: String,
    val targetHiddenCurrencyFormatted: String,
    val startMoneyFormatted: String,
    val currentMoneyFormatted: String,
    val neededMoneyFormatted: String,
    val progressRatio: Float,
    val canWithdrawEverything: Boolean,
    val endDateFormatted: String?,
    val walletName: String?,
    val note: String?
)

private sealed interface SavingDialogState {
    data object None : SavingDialogState
    data class ConfirmArchive(val id: Long, val complete: Boolean) : SavingDialogState
    data class ConfirmDelete(val id: Long) : SavingDialogState
}

/**
 * Savings goals screen implemented exclusively in Jetpack Compose with Material Design 3 Expressive.
 */
class SavingMultiPanelViewPagerFragment :
    Fragment(),
    NavigableFragment,
    CurrentWalletController,
    ThemeEngine.ThemeObserver {

    private var mObserverContext: Context? = null
    private var mCurrentWalletObserver: BroadcastReceiver? = null

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)
    private var mCurrentWalletId by mutableLongStateOf(PreferenceManager.NO_CURRENT_WALLET)
    private var mLedger by mutableStateOf(HomeWalletLedgerResult(emptyList(), null))

    private var mSelectedTab by mutableIntStateOf(0) // 0 = Running, 1 = Completed
    private var mRunningSavings by mutableStateOf<List<SavingRowUi>>(emptyList())
    private var mCompletedSavings by mutableStateOf<List<SavingRowUi>>(emptyList())
    private var mIsLoading by mutableStateOf(true)
    private var mSelectedSavingId by mutableLongStateOf(0L)
    private var mIsDetailOpenOnCompact by mutableStateOf(false)
    private var mShowWalletSelector by mutableStateOf(false)
    private var mDialogState by mutableStateOf<SavingDialogState>(SavingDialogState.None)

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mObserverContext = context.applicationContext
        mCurrentWalletObserver = PreferenceManager.registerCurrentWalletObserver(context, this)
        ThemeEngine.registerObserver(this)
    }

    override fun onDetach() {
        val receiver = mCurrentWalletObserver
        val ctx = mObserverContext
        if (receiver != null && ctx != null) {
            PreferenceManager.unregisterCurrentWalletObserver(ctx, receiver)
        }
        mCurrentWalletObserver = null
        mObserverContext = null
        ThemeEngine.unregisterObserver(this)
        super.onDetach()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mCurrentWalletId = PreferenceManager.getCurrentWallet()
        if (savedInstanceState != null) {
            mSelectedTab = savedInstanceState.getInt(SS_SELECTED_TAB, 0)
            mSelectedSavingId = savedInstanceState.getLong(SS_SELECTED_SAVING_ID, 0L)
            mIsDetailOpenOnCompact = savedInstanceState.getBoolean(SS_DETAIL_OPEN, false)
        }
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                    val appearance = rememberFinancialAppearanceConfig(mTheme, themeVersion = mThemeVersion)
                    val activeWallet = remember(mLedger.wallets, mCurrentWalletId) {
                        mLedger.wallets.firstOrNull { it.id == mCurrentWalletId }
                    }
                    val allSavings = remember(mRunningSavings, mCompletedSavings) {
                        mRunningSavings + mCompletedSavings
                    }
                    val visibleRows = if (mSelectedTab == 0) mRunningSavings else mCompletedSavings
                    val selectedDetail = allSavings.firstOrNull { it.id == mSelectedSavingId }
                    val tabs = listOf(
                        stringResource(id = R.string.menu_saving_tab_running),
                        stringResource(id = R.string.menu_saving_tab_completed)
                    )

                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isExpanded = maxWidth >= 840.dp
                        val compactDetailActive = !isExpanded && mIsDetailOpenOnCompact && selectedDetail != null

                        ExpressiveScaffold(
                            title = if (compactDetailActive) {
                                stringResource(id = R.string.title_fragment_item_saving)
                            } else {
                                stringResource(id = R.string.menu_saving)
                            },
                            isDark = mTheme.isDark,
                            onNavigateBack = {
                                if (compactDetailActive) {
                                    mIsDetailOpenOnCompact = false
                                } else {
                                    @Suppress("DEPRECATION")
                                    activity?.onBackPressed()
                                }
                            },
                            actions = {
                                if (compactDetailActive && selectedDetail != null) {
                                    SavingDetailActionButtons(
                                        saving = selectedDetail,
                                        onShowTransactions = { openTransactions(selectedDetail.id) },
                                        onToggleArchive = {
                                            mDialogState = SavingDialogState.ConfirmArchive(
                                                id = selectedDetail.id,
                                                complete = !selectedDetail.complete
                                            )
                                        },
                                        onEdit = { openEditSaving(selectedDetail.id) },
                                        onDelete = {
                                            mDialogState = SavingDialogState.ConfirmDelete(selectedDetail.id)
                                        }
                                    )
                                } else {
                                    val canvasColor = segmentedListCanvasColor(
                                        MaterialTheme.colorScheme,
                                        mTheme.isDark
                                    )
                                    IconButton(
                                        onClick = { mShowWalletSelector = true },
                                        shapes = IconButtonDefaults.shapes()
                                    ) {
                                        if (activeWallet != null) {
                                            CategoryAvatar(
                                                icon = activeWallet.icon,
                                                size = 32.dp,
                                                containerSurface = canvasColor,
                                                isDarkSurface = mTheme.isDark,
                                                contentDescription = stringResource(id = R.string.dialog_wallet_picker_title)
                                            )
                                        } else {
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_icon_account_balance_wallet),
                                                contentDescription = stringResource(id = R.string.dialog_wallet_picker_title)
                                            )
                                        }
                                    }
                                }
                            },
                            topAccessory = {
                                if (!compactDetailActive) {
                                    ExpressiveTabBar(
                                        tabs = tabs,
                                        selectedIndex = mSelectedTab,
                                        onSelectTab = { index ->
                                            mSelectedTab = index
                                            mIsDetailOpenOnCompact = false
                                        },
                                        isDark = mTheme.isDark
                                    )
                                }
                            },
                            floatingActionButton = {
                                if (!compactDetailActive) {
                                    ExpressiveFloatingActionButton(
                                        onClick = { openNewSaving() },
                                        contentDescription = stringResource(id = R.string.menu_saving)
                                    )
                                }
                            }
                        ) { innerPadding ->
                            val layoutDirection = LocalLayoutDirection.current
                            val bottomInset = innerPadding.calculateBottomPadding()
                            val bodyPadding = PaddingValues(
                                start = innerPadding.calculateStartPadding(layoutDirection),
                                top = innerPadding.calculateTopPadding(),
                                end = innerPadding.calculateEndPadding(layoutDirection),
                                bottom = if (isExpanded) bottomInset else 0.dp
                            )

                            ExpressiveTwoPaneBody(
                                innerPadding = bodyPadding,
                                isDark = mTheme.isDark,
                                isDetailOpenOnCompact = compactDetailActive,
                                onCloseDetailOnCompact = { mIsDetailOpenOnCompact = false },
                                listPane = { listModifier ->
                                    SavingListPane(
                                        rows = visibleRows,
                                        isLoading = mIsLoading,
                                        appearance = appearance,
                                        selectedSavingId = if (isExpanded) mSelectedSavingId else 0L,
                                        bottomPadding = if (isExpanded) 16.dp else 88.dp + bottomInset,
                                        onSavingClick = { id ->
                                            mSelectedSavingId = id
                                            mIsDetailOpenOnCompact = true
                                        },
                                        onActionClick = { id, action ->
                                            launchSavingTransaction(id, action)
                                        },
                                        modifier = listModifier
                                    )
                                },
                                detailPane = { detailModifier ->
                                    if (selectedDetail != null) {
                                        SavingDetailPane(
                                            saving = selectedDetail,
                                            appearance = appearance,
                                            showTopActions = isExpanded,
                                            bottomPadding = if (isExpanded) 16.dp else 24.dp + bottomInset,
                                            onShowTransactions = { openTransactions(selectedDetail.id) },
                                            onToggleArchive = {
                                                mDialogState = SavingDialogState.ConfirmArchive(
                                                    id = selectedDetail.id,
                                                    complete = !selectedDetail.complete
                                                )
                                            },
                                            onEdit = { openEditSaving(selectedDetail.id) },
                                            onDelete = {
                                                mDialogState = SavingDialogState.ConfirmDelete(selectedDetail.id)
                                            },
                                            modifier = detailModifier
                                        )
                                    } else {
                                        Box(modifier = detailModifier) {
                                            EmptyDetailPlaceholder()
                                        }
                                    }
                                }
                            )
                        }

                        if (mShowWalletSelector) {
                            HomeWalletSelectorSheet(
                                currentWalletId = mCurrentWalletId,
                                walletListState = WalletListState(mLedger.wallets),
                                totalWalletMoney = mLedger.totalMoney,
                                appearance = appearance,
                                onDismiss = { mShowWalletSelector = false },
                                onSelectWallet = { walletId, walletName ->
                                    mShowWalletSelector = false
                                    activity?.let { act ->
                                        PreferenceManager.setCurrentWallet(act, walletId, walletName)
                                    }
                                },
                                onManageWalletsClick = {
                                    mShowWalletSelector = false
                                    startActivity(Intent(requireContext(), WalletListActivity::class.java))
                                }
                            )
                        }

                        when (val dialog = mDialogState) {
                            SavingDialogState.None -> Unit
                            is SavingDialogState.ConfirmArchive -> {
                                ExpressiveConfirmDialog(
                                    title = stringResource(id = R.string.title_warning),
                                    message = stringResource(
                                        id = if (dialog.complete) {
                                            R.string.message_action_archive_saving
                                        } else {
                                            R.string.message_action_unarchive_saving
                                        }
                                    ),
                                    confirmText = stringResource(id = android.R.string.ok),
                                    onConfirm = { setSavingComplete(dialog.id, dialog.complete) },
                                    onDismiss = { mDialogState = SavingDialogState.None }
                                )
                            }
                            is SavingDialogState.ConfirmDelete -> {
                                ExpressiveConfirmDialog(
                                    title = stringResource(id = R.string.title_warning),
                                    message = stringResource(id = R.string.message_delete_saving),
                                    confirmText = stringResource(id = android.R.string.ok),
                                    isDestructive = true,
                                    onConfirm = { deleteSaving(dialog.id) },
                                    onDismiss = { mDialogState = SavingDialogState.None }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        restartLoaders()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(SS_SELECTED_TAB, mSelectedTab)
        outState.putLong(SS_SELECTED_SAVING_ID, mSelectedSavingId)
        outState.putBoolean(SS_DETAIL_OPEN, mIsDetailOpenOnCompact)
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
        mThemeVersion += 1
    }

    private fun restartLoaders() {
        if (!isAdded) {
            return
        }
        LoaderManager.getInstance(this).restartLoader(LOADER_SAVINGS, null, savingCallbacks)
        LoaderManager.getInstance(this).restartLoader(LOADER_WALLETS, null, walletCallbacks)
    }

    private fun openNewSaving() {
        val intent = Intent(requireContext(), NewEditSavingActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
        }
        startActivity(intent)
    }

    private fun openEditSaving(id: Long) {
        val intent = Intent(requireContext(), NewEditSavingActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.EDIT_ITEM)
            putExtra(NewEditItemActivity.ID, id)
        }
        startActivity(intent)
    }

    private fun openTransactions(id: Long) {
        val intent = Intent(requireContext(), TransactionListActivity::class.java).apply {
            putExtra(TransactionListActivity.SAVING_ID, id)
        }
        startActivity(intent)
    }

    private fun launchSavingTransaction(savingId: Long, action: Int) {
        val intent = Intent(requireContext(), NewEditTransactionActivity::class.java).apply {
            putExtra(NewEditTransactionActivity.TYPE, NewEditTransactionActivity.TYPE_SAVING)
            putExtra(NewEditTransactionActivity.SAVING_ID, savingId)
            putExtra(NewEditTransactionActivity.SAVING_ACTION, action)
        }
        startActivity(intent)
    }

    private fun setSavingComplete(id: Long, complete: Boolean) {
        mDialogState = SavingDialogState.None
        val resolver = requireContext().applicationContext.contentResolver
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_SAVINGS, id)
        sBackgroundExecutor.execute {
            val values = ContentValues().apply {
                put(Contract.Saving.COMPLETE, complete)
            }
            resolver.update(uri, values, null, null)
            sMainHandler.post {
                if (isAdded) {
                    LoaderManager.getInstance(this).restartLoader(LOADER_SAVINGS, null, savingCallbacks)
                }
            }
        }
    }

    private fun deleteSaving(id: Long) {
        mDialogState = SavingDialogState.None
        val resolver = requireContext().applicationContext.contentResolver
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_SAVINGS, id)
        sBackgroundExecutor.execute {
            resolver.delete(uri, null, null)
            sMainHandler.post {
                if (!isAdded) {
                    return@post
                }
                mIsDetailOpenOnCompact = false
                if (mSelectedSavingId == id) {
                    mSelectedSavingId = 0L
                }
                LoaderManager.getInstance(this).restartLoader(LOADER_SAVINGS, null, savingCallbacks)
            }
        }
    }

    private val savingCallbacks = object : LoaderManager.LoaderCallbacks<Pair<List<SavingRowUi>, List<SavingRowUi>>> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<Pair<List<SavingRowUi>, List<SavingRowUi>>> {
            val walletId = mCurrentWalletId
            return ObservingAsyncLoader(
                context = requireContext(),
                uris = listOf(DataContentProvider.CONTENT_SAVINGS, DataContentProvider.CONTENT_TRANSACTIONS)
            ) { loadSavings(requireContext(), walletId) }
        }

        override fun onLoadFinished(
            loader: Loader<Pair<List<SavingRowUi>, List<SavingRowUi>>>,
            data: Pair<List<SavingRowUi>, List<SavingRowUi>>?
        ) {
            mRunningSavings = data?.first ?: emptyList()
            mCompletedSavings = data?.second ?: emptyList()
            mIsLoading = false
        }

        override fun onLoaderReset(loader: Loader<Pair<List<SavingRowUi>, List<SavingRowUi>>>) = Unit
    }

    private val walletCallbacks = object : LoaderManager.LoaderCallbacks<HomeWalletLedgerResult> {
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

    private fun loadSavings(
        context: Context,
        currentWallet: Long
    ): Pair<List<SavingRowUi>, List<SavingRowUi>> {
        val formatter = MoneyFormatter.getInstance()
        val projection = arrayOf(
            Contract.Saving.ID,
            Contract.Saving.ICON,
            Contract.Saving.DESCRIPTION,
            Contract.Saving.COMPLETE,
            Contract.Saving.START_MONEY,
            Contract.Saving.END_MONEY,
            Contract.Saving.END_DATE,
            Contract.Saving.WALLET_CURRENCY,
            Contract.Saving.WALLET_NAME,
            Contract.Saving.NOTE,
            Contract.Saving.PROGRESS
        )
        val selection: String
        val selectionArgs: Array<String>?
        if (currentWallet == PreferenceManager.TOTAL_WALLET_ID) {
            selection = "${Contract.Saving.WALLET_COUNT_IN_TOTAL} = 1"
            selectionArgs = null
        } else {
            selection = "${Contract.Saving.WALLET_ID} = ?"
            selectionArgs = arrayOf(currentWallet.toString())
        }
        val sortOrder = "${Contract.Saving.ID} DESC"

        val running = ArrayList<SavingRowUi>()
        val completed = ArrayList<SavingRowUi>()
        context.contentResolver.query(
            DataContentProvider.CONTENT_SAVINGS,
            projection,
            selection,
            selectionArgs,
            sortOrder
        )?.use { cursor ->
            val idxId = cursor.getColumnIndexOrThrow(Contract.Saving.ID)
            val idxIcon = cursor.getColumnIndexOrThrow(Contract.Saving.ICON)
            val idxDesc = cursor.getColumnIndexOrThrow(Contract.Saving.DESCRIPTION)
            val idxComplete = cursor.getColumnIndexOrThrow(Contract.Saving.COMPLETE)
            val idxStart = cursor.getColumnIndexOrThrow(Contract.Saving.START_MONEY)
            val idxEnd = cursor.getColumnIndexOrThrow(Contract.Saving.END_MONEY)
            val idxEndDate = cursor.getColumnIndexOrThrow(Contract.Saving.END_DATE)
            val idxIso = cursor.getColumnIndexOrThrow(Contract.Saving.WALLET_CURRENCY)
            val idxWallet = cursor.getColumnIndexOrThrow(Contract.Saving.WALLET_NAME)
            val idxNote = cursor.getColumnIndexOrThrow(Contract.Saving.NOTE)
            val idxProgress = cursor.getColumnIndexOrThrow(Contract.Saving.PROGRESS)

            while (cursor.moveToNext()) {
                val complete = cursor.getInt(idxComplete) == 1
                val iso = cursor.getString(idxIso)
                val currency = if (iso != null) CurrencyManager.getCurrency(iso) else null
                val startMoney = cursor.getLong(idxStart)
                val targetMoney = cursor.getLong(idxEnd)
                val progress = cursor.getLong(idxProgress)
                val current = startMoney + progress
                val needed = maxOf(targetMoney - current, 0L)
                val ratio = when {
                    complete -> 1f
                    targetMoney > 0L -> (current.toFloat() / targetMoney.toFloat()).coerceIn(0f, 1f)
                    else -> 1f
                }
                val rawEndDate = cursor.getString(idxEndDate)
                val endDateFormatted = if (!rawEndDate.isNullOrBlank()) {
                    DateUtils.getDateFromSQLDateString(rawEndDate)?.let { DateFormatter.getFormattedDate(it) }
                } else {
                    null
                }
                val row = SavingRowUi(
                    id = cursor.getLong(idxId),
                    icon = IconLoader.parse(cursor.getString(idxIcon)),
                    description = cursor.getString(idxDesc).orEmpty(),
                    complete = complete,
                    currency = currency,
                    currencySymbol = currency?.symbol ?: "?",
                    targetMoneyFormatted = formatter.getNotTintedString(currency, targetMoney),
                    targetHiddenCurrencyFormatted = formatter.getNotTintedString(
                        currency,
                        targetMoney,
                        MoneyFormatter.CurrencyMode.ALWAYS_HIDDEN
                    ),
                    startMoneyFormatted = formatter.getNotTintedString(
                        currency,
                        startMoney,
                        MoneyFormatter.CurrencyMode.ALWAYS_SHOWN
                    ),
                    currentMoneyFormatted = formatter.getNotTintedString(currency, current),
                    neededMoneyFormatted = formatter.getNotTintedString(currency, needed),
                    progressRatio = ratio,
                    canWithdrawEverything = needed == 0L,
                    endDateFormatted = endDateFormatted,
                    walletName = cursor.getString(idxWallet),
                    note = if (cursor.isNull(idxNote)) null else cursor.getString(idxNote)
                )
                if (complete) {
                    completed.add(row)
                } else {
                    running.add(row)
                }
            }
        }
        return running to completed
    }

    companion object {
        private const val LOADER_SAVINGS = 6921
        private const val LOADER_WALLETS = 6922
        private const val SS_SELECTED_TAB = "SavingMultiPanel::SelectedTab"
        private const val SS_SELECTED_SAVING_ID = "SavingMultiPanel::SelectedSavingId"
        private const val SS_DETAIL_OPEN = "SavingMultiPanel::DetailOpen"

        private val sBackgroundExecutor: Executor = Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "SavingWorker")
        }
        private val sMainHandler = Handler(Looper.getMainLooper())
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SavingListPane(
    rows: List<SavingRowUi>,
    isLoading: Boolean,
    appearance: FinancialAppearanceConfig,
    selectedSavingId: Long,
    bottomPadding: Dp,
    onSavingClick: (Long) -> Unit,
    onActionClick: (Long, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        isLoading && rows.isEmpty() -> {
            ExpressiveLoadingState(modifier = modifier.padding(bottom = bottomPadding))
        }
        rows.isEmpty() -> {
            ExpressiveEmptyState(
                message = stringResource(id = R.string.message_no_saving_found),
                iconRes = R.drawable.ic_saving_24dp,
                modifier = modifier.padding(bottom = bottomPadding)
            )
        }
        else -> {
            val colorScheme = MaterialTheme.colorScheme
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = bottomPadding
                ),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                itemsIndexed(rows, key = { _, item -> "saving_${item.id}" }) { index, saving ->
                    val selected = selectedSavingId > 0L && selectedSavingId == saving.id
                    val itemSurface = if (selected) {
                        colorScheme.secondaryContainer
                    } else {
                        segmentedListItemColor(colorScheme, appearance.isDark)
                    }
                    Surface(
                        onClick = { onSavingClick(saving.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .expressivePressScale()
                            .animateItem(),
                        shape = expressiveSegmentedShape(index, rows.size),
                        color = itemSurface
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                CategoryAvatar(
                                    icon = saving.icon,
                                    size = 44.dp,
                                    containerSurface = itemSurface,
                                    isDarkSurface = appearance.isDark
                                )
                                Text(
                                    text = saving.description.ifBlank { stringResource(id = R.string.title_fragment_item_saving) },
                                    style = MaterialTheme.typography.titleMediumEmphasized,
                                    color = colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = saving.targetMoneyFormatted,
                                    fontFamily = GoogleSansCodeFontFamily,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.primary,
                                    maxLines = 1
                                )
                            }

                            LinearProgressIndicator(
                                progress = { saving.progressRatio },
                                modifier = Modifier.fillMaxWidth().height(8.dp),
                                color = colorScheme.primary,
                                trackColor = colorScheme.surfaceContainerHighest,
                                strokeCap = StrokeCap.Round
                            )

                            if (!saving.complete) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${stringResource(id = R.string.adapter_current_money)} ${saving.currentMoneyFormatted}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${stringResource(id = R.string.adapter_needed_money)} ${saving.neededMoneyFormatted}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (saving.canWithdrawEverything) {
                                        Button(
                                            onClick = {
                                                onActionClick(saving.id, NewEditTransactionActivity.SAVING_WITHDRAW_EVERYTHING)
                                            },
                                            shapes = ButtonDefaults.shapes()
                                        ) {
                                            Text(text = stringResource(id = R.string.action_withdraw_everything))
                                        }
                                    } else {
                                        Button(
                                            onClick = {
                                                onActionClick(saving.id, NewEditTransactionActivity.SAVING_DEPOSIT)
                                            },
                                            shapes = ButtonDefaults.shapes()
                                        ) {
                                            Text(text = stringResource(id = R.string.action_deposit))
                                        }
                                        FilledTonalButton(
                                            onClick = {
                                                onActionClick(saving.id, NewEditTransactionActivity.SAVING_WITHDRAW)
                                            },
                                            shapes = ButtonDefaults.shapes()
                                        ) {
                                            Text(text = stringResource(id = R.string.action_withdraw))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SavingDetailActionButtons(
    saving: SavingRowUi,
    onShowTransactions: () -> Unit,
    onToggleArchive: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    IconButton(onClick = onShowTransactions, shapes = IconButtonDefaults.shapes()) {
        Icon(
            painter = painterResource(id = R.drawable.ic_receipt_black_24dp),
            contentDescription = stringResource(id = R.string.menu_action_show_transaction_list)
        )
    }
    IconButton(onClick = onToggleArchive, shapes = IconButtonDefaults.shapes()) {
        Icon(
            painter = painterResource(
                id = if (saving.complete) R.drawable.ic_unarchive_black_24dp else R.drawable.ic_archive_black_24dp
            ),
            contentDescription = stringResource(
                id = if (saving.complete) R.string.menu_action_unarchive_item else R.string.menu_action_archive_item
            )
        )
    }
    IconButton(onClick = onEdit, shapes = IconButtonDefaults.shapes()) {
        Icon(
            painter = painterResource(id = R.drawable.ic_mode_edit_black_24dp),
            contentDescription = stringResource(id = R.string.menu_action_edit_item)
        )
    }
    IconButton(onClick = onDelete, shapes = IconButtonDefaults.shapes()) {
        Icon(
            painter = painterResource(id = R.drawable.ic_delete_black_24dp),
            contentDescription = stringResource(id = R.string.menu_action_delete_item)
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SavingDetailPane(
    saving: SavingRowUi,
    appearance: FinancialAppearanceConfig,
    showTopActions: Boolean,
    bottomPadding: Dp,
    onShowTransactions: () -> Unit,
    onToggleArchive: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val cardColor = if (appearance.isDark) colorScheme.surfaceContainerHigh else colorScheme.surfaceContainerLowest

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showTopActions) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                SavingDetailActionButtons(
                    saving = saving,
                    onShowTransactions = onShowTransactions,
                    onToggleArchive = onToggleArchive,
                    onEdit = onEdit,
                    onDelete = onDelete
                )
            }
            HorizontalDivider(color = colorScheme.outlineVariant)
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = cardColor
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CategoryAvatar(
                    icon = saving.icon,
                    size = 56.dp,
                    containerSurface = cardColor,
                    isDarkSurface = appearance.isDark
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${saving.currencySymbol} ${saving.targetHiddenCurrencyFormatted}",
                        fontFamily = GoogleSansCodeFontFamily,
                        style = MaterialTheme.typography.headlineSmallEmphasized,
                        color = colorScheme.onSurface
                    )
                    if (saving.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = saving.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        val fields = buildList<Pair<String, String>> {
            add(stringResource(id = R.string.hint_start_money) to saving.startMoneyFormatted)
            if (!saving.complete) {
                add(stringResource(id = R.string.adapter_current_money) to saving.currentMoneyFormatted)
                add(stringResource(id = R.string.adapter_needed_money) to saving.neededMoneyFormatted)
            }
            saving.endDateFormatted?.let { add(stringResource(id = R.string.hint_expiration_date) to it) }
            saving.walletName?.takeIf { it.isNotBlank() }?.let { add(stringResource(id = R.string.hint_wallet) to it) }
            saving.note?.takeIf { it.isNotBlank() }?.let { add(stringResource(id = R.string.hint_note) to it) }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            fields.forEachIndexed { index, (label, value) ->
                ExpressiveListRowCard(
                    title = value,
                    subtitle = label,
                    shape = expressiveSegmentedShape(index, fields.size),
                    containerColor = cardColor,
                    onClick = {}
                )
            }
        }
    }
}
