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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.oriondev.moneywallet.model.Icon as MoneyWalletIcon
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.preference.CurrentWalletController
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity
import com.oriondev.moneywallet.ui.activity.NewEditTransactionActivity
import com.oriondev.moneywallet.ui.activity.NewEditTransactionModelActivity
import com.oriondev.moneywallet.ui.activity.NewEditTransferActivity
import com.oriondev.moneywallet.ui.activity.NewEditTransferModelActivity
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
import com.oriondev.moneywallet.utils.IconLoader
import com.oriondev.moneywallet.utils.MoneyFormatter
import kotlinx.coroutines.launch
import java.util.concurrent.Executor
import java.util.concurrent.Executors

@Immutable
private data class ModelRowUi(
    val id: Long,
    val isTransfer: Boolean,
    val title: String,
    val subtitle: String,
    val icon: MoneyWalletIcon?,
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
    val eventName: String?,
    val placeName: String?,
    val note: String?,
    val confirmed: Boolean,
    val countInTotal: Boolean
)

/**
 * Transaction & Transfer Models screen implemented exclusively in Jetpack Compose with Material Design 3 Expressive.
 */
class ModelMultiPanelViewPagerFragment :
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

    private var mSelectedTab by mutableIntStateOf(0) // 0 = Transaction models, 1 = Transfer models
    private var mTxModels by mutableStateOf<List<ModelRowUi>>(emptyList())
    private var mTransferModels by mutableStateOf<List<ModelRowUi>>(emptyList())
    private var mIsLoading by mutableStateOf(true)
    private var mSelectedId by mutableLongStateOf(0L)
    private var mSelectedIsTransfer by mutableStateOf(false)
    private var mIsDetailOpenOnCompact by mutableStateOf(false)
    private var mShowWalletSelector by mutableStateOf(false)
    private var mDeleteTarget by mutableStateOf<ModelRowUi?>(null)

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
                    val visibleRows = if (mSelectedTab == 0) mTxModels else mTransferModels
                    val selectedDetail = if (mSelectedIsTransfer) {
                        mTransferModels.firstOrNull { it.id == mSelectedId }
                    } else {
                        mTxModels.firstOrNull { it.id == mSelectedId }
                    }
                    val tabs = listOf(
                        stringResource(id = R.string.menu_model_tab_transactions),
                        stringResource(id = R.string.menu_model_tab_transfers)
                    )
                    val snackbarHostState = remember { SnackbarHostState() }
                    val scope = rememberCoroutineScope()
                    val undoLabel = stringResource(id = R.string.action_undo)
                    val txAddedText = stringResource(id = R.string.snackbar_message_model_transaction_added)
                    val transferAddedText = stringResource(id = R.string.snackbar_message_model_transfer_added)
                    val txRemovedText = stringResource(id = R.string.snackbar_message_model_transaction_removed)
                    val transferRemovedText = stringResource(id = R.string.snackbar_message_model_transfer_removed)

                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isExpanded = maxWidth >= 840.dp
                        val compactDetailActive = !isExpanded && mIsDetailOpenOnCompact && selectedDetail != null

                        Box(modifier = Modifier.fillMaxSize()) {
                            ExpressiveScaffold(
                                title = if (compactDetailActive) {
                                    stringResource(id = R.string.title_fragment_item_model)
                                } else {
                                    stringResource(id = R.string.menu_models)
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
                                        ModelDetailActionButtons(
                                            onEdit = { openEditModel(selectedDetail) },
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
                                            onClick = { openNewModel(isTransfer = mSelectedTab == 1) },
                                            contentDescription = stringResource(id = R.string.menu_models)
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
                                        ModelListPane(
                                            rows = visibleRows,
                                            isLoading = mIsLoading,
                                            appearance = appearance,
                                            selectedKey = if (isExpanded && selectedDetail != null) {
                                                "${selectedDetail.isTransfer}_${selectedDetail.id}"
                                            } else {
                                                ""
                                            },
                                            bottomPadding = if (isExpanded) 16.dp else 88.dp + bottomInset,
                                            onModelClick = { item ->
                                                mSelectedId = item.id
                                                mSelectedIsTransfer = item.isTransfer
                                                mIsDetailOpenOnCompact = true
                                            },
                                            onQuickAdd = { item ->
                                                val createdUri = insertFromModel(item)
                                                if (createdUri != null) {
                                                    val addedMsg = if (item.isTransfer) transferAddedText else txAddedText
                                                    val removedMsg = if (item.isTransfer) transferRemovedText else txRemovedText
                                                    scope.launch {
                                                        val res = snackbarHostState.showSnackbar(
                                                            message = addedMsg,
                                                            actionLabel = undoLabel
                                                        )
                                                        if (res == SnackbarResult.ActionPerformed) {
                                                            undoInsertedModelItem(createdUri)
                                                            snackbarHostState.showSnackbar(removedMsg)
                                                        }
                                                    }
                                                }
                                            },
                                            onQuickEditBeforeAdd = { item -> openCreateFromModel(item) },
                                            modifier = listModifier
                                        )
                                    },
                                    detailPane = { detailModifier ->
                                        if (selectedDetail != null) {
                                            ModelDetailPane(
                                                item = selectedDetail,
                                                isDark = mTheme.isDark,
                                                showTopActions = isExpanded,
                                                bottomPadding = if (isExpanded) 16.dp else 24.dp + bottomInset,
                                                onEdit = { openEditModel(selectedDetail) },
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

                            SnackbarHost(
                                hostState = snackbarHostState,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 84.dp)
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
                                        R.string.message_delete_transfer_model
                                    } else {
                                        R.string.message_delete_transaction_model
                                    }
                                ),
                                confirmText = stringResource(id = android.R.string.ok),
                                isDestructive = true,
                                onConfirm = { deleteModel(target) },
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
        LoaderManager.getInstance(this).restartLoader(LOADER_MODELS, null, modelCallbacks)
        LoaderManager.getInstance(this).restartLoader(LOADER_WALLETS, null, walletCallbacks)
    }

    private fun openNewModel(isTransfer: Boolean) {
        val target = if (isTransfer) {
            NewEditTransferModelActivity::class.java
        } else {
            NewEditTransactionModelActivity::class.java
        }
        val intent = Intent(requireContext(), target).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
        }
        startActivity(intent)
    }

    private fun openEditModel(item: ModelRowUi) {
        val target = if (item.isTransfer) {
            NewEditTransferModelActivity::class.java
        } else {
            NewEditTransactionModelActivity::class.java
        }
        val intent = Intent(requireContext(), target).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.EDIT_ITEM)
            putExtra(NewEditItemActivity.ID, item.id)
        }
        startActivity(intent)
    }

    private fun openCreateFromModel(item: ModelRowUi) {
        val intent = if (item.isTransfer) {
            Intent(requireContext(), NewEditTransferActivity::class.java).apply {
                putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
                putExtra(NewEditTransferActivity.TYPE, NewEditTransferActivity.TYPE_MODEL)
                putExtra(NewEditTransferActivity.MODEL_ID, item.id)
            }
        } else {
            Intent(requireContext(), NewEditTransactionActivity::class.java).apply {
                putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
                putExtra(NewEditTransactionActivity.TYPE, NewEditTransactionActivity.TYPE_MODEL)
                putExtra(NewEditTransactionActivity.MODEL_ID, item.id)
            }
        }
        startActivity(intent)
    }

    private fun insertFromModel(item: ModelRowUi): Uri? {
        return if (item.isTransfer) {
            NewEditTransferActivity.insertTransferFromModel(requireContext(), item.id)
        } else {
            NewEditTransactionActivity.insertTransactionFromModel(requireContext(), item.id)
        }
    }

    @Suppress("UNUSED_PARAMETER")
    fun onTransactionAdded(uri: Uri) {
        context?.let { ctx ->
            android.widget.Toast.makeText(
                ctx,
                R.string.snackbar_message_model_transaction_added,
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }

    @Suppress("UNUSED_PARAMETER")
    fun onTransferAdded(uri: Uri) {
        context?.let { ctx ->
            android.widget.Toast.makeText(
                ctx,
                R.string.snackbar_message_model_transfer_added,
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun undoInsertedModelItem(uri: Uri) {
        val resolver = requireContext().applicationContext.contentResolver
        sBackgroundExecutor.execute {
            resolver.delete(uri, null, null)
        }
    }

    private fun deleteModel(item: ModelRowUi) {
        mDeleteTarget = null
        val appContext = requireContext().applicationContext
        val baseUri = if (item.isTransfer) {
            DataContentProvider.CONTENT_TRANSFER_MODELS
        } else {
            DataContentProvider.CONTENT_TRANSACTION_MODELS
        }
        val uri = ContentUris.withAppendedId(baseUri, item.id)
        sBackgroundExecutor.execute {
            appContext.contentResolver.delete(uri, null, null)
            sMainHandler.post {
                if (!isAdded) {
                    return@post
                }
                mIsDetailOpenOnCompact = false
                if (mSelectedId == item.id && mSelectedIsTransfer == item.isTransfer) {
                    mSelectedId = 0L
                }
                LoaderManager.getInstance(this).restartLoader(LOADER_MODELS, null, modelCallbacks)
            }
        }
    }

    private val modelCallbacks = object : LoaderManager.LoaderCallbacks<Pair<List<ModelRowUi>, List<ModelRowUi>>> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<Pair<List<ModelRowUi>, List<ModelRowUi>>> {
            val walletId = mCurrentWalletId
            return ObservingAsyncLoader(
                context = requireContext(),
                uris = listOf(
                    DataContentProvider.CONTENT_TRANSACTION_MODELS,
                    DataContentProvider.CONTENT_TRANSFER_MODELS
                )
            ) {
                val txModels = loadTransactionModels(requireContext(), walletId)
                val transferModels = loadTransferModels(requireContext(), walletId)
                txModels to transferModels
            }
        }

        override fun onLoadFinished(
            loader: Loader<Pair<List<ModelRowUi>, List<ModelRowUi>>>,
            data: Pair<List<ModelRowUi>, List<ModelRowUi>>?
        ) {
            mTxModels = data?.first ?: emptyList()
            mTransferModels = data?.second ?: emptyList()
            mIsLoading = false
        }

        override fun onLoaderReset(loader: Loader<Pair<List<ModelRowUi>, List<ModelRowUi>>>) = Unit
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

    private fun loadTransactionModels(context: Context, currentWallet: Long): List<ModelRowUi> {
        val formatter = MoneyFormatter.getInstance()
        val selection: String
        val arguments: Array<String>?
        if (currentWallet == PreferenceManager.TOTAL_WALLET_ID) {
            selection = "${Contract.TransactionModel.WALLET_COUNT_IN_TOTAL} = 1"
            arguments = null
        } else {
            selection = "${Contract.TransactionModel.WALLET_ID} = ?"
            arguments = arrayOf(currentWallet.toString())
        }
        val out = ArrayList<ModelRowUi>()
        context.contentResolver.query(
            DataContentProvider.CONTENT_TRANSACTION_MODELS,
            null,
            selection,
            arguments,
            null
        )?.use { cursor ->
            val idxId = cursor.getColumnIndexOrThrow(Contract.TransactionModel.ID)
            val idxCatName = cursor.getColumnIndexOrThrow(Contract.TransactionModel.CATEGORY_NAME)
            val idxCatIcon = cursor.getColumnIndexOrThrow(Contract.TransactionModel.CATEGORY_ICON)
            val idxIso = cursor.getColumnIndexOrThrow(Contract.TransactionModel.WALLET_CURRENCY)
            val idxWalletName = cursor.getColumnIndexOrThrow(Contract.TransactionModel.WALLET_NAME)
            val idxDirection = cursor.getColumnIndexOrThrow(Contract.TransactionModel.DIRECTION)
            val idxMoney = cursor.getColumnIndexOrThrow(Contract.TransactionModel.MONEY)
            val idxDesc = cursor.getColumnIndexOrThrow(Contract.TransactionModel.DESCRIPTION)
            val idxEvent = cursor.getColumnIndexOrThrow(Contract.TransactionModel.EVENT_NAME)
            val idxPlace = cursor.getColumnIndexOrThrow(Contract.TransactionModel.PLACE_NAME)
            val idxNote = cursor.getColumnIndexOrThrow(Contract.TransactionModel.NOTE)
            val idxConfirmed = cursor.getColumnIndexOrThrow(Contract.TransactionModel.CONFIRMED)
            val idxCountInTotal = cursor.getColumnIndexOrThrow(Contract.TransactionModel.COUNT_IN_TOTAL)

            while (cursor.moveToNext()) {
                val iso = cursor.getString(idxIso)
                val currency = if (iso != null) CurrencyManager.getCurrency(iso) else null
                val money = cursor.getLong(idxMoney)
                val catName = cursor.getString(idxCatName).orEmpty()
                val desc = cursor.getString(idxDesc)
                out.add(
                    ModelRowUi(
                        id = cursor.getLong(idxId),
                        isTransfer = false,
                        title = catName,
                        subtitle = desc.orEmpty(),
                        icon = IconLoader.parse(cursor.getString(idxCatIcon)),
                        amountFormatted = formatter.getNotTintedString(currency, money),
                        detailAmountHiddenCurrency = formatter.getNotTintedString(
                            currency,
                            money,
                            MoneyFormatter.CurrencyMode.ALWAYS_HIDDEN
                        ),
                        currencySymbol = currency?.symbol ?: "?",
                        isIncome = cursor.getInt(idxDirection) == Contract.Direction.INCOME,
                        description = desc,
                        categoryName = catName,
                        walletName = cursor.getString(idxWalletName),
                        walletFromName = null,
                        walletToName = null,
                        taxFormatted = null,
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

    private fun loadTransferModels(context: Context, currentWallet: Long): List<ModelRowUi> {
        val formatter = MoneyFormatter.getInstance()
        val selection: String
        val arguments: Array<String>?
        if (currentWallet == PreferenceManager.TOTAL_WALLET_ID) {
            selection = "${Contract.TransferModel.WALLET_FROM_COUNT_IN_TOTAL} = 1 OR " +
                "${Contract.TransferModel.WALLET_TO_COUNT_IN_TOTAL} = 1"
            arguments = null
        } else {
            selection = "${Contract.TransferModel.WALLET_FROM_ID} = ? OR " +
                "${Contract.TransferModel.WALLET_TO_ID} = ?"
            arguments = arrayOf(currentWallet.toString(), currentWallet.toString())
        }
        val out = ArrayList<ModelRowUi>()
        context.contentResolver.query(
            DataContentProvider.CONTENT_TRANSFER_MODELS,
            null,
            selection,
            arguments,
            null
        )?.use { cursor ->
            val idxId = cursor.getColumnIndexOrThrow(Contract.TransferModel.ID)
            val idxFromName = cursor.getColumnIndexOrThrow(Contract.TransferModel.WALLET_FROM_NAME)
            val idxFromIso = cursor.getColumnIndexOrThrow(Contract.TransferModel.WALLET_FROM_CURRENCY)
            val idxToName = cursor.getColumnIndexOrThrow(Contract.TransferModel.WALLET_TO_NAME)
            val idxToIcon = cursor.getColumnIndexOrThrow(Contract.TransferModel.WALLET_TO_ICON)
            val idxMoneyFrom = cursor.getColumnIndexOrThrow(Contract.TransferModel.MONEY_FROM)
            val idxTax = cursor.getColumnIndexOrThrow(Contract.TransferModel.MONEY_TAX)
            val idxDesc = cursor.getColumnIndexOrThrow(Contract.TransferModel.DESCRIPTION)
            val idxEvent = cursor.getColumnIndexOrThrow(Contract.TransferModel.EVENT_NAME)
            val idxPlace = cursor.getColumnIndexOrThrow(Contract.TransferModel.PLACE_NAME)
            val idxNote = cursor.getColumnIndexOrThrow(Contract.TransferModel.NOTE)
            val idxConfirmed = cursor.getColumnIndexOrThrow(Contract.TransferModel.CONFIRMED)
            val idxCountInTotal = cursor.getColumnIndexOrThrow(Contract.TransferModel.COUNT_IN_TOTAL)

            while (cursor.moveToNext()) {
                val iso = cursor.getString(idxFromIso)
                val currency = if (iso != null) CurrencyManager.getCurrency(iso) else null
                val moneyFrom = cursor.getLong(idxMoneyFrom)
                val tax = cursor.getLong(idxTax)
                val walletFrom = cursor.getString(idxFromName).orEmpty()
                val walletTo = cursor.getString(idxToName).orEmpty()
                out.add(
                    ModelRowUi(
                        id = cursor.getLong(idxId),
                        isTransfer = true,
                        title = context.getString(R.string.system_category_transfer),
                        subtitle = "$walletFrom -> $walletTo",
                        icon = IconLoader.parse(cursor.getString(idxToIcon)),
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

    companion object {
        private const val LOADER_MODELS = 6951
        private const val LOADER_WALLETS = 6952
        private const val SS_SELECTED_TAB = "ModelMultiPanel::SelectedTab"
        private const val SS_SELECTED_ID = "ModelMultiPanel::SelectedId"
        private const val SS_SELECTED_IS_TRANSFER = "ModelMultiPanel::SelectedIsTransfer"
        private const val SS_DETAIL_OPEN = "ModelMultiPanel::DetailOpen"

        private val sBackgroundExecutor: Executor = Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "ModelWorker")
        }
        private val sMainHandler = Handler(Looper.getMainLooper())
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ModelListPane(
    rows: List<ModelRowUi>,
    isLoading: Boolean,
    appearance: FinancialAppearanceConfig,
    selectedKey: String,
    bottomPadding: Dp,
    onModelClick: (ModelRowUi) -> Unit,
    onQuickAdd: (ModelRowUi) -> Unit,
    onQuickEditBeforeAdd: (ModelRowUi) -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        isLoading && rows.isEmpty() -> {
            ExpressiveLoadingState(modifier = modifier.padding(bottom = bottomPadding))
        }
        rows.isEmpty() -> {
            ExpressiveEmptyState(
                message = stringResource(id = R.string.message_no_model_found),
                iconRes = R.drawable.ic_bookmark_black_24dp,
                modifier = modifier.padding(bottom = bottomPadding)
            )
        }
        else -> {
            val colorScheme = MaterialTheme.colorScheme
            val semanticColors = LocalCashLedgerColors.current
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomPadding),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                itemsIndexed(rows, key = { _, item -> "model_${item.isTransfer}_${item.id}" }) { index, item ->
                    val selected = selectedKey == "${item.isTransfer}_${item.id}"
                    val itemSurface = if (selected) {
                        colorScheme.secondaryContainer
                    } else {
                        segmentedListItemColor(colorScheme, appearance.isDark)
                    }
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
                    Surface(
                        onClick = { onModelClick(item) },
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
                                    icon = item.icon,
                                    size = 40.dp,
                                    containerSurface = itemSurface,
                                    isDarkSurface = appearance.isDark
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleMediumEmphasized,
                                        color = colorScheme.onSurface
                                    )
                                    if (item.subtitle.isNotBlank()) {
                                        Text(
                                            text = item.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    text = item.amountFormatted,
                                    fontFamily = GoogleSansCodeFontFamily,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = amountColor,
                                    maxLines = 1
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onQuickAdd(item) },
                                    shapes = ButtonDefaults.shapes()
                                ) {
                                    Text(text = stringResource(id = R.string.action_add))
                                }
                                FilledTonalButton(
                                    onClick = { onQuickEditBeforeAdd(item) },
                                    shapes = ButtonDefaults.shapes()
                                ) {
                                    Text(text = stringResource(id = R.string.action_edit))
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
private fun ModelDetailActionButtons(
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
private fun ModelDetailPane(
    item: ModelRowUi,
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
                ModelDetailActionButtons(onEdit = onEdit, onDelete = onDelete)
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
