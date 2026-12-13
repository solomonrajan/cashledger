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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.theme.GoogleSansCodeFontFamily
import com.oriondev.moneywallet.ui.theme.LocalCashLedgerColors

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

private const val RECENT_ACTIVITY_HOME_LIMIT = 3

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun OverviewDashboardScreen(
    uiState: OverviewDashboardUiState,
    appearance: FinancialAppearanceConfig,
    showWalletSelector: Boolean,
    onSearchClick: () -> Unit,
    onOpenWalletSelector: () -> Unit,
    onDismissWalletSelector: () -> Unit,
    onSelectWallet: (Long, String?) -> Unit,
    onManageWalletsClick: () -> Unit,
    onPeriodSelected: (DashboardPeriod) -> Unit,
    onAddTransactionClick: () -> Unit,
    onAddTransferClick: () -> Unit,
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
                        .padding(bottom = 12.dp)
                        .testTag("overview_dashboard_body"),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    OverviewHeroSection(
                        uiState = uiState,
                        incomeColor = semanticColors.incomeColor,
                        expenseColor = semanticColors.expenseColor,
                        onPeriodSelected = onPeriodSelected
                    )

                    OverviewPrimaryActionButtons(
                        onAddTransactionClick = onAddTransactionClick,
                        onAddTransferClick = onAddTransferClick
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
                text = stringResource(id = R.string.overview_net_worth),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = uiState.netWorthFormatted,
                fontFamily = GoogleSansCodeFontFamily,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("overview_hero_amount")
            )

            if (uiState.netWorthBreakdownText.isNotEmpty()) {
                Text(
                    text = uiState.netWorthBreakdownText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("overview_net_worth_breakdown")
                )
            }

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
private fun OverviewPrimaryActionButtons(
    onAddTransactionClick: () -> Unit,
    onAddTransferClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag("overview_action_buttons"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Button(
            onClick = onAddTransactionClick,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = colorScheme.primary,
                contentColor = colorScheme.onPrimary
            ),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .testTag("overview_btn_add_transaction")
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_add_24dp),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(id = R.string.overview_action_add_transaction),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }

        FilledTonalButton(
            onClick = onAddTransferClick,
            shape = CircleShape,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = colorScheme.secondaryContainer,
                contentColor = colorScheme.onSecondaryContainer
            ),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("overview_btn_add_transfer")
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_transfer_24dp),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(id = R.string.overview_action_add_transfer),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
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
