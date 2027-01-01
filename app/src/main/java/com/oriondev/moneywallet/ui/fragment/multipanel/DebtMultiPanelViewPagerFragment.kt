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
import android.net.Uri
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.Shape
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
import com.oriondev.moneywallet.model.Money
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.preference.CurrentWalletController
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.storage.wrapper.DebtHeaderCursor
import com.oriondev.moneywallet.ui.activity.NewEditDebtActivity
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity
import com.oriondev.moneywallet.ui.activity.NewEditTransactionActivity
import com.oriondev.moneywallet.ui.activity.TransactionListActivity
import com.oriondev.moneywallet.ui.activity.WalletListActivity
import com.oriondev.moneywallet.ui.fragment.base.NavigableFragment
import com.oriondev.moneywallet.ui.screen.CategoryAvatar
import com.oriondev.moneywallet.ui.screen.EmptyDetailPlaceholder
import com.oriondev.moneywallet.ui.screen.FinancialAppearanceConfig
import com.oriondev.moneywallet.ui.screen.HomeWalletLedgerResult
import com.oriondev.moneywallet.ui.screen.HomeWalletSelectorSheet
import com.oriondev.moneywallet.ui.screen.MoreVertIcon
import com.oriondev.moneywallet.ui.screen.ObservingAsyncLoader
import com.oriondev.moneywallet.ui.screen.TransactionComposeData
import com.oriondev.moneywallet.ui.screen.WalletListState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveConfirmDialog
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEmptyState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveFloatingActionButton
import com.oriondev.moneywallet.ui.screen.components.ExpressiveListRowCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveLoadingState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSectionHeader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveTabBar
import com.oriondev.moneywallet.ui.screen.components.ExpressiveTwoPaneBody
import com.oriondev.moneywallet.ui.screen.components.expressivePressScale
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
import java.util.Date
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import kotlin.math.abs
import kotlin.math.max

@Immutable
private data class DebtRowUi(
    val id: Long,
    val type: Contract.DebtType,
    val icon: MoneyWalletIcon?,
    val description: String,
    val currency: CurrencyUnit?,
    val money: Long,
    val startMoney: Long,
    val progress: Long,
    val moneyFormatted: String,
    val currencySymbol: String,
    val progressRatio: Float,
    val progressLabel: String,
    val expirationLabel: String?,
    val expirationDetailFormatted: String?,
    val dateFormatted: String?,
    val walletName: String?,
    val placeName: String?,
    val peopleNames: String?,
    val note: String?,
    val archived: Boolean,
    val settled: Boolean,
    val showInFullAction: Boolean
)

@Immutable
private data class DebtTabUiData(
    val activeRows: List<DebtRowUi> = emptyList(),
    val finishedRows: List<DebtRowUi> = emptyList(),
    val activeTotalFormatted: String = ""
)

private sealed interface DebtDialogState {
    data object None : DebtDialogState
    data class ConfirmArchive(val id: Long, val archive: Boolean) : DebtDialogState
    data class ConfirmDelete(val id: Long) : DebtDialogState
}

/**
 * Debts & Credits screen implemented exclusively in Jetpack Compose with Material Design 3 Expressive.
 */
class DebtMultiPanelViewPagerFragment :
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

    private var mSelectedTab by mutableIntStateOf(0) // 0 = Debt, 1 = Credit
    private var mFinishedOnly by mutableStateOf(PreferenceManager.isDebtFinishedOnlyEnabled())
    private var mDebtData by mutableStateOf(DebtTabUiData())
    private var mIsLoading by mutableStateOf(true)
    private var mSelectedDebtId by mutableLongStateOf(0L)
    private var mIsDetailOpenOnCompact by mutableStateOf(false)
    private var mShowWalletSelector by mutableStateOf(false)
    private var mDialogState by mutableStateOf<DebtDialogState>(DebtDialogState.None)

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
            mSelectedDebtId = savedInstanceState.getLong(SS_SELECTED_DEBT_ID, 0L)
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
                    val allRows = remember(mDebtData) { mDebtData.activeRows + mDebtData.finishedRows }
                    val selectedDetail = allRows.firstOrNull { it.id == mSelectedDebtId }
                    val activeType = if (mSelectedTab == 0) Contract.DebtType.DEBT else Contract.DebtType.CREDIT
                    val tabs = listOf(
                        stringResource(id = R.string.menu_debt_tab_debt),
                        stringResource(id = R.string.menu_debt_tab_credit)
                    )

                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isExpanded = maxWidth >= 840.dp
                        val compactDetailActive = !isExpanded && mIsDetailOpenOnCompact && selectedDetail != null
                        var overflowOpen by remember { mutableStateOf(false) }

                        ExpressiveScaffold(
                            title = if (compactDetailActive) {
                                stringResource(id = R.string.title_fragment_item_debt)
                            } else {
                                stringResource(id = R.string.menu_debt)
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
                                    DebtDetailActionButtons(
                                        debt = selectedDetail,
                                        onShowTransactions = { openTransactions(selectedDetail.id) },
                                        onToggleArchive = {
                                            mDialogState = DebtDialogState.ConfirmArchive(
                                                id = selectedDetail.id,
                                                archive = !selectedDetail.archived
                                            )
                                        },
                                        onEdit = { openEditDebt(selectedDetail.id) },
                                        onDelete = {
                                            mDialogState = DebtDialogState.ConfirmDelete(selectedDetail.id)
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
                                    Box {
                                        IconButton(
                                            onClick = { overflowOpen = true },
                                            shapes = IconButtonDefaults.shapes()
                                        ) {
                                            Icon(
                                                imageVector = MoreVertIcon,
                                                contentDescription = null
                                            )
                                        }
                                        DropdownMenu(
                                            expanded = overflowOpen,
                                            onDismissRequest = { overflowOpen = false }
                                        ) {
                                            DropdownMenuItem(
                                                text = {
                                                    Text(stringResource(id = R.string.menu_action_show_finished_only))
                                                },
                                                trailingIcon = {
                                                    if (mFinishedOnly) {
                                                        Icon(
                                                            painter = painterResource(id = R.drawable.ic_check_black_24dp),
                                                            contentDescription = null
                                                        )
                                                    }
                                                },
                                                onClick = {
                                                    overflowOpen = false
                                                    val next = !mFinishedOnly
                                                    mFinishedOnly = next
                                                    PreferenceManager.setDebtFinishedOnlyEnabled(next)
                                                    restartLoaders()
                                                }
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
                                            if (mSelectedTab != index) {
                                                mSelectedTab = index
                                                mSelectedDebtId = 0L
                                                mIsDetailOpenOnCompact = false
                                                mIsLoading = true
                                                restartDebtLoader()
                                            }
                                        },
                                        isDark = mTheme.isDark
                                    )
                                }
                            },
                            floatingActionButton = {
                                if (!compactDetailActive) {
                                    ExpressiveFloatingActionButton(
                                        onClick = { openNewDebt(activeType) },
                                        contentDescription = stringResource(id = R.string.menu_debt)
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
                                    DebtListPane(
                                        data = mDebtData,
                                        debtType = activeType,
                                        finishedOnly = mFinishedOnly,
                                        isLoading = mIsLoading,
                                        appearance = appearance,
                                        selectedDebtId = if (isExpanded) mSelectedDebtId else 0L,
                                        bottomPadding = if (isExpanded) 16.dp else 88.dp + bottomInset,
                                        onDebtClick = { id ->
                                            mSelectedDebtId = id
                                            mIsDetailOpenOnCompact = true
                                        },
                                        onQuickAction = { id, debtAction ->
                                            launchDebtTransaction(id, debtAction)
                                        },
                                        modifier = listModifier
                                    )
                                },
                                detailPane = { detailModifier ->
                                    if (selectedDetail != null) {
                                        DebtDetailPane(
                                            debt = selectedDetail,
                                            appearance = appearance,
                                            showTopActions = isExpanded,
                                            bottomPadding = if (isExpanded) 16.dp else 24.dp + bottomInset,
                                            onShowTransactions = { openTransactions(selectedDetail.id) },
                                            onToggleArchive = {
                                                mDialogState = DebtDialogState.ConfirmArchive(
                                                    id = selectedDetail.id,
                                                    archive = !selectedDetail.archived
                                                )
                                            },
                                            onEdit = { openEditDebt(selectedDetail.id) },
                                            onDelete = {
                                                mDialogState = DebtDialogState.ConfirmDelete(selectedDetail.id)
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
                            DebtDialogState.None -> Unit
                            is DebtDialogState.ConfirmArchive -> {
                                ExpressiveConfirmDialog(
                                    title = stringResource(id = R.string.title_warning),
                                    message = stringResource(
                                        id = if (dialog.archive) {
                                            R.string.message_action_archive_debt
                                        } else {
                                            R.string.message_action_unarchive_debt
                                        }
                                    ),
                                    confirmText = stringResource(id = android.R.string.ok),
                                    onConfirm = { setDebtArchived(dialog.id, dialog.archive) },
                                    onDismiss = { mDialogState = DebtDialogState.None }
                                )
                            }
                            is DebtDialogState.ConfirmDelete -> {
                                ExpressiveConfirmDialog(
                                    title = stringResource(id = R.string.title_warning),
                                    message = stringResource(id = R.string.message_delete_debt),
                                    confirmText = stringResource(id = android.R.string.ok),
                                    isDestructive = true,
                                    onConfirm = { deleteDebt(dialog.id) },
                                    onDismiss = { mDialogState = DebtDialogState.None }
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
        outState.putLong(SS_SELECTED_DEBT_ID, mSelectedDebtId)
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
        LoaderManager.getInstance(this).restartLoader(LOADER_DEBTS, null, debtCallbacks)
        LoaderManager.getInstance(this).restartLoader(LOADER_WALLETS, null, walletCallbacks)
    }

    private fun restartDebtLoader() {
        if (!isAdded) {
            return
        }
        LoaderManager.getInstance(this).restartLoader(LOADER_DEBTS, null, debtCallbacks)
    }

    private fun openNewDebt(debtType: Contract.DebtType) {
        val intent = Intent(requireContext(), NewEditDebtActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
            putExtra(NewEditDebtActivity.TYPE, debtType)
        }
        startActivity(intent)
    }

    private fun openEditDebt(id: Long) {
        val intent = Intent(requireContext(), NewEditDebtActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.EDIT_ITEM)
            putExtra(NewEditItemActivity.ID, id)
        }
        startActivity(intent)
    }

    private fun openTransactions(id: Long) {
        val intent = Intent(requireContext(), TransactionListActivity::class.java).apply {
            putExtra(TransactionListActivity.DEBT_ID, id)
        }
        startActivity(intent)
    }

    private fun launchDebtTransaction(debtId: Long, action: Int) {
        val intent = Intent(requireContext(), NewEditTransactionActivity::class.java).apply {
            putExtra(NewEditTransactionActivity.TYPE, NewEditTransactionActivity.TYPE_DEBT)
            putExtra(NewEditTransactionActivity.DEBT_ID, debtId)
            putExtra(NewEditTransactionActivity.DEBT_ACTION, action)
        }
        startActivity(intent)
    }

    private fun setDebtArchived(id: Long, archived: Boolean) {
        mDialogState = DebtDialogState.None
        val resolver = requireContext().applicationContext.contentResolver
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_DEBTS, id)
        sBackgroundExecutor.execute {
            val values = ContentValues().apply {
                put(Contract.Debt.ARCHIVED, archived)
            }
            resolver.update(uri, values, null, null)
            sMainHandler.post { restartDebtLoader() }
        }
    }

    private fun deleteDebt(id: Long) {
        mDialogState = DebtDialogState.None
        val resolver = requireContext().applicationContext.contentResolver
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_DEBTS, id)
        sBackgroundExecutor.execute {
            resolver.delete(uri, null, null)
            sMainHandler.post {
                if (!isAdded) {
                    return@post
                }
                mIsDetailOpenOnCompact = false
                if (mSelectedDebtId == id) {
                    mSelectedDebtId = 0L
                }
                restartDebtLoader()
            }
        }
    }

    private val debtCallbacks = object : LoaderManager.LoaderCallbacks<DebtTabUiData> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<DebtTabUiData> {
            val activeType = if (mSelectedTab == 0) Contract.DebtType.DEBT else Contract.DebtType.CREDIT
            val finishedOnly = mFinishedOnly
            val walletId = mCurrentWalletId
            return ObservingAsyncLoader(
                context = requireContext(),
                uris = listOf(DataContentProvider.CONTENT_DEBTS, DataContentProvider.CONTENT_TRANSACTIONS)
            ) { loadDebts(requireContext(), activeType, finishedOnly, walletId) }
        }

        override fun onLoadFinished(loader: Loader<DebtTabUiData>, data: DebtTabUiData?) {
            mDebtData = data ?: DebtTabUiData()
            mIsLoading = false
        }

        override fun onLoaderReset(loader: Loader<DebtTabUiData>) = Unit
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

    private fun loadDebts(
        context: Context,
        debtType: Contract.DebtType,
        finishedOnly: Boolean,
        currentWallet: Long
    ): DebtTabUiData {
        val resolver = context.contentResolver
        val formatter = MoneyFormatter.getInstance()
        val projection = arrayOf(
            Contract.Debt.ID,
            Contract.Debt.TYPE,
            Contract.Debt.ICON,
            Contract.Debt.DESCRIPTION,
            Contract.Debt.MONEY,
            Contract.Debt.START_MONEY,
            Contract.Debt.PROGRESS,
            Contract.Debt.WALLET_CURRENCY,
            Contract.Debt.DATE,
            Contract.Debt.EXPIRATION_DATE,
            Contract.Debt.WALLET_NAME,
            Contract.Debt.PLACE_NAME,
            Contract.Debt.NOTE,
            Contract.Debt.ARCHIVED,
            "${DebtHeaderCursor.SQL_IS_SETTLED} AS ${DebtHeaderCursor.COLUMN_IS_SETTLED}"
        )
        var selection: String
        val selectionArgs: Array<String>?
        if (currentWallet == PreferenceManager.TOTAL_WALLET_ID) {
            selection = "${Contract.Debt.WALLET_COUNT_IN_TOTAL} = 1"
            selectionArgs = null
        } else {
            selection = "${Contract.Debt.WALLET_ID} = ?"
            selectionArgs = arrayOf(currentWallet.toString())
        }
        selection += " AND ${Contract.Debt.TYPE} = ${debtType.value}"
        if (finishedOnly) {
            selection += " AND ${DebtHeaderCursor.SQL_IS_SETTLED} = 1"
        }
        val sortOrder = "${DebtHeaderCursor.COLUMN_IS_SETTLED} ASC, ${Contract.Debt.DATE} DESC"

        val activeRows = ArrayList<DebtRowUi>()
        val finishedRows = ArrayList<DebtRowUi>()
        val activeMoneySum = Money()

        resolver.query(
            DataContentProvider.CONTENT_DEBTS,
            projection,
            selection,
            selectionArgs,
            sortOrder
        )?.use { cursor ->
            val idxId = cursor.getColumnIndexOrThrow(Contract.Debt.ID)
            val idxType = cursor.getColumnIndexOrThrow(Contract.Debt.TYPE)
            val idxIcon = cursor.getColumnIndexOrThrow(Contract.Debt.ICON)
            val idxDesc = cursor.getColumnIndexOrThrow(Contract.Debt.DESCRIPTION)
            val idxMoney = cursor.getColumnIndexOrThrow(Contract.Debt.MONEY)
            val idxStartMoney = cursor.getColumnIndexOrThrow(Contract.Debt.START_MONEY)
            val idxProgress = cursor.getColumnIndexOrThrow(Contract.Debt.PROGRESS)
            val idxCurrency = cursor.getColumnIndexOrThrow(Contract.Debt.WALLET_CURRENCY)
            val idxDate = cursor.getColumnIndexOrThrow(Contract.Debt.DATE)
            val idxExp = cursor.getColumnIndexOrThrow(Contract.Debt.EXPIRATION_DATE)
            val idxWallet = cursor.getColumnIndexOrThrow(Contract.Debt.WALLET_NAME)
            val idxPlace = cursor.getColumnIndexOrThrow(Contract.Debt.PLACE_NAME)
            val idxNote = cursor.getColumnIndexOrThrow(Contract.Debt.NOTE)
            val idxArchived = cursor.getColumnIndexOrThrow(Contract.Debt.ARCHIVED)
            val idxSettled = cursor.getColumnIndexOrThrow(DebtHeaderCursor.COLUMN_IS_SETTLED)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idxId)
                val currencyIso = cursor.getString(idxCurrency)
                val currency = if (currencyIso != null) CurrencyManager.getCurrency(currencyIso) else null
                val target = cursor.getLong(idxMoney)
                val startMoney = cursor.getLong(idxStartMoney)
                val progress = abs(cursor.getLong(idxProgress))
                val settled = cursor.getInt(idxSettled) == 1
                val archived = cursor.getInt(idxArchived) == 1
                val ratio = if (target > 0L) (progress.toFloat() / target.toFloat()).coerceIn(0f, 1f) else 1f
                val remaining = abs(target - progress)
                val progressLabel = if (progress < target) {
                    val diff = formatter.getNotTintedString(currency, remaining)
                    context.getString(R.string.relative_string_money_to_settle_debt, diff)
                } else {
                    context.getString(R.string.relative_string_debt_completed)
                }
                val rawDate = cursor.getString(idxDate)
                val parsedDate: Date? = if (!rawDate.isNullOrBlank()) DateUtils.getDateFromSQLDateString(rawDate) else null
                val rawExp = cursor.getString(idxExp)
                val expDate: Date? = if (!rawExp.isNullOrBlank()) DateUtils.getDateFromSQLDateString(rawExp) else null
                val expirationLabel = expDate?.let { d ->
                    val formatted = DateFormatter.getFormattedDate(d)
                    val res = if (d.time <= System.currentTimeMillis()) {
                        R.string.relative_string_ended_on
                    } else {
                        R.string.relative_string_will_expire_on
                    }
                    context.getString(res, formatted)
                }
                val peopleNames = queryDebtPeopleNames(context, id)
                val row = DebtRowUi(
                    id = id,
                    type = Contract.DebtType.fromValue(cursor.getInt(idxType)) ?: debtType,
                    icon = IconLoader.parse(cursor.getString(idxIcon)),
                    description = cursor.getString(idxDesc).orEmpty(),
                    currency = currency,
                    money = target,
                    startMoney = startMoney,
                    progress = progress,
                    moneyFormatted = formatter.getNotTintedString(currency, target, MoneyFormatter.CurrencyMode.ALWAYS_HIDDEN),
                    currencySymbol = currency?.symbol ?: "?",
                    progressRatio = ratio,
                    progressLabel = progressLabel,
                    expirationLabel = expirationLabel,
                    expirationDetailFormatted = expDate?.let { DateFormatter.getFormattedDate(it) },
                    dateFormatted = parsedDate?.let { DateFormatter.getFormattedDate(it) },
                    walletName = cursor.getString(idxWallet),
                    placeName = if (cursor.isNull(idxPlace)) null else cursor.getString(idxPlace),
                    peopleNames = peopleNames,
                    note = if (cursor.isNull(idxNote)) null else cursor.getString(idxNote),
                    archived = archived,
                    settled = settled,
                    showInFullAction = progress < target
                )
                if (settled) {
                    finishedRows.add(row)
                } else {
                    activeRows.add(row)
                    if (currencyIso != null) {
                        activeMoneySum.addMoney(currencyIso, max(0L, abs(target) - abs(progress)))
                    }
                }
            }
        }
        return DebtTabUiData(
            activeRows = activeRows,
            finishedRows = finishedRows,
            activeTotalFormatted = formatter.getNotTintedString(activeMoneySum)
        )
    }

    private fun queryDebtPeopleNames(context: Context, debtId: Long): String? {
        val uri = Uri.withAppendedPath(
            ContentUris.withAppendedId(DataContentProvider.CONTENT_DEBTS, debtId),
            "people"
        )
        val names = ArrayList<String>()
        context.contentResolver.query(uri, arrayOf("*"), null, null, null)?.use { cursor ->
            val idxName = cursor.getColumnIndex(Contract.Person.NAME)
            if (idxName != -1) {
                while (cursor.moveToNext()) {
                    cursor.getString(idxName)?.takeIf { it.isNotBlank() }?.let { names.add(it) }
                }
            }
        }
        return if (names.isEmpty()) null else names.joinToString(", ")
    }

    companion object {
        private const val LOADER_DEBTS = 6911
        private const val LOADER_WALLETS = 6912
        private const val SS_SELECTED_TAB = "DebtMultiPanel::SelectedTab"
        private const val SS_SELECTED_DEBT_ID = "DebtMultiPanel::SelectedDebtId"
        private const val SS_DETAIL_OPEN = "DebtMultiPanel::DetailOpen"

        private val sBackgroundExecutor: Executor = Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "DebtWorker")
        }
        private val sMainHandler = Handler(Looper.getMainLooper())
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DebtListPane(
    data: DebtTabUiData,
    debtType: Contract.DebtType,
    finishedOnly: Boolean,
    isLoading: Boolean,
    appearance: FinancialAppearanceConfig,
    selectedDebtId: Long,
    bottomPadding: Dp,
    onDebtClick: (Long) -> Unit,
    onQuickAction: (Long, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEmpty = data.activeRows.isEmpty() && data.finishedRows.isEmpty()
    when {
        isLoading && isEmpty -> {
            ExpressiveLoadingState(modifier = modifier.padding(bottom = bottomPadding))
        }
        isEmpty -> {
            ExpressiveEmptyState(
                message = stringResource(
                    id = if (finishedOnly) R.string.message_no_finished_debt_found else R.string.message_no_debt_found
                ),
                iconRes = R.drawable.ic_debt_24dp,
                modifier = modifier.padding(bottom = bottomPadding)
            )
        }
        else -> {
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
                if (data.activeRows.isNotEmpty()) {
                    item(key = "debt_header_active") {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(
                                    id = if (debtType == Contract.DebtType.DEBT) {
                                        R.string.header_debts_to_pay
                                    } else {
                                        R.string.header_debts_to_receive
                                    }
                                ),
                                style = MaterialTheme.typography.labelLargeEmphasized,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = data.activeTotalFormatted,
                                fontFamily = GoogleSansCodeFontFamily,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    itemsIndexed(data.activeRows, key = { _, item -> "debt_active_${item.id}" }) { index, debt ->
                        DebtRowCard(
                            debt = debt,
                            appearance = appearance,
                            selected = selectedDebtId > 0L && selectedDebtId == debt.id,
                            shape = expressiveSegmentedShape(index, data.activeRows.size),
                            onClick = { onDebtClick(debt.id) },
                            onQuickAction = { action -> onQuickAction(debt.id, action) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
                if (data.finishedRows.isNotEmpty()) {
                    item(key = "debt_header_finished") {
                        Spacer(modifier = Modifier.height(if (data.activeRows.isNotEmpty()) 12.dp else 0.dp))
                        ExpressiveSectionHeader(title = stringResource(id = R.string.header_debts_finished))
                    }
                    itemsIndexed(data.finishedRows, key = { _, item -> "debt_fin_${item.id}" }) { index, debt ->
                        DebtRowCard(
                            debt = debt,
                            appearance = appearance,
                            selected = selectedDebtId > 0L && selectedDebtId == debt.id,
                            shape = expressiveSegmentedShape(index, data.finishedRows.size),
                            onClick = { onDebtClick(debt.id) },
                            onQuickAction = { action -> onQuickAction(debt.id, action) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DebtRowCard(
    debt: DebtRowUi,
    appearance: FinancialAppearanceConfig,
    selected: Boolean,
    shape: Shape,
    onClick: () -> Unit,
    onQuickAction: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val semanticColors = LocalCashLedgerColors.current
    val itemSurface = if (selected) {
        colorScheme.secondaryContainer
    } else {
        segmentedListItemColor(colorScheme, appearance.isDark)
    }
    val isCredit = debt.type == Contract.DebtType.CREDIT
    val rawFlowColor = if (isCredit) {
        appearance.customIncomeColor ?: semanticColors.incomeColor
    } else {
        appearance.customExpenseColor ?: semanticColors.expenseColor
    }
    val amountColor = ensureReadableColor(rawFlowColor, itemSurface, isIncome = isCredit)

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .expressivePressScale(),
        shape = shape,
        color = itemSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CategoryAvatar(
                    icon = debt.icon,
                    size = 44.dp,
                    containerSurface = itemSurface,
                    isDarkSurface = appearance.isDark
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = debt.description.ifBlank { stringResource(id = R.string.title_fragment_item_debt) },
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!debt.placeName.isNullOrBlank()) {
                        Text(
                            text = debt.placeName,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Text(
                    text = MoneyFormatter.getInstance().getNotTintedString(debt.currency, debt.money),
                    fontFamily = GoogleSansCodeFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = amountColor,
                    maxLines = 1
                )
            }

            LinearProgressIndicator(
                progress = { debt.progressRatio },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = amountColor,
                trackColor = colorScheme.surfaceContainerHighest,
                strokeCap = StrokeCap.Round
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = debt.progressLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (!debt.expirationLabel.isNullOrBlank()) {
                    Text(
                        text = debt.expirationLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!debt.archived) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (debt.type == Contract.DebtType.DEBT) {
                        FilledTonalButton(
                            onClick = { onQuickAction(NewEditTransactionActivity.DEBT_PAY) },
                            shapes = ButtonDefaults.shapes()
                        ) {
                            Text(text = stringResource(id = R.string.action_pay_debt))
                        }
                        if (debt.showInFullAction) {
                            Button(
                                onClick = { onQuickAction(NewEditTransactionActivity.DEBT_PAY_IN_FULL) },
                                shapes = ButtonDefaults.shapes()
                            ) {
                                Text(text = stringResource(id = R.string.action_pay_debt_in_full))
                            }
                        }
                    } else {
                        FilledTonalButton(
                            onClick = { onQuickAction(NewEditTransactionActivity.DEBT_RECEIVE) },
                            shapes = ButtonDefaults.shapes()
                        ) {
                            Text(text = stringResource(id = R.string.action_receive_debt))
                        }
                        if (debt.showInFullAction) {
                            Button(
                                onClick = { onQuickAction(NewEditTransactionActivity.DEBT_RECEIVE_IN_FULL) },
                                shapes = ButtonDefaults.shapes()
                            ) {
                                Text(text = stringResource(id = R.string.action_receive_debt_in_full))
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
private fun DebtDetailActionButtons(
    debt: DebtRowUi,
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
                id = if (debt.archived) R.drawable.ic_unarchive_black_24dp else R.drawable.ic_archive_black_24dp
            ),
            contentDescription = stringResource(
                id = if (debt.archived) R.string.menu_action_unarchive_item else R.string.menu_action_archive_item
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
private fun DebtDetailPane(
    debt: DebtRowUi,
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
                DebtDetailActionButtons(
                    debt = debt,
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
                    icon = debt.icon,
                    size = 56.dp,
                    containerSurface = cardColor,
                    isDarkSurface = appearance.isDark
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${debt.currencySymbol} ${debt.moneyFormatted}",
                        fontFamily = GoogleSansCodeFontFamily,
                        style = MaterialTheme.typography.headlineSmallEmphasized,
                        color = colorScheme.onSurface
                    )
                    if (debt.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = debt.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = debt.progressLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.primary
                    )
                }
            }
        }

        val fields = buildList<Pair<String, String>> {
            if (debt.startMoney > 0L) {
                val paidLabel = stringResource(
                    id = if (debt.type == Contract.DebtType.DEBT) {
                        R.string.hint_debt_already_paid
                    } else {
                        R.string.hint_credit_already_received
                    }
                )
                val paidValue = MoneyFormatter.getInstance().getNotTintedString(debt.currency, debt.startMoney)
                add(paidLabel to paidValue)
            }
            debt.dateFormatted?.let { add(stringResource(id = R.string.hint_date) to it) }
            debt.expirationDetailFormatted?.let { add(stringResource(id = R.string.hint_expiration_date) to it) }
            debt.walletName?.takeIf { it.isNotBlank() }?.let { add(stringResource(id = R.string.hint_wallet) to it) }
            debt.peopleNames?.takeIf { it.isNotBlank() }?.let { add(stringResource(id = R.string.hint_people) to it) }
            debt.placeName?.takeIf { it.isNotBlank() }?.let { add(stringResource(id = R.string.hint_place) to it) }
            debt.note?.takeIf { it.isNotBlank() }?.let { add(stringResource(id = R.string.hint_note) to it) }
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
    }
}
