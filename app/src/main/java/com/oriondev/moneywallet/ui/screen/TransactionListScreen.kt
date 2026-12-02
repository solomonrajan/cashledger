/*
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

package com.oriondev.moneywallet.ui.screen

import android.content.Context
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Attachment
import com.oriondev.moneywallet.model.ColorIcon
import com.oriondev.moneywallet.model.CurrencyUnit
import com.oriondev.moneywallet.model.Icon
import com.oriondev.moneywallet.model.Money
import com.oriondev.moneywallet.model.VectorIcon
import com.oriondev.moneywallet.model.Wallet
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.NewEditTransactionActivity
import com.oriondev.moneywallet.ui.adapter.recycler.TransactionCursorAdapter
import com.oriondev.moneywallet.ui.theme.GoogleSansCodeFontFamily
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.utils.DateFormatter
import com.oriondev.moneywallet.utils.IconLoader
import com.oriondev.moneywallet.utils.MoneyFormatter
import com.oriondev.moneywallet.utils.Utils
import java.util.Date
import java.util.concurrent.ConcurrentHashMap

@Immutable
data class TransactionPeriodHeaderItem(
    val key: String,
    val startDate: Date,
    val endDate: Date,
    val netMoney: Money,
    val incomeMoney: Money,
    val expenseMoney: Money
)

@Immutable
data class TransactionRowItem(
    val id: Long,
    val type: Int,
    val direction: Int,
    val categoryName: String,
    val categoryIcon: Icon?,
    val description: String,
    val date: Date?,
    val currency: CurrencyUnit?,
    val money: Long,
    val splitCategories: Int
) {
    val isSelectable: Boolean
        get() = type != Contract.TransactionType.TRANSFER
}

@Immutable
data class TransactionPeriodGroup(
    val header: TransactionPeriodHeaderItem,
    val transactions: List<TransactionRowItem>
)

@Immutable
data class TransactionSplitLineUi(
    val category: String?,
    val money: Long,
    val note: String?
)

@Immutable
data class TransactionDetailUi(
    val id: Long,
    val type: Int,
    val direction: Int,
    val currency: CurrencyUnit?,
    val money: Long,
    val description: String?,
    val categoryName: String?,
    val categoryIcon: Icon?,
    val date: Date?,
    val walletName: String?,
    val eventName: String?,
    val peopleNames: String?,
    val placeName: String?,
    val note: String?,
    val confirmed: Boolean,
    val countInTotal: Boolean,
    val splitLines: List<TransactionSplitLineUi>,
    val splitCounted: Boolean,
    val attachments: List<Attachment>
)

@Immutable
data class TransactionListUiState(
    val title: String,
    val filterLabel: String?,
    val groups: List<TransactionPeriodGroup>,
    val collapsedPeriods: Set<String>,
    val isInitialLoading: Boolean,
    val isRefreshing: Boolean,
    @StringRes val emptyMessageRes: Int,
    val selectedIds: Set<Long>,
    val activeTransactionId: Long,
    val isDetailOpenOnCompact: Boolean,
    val detailState: TransactionDetailUi?,
    val isDetailLoading: Boolean,
    val wallets: List<Wallet>
)

sealed interface TransactionDialogState {
    data object None : TransactionDialogState
    data class ConfirmDeleteSingle(val transactionId: Long) : TransactionDialogState
    data class ConfirmDeleteSelected(val count: Int) : TransactionDialogState
    data object WalletPicker : TransactionDialogState
    data class ConfirmMove(val wallet: Wallet, val message: String, val snapshotIds: LongArray) : TransactionDialogState
    data class ConfirmCategory(val categoryName: String, val message: String, val onConfirm: () -> Unit) : TransactionDialogState
    data class ErrorMessage(@StringRes val titleRes: Int, val message: String) : TransactionDialogState
}

internal val MoreVertIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "MoreVert",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 8f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
            reflectiveCurveToRelative(-2f, 0.9f, -2f, 2f)
            reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
            close()
            moveTo(12f, 10f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
            reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
            reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
            close()
            moveTo(12f, 16f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
            reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
            reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
            close()
        }
    }.build()
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TransactionListScreen(
    uiState: TransactionListUiState,
    dialogState: TransactionDialogState,
    theme: ITheme,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    onTogglePeriod: (String) -> Unit,
    onTransactionClick: (TransactionRowItem) -> Unit,
    onTransactionLongClick: (TransactionRowItem) -> Unit,
    onClearSelection: () -> Unit,
    onSelectAll: () -> Unit,
    onRequestDeleteSelected: () -> Unit,
    onConfirmDeleteSelected: () -> Unit,
    onRequestMoveSelected: () -> Unit,
    onWalletPicked: (Wallet) -> Unit,
    onConfirmMove: (TransactionDialogState.ConfirmMove) -> Unit,
    onNewWalletClick: () -> Unit,
    onRequestChangeCategorySelected: () -> Unit,
    onConfirmDeleteSingle: (Long) -> Unit,
    onRequestDeleteSingle: (Long) -> Unit,
    onEditTransaction: (Long) -> Unit,
    onDuplicateTransaction: (Long) -> Unit,
    onCloseDetail: () -> Unit,
    onAttachmentClick: (Attachment) -> Unit,
    onDismissDialog: () -> Unit
) {
    val motionScheme = MaterialTheme.motionScheme
    val moneyFormatter = remember(theme) { MoneyFormatter.getInstance() }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedTwoPane = maxWidth >= 840.dp
        val isMediumWidth = maxWidth >= 600.dp && !isExpandedTwoPane
        val showCompactDetail = !isExpandedTwoPane && uiState.isDetailOpenOnCompact && uiState.activeTransactionId > 0L

        BackHandler(enabled = uiState.selectedIds.isNotEmpty() || showCompactDetail) {
            when {
                uiState.selectedIds.isNotEmpty() -> onClearSelection()
                showCompactDetail -> onCloseDetail()
            }
        }

        val canvasColor = segmentedListCanvasColor(MaterialTheme.colorScheme, theme.isDark)

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = canvasColor,
            contentWindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout),
            topBar = {
                AnimatedContent(
                    targetState = when {
                        uiState.selectedIds.isNotEmpty() -> TopBarMode.SELECTION
                        showCompactDetail -> TopBarMode.DETAIL
                        else -> TopBarMode.LIST
                    },
                    transitionSpec = {
                        fadeIn(motionScheme.defaultEffectsSpec()) togetherWith
                            fadeOut(motionScheme.fastEffectsSpec())
                    },
                    label = "TransactionListTopBarTransition"
                ) { mode ->
                    when (mode) {
                        TopBarMode.SELECTION -> SelectionTopAppBar(
                            selectedCount = uiState.selectedIds.size,
                            onClearSelection = onClearSelection,
                            onDeleteClick = onRequestDeleteSelected,
                            onMoveClick = onRequestMoveSelected,
                            onChangeCategoryClick = onRequestChangeCategorySelected,
                            onSelectAllClick = onSelectAll
                        )
                        TopBarMode.DETAIL -> DetailTopAppBar(
                            showBackButton = true,
                            titleRes = R.string.title_fragment_item_transaction,
                            canDuplicate = uiState.detailState?.type == NewEditTransactionActivity.TYPE_STANDARD,
                            containerColor = canvasColor,
                            onBackClick = onCloseDetail,
                            onEditClick = { onEditTransaction(uiState.activeTransactionId) },
                            onDuplicateClick = { onDuplicateTransaction(uiState.activeTransactionId) },
                            onDeleteClick = { onRequestDeleteSingle(uiState.activeTransactionId) }
                        )
                        TopBarMode.LIST -> ListTopAppBar(
                            title = uiState.title,
                            filterLabel = uiState.filterLabel,
                            containerColor = canvasColor,
                            scrollBehavior = scrollBehavior,
                            onBackClick = onBackClick
                        )
                    }
                }
            }
        ) { innerPadding ->
            val layoutDirection = LocalLayoutDirection.current
            val topAndSidePadding = PaddingValues(
                start = innerPadding.calculateStartPadding(layoutDirection),
                top = innerPadding.calculateTopPadding(),
                end = innerPadding.calculateEndPadding(layoutDirection)
            )
            val bottomInsetPadding = innerPadding.calculateBottomPadding()
            if (isExpandedTwoPane) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(topAndSidePadding)
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(0.46f)
                            .fillMaxHeight()
                    ) {
                        TransactionListPane(
                            uiState = uiState,
                            moneyFormatter = moneyFormatter,
                            theme = theme,
                            highlightActiveRow = true,
                            maxContentWidth = Dp.Unspecified,
                            onRefresh = onRefresh,
                            onTogglePeriod = onTogglePeriod,
                            onTransactionClick = onTransactionClick,
                            onTransactionLongClick = onTransactionLongClick,
                            bottomContentPadding = 24.dp + bottomInsetPadding,
                            emptyBottomPadding = bottomInsetPadding
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .weight(0.54f)
                            .fillMaxHeight()
                            .padding(bottom = 16.dp + bottomInsetPadding),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 1.dp
                    ) {
                        if (uiState.activeTransactionId > 0L) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                DetailTopAppBar(
                                    showBackButton = false,
                                    titleRes = R.string.title_fragment_item_transaction,
                                    canDuplicate = uiState.detailState?.type == NewEditTransactionActivity.TYPE_STANDARD,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    onBackClick = onCloseDetail,
                                    onEditClick = { onEditTransaction(uiState.activeTransactionId) },
                                    onDuplicateClick = { onDuplicateTransaction(uiState.activeTransactionId) },
                                    onDeleteClick = { onRequestDeleteSingle(uiState.activeTransactionId) }
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                TransactionDetailContent(
                                    detail = uiState.detailState,
                                    isLoading = uiState.isDetailLoading,
                                    moneyFormatter = moneyFormatter,
                                    theme = theme,
                                    onAttachmentClick = onAttachmentClick
                                )
                            }
                        } else {
                            EmptyDetailPlaceholder()
                        }
                    }
                }
            } else {
                val maxContentWidth = if (isMediumWidth) 600.dp else Dp.Unspecified
                AnimatedContent(
                    targetState = showCompactDetail,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(topAndSidePadding),
                    transitionSpec = {
                        if (targetState) {
                            (slideInHorizontally(motionScheme.defaultSpatialSpec()) { it / 4 } +
                                fadeIn(motionScheme.defaultEffectsSpec())) togetherWith
                                (slideOutHorizontally(motionScheme.defaultSpatialSpec()) { -it / 6 } +
                                    fadeOut(motionScheme.fastEffectsSpec()))
                        } else {
                            (slideInHorizontally(motionScheme.defaultSpatialSpec()) { -it / 6 } +
                                fadeIn(motionScheme.defaultEffectsSpec())) togetherWith
                                (slideOutHorizontally(motionScheme.defaultSpatialSpec()) { it / 4 } +
                                    fadeOut(motionScheme.fastEffectsSpec()))
                        }
                    },
                    label = "CompactListDetailTransition"
                ) { isDetail ->
                    if (isDetail) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            val detailModifier = if (maxContentWidth != Dp.Unspecified) {
                                Modifier.widthIn(max = maxContentWidth).fillMaxSize()
                            } else {
                                Modifier.fillMaxSize()
                            }
                            Box(modifier = detailModifier) {
                                TransactionDetailContent(
                                    detail = uiState.detailState,
                                    isLoading = uiState.isDetailLoading,
                                    moneyFormatter = moneyFormatter,
                                    theme = theme,
                                    onAttachmentClick = onAttachmentClick,
                                    bottomContentPadding = 16.dp + bottomInsetPadding
                                )
                            }
                        }
                    } else {
                        TransactionListPane(
                            uiState = uiState,
                            moneyFormatter = moneyFormatter,
                            theme = theme,
                            highlightActiveRow = false,
                            maxContentWidth = maxContentWidth,
                            onRefresh = onRefresh,
                            onTogglePeriod = onTogglePeriod,
                            onTransactionClick = onTransactionClick,
                            onTransactionLongClick = onTransactionLongClick,
                            bottomContentPadding = 24.dp + bottomInsetPadding,
                            emptyBottomPadding = bottomInsetPadding
                        )
                    }
                }
            }
        }

        TransactionDialogs(
            dialogState = dialogState,
            wallets = uiState.wallets,
            onDismiss = onDismissDialog,
            onConfirmDeleteSingle = onConfirmDeleteSingle,
            onConfirmDeleteSelected = onConfirmDeleteSelected,
            onWalletPicked = onWalletPicked,
            onConfirmMove = onConfirmMove,
            onNewWalletClick = onNewWalletClick
        )
    }
}

private enum class TopBarMode {
    LIST,
    DETAIL,
    SELECTION
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListTopAppBar(
    title: String,
    filterLabel: String?,
    containerColor: Color,
    scrollBehavior: androidx.compose.material3.TopAppBarScrollBehavior,
    onBackClick: () -> Unit
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                if (!filterLabel.isNullOrBlank()) {
                    Text(
                        text = filterLabel,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_back_black_24dp),
                    contentDescription = stringResource(id = android.R.string.cancel)
                )
            }
        },
        windowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = containerColor,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SelectionTopAppBar(
    selectedCount: Int,
    onClearSelection: () -> Unit,
    onDeleteClick: () -> Unit,
    onMoveClick: () -> Unit,
    onChangeCategoryClick: () -> Unit,
    onSelectAllClick: () -> Unit
) {
    var overflowExpanded by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            Text(
                text = stringResource(id = R.string.title_transactions_selected, selectedCount),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        },
        navigationIcon = {
            IconButton(onClick = onClearSelection) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_clear_black_24dp),
                    contentDescription = stringResource(id = R.string.description_close_selection)
                )
            }
        },
        actions = {
            IconButton(onClick = onDeleteClick) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_delete_black_24dp),
                    contentDescription = stringResource(id = R.string.menu_action_delete_item)
                )
            }
            Box {
                IconButton(onClick = { overflowExpanded = true }) {
                    Icon(
                        imageVector = MoreVertIcon,
                        contentDescription = null
                    )
                }
                DropdownMenu(
                    expanded = overflowExpanded,
                    onDismissRequest = { overflowExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(id = R.string.menu_action_move_to_wallet)) },
                        onClick = {
                            overflowExpanded = false
                            onMoveClick()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(id = R.string.menu_action_change_category)) },
                        onClick = {
                            overflowExpanded = false
                            onChangeCategoryClick()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(id = android.R.string.selectAll)) },
                        onClick = {
                            overflowExpanded = false
                            onSelectAllClick()
                        }
                    )
                }
            }
        },
        windowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            navigationIconContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            actionIconContentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DetailTopAppBar(
    showBackButton: Boolean,
    @StringRes titleRes: Int,
    canDuplicate: Boolean,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onDuplicateClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    var overflowExpanded by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            Text(
                text = stringResource(id = titleRes),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        },
        navigationIcon = {
            if (showBackButton) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back_black_24dp),
                        contentDescription = stringResource(id = android.R.string.cancel)
                    )
                }
            }
        },
        windowInsets = if (showBackButton) {
            WindowInsets.systemBars.union(WindowInsets.displayCutout)
                .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
        } else {
            WindowInsets(0, 0, 0, 0)
        },
        actions = {
            IconButton(onClick = onEditClick) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_mode_edit_black_24dp),
                    contentDescription = stringResource(id = R.string.menu_action_edit_item)
                )
            }
            IconButton(onClick = onDeleteClick) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_delete_black_24dp),
                    contentDescription = stringResource(id = R.string.menu_action_delete_item)
                )
            }
            if (canDuplicate) {
                Box {
                    IconButton(onClick = { overflowExpanded = true }) {
                        Icon(
                            imageVector = MoreVertIcon,
                            contentDescription = null
                        )
                    }
                    DropdownMenu(
                        expanded = overflowExpanded,
                        onDismissRequest = { overflowExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(id = R.string.menu_action_duplicate_item)) },
                            onClick = {
                                overflowExpanded = false
                                onDuplicateClick()
                            }
                        )
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = containerColor
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TransactionListPane(
    uiState: TransactionListUiState,
    moneyFormatter: MoneyFormatter,
    theme: ITheme,
    highlightActiveRow: Boolean,
    maxContentWidth: Dp,
    onRefresh: () -> Unit,
    onTogglePeriod: (String) -> Unit,
    onTransactionClick: (TransactionRowItem) -> Unit,
    onTransactionLongClick: (TransactionRowItem) -> Unit,
    bottomContentPadding: Dp = 24.dp,
    emptyBottomPadding: Dp = 0.dp,
    onHeaderReportClick: ((Date, Date) -> Unit)? = null,
    onCalendarClick: (() -> Unit)? = null
) {
    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            uiState.isInitialLoading && uiState.groups.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = emptyBottomPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            uiState.groups.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 32.dp, top = 32.dp, end = 32.dp, bottom = 32.dp + emptyBottomPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.widthIn(max = 360.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.size(72.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_shopping_cart_24dp),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        Text(
                            text = stringResource(id = uiState.emptyMessageRes),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        if (onCalendarClick != null) {
                            CompactCalendarChip(onClick = onCalendarClick)
                        }
                    }
                }
            }
            else -> {
                val colorScheme = MaterialTheme.colorScheme
                val isDark = theme.isDark
                val showPlusMinus = remember(moneyFormatter) { moneyFormatter.isShowSymbolEnabled }
                val palette = remember(colorScheme, isDark) {
                    val canvasColor = segmentedListCanvasColor(colorScheme, isDark)
                    val defaultItemColor = segmentedListItemColor(colorScheme, isDark)
                    val selectedItemColor = colorScheme.secondaryContainer
                    val activeItemColor = colorScheme.surfaceContainerHigh
                    val rawIncome = theme.getVisibleColor(
                        PreferenceManager.getCurrentIncomeColor(),
                        PreferenceManager.getDefaultColorIncome()
                    )
                    val rawExpense = theme.getVisibleColor(
                        PreferenceManager.getCurrentExpenseColor(),
                        PreferenceManager.getDefaultColorExpense()
                    )
                    TransactionRowPalette(
                        canvasColor = canvasColor,
                        defaultItemColor = defaultItemColor,
                        selectedItemColor = selectedItemColor,
                        activeItemColor = activeItemColor,
                        incomeDefault = ensureReadableColor(Color(rawIncome), defaultItemColor, isIncome = true),
                        expenseDefault = ensureReadableColor(Color(rawExpense), defaultItemColor, isIncome = false),
                        incomeSelected = ensureReadableColor(Color(rawIncome), selectedItemColor, isIncome = true),
                        expenseSelected = ensureReadableColor(Color(rawExpense), selectedItemColor, isIncome = false),
                        incomeActive = ensureReadableColor(Color(rawIncome), activeItemColor, isIncome = true),
                        expenseActive = ensureReadableColor(Color(rawExpense), activeItemColor, isIncome = false)
                    )
                }
                val selectionActive = uiState.selectedIds.isNotEmpty()
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val listModifier = if (maxContentWidth != Dp.Unspecified) {
                        Modifier.widthIn(max = maxContentWidth).fillMaxSize()
                    } else {
                        Modifier.fillMaxSize()
                    }
                    LazyColumn(
                        modifier = listModifier,
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 12.dp,
                            bottom = bottomContentPadding
                        ),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        uiState.groups.forEachIndexed { groupIndex, group ->
                            val isCollapsed = uiState.collapsedPeriods.contains(group.header.key)
                            item(
                                key = "header_${group.header.key}",
                                contentType = "period_header"
                            ) {
                                PeriodHeaderCard(
                                    header = group.header,
                                    isCollapsed = isCollapsed,
                                    moneyFormatter = moneyFormatter,
                                    theme = theme,
                                    onToggleCollapse = { onTogglePeriod(group.header.key) },
                                    onHeaderClick = if (onHeaderReportClick != null) {
                                        { onHeaderReportClick(group.header.startDate, group.header.endDate) }
                                    } else {
                                        null
                                    },
                                    onCalendarClick = if (groupIndex == 0) onCalendarClick else null
                                )
                            }
                            if (!isCollapsed) {
                                val groupSize = group.transactions.size
                                itemsIndexed(
                                    items = group.transactions,
                                    key = { _, item -> "tx_${item.id}" },
                                    contentType = { _, _ -> "transaction_row" }
                                ) { index, row ->
                                    val isSelected = selectionActive && uiState.selectedIds.contains(row.id)
                                    val isActive = highlightActiveRow && uiState.activeTransactionId == row.id
                                    TransactionRowCard(
                                        item = row,
                                        index = index,
                                        count = groupSize,
                                        isSelected = isSelected,
                                        selectionActive = selectionActive,
                                        isActive = isActive,
                                        showPlusMinus = showPlusMinus,
                                        palette = palette,
                                        moneyFormatter = moneyFormatter,
                                        onClick = { onTransactionClick(row) },
                                        onLongClick = { onTransactionLongClick(row) }
                                    )
                                }
                            }
                            item(
                                key = "spacer_${group.header.key}",
                                contentType = "group_spacer"
                            ) {
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

private val SegmentedSingleShape = RoundedCornerShape(20.dp)
private val SegmentedTopShape = RoundedCornerShape(
    topStart = 20.dp,
    topEnd = 20.dp,
    bottomStart = 4.dp,
    bottomEnd = 4.dp
)
private val SegmentedMiddleShape = RoundedCornerShape(4.dp)
private val SegmentedBottomShape = RoundedCornerShape(
    topStart = 4.dp,
    topEnd = 4.dp,
    bottomStart = 20.dp,
    bottomEnd = 20.dp
)

internal fun staticSegmentedItemShape(
    index: Int,
    count: Int
): Shape {
    return when {
        count <= 1 -> SegmentedSingleShape
        index == 0 -> SegmentedTopShape
        index == count - 1 -> SegmentedBottomShape
        else -> SegmentedMiddleShape
    }
}

@Immutable
private data class TransactionRowPalette(
    val canvasColor: Color,
    val defaultItemColor: Color,
    val selectedItemColor: Color,
    val activeItemColor: Color,
    val incomeDefault: Color,
    val expenseDefault: Color,
    val incomeSelected: Color,
    val expenseSelected: Color,
    val incomeActive: Color,
    val expenseActive: Color
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun rememberSegmentedItemShape(
    index: Int,
    count: Int,
    isSelected: Boolean,
    animateShape: Boolean = true
): Shape {
    if (!animateShape) {
        return if (isSelected) SegmentedSingleShape else staticSegmentedItemShape(index = index, count = count)
    }
    val motionScheme = MaterialTheme.motionScheme
    val outerRadius = 20.dp
    val innerRadius = if (isSelected) 20.dp else 4.dp
    val topRadius by animateDpAsState(
        targetValue = if (index == 0 || count <= 1 || isSelected) outerRadius else innerRadius,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "SegmentedTopRadius"
    )
    val bottomRadius by animateDpAsState(
        targetValue = if (index == count - 1 || count <= 1 || isSelected) outerRadius else innerRadius,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "SegmentedBottomRadius"
    )
    return RoundedCornerShape(
        topStart = topRadius,
        topEnd = topRadius,
        bottomStart = bottomRadius,
        bottomEnd = bottomRadius
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CompactCalendarChip(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        FilterChip(
            selected = false,
            onClick = onClick,
            modifier = modifier.height(30.dp),
            shape = CircleShape,
            colors = FilterChipDefaults.filterChipColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                iconColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = false,
                borderColor = MaterialTheme.colorScheme.outlineVariant
            ),
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_calendar_black_24dp),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            },
            label = {
                Text(
                    text = stringResource(id = R.string.menu_action_open_calendar),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )
            }
        )
    }
}

@Composable
private fun PeriodDateRangeSelector(
    dateRangeText: String,
    chevronRotation: Float,
    onToggleCollapse: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onToggleCollapse)
            .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = dateRangeText,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        Icon(
            painter = painterResource(id = R.drawable.ic_expand_more_black_24dp),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .size(18.dp)
                .rotate(chevronRotation)
        )
    }
}

@Composable
private fun PeriodIncomeExpenseColumn(
    incomeText: AnnotatedString,
    expenseText: AnnotatedString
) {
    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.hint_incomes),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = incomeText,
                fontFamily = GoogleSansCodeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.hint_expenses),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = expenseText,
                fontFamily = GoogleSansCodeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PeriodHeaderCard(
    header: TransactionPeriodHeaderItem,
    isCollapsed: Boolean,
    moneyFormatter: MoneyFormatter,
    theme: ITheme,
    onToggleCollapse: () -> Unit,
    onHeaderClick: (() -> Unit)? = null,
    onCalendarClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val motionScheme = MaterialTheme.motionScheme
    val chevronRotation by animateFloatAsState(
        targetValue = if (isCollapsed) -90f else 0f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "PeriodChevronRotation"
    )
    val dateRangeText = remember(header.startDate, header.endDate) {
        DateFormatter.getDateRange(context, header.startDate, header.endDate)
    }
    val netText = remember(header.netMoney, moneyFormatter) {
        moneyFormatter.getNotTintedString(header.netMoney)
    }
    val headerBackgroundColor = segmentedListCanvasColor(MaterialTheme.colorScheme, theme.isDark)
    val incomeText = remember(header.incomeMoney, header.netMoney, moneyFormatter, theme, headerBackgroundColor) {
        val income = TransactionCursorAdapter.orZero(header.incomeMoney, header.netMoney)
        moneyToAnnotatedString(
            spanned = moneyFormatter.getTintedString(income, MoneyFormatter.TintMode.INCOME),
            fallbackColor = Color(theme.textColorPrimary),
            surfaceColor = headerBackgroundColor,
            isIncome = true
        )
    }
    val expenseText = remember(header.expenseMoney, header.netMoney, moneyFormatter, theme, headerBackgroundColor) {
        val expense = TransactionCursorAdapter.orZero(header.expenseMoney, header.netMoney)
        moneyToAnnotatedString(
            spanned = moneyFormatter.getTintedString(expense, MoneyFormatter.TintMode.EXPENSE),
            fallbackColor = Color(theme.textColorPrimary),
            surfaceColor = headerBackgroundColor,
            isIncome = false
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onHeaderClick ?: onToggleCollapse),
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent
    ) {
        if (onCalendarClick != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PeriodDateRangeSelector(
                        dateRangeText = dateRangeText,
                        chevronRotation = chevronRotation,
                        onToggleCollapse = onToggleCollapse,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .padding(end = 8.dp)
                    )
                    CompactCalendarChip(onClick = onCalendarClick)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = netText,
                        fontFamily = GoogleSansCodeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 2.dp, end = 12.dp)
                    )
                    PeriodIncomeExpenseColumn(
                        incomeText = incomeText,
                        expenseText = expenseText
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    PeriodDateRangeSelector(
                        dateRangeText = dateRangeText,
                        chevronRotation = chevronRotation,
                        onToggleCollapse = onToggleCollapse
                    )
                    Text(
                        text = netText,
                        fontFamily = GoogleSansCodeFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                }
                PeriodIncomeExpenseColumn(
                    incomeText = incomeText,
                    expenseText = expenseText
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TransactionRowCard(
    item: TransactionRowItem,
    index: Int,
    count: Int,
    isSelected: Boolean,
    selectionActive: Boolean,
    isActive: Boolean,
    showPlusMinus: Boolean,
    palette: TransactionRowPalette,
    moneyFormatter: MoneyFormatter,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val itemShape = rememberSegmentedItemShape(
        index = index,
        count = count,
        isSelected = isSelected,
        animateShape = selectionActive
    )
    val targetBackground = when {
        isSelected -> palette.selectedItemColor
        isActive -> palette.activeItemColor
        else -> palette.defaultItemColor
    }
    val backgroundColor = if (selectionActive || isActive) {
        val animated by animateColorAsState(
            targetValue = targetBackground,
            animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
            label = "TransactionRowBackground"
        )
        animated
    } else {
        targetBackground
    }

    val isIncome = item.direction == Contract.Direction.INCOME
    val amountColor = when {
        isSelected -> if (isIncome) palette.incomeSelected else palette.expenseSelected
        isActive -> if (isIncome) palette.incomeActive else palette.expenseActive
        else -> if (isIncome) palette.incomeDefault else palette.expenseDefault
    }
    val amountText = remember(item.currency, item.money, isIncome, showPlusMinus, moneyFormatter) {
        val absMoney = kotlin.math.abs(item.money)
        val displayMoney = if (!isIncome && showPlusMinus) -absMoney else absMoney
        if (item.currency != null) {
            moneyFormatter.getNotTintedString(item.currency, displayMoney)
        } else {
            moneyFormatter.getNotTintedString(
                null,
                displayMoney,
                MoneyFormatter.CurrencyMode.USER_PREFERENCE
            )
        }
    }
    val dateText = remember(item.date) {
        item.date?.let { DateFormatter.getFormattedDateTime(it) }.orEmpty()
    }
    val hasDescription = item.description.isNotBlank()
    val splitDescription = if (item.splitCategories > 0) {
        pluralStringResource(
            id = R.plurals.description_split_categories,
            count = item.splitCategories,
            item.splitCategories
        )
    } else {
        null
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = itemShape,
        color = backgroundColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = if (item.isSelectable) onLongClick else null
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (selectionActive) {
                val fastEffectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
                AnimatedContent(
                    targetState = isSelected,
                    transitionSpec = {
                        fadeIn(fastEffectsSpec) togetherWith fadeOut(fastEffectsSpec)
                    },
                    label = "AvatarSelectionMorph"
                ) { selected ->
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_check_black_24dp),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else {
                        CategoryAvatar(icon = item.categoryIcon, size = 40.dp)
                    }
                }
            } else {
                CategoryAvatar(icon = item.categoryIcon, size = 40.dp)
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = item.categoryName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (item.splitCategories > 0) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_call_split_24dp),
                            contentDescription = splitDescription,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (hasDescription) {
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = amountText,
                    fontFamily = GoogleSansCodeFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = amountColor,
                    maxLines = 1
                )
                if (dateText.isNotEmpty()) {
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryAvatar(
    icon: Icon?,
    size: Dp = 40.dp
) {
    val context = LocalContext.current
    val resolvedIcon = icon ?: IconLoader.UNKNOWN
    val colorScheme = MaterialTheme.colorScheme
    val isDarkSurface = remember(colorScheme.surface) {
        ColorUtils.calculateLuminance(colorScheme.surface.toArgb()) < 0.5
    }
    val containerSurface = segmentedListItemColor(colorScheme, isDarkSurface)

    when (resolvedIcon) {
        is VectorIcon -> {
            val resourceName = resolvedIcon.getResourceName()
            val resId = remember(resourceName) { resolvedIcon.getResource(context) }
            val parsedColor = remember(resolvedIcon.colorHex) {
                parseHexColorOrNull(resolvedIcon.colorHex)
            }
            val (bgColor, tintColor) = if (parsedColor != null) {
                remember(parsedColor, containerSurface, isDarkSurface) {
                    resolveAvatarColors(parsedColor, containerSurface, isDarkSurface)
                }
            } else {
                colorScheme.secondaryContainer to colorScheme.onSecondaryContainer
            }

            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                if (resId > 0) {
                    Icon(
                        painter = painterResource(id = resId),
                        contentDescription = stringResource(id = R.string.description_transaction_icon),
                        tint = tintColor,
                        modifier = Modifier.size(size * 0.55f)
                    )
                } else {
                    Text(
                        text = "?",
                        color = tintColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = (size.value * 0.4f).sp
                    )
                }
            }
        }
        is ColorIcon -> {
            val rawColor = remember(resolvedIcon) {
                runCatching { Color(resolvedIcon.color) }.getOrNull() ?: Color(0xFFFFC107)
            }
            val (bgColor, tintColor) = remember(rawColor, containerSurface, isDarkSurface) {
                resolveAvatarColors(rawColor, containerSurface, isDarkSurface)
            }
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = resolvedIcon.name,
                    color = tintColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.38f).sp,
                    maxLines = 1
                )
            }
        }
        else -> {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "?",
                    color = colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
internal fun EmptyDetailPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_receipt_black_24dp),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            Text(
                text = stringResource(id = R.string.empty_message_secondary_panel),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun TransactionDetailContent(
    detail: TransactionDetailUi?,
    isLoading: Boolean,
    moneyFormatter: MoneyFormatter,
    theme: ITheme,
    onAttachmentClick: (Attachment) -> Unit,
    bottomContentPadding: Dp = 16.dp
) {
    if (isLoading || detail == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val context = LocalContext.current
    val isIncome = detail.direction == Contract.Direction.INCOME
    val heroContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val amountString = remember(detail.currency, detail.money, moneyFormatter) {
        moneyFormatter.getNotTintedString(
            detail.currency,
            detail.money,
            MoneyFormatter.CurrencyMode.ALWAYS_HIDDEN
        )
    }
    val amountColor = remember(detail.direction, theme, heroContainerColor) {
        val rawColor = if (isIncome) {
            theme.getVisibleColor(
                PreferenceManager.getCurrentIncomeColor(),
                PreferenceManager.getDefaultColorIncome()
            )
        } else {
            theme.getVisibleColor(
                PreferenceManager.getCurrentExpenseColor(),
                PreferenceManager.getDefaultColorExpense()
            )
        }
        ensureReadableColor(Color(rawColor), heroContainerColor, isIncome)
    }
    val splitText = remember(detail, moneyFormatter) {
        buildSplitSummaryText(context, detail, moneyFormatter)
    }
    val dateTimeText = remember(detail.date) {
        detail.date?.let { DateFormatter.getFormattedDateTime(it) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = bottomContentPadding
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = heroContainerColor
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CategoryAvatar(icon = detail.categoryIcon, size = 44.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = detail.categoryName.orEmpty(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!detail.description.isNullOrBlank()) {
                            Text(
                                text = detail.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = detail.currency?.symbol ?: "?",
                        fontFamily = GoogleSansCodeFontFamily,
                        style = MaterialTheme.typography.headlineSmall,
                        color = amountColor
                    )
                    Text(
                        text = amountString,
                        fontFamily = GoogleSansCodeFontFamily,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = amountColor,
                        textAlign = TextAlign.End
                    )
                }
            }
        }

        val cardColor = segmentedListItemColor(MaterialTheme.colorScheme, theme.isDark)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            val rows = buildList {
                if (!detail.description.isNullOrBlank()) {
                    add(DetailField(R.drawable.ic_format_align_left_black_24dp, R.string.hint_description, detail.description))
                }
                if (!detail.categoryName.isNullOrBlank()) {
                    add(DetailField(R.drawable.ic_table_large_24dp, R.string.hint_category, detail.categoryName))
                }
                if (!splitText.isNullOrBlank()) {
                    add(DetailField(R.drawable.ic_call_split_24dp, R.string.hint_split, splitText))
                }
                if (!dateTimeText.isNullOrBlank()) {
                    add(DetailField(R.drawable.ic_today_black_24dp, R.string.hint_date, dateTimeText))
                }
                if (!detail.walletName.isNullOrBlank()) {
                    add(DetailField(R.drawable.ic_folder_black_24dp, R.string.hint_wallet, detail.walletName))
                }
                if (!detail.eventName.isNullOrBlank()) {
                    add(DetailField(R.drawable.ic_assistant_photo_24dp, R.string.hint_event, detail.eventName))
                }
                if (!detail.peopleNames.isNullOrBlank()) {
                    add(DetailField(R.drawable.ic_people_black_24dp, R.string.hint_people, detail.peopleNames))
                }
                if (!detail.placeName.isNullOrBlank()) {
                    add(DetailField(R.drawable.ic_place_24dp, R.string.hint_place, detail.placeName))
                }
                if (!detail.note.isNullOrBlank()) {
                    add(DetailField(R.drawable.ic_content_paste_black_24dp, R.string.hint_note, detail.note))
                }
            }

            rows.forEachIndexed { index, field ->
                val shape = staticSegmentedItemShape(index = index, count = rows.size)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = shape,
                    color = cardColor
                ) {
                    DetailFieldRow(
                        iconRes = field.iconRes,
                        label = stringResource(id = field.labelRes),
                        value = field.value
                    )
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = staticSegmentedItemShape(index = 0, count = 2),
                color = cardColor
            ) {
                ReadOnlyCheckboxRow(
                    label = stringResource(id = R.string.hint_confirmed),
                    checked = detail.confirmed
                )
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = staticSegmentedItemShape(index = 1, count = 2),
                color = cardColor
            ) {
                ReadOnlyCheckboxRow(
                    label = stringResource(id = R.string.hint_show_in_total),
                    checked = detail.countInTotal
                )
            }
        }

        if (detail.attachments.isNotEmpty()) {
            AttachmentsCard(
                itemId = detail.id,
                attachments = detail.attachments,
                containerColor = cardColor,
                onAttachmentClick = onAttachmentClick
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AttachmentsCard(
    itemId: Long,
    attachments: List<Attachment>,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    onAttachmentClick: (Attachment) -> Unit
) {
    val motionScheme = MaterialTheme.motionScheme
    var attachmentsExpanded by rememberSaveable(itemId) { mutableStateOf(true) }
    val attachmentChevronRotation by animateFloatAsState(
        targetValue = if (attachmentsExpanded) 180f else 0f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "AttachmentChevronRotation"
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = containerColor
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { attachmentsExpanded = !attachmentsExpanded }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_attach_file_black_24dp),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(id = R.string.hint_attachments),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Icon(
                    painter = painterResource(id = R.drawable.ic_expand_more_black_24dp),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(attachmentChevronRotation)
                )
            }

            AnimatedVisibility(visible = attachmentsExpanded) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    attachments.forEach { attachment ->
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        val isReady = attachment.status == Attachment.Status.READY
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = isReady) { onAttachmentClick(attachment) }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = Attachment.getIconResByType(attachment.type)),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = attachment.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isReady) {
                                        Utils.readableFileSize(attachment.size)
                                    } else {
                                        stringResource(id = R.string.hint_operation_in_progress)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

internal data class DetailField(
    @DrawableRes val iconRes: Int,
    @StringRes val labelRes: Int,
    val value: String
)

@Composable
internal fun DetailFieldRow(
    @DrawableRes iconRes: Int,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
internal fun ReadOnlyCheckboxRow(
    label: String,
    checked: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = null
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
internal fun TransactionDialogs(
    dialogState: TransactionDialogState,
    wallets: List<Wallet>,
    onDismiss: () -> Unit,
    onConfirmDeleteSingle: (Long) -> Unit,
    onConfirmDeleteSelected: () -> Unit,
    onWalletPicked: (Wallet) -> Unit,
    onConfirmMove: (TransactionDialogState.ConfirmMove) -> Unit,
    onNewWalletClick: () -> Unit
) {
    when (dialogState) {
        TransactionDialogState.None -> Unit
        is TransactionDialogState.ConfirmDeleteSingle -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(id = R.string.title_warning)) },
                text = { Text(stringResource(id = R.string.message_delete_transaction)) },
                confirmButton = {
                    TextButton(onClick = { onConfirmDeleteSingle(dialogState.transactionId) }) {
                        Text(stringResource(id = android.R.string.ok))
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(id = android.R.string.cancel))
                    }
                }
            )
        }
        is TransactionDialogState.ConfirmDeleteSelected -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(id = R.string.title_warning)) },
                text = {
                    Text(
                        pluralStringResource(
                            id = R.plurals.message_delete_selected_transactions,
                            count = dialogState.count,
                            dialogState.count
                        )
                    )
                },
                confirmButton = {
                    TextButton(onClick = onConfirmDeleteSelected) {
                        Text(stringResource(id = android.R.string.ok))
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(id = android.R.string.cancel))
                    }
                }
            )
        }
        TransactionDialogState.WalletPicker -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(id = R.string.dialog_wallet_picker_title)) },
                text = {
                    if (wallets.isEmpty()) {
                        Text(
                            text = stringResource(id = R.string.message_no_wallet_found),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 320.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(
                                items = wallets,
                                key = { wallet -> wallet.id }
                            ) { wallet ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onWalletPicked(wallet) }
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CategoryAvatar(icon = wallet.icon, size = 32.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = wallet.name ?: "",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val currencyName = wallet.currency?.name
                                        if (!currencyName.isNullOrBlank()) {
                                            Text(
                                                text = currencyName,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = onNewWalletClick) {
                        Text(stringResource(id = R.string.action_new))
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(id = android.R.string.cancel))
                    }
                }
            )
        }
        is TransactionDialogState.ConfirmMove -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(id = R.string.title_warning)) },
                text = { Text(dialogState.message) },
                confirmButton = {
                    TextButton(onClick = { onConfirmMove(dialogState) }) {
                        Text(stringResource(id = android.R.string.ok))
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(id = android.R.string.cancel))
                    }
                }
            )
        }
        is TransactionDialogState.ConfirmCategory -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(id = R.string.title_warning)) },
                text = { Text(dialogState.message) },
                confirmButton = {
                    TextButton(onClick = dialogState.onConfirm) {
                        Text(stringResource(id = android.R.string.ok))
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(id = android.R.string.cancel))
                    }
                }
            )
        }
        is TransactionDialogState.ErrorMessage -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(id = dialogState.titleRes)) },
                text = { Text(dialogState.message) },
                confirmButton = {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(id = android.R.string.ok))
                    }
                }
            )
        }
    }
}

private fun buildSplitSummaryText(
    context: Context,
    detail: TransactionDetailUi,
    moneyFormatter: MoneyFormatter
): String? {
    if (detail.splitLines.isEmpty()) {
        return null
    }
    val builder = StringBuilder()
    var remainder = detail.money
    for (part in detail.splitLines) {
        if (builder.isNotEmpty()) {
            builder.append("\n")
        }
        val category = part.category ?: "?"
        val formattedMoney = moneyFormatter.getNotTintedString(detail.currency, part.money)
        val note = part.note
        val line = if (note.isNullOrEmpty()) {
            context.getString(R.string.split_part, category, formattedMoney)
        } else {
            context.getString(R.string.split_part_with_note, category, formattedMoney, note)
        }
        builder.append(line)
        remainder -= part.money
    }
    if (!detail.splitCounted) {
        builder.append("\n").append(context.getString(R.string.split_not_counted))
    } else if (remainder > 0L) {
        builder.append("\n").append(
            context.getString(
                R.string.split_remainder,
                detail.categoryName ?: "?",
                moneyFormatter.getNotTintedString(detail.currency, remainder)
            )
        )
    }
    return builder.toString()
}

private fun moneyToAnnotatedString(
    spanned: Spanned,
    fallbackColor: Color,
    surfaceColor: Color,
    isIncome: Boolean
): AnnotatedString {
    val text = spanned.toString()
    return buildAnnotatedString {
        append(text)
        val spans = spanned.getSpans(0, spanned.length, ForegroundColorSpan::class.java)
        if (spans.isEmpty()) {
            addStyle(SpanStyle(color = fallbackColor), 0, text.length)
        } else {
            for (span in spans) {
                val start = spanned.getSpanStart(span).coerceIn(0, text.length)
                val end = spanned.getSpanEnd(span).coerceIn(start, text.length)
                val raw = Color(span.foregroundColor)
                val adjusted = ensureReadableColor(raw, surfaceColor, isIncome)
                addStyle(SpanStyle(color = adjusted), start, end)
            }
        }
    }
}

internal fun ensureReadableColor(color: Color, background: Color, isIncome: Boolean): Color {
    val contrast = ColorUtils.calculateContrast(color.toArgb(), background.toArgb())
    if (contrast >= 3.0) {
        return color
    }
    val fallback = if (isIncome) {
        Color(PreferenceManager.getDefaultColorIncome())
    } else {
        Color(PreferenceManager.getDefaultColorExpense())
    }
    if (ColorUtils.calculateContrast(fallback.toArgb(), background.toArgb()) >= 3.0) {
        return fallback
    }
    val isDarkBg = ColorUtils.calculateLuminance(background.toArgb()) < 0.5
    return if (isDarkBg) {
        if (isIncome) Color(0xFF81C784) else Color(0xFFE57373)
    } else {
        if (isIncome) Color(0xFF1B5E20) else Color(0xFFB71C1C)
    }
}

private const val MIN_AVATAR_ICON_CONTRAST = 4.5

internal fun resolveAvatarColors(
    rawColor: Color,
    containerSurface: Color,
    isDarkSurface: Boolean
): Pair<Color, Color> {
    val rawArgb = rawColor.toArgb()
    val surfaceArgb = containerSurface.toArgb()
    val bgAlpha = if (isDarkSurface) 0.22f else 0.16f
    val initialBg = rawColor.copy(alpha = bgAlpha)
    val compositedBgArgb = ColorUtils.compositeColors(initialBg.toArgb(), surfaceArgb)

    val useTintForDarkBg = isDarkSurface && ColorUtils.calculateLuminance(rawArgb) < 0.08
    val adjustedTint = if (ColorUtils.calculateContrast(rawArgb, compositedBgArgb) >= MIN_AVATAR_ICON_CONTRAST) {
        rawColor
    } else {
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(rawArgb, hsl)
        if (!isDarkSurface && hsl[0] in 46f..68f && hsl[1] > 0.25f) {
            hsl[0] = (hsl[0] - 12f).coerceAtLeast(36f)
        }
        var low = if (isDarkSurface) hsl[2] else 0f
        var high = if (isDarkSurface) 1f else hsl[2]
        var bestL = if (isDarkSurface) 1f else 0f
        repeat(16) {
            val mid = (low + high) * 0.5f
            hsl[2] = mid
            val candidateArgb = ColorUtils.HSLToColor(hsl)
            val candidateBg = if (useTintForDarkBg) {
                ColorUtils.compositeColors(Color(candidateArgb).copy(alpha = bgAlpha).toArgb(), surfaceArgb)
            } else {
                compositedBgArgb
            }
            val contrast = ColorUtils.calculateContrast(candidateArgb, candidateBg)
            if (contrast >= MIN_AVATAR_ICON_CONTRAST) {
                bestL = mid
                if (isDarkSurface) high = mid else low = mid
            } else {
                if (isDarkSurface) low = mid else high = mid
            }
        }
        hsl[2] = bestL
        Color(ColorUtils.HSLToColor(hsl))
    }

    val bgColor = if (useTintForDarkBg) {
        adjustedTint.copy(alpha = bgAlpha)
    } else {
        initialBg
    }
    return bgColor to adjustedTint
}

private val parsedHexColorCache = ConcurrentHashMap<String, Color>()

private fun parseHexColorOrNull(hex: String?): Color? {
    if (hex.isNullOrBlank()) {
        return null
    }
    parsedHexColorCache[hex]?.let { return it }
    val parsed = runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrNull() ?: return null
    parsedHexColorCache[hex] = parsed
    return parsed
}
