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

import android.content.ContentResolver
import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.CurrencyUnit
import com.oriondev.moneywallet.model.Icon
import com.oriondev.moneywallet.model.Money
import com.oriondev.moneywallet.model.Wallet
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.utils.CurrencyManager
import com.oriondev.moneywallet.utils.DateFormatter
import com.oriondev.moneywallet.utils.DateUtils
import com.oriondev.moneywallet.utils.IconLoader
import com.oriondev.moneywallet.utils.MoneyFormatter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

enum class OverviewQuickAction(
    val storageKey: String,
    @StringRes val homeLabelRes: Int,
    @StringRes val sheetLabelRes: Int,
    val isPinned: Boolean = false
) {
    EXPENSE(
        storageKey = "expense",
        homeLabelRes = R.string.overview_action_add_expense,
        sheetLabelRes = R.string.overview_action_add_expense,
        isPinned = true
    ),
    TRANSFER(
        storageKey = "transfer",
        homeLabelRes = R.string.overview_action_transfer,
        sheetLabelRes = R.string.overview_action_transfer,
        isPinned = true
    ),
    SPENDING_OVERVIEW(
        storageKey = "spending_overview",
        homeLabelRes = R.string.overview_action_spending_overview_short,
        sheetLabelRes = R.string.overview_action_spending_overview
    ),
    CALCULATOR(
        storageKey = "calculator",
        homeLabelRes = R.string.overview_action_calculator,
        sheetLabelRes = R.string.overview_action_calculator
    ),
    EXPORT(
        storageKey = "export",
        homeLabelRes = R.string.overview_action_export,
        sheetLabelRes = R.string.overview_action_export
    ),
    NEW_INCOME(
        storageKey = "new_income",
        homeLabelRes = R.string.overview_action_income_short,
        sheetLabelRes = R.string.overview_action_new_income
    ),
    NEW_BUDGET(
        storageKey = "new_budget",
        homeLabelRes = R.string.overview_action_budget_short,
        sheetLabelRes = R.string.overview_action_new_budget
    ),
    NEW_SAVING(
        storageKey = "new_saving",
        homeLabelRes = R.string.overview_action_saving_short,
        sheetLabelRes = R.string.overview_action_new_saving
    ),
    NEW_DEBT(
        storageKey = "new_debt",
        homeLabelRes = R.string.overview_action_debt_short,
        sheetLabelRes = R.string.overview_action_new_debt
    ),
    CALENDAR(
        storageKey = "calendar",
        homeLabelRes = R.string.overview_action_calendar,
        sheetLabelRes = R.string.overview_action_calendar
    );

    companion object {
        val PINNED_ACTIONS: List<OverviewQuickAction> = entries.filter { it.isPinned }
        val DEFAULT_DRAGGABLE_ACTIONS: List<OverviewQuickAction> = entries.filter { !it.isPinned }

        fun loadOrderedActions(): List<OverviewQuickAction> {
            return mergeOrder(PreferenceManager.getOverviewQuickActionOrder())
        }

        fun mergeOrder(savedKeysCsv: String?): List<OverviewQuickAction> {
            val parsedDraggable = savedKeysCsv
                ?.split(',')
                ?.mapNotNull { key -> entries.firstOrNull { !it.isPinned && it.storageKey == key.trim() } }
                ?.distinct()
                .orEmpty()
            val missing = DEFAULT_DRAGGABLE_ACTIONS.filter { it !in parsedDraggable }
            return PINNED_ACTIONS + parsedDraggable + missing
        }

        fun saveOrderedActions(ordered: List<OverviewQuickAction>): List<OverviewQuickAction> {
            val sanitizedDraggable = ordered.filter { !it.isPinned }.distinct() +
                DEFAULT_DRAGGABLE_ACTIONS.filter { item -> ordered.none { it == item } }
            PreferenceManager.setOverviewQuickActionOrder(
                sanitizedDraggable.joinToString(",") { it.storageKey }
            )
            return PINNED_ACTIONS + sanitizedDraggable
        }
    }
}

enum class DashboardPeriod(
    @StringRes val labelRes: Int,
    @StringRes val comparisonTargetRes: Int
) {
    THIS_MONTH(R.string.period_this_month, R.string.overview_previous_month),
    LAST_MONTH(R.string.period_last_month, R.string.overview_previous_two_months_ago),
    THIS_WEEK(R.string.period_this_week, R.string.overview_previous_week),
    THIS_YEAR(R.string.period_this_year, R.string.overview_previous_year)
}

@Immutable
data class DashboardBarPoint(
    val label: String,
    val amount: Long,
    val formattedAmount: String,
    val isHighlighted: Boolean
)

@Immutable
data class DashboardCategorySummary(
    val categoryId: Long,
    val name: String,
    val icon: Icon?,
    val usageCount: Int,
    val amount: Long,
    val formattedAmount: String
)

@Immutable
data class DashboardRecentTransaction(
    val id: Long,
    val categoryName: String,
    val description: String,
    val formattedAmount: String,
    val formattedDate: String,
    val direction: Int,
    val icon: Icon?,
    val splitCategories: Int = 0
)

@Immutable
data class OverviewDashboardUiState(
    val currentWalletId: Long = PreferenceManager.NO_CURRENT_WALLET,
    val walletTitle: String = "",
    val activeWallet: Wallet? = null,
    val wallets: List<Wallet> = emptyList(),
    val totalWalletMoney: Money? = null,
    val totalBalanceFormatted: String = "",
    val selectedPeriod: DashboardPeriod = DashboardPeriod.THIS_MONTH,
    val totalExpenseFormatted: String = "",
    val deltaText: String = "",
    val deltaPercent: Int? = null,
    val deltaIsDecrease: Boolean = false,
    val deltaIsSame: Boolean = false,
    val chartPoints: List<DashboardBarPoint> = emptyList(),
    val chartStartLabel: String = "",
    val chartEndLabel: String = "",
    val topCategories: List<DashboardCategorySummary> = emptyList(),
    val recentTransactions: List<DashboardRecentTransaction> = emptyList(),
    val hasMoreTransactions: Boolean = false,
    val periodStartDate: Date = Date(),
    val periodEndDate: Date = Date(),
    val isInitialLoading: Boolean = true,
    val isRefreshing: Boolean = false
)

internal class OverviewDashboardLoader(
    context: Context,
    private val period: DashboardPeriod,
    private val now: Date = Date()
) : ObservingAsyncLoader<OverviewDashboardUiState>(context) {

    override fun loadInBackground(): OverviewDashboardUiState {
        return OverviewDashboardData.load(context, period, now)
    }
}

object OverviewDashboardData {

    private const val CHART_BAR_COUNT = 7
    private const val TOP_CATEGORIES_COUNT = 3
    private const val RECENT_TRANSACTIONS_LIMIT = 3

    private data class PeriodWindow(
        val start: Date,
        val end: Date,
        val previousStart: Date,
        val previousEnd: Date,
        val buckets: List<Pair<Date, Date>>,
        val bucketLabels: List<String>
    )

    private data class CategoryMeta(
        val id: Long,
        val name: String,
        val icon: Icon?,
        val parentId: Long?
    )

    fun load(
        context: Context,
        period: DashboardPeriod,
        now: Date = Date()
    ): OverviewDashboardUiState {
        val resolver = context.contentResolver
        val currentWalletId = PreferenceManager.getCurrentWallet()
        val ledger = TransactionComposeData.loadWalletLedger(resolver)
        val activeWallet = ledger.wallets.firstOrNull { it.id == currentWalletId }
        val walletTitle = activeWallet?.name
            ?: TransactionComposeData.resolveWalletTitle(context, currentWalletId)

        val window = buildPeriodWindow(period, now)
        val primaryCurrency = resolvePrimaryCurrency(activeWallet, ledger.wallets)
        val formatter = MoneyFormatter.getInstance()

        val categoriesMap = loadCategories(resolver)
        val (currentTotal, previousTotal, currentCategoryTotals, currentCategoryCounts) = queryPeriodSpending(
            resolver = resolver,
            currentWalletId = currentWalletId,
            window = window,
            categoriesMap = categoriesMap
        )

        val bucketTotals = queryBucketSpending(
            resolver = resolver,
            currentWalletId = currentWalletId,
            buckets = window.buckets
        )

        val chartPoints = window.buckets.indices.map { idx ->
            val amount = bucketTotals[idx]
            DashboardBarPoint(
                label = window.bucketLabels[idx],
                amount = amount,
                formattedAmount = formatCompactAmount(formatter, primaryCurrency, amount),
                isHighlighted = idx == window.buckets.lastIndex
            )
        }

        val allWalletsMoney = Money().apply {
            ledger.wallets.forEach { wallet ->
                val iso = wallet.currency?.iso
                if (iso != null) {
                    addMoney(iso, wallet.startMoney + wallet.totalMoney)
                }
            }
        }
        val totalBalanceFormatted = if (allWalletsMoney.numberOfCurrencies > 0) {
            formatter.getNotTintedString(allWalletsMoney)
        } else {
            formatCompactAmount(formatter, primaryCurrency, 0L)
        }
        val totalFormatted = formatCompactAmount(formatter, primaryCurrency, currentTotal)
        val comparisonTarget = context.getString(period.comparisonTargetRes)
        val (deltaPercent, deltaIsDecrease, deltaIsSame, deltaText) = computeDelta(
            context = context,
            currentTotal = currentTotal,
            previousTotal = previousTotal,
            comparisonTarget = comparisonTarget
        )

        val topCategories = currentCategoryCounts.entries
            .sortedWith(
                compareByDescending<Map.Entry<Long, Int>> { it.value }
                    .thenByDescending { currentCategoryTotals[it.key] ?: 0L }
            )
            .take(TOP_CATEGORIES_COUNT)
            .mapNotNull { (catId, usageCount) ->
                val meta = categoriesMap[catId] ?: return@mapNotNull null
                val amount = currentCategoryTotals[catId] ?: 0L
                DashboardCategorySummary(
                    categoryId = catId,
                    name = meta.name,
                    icon = meta.icon,
                    usageCount = usageCount,
                    amount = amount,
                    formattedAmount = formatCompactAmount(formatter, primaryCurrency, amount)
                )
            }

        val (recentTransactions, hasMoreTransactions) = loadRecentTransactions(
            resolver = resolver,
            currentWalletId = currentWalletId,
            formatter = formatter
        )

        return OverviewDashboardUiState(
            currentWalletId = currentWalletId,
            walletTitle = walletTitle,
            activeWallet = activeWallet,
            wallets = ledger.wallets,
            totalWalletMoney = ledger.totalMoney,
            totalBalanceFormatted = totalBalanceFormatted,
            selectedPeriod = period,
            totalExpenseFormatted = totalFormatted,
            deltaText = deltaText,
            deltaPercent = deltaPercent,
            deltaIsDecrease = deltaIsDecrease,
            deltaIsSame = deltaIsSame,
            chartPoints = chartPoints,
            chartStartLabel = window.bucketLabels.firstOrNull().orEmpty(),
            chartEndLabel = window.bucketLabels.lastOrNull().orEmpty(),
            topCategories = topCategories,
            recentTransactions = recentTransactions,
            hasMoreTransactions = hasMoreTransactions,
            periodStartDate = window.start,
            periodEndDate = window.end,
            isInitialLoading = false,
            isRefreshing = false
        )
    }

    private fun resolvePrimaryCurrency(
        activeWallet: Wallet?,
        wallets: List<Wallet>
    ): CurrencyUnit? {
        if (activeWallet?.currency != null) {
            return activeWallet.currency
        }
        return wallets.firstOrNull { it.currency != null }?.currency
            ?: CurrencyManager.getDefaultCurrency()
    }

    private fun formatCompactAmount(
        formatter: MoneyFormatter,
        currency: CurrencyUnit?,
        amount: Long
    ): String {
        return formatter.getNotTintedString(
            currency,
            amount,
            MoneyFormatter.CurrencyMode.ALWAYS_SHOWN
        )
    }

    private fun buildPeriodWindow(period: DashboardPeriod, now: Date): PeriodWindow {
        val monthFormat = SimpleDateFormat("MMM", Locale.getDefault())
        val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())

        return when (period) {
            DashboardPeriod.THIS_MONTH, DashboardPeriod.LAST_MONTH -> {
                val anchor = Calendar.getInstance().apply {
                    time = now
                    if (period == DashboardPeriod.LAST_MONTH) {
                        add(Calendar.MONTH, -1)
                    }
                }
                val start = startOfMonth(anchor)
                val end = if (period == DashboardPeriod.THIS_MONTH) endOfDay(now) else endOfMonth(anchor)

                val prevAnchor = (anchor.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
                val prevStart = startOfMonth(prevAnchor)
                val prevEnd = endOfMonth(prevAnchor)

                val buckets = ArrayList<Pair<Date, Date>>(CHART_BAR_COUNT)
                val labels = ArrayList<String>(CHART_BAR_COUNT)
                for (offset in (CHART_BAR_COUNT - 1) downTo 0) {
                    val cal = (anchor.clone() as Calendar).apply { add(Calendar.MONTH, -offset) }
                    val bStart = startOfMonth(cal)
                    val bEnd = if (offset == 0 && period == DashboardPeriod.THIS_MONTH) {
                        endOfDay(now)
                    } else {
                        endOfMonth(cal)
                    }
                    buckets.add(bStart to bEnd)
                    labels.add(monthFormat.format(bStart))
                }
                PeriodWindow(start, end, prevStart, prevEnd, buckets, labels)
            }

            DashboardPeriod.THIS_WEEK -> {
                val cal = Calendar.getInstance().apply { time = now }
                val firstDay = PreferenceManager.getFirstDayOfWeek()
                cal.firstDayOfWeek = firstDay
                cal.set(Calendar.DAY_OF_WEEK, firstDay)
                val start = startOfDay(cal.time)
                val end = endOfDay(now)

                val prevStart = Calendar.getInstance().apply {
                    time = start
                    add(Calendar.DAY_OF_YEAR, -7)
                }.time
                val prevEnd = Calendar.getInstance().apply {
                    time = start
                    add(Calendar.MILLISECOND, -1)
                }.time

                val buckets = ArrayList<Pair<Date, Date>>(CHART_BAR_COUNT)
                val labels = ArrayList<String>(CHART_BAR_COUNT)
                for (i in 0 until CHART_BAR_COUNT) {
                    val dayCal = Calendar.getInstance().apply {
                        time = start
                        add(Calendar.DAY_OF_YEAR, i)
                    }
                    buckets.add(startOfDay(dayCal.time) to endOfDay(dayCal.time))
                    labels.add(dayFormat.format(dayCal.time))
                }
                PeriodWindow(start, end, prevStart, prevEnd, buckets, labels)
            }

            DashboardPeriod.THIS_YEAR -> {
                val cal = Calendar.getInstance().apply { time = now }
                val yearStart = Calendar.getInstance().apply {
                    set(cal.get(Calendar.YEAR), Calendar.JANUARY, 1, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.time
                val end = endOfDay(now)

                val prevYearStart = Calendar.getInstance().apply {
                    set(cal.get(Calendar.YEAR) - 1, Calendar.JANUARY, 1, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.time
                val prevYearEnd = Calendar.getInstance().apply {
                    set(cal.get(Calendar.YEAR) - 1, Calendar.DECEMBER, 31, 23, 59, 59)
                    set(Calendar.MILLISECOND, 999)
                }.time

                val buckets = ArrayList<Pair<Date, Date>>(CHART_BAR_COUNT)
                val labels = ArrayList<String>(CHART_BAR_COUNT)
                for (offset in (CHART_BAR_COUNT - 1) downTo 0) {
                    val bCal = (cal.clone() as Calendar).apply { add(Calendar.MONTH, -offset) }
                    val bStart = startOfMonth(bCal)
                    val bEnd = if (offset == 0) endOfDay(now) else endOfMonth(bCal)
                    buckets.add(bStart to bEnd)
                    labels.add(monthFormat.format(bStart))
                }
                PeriodWindow(yearStart, end, prevYearStart, prevYearEnd, buckets, labels)
            }
        }
    }

    private fun startOfMonth(calendar: Calendar): Date {
        val copy = calendar.clone() as Calendar
        copy.set(Calendar.DAY_OF_MONTH, 1)
        copy.set(Calendar.HOUR_OF_DAY, 0)
        copy.set(Calendar.MINUTE, 0)
        copy.set(Calendar.SECOND, 0)
        copy.set(Calendar.MILLISECOND, 0)
        return copy.time
    }

    private fun endOfMonth(calendar: Calendar): Date {
        val copy = calendar.clone() as Calendar
        copy.set(Calendar.DAY_OF_MONTH, copy.getActualMaximum(Calendar.DAY_OF_MONTH))
        copy.set(Calendar.HOUR_OF_DAY, 23)
        copy.set(Calendar.MINUTE, 59)
        copy.set(Calendar.SECOND, 59)
        copy.set(Calendar.MILLISECOND, 999)
        return copy.time
    }

    private fun startOfDay(date: Date): Date {
        val cal = Calendar.getInstance().apply {
            time = date
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.time
    }

    private fun endOfDay(date: Date): Date {
        val cal = Calendar.getInstance().apply {
            time = date
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        return cal.time
    }

    private fun loadCategories(resolver: ContentResolver): Map<Long, CategoryMeta> {
        val map = HashMap<Long, CategoryMeta>()
        val projection = arrayOf(
            Contract.Category.ID,
            Contract.Category.NAME,
            Contract.Category.ICON,
            Contract.Category.PARENT
        )
        resolver.query(DataContentProvider.CONTENT_CATEGORIES, projection, null, null, null)?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(Contract.Category.ID)
            val nameIdx = cursor.getColumnIndexOrThrow(Contract.Category.NAME)
            val iconIdx = cursor.getColumnIndexOrThrow(Contract.Category.ICON)
            val parentIdx = cursor.getColumnIndexOrThrow(Contract.Category.PARENT)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idIdx)
                val parentId = if (cursor.isNull(parentIdx)) null else cursor.getLong(parentIdx)
                map[id] = CategoryMeta(
                    id = id,
                    name = cursor.getString(nameIdx).orEmpty(),
                    icon = IconLoader.parse(cursor.getString(iconIdx)),
                    parentId = parentId
                )
            }
        }
        return map
    }

    private data class PeriodSpendingStats(
        val currentTotal: Long,
        val previousTotal: Long,
        val currentCategoryTotals: Map<Long, Long>,
        val currentCategoryCounts: Map<Long, Int>
    )

    private fun buildWalletAndReportSelection(currentWalletId: Long): Pair<String, Array<String>?> {
        val base = if (currentWalletId == PreferenceManager.TOTAL_WALLET_ID) {
            "${Contract.Transaction.WALLET_COUNT_IN_TOTAL} = 1" to null
        } else {
            "${Contract.Transaction.WALLET_ID} = ?" to arrayOf(currentWalletId.toString())
        }
        val selection = "${base.first} AND ${Contract.Transaction.CONFIRMED} = '1' " +
            "AND ${Contract.Transaction.COUNT_IN_TOTAL} = '1' " +
            "AND ${Contract.Transaction.REPORT_FILTER} " +
            "AND ${Contract.Transaction.DIRECTION} = ${Contract.Direction.EXPENSE} " +
            "AND DATETIME(${Contract.Transaction.DATE}) <= DATETIME('now', 'localtime')"
        return selection to base.second
    }

    private fun queryPeriodSpending(
        resolver: ContentResolver,
        currentWalletId: Long,
        window: PeriodWindow,
        categoriesMap: Map<Long, CategoryMeta>
    ): PeriodSpendingStats {
        val (baseSelection, baseArgs) = buildWalletAndReportSelection(currentWalletId)
        val minStart = if (window.previousStart.before(window.start)) window.previousStart else window.start
        val maxEnd = if (window.end.after(window.previousEnd)) window.end else window.previousEnd
        val fullSelection = "$baseSelection AND DATETIME(${Contract.Transaction.DATE}) >= DATETIME('${DateUtils.getSQLDateTimeString(minStart)}') " +
            "AND DATETIME(${Contract.Transaction.DATE}) <= DATETIME('${DateUtils.getSQLDateTimeString(maxEnd)}')"

        val projection = arrayOf(
            Contract.Transaction.ID,
            Contract.Transaction.DATE,
            Contract.Transaction.MONEY,
            Contract.Transaction.CATEGORY_ID,
            Contract.Transaction.CATEGORY_PARENT_ID
        )

        var currentTotal = 0L
        var previousTotal = 0L
        val currentCategories = HashMap<Long, Long>()
        val currentCategoryTxIds = HashMap<Long, HashSet<Long>>()

        resolver.query(
            DataContentProvider.CONTENT_CATEGORY_LINES,
            projection,
            fullSelection,
            baseArgs,
            null
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(Contract.Transaction.ID)
            val dateIdx = cursor.getColumnIndexOrThrow(Contract.Transaction.DATE)
            val moneyIdx = cursor.getColumnIndexOrThrow(Contract.Transaction.MONEY)
            val catIdx = cursor.getColumnIndexOrThrow(Contract.Transaction.CATEGORY_ID)
            val parentIdx = cursor.getColumnIndexOrThrow(Contract.Transaction.CATEGORY_PARENT_ID)

            while (cursor.moveToNext()) {
                val dateStr = cursor.getString(dateIdx) ?: continue
                val date = DateUtils.getDateFromSQLDateTimeString(dateStr)
                val txId = cursor.getLong(idIdx)
                val amount = abs(cursor.getLong(moneyIdx))
                val ownCatId = cursor.getLong(catIdx)
                val resolvedCatId = if (!cursor.isNull(parentIdx)) {
                    val pId = cursor.getLong(parentIdx)
                    if (categoriesMap.containsKey(pId)) pId else ownCatId
                } else {
                    val parentFromMeta = categoriesMap[ownCatId]?.parentId
                    if (parentFromMeta != null && categoriesMap.containsKey(parentFromMeta)) parentFromMeta else ownCatId
                }

                if (!date.before(window.start) && !date.after(window.end)) {
                    currentTotal += amount
                    currentCategories[resolvedCatId] = (currentCategories[resolvedCatId] ?: 0L) + amount
                    currentCategoryTxIds.getOrPut(resolvedCatId) { HashSet() }.add(txId)
                }
                if (!date.before(window.previousStart) && !date.after(window.previousEnd)) {
                    previousTotal += amount
                }
            }
        }
        val currentCategoryCounts = currentCategoryTxIds.mapValues { it.value.size }
        return PeriodSpendingStats(currentTotal, previousTotal, currentCategories, currentCategoryCounts)
    }

    private fun queryBucketSpending(
        resolver: ContentResolver,
        currentWalletId: Long,
        buckets: List<Pair<Date, Date>>
    ): LongArray {
        val totals = LongArray(buckets.size)
        if (buckets.isEmpty()) {
            return totals
        }
        val minDate = buckets.minOf { it.first }
        val maxDate = buckets.maxOf { it.second }
        val (baseSelection, baseArgs) = buildWalletAndReportSelection(currentWalletId)
        val fullSelection = "$baseSelection AND DATETIME(${Contract.Transaction.DATE}) >= DATETIME('${DateUtils.getSQLDateTimeString(minDate)}') " +
            "AND DATETIME(${Contract.Transaction.DATE}) <= DATETIME('${DateUtils.getSQLDateTimeString(maxDate)}')"
        val projection = arrayOf(Contract.Transaction.DATE, Contract.Transaction.MONEY)

        resolver.query(
            DataContentProvider.CONTENT_CATEGORY_LINES,
            projection,
            fullSelection,
            baseArgs,
            null
        )?.use { cursor ->
            val dateIdx = cursor.getColumnIndexOrThrow(Contract.Transaction.DATE)
            val moneyIdx = cursor.getColumnIndexOrThrow(Contract.Transaction.MONEY)
            while (cursor.moveToNext()) {
                val dateStr = cursor.getString(dateIdx) ?: continue
                val date = DateUtils.getDateFromSQLDateTimeString(dateStr)
                val amount = abs(cursor.getLong(moneyIdx))
                for (i in buckets.indices) {
                    val (bStart, bEnd) = buckets[i]
                    if (!date.before(bStart) && !date.after(bEnd)) {
                        totals[i] += amount
                        break
                    }
                }
            }
        }
        return totals
    }

    private data class DeltaResult(
        val percent: Int?,
        val isDecrease: Boolean,
        val isSame: Boolean,
        val text: String
    )

    private fun computeDelta(
        context: Context,
        currentTotal: Long,
        previousTotal: Long,
        comparisonTarget: String
    ): DeltaResult {
        if (previousTotal <= 0L) {
            return DeltaResult(
                percent = null,
                isDecrease = false,
                isSame = false,
                text = context.getString(R.string.overview_delta_no_prior)
            )
        }
        val diff = currentTotal - previousTotal
        val pct = ((abs(diff).toDouble() / previousTotal.toDouble()) * 100.0).roundToInt()
        return when {
            diff == 0L || pct == 0 -> DeltaResult(
                percent = 0,
                isDecrease = false,
                isSame = true,
                text = context.getString(R.string.overview_delta_same, comparisonTarget)
            )
            diff < 0L -> DeltaResult(
                percent = pct,
                isDecrease = true,
                isSame = false,
                text = context.getString(R.string.overview_delta_less, pct, comparisonTarget)
            )
            else -> DeltaResult(
                percent = pct,
                isDecrease = false,
                isSame = false,
                text = context.getString(R.string.overview_delta_more, pct, comparisonTarget)
            )
        }
    }

    private fun loadRecentTransactions(
        resolver: ContentResolver,
        currentWalletId: Long,
        formatter: MoneyFormatter
    ): Pair<List<DashboardRecentTransaction>, Boolean> {
        val base = if (currentWalletId == PreferenceManager.TOTAL_WALLET_ID) {
            "${Contract.Transaction.WALLET_COUNT_IN_TOTAL} = 1" to null
        } else {
            "${Contract.Transaction.WALLET_ID} = ?" to arrayOf(currentWalletId.toString())
        }
        val selection = "${base.first} AND DATETIME(${Contract.Transaction.DATE}) <= DATETIME('now', 'localtime')"
        val sortOrder = "${Contract.Transaction.DATE} DESC, ${Contract.Transaction.ID} DESC"
        val projection = arrayOf(
            Contract.Transaction.ID,
            Contract.Transaction.DIRECTION,
            Contract.Transaction.CATEGORY_NAME,
            Contract.Transaction.CATEGORY_ICON,
            Contract.Transaction.DESCRIPTION,
            Contract.Transaction.DATE,
            Contract.Transaction.MONEY,
            Contract.Transaction.WALLET_CURRENCY,
            Contract.Transaction.SPLIT_CATEGORIES
        )

        val rows = ArrayList<DashboardRecentTransaction>(RECENT_TRANSACTIONS_LIMIT)
        var hasMore = false
        val showPlusMinus = formatter.isShowSymbolEnabled

        resolver.query(
            DataContentProvider.CONTENT_TRANSACTIONS,
            projection,
            selection,
            base.second,
            sortOrder
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(Contract.Transaction.ID)
            val dirIdx = cursor.getColumnIndexOrThrow(Contract.Transaction.DIRECTION)
            val catNameIdx = cursor.getColumnIndexOrThrow(Contract.Transaction.CATEGORY_NAME)
            val catIconIdx = cursor.getColumnIndexOrThrow(Contract.Transaction.CATEGORY_ICON)
            val descIdx = cursor.getColumnIndexOrThrow(Contract.Transaction.DESCRIPTION)
            val dateIdx = cursor.getColumnIndexOrThrow(Contract.Transaction.DATE)
            val moneyIdx = cursor.getColumnIndexOrThrow(Contract.Transaction.MONEY)
            val currencyIdx = cursor.getColumnIndexOrThrow(Contract.Transaction.WALLET_CURRENCY)
            val splitIdx = cursor.getColumnIndex(Contract.Transaction.SPLIT_CATEGORIES)

            while (cursor.moveToNext()) {
                if (rows.size >= RECENT_TRANSACTIONS_LIMIT) {
                    hasMore = true
                    break
                }
                val direction = cursor.getInt(dirIdx)
                val catName = cursor.getString(catNameIdx).orEmpty()
                val description = cursor.getString(descIdx).orEmpty()
                val dateStr = cursor.getString(dateIdx)
                val date = if (dateStr != null) DateUtils.getDateFromSQLDateTimeString(dateStr) else null
                val formattedDate = date?.let { DateFormatter.getFormattedDateTime(it) }.orEmpty()
                val currencyIso = cursor.getString(currencyIdx)
                val currency = if (currencyIso != null) CurrencyManager.getCurrency(currencyIso) else null
                val absMoney = abs(cursor.getLong(moneyIdx))
                val isIncome = direction == Contract.Direction.INCOME
                val displayMoney = if (!isIncome && showPlusMinus) -absMoney else absMoney
                val formattedAmount = if (currency != null) {
                    formatter.getNotTintedString(currency, displayMoney)
                } else {
                    formatter.getNotTintedString(
                        null,
                        displayMoney,
                        MoneyFormatter.CurrencyMode.USER_PREFERENCE
                    )
                }
                rows.add(
                    DashboardRecentTransaction(
                        id = cursor.getLong(idIdx),
                        categoryName = catName,
                        description = description,
                        formattedAmount = formattedAmount,
                        formattedDate = formattedDate,
                        direction = direction,
                        icon = IconLoader.parse(cursor.getString(catIconIdx)),
                        splitCategories = if (splitIdx != -1) cursor.getInt(splitIdx) else 0
                    )
                )
            }
        }
        return rows to hasMore
    }
}
