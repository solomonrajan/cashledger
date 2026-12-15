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
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.ContentObserver
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import androidx.loader.app.LoaderManager
import androidx.loader.content.Loader
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Icon
import com.oriondev.moneywallet.model.Money
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.database.SQLiteDataException
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity
import com.oriondev.moneywallet.ui.activity.NewEditWalletActivity
import com.oriondev.moneywallet.ui.activity.WalletSortActivity
import com.oriondev.moneywallet.ui.fragment.base.NavigableFragment
import com.oriondev.moneywallet.ui.screen.CategoryAvatar
import com.oriondev.moneywallet.ui.screen.FinancialAppearanceConfig
import com.oriondev.moneywallet.ui.screen.ObservingAsyncLoader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveConfirmDialog
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEmptyState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveFloatingActionButton
import com.oriondev.moneywallet.ui.screen.components.ExpressiveListRowCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveLoadingState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSectionHeader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveShapeBadge
import com.oriondev.moneywallet.ui.screen.components.ExpressiveTwoPaneBody
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.screen.rememberFinancialAppearanceConfig
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.GoogleSansCodeFontFamily
import com.oriondev.moneywallet.ui.theme.LocalCashLedgerColors
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.CurrencyManager
import com.oriondev.moneywallet.utils.IconLoader
import com.oriondev.moneywallet.utils.MoneyFormatter

@Immutable
private data class WalletManageRowUi(
    val id: Long,
    val name: String,
    val icon: Icon?,
    val currencyName: String,
    val currencyIso: String,
    val startBalanceFormatted: String,
    val currentBalanceFormatted: String,
    val totalAmount: Long,
    val countInTotal: Boolean,
    val archived: Boolean,
    val note: String
)

private enum class WalletAlertType {
    NONE,
    ARCHIVE,
    UNARCHIVE,
    DELETE,
    DELETE_TRANSFER_ERROR
}

/**
 * Wallet management screen implemented exclusively in Jetpack Compose with Material Design 3 Expressive.
 */
class WalletMultiPanelFragment :
    Fragment(),
    NavigableFragment,
    ThemeEngine.ThemeObserver {

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)
    private var mWallets by mutableStateOf<List<WalletManageRowUi>?>(null)
    private var mTotalBalanceFormatted by mutableStateOf("")
    private var mSelectedWalletId by mutableLongStateOf(0L)
    private var mIsDetailOpenOnCompact by mutableStateOf(false)
    private var mAlertType by mutableStateOf(WalletAlertType.NONE)
    private var mAlertTargetId by mutableLongStateOf(0L)

    private var mObserver: ContentObserver? = null
    private var mObserverContext: Context? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        val appContext = context.applicationContext
        mObserverContext = appContext
        ThemeEngine.registerObserver(this)
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                restartLoader()
            }
        }
        mObserver = observer
        appContext.contentResolver.registerContentObserver(DataContentProvider.CONTENT_WALLETS, true, observer)
        appContext.contentResolver.registerContentObserver(DataContentProvider.CONTENT_TRANSACTIONS, true, observer)
    }

    override fun onDetach() {
        mObserver?.let { mObserverContext?.contentResolver?.unregisterContentObserver(it) }
        mObserver = null
        mObserverContext = null
        ThemeEngine.unregisterObserver(this)
        super.onDetach()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mTheme = ThemeEngine.getTheme()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        LoaderManager.getInstance(this).initLoader(LOADER_ID, null, mCallbacks)
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                    val appearance = rememberFinancialAppearanceConfig(mTheme, themeVersion = mThemeVersion)
                    WalletsManageScreen(
                        wallets = mWallets,
                        totalBalanceFormatted = mTotalBalanceFormatted,
                        selectedWalletId = mSelectedWalletId,
                        isDetailOpenOnCompact = mIsDetailOpenOnCompact,
                        appearance = appearance,
                        onNavigateBack = {
                            if (mIsDetailOpenOnCompact) {
                                mIsDetailOpenOnCompact = false
                            } else {
                                activity?.finish()
                            }
                        },
                        onSortClick = {
                            startActivity(Intent(activity, WalletSortActivity::class.java))
                        },
                        onAddWalletClick = {
                            startActivity(Intent(activity, NewEditWalletActivity::class.java))
                        },
                        onWalletClick = { id ->
                            mSelectedWalletId = id
                            mIsDetailOpenOnCompact = true
                        },
                        onCloseDetailOnCompact = { mIsDetailOpenOnCompact = false },
                        onEditWallet = { id ->
                            startActivity(
                                Intent(activity, NewEditWalletActivity::class.java).apply {
                                    putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.EDIT_ITEM)
                                    putExtra(NewEditItemActivity.ID, id)
                                }
                            )
                        },
                        onRequestAlert = { id, type ->
                            mAlertTargetId = id
                            mAlertType = type
                        }
                    )

                    when (mAlertType) {
                        WalletAlertType.NONE -> Unit
                        WalletAlertType.ARCHIVE -> ExpressiveConfirmDialog(
                            title = stringResource(id = R.string.title_warning),
                            message = stringResource(id = R.string.message_action_archive_wallet),
                            confirmText = stringResource(id = android.R.string.ok),
                            onConfirm = {
                                setWalletArchived(mAlertTargetId, true)
                                mAlertType = WalletAlertType.NONE
                            },
                            onDismiss = { mAlertType = WalletAlertType.NONE }
                        )
                        WalletAlertType.UNARCHIVE -> ExpressiveConfirmDialog(
                            title = stringResource(id = R.string.title_warning),
                            message = stringResource(id = R.string.message_action_unarchive_wallet),
                            confirmText = stringResource(id = android.R.string.ok),
                            onConfirm = {
                                setWalletArchived(mAlertTargetId, false)
                                mAlertType = WalletAlertType.NONE
                            },
                            onDismiss = { mAlertType = WalletAlertType.NONE }
                        )
                        WalletAlertType.DELETE -> ExpressiveConfirmDialog(
                            title = stringResource(id = R.string.title_warning),
                            message = stringResource(id = R.string.message_delete_wallet),
                            confirmText = stringResource(id = android.R.string.ok),
                            isDestructive = true,
                            onConfirm = {
                                deleteWallet(mAlertTargetId)
                            },
                            onDismiss = { mAlertType = WalletAlertType.NONE }
                        )
                        WalletAlertType.DELETE_TRANSFER_ERROR -> ExpressiveConfirmDialog(
                            title = stringResource(id = R.string.title_error),
                            message = stringResource(id = R.string.message_error_delete_wallet_of_transfer),
                            confirmText = stringResource(id = android.R.string.ok),
                            onConfirm = { mAlertType = WalletAlertType.NONE },
                            onDismiss = { mAlertType = WalletAlertType.NONE }
                        )
                    }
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

    override fun onThemeChanged(theme: ITheme) {
        mTheme = theme
        mThemeVersion++
    }

    private fun setWalletArchived(walletId: Long, archived: Boolean) {
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_WALLETS, walletId)
        val values = ContentValues().apply { put(Contract.Wallet.ARCHIVED, archived) }
        activity?.contentResolver?.update(uri, values, null, null)
        restartLoader()
    }

    private fun deleteWallet(walletId: Long) {
        val resolver = activity?.contentResolver ?: run {
            mAlertType = WalletAlertType.NONE
            return
        }
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_WALLETS, walletId)
        try {
            resolver.delete(uri, null, null)
            mAlertType = WalletAlertType.NONE
            mIsDetailOpenOnCompact = false
            if (mSelectedWalletId == walletId) {
                mSelectedWalletId = 0L
            }
            restartLoader()
        } catch (e: SQLiteDataException) {
            if (e.errorCode == Contract.ErrorCode.WALLET_USED_IN_TRANSFER) {
                mAlertType = WalletAlertType.DELETE_TRANSFER_ERROR
            } else {
                mAlertType = WalletAlertType.NONE
            }
        }
    }

    private fun restartLoader() {
        if (isAdded) {
            LoaderManager.getInstance(this).restartLoader(LOADER_ID, null, mCallbacks)
        }
    }

    private val mCallbacks = object : LoaderManager.LoaderCallbacks<Pair<List<WalletManageRowUi>, String>> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<Pair<List<WalletManageRowUi>, String>> {
            return ObservingAsyncLoader(
                context = requireContext(),
                uris = listOf(DataContentProvider.CONTENT_WALLETS, DataContentProvider.CONTENT_TRANSACTIONS)
            ) { loadWallets() }
        }

        override fun onLoadFinished(
            loader: Loader<Pair<List<WalletManageRowUi>, String>>,
            data: Pair<List<WalletManageRowUi>, String>
        ) {
            mWallets = data.first
            mTotalBalanceFormatted = data.second
        }

        override fun onLoaderReset(loader: Loader<Pair<List<WalletManageRowUi>, String>>) = Unit
    }

    private fun loadWallets(): Pair<List<WalletManageRowUi>, String> {
        val projection = arrayOf(
            Contract.Wallet.ID,
            Contract.Wallet.NAME,
            Contract.Wallet.ICON,
            Contract.Wallet.CURRENCY,
            Contract.Wallet.START_MONEY,
            Contract.Wallet.COUNT_IN_TOTAL,
            Contract.Wallet.TOTAL_MONEY,
            Contract.Wallet.ARCHIVED,
            Contract.Wallet.NOTE
        )
        val sortOrder = "${Contract.Wallet.INDEX} ASC, ${Contract.Wallet.NAME} ASC"
        val formatter = MoneyFormatter.getInstance()
        val totalMoney = Money()
        val items = ArrayList<WalletManageRowUi>()
        requireContext().contentResolver.query(
            DataContentProvider.CONTENT_WALLETS,
            projection,
            null,
            null,
            sortOrder
        )?.use { cursor ->
            val idxId = cursor.getColumnIndexOrThrow(Contract.Wallet.ID)
            val idxName = cursor.getColumnIndexOrThrow(Contract.Wallet.NAME)
            val idxIcon = cursor.getColumnIndexOrThrow(Contract.Wallet.ICON)
            val idxCurrency = cursor.getColumnIndexOrThrow(Contract.Wallet.CURRENCY)
            val idxStart = cursor.getColumnIndexOrThrow(Contract.Wallet.START_MONEY)
            val idxCountTotal = cursor.getColumnIndexOrThrow(Contract.Wallet.COUNT_IN_TOTAL)
            val idxTotal = cursor.getColumnIndexOrThrow(Contract.Wallet.TOTAL_MONEY)
            val idxArchived = cursor.getColumnIndexOrThrow(Contract.Wallet.ARCHIVED)
            val idxNote = cursor.getColumnIndexOrThrow(Contract.Wallet.NOTE)

            while (cursor.moveToNext()) {
                val iso = cursor.getString(idxCurrency).orEmpty()
                val currency = CurrencyManager.getCurrency(iso)
                val start = cursor.getLong(idxStart)
                val total = cursor.getLong(idxTotal)
                val current = start + total
                val countInTotal = cursor.getInt(idxCountTotal) == 1
                if (countInTotal) {
                    totalMoney.addMoney(iso, current)
                }
                items.add(
                    WalletManageRowUi(
                        id = cursor.getLong(idxId),
                        name = cursor.getString(idxName).orEmpty(),
                        icon = IconLoader.parse(cursor.getString(idxIcon)),
                        currencyName = currency?.name ?: iso,
                        currencyIso = iso,
                        startBalanceFormatted = formatter.getNotTintedString(currency, start),
                        currentBalanceFormatted = formatter.getNotTintedString(currency, current),
                        totalAmount = current,
                        countInTotal = countInTotal,
                        archived = cursor.getInt(idxArchived) == 1,
                        note = cursor.getString(idxNote).orEmpty()
                    )
                )
            }
        }
        return items to formatter.getNotTintedString(totalMoney)
    }

    companion object {
        private const val LOADER_ID = 7102
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun WalletsManageScreen(
    wallets: List<WalletManageRowUi>?,
    totalBalanceFormatted: String,
    selectedWalletId: Long,
    isDetailOpenOnCompact: Boolean,
    appearance: FinancialAppearanceConfig,
    onNavigateBack: () -> Unit,
    onSortClick: () -> Unit,
    onAddWalletClick: () -> Unit,
    onWalletClick: (Long) -> Unit,
    onCloseDetailOnCompact: () -> Unit,
    onEditWallet: (Long) -> Unit,
    onRequestAlert: (Long, WalletAlertType) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = appearance.isDark
    val itemColor = segmentedListItemColor(colorScheme, isDark)
    val semanticColors = LocalCashLedgerColors.current
    val incomeColor = appearance.customIncomeColor ?: semanticColors.incomeColor
    val expenseColor = appearance.customExpenseColor ?: semanticColors.expenseColor
    val selectedWallet = wallets?.firstOrNull { it.id == selectedWalletId }

    ExpressiveScaffold(
        title = stringResource(id = R.string.action_manage_wallets),
        isDark = isDark,
        onNavigateBack = onNavigateBack,
        actions = {
            if (!isDetailOpenOnCompact || selectedWallet == null) {
                IconButton(onClick = onSortClick, shapes = IconButtonDefaults.shapes()) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_sort_black_24dp),
                        contentDescription = stringResource(id = R.string.menu_action_sort_items)
                    )
                }
            }
        },
        floatingActionButton = {
            if (!isDetailOpenOnCompact || selectedWallet == null) {
                ExpressiveFloatingActionButton(
                    onClick = onAddWalletClick,
                    contentDescription = stringResource(id = R.string.action_manage_wallets)
                )
            }
        }
    ) { innerPadding ->
        if (wallets == null) {
            ExpressiveLoadingState()
        } else {
            ExpressiveTwoPaneBody(
                innerPadding = innerPadding,
                isDark = isDark,
                isDetailOpenOnCompact = isDetailOpenOnCompact && selectedWallet != null,
                onCloseDetailOnCompact = onCloseDetailOnCompact,
                listPane = { listModifier ->
                    if (wallets.isEmpty()) {
                        ExpressiveEmptyState(
                            message = stringResource(id = R.string.message_no_wallet_found),
                            iconRes = R.drawable.ic_icon_account_balance_wallet,
                            modifier = listModifier
                        )
                    } else {
                        LazyColumn(
                            modifier = listModifier.testTag("wallets_manage_list"),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            item(key = "wallets_total_hero") {
                                Surface(
                                    shape = RoundedCornerShape(28.dp),
                                    color = colorScheme.primaryContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = stringResource(id = R.string.total_wallet_name),
                                            style = MaterialTheme.typography.titleSmallEmphasized,
                                            color = colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                        )
                                        Text(
                                            text = totalBalanceFormatted,
                                            style = MaterialTheme.typography.headlineMediumEmphasized.copy(
                                                fontFamily = GoogleSansCodeFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                            }

                            item(key = "wallets_section_header") {
                                ExpressiveSectionHeader(title = stringResource(id = R.string.dialog_wallet_picker_title))
                            }

                            itemsIndexed(wallets, key = { _, w -> w.id }) { index, wallet ->
                                val bgColor = if (wallet.id == selectedWalletId) {
                                    colorScheme.secondaryContainer
                                } else {
                                    itemColor
                                }
                                ExpressiveListRowCard(
                                    title = wallet.name,
                                    subtitle = if (wallet.archived) {
                                        "${wallet.currencyIso} • ${stringResource(id = R.string.menu_action_archive_item)}"
                                    } else {
                                        wallet.currencyName
                                    },
                                    selected = wallet.id == selectedWalletId,
                                    shape = expressiveSegmentedShape(index, wallets.size),
                                    containerColor = itemColor,
                                    leadingContent = {
                                        CategoryAvatar(
                                            icon = wallet.icon,
                                            size = 42.dp,
                                            containerSurface = bgColor,
                                            isDarkSurface = isDark
                                        )
                                    },
                                    trailingContent = {
                                        Text(
                                            text = wallet.currentBalanceFormatted,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = GoogleSansCodeFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = if (wallet.totalAmount < 0L) expenseColor else incomeColor
                                        )
                                    },
                                    onClick = { onWalletClick(wallet.id) },
                                    modifier = Modifier.animateItem()
                                )
                            }
                        }
                    }
                },
                detailPane = { detailModifier ->
                    if (selectedWallet == null) {
                        ExpressiveEmptyState(
                            message = stringResource(id = R.string.title_fragment_item_wallet),
                            iconRes = R.drawable.ic_icon_account_balance_wallet,
                            modifier = detailModifier
                        )
                    } else {
                        Column(
                            modifier = detailModifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(28.dp),
                                color = colorScheme.primaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(20.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    CategoryAvatar(
                                        icon = selectedWallet.icon,
                                        size = 48.dp,
                                        containerSurface = colorScheme.primaryContainer,
                                        isDarkSurface = isDark
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = selectedWallet.name,
                                            style = MaterialTheme.typography.titleLargeEmphasized,
                                            color = colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = selectedWallet.currentBalanceFormatted,
                                            style = MaterialTheme.typography.headlineSmallEmphasized.copy(
                                                fontFamily = GoogleSansCodeFontFamily,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }

                            val details = buildList {
                                add(stringResource(id = R.string.hint_currency) to selectedWallet.currencyName)
                                add(stringResource(id = R.string.hint_start_money) to selectedWallet.startBalanceFormatted)
                                if (selectedWallet.note.isNotBlank()) {
                                    add(stringResource(id = R.string.hint_note) to selectedWallet.note)
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                details.forEachIndexed { idx, (label, value) ->
                                    ExpressiveListRowCard(
                                        title = value,
                                        subtitle = label,
                                        shape = expressiveSegmentedShape(idx, details.size),
                                        containerColor = itemColor,
                                        leadingContent = {
                                            ExpressiveShapeBadge(index = idx, iconRes = R.drawable.ic_info_outline_24dp)
                                        },
                                        trailingContent = {},
                                        onClick = {}
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = {
                                        onRequestAlert(
                                            selectedWallet.id,
                                            if (selectedWallet.archived) {
                                                WalletAlertType.UNARCHIVE
                                            } else {
                                                WalletAlertType.ARCHIVE
                                            }
                                        )
                                    },
                                    shapes = ButtonDefaults.shapes(),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = stringResource(
                                            id = if (selectedWallet.archived) {
                                                R.string.menu_action_unarchive_item
                                            } else {
                                                R.string.menu_action_archive_item
                                            }
                                        )
                                    )
                                }
                                FilledTonalButton(
                                    onClick = { onEditWallet(selectedWallet.id) },
                                    shapes = ButtonDefaults.shapes(),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_mode_edit_black_24dp),
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = stringResource(id = R.string.menu_action_edit_item))
                                }
                            }

                            OutlinedButton(
                                onClick = { onRequestAlert(selectedWallet.id, WalletAlertType.DELETE) },
                                shapes = ButtonDefaults.shapes(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_delete_black_24dp),
                                    contentDescription = null,
                                    tint = expenseColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(id = R.string.menu_action_delete_item),
                                    color = expenseColor
                                )
                            }
                        }
                    }
                }
            )
        }
    }
}
