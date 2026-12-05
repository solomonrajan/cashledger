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

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.preference.PreferenceManager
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun OverviewDashboardScreen(
    uiState: OverviewDashboardUiState,
    appearance: FinancialAppearanceConfig,
    showWalletSelector: Boolean,
    showQuickActionsSheet: Boolean,
    onRefresh: () -> Unit,
    onSearchClick: () -> Unit,
    onOpenWalletSelector: () -> Unit,
    onDismissWalletSelector: () -> Unit,
    onSelectWallet: (Long, String?) -> Unit,
    onManageWalletsClick: () -> Unit,
    onPeriodSelected: (DashboardPeriod) -> Unit,
    onCategoryClick: (Long, Date, Date) -> Unit,
    onAddExpenseClick: () -> Unit,
    onTransferClick: () -> Unit,
    onCalculatorClick: () -> Unit,
    onExportClick: () -> Unit,
    onOpenQuickActionsSheet: () -> Unit,
    onDismissQuickActionsSheet: () -> Unit,
    onNewIncomeClick: () -> Unit,
    onNewBudgetClick: () -> Unit,
    onNewSavingClick: () -> Unit,
    onNewDebtClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onSeeAllTransactionsClick: () -> Unit,
    onRecentTransactionClick: (Long) -> Unit,
    onSpendingInsightsClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = appearance.isDark
    val canvasColor = colorScheme.surface
    val semanticColors = LocalCashLedgerColors.current
    val layoutDirection = LocalLayoutDirection.current
    val systemInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout).asPaddingValues()
    val startInset = systemInsets.calculateStartPadding(layoutDirection)
    val endInset = systemInsets.calculateEndPadding(layoutDirection)
    val topInset = systemInsets.calculateTopPadding()
    val bottomInset = systemInsets.calculateBottomPadding()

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

            PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (uiState.isInitialLoading && uiState.chartPoints.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("overview_dashboard_list"),
                        contentPadding = PaddingValues(bottom = 20.dp + bottomInset)
                    ) {
                        item(key = "hero_summary") {
                            OverviewHeroSection(
                                uiState = uiState,
                                incomeColor = semanticColors.incomeColor,
                                expenseColor = semanticColors.expenseColor,
                                onPeriodSelected = onPeriodSelected
                            )
                        }

                        item(key = "top_categories") {
                            OverviewTopCategoriesRow(
                                categories = uiState.topCategories,
                                surfaceColor = canvasColor,
                                isDark = isDark,
                                onCategoryClick = { catId ->
                                    onCategoryClick(catId, uiState.periodStartDate, uiState.periodEndDate)
                                }
                            )
                        }

                        item(key = "quick_actions") {
                            OverviewQuickActionsSection(
                                isDark = isDark,
                                onSeeAllClick = onOpenQuickActionsSheet,
                                onAddExpenseClick = onAddExpenseClick,
                                onTransferClick = onTransferClick,
                                onCalculatorClick = onCalculatorClick,
                                onExportClick = onExportClick
                            )
                        }

                        item(key = "recent_activity_header") {
                            OverviewSectionHeader(
                                title = stringResource(id = R.string.overview_recent_activity),
                                actionLabel = stringResource(id = R.string.overview_see_all),
                                onActionClick = onSeeAllTransactionsClick,
                                modifier = Modifier
                                    .padding(top = 12.dp, bottom = 4.dp)
                                    .testTag("overview_recent_activity_header")
                            )
                        }

                        if (uiState.recentTransactions.isEmpty()) {
                            item(key = "recent_empty") {
                                Text(
                                    text = stringResource(id = R.string.overview_no_recent_activity),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                                )
                            }
                        } else {
                            itemsIndexed(
                                items = uiState.recentTransactions,
                                key = { _, tx -> "overview_tx_${tx.id}" }
                            ) { index, item ->
                                OverviewRecentTransactionRow(
                                    item = item,
                                    surfaceColor = canvasColor,
                                    isDark = isDark,
                                    incomeColor = appearance.customIncomeColor ?: semanticColors.incomeColor,
                                    onClick = { onRecentTransactionClick(item.id) }
                                )
                                if (index < uiState.recentTransactions.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 72.dp, end = 16.dp),
                                        color = colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    )
                                }
                            }
                        }

                        item(key = "spending_insights_card") {
                            OverviewSpendingInsightsCard(
                                insightText = uiState.insightText,
                                isDark = isDark,
                                onClick = onSpendingInsightsClick
                            )
                        }
                    }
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
            isDark = isDark,
            onDismiss = onDismissQuickActionsSheet,
            onAddExpense = {
                onDismissQuickActionsSheet()
                onAddExpenseClick()
            },
            onNewIncome = {
                onDismissQuickActionsSheet()
                onNewIncomeClick()
            },
            onTransfer = {
                onDismissQuickActionsSheet()
                onTransferClick()
            },
            onNewBudget = {
                onDismissQuickActionsSheet()
                onNewBudgetClick()
            },
            onNewSaving = {
                onDismissQuickActionsSheet()
                onNewSavingClick()
            },
            onNewDebt = {
                onDismissQuickActionsSheet()
                onNewDebtClick()
            },
            onCalculator = {
                onDismissQuickActionsSheet()
                onCalculatorClick()
            },
            onCalendar = {
                onDismissQuickActionsSheet()
                onCalendarClick()
            },
            onExport = {
                onDismissQuickActionsSheet()
                onExportClick()
            }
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
    val pillColor = if (isDark) colorScheme.surfaceContainerHigh else colorScheme.surfaceContainerLow

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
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
                .size(44.dp)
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
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 14.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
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
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurface
                    )
                    Icon(
                        painter = painterResource(id = R.drawable.ic_expand_more_black_24dp),
                        contentDescription = null,
                        tint = colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }

                DropdownMenu(
                    expanded = periodMenuExpanded,
                    onDismissRequest = { periodMenuExpanded = false }
                ) {
                    DashboardPeriod.entries.forEach { period ->
                        DropdownMenuItem(
                            text = { Text(text = stringResource(id = period.labelRes)) },
                            onClick = {
                                periodMenuExpanded = false
                                onPeriodSelected(period)
                            }
                        )
                    }
                }
            }

            Text(
                text = uiState.totalExpenseFormatted,
                fontSize = 32.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("overview_hero_amount")
            )

            Spacer(modifier = Modifier.height(2.dp))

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
                                withStyle(SpanStyle(color = deltaColor, fontWeight = FontWeight.SemiBold)) {
                                    append(pctToken)
                                }
                                append(uiState.deltaText.substring(idx + pctToken.length))
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(
                            text = uiState.deltaText,
                            style = MaterialTheme.typography.bodySmall,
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
        modifier = Modifier.width(164.dp),
        horizontalAlignment = Alignment.End
    ) {
        if (activePoint != null) {
            Surface(
                shape = CircleShape,
                color = colorScheme.primaryContainer
            ) {
                Text(
                    text = activePoint.formattedAmount,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Canvas(
                modifier = Modifier
                    .padding(end = 10.dp)
                    .width(2.dp)
                    .height(10.dp)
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
                .height(64.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            points.forEachIndexed { index, point ->
                val isSelected = index == clampedIdx
                val fraction = (point.amount.toFloat() / maxAmount.toFloat()).coerceIn(0f, 1f)
                val barHeight = (10f + (fraction * 54f)).dp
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

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = startLabel,
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant
            )
            Text(
                text = endLabel,
                style = MaterialTheme.typography.labelSmall,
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
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        )
        return
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        categories.forEachIndexed { index, category ->
            if (index > 0) {
                VerticalDivider(
                    modifier = Modifier.height(72.dp),
                    thickness = 1.dp,
                    color = colorScheme.outlineVariant.copy(alpha = 0.6f)
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onCategoryClick(category.categoryId) }
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CategoryAvatar(
                    icon = category.icon,
                    size = 46.dp,
                    containerSurface = surfaceColor,
                    isDarkSurface = isDark,
                    contentDescription = category.name
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = category.formattedAmount,
                    style = MaterialTheme.typography.titleMedium,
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
            fontWeight = FontWeight.SemiBold,
            color = colorScheme.onSurface
        )
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onActionClick)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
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
    isDark: Boolean,
    onSeeAllClick: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onTransferClick: () -> Unit,
    onCalculatorClick: () -> Unit,
    onExportClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 6.dp)
    ) {
        OverviewSectionHeader(
            title = stringResource(id = R.string.overview_quick_actions),
            actionLabel = stringResource(id = R.string.overview_see_all),
            onActionClick = onSeeAllClick
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickActionButton(
                label = stringResource(id = R.string.overview_action_add_expense),
                iconRes = R.drawable.ic_add_24dp,
                isDark = isDark,
                onClick = onAddExpenseClick,
                modifier = Modifier.weight(1f)
            )
            QuickActionButton(
                label = stringResource(id = R.string.overview_action_transfer),
                iconRes = R.drawable.ic_transfer_24dp,
                isDark = isDark,
                onClick = onTransferClick,
                modifier = Modifier.weight(1f)
            )
            QuickActionButton(
                label = stringResource(id = R.string.overview_action_calculator),
                iconRes = R.drawable.ic_calculator_24dp,
                isDark = isDark,
                onClick = onCalculatorClick,
                modifier = Modifier.weight(1f)
            )
            QuickActionVectorButton(
                label = stringResource(id = R.string.overview_action_export),
                icon = ExportUploadIcon,
                isDark = isDark,
                onClick = onExportClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun QuickActionButton(
    label: String,
    @DrawableRes iconRes: Int,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val circleColor = colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.12f)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = circleColor,
            modifier = Modifier.size(54.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = label.replace('\n', ' '),
                    tint = colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colorScheme.onSurface,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickActionVectorButton(
    label: String,
    icon: ImageVector,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val circleColor = colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.12f)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = circleColor,
            modifier = Modifier.size(54.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label.replace('\n', ' '),
                    tint = colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colorScheme.onSurface,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun OverviewRecentTransactionRow(
    item: DashboardRecentTransaction,
    surfaceColor: Color,
    isDark: Boolean,
    incomeColor: Color,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val amountColor = if (item.direction == Contract.Direction.INCOME) {
        incomeColor
    } else {
        colorScheme.onSurface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        CategoryAvatar(
            icon = item.icon,
            size = 42.dp,
            containerSurface = surfaceColor,
            isDarkSurface = isDark
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (item.subtitle.isNotEmpty()) {
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Text(
            text = item.formattedAmount,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = amountColor,
            maxLines = 1
        )
    }
}

@Composable
private fun OverviewSpendingInsightsCard(
    insightText: String,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val containerColor = if (isDark) colorScheme.surfaceContainer else colorScheme.surfaceContainerLow

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("overview_spending_insights_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_equalizer_24dp),
                contentDescription = null,
                tint = colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.overview_spending_insights),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface
                )
                Text(
                    text = insightText,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                painter = painterResource(id = R.drawable.ic_chevron_right_black_24dp),
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OverviewAllQuickActionsSheet(
    isDark: Boolean,
    onDismiss: () -> Unit,
    onAddExpense: () -> Unit,
    onNewIncome: () -> Unit,
    onTransfer: () -> Unit,
    onNewBudget: () -> Unit,
    onNewSaving: () -> Unit,
    onNewDebt: () -> Unit,
    onCalculator: () -> Unit,
    onCalendar: () -> Unit,
    onExport: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colorScheme = MaterialTheme.colorScheme
    val itemColor = segmentedListItemColor(colorScheme, isDark)
    val actions = listOf(
        QuickSheetAction(R.string.overview_action_add_expense, R.drawable.ic_add_24dp, onAddExpense),
        QuickSheetAction(R.string.overview_action_new_income, R.drawable.ic_cash_multiple_24dp, onNewIncome),
        QuickSheetAction(R.string.overview_action_transfer, R.drawable.ic_transfer_24dp, onTransfer),
        QuickSheetAction(R.string.overview_action_new_budget, R.drawable.ic_budget_24dp, onNewBudget),
        QuickSheetAction(R.string.overview_action_new_saving, R.drawable.ic_saving_24dp, onNewSaving),
        QuickSheetAction(R.string.overview_action_new_debt, R.drawable.ic_debt_24dp, onNewDebt),
        QuickSheetAction(R.string.overview_action_calculator, R.drawable.ic_calculator_24dp, onCalculator),
        QuickSheetAction(R.string.overview_action_calendar, R.drawable.ic_calendar_black_24dp, onCalendar),
        QuickSheetAction(R.string.overview_action_export, R.drawable.ic_share_black_24dp, onExport)
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = segmentedListCanvasColor(colorScheme, isDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(id = R.string.overview_quick_actions_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                actions.forEachIndexed { index, item ->
                    val shape = when {
                        actions.size == 1 -> RoundedCornerShape(20.dp)
                        index == 0 -> RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
                        index == actions.lastIndex -> RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
                        else -> RoundedCornerShape(4.dp)
                    }
                    Surface(
                        onClick = item.onClick,
                        shape = shape,
                        color = itemColor,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = item.iconRes),
                                contentDescription = null,
                                tint = colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = stringResource(id = item.labelRes).replace('\n', ' '),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class QuickSheetAction(
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
    val onClick: () -> Unit
)
