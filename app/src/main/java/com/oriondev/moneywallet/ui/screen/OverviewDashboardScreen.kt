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

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.theme.GoogleSansCodeFontFamily
import com.oriondev.moneywallet.ui.theme.LocalCashLedgerColors
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import java.util.Date

private val ArrowForwardSmallIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ArrowForwardSmall",
        defaultWidth = 18.dp,
        defaultHeight = 18.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 4f)
            lineToRelative(-1.41f, 1.41f)
            lineTo(16.17f, 11f)
            horizontalLineTo(4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(12.17f)
            lineToRelative(-5.58f, 5.59f)
            lineTo(12f, 20f)
            lineToRelative(8f, -8f)
            close()
        }
    }.build()
}

private val ArrowDownSmallIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ArrowDownSmall",
        defaultWidth = 16.dp,
        defaultHeight = 16.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(20f, 12f)
            lineToRelative(-1.41f, -1.41f)
            lineTo(13f, 16.17f)
            verticalLineTo(4f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(12.17f)
            lineToRelative(-5.58f, -5.59f)
            lineTo(4f, 12f)
            lineToRelative(8f, 8f)
            lineToRelative(8f, -8f)
            close()
        }
    }.build()
}

private val ArrowUpSmallIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ArrowUpSmall",
        defaultWidth = 16.dp,
        defaultHeight = 16.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(4f, 12f)
            lineToRelative(1.41f, 1.41f)
            lineTo(11f, 7.83f)
            verticalLineTo(20f)
            horizontalLineToRelative(2f)
            verticalLineTo(7.83f)
            lineToRelative(5.58f, 5.59f)
            lineTo(20f, 12f)
            lineToRelative(-8f, -8f)
            lineToRelative(-8f, 8f)
            close()
        }
    }.build()
}

private val ExportUploadIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ExportUpload",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(5f, 20f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-2f)
            horizontalLineTo(5f)
            verticalLineToRelative(2f)
            close()
            moveTo(5f, 10f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(-6f)
            horizontalLineToRelative(4f)
            lineToRelative(-7f, -7f)
            lineToRelative(-7f, 7f)
            close()
        }
    }.build()
}

private val DragHandleIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "DragHandle",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(20f, 9f)
            horizontalLineTo(4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(16f)
            verticalLineTo(9f)
            close()
            moveTo(4f, 15f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(-2f)
            horizontalLineTo(4f)
            verticalLineToRelative(2f)
            close()
        }
    }.build()
}

private const val HOME_QUICK_ACTIONS_LIMIT = 4
private const val RECENT_ACTIVITY_HOME_LIMIT = 3

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun OverviewDashboardScreen(
    uiState: OverviewDashboardUiState,
    quickActions: List<OverviewQuickAction>,
    appearance: FinancialAppearanceConfig,
    showWalletSelector: Boolean,
    showQuickActionsSheet: Boolean,
    onSearchClick: () -> Unit,
    onOpenWalletSelector: () -> Unit,
    onDismissWalletSelector: () -> Unit,
    onSelectWallet: (Long, String?) -> Unit,
    onManageWalletsClick: () -> Unit,
    onPeriodSelected: (DashboardPeriod) -> Unit,
    onCategoryClick: (Long, Date, Date) -> Unit,
    onQuickActionClick: (OverviewQuickAction) -> Unit,
    onReorderQuickActions: (List<OverviewQuickAction>) -> Unit,
    onOpenQuickActionsSheet: () -> Unit,
    onDismissQuickActionsSheet: () -> Unit,
    onSeeAllTransactionsClick: () -> Unit,
    onRecentTransactionClick: (Long) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = appearance.isDark
    val canvasColor = colorScheme.background
    val semanticColors = LocalCashLedgerColors.current
    val layoutDirection = LocalLayoutDirection.current
    val systemInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout).asPaddingValues()
    val startInset = systemInsets.calculateStartPadding(layoutDirection)
    val endInset = systemInsets.calculateEndPadding(layoutDirection)
    val topInset = systemInsets.calculateTopPadding()

    val recentItems = remember(uiState.recentTransactions) {
        uiState.recentTransactions.take(RECENT_ACTIVITY_HOME_LIMIT)
    }
    val homeQuickActions = remember(quickActions) {
        quickActions.take(HOME_QUICK_ACTIONS_LIMIT)
    }
    val incomeColor = appearance.customIncomeColor ?: semanticColors.incomeColor
    val expenseColor = appearance.customExpenseColor ?: semanticColors.expenseColor

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasColor),
        contentAlignment = Alignment.TopCenter
    ) {
        val contentModifier = if (maxWidth >= 600.dp) {
            Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
        } else {
            Modifier.fillMaxSize()
        }

        Column(
            modifier = contentModifier
                .padding(start = startInset, top = topInset, end = endInset)
        ) {
            OverviewTopSearchBar(
                activeWallet = uiState.activeWallet,
                isTotalWallet = uiState.currentWalletId == PreferenceManager.TOTAL_WALLET_ID,
                isDark = isDark,
                onSearchClick = onSearchClick,
                onAvatarClick = onOpenWalletSelector
            )

            if (uiState.isInitialLoading && uiState.chartPoints.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .testTag("overview_dashboard_body"),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    OverviewHeroSection(
                        uiState = uiState,
                        incomeColor = semanticColors.incomeColor,
                        expenseColor = semanticColors.expenseColor,
                        onPeriodSelected = onPeriodSelected
                    )

                    OverviewTopCategoriesRow(
                        categories = uiState.topCategories,
                        surfaceColor = canvasColor,
                        isDark = isDark,
                        onCategoryClick = { catId ->
                            onCategoryClick(catId, uiState.periodStartDate, uiState.periodEndDate)
                        }
                    )

                    OverviewQuickActionsSection(
                        visibleActions = homeQuickActions,
                        allActions = quickActions,
                        onSeeAllClick = onOpenQuickActionsSheet,
                        onQuickActionClick = onQuickActionClick,
                        onReorderQuickActions = onReorderQuickActions
                    )

                    OverviewRecentActivitySection(
                        recentItems = recentItems,
                        isDark = isDark,
                        incomeColor = incomeColor,
                        expenseColor = expenseColor,
                        onSeeAllClick = onSeeAllTransactionsClick,
                        onTransactionClick = onRecentTransactionClick
                    )
                }
            }
        }
    }

    if (showWalletSelector) {
        HomeWalletSelectorSheet(
            currentWalletId = uiState.currentWalletId,
            walletListState = WalletListState(uiState.wallets),
            totalWalletMoney = uiState.totalWalletMoney,
            appearance = appearance,
            onDismiss = onDismissWalletSelector,
            onSelectWallet = onSelectWallet,
            onManageWalletsClick = onManageWalletsClick
        )
    }

    if (showQuickActionsSheet) {
        OverviewAllQuickActionsSheet(
            actions = quickActions,
            isDark = isDark,
            onDismiss = onDismissQuickActionsSheet,
            onActionClick = { action ->
                onDismissQuickActionsSheet()
                onQuickActionClick(action)
            },
            onReorder = onReorderQuickActions
        )
    }
}

@Composable
private fun OverviewTopSearchBar(
    activeWallet: com.oriondev.moneywallet.model.Wallet?,
    isTotalWallet: Boolean,
    isDark: Boolean,
    onSearchClick: () -> Unit,
    onAvatarClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val pillColor = if (isDark) colorScheme.surfaceContainerHigh else colorScheme.surfaceContainer

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .testTag("overview_search_pill"),
            shape = CircleShape,
            color = pillColor,
            onClick = onSearchClick
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_search_black_24dp),
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = stringResource(id = R.string.hint_search_expenses),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Surface(
            onClick = onAvatarClick,
            shape = CircleShape,
            color = Color.Transparent,
            modifier = Modifier
                .size(42.dp)
                .testTag("overview_wallet_avatar")
        ) {
            Box(contentAlignment = Alignment.Center) {
                when {
                    activeWallet != null -> CategoryAvatar(
                        icon = activeWallet.icon,
                        size = 40.dp,
                        containerSurface = colorScheme.surface,
                        isDarkSurface = isDark,
                        contentDescription = stringResource(id = R.string.dialog_wallet_picker_title)
                    )
                    isTotalWallet -> Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_cash_multiple_24dp),
                            contentDescription = stringResource(id = R.string.dialog_wallet_picker_title),
                            tint = colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    else -> Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_icon_account_balance_wallet),
                            contentDescription = stringResource(id = R.string.dialog_wallet_picker_title),
                            tint = colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OverviewHeroSection(
    uiState: OverviewDashboardUiState,
    incomeColor: Color,
    expenseColor: Color,
    onPeriodSelected: (DashboardPeriod) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var periodMenuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 6.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = stringResource(id = R.string.overview_total_balance),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = uiState.totalBalanceFormatted,
                fontFamily = GoogleSansCodeFontFamily,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("overview_hero_amount")
            )

            Spacer(modifier = Modifier.height(2.dp))

            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { periodMenuExpanded = true }
                        .padding(vertical = 2.dp)
                        .testTag("overview_period_selector"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(id = uiState.selectedPeriod.labelRes),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface
                    )
                    Icon(
                        painter = painterResource(id = R.drawable.ic_expand_more_black_24dp),
                        contentDescription = null,
                        tint = colorScheme.onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                }

                DropdownMenu(
                    expanded = periodMenuExpanded,
                    onDismissRequest = { periodMenuExpanded = false }
                ) {
                    DashboardPeriod.entries.forEach { period ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(id = period.labelRes),
                                    fontWeight = FontWeight.Medium
                                )
                            },
                            onClick = {
                                periodMenuExpanded = false
                                onPeriodSelected(period)
                            }
                        )
                    }
                }
            }

            val deltaPct = uiState.deltaPercent
            if (deltaPct != null && !uiState.deltaIsSame) {
                val deltaColor = if (uiState.deltaIsDecrease) incomeColor else expenseColor
                val deltaIcon = if (uiState.deltaIsDecrease) ArrowDownSmallIcon else ArrowUpSmallIcon
                val pctToken = "$deltaPct%"
                val idx = uiState.deltaText.indexOf(pctToken)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = deltaIcon,
                        contentDescription = null,
                        tint = deltaColor,
                        modifier = Modifier.size(14.dp)
                    )
                    if (idx >= 0) {
                        Text(
                            text = buildAnnotatedString {
                                append(uiState.deltaText.substring(0, idx))
                                withStyle(SpanStyle(color = deltaColor, fontWeight = FontWeight.Bold)) {
                                    append(pctToken)
                                }
                                append(uiState.deltaText.substring(idx + pctToken.length))
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(
                            text = uiState.deltaText,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                Text(
                    text = uiState.deltaText,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (uiState.chartPoints.isNotEmpty()) {
            OverviewMiniBarChart(
                points = uiState.chartPoints,
                startLabel = uiState.chartStartLabel,
                endLabel = uiState.chartEndLabel
            )
        }
    }
}

@Composable
private fun OverviewMiniBarChart(
    points: List<DashboardBarPoint>,
    startLabel: String,
    endLabel: String
) {
    val colorScheme = MaterialTheme.colorScheme
    val defaultSelected = (points.size - 1).coerceAtLeast(0)
    var selectedIdx by remember(points.size) { mutableIntStateOf(defaultSelected) }
    val clampedIdx = selectedIdx.coerceIn(0, (points.size - 1).coerceAtLeast(0))
    val activePoint = points.getOrNull(clampedIdx)
    val maxAmount = remember(points) {
        points.maxOfOrNull { it.amount }?.coerceAtLeast(1L) ?: 1L
    }
    val mutedBarColor = colorScheme.primary.copy(alpha = 0.22f)
    val dashColor = colorScheme.primary.copy(alpha = 0.55f)

    Column(
        modifier = Modifier.width(156.dp),
        horizontalAlignment = Alignment.End
    ) {
        if (activePoint != null) {
            Surface(
                shape = CircleShape,
                color = colorScheme.primaryContainer
            ) {
                Text(
                    text = activePoint.formattedAmount,
                    fontFamily = GoogleSansCodeFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Canvas(
                modifier = Modifier
                    .padding(end = 10.dp)
                    .width(2.dp)
                    .height(8.dp)
            ) {
                drawLine(
                    color = dashColor,
                    start = Offset(size.width / 2f, 0f),
                    end = Offset(size.width / 2f, size.height),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            points.forEachIndexed { index, point ->
                val isSelected = index == clampedIdx
                val fraction = (point.amount.toFloat() / maxAmount.toFloat()).coerceIn(0f, 1f)
                val barHeight = (8f + (fraction * 42f)).dp
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(barHeight)
                        .clip(
                            RoundedCornerShape(
                                topStart = 6.dp,
                                topEnd = 6.dp,
                                bottomStart = 3.dp,
                                bottomEnd = 3.dp
                            )
                        )
                        .background(if (isSelected) colorScheme.primary else mutedBarColor)
                        .clickable { selectedIdx = index }
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = startLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurfaceVariant
            )
            Text(
                text = endLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OverviewTopCategoriesRow(
    categories: List<DashboardCategorySummary>,
    surfaceColor: Color,
    isDark: Boolean,
    onCategoryClick: (Long) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    if (categories.isEmpty()) {
        Text(
            text = stringResource(id = R.string.overview_no_categories),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )
        return
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        categories.forEachIndexed { index, category ->
            if (index > 0) {
                VerticalDivider(
                    modifier = Modifier.height(64.dp),
                    thickness = 1.dp,
                    color = colorScheme.outlineVariant
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onCategoryClick(category.categoryId) }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                CategoryAvatar(
                    icon = category.icon,
                    size = 42.dp,
                    containerSurface = surfaceColor,
                    isDarkSurface = isDark,
                    contentDescription = category.name
                )
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = category.formattedAmount,
                    fontFamily = GoogleSansCodeFontFamily,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun OverviewSectionHeader(
    title: String,
    actionLabel: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onSurface
        )
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onActionClick)
                .padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.primary
            )
            Icon(
                imageVector = ArrowForwardSmallIcon,
                contentDescription = null,
                tint = colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun OverviewQuickActionsSection(
    visibleActions: List<OverviewQuickAction>,
    allActions: List<OverviewQuickAction>,
    onSeeAllClick: () -> Unit,
    onQuickActionClick: (OverviewQuickAction) -> Unit,
    onReorderQuickActions: (List<OverviewQuickAction>) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var dragIndex by remember { mutableIntStateOf(-1) }
    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    var slotWidthPx by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        OverviewSectionHeader(
            title = stringResource(id = R.string.overview_quick_actions),
            actionLabel = stringResource(id = R.string.overview_see_all),
            onActionClick = onSeeAllClick
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("overview_quick_actions_row"),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            visibleActions.forEachIndexed { index, action ->
                val isDragging = dragIndex == index
                val canDragInline = !action.isPinned && index in 2 until visibleActions.size
                val dragModifier = if (canDragInline) {
                    Modifier.pointerInput(action, allActions) {
                        detectHorizontalDragGestures(
                            onDragStart = {
                                dragIndex = index
                                dragOffsetX = 0f
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                dragOffsetX += dragAmount
                            },
                            onDragEnd = {
                                val threshold = if (slotWidthPx > 0f) slotWidthPx * 0.45f else 80f
                                val targetIndex = when {
                                    dragOffsetX > threshold && index + 1 < visibleActions.size -> index + 1
                                    dragOffsetX < -threshold && index - 1 >= 2 -> index - 1
                                    else -> index
                                }
                                if (targetIndex != index && !visibleActions[targetIndex].isPinned) {
                                    val updated = allActions.toMutableList()
                                    val moved = updated.removeAt(index)
                                    updated.add(targetIndex, moved)
                                    onReorderQuickActions(updated)
                                }
                                dragIndex = -1
                                dragOffsetX = 0f
                            },
                            onDragCancel = {
                                dragIndex = -1
                                dragOffsetX = 0f
                            }
                        )
                    }
                } else {
                    Modifier
                }

                QuickActionTile(
                    action = action,
                    onClick = { onQuickActionClick(action) },
                    modifier = Modifier
                        .weight(1f)
                        .onSizeChanged { size ->
                            if (size.width > 0) {
                                slotWidthPx = size.width.toFloat()
                            }
                        }
                        .zIndex(if (isDragging) 1f else 0f)
                        .graphicsLayer {
                            translationX = if (isDragging) dragOffsetX else 0f
                            scaleX = if (isDragging) 1.06f else 1f
                            scaleY = if (isDragging) 1.06f else 1f
                        }
                        .then(dragModifier)
                )
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    action: OverviewQuickAction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val homeLabel = stringResource(id = action.homeLabelRes)
    val contentDesc = stringResource(id = action.sheetLabelRes)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag("overview_quick_action_${action.storageKey}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = colorScheme.primaryContainer,
            modifier = Modifier.size(50.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                QuickActionIcon(
                    action = action,
                    tint = colorScheme.primary,
                    contentDescription = contentDesc,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Text(
            text = homeLabel,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickActionIcon(
    action: OverviewQuickAction,
    tint: Color,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    when (action) {
        OverviewQuickAction.EXPORT -> Icon(
            imageVector = ExportUploadIcon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = modifier
        )
        else -> {
            val iconRes = when (action) {
                OverviewQuickAction.EXPENSE -> R.drawable.ic_add_24dp
                OverviewQuickAction.TRANSFER -> R.drawable.ic_transfer_24dp
                OverviewQuickAction.SPENDING_OVERVIEW -> R.drawable.ic_equalizer_24dp
                OverviewQuickAction.CALCULATOR -> R.drawable.ic_calculator_24dp
                OverviewQuickAction.NEW_INCOME -> R.drawable.ic_cash_multiple_24dp
                OverviewQuickAction.NEW_BUDGET -> R.drawable.ic_budget_24dp
                OverviewQuickAction.NEW_SAVING -> R.drawable.ic_saving_24dp
                OverviewQuickAction.NEW_DEBT -> R.drawable.ic_debt_24dp
                OverviewQuickAction.CALENDAR -> R.drawable.ic_calendar_black_24dp
                OverviewQuickAction.EXPORT -> R.drawable.ic_share_black_24dp
            }
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = contentDescription,
                tint = tint,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun OverviewRecentActivitySection(
    recentItems: List<DashboardRecentTransaction>,
    isDark: Boolean,
    incomeColor: Color,
    expenseColor: Color,
    onSeeAllClick: () -> Unit,
    onTransactionClick: (Long) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val itemBackground = if (isDark) colorScheme.surfaceContainerHigh else colorScheme.surfaceContainer

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        OverviewSectionHeader(
            title = stringResource(id = R.string.overview_recent_activity),
            actionLabel = stringResource(id = R.string.overview_see_all),
            onActionClick = onSeeAllClick,
            modifier = Modifier.testTag("overview_recent_activity_header")
        )

        if (recentItems.isEmpty()) {
            Surface(
                shape = SegmentedSingleShape,
                color = itemBackground,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.overview_no_recent_activity),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("overview_recent_segmented_list"),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                recentItems.forEachIndexed { index, item ->
                    OverviewRecentTransactionRow(
                        item = item,
                        shape = staticSegmentedItemShape(index = index, count = recentItems.size),
                        backgroundColor = itemBackground,
                        isDark = isDark,
                        incomeColor = incomeColor,
                        expenseColor = expenseColor,
                        onClick = { onTransactionClick(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun OverviewRecentTransactionRow(
    item: DashboardRecentTransaction,
    shape: RoundedCornerShape,
    backgroundColor: Color,
    isDark: Boolean,
    incomeColor: Color,
    expenseColor: Color,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isIncome = item.direction == Contract.Direction.INCOME
    val amountColor = if (isIncome) incomeColor else expenseColor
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

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("overview_recent_tx_${item.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CategoryAvatar(
            icon = item.icon,
            size = 40.dp,
            containerSurface = backgroundColor,
            isDarkSurface = isDark
        )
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
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (item.splitCategories > 0) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_call_split_24dp),
                        contentDescription = splitDescription,
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            if (hasDescription) {
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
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
                text = item.formattedAmount,
                fontFamily = GoogleSansCodeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = amountColor,
                maxLines = 1
            )
            if (item.formattedDate.isNotEmpty()) {
                Text(
                    text = item.formattedDate,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OverviewAllQuickActionsSheet(
    actions: List<OverviewQuickAction>,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onActionClick: (OverviewQuickAction) -> Unit,
    onReorder: (List<OverviewQuickAction>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colorScheme = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val fallbackStepPx = with(density) { 56.dp.toPx() }
    val itemColor = segmentedListItemColor(colorScheme, isDark)

    var workingOrder by remember(actions) { mutableStateOf(actions) }
    var draggingAction by remember { mutableStateOf<OverviewQuickAction?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var rowHeightPx by remember { mutableFloatStateOf(fallbackStepPx) }
    val firstDraggableIndex = OverviewQuickAction.PINNED_ACTIONS.size

    fun handleDragStart(action: OverviewQuickAction) {
        draggingAction = action
        dragOffsetY = 0f
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun handleDragDelta(deltaY: Float) {
        val active = draggingAction ?: return
        val currentIdx = workingOrder.indexOf(active)
        if (currentIdx < firstDraggableIndex) {
            return
        }
        dragOffsetY += deltaY
        val step = if (rowHeightPx > 0f) rowHeightPx else fallbackStepPx
        val swapThreshold = step * 0.55f
        if (dragOffsetY > swapThreshold && currentIdx + 1 < workingOrder.size) {
            val updated = workingOrder.toMutableList()
            updated.removeAt(currentIdx)
            updated.add(currentIdx + 1, active)
            workingOrder = updated
            dragOffsetY -= step
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        } else if (dragOffsetY < -swapThreshold && currentIdx - 1 >= firstDraggableIndex) {
            val updated = workingOrder.toMutableList()
            updated.removeAt(currentIdx)
            updated.add(currentIdx - 1, active)
            workingOrder = updated
            dragOffsetY += step
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    fun finishDrag() {
        if (draggingAction != null) {
            draggingAction = null
            dragOffsetY = 0f
            onReorder(workingOrder)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = segmentedListCanvasColor(colorScheme, isDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(id = R.string.overview_quick_actions_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Text(
                text = stringResource(id = R.string.overview_quick_actions_reorder_hint),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                workingOrder.forEachIndexed { index, action ->
                    val isDragging = draggingAction == action
                    val shape = staticSegmentedItemShape(index = index, count = workingOrder.size)
                    val rowBg = if (isDragging) colorScheme.secondaryContainer else itemColor
                    val rowLongPressDrag = if (!action.isPinned) {
                        Modifier.pointerInput(action) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = { handleDragStart(action) },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    handleDragDelta(dragAmount.y)
                                },
                                onDragEnd = { finishDrag() },
                                onDragCancel = { finishDrag() }
                            )
                        }
                    } else {
                        Modifier
                    }

                    Surface(
                        onClick = { onActionClick(action) },
                        shape = shape,
                        color = rowBg,
                        shadowElevation = if (isDragging) 6.dp else 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onSizeChanged { size ->
                                if (size.height > 0) {
                                    rowHeightPx = size.height.toFloat()
                                }
                            }
                            .zIndex(if (isDragging) 1f else 0f)
                            .graphicsLayer {
                                if (isDragging) {
                                    translationY = dragOffsetY
                                    scaleX = 1.02f
                                    scaleY = 1.02f
                                }
                            }
                            .then(rowLongPressDrag)
                            .testTag("overview_sheet_action_${action.storageKey}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            QuickActionIcon(
                                action = action,
                                tint = colorScheme.primary,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = stringResource(id = action.sheetLabelRes),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (action.isPinned) {
                                Surface(
                                    shape = CircleShape,
                                    color = colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = stringResource(id = R.string.overview_quick_action_pinned),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .pointerInput(action) {
                                            detectDragGestures(
                                                onDragStart = { handleDragStart(action) },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    handleDragDelta(dragAmount.y)
                                                },
                                                onDragEnd = { finishDrag() },
                                                onDragCancel = { finishDrag() }
                                            )
                                        }
                                        .testTag("overview_sheet_drag_${action.storageKey}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = DragHandleIcon,
                                        contentDescription = null,
                                        tint = colorScheme.onSurfaceVariant,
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
