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

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Attachment
import com.oriondev.moneywallet.model.Money
import com.oriondev.moneywallet.model.Wallet
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.NewEditTransactionActivity
import com.oriondev.moneywallet.ui.theme.GoogleSansCodeFontFamily
import com.oriondev.moneywallet.ui.theme.LocalCashLedgerColors
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.utils.DateFormatter
import com.oriondev.moneywallet.utils.MoneyFormatter
import kotlinx.coroutines.launch
import java.util.Date

sealed interface HomeDetailTarget {
    data object None : HomeDetailTarget
    data class Transaction(val id: Long) : HomeDetailTarget
    data class Transfer(val id: Long) : HomeDetailTarget
}

sealed interface HomeDialogState {
    data object None : HomeDialogState
    data object WalletSelector : HomeDialogState
    data class TransactionDialog(val dialog: TransactionDialogState) : HomeDialogState
    data class ConfirmDeleteTransfer(val transferId: Long) : HomeDialogState
}

@Immutable
data class HomeTransactionsUiState(
    val currentWalletId: Long,
    val walletTitle: String,
    val transactionGroups: List<TransactionPeriodGroup>,
    val collapsedPeriods: Set<String>,
    val isTransactionsInitialLoading: Boolean,
    val isTransactionsRefreshing: Boolean,
    @StringRes val transactionsEmptyMessageRes: Int,
    val transferGroups: List<TransferPeriodGroup>,
    val isTransfersInitialLoading: Boolean,
    val isTransfersRefreshing: Boolean,
    @StringRes val transfersEmptyMessageRes: Int,
    val selectedTransactionIds: Set<Long>,
    val detailTarget: HomeDetailTarget,
    val isDetailOpenOnCompact: Boolean,
    val transactionDetail: TransactionDetailUi?,
    val transferDetail: TransferDetailUi?,
    val isDetailLoading: Boolean,
    val wallets: List<Wallet>,
    val totalWalletMoney: Money? = null
)

private enum class HomeTopBarMode {
    HOME,
    DETAIL,
    SELECTION
}

private val DrawerMenuIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "DrawerMenu",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(3f, 18f)
            horizontalLineToRelative(18f)
            verticalLineToRelative(-2f)
            lineTo(3f, 16f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 13f)
            horizontalLineToRelative(18f)
            verticalLineToRelative(-2f)
            lineTo(3f, 11f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 6f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(18f)
            lineTo(21f, 6f)
            lineTo(3f, 6f)
            close()
        }
    }.build()
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalFoundationApi::class
)
@Composable
fun HomeTransactionsScreen(
    uiState: HomeTransactionsUiState,
    dialogState: HomeDialogState,
    theme: ITheme,
    initialTab: Int,
    onTabChanged: (Int) -> Unit,
    onOpenDrawer: () -> Unit,
    onSearchClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onOpenWalletSelector: () -> Unit,
    onSelectCurrentWallet: (Long, String?) -> Unit,
    onFabClick: (Int) -> Unit,
    onRefreshTransactions: () -> Unit,
    onRefreshTransfers: () -> Unit,
    onTogglePeriod: (String) -> Unit,
    onPeriodReportClick: (Date, Date) -> Unit,
    onTransactionClick: (TransactionRowItem) -> Unit,
    onTransactionLongClick: (TransactionRowItem) -> Unit,
    onTransferClick: (TransferRowItem) -> Unit,
    onClearSelection: () -> Unit,
    onSelectAll: () -> Unit,
    onRequestDeleteSelected: () -> Unit,
    onConfirmDeleteSelected: () -> Unit,
    onRequestMoveSelected: () -> Unit,
    onWalletPicked: (Wallet) -> Unit,
    onConfirmMove: (TransactionDialogState.ConfirmMove) -> Unit,
    onNewWalletClick: () -> Unit,
    onManageWalletsClick: () -> Unit,
    onRequestChangeCategorySelected: () -> Unit,
    onRequestDeleteSingleTransaction: (Long) -> Unit,
    onConfirmDeleteSingleTransaction: (Long) -> Unit,
    onEditTransaction: (Long) -> Unit,
    onDuplicateTransaction: (Long) -> Unit,
    onRequestDeleteTransfer: (Long) -> Unit,
    onConfirmDeleteTransfer: (Long) -> Unit,
    onEditTransfer: (Long) -> Unit,
    onCloseDetail: () -> Unit,
    onAttachmentClick: (Attachment) -> Unit,
    onDismissDialog: () -> Unit
) {
    val motionScheme = MaterialTheme.motionScheme
    val moneyFormatter = remember(theme) { MoneyFormatter.getInstance() }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val pagerState = rememberPagerState(initialPage = initialTab.coerceIn(0, 1), pageCount = { 2 })
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(pagerState.currentPage) {
        onTabChanged(pagerState.currentPage)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedTwoPane = maxWidth >= 840.dp
        val isMediumWidth = maxWidth >= 600.dp && !isExpandedTwoPane
        val hasDetailTarget = uiState.detailTarget !is HomeDetailTarget.None
        val showCompactDetail = !isExpandedTwoPane && uiState.isDetailOpenOnCompact && hasDetailTarget
        val showFab = !showCompactDetail && uiState.selectedTransactionIds.isEmpty()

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
                        uiState.selectedTransactionIds.isNotEmpty() -> HomeTopBarMode.SELECTION
                        showCompactDetail -> HomeTopBarMode.DETAIL
                        else -> HomeTopBarMode.HOME
                    },
                    transitionSpec = {
                        fadeIn(motionScheme.defaultEffectsSpec()) togetherWith
                            fadeOut(motionScheme.fastEffectsSpec())
                    },
                    label = "HomeTransactionsTopBarTransition"
                ) { mode ->
                    when (mode) {
                        HomeTopBarMode.SELECTION -> SelectionTopAppBar(
                            selectedCount = uiState.selectedTransactionIds.size,
                            onClearSelection = onClearSelection,
                            onDeleteClick = onRequestDeleteSelected,
                            onMoveClick = onRequestMoveSelected,
                            onChangeCategoryClick = onRequestChangeCategorySelected,
                            onSelectAllClick = onSelectAll
                        )
                        HomeTopBarMode.DETAIL -> HomeDetailTopAppBar(
                            showBackButton = true,
                            detailTarget = uiState.detailTarget,
                            transactionDetail = uiState.transactionDetail,
                            containerColor = canvasColor,
                            onBackClick = onCloseDetail,
                            onEditTransaction = onEditTransaction,
                            onDuplicateTransaction = onDuplicateTransaction,
                            onDeleteTransaction = onRequestDeleteSingleTransaction,
                            onEditTransfer = onEditTransfer,
                            onDeleteTransfer = onRequestDeleteTransfer
                        )
                        HomeTopBarMode.HOME -> HomeTopAppBar(
                            title = uiState.walletTitle,
                            activeWallet = uiState.wallets.firstOrNull { it.id == uiState.currentWalletId },
                            isTotalWallet = uiState.currentWalletId == PreferenceManager.TOTAL_WALLET_ID,
                            theme = theme,
                            containerColor = canvasColor,
                            scrollBehavior = scrollBehavior,
                            onOpenDrawer = onOpenDrawer,
                            onSearchClick = onSearchClick,
                            onOpenWalletSelector = onOpenWalletSelector
                        )
                    }
                }
            },
            floatingActionButton = {
                AnimatedVisibility(
                    visible = showFab,
                    enter = scaleIn(motionScheme.fastSpatialSpec()) + fadeIn(motionScheme.fastEffectsSpec()),
                    exit = scaleOut(motionScheme.fastSpatialSpec()) + fadeOut(motionScheme.fastEffectsSpec())
                ) {
                    FloatingActionButton(
                        onClick = { onFabClick(pagerState.currentPage) },
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_add_24dp),
                            contentDescription = stringResource(id = R.string.action_new)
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
                    Column(
                        modifier = Modifier
                            .weight(0.46f)
                            .fillMaxHeight()
                    ) {
                        HomeTabRow(
                            selectedTabIndex = pagerState.currentPage,
                            containerColor = canvasColor,
                            onSelectTab = { index ->
                                coroutineScope.launch { pagerState.animateScrollToPage(index) }
                            },
                            onCalendarClick = onCalendarClick
                        )
                        HomePagerContent(
                            pagerState = pagerState,
                            uiState = uiState,
                            moneyFormatter = moneyFormatter,
                            theme = theme,
                            highlightActiveRow = true,
                            maxContentWidth = Dp.Unspecified,
                            bottomInsetPadding = bottomInsetPadding,
                            onRefreshTransactions = onRefreshTransactions,
                            onRefreshTransfers = onRefreshTransfers,
                            onTogglePeriod = onTogglePeriod,
                            onPeriodReportClick = onPeriodReportClick,
                            onTransactionClick = onTransactionClick,
                            onTransactionLongClick = onTransactionLongClick,
                            onTransferClick = onTransferClick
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
                        if (hasDetailTarget) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                HomeDetailTopAppBar(
                                    showBackButton = false,
                                    detailTarget = uiState.detailTarget,
                                    transactionDetail = uiState.transactionDetail,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    onBackClick = onCloseDetail,
                                    onEditTransaction = onEditTransaction,
                                    onDuplicateTransaction = onDuplicateTransaction,
                                    onDeleteTransaction = onRequestDeleteSingleTransaction,
                                    onEditTransfer = onEditTransfer,
                                    onDeleteTransfer = onRequestDeleteTransfer
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                HomeDetailPaneBody(
                                    detailTarget = uiState.detailTarget,
                                    transactionDetail = uiState.transactionDetail,
                                    transferDetail = uiState.transferDetail,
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
                    label = "HomeCompactListDetailTransition"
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
                                HomeDetailPaneBody(
                                    detailTarget = uiState.detailTarget,
                                    transactionDetail = uiState.transactionDetail,
                                    transferDetail = uiState.transferDetail,
                                    isLoading = uiState.isDetailLoading,
                                    moneyFormatter = moneyFormatter,
                                    theme = theme,
                                    onAttachmentClick = onAttachmentClick,
                                    bottomContentPadding = 16.dp + bottomInsetPadding
                                )
                            }
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            HomeTabRow(
                                selectedTabIndex = pagerState.currentPage,
                                containerColor = canvasColor,
                                onSelectTab = { index ->
                                    coroutineScope.launch { pagerState.animateScrollToPage(index) }
                                },
                                onCalendarClick = onCalendarClick
                            )
                            HomePagerContent(
                                pagerState = pagerState,
                                uiState = uiState,
                                moneyFormatter = moneyFormatter,
                                theme = theme,
                                highlightActiveRow = false,
                                maxContentWidth = maxContentWidth,
                                bottomInsetPadding = bottomInsetPadding,
                                onRefreshTransactions = onRefreshTransactions,
                                onRefreshTransfers = onRefreshTransfers,
                                onTogglePeriod = onTogglePeriod,
                                onPeriodReportClick = onPeriodReportClick,
                                onTransactionClick = onTransactionClick,
                                onTransactionLongClick = onTransactionLongClick,
                                onTransferClick = onTransferClick
                            )
                        }
                    }
                }
            }
        }

        HomeDialogs(
            dialogState = dialogState,
            currentWalletId = uiState.currentWalletId,
            wallets = uiState.wallets,
            totalWalletMoney = uiState.totalWalletMoney,
            moneyFormatter = moneyFormatter,
            theme = theme,
            onDismiss = onDismissDialog,
            onSelectCurrentWallet = onSelectCurrentWallet,
            onConfirmDeleteSingleTransaction = onConfirmDeleteSingleTransaction,
            onConfirmDeleteSelected = onConfirmDeleteSelected,
            onWalletPicked = onWalletPicked,
            onConfirmMove = onConfirmMove,
            onNewWalletClick = onNewWalletClick,
            onManageWalletsClick = onManageWalletsClick,
            onConfirmDeleteTransfer = onConfirmDeleteTransfer
        )
    }
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalFoundationApi::class
)
@Composable
private fun HomeTopAppBar(
    title: String,
    activeWallet: Wallet?,
    isTotalWallet: Boolean,
    theme: ITheme,
    containerColor: Color,
    scrollBehavior: TopAppBarScrollBehavior,
    onOpenDrawer: () -> Unit,
    onSearchClick: () -> Unit,
    onOpenWalletSelector: () -> Unit
) {
    val motionScheme = MaterialTheme.motionScheme
    val isScrolled by remember(scrollBehavior) {
        derivedStateOf { scrollBehavior.state.overlappedFraction > 0.01f }
    }
    val scrolledColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val animatedBarContainerColor by animateColorAsState(
        targetValue = if (isScrolled) scrolledColor else containerColor,
        animationSpec = motionScheme.defaultEffectsSpec(),
        label = "HomeSearchAppBarBackground"
    )
    val searchPillColor = if (theme.isDark) {
        MaterialTheme.colorScheme.surfaceContainerHigh
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind { drawRect(animatedBarContainerColor) }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.systemBars.union(WindowInsets.displayCutout)
                        .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
                )
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = CircleShape,
                color = searchPillColor
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(onClick = onSearchClick)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(
                            imageVector = DrawerMenuIcon,
                            contentDescription = stringResource(id = R.string.description_navigation_drawer_open),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (title.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${stringResource(id = R.string.action_search)} · ",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false
                            )
                            MarqueeFadingWalletTitle(
                                walletTitle = title,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Text(
                            text = stringResource(id = R.string.hint_search_something),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp)
                        )
                    }
                    IconButton(onClick = onOpenWalletSelector) {
                        when {
                            activeWallet != null -> CategoryAvatar(icon = activeWallet.icon, size = 32.dp)
                            isTotalWallet -> Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_cash_multiple_24dp),
                                    contentDescription = stringResource(id = R.string.dialog_wallet_picker_title),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            else -> Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_icon_account_balance_wallet),
                                    contentDescription = stringResource(id = R.string.dialog_wallet_picker_title),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MarqueeFadingWalletTitle(
    walletTitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val textStyle = MaterialTheme.typography.bodyLarge
    val textMeasurer = rememberTextMeasurer()
    val measuredWidthPx = remember(walletTitle, textStyle) {
        textMeasurer.measure(AnnotatedString(walletTitle), style = textStyle, maxLines = 1).size.width
    }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.CenterStart
    ) {
        val isOverflowing = measuredWidthPx > constraints.maxWidth
        val textModifier = if (isOverflowing) {
            Modifier
                .fillMaxWidth()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                .drawWithContent {
                    drawContent()
                    val leftFadeWidth = 8.dp.toPx().coerceAtMost(size.width * 0.15f)
                    val rightFadeWidth = 18.dp.toPx().coerceAtMost(size.width * 0.35f)
                    if (leftFadeWidth > 0f) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, Color.Black),
                                startX = 0f,
                                endX = leftFadeWidth
                            ),
                            topLeft = Offset.Zero,
                            size = Size(leftFadeWidth, size.height),
                            blendMode = BlendMode.DstIn
                        )
                    }
                    if (rightFadeWidth > 0f) {
                        val rightStart = size.width - rightFadeWidth
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Black, Color.Transparent),
                                startX = rightStart,
                                endX = size.width
                            ),
                            topLeft = Offset(rightStart, 0f),
                            size = Size(rightFadeWidth, size.height),
                            blendMode = BlendMode.DstIn
                        )
                    }
                }
                .basicMarquee(iterations = Int.MAX_VALUE)
        } else {
            Modifier.fillMaxWidth()
        }

        Text(
            text = walletTitle,
            style = textStyle,
            color = color,
            maxLines = 1,
            softWrap = false,
            modifier = textModifier
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTabRow(
    selectedTabIndex: Int,
    containerColor: Color,
    onSelectTab: (Int) -> Unit,
    onCalendarClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(containerColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PrimaryScrollableTabRow(
                selectedTabIndex = selectedTabIndex,
                modifier = Modifier.weight(1f),
                containerColor = containerColor,
                edgePadding = 16.dp,
                minTabWidth = 0.dp,
                divider = {}
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { onSelectTab(0) },
                    text = {
                        Text(
                            text = stringResource(id = R.string.menu_transaction_tab_transactions),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { onSelectTab(1) },
                    text = {
                        Text(
                            text = stringResource(id = R.string.menu_transaction_tab_transfers),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CompactCalendarChip(onClick = onCalendarClick)
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomePagerContent(
    pagerState: androidx.compose.foundation.pager.PagerState,
    uiState: HomeTransactionsUiState,
    moneyFormatter: MoneyFormatter,
    theme: ITheme,
    highlightActiveRow: Boolean,
    maxContentWidth: Dp,
    bottomInsetPadding: Dp,
    onRefreshTransactions: () -> Unit,
    onRefreshTransfers: () -> Unit,
    onTogglePeriod: (String) -> Unit,
    onPeriodReportClick: (Date, Date) -> Unit,
    onTransactionClick: (TransactionRowItem) -> Unit,
    onTransactionLongClick: (TransactionRowItem) -> Unit,
    onTransferClick: (TransferRowItem) -> Unit
) {
    HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = 1,
        modifier = Modifier.fillMaxSize()
    ) { page ->
        if (page == 0) {
            val activeTxId = (uiState.detailTarget as? HomeDetailTarget.Transaction)?.id ?: 0L
            val txState = remember(uiState, activeTxId) {
                TransactionListUiState(
                    title = uiState.walletTitle,
                    filterLabel = null,
                    groups = uiState.transactionGroups,
                    collapsedPeriods = uiState.collapsedPeriods,
                    isInitialLoading = uiState.isTransactionsInitialLoading,
                    isRefreshing = uiState.isTransactionsRefreshing,
                    emptyMessageRes = uiState.transactionsEmptyMessageRes,
                    selectedIds = uiState.selectedTransactionIds,
                    activeTransactionId = activeTxId,
                    isDetailOpenOnCompact = uiState.isDetailOpenOnCompact,
                    detailState = uiState.transactionDetail,
                    isDetailLoading = uiState.isDetailLoading,
                    wallets = uiState.wallets
                )
            }
            TransactionListPane(
                uiState = txState,
                moneyFormatter = moneyFormatter,
                theme = theme,
                highlightActiveRow = highlightActiveRow,
                maxContentWidth = maxContentWidth,
                onRefresh = onRefreshTransactions,
                onTogglePeriod = onTogglePeriod,
                onTransactionClick = onTransactionClick,
                onTransactionLongClick = onTransactionLongClick,
                bottomContentPadding = 96.dp + bottomInsetPadding,
                emptyBottomPadding = bottomInsetPadding,
                onHeaderReportClick = onPeriodReportClick
            )
        } else {
            val activeTransferId = (uiState.detailTarget as? HomeDetailTarget.Transfer)?.id ?: 0L
            TransferListPane(
                groups = uiState.transferGroups,
                isInitialLoading = uiState.isTransfersInitialLoading,
                isRefreshing = uiState.isTransfersRefreshing,
                emptyMessageRes = uiState.transfersEmptyMessageRes,
                activeTransferId = activeTransferId,
                highlightActiveRow = highlightActiveRow,
                maxContentWidth = maxContentWidth,
                moneyFormatter = moneyFormatter,
                theme = theme,
                onRefresh = onRefreshTransfers,
                onTransferClick = onTransferClick,
                bottomContentPadding = 96.dp + bottomInsetPadding,
                emptyBottomPadding = bottomInsetPadding
            )
        }
    }
}

@Composable
private fun HomeDetailTopAppBar(
    showBackButton: Boolean,
    detailTarget: HomeDetailTarget,
    transactionDetail: TransactionDetailUi?,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    onBackClick: () -> Unit,
    onEditTransaction: (Long) -> Unit,
    onDuplicateTransaction: (Long) -> Unit,
    onDeleteTransaction: (Long) -> Unit,
    onEditTransfer: (Long) -> Unit,
    onDeleteTransfer: (Long) -> Unit
) {
    when (detailTarget) {
        HomeDetailTarget.None -> Unit
        is HomeDetailTarget.Transaction -> DetailTopAppBar(
            showBackButton = showBackButton,
            titleRes = R.string.title_fragment_item_transaction,
            canDuplicate = transactionDetail?.type == NewEditTransactionActivity.TYPE_STANDARD,
            containerColor = containerColor,
            onBackClick = onBackClick,
            onEditClick = { onEditTransaction(detailTarget.id) },
            onDuplicateClick = { onDuplicateTransaction(detailTarget.id) },
            onDeleteClick = { onDeleteTransaction(detailTarget.id) }
        )
        is HomeDetailTarget.Transfer -> DetailTopAppBar(
            showBackButton = showBackButton,
            titleRes = R.string.title_fragment_item_transfer,
            canDuplicate = false,
            containerColor = containerColor,
            onBackClick = onBackClick,
            onEditClick = { onEditTransfer(detailTarget.id) },
            onDuplicateClick = {},
            onDeleteClick = { onDeleteTransfer(detailTarget.id) }
        )
    }
}

@Composable
private fun HomeDetailPaneBody(
    detailTarget: HomeDetailTarget,
    transactionDetail: TransactionDetailUi?,
    transferDetail: TransferDetailUi?,
    isLoading: Boolean,
    moneyFormatter: MoneyFormatter,
    theme: ITheme,
    onAttachmentClick: (Attachment) -> Unit,
    bottomContentPadding: Dp = 16.dp
) {
    when (detailTarget) {
        HomeDetailTarget.None -> EmptyDetailPlaceholder()
        is HomeDetailTarget.Transaction -> TransactionDetailContent(
            detail = transactionDetail,
            isLoading = isLoading,
            moneyFormatter = moneyFormatter,
            theme = theme,
            onAttachmentClick = onAttachmentClick,
            bottomContentPadding = bottomContentPadding
        )
        is HomeDetailTarget.Transfer -> TransferDetailContent(
            detail = transferDetail,
            isLoading = isLoading,
            moneyFormatter = moneyFormatter,
            theme = theme,
            onAttachmentClick = onAttachmentClick,
            bottomContentPadding = bottomContentPadding
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransferListPane(
    groups: List<TransferPeriodGroup>,
    isInitialLoading: Boolean,
    isRefreshing: Boolean,
    @StringRes emptyMessageRes: Int,
    activeTransferId: Long,
    highlightActiveRow: Boolean,
    maxContentWidth: Dp,
    moneyFormatter: MoneyFormatter,
    theme: ITheme,
    onRefresh: () -> Unit,
    onTransferClick: (TransferRowItem) -> Unit,
    bottomContentPadding: Dp = 96.dp,
    emptyBottomPadding: Dp = 0.dp
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            isInitialLoading && groups.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = emptyBottomPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            groups.isEmpty() -> {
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
                                    painter = painterResource(id = R.drawable.ic_transfer_24dp),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        Text(
                            text = stringResource(id = emptyMessageRes),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            else -> {
                val isDark = theme.isDark
                val defaultItemColor = segmentedListItemColor(MaterialTheme.colorScheme, isDark)
                val activeItemColor = MaterialTheme.colorScheme.surfaceContainerHigh
                val listState = rememberLazyListState()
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
                        state = listState,
                        modifier = listModifier,
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 12.dp,
                            bottom = bottomContentPadding
                        ),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        groups.forEachIndexed { groupIndex, group ->
                            item(
                                key = "transfer_header_${group.key}",
                                contentType = "transfer_header"
                            ) {
                                TransferPeriodHeaderCard(
                                    startDate = group.startDate,
                                    endDate = group.endDate,
                                    formattedDateRange = group.formattedDateRange,
                                    topPadding = if (groupIndex > 0) 14.dp else 0.dp
                                )
                            }
                            val groupSize = group.transfers.size
                            itemsIndexed(
                                items = group.transfers,
                                key = { _, item -> "transfer_${item.id}" },
                                contentType = { _, _ -> "transfer_row" }
                            ) { index, item ->
                                TransferRowCard(
                                    item = item,
                                    itemShape = staticSegmentedItemShape(index = index, count = groupSize),
                                    highlightActiveRow = highlightActiveRow,
                                    isActive = highlightActiveRow && activeTransferId == item.id,
                                    defaultItemColor = defaultItemColor,
                                    activeItemColor = activeItemColor,
                                    isDarkSurface = isDark,
                                    moneyFormatter = moneyFormatter,
                                    onItemClick = onTransferClick
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransferPeriodHeaderCard(
    startDate: Date,
    endDate: Date,
    formattedDateRange: String?,
    topPadding: Dp = 0.dp
) {
    val context = LocalContext.current
    val dateRangeText = formattedDateRange ?: remember(startDate, endDate) {
        DateFormatter.getDateRange(context, startDate, endDate)
    }
    Text(
        text = dateRangeText,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = topPadding, start = 4.dp, end = 4.dp, bottom = 6.dp)
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TransferRowCard(
    item: TransferRowItem,
    itemShape: Shape,
    highlightActiveRow: Boolean,
    isActive: Boolean,
    defaultItemColor: Color,
    activeItemColor: Color,
    isDarkSurface: Boolean,
    moneyFormatter: MoneyFormatter,
    onItemClick: (TransferRowItem) -> Unit
) {
    val backgroundColor = if (highlightActiveRow) {
        val animated by animateColorAsState(
            targetValue = if (isActive) activeItemColor else defaultItemColor,
            animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
            label = "TransferRowBackground"
        )
        animated
    } else {
        defaultItemColor
    }
    val amountText = item.formattedAmount ?: remember(item.currency, item.moneyFrom, moneyFormatter) {
        moneyFormatter.getNotTintedString(item.currency, item.moneyFrom)
    }
    val dateText = item.formattedDate ?: remember(item.date) {
        item.date?.let { DateFormatter.getFormattedDate(it) }.orEmpty()
    }
    val routeText = remember(item.walletFromName, item.walletToName) {
        "${item.walletFromName} -> ${item.walletToName}"
    }
    val hasDescription = item.description.isNotBlank()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(itemShape)
            .background(backgroundColor)
            .clickable { onItemClick(item) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CategoryAvatar(
            icon = item.walletToIcon,
            size = 40.dp,
            containerSurface = defaultItemColor,
            isDarkSurface = isDarkSurface
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = routeText,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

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
                color = MaterialTheme.colorScheme.onSurface,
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

@Composable
private fun TransferDetailContent(
    detail: TransferDetailUi?,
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

    val amountString = remember(detail.currency, detail.moneyFrom, moneyFormatter) {
        moneyFormatter.getNotTintedString(
            detail.currency,
            detail.moneyFrom,
            MoneyFormatter.CurrencyMode.ALWAYS_HIDDEN
        )
    }
    val taxString = remember(detail.currency, detail.taxMoney, moneyFormatter) {
        detail.taxMoney?.let { moneyFormatter.getNotTintedString(detail.currency, it) }
    }
    val dateTimeText = remember(detail.date) {
        detail.date?.let { DateFormatter.getFormattedDateTime(it) }
    }
    val routeText = remember(detail.walletFromName, detail.walletToName) {
        "${detail.walletFromName.orEmpty()} -> ${detail.walletToName.orEmpty()}"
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
            color = MaterialTheme.colorScheme.surfaceContainerHigh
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
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_transfer_24dp),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = routeText,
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
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = amountString,
                        fontFamily = GoogleSansCodeFontFamily,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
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
                if (!dateTimeText.isNullOrBlank()) {
                    add(DetailField(R.drawable.ic_today_black_24dp, R.string.hint_date, dateTimeText))
                }
                if (!detail.walletFromName.isNullOrBlank()) {
                    add(DetailField(R.drawable.ic_folder_black_24dp, R.string.hint_wallet_from, detail.walletFromName))
                }
                if (!detail.walletToName.isNullOrBlank()) {
                    add(DetailField(R.drawable.ic_folder_black_24dp, R.string.hint_wallet_to, detail.walletToName))
                }
                if (!taxString.isNullOrBlank()) {
                    add(DetailField(R.drawable.ic_mode_edit_black_24dp, R.string.hint_tax, taxString))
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

@Composable
private fun HomeDialogs(
    dialogState: HomeDialogState,
    currentWalletId: Long,
    wallets: List<Wallet>,
    totalWalletMoney: Money?,
    moneyFormatter: MoneyFormatter,
    theme: ITheme,
    onDismiss: () -> Unit,
    onSelectCurrentWallet: (Long, String?) -> Unit,
    onConfirmDeleteSingleTransaction: (Long) -> Unit,
    onConfirmDeleteSelected: () -> Unit,
    onWalletPicked: (Wallet) -> Unit,
    onConfirmMove: (TransactionDialogState.ConfirmMove) -> Unit,
    onNewWalletClick: () -> Unit,
    onManageWalletsClick: () -> Unit,
    onConfirmDeleteTransfer: (Long) -> Unit
) {
    when (dialogState) {
        HomeDialogState.None -> Unit
        HomeDialogState.WalletSelector -> {
            HomeWalletSelectorSheet(
                currentWalletId = currentWalletId,
                wallets = wallets,
                totalWalletMoney = totalWalletMoney,
                moneyFormatter = moneyFormatter,
                theme = theme,
                onDismiss = onDismiss,
                onSelectWallet = onSelectCurrentWallet,
                onManageWalletsClick = onManageWalletsClick
            )
        }
        is HomeDialogState.TransactionDialog -> {
            TransactionDialogs(
                dialogState = dialogState.dialog,
                wallets = wallets,
                onDismiss = onDismiss,
                onConfirmDeleteSingle = onConfirmDeleteSingleTransaction,
                onConfirmDeleteSelected = onConfirmDeleteSelected,
                onWalletPicked = onWalletPicked,
                onConfirmMove = onConfirmMove,
                onNewWalletClick = onNewWalletClick
            )
        }
        is HomeDialogState.ConfirmDeleteTransfer -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(id = R.string.title_warning)) },
                text = { Text(stringResource(id = R.string.message_delete_transfer)) },
                confirmButton = {
                    TextButton(onClick = { onConfirmDeleteTransfer(dialogState.transferId) }) {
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
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeWalletSelectorSheet(
    currentWalletId: Long,
    wallets: List<Wallet>,
    totalWalletMoney: Money?,
    moneyFormatter: MoneyFormatter,
    theme: ITheme,
    onDismiss: () -> Unit,
    onSelectWallet: (Long, String?) -> Unit,
    onManageWalletsClick: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cardColor = segmentedListItemColor(MaterialTheme.colorScheme, theme.isDark)
    val selectedCardColor = MaterialTheme.colorScheme.secondaryContainer
    val totalName = stringResource(id = R.string.total_wallet_name)
    val showTotalEntry = wallets.isNotEmpty() && totalWalletMoney != null && totalWalletMoney.numberOfCurrencies > 0

    val semanticColors = LocalCashLedgerColors.current
    val rawIncomeColor = if (PreferenceManager.hasCustomIncomeColor()) {
        Color(
            theme.getVisibleColor(
                PreferenceManager.getCurrentIncomeColor(),
                semanticColors.incomeColor.toArgb()
            )
        )
    } else {
        semanticColors.incomeColor
    }
    val rawExpenseColor = if (PreferenceManager.hasCustomExpenseColor()) {
        Color(
            theme.getVisibleColor(
                PreferenceManager.getCurrentExpenseColor(),
                semanticColors.expenseColor.toArgb()
            )
        )
    } else {
        semanticColors.expenseColor
    }
    val incomeDefaultColor = remember(rawIncomeColor, cardColor) {
        ensureReadableColor(rawIncomeColor, cardColor, isIncome = true)
    }
    val expenseDefaultColor = remember(rawExpenseColor, cardColor) {
        ensureReadableColor(rawExpenseColor, cardColor, isIncome = false)
    }
    val incomeSelectedColor = remember(rawIncomeColor, selectedCardColor) {
        ensureReadableColor(rawIncomeColor, selectedCardColor, isIncome = true)
    }
    val expenseSelectedColor = remember(rawExpenseColor, selectedCardColor) {
        ensureReadableColor(rawExpenseColor, selectedCardColor, isIncome = false)
    }
    val neutralDefaultColor = MaterialTheme.colorScheme.onSurfaceVariant
    val neutralSelectedColor = MaterialTheme.colorScheme.onSecondaryContainer

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = segmentedListCanvasColor(MaterialTheme.colorScheme, theme.isDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(id = R.string.dialog_wallet_picker_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedButton(onClick = onManageWalletsClick) {
                    Text(text = stringResource(id = R.string.action_manage_wallets))
                }
            }

            if (wallets.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = cardColor
                ) {
                    Text(
                        text = stringResource(id = R.string.msg_no_wallet_found),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    itemsIndexed(
                        items = wallets,
                        key = { _, wallet -> "wallet_pick_${wallet.id}" }
                    ) { index, wallet ->
                        val isSelected = wallet.id == currentWalletId
                        val shape = rememberSegmentedItemShape(
                            index = index,
                            count = wallets.size,
                            isSelected = isSelected,
                            animateShape = false
                        )
                        val rowColor = if (isSelected) selectedCardColor else cardColor
                        val netBalance = wallet.startMoney + wallet.totalMoney
                        val balanceText = remember(wallet.currency, netBalance, moneyFormatter) {
                            moneyFormatter.getNotTintedString(wallet.currency, netBalance)
                        }
                        val balanceColor = resolveLedgerAmountColor(
                            amount = netBalance,
                            isSelected = isSelected,
                            incomeDefault = incomeDefaultColor,
                            expenseDefault = expenseDefaultColor,
                            neutralDefault = neutralDefaultColor,
                            incomeSelected = incomeSelectedColor,
                            expenseSelected = expenseSelectedColor,
                            neutralSelected = neutralSelectedColor
                        )
                        val textWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = shape,
                            color = rowColor
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectWallet(wallet.id, wallet.name) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                CategoryAvatar(icon = wallet.icon, size = 40.dp)
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = wallet.name.orEmpty(),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = textWeight,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = balanceText,
                                        fontFamily = GoogleSansCodeFontFamily,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = textWeight,
                                        color = balanceColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_check_black_24dp),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (showTotalEntry && totalWalletMoney != null) {
                        item(key = "wallet_pick_total_divider") {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                        }

                        item(key = "wallet_pick_total") {
                            val isSelected = currentWalletId == PreferenceManager.TOTAL_WALLET_ID
                            val rowColor = if (isSelected) selectedCardColor else cardColor
                            val totalNet = totalWalletMoney.currencyMoneys.values.sum()
                            val totalBalanceText = remember(totalWalletMoney, moneyFormatter) {
                                moneyFormatter.getNotTintedString(totalWalletMoney)
                            }
                            val totalBalanceColor = resolveLedgerAmountColor(
                                amount = totalNet,
                                isSelected = isSelected,
                                incomeDefault = incomeDefaultColor,
                                expenseDefault = expenseDefaultColor,
                                neutralDefault = neutralDefaultColor,
                                incomeSelected = incomeSelectedColor,
                                expenseSelected = expenseSelectedColor,
                                neutralSelected = neutralSelectedColor
                            )
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                color = rowColor
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectWallet(PreferenceManager.TOTAL_WALLET_ID, totalName) }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_cash_multiple_24dp),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = totalName,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = totalBalanceText,
                                            fontFamily = GoogleSansCodeFontFamily,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = totalBalanceColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_check_black_24dp),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(20.dp)
                                        )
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

private fun resolveLedgerAmountColor(
    amount: Long,
    isSelected: Boolean,
    incomeDefault: Color,
    expenseDefault: Color,
    neutralDefault: Color,
    incomeSelected: Color,
    expenseSelected: Color,
    neutralSelected: Color
): Color {
    return when {
        amount > 0L -> if (isSelected) incomeSelected else incomeDefault
        amount < 0L -> if (isSelected) expenseSelected else expenseDefault
        else -> if (isSelected) neutralSelected else neutralDefault
    }
}
