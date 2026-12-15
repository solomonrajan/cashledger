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
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Money
import com.oriondev.moneywallet.model.OverviewData
import com.oriondev.moneywallet.model.PeriodMoney
import com.oriondev.moneywallet.model.Wallet
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.screen.components.ExpressiveCenteredColumnBody
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEmptyState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveListRowCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveLoadingState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSectionHeader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveShapeBadge
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.theme.GoogleSansCodeFontFamily
import com.oriondev.moneywallet.ui.theme.LocalCashLedgerColors
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.utils.DateFormatter
import com.oriondev.moneywallet.utils.MoneyFormatter
import kotlin.math.max

@Immutable
internal data class OverviewPeriodRowUi(
    val period: PeriodMoney,
    val label: String,
    val incomeText: String,
    val expenseText: String,
    val netText: String,
    val isNetNegative: Boolean,
    val incomeAmount: Double,
    val expenseAmount: Double
)

internal fun buildOverviewPeriodRows(
    context: Context,
    periods: List<PeriodMoney>
): List<OverviewPeriodRowUi> {
    val formatter = MoneyFormatter.getInstance()
    return periods.map { pm ->
        val label = DateFormatter.getDateRange(context, pm.startDate, pm.endDate)
        val incomeTotal = pm.incomes.currencyMoneys.values.sumOf { it.toDouble() }
        val expenseTotal = pm.expenses.currencyMoneys.values.sumOf { it.toDouble() }
        val netTotal = pm.netIncomes.currencyMoneys.values.sumOf { it.toDouble() }
        OverviewPeriodRowUi(
            period = pm,
            label = label,
            incomeText = formatter.getNotTintedString(pm.incomes),
            expenseText = formatter.getNotTintedString(pm.expenses),
            netText = formatter.getNotTintedString(pm.netIncomes),
            isNetNegative = netTotal < 0.0,
            incomeAmount = incomeTotal,
            expenseAmount = expenseTotal
        )
    }
}

internal fun extractPeriodList(data: OverviewData?): List<PeriodMoney> {
    if (data == null) {
        return emptyList()
    }
    return List(data.getPeriodCount()) { index -> data.getPeriodMoney(index) }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun OverviewAnalyticsScreen(
    title: String,
    subtitle: String? = null,
    allWalletsMode: Boolean,
    currentWalletId: Long,
    activeWallet: Wallet?,
    wallets: List<Wallet>,
    totalWalletMoney: Money?,
    overviewData: OverviewData?,
    isLoading: Boolean,
    appearance: FinancialAppearanceConfig,
    showWalletSelector: Boolean,
    onOpenWalletSelector: () -> Unit,
    onDismissWalletSelector: () -> Unit,
    onSelectWallet: (Long, String?) -> Unit,
    onManageWalletsClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onPeriodClick: (PeriodMoney) -> Unit,
    onNavigateBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val isDark = appearance.isDark
    val canvasColor = segmentedListCanvasColor(colorScheme, isDark)
    val itemColor = segmentedListItemColor(colorScheme, isDark)
    val semanticColors = LocalCashLedgerColors.current
    val incomeColor = appearance.customIncomeColor ?: semanticColors.incomeColor
    val expenseColor = appearance.customExpenseColor ?: semanticColors.expenseColor

    val rows = remember(overviewData, context) {
        buildOverviewPeriodRows(context, extractPeriodList(overviewData))
    }
    var chartModeIndex by remember { mutableIntStateOf(0) }

    ExpressiveScaffold(
        title = title,
        subtitle = subtitle,
        isDark = isDark,
        onNavigateBack = onNavigateBack,
        actions = {
            if (!allWalletsMode) {
                IconButton(
                    onClick = onOpenWalletSelector,
                    shapes = IconButtonDefaults.shapes(),
                    modifier = Modifier.testTag("reports_wallet_selector")
                ) {
                    if (activeWallet != null) {
                        CategoryAvatar(
                            icon = activeWallet.icon,
                            size = 30.dp,
                            containerSurface = canvasColor,
                            isDarkSurface = isDark
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .background(colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(
                                    id = if (currentWalletId == PreferenceManager.TOTAL_WALLET_ID) {
                                        R.drawable.ic_cash_multiple_24dp
                                    } else {
                                        R.drawable.ic_icon_account_balance_wallet
                                    }
                                ),
                                contentDescription = stringResource(id = R.string.dialog_wallet_picker_title),
                                tint = colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
            IconButton(
                onClick = onOpenSettingsClick,
                shapes = IconButtonDefaults.shapes(),
                modifier = Modifier.testTag("reports_settings_button")
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_settings_24dp),
                    contentDescription = stringResource(id = R.string.dialog_overview_setting_title)
                )
            }
        }
    ) { innerPadding ->
        ExpressiveCenteredColumnBody(innerPadding = innerPadding) { bodyPadding ->
            when {
                isLoading -> ExpressiveLoadingState()
                rows.isEmpty() -> ExpressiveEmptyState(
                    message = stringResource(id = R.string.message_no_transaction_found),
                    iconRes = R.drawable.ic_equalizer_24dp
                )
                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("reports_list"),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = 24.dp + bodyPadding.calculateBottomPadding()
                    ),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    item(key = "analytics_chart_card") {
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = itemColor,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        LegendDotLabel(
                                            color = incomeColor,
                                            label = stringResource(id = R.string.hint_incomes)
                                        )
                                        LegendDotLabel(
                                            color = expenseColor,
                                            label = stringResource(id = R.string.hint_expenses)
                                        )
                                    }
                                    SingleChoiceSegmentedButtonRow {
                                        listOf(
                                            stringResource(id = R.string.hint_summary),
                                            stringResource(id = R.string.hint_net_incomes)
                                        ).forEachIndexed { idx, label ->
                                            SegmentedButton(
                                                selected = chartModeIndex == idx,
                                                onClick = { chartModeIndex = idx },
                                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2),
                                                label = {
                                                    Text(
                                                        text = label,
                                                        style = MaterialTheme.typography.labelMediumEmphasized,
                                                        maxLines = 1
                                                    )
                                                }
                                            )
                                        }
                                    }
                                }

                                AnimatedContent(
                                    targetState = chartModeIndex,
                                    label = "AnalyticsChartMode"
                                ) { mode ->
                                    if (mode == 0) {
                                        ExpressivePeriodBarsChart(
                                            rows = rows,
                                            incomeColor = incomeColor,
                                            expenseColor = expenseColor,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(176.dp)
                                        )
                                    } else {
                                        ExpressiveTrendLineChart(
                                            rows = rows,
                                            incomeColor = incomeColor,
                                            expenseColor = expenseColor,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(176.dp)
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    item(key = "periods_header") {
                        ExpressiveSectionHeader(title = stringResource(id = R.string.menu_overview))
                    }

                    itemsIndexed(
                        items = rows,
                        key = { index, row -> "${index}_${row.period.startDate.time}" }
                    ) { index, row ->
                        ExpressiveListRowCard(
                            title = row.label,
                            subtitle = "${row.incomeText}  •  ${row.expenseText}",
                            shape = expressiveSegmentedShape(index, rows.size),
                            containerColor = itemColor,
                            leadingContent = {
                                ExpressiveShapeBadge(
                                    index = index,
                                    iconRes = R.drawable.ic_calendar_black_24dp
                                )
                            },
                            trailingContent = {
                                Text(
                                    text = row.netText,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = GoogleSansCodeFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = if (row.isNetNegative) expenseColor else incomeColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            onClick = { onPeriodClick(row.period) }
                        )
                    }
                }
            }
        }
    }

    if (showWalletSelector) {
        HomeWalletSelectorSheet(
            currentWalletId = currentWalletId,
            walletListState = WalletListState(wallets),
            totalWalletMoney = totalWalletMoney,
            appearance = appearance,
            onDismiss = onDismissWalletSelector,
            onSelectWallet = onSelectWallet,
            onManageWalletsClick = onManageWalletsClick
        )
    }
}

@Composable
internal fun ExpressivePeriodBarsChart(
    rows: List<OverviewPeriodRowUi>,
    incomeColor: Color,
    expenseColor: Color,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    Canvas(modifier = modifier) {
        if (rows.isEmpty()) {
            return@Canvas
        }
        val maxVal = rows.maxOfOrNull { max(it.incomeAmount, it.expenseAmount) }?.coerceAtLeast(1.0) ?: 1.0
        val count = rows.size
        val groupW = size.width / count.toFloat()
        val barW = (groupW * 0.28f).coerceIn(4.dp.toPx(), 18.dp.toPx())
        val gap = (barW * 0.35f).coerceAtLeast(2.dp.toPx())
        val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())

        for (step in 1..3) {
            val y = size.height * (step / 4f)
            drawLine(color = gridColor, start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = 1f)
        }

        rows.forEachIndexed { index, row ->
            val centerX = groupW * (index + 0.5f)
            val incomeH = ((row.incomeAmount / maxVal).toFloat() * (size.height - 8.dp.toPx()))
                .coerceAtLeast(if (row.incomeAmount > 0.0) 6.dp.toPx() else 0f)
            val expenseH = ((row.expenseAmount / maxVal).toFloat() * (size.height - 8.dp.toPx()))
                .coerceAtLeast(if (row.expenseAmount > 0.0) 6.dp.toPx() else 0f)

            if (incomeH > 0f) {
                drawRoundRect(
                    color = incomeColor,
                    topLeft = Offset(centerX - barW - gap * 0.5f, size.height - incomeH),
                    size = Size(barW, incomeH),
                    cornerRadius = corner
                )
            }
            if (expenseH > 0f) {
                drawRoundRect(
                    color = expenseColor,
                    topLeft = Offset(centerX + gap * 0.5f, size.height - expenseH),
                    size = Size(barW, expenseH),
                    cornerRadius = corner
                )
            }
        }
    }
}

@Composable
private fun ExpressiveTrendLineChart(
    rows: List<OverviewPeriodRowUi>,
    incomeColor: Color,
    expenseColor: Color,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    Canvas(modifier = modifier) {
        if (rows.isEmpty()) {
            return@Canvas
        }
        val maxVal = rows.maxOfOrNull { max(it.incomeAmount, it.expenseAmount) }?.coerceAtLeast(1.0) ?: 1.0
        for (step in 1..3) {
            val y = size.height * (step / 4f)
            drawLine(color = gridColor, start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = 1f)
        }
        val incomePath = Path()
        val expensePath = Path()
        val usableH = size.height - 16.dp.toPx()
        val denominator = (rows.size - 1).coerceAtLeast(1)

        rows.forEachIndexed { index, row ->
            val x = if (rows.size == 1) size.width * 0.5f else (index.toFloat() / denominator) * size.width
            val yInc = size.height - 8.dp.toPx() - ((row.incomeAmount / maxVal).toFloat() * usableH)
            val yExp = size.height - 8.dp.toPx() - ((row.expenseAmount / maxVal).toFloat() * usableH)
            if (index == 0) {
                incomePath.moveTo(x, yInc)
                expensePath.moveTo(x, yExp)
            } else {
                incomePath.lineTo(x, yInc)
                expensePath.lineTo(x, yExp)
            }
            drawCircle(color = incomeColor, radius = 4.dp.toPx(), center = Offset(x, yInc))
            drawCircle(color = expenseColor, radius = 4.dp.toPx(), center = Offset(x, yExp))
        }
        if (rows.size > 1) {
            drawPath(
                path = incomePath,
                color = incomeColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = expensePath,
                color = expenseColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun LegendDotLabel(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
