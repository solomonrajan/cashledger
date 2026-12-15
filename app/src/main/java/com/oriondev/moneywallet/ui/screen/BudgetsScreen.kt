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
import android.net.Uri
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.ColorIcon
import com.oriondev.moneywallet.model.Icon
import com.oriondev.moneywallet.model.Money
import com.oriondev.moneywallet.model.RecurrenceSetting
import com.oriondev.moneywallet.model.Wallet
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.screen.components.ExpressiveConfirmDialog
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEmptyState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveFloatingActionButton
import com.oriondev.moneywallet.ui.screen.components.ExpressiveListRowCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveLoadingState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSectionHeader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveShapeBadge
import com.oriondev.moneywallet.ui.screen.components.ExpressiveTabBar
import com.oriondev.moneywallet.ui.screen.components.ExpressiveTwoPaneBody
import com.oriondev.moneywallet.ui.screen.components.expressivePressScale
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.theme.GoogleSansCodeFontFamily
import com.oriondev.moneywallet.ui.theme.LocalCashLedgerColors
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.utils.CurrencyManager
import com.oriondev.moneywallet.utils.DateFormatter
import com.oriondev.moneywallet.utils.DateUtils
import com.oriondev.moneywallet.utils.IconLoader
import com.oriondev.moneywallet.utils.MoneyFormatter
import java.util.Date
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

@Immutable
data class BudgetRowUi(
    val id: Long,
    val type: Contract.BudgetType,
    val title: String,
    val icon: Icon?,
    val targetFormatted: String,
    val usedFormatted: String,
    val remainingFormatted: String,
    val progressFraction: Float,
    val progressPercent: Int,
    val isOverBudget: Boolean,
    val startDateFormatted: String,
    val endDateFormatted: String,
    val recurrenceText: String?,
    val walletNamesText: String
)

@Immutable
data class BudgetsUiState(
    val selectedTabIndex: Int = 0,
    val currentWalletId: Long = PreferenceManager.NO_CURRENT_WALLET,
    val activeWallet: Wallet? = null,
    val wallets: List<Wallet> = emptyList(),
    val totalWalletMoney: Money? = null,
    val runningBudgets: List<BudgetRowUi> = emptyList(),
    val expiredBudgets: List<BudgetRowUi> = emptyList(),
    val selectedBudgetId: Long = 0L,
    val isDetailOpenOnCompact: Boolean = false,
    val isLoading: Boolean = true
)

internal object BudgetsComposeLoader {

    private const val COLOR_INCOMES = "#FF388E3C"
    private const val COLOR_EXPENSES = "#FFD32F2F"

    fun load(context: Context): Pair<List<BudgetRowUi>, List<BudgetRowUi>> {
        val resolver = context.contentResolver
        val formatter = MoneyFormatter.getInstance()
        val currentWallet = PreferenceManager.getCurrentWallet()

        val running = queryBudgets(
            context = context,
            expired = false,
            currentWallet = currentWallet,
            formatter = formatter
        )
        val expired = queryBudgets(
            context = context,
            expired = true,
            currentWallet = currentWallet,
            formatter = formatter
        )
        return running to expired
    }

    private fun queryBudgets(
        context: Context,
        expired: Boolean,
        currentWallet: Long,
        formatter: MoneyFormatter
    ): List<BudgetRowUi> {
        val resolver = context.contentResolver
        val projection = arrayOf(
            Contract.Budget.ID,
            Contract.Budget.TYPE,
            Contract.Budget.MONEY,
            Contract.Budget.START_DATE,
            Contract.Budget.END_DATE,
            Contract.Budget.CATEGORY_ICON,
            Contract.Budget.CATEGORY_NAME,
            Contract.Budget.CURRENCY,
            Contract.Budget.PROGRESS,
            Contract.Budget.RULE,
            Contract.Budget.RULE_START
        )
        var selection: String
        val selectionArgs: Array<String>?
        if (currentWallet == PreferenceManager.TOTAL_WALLET_ID) {
            selection = "${Contract.Budget.HAS_WALLET_IN_TOTAL} = 1 AND "
            selectionArgs = null
        } else {
            selection = "${Contract.Budget.WALLET_IDS} LIKE '%<'||?||'>%' AND "
            selectionArgs = arrayOf(currentWallet.toString())
        }
        var sortOrder = Contract.Budget.END_DATE
        if (expired) {
            selection += "${Contract.Budget.END_DATE} < DATE('now', 'localtime')"
            sortOrder += " DESC"
        } else {
            selection += "${Contract.Budget.END_DATE} >= DATE('now', 'localtime')"
            sortOrder += " ASC"
        }

        val items = ArrayList<BudgetRowUi>()
        resolver.query(
            DataContentProvider.CONTENT_BUDGETS,
            projection,
            selection,
            selectionArgs,
            sortOrder
        )?.use { cursor ->
            val idxId = cursor.getColumnIndexOrThrow(Contract.Budget.ID)
            val idxType = cursor.getColumnIndexOrThrow(Contract.Budget.TYPE)
            val idxMoney = cursor.getColumnIndexOrThrow(Contract.Budget.MONEY)
            val idxStartDate = cursor.getColumnIndexOrThrow(Contract.Budget.START_DATE)
            val idxEndDate = cursor.getColumnIndexOrThrow(Contract.Budget.END_DATE)
            val idxIcon = cursor.getColumnIndexOrThrow(Contract.Budget.CATEGORY_ICON)
            val idxCatName = cursor.getColumnIndexOrThrow(Contract.Budget.CATEGORY_NAME)
            val idxCurrency = cursor.getColumnIndexOrThrow(Contract.Budget.CURRENCY)
            val idxProgress = cursor.getColumnIndexOrThrow(Contract.Budget.PROGRESS)
            val idxRule = cursor.getColumnIndexOrThrow(Contract.Budget.RULE)
            val idxRuleStart = cursor.getColumnIndexOrThrow(Contract.Budget.RULE_START)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idxId)
                val type = Contract.BudgetType.fromValue(cursor.getInt(idxType))
                    ?: Contract.BudgetType.EXPENSES
                val target = cursor.getLong(idxMoney)
                val progress = abs(cursor.getLong(idxProgress))
                val currency = CurrencyManager.getCurrency(cursor.getString(idxCurrency))
                val categoryName = cursor.getString(idxCatName).orEmpty()

                val title: String
                val icon: Icon?
                when (type) {
                    Contract.BudgetType.INCOMES -> {
                        title = context.getString(R.string.hint_incomes)
                        icon = ColorIcon(COLOR_INCOMES, title.take(1))
                    }
                    Contract.BudgetType.EXPENSES -> {
                        title = context.getString(R.string.hint_expenses)
                        icon = ColorIcon(COLOR_EXPENSES, title.take(1))
                    }
                    Contract.BudgetType.CATEGORY -> {
                        title = categoryName
                        icon = IconLoader.parse(cursor.getString(idxIcon))
                    }
                }

                val targetFormatted = formatter.getNotTintedString(currency, target)
                val usedFormatted = formatter.getNotTintedString(currency, progress)
                val remaining = max(target - progress, 0L)
                val remainingFormatted = formatter.getNotTintedString(currency, remaining)
                val fraction = if (target > 0L) (progress.toFloat() / target.toFloat()).coerceIn(0f, 1f) else 0f
                val percent = if (target > 0L) ((progress.toDouble() / target.toDouble()) * 100.0).roundToInt() else 0

                val startDate = DateUtils.getDateFromSQLDateString(cursor.getString(idxStartDate))
                val endDate = DateUtils.getDateFromSQLDateString(cursor.getString(idxEndDate))
                val startFormatted = DateFormatter.getFormattedDate(startDate)
                val endFormatted = DateFormatter.getFormattedDate(endDate)

                val rule = cursor.getString(idxRule)
                val ruleStartRaw = cursor.getString(idxRuleStart)
                val anchor = if (ruleStartRaw != null) {
                    DateUtils.getDateFromSQLDateString(ruleStartRaw)
                } else {
                    startDate
                }
                val recurrenceText = if (rule != null && RecurrenceSetting.periodEnd(rule, anchor, anchor) != null) {
                    RecurrenceSetting(anchor, rule).getUserReadableString(context)
                } else {
                    null
                }

                val walletNames = queryBudgetWallets(context, id)

                items.add(
                    BudgetRowUi(
                        id = id,
                        type = type,
                        title = title,
                        icon = icon,
                        targetFormatted = targetFormatted,
                        usedFormatted = usedFormatted,
                        remainingFormatted = remainingFormatted,
                        progressFraction = fraction,
                        progressPercent = percent,
                        isOverBudget = progress > target && target > 0L,
                        startDateFormatted = startFormatted,
                        endDateFormatted = endFormatted,
                        recurrenceText = recurrenceText,
                        walletNamesText = walletNames
                    )
                )
            }
        }
        return items
    }

    private fun queryBudgetWallets(context: Context, budgetId: Long): String {
        val baseUri = Uri.withAppendedPath(DataContentProvider.CONTENT_BUDGETS, budgetId.toString())
        val walletsUri = Uri.withAppendedPath(baseUri, "wallets")
        val names = ArrayList<String>()
        context.contentResolver.query(walletsUri, arrayOf("*"), null, null, null)?.use { cursor ->
            val idxName = cursor.getColumnIndex(Contract.Wallet.NAME)
            if (idxName >= 0) {
                while (cursor.moveToNext()) {
                    val name = cursor.getString(idxName)
                    if (!name.isNullOrBlank()) {
                        names.add(name)
                    }
                }
            }
        }
        return names.joinToString(", ")
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun BudgetsScreen(
    uiState: BudgetsUiState,
    appearance: FinancialAppearanceConfig,
    showWalletSelector: Boolean,
    onSelectTab: (Int) -> Unit,
    onOpenWalletSelector: () -> Unit,
    onDismissWalletSelector: () -> Unit,
    onSelectWallet: (Long, String?) -> Unit,
    onManageWalletsClick: () -> Unit,
    onBudgetClick: (Long) -> Unit,
    onCloseDetailOnCompact: () -> Unit,
    onAddBudgetClick: () -> Unit,
    onShowTransactionsClick: (Long) -> Unit,
    onEditBudgetClick: (Long) -> Unit,
    onDeleteBudgetConfirm: (Long) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = appearance.isDark
    val canvasColor = segmentedListCanvasColor(colorScheme, isDark)
    val itemColor = segmentedListItemColor(colorScheme, isDark)
    val activeList = if (uiState.selectedTabIndex == 0) uiState.runningBudgets else uiState.expiredBudgets
    val selectedBudget = activeList.firstOrNull { it.id == uiState.selectedBudgetId }
        ?: uiState.runningBudgets.firstOrNull { it.id == uiState.selectedBudgetId }
        ?: uiState.expiredBudgets.firstOrNull { it.id == uiState.selectedBudgetId }
    var deleteCandidateId by remember { mutableStateOf<Long?>(null) }

    ExpressiveScaffold(
        title = stringResource(id = R.string.menu_budget),
        isDark = isDark,
        actions = {
            if (!uiState.isDetailOpenOnCompact || selectedBudget == null) {
                IconButton(
                    onClick = onOpenWalletSelector,
                    shapes = IconButtonDefaults.shapes(),
                    modifier = Modifier.testTag("budgets_wallet_selector")
                ) {
                    if (uiState.activeWallet != null) {
                        CategoryAvatar(
                            icon = uiState.activeWallet.icon,
                            size = 32.dp,
                            containerSurface = canvasColor,
                            isDarkSurface = isDark,
                            contentDescription = stringResource(id = R.string.dialog_wallet_picker_title)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(
                                    id = if (uiState.currentWalletId == PreferenceManager.TOTAL_WALLET_ID) {
                                        R.drawable.ic_cash_multiple_24dp
                                    } else {
                                        R.drawable.ic_icon_account_balance_wallet
                                    }
                                ),
                                contentDescription = stringResource(id = R.string.dialog_wallet_picker_title),
                                tint = colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            } else {
                IconButton(
                    onClick = onCloseDetailOnCompact,
                    shapes = IconButtonDefaults.shapes()
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back_black_24dp),
                        contentDescription = stringResource(id = R.string.action_back)
                    )
                }
            }
        },
        topAccessory = {
            if (!uiState.isDetailOpenOnCompact || selectedBudget == null) {
                ExpressiveTabBar(
                    tabs = listOf(
                        stringResource(id = R.string.menu_budget_tab_running),
                        stringResource(id = R.string.menu_budget_tab_expired)
                    ),
                    selectedIndex = uiState.selectedTabIndex,
                    onSelectTab = onSelectTab,
                    isDark = isDark
                )
            }
        },
        floatingActionButton = {
            if (!uiState.isDetailOpenOnCompact || selectedBudget == null) {
                ExpressiveFloatingActionButton(
                    onClick = onAddBudgetClick,
                    contentDescription = stringResource(id = R.string.menu_budget),
                    modifier = Modifier.testTag("budgets_fab")
                )
            }
        }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                ExpressiveLoadingState()
            }
        } else {
            ExpressiveTwoPaneBody(
                innerPadding = innerPadding,
                isDark = isDark,
                isDetailOpenOnCompact = uiState.isDetailOpenOnCompact && selectedBudget != null,
                onCloseDetailOnCompact = onCloseDetailOnCompact,
                listPane = { listModifier ->
                    if (activeList.isEmpty()) {
                        ExpressiveEmptyState(
                            message = stringResource(id = R.string.message_no_budget_found),
                            iconRes = R.drawable.ic_budget_24dp,
                            modifier = listModifier
                        )
                    } else {
                        LazyColumn(
                            modifier = listModifier.testTag("budgets_list"),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 12.dp,
                                bottom = 96.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            itemsIndexed(
                                items = activeList,
                                key = { _, budget -> budget.id }
                            ) { index, budget ->
                                BudgetSegmentedCard(
                                    budget = budget,
                                    selected = budget.id == uiState.selectedBudgetId,
                                    shape = expressiveSegmentedShape(index, activeList.size),
                                    containerColor = itemColor,
                                    isDark = isDark,
                                    appearance = appearance,
                                    onClick = { onBudgetClick(budget.id) },
                                    modifier = Modifier.animateItem()
                                )
                            }
                        }
                    }
                },
                detailPane = { detailModifier ->
                    if (selectedBudget == null) {
                        ExpressiveEmptyState(
                            message = stringResource(id = R.string.title_fragment_item_budget),
                            iconRes = R.drawable.ic_budget_24dp,
                            modifier = detailModifier
                        )
                    } else {
                        BudgetDetailPane(
                            budget = selectedBudget,
                            isDark = isDark,
                            appearance = appearance,
                            onShowTransactionsClick = { onShowTransactionsClick(selectedBudget.id) },
                            onEditClick = { onEditBudgetClick(selectedBudget.id) },
                            onDeleteClick = { deleteCandidateId = selectedBudget.id },
                            modifier = detailModifier
                        )
                    }
                }
            )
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

    deleteCandidateId?.let { targetId ->
        ExpressiveConfirmDialog(
            title = stringResource(id = R.string.title_warning),
            message = stringResource(id = R.string.message_delete_budget),
            confirmText = stringResource(id = android.R.string.ok),
            isDestructive = true,
            onConfirm = {
                deleteCandidateId = null
                onDeleteBudgetConfirm(targetId)
            },
            onDismiss = { deleteCandidateId = null }
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BudgetSegmentedCard(
    budget: BudgetRowUi,
    selected: Boolean,
    shape: androidx.compose.ui.graphics.Shape,
    containerColor: androidx.compose.ui.graphics.Color,
    isDark: Boolean,
    appearance: FinancialAppearanceConfig,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val semanticColors = LocalCashLedgerColors.current
    val incomeColor = appearance.customIncomeColor ?: semanticColors.incomeColor
    val expenseColor = appearance.customExpenseColor ?: semanticColors.expenseColor
    val progressColor = when {
        budget.isOverBudget -> expenseColor
        budget.type == Contract.BudgetType.INCOMES -> incomeColor
        else -> colorScheme.primary
    }
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val bgColor = if (selected) colorScheme.secondaryContainer else containerColor

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .expressivePressScale(interactionSource)
            .testTag("budget_item_${budget.id}"),
        shape = shape,
        color = bgColor,
        interactionSource = interactionSource,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CategoryAvatar(
                    icon = budget.icon,
                    size = 42.dp,
                    containerSurface = bgColor,
                    isDarkSurface = isDark
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = budget.title,
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = if (selected) colorScheme.onSecondaryContainer else colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${budget.startDateFormatted} – ${budget.endDateFormatted}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = budget.targetFormatted,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = GoogleSansCodeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colorScheme.onSurface,
                        maxLines = 1
                    )
                    Text(
                        text = "${budget.progressPercent}%",
                        style = MaterialTheme.typography.labelSmallEmphasized.copy(
                            fontFamily = GoogleSansCodeFontFamily,
                            fontFeatureSettings = "tnum"
                        ),
                        color = progressColor
                    )
                }
            }

            LinearProgressIndicator(
                progress = { budget.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = progressColor,
                trackColor = colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = budget.usedFormatted,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansCodeFontFamily,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colorScheme.onSurfaceVariant
                )
                Text(
                    text = budget.remainingFormatted,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansCodeFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (budget.isOverBudget) expenseColor else incomeColor
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BudgetDetailPane(
    budget: BudgetRowUi,
    isDark: Boolean,
    appearance: FinancialAppearanceConfig,
    onShowTransactionsClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val itemColor = segmentedListItemColor(colorScheme, isDark)
    val semanticColors = LocalCashLedgerColors.current
    val incomeColor = appearance.customIncomeColor ?: semanticColors.incomeColor
    val expenseColor = appearance.customExpenseColor ?: semanticColors.expenseColor
    val accentColor = if (budget.isOverBudget) expenseColor else colorScheme.primary

    Column(
        modifier = modifier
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
                    CategoryAvatar(
                        icon = budget.icon,
                        size = 44.dp,
                        containerSurface = colorScheme.primaryContainer,
                        isDarkSurface = isDark
                    )
                    Column {
                        Text(
                            text = budget.title,
                            style = MaterialTheme.typography.titleLargeEmphasized,
                            color = colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${budget.progressPercent}%",
                            style = MaterialTheme.typography.labelLargeEmphasized.copy(
                                fontFamily = GoogleSansCodeFontFamily
                            ),
                            color = colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
                Text(
                    text = budget.targetFormatted,
                    style = MaterialTheme.typography.displaySmallEmphasized.copy(
                        fontFamily = GoogleSansCodeFontFamily,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colorScheme.onPrimaryContainer
                )
                LinearProgressIndicator(
                    progress = { budget.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp),
                    color = accentColor,
                    trackColor = colorScheme.surface.copy(alpha = 0.6f),
                    strokeCap = StrokeCap.Round
                )
            }
        }

        val detailRows = buildList {
            add(stringResource(id = R.string.hint_start_date) to budget.startDateFormatted)
            add(stringResource(id = R.string.hint_end_date) to budget.endDateFormatted)
            if (!budget.recurrenceText.isNullOrBlank()) {
                add(stringResource(id = R.string.dialog_recurrence_title) to budget.recurrenceText)
            }
            if (budget.walletNamesText.isNotBlank()) {
                add(stringResource(id = R.string.dialog_wallet_picker_title) to budget.walletNamesText)
            }
        }

        ExpressiveSectionHeader(title = stringResource(id = R.string.title_fragment_item_budget))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            detailRows.forEachIndexed { idx, (label, value) ->
                ExpressiveListRowCard(
                    title = value,
                    subtitle = label,
                    shape = expressiveSegmentedShape(idx, detailRows.size),
                    containerColor = itemColor,
                    leadingContent = {
                        ExpressiveShapeBadge(
                            index = idx,
                            iconRes = when (idx) {
                                0, 1 -> R.drawable.ic_calendar_black_24dp
                                2 -> R.drawable.ic_restore_24dp
                                else -> R.drawable.ic_icon_account_balance_wallet
                            }
                        )
                    },
                    trailingContent = {},
                    onClick = {}
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onShowTransactionsClick,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = stringResource(id = R.string.menu_action_show_transaction_list),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = onEditClick,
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

            OutlinedButton(
                onClick = onDeleteClick,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.weight(1f)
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
