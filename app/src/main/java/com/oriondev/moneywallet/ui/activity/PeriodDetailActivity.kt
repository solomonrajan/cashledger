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

package com.oriondev.moneywallet.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.background.PeriodDetailFlowLoader
import com.oriondev.moneywallet.background.PeriodDetailSummaryLoader
import com.oriondev.moneywallet.model.CategoryMoney
import com.oriondev.moneywallet.model.PeriodDetailFlowData
import com.oriondev.moneywallet.model.PeriodDetailSummaryData
import com.oriondev.moneywallet.model.PeriodMoney
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.screen.CategoryAvatar
import com.oriondev.moneywallet.ui.screen.ExpressivePeriodBarsChart
import com.oriondev.moneywallet.ui.screen.FinancialAppearanceConfig
import com.oriondev.moneywallet.ui.screen.buildOverviewPeriodRows
import com.oriondev.moneywallet.ui.screen.components.ExpressiveCenteredColumnBody
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEmptyState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveListRowCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveLoadingState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSectionHeader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveShapeBadge
import com.oriondev.moneywallet.ui.screen.components.ExpressiveTabBar
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.screen.rememberFinancialAppearanceConfig
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.GoogleSansCodeFontFamily
import com.oriondev.moneywallet.ui.theme.LocalCashLedgerColors
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.DateFormatter
import com.oriondev.moneywallet.utils.DateUtils
import com.oriondev.moneywallet.utils.MoneyFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Date

/**
 * Period detail screen implemented exclusively in Jetpack Compose with Material Design 3 Expressive.
 */
class PeriodDetailActivity : ThemedActivity() {

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mTheme = ThemeEngine.getTheme()
        @Suppress("DEPRECATION")
        val startDate = intent?.getSerializableExtra(START_DATE) as? Date
        @Suppress("DEPRECATION")
        val endDate = intent?.getSerializableExtra(END_DATE) as? Date
        val subtitle = if (startDate != null && endDate != null) {
            DateFormatter.getDateRange(this, startDate, endDate)
        } else {
            null
        }

        setContent {
            var selectedTab by remember { mutableIntStateOf(0) }
            var summaryData by remember { mutableStateOf<PeriodDetailSummaryData?>(null) }
            var incomesData by remember { mutableStateOf<PeriodDetailFlowData?>(null) }
            var expensesData by remember { mutableStateOf<PeriodDetailFlowData?>(null) }

            LaunchedEffect(startDate, endDate) {
                summaryData = withContext(Dispatchers.IO) {
                    val s = startDate ?: Date()
                    val e = endDate ?: Date()
                    val daysBetween = DateUtils.getDaysBetween(s, e)
                    val groupType = when {
                        daysBetween == 0 -> PeriodDetailSummaryLoader.GROUP_BY_HOUR
                        daysBetween in 1..7 -> PeriodDetailSummaryLoader.GROUP_BY_DAY
                        daysBetween in 8..31 -> PeriodDetailSummaryLoader.GROUP_BY_WEEK
                        daysBetween in 32..365 -> PeriodDetailSummaryLoader.GROUP_BY_MONTH
                        else -> PeriodDetailSummaryLoader.GROUP_BY_YEAR
                    }
                    PeriodDetailSummaryLoader(this@PeriodDetailActivity, s, e, groupType).loadInBackground()
                }
                incomesData = withContext(Dispatchers.IO) {
                    PeriodDetailFlowLoader(this@PeriodDetailActivity, startDate, endDate, true).loadInBackground()
                }
                expensesData = withContext(Dispatchers.IO) {
                    PeriodDetailFlowLoader(this@PeriodDetailActivity, startDate, endDate, false).loadInBackground()
                }
            }

            CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                val appearance = rememberFinancialAppearanceConfig(mTheme, themeVersion = mThemeVersion)
                PeriodDetailScreen(
                    subtitle = subtitle,
                    selectedTab = selectedTab,
                    onSelectTab = { selectedTab = it },
                    summaryData = summaryData,
                    incomesData = incomesData,
                    expensesData = expensesData,
                    appearance = appearance,
                    onNavigateBack = { finish() },
                    onPeriodClick = { period ->
                        startActivity(
                            Intent(this, TransactionListActivity::class.java).apply {
                                putExtra(TransactionListActivity.START_DATE, period.startDate)
                                putExtra(TransactionListActivity.END_DATE, period.endDate)
                            }
                        )
                    },
                    onCategoryClick = { categoryId ->
                        startActivity(
                            Intent(this, TransactionListActivity::class.java).apply {
                                putExtra(TransactionListActivity.CATEGORY_ID, categoryId)
                                putExtra(TransactionListActivity.START_DATE, startDate)
                                putExtra(TransactionListActivity.END_DATE, endDate)
                            }
                        )
                    }
                )
            }
        }
    }

    override fun onThemeSetup(theme: ITheme) {
        super.onThemeSetup(theme)
        mTheme = theme
        mThemeVersion++
    }

    override fun getColorBehindStatusBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }

    override fun getColorBehindNavigationBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }

    companion object {
        const val START_DATE = "PeriodDetailActivity::Arguments::StartDate"
        const val END_DATE = "PeriodDetailActivity::Arguments::EndDate"
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PeriodDetailScreen(
    subtitle: String?,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    summaryData: PeriodDetailSummaryData?,
    incomesData: PeriodDetailFlowData?,
    expensesData: PeriodDetailFlowData?,
    appearance: FinancialAppearanceConfig,
    onNavigateBack: () -> Unit,
    onPeriodClick: (PeriodMoney) -> Unit,
    onCategoryClick: (Long) -> Unit
) {
    val isDark = appearance.isDark
    ExpressiveScaffold(
        title = stringResource(id = R.string.menu_overview),
        subtitle = subtitle,
        isDark = isDark,
        onNavigateBack = onNavigateBack,
        topAccessory = {
            ExpressiveTabBar(
                tabs = listOf(
                    stringResource(id = R.string.hint_summary),
                    stringResource(id = R.string.hint_incomes),
                    stringResource(id = R.string.hint_expenses)
                ),
                selectedIndex = selectedTab,
                onSelectTab = onSelectTab,
                isDark = isDark
            )
        }
    ) { innerPadding ->
        ExpressiveCenteredColumnBody(innerPadding = innerPadding) { bodyPadding ->
            when (selectedTab) {
                0 -> PeriodSummaryTabBody(
                    data = summaryData,
                    bottomPadding = bodyPadding.calculateBottomPadding(),
                    appearance = appearance,
                    onPeriodClick = onPeriodClick
                )
                1 -> PeriodFlowTabBody(
                    data = incomesData,
                    isIncomes = true,
                    bottomPadding = bodyPadding.calculateBottomPadding(),
                    appearance = appearance,
                    onCategoryClick = onCategoryClick
                )
                else -> PeriodFlowTabBody(
                    data = expensesData,
                    isIncomes = false,
                    bottomPadding = bodyPadding.calculateBottomPadding(),
                    appearance = appearance,
                    onCategoryClick = onCategoryClick
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PeriodSummaryTabBody(
    data: PeriodDetailSummaryData?,
    bottomPadding: Dp,
    appearance: FinancialAppearanceConfig,
    onPeriodClick: (PeriodMoney) -> Unit
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val itemColor = segmentedListItemColor(colorScheme, appearance.isDark)
    val semanticColors = LocalCashLedgerColors.current
    val incomeColor = appearance.customIncomeColor ?: semanticColors.incomeColor
    val expenseColor = appearance.customExpenseColor ?: semanticColors.expenseColor

    if (data == null) {
        ExpressiveLoadingState()
        return
    }
    val periods = remember(data) { List(data.getPeriodCount()) { data.getPeriodMoney(it) } }
    val rows = remember(periods, context) { buildOverviewPeriodRows(context, periods) }
    val totalFormatted = remember(data) { MoneyFormatter.getInstance().getNotTintedString(data.netIncomes) }

    if (rows.isEmpty()) {
        ExpressiveEmptyState(
            message = stringResource(id = R.string.message_no_transaction_found),
            iconRes = R.drawable.ic_equalizer_24dp
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp + bottomPadding),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        item(key = "summary_hero") {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = itemColor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.hint_net_incomes),
                        style = MaterialTheme.typography.titleSmallEmphasized,
                        color = colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = totalFormatted,
                        style = MaterialTheme.typography.headlineMediumEmphasized.copy(
                            fontFamily = GoogleSansCodeFontFamily,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colorScheme.onSurface
                    )
                    ExpressivePeriodBarsChart(
                        rows = rows,
                        incomeColor = incomeColor,
                        expenseColor = expenseColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        item(key = "summary_header") {
            ExpressiveSectionHeader(title = stringResource(id = R.string.hint_summary))
        }

        itemsIndexed(rows) { index, row ->
            ExpressiveListRowCard(
                title = row.label,
                subtitle = "${row.incomeText}  •  ${row.expenseText}",
                shape = expressiveSegmentedShape(index, rows.size),
                containerColor = itemColor,
                leadingContent = {
                    ExpressiveShapeBadge(index = index, iconRes = R.drawable.ic_calendar_black_24dp)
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
                        maxLines = 1
                    )
                },
                onClick = { onPeriodClick(row.period) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PeriodFlowTabBody(
    data: PeriodDetailFlowData?,
    isIncomes: Boolean,
    bottomPadding: Dp,
    appearance: FinancialAppearanceConfig,
    onCategoryClick: (Long) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val itemColor = segmentedListItemColor(colorScheme, appearance.isDark)
    val semanticColors = LocalCashLedgerColors.current
    val flowColor = if (isIncomes) {
        appearance.customIncomeColor ?: semanticColors.incomeColor
    } else {
        appearance.customExpenseColor ?: semanticColors.expenseColor
    }

    if (data == null) {
        ExpressiveLoadingState()
        return
    }
    val categories = remember(data) { List(data.getCategoryCount()) { data.getCategory(it) } }
    val totalText = remember(data) { MoneyFormatter.getInstance().getNotTintedString(data.totalMoney) }
    val chartPalette = listOf(
        colorScheme.primary,
        colorScheme.tertiary,
        colorScheme.secondary,
        flowColor,
        colorScheme.primaryContainer,
        colorScheme.tertiaryContainer
    )

    if (categories.isEmpty()) {
        ExpressiveEmptyState(
            message = stringResource(id = R.string.message_no_transaction_found),
            iconRes = R.drawable.ic_table_large_24dp
        )
        return
    }

    val totalAmount = categories.sumOf { cat -> cat.money.currencyMoneys.values.sumOf { it.toDouble() } }
        .coerceAtLeast(1.0)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp + bottomPadding),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        item(key = "flow_donut_hero") {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = itemColor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    DonutBreakdownChart(
                        categories = categories,
                        totalAmount = totalAmount,
                        palette = chartPalette,
                        modifier = Modifier.size(116.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(
                                id = if (isIncomes) R.string.hint_incomes else R.string.hint_expenses
                            ),
                            style = MaterialTheme.typography.titleSmallEmphasized,
                            color = colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = totalText,
                            style = MaterialTheme.typography.headlineSmallEmphasized.copy(
                                fontFamily = GoogleSansCodeFontFamily,
                                fontFeatureSettings = "tnum"
                            ),
                            color = flowColor
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        item(key = "flow_header") {
            ExpressiveSectionHeader(title = stringResource(id = R.string.menu_category))
        }

        itemsIndexed(categories) { index, category ->
            val formatted = remember(category) {
                MoneyFormatter.getInstance().getNotTintedString(category.money)
            }
            val dotColor = chartPalette[index % chartPalette.size]
            ExpressiveListRowCard(
                title = category.name.orEmpty(),
                shape = expressiveSegmentedShape(index, categories.size),
                containerColor = itemColor,
                leadingContent = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        CategoryAvatar(
                            icon = category.icon,
                            size = 40.dp,
                            containerSurface = itemColor,
                            isDarkSurface = appearance.isDark
                        )
                    }
                },
                trailingContent = {
                    Text(
                        text = formatted,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansCodeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = flowColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                onClick = { onCategoryClick(category.id) }
            )
        }
    }
}

@Composable
private fun DonutBreakdownChart(
    categories: List<CategoryMoney>,
    totalAmount: Double,
    palette: List<Color>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 18.dp.toPx()
        val inset = strokeWidth * 0.5f
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        var startAngle = -90f
        categories.forEachIndexed { index, category ->
            val value = category.money.currencyMoneys.values.sumOf { it.toDouble() }.coerceAtLeast(0.0)
            val sweep = ((value / totalAmount).toFloat() * 360f).coerceAtLeast(2f)
            drawArc(
                color = palette[index % palette.size],
                startAngle = startAngle,
                sweepAngle = (sweep - 3f).coerceAtLeast(1f),
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            startAngle += sweep
        }
    }
}
