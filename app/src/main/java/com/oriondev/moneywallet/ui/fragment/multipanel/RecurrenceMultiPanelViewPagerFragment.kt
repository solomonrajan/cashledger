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
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import androidx.loader.app.LoaderManager
import androidx.loader.content.Loader
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.broadcast.RecurrenceBroadcastReceiver
import com.oriondev.moneywallet.model.Icon as MoneyWalletIcon
import com.oriondev.moneywallet.model.RecurrenceSetting
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.preference.CurrentWalletController
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity
import com.oriondev.moneywallet.ui.activity.NewEditRecurrentTransactionActivity
import com.oriondev.moneywallet.ui.activity.NewEditRecurrentTransferActivity
import com.oriondev.moneywallet.ui.activity.WalletListActivity
import com.oriondev.moneywallet.ui.fragment.base.NavigableFragment
import com.oriondev.moneywallet.ui.screen.CategoryAvatar
import com.oriondev.moneywallet.ui.screen.EmptyDetailPlaceholder
import com.oriondev.moneywallet.ui.screen.FinancialAppearanceConfig
import com.oriondev.moneywallet.ui.screen.HomeWalletLedgerResult
import com.oriondev.moneywallet.ui.screen.HomeWalletSelectorSheet
import com.oriondev.moneywallet.ui.screen.ObservingAsyncLoader
import com.oriondev.moneywallet.ui.screen.ReadOnlyCheckboxRow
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
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.screen.ensureReadableColor
import com.oriondev.moneywallet.ui.screen.rememberFinancialAppearanceConfig
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.GoogleSansCodeFontFamily
import com.oriondev.moneywallet.ui.theme.LocalCashLedgerColors
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.CurrencyManager
import com.oriondev.moneywallet.utils.DateFormatter
import com.oriondev.moneywallet.utils.DateUtils
import com.oriondev.moneywallet.utils.IconLoader
import com.oriondev.moneywallet.utils.MoneyFormatter
import org.dmfs.rfc5545.recur.InvalidRecurrenceRuleException
import java.util.concurrent.Executor
import java.util.concurrent.Executors

@Immutable
private data class RecurrenceRowUi(
    val id: Long,
    val isTransfer: Boolean,
    val title: String,
    val subtitle: String,
    val icon: MoneyWalletIcon?,
    val nextOccurrenceLabel: String,
    val amountFormatted: String,
    val detailAmountHiddenCurrency: String,
    val currencySymbol: String,
    val isIncome: Boolean,
    val description: String?,
    val categoryName: String?,
    val walletName: String?,
    val walletFromName: String?,
    val walletToName: String?,
    val taxFormatted: String?,
    val recurrenceHumanText: String?,
    val eventName: String?,
    val placeName: String?,
    val note: String?,
    val confirmed: Boolean,
    val countInTotal: Boolean
)

/**
 * Recurrences screen implemented exclusively in Jetpack Compose with Material Design 3 Expressive.
 */
class RecurrenceMultiPanelViewPagerFragment :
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

    private var mSelectedTab by mutableIntStateOf(0) // 0 = Transactions, 1 = Transfers
    private var mTxRecurrences by mutableStateOf<List<RecurrenceRowUi>>(emptyList())
    private var mTransferRecurrences by mutableStateOf<List<RecurrenceRowUi>>(emptyList())
    private var mIsLoading by mutableStateOf(true)
    private var mSelectedId by mutableLongStateOf(0L)
    private var mSelectedIsTransfer by mutableStateOf(false)
    private var mIsDetailOpenOnCompact by mutableStateOf(false)
    private var mShowWalletSelector by mutableStateOf(false)
    private var mDeleteTarget by mutableStateOf<RecurrenceRowUi?>(null)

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
            mSelectedId = savedInstanceState.getLong(SS_SELECTED_ID, 0L)
            mSelectedIsTransfer = savedInstanceState.getBoolean(SS_SELECTED_IS_TRANSFER, false)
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
                    val visibleRows = if (mSelectedTab == 0) mTxRecurrences else mTransferRecurrences
                    val selectedDetail = if (mSelectedIsTransfer) {
                        mTransferRecurrences.firstOrNull { it.id == mSelectedId }
                    } else {
                        mTxRecurrences.firstOrNull { it.id == mSelectedId }
                    }
                    val tabs = listOf(
                        stringResource(id = R.string.menu_transaction_tab_transactions),
                        stringResource(id = R.string.menu_transaction_tab_transfers)
                    )

                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isExpanded = maxWidth >= 840.dp
                        val compactDetailActive = !isExpanded && mIsDetailOpenOnCompact && selectedDetail != null

                        ExpressiveScaffold(
                            title = if (compactDetailActive) {
                                stringResource(id = R.string.title_fragment_item_recurrence)
                            } else {
                                stringResource(id = R.string.menu_recurrences)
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
                                    RecurrenceDetailActionButtons(
                                        onEdit = { openEditRecurrence(selectedDetail) },
                                        onDelete = { mDeleteTarget = selectedDetail }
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
                                        onClick = { openNewRecurrence(isTransfer = mSelectedTab == 1) },
                                        contentDescription = stringResource(id = R.string.menu_recurrences)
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
                                    RecurrenceListPane(
                                        rows = visibleRows,
                                        isLoading = mIsLoading,
                                        appearance = appearance,
                                        selectedKey = if (isExpanded && selectedDetail != null) {
                                            "${selectedDetail.isTransfer}_${selectedDetail.id}"
                                        } else {
                                            ""
                                        },
                                        bottomPadding = if (isExpanded) 16.dp else 88.dp + bottomInset,
                                        onItemClick = { item ->
                                            mSelectedId = item.id
                                            mSelectedIsTransfer = item.isTransfer
                                            mIsDetailOpenOnCompact = true
                                        },
                                        modifier = listModifier
                                    )
                                },
                                detailPane = { detailModifier ->
                                    if (selectedDetail != null) {
                                        RecurrenceDetailPane(
                                            item = selectedDetail,
                                            isDark = mTheme.isDark,
                                            showTopActions = isExpanded,
                                            bottomPadding = if (isExpanded) 16.dp else 24.dp + bottomInset,
                                            onEdit = { openEditRecurrence(selectedDetail) },
                                            onDelete = { mDeleteTarget = selectedDetail },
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

                        mDeleteTarget?.let { target ->
                            ExpressiveConfirmDialog(
                                title = stringResource(id = R.string.title_warning),
                                message = stringResource(
                                    id = if (target.isTransfer) {
                                        R.string.message_delete_recurrent_transfer
                                    } else {
                                        R.string.message_delete_recurrent_transaction
                                    }
                                ),
                                confirmText = stringResource(id = android.R.string.ok),
                                isDestructive = true,
                                onConfirm = { deleteRecurrence(target) },
                                onDismiss = { mDeleteTarget = null }
                            )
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
        outState.putLong(SS_SELECTED_ID, mSelectedId)
        outState.putBoolean(SS_SELECTED_IS_TRANSFER, mSelectedIsTransfer)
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
        LoaderManager.getInstance(this).restartLoader(LOADER_RECURRENCES, null, recurrenceCallbacks)
        LoaderManager.getInstance(this).restartLoader(LOADER_WALLETS, null, walletCallbacks)
    }

    private fun openNewRecurrence(isTransfer: Boolean) {
        val target = if (isTransfer) {
            NewEditRecurrentTransferActivity::class.java
        } else {
            NewEditRecurrentTransactionActivity::class.java
        }
        val intent = Intent(requireContext(), target).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
        }
        startActivity(intent)
    }

    private fun openEditRecurrence(item: RecurrenceRowUi) {
        val target = if (item.isTransfer) {
            NewEditRecurrentTransferActivity::class.java
        } else {
            NewEditRecurrentTransactionActivity::class.java
        }
        val intent = Intent(requireContext(), target).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.EDIT_ITEM)
            putExtra(NewEditItemActivity.ID, item.id)
        }
        startActivity(intent)
    }

    private fun deleteRecurrence(item: RecurrenceRowUi) {
        mDeleteTarget = null
        val appContext = requireContext().applicationContext
        val baseUri = if (item.isTransfer) {
            DataContentProvider.CONTENT_RECURRENT_TRANSFERS
        } else {
            DataContentProvider.CONTENT_RECURRENT_TRANSACTIONS
        }
        val uri = ContentUris.withAppendedId(baseUri, item.id)
        sBackgroundExecutor.execute {
            appContext.contentResolver.delete(uri, null, null)
            RecurrenceBroadcastReceiver.scheduleRecurrenceTask(appContext)
            sMainHandler.post {
                if (!isAdded) {
                    return@post
                }
                mIsDetailOpenOnCompact = false
                if (mSelectedId == item.id && mSelectedIsTransfer == item.isTransfer) {
                    mSelectedId = 0L
                }
                LoaderManager.getInstance(this).restartLoader(LOADER_RECURRENCES, null, recurrenceCallbacks)
            }
        }
    }

    private val recurrenceCallbacks =
        object : LoaderManager.LoaderCallbacks<Pair<List<RecurrenceRowUi>, List<RecurrenceRowUi>>> {
            override fun onCreateLoader(
                id: Int,
                args: Bundle?
            ): Loader<Pair<List<RecurrenceRowUi>, List<RecurrenceRowUi>>> {
                val walletId = mCurrentWalletId
                return ObservingAsyncLoader(
                    context = requireContext(),
                    uris = listOf(
                        DataContentProvider.CONTENT_RECURRENT_TRANSACTIONS,
                        DataContentProvider.CONTENT_RECURRENT_TRANSFERS
                    )
                ) {
                    val txs = loadRecurrentTransactions(requireContext(), walletId)
                    val transfers = loadRecurrentTransfers(requireContext(), walletId)
                    txs to transfers
                }
            }

            override fun onLoadFinished(
                loader: Loader<Pair<List<RecurrenceRowUi>, List<RecurrenceRowUi>>>,
                data: Pair<List<RecurrenceRowUi>, List<RecurrenceRowUi>>?
            ) {
                mTxRecurrences = data?.first ?: emptyList()
                mTransferRecurrences = data?.second ?: emptyList()
                mIsLoading = false
            }

            override fun onLoaderReset(
                loader: Loader<Pair<List<RecurrenceRowUi>, List<RecurrenceRowUi>>>
            ) = Unit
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

    private fun loadRecurrentTransactions(context: Context, currentWallet: Long): List<RecurrenceRowUi> {
        val formatter = MoneyFormatter.getInstance()
        val selection: String
        val arguments: Array<String>?
        if (currentWallet == PreferenceManager.TOTAL_WALLET_ID) {
            selection = "${Contract.RecurrentTransaction.WALLET_COUNT_IN_TOTAL} = 1"
            arguments = null
        } else {
            selection = "${Contract.RecurrentTransaction.WALLET_ID} = ?"
            arguments = arrayOf(currentWallet.toString())
        }
        val sortOrder = "${Contract.RecurrentTransaction.NEXT_OCCURRENCE} IS NULL OR " +
            "DATETIME(${Contract.RecurrentTransaction.NEXT_OCCURRENCE}) < DATETIME('now', 'localtime'), " +
            "${Contract.RecurrentTransaction.NEXT_OCCURRENCE} ASC"
        val out = ArrayList<RecurrenceRowUi>()
        context.contentResolver.query(
            DataContentProvider.CONTENT_RECURRENT_TRANSACTIONS,
            null,
            selection,
            arguments,
            sortOrder
        )?.use { cursor ->
            val idxId = cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.ID)
            val idxCatName = cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.CATEGORY_NAME)
            val idxCatIcon = cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.CATEGORY_ICON)
            val idxIso = cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.WALLET_CURRENCY)
            val idxWalletName = cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.WALLET_NAME)
            val idxDirection = cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.DIRECTION)
            val idxMoney = cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.MONEY)
            val idxDesc = cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.DESCRIPTION)
            val idxNext = cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.NEXT_OCCURRENCE)
            val idxStart = cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.START_DATE)
            val idxRule = cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.RULE)
            val idxEvent = cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.EVENT_NAME)
            val idxPlace = cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.PLACE_NAME)
            val idxNote = cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.NOTE)
            val idxConfirmed = cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.CONFIRMED)
            val idxCountInTotal = cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.COUNT_IN_TOTAL)

            while (cursor.moveToNext()) {
                val iso = cursor.getString(idxIso)
                val currency = if (iso != null) CurrencyManager.getCurrency(iso) else null
                val money = cursor.getLong(idxMoney)
                val categoryName = cursor.getString(idxCatName).orEmpty()
                val desc = cursor.getString(idxDesc)
                val nextLabel = if (cursor.isNull(idxNext)) {
                    context.getString(R.string.hint_recurrence_finished)
                } else {
                    DateFormatter.getFormattedDate(DateUtils.getDateFromSQLDateString(cursor.getString(idxNext)))
                }
                val humanRule = formatRecurrenceRule(context, cursor.getString(idxStart), cursor.getString(idxRule))
                out.add(
                    RecurrenceRowUi(
                        id = cursor.getLong(idxId),
                        isTransfer = false,
                        title = categoryName,
                        subtitle = desc.orEmpty(),
                        icon = IconLoader.parse(cursor.getString(idxCatIcon)),
                        nextOccurrenceLabel = nextLabel,
                        amountFormatted = formatter.getNotTintedString(currency, money),
                        detailAmountHiddenCurrency = formatter.getNotTintedString(
                            currency,
                            money,
                            MoneyFormatter.CurrencyMode.ALWAYS_HIDDEN
                        ),
                        currencySymbol = currency?.symbol ?: "?",
                        isIncome = cursor.getInt(idxDirection) == Contract.Direction.INCOME,
                        description = desc,
                        categoryName = categoryName,
                        walletName = cursor.getString(idxWalletName),
                        walletFromName = null,
                        walletToName = null,
                        taxFormatted = null,
                        recurrenceHumanText = humanRule,
                        eventName = cursor.getString(idxEvent),
                        placeName = cursor.getString(idxPlace),
                        note = cursor.getString(idxNote),
                        confirmed = cursor.getInt(idxConfirmed) == 1,
                        countInTotal = cursor.getInt(idxCountInTotal) == 1
                    )
                )
            }
        }
        return out
    }

    private fun loadRecurrentTransfers(context: Context, currentWallet: Long): List<RecurrenceRowUi> {
        val formatter = MoneyFormatter.getInstance()
        val selection: String
        val arguments: Array<String>?
        if (currentWallet == PreferenceManager.TOTAL_WALLET_ID) {
            selection = "${Contract.RecurrentTransfer.WALLET_FROM_COUNT_IN_TOTAL} = 1 OR " +
                "${Contract.RecurrentTransfer.WALLET_TO_COUNT_IN_TOTAL} = 1"
            arguments = null
        } else {
            selection = "${Contract.RecurrentTransfer.WALLET_FROM_ID} = ? OR " +
                "${Contract.RecurrentTransfer.WALLET_TO_ID} = ?"
            arguments = arrayOf(currentWallet.toString(), currentWallet.toString())
        }
        val sortOrder = "${Contract.RecurrentTransfer.NEXT_OCCURRENCE} IS NULL OR " +
            "DATETIME(${Contract.RecurrentTransfer.NEXT_OCCURRENCE}) < DATETIME('now', 'localtime'), " +
            "${Contract.RecurrentTransfer.NEXT_OCCURRENCE} ASC"
        val out = ArrayList<RecurrenceRowUi>()
        context.contentResolver.query(
            DataContentProvider.CONTENT_RECURRENT_TRANSFERS,
            null,
            selection,
            arguments,
            sortOrder
        )?.use { cursor ->
            val idxId = cursor.getColumnIndexOrThrow(Contract.RecurrentTransfer.ID)
            val idxFromName = cursor.getColumnIndexOrThrow(Contract.RecurrentTransfer.WALLET_FROM_NAME)
            val idxFromIso = cursor.getColumnIndexOrThrow(Contract.RecurrentTransfer.WALLET_FROM_CURRENCY)
            val idxToName = cursor.getColumnIndexOrThrow(Contract.RecurrentTransfer.WALLET_TO_NAME)
            val idxToIcon = cursor.getColumnIndexOrThrow(Contract.RecurrentTransfer.WALLET_TO_ICON)
            val idxMoneyFrom = cursor.getColumnIndexOrThrow(Contract.RecurrentTransfer.MONEY_FROM)
            val idxTax = cursor.getColumnIndexOrThrow(Contract.RecurrentTransfer.MONEY_TAX)
            val idxDesc = cursor.getColumnIndexOrThrow(Contract.RecurrentTransfer.DESCRIPTION)
            val idxNext = cursor.getColumnIndexOrThrow(Contract.RecurrentTransfer.NEXT_OCCURRENCE)
            val idxStart = cursor.getColumnIndexOrThrow(Contract.RecurrentTransfer.START_DATE)
            val idxRule = cursor.getColumnIndexOrThrow(Contract.RecurrentTransfer.RULE)
            val idxEvent = cursor.getColumnIndexOrThrow(Contract.RecurrentTransfer.EVENT_NAME)
            val idxPlace = cursor.getColumnIndexOrThrow(Contract.RecurrentTransfer.PLACE_NAME)
            val idxNote = cursor.getColumnIndexOrThrow(Contract.RecurrentTransfer.NOTE)
            val idxConfirmed = cursor.getColumnIndexOrThrow(Contract.RecurrentTransfer.CONFIRMED)
            val idxCountInTotal = cursor.getColumnIndexOrThrow(Contract.RecurrentTransfer.COUNT_IN_TOTAL)

            while (cursor.moveToNext()) {
                val iso = cursor.getString(idxFromIso)
                val currency = if (iso != null) CurrencyManager.getCurrency(iso) else null
                val moneyFrom = cursor.getLong(idxMoneyFrom)
                val tax = cursor.getLong(idxTax)
                val walletFrom = cursor.getString(idxFromName).orEmpty()
                val walletTo = cursor.getString(idxToName).orEmpty()
                val nextLabel = if (cursor.isNull(idxNext)) {
                    context.getString(R.string.hint_recurrence_finished)
                } else {
                    DateFormatter.getFormattedDate(DateUtils.getDateFromSQLDateString(cursor.getString(idxNext)))
                }
                val humanRule = formatRecurrenceRule(context, cursor.getString(idxStart), cursor.getString(idxRule))
                out.add(
                    RecurrenceRowUi(
                        id = cursor.getLong(idxId),
                        isTransfer = true,
                        title = context.getString(R.string.system_category_transfer),
                        subtitle = "$walletFrom -> $walletTo",
                        icon = IconLoader.parse(cursor.getString(idxToIcon)),
                        nextOccurrenceLabel = nextLabel,
                        amountFormatted = formatter.getNotTintedString(currency, moneyFrom),
                        detailAmountHiddenCurrency = formatter.getNotTintedString(
                            currency,
                            moneyFrom,
                            MoneyFormatter.CurrencyMode.ALWAYS_HIDDEN
                        ),
                        currencySymbol = currency?.symbol ?: "?",
                        isIncome = false,
                        description = cursor.getString(idxDesc),
                        categoryName = null,
                        walletName = null,
                        walletFromName = walletFrom,
                        walletToName = walletTo,
                        taxFormatted = if (tax > 0L) formatter.getNotTintedString(currency, tax) else null,
                        recurrenceHumanText = humanRule,
                        eventName = cursor.getString(idxEvent),
                        placeName = cursor.getString(idxPlace),
                        note = cursor.getString(idxNote),
                        confirmed = cursor.getInt(idxConfirmed) == 1,
                        countInTotal = cursor.getInt(idxCountInTotal) == 1
                    )
                )
            }
        }
        return out
    }

    private fun formatRecurrenceRule(context: Context, startRaw: String?, rule: String?): String? {
        if (startRaw.isNullOrBlank() || rule.isNullOrBlank()) {
            return null
        }
        return try {
            val startDate = DateUtils.getDateFromSQLDateString(startRaw)
            RecurrenceSetting.build(startDate, rule).getUserReadableString(context)
        } catch (_: InvalidRecurrenceRuleException) {
            context.getString(R.string.hint_recurrence_invalid)
        }
    }

    companion object {
        private const val LOADER_RECURRENCES = 6941
        private const val LOADER_WALLETS = 6942
        private const val SS_SELECTED_TAB = "RecurrenceMultiPanel::SelectedTab"
        private const val SS_SELECTED_ID = "RecurrenceMultiPanel::SelectedId"
        private const val SS_SELECTED_IS_TRANSFER = "RecurrenceMultiPanel::SelectedIsTransfer"
        private const val SS_DETAIL_OPEN = "RecurrenceMultiPanel::DetailOpen"

        private val sBackgroundExecutor: Executor = Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "RecurrenceWorker")
        }
        private val sMainHandler = Handler(Looper.getMainLooper())
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun RecurrenceListPane(
    rows: List<RecurrenceRowUi>,
    isLoading: Boolean,
    appearance: FinancialAppearanceConfig,
    selectedKey: String,
    bottomPadding: Dp,
    onItemClick: (RecurrenceRowUi) -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        isLoading && rows.isEmpty() -> {
            ExpressiveLoadingState(modifier = modifier.padding(bottom = bottomPadding))
        }
        rows.isEmpty() -> {
            ExpressiveEmptyState(
                message = stringResource(id = R.string.message_no_recurrence_found),
                iconRes = R.drawable.ic_today_black_24dp,
                modifier = modifier.padding(bottom = bottomPadding)
            )
        }
        else -> {
            val colorScheme = MaterialTheme.colorScheme
            val semanticColors = LocalCashLedgerColors.current
            val itemSurface = segmentedListItemColor(colorScheme, appearance.isDark)
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomPadding),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                itemsIndexed(rows, key = { _, item -> "rec_${item.isTransfer}_${item.id}" }) { index, item ->
                    val amountColor = when {
                        item.isTransfer -> colorScheme.onSurface
                        item.isIncome -> ensureReadableColor(
                            appearance.customIncomeColor ?: semanticColors.incomeColor,
                            itemSurface,
                            isIncome = true
                        )
                        else -> ensureReadableColor(
                            appearance.customExpenseColor ?: semanticColors.expenseColor,
                            itemSurface,
                            isIncome = false
                        )
                    }
                    ExpressiveListRowCard(
                        title = item.title,
                        subtitle = item.subtitle.takeIf { it.isNotBlank() },
                        shape = expressiveSegmentedShape(index, rows.size),
                        containerColor = itemSurface,
                        selected = selectedKey == "${item.isTransfer}_${item.id}",
                        leadingContent = {
                            CategoryAvatar(
                                icon = item.icon,
                                size = 40.dp,
                                containerSurface = itemSurface,
                                isDarkSurface = appearance.isDark
                            )
                        },
                        trailingContent = {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = item.amountFormatted,
                                    fontFamily = GoogleSansCodeFontFamily,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = amountColor,
                                    maxLines = 1
                                )
                                Text(
                                    text = item.nextOccurrenceLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        },
                        onClick = { onItemClick(item) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun RecurrenceDetailActionButtons(
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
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
private fun RecurrenceDetailPane(
    item: RecurrenceRowUi,
    isDark: Boolean,
    showTopActions: Boolean,
    bottomPadding: Dp,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val cardColor = if (isDark) colorScheme.surfaceContainerHigh else colorScheme.surfaceContainerLowest

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showTopActions) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                RecurrenceDetailActionButtons(onEdit = onEdit, onDelete = onDelete)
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
                    icon = item.icon,
                    size = 56.dp,
                    containerSurface = cardColor,
                    isDarkSurface = isDark
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${item.currencySymbol} ${item.detailAmountHiddenCurrency}",
                        fontFamily = GoogleSansCodeFontFamily,
                        style = MaterialTheme.typography.headlineSmallEmphasized,
                        color = colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        val fields = buildList<Pair<String, String>> {
            item.description?.takeIf { it.isNotBlank() }?.let { add(stringResource(id = R.string.hint_description) to it) }
            item.categoryName?.takeIf { it.isNotBlank() }?.let { add(stringResource(id = R.string.hint_category) to it) }
            item.walletName?.takeIf { it.isNotBlank() }?.let { add(stringResource(id = R.string.hint_wallet) to it) }
            item.walletFromName?.takeIf { it.isNotBlank() }?.let { add(stringResource(id = R.string.hint_wallet_from) to it) }
            item.walletToName?.takeIf { it.isNotBlank() }?.let { add(stringResource(id = R.string.hint_wallet_to) to it) }
            item.taxFormatted?.let { add(stringResource(id = R.string.hint_tax) to it) }
            item.recurrenceHumanText?.takeIf { it.isNotBlank() }?.let { add(stringResource(id = R.string.hint_recurrence) to it) }
            item.eventName?.takeIf { it.isNotBlank() }?.let { add(stringResource(id = R.string.hint_event) to it) }
            item.placeName?.takeIf { it.isNotBlank() }?.let { add(stringResource(id = R.string.hint_place) to it) }
            item.note?.takeIf { it.isNotBlank() }?.let { add(stringResource(id = R.string.hint_note) to it) }
        }
        if (fields.isNotEmpty()) {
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

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = expressiveSegmentedShape(0, 2),
                color = cardColor
            ) {
                ReadOnlyCheckboxRow(
                    label = stringResource(id = R.string.hint_confirmed),
                    checked = item.confirmed
                )
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = expressiveSegmentedShape(1, 2),
                color = cardColor
            ) {
                ReadOnlyCheckboxRow(
                    label = stringResource(id = R.string.hint_show_in_total),
                    checked = item.countInTotal
                )
            }
        }
    }
}
