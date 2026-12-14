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
import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.CurrencyUnit
import com.oriondev.moneywallet.model.Money
import com.oriondev.moneywallet.model.Wallet
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.utils.CurrencyManager
import com.oriondev.moneywallet.utils.DateUtils
import com.oriondev.moneywallet.utils.MoneyFormatter
import org.json.JSONArray
import org.json.JSONException
import java.io.IOException
import java.util.Calendar
import java.util.Date
import kotlin.math.abs
import kotlin.math.roundToInt

enum class DashboardPeriod(
    @StringRes val labelRes: Int
) {
    THIS_MONTH(R.string.period_this_month),
    LAST_MONTH(R.string.period_last_month),
    THIS_WEEK(R.string.period_this_week),
    THIS_YEAR(R.string.period_this_year)
}

@Immutable
data class DashboardAccountSegment(
    val walletId: Long,
    val name: String,
    val balance: Long,
    val formattedBalance: String,
    val fraction: Float
)

@Immutable
data class OverviewDashboardUiState(
    val currentWalletId: Long = PreferenceManager.NO_CURRENT_WALLET,
    val walletTitle: String = "",
    val activeWallet: Wallet? = null,
    val wallets: List<Wallet> = emptyList(),
    val totalWalletMoney: Money? = null,
    val primaryCurrencySymbol: String = "₹",
    val allCurrencySymbols: List<String> = emptyList(),
    val recurringCount: Int = 0,
    val netWorthFormatted: String = "",
    val netWorthBreakdownText: String = "",
    val selectedPeriod: DashboardPeriod = DashboardPeriod.THIS_MONTH,
    val periodIncomeFormatted: String = "",
    val incomeDeltaPercent: Int? = null,
    val incomeDeltaIsUp: Boolean? = null,
    val periodExpenseFormatted: String = "",
    val expenseDeltaPercent: Int? = null,
    val expenseDeltaIsDecrease: Boolean? = null,
    val periodKeptFormatted: String = "",
    val keptPercent: Int? = null,
    val keptSummaryText: String = "",
    val keptDeltaPercent: Int? = null,
    val keptDeltaIsUp: Boolean? = null,
    val totalAccountsBalanceFormatted: String = "",
    val accountCount: Int = 0,
    val accountSegments: List<DashboardAccountSegment> = emptyList(),
    val debtToPayFormatted: String = "",
    val debtToReceiveFormatted: String = "",
    val activeDebtCount: Int = 0,
    val hasDebtToPay: Boolean = false,
    val hasDebtToReceive: Boolean = false,
    val budgetSpentFormatted: String = "",
    val budgetLimitFormatted: String = "",
    val budgetProgressFraction: Float = 0f,
    val activeBudgetCount: Int = 0,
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

    private const val MAX_ACCOUNT_SEGMENTS = 5

    private data class PeriodWindow(
        val start: Date,
        val end: Date,
        val previousStart: Date,
        val previousEnd: Date
    )

    private data class WealthAndDebtSummary(
        val netWorthFormatted: String,
        val breakdownText: String,
        val totalAccountsBalanceFormatted: String,
        val debtToPayFormatted: String,
        val debtToReceiveFormatted: String,
        val activeDebtCount: Int,
        val hasDebtToPay: Boolean,
        val hasDebtToReceive: Boolean
    )

    private data class PeriodFlowStats(
        val currentIncome: Long,
        val previousIncome: Long,
        val currentExpense: Long,
        val previousExpense: Long
    )

    private data class BudgetStatusSummary(
        val activeBudgetCount: Int,
        val spentFormatted: String,
        val limitFormatted: String,
        val progressFraction: Float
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
        val primaryCurrencySymbol = resolvePrimaryCurrencySymbol(primaryCurrency)
        val allCurrencySymbols = resolveAllCurrencySymbols(context, primaryCurrencySymbol)
        val formatter = MoneyFormatter.getInstance()

        val recurringCount = queryRecurringCount(resolver)
        val wealthAndDebt = queryWealthAndDebtSummary(
            context = context,
            resolver = resolver,
            wallets = ledger.wallets,
            primaryCurrency = primaryCurrency,
            formatter = formatter
        )
        val accountSegments = buildAccountSegments(
            wallets = ledger.wallets,
            primaryCurrency = primaryCurrency,
            formatter = formatter
        )
        val flows = queryPeriodFlows(
            resolver = resolver,
            currentWalletId = currentWalletId,
            window = window
        )
        val budgetStatus = queryBudgetStatus(
            resolver = resolver,
            primaryCurrency = primaryCurrency,
            formatter = formatter
        )

        val currentKept = flows.currentIncome - flows.currentExpense
        val previousKept = flows.previousIncome - flows.previousExpense
        val keptPercent = if (flows.currentIncome > 0L) {
            ((currentKept.toDouble() / flows.currentIncome.toDouble()) * 100.0)
                .roundToInt()
                .coerceIn(-999, 100)
        } else {
            null
        }
        val keptSummaryText = if (flows.currentIncome > 0L || flows.currentExpense > 0L) {
            context.getString(
                R.string.overview_kept_summary,
                formatCompactAmount(formatter, primaryCurrency, currentKept),
                formatCompactAmount(formatter, primaryCurrency, flows.currentIncome)
            )
        } else {
            ""
        }

        val (incomeDeltaPct, incomeDeltaIsUp) = computeDeltaPercent(
            current = flows.currentIncome,
            previous = flows.previousIncome
        )
        val (expenseDeltaPct, expenseIsIncrease) = computeDeltaPercent(
            current = flows.currentExpense,
            previous = flows.previousExpense
        )
        val expenseDeltaIsDecrease = expenseIsIncrease?.let { !it }
        val (keptDeltaPct, keptDeltaIsUp) = computeDeltaPercent(
            current = currentKept,
            previous = previousKept
        )

        return OverviewDashboardUiState(
            currentWalletId = currentWalletId,
            walletTitle = walletTitle,
            activeWallet = activeWallet,
            wallets = ledger.wallets,
            totalWalletMoney = ledger.totalMoney,
            primaryCurrencySymbol = primaryCurrencySymbol,
            allCurrencySymbols = allCurrencySymbols,
            recurringCount = recurringCount,
            netWorthFormatted = wealthAndDebt.netWorthFormatted,
            netWorthBreakdownText = wealthAndDebt.breakdownText,
            selectedPeriod = period,
            periodIncomeFormatted = formatCompactAmount(formatter, primaryCurrency, flows.currentIncome),
            incomeDeltaPercent = incomeDeltaPct,
            incomeDeltaIsUp = incomeDeltaIsUp,
            periodExpenseFormatted = formatCompactAmount(formatter, primaryCurrency, flows.currentExpense),
            expenseDeltaPercent = expenseDeltaPct,
            expenseDeltaIsDecrease = expenseDeltaIsDecrease,
            periodKeptFormatted = formatCompactAmount(formatter, primaryCurrency, currentKept),
            keptPercent = keptPercent,
            keptSummaryText = keptSummaryText,
            keptDeltaPercent = keptDeltaPct,
            keptDeltaIsUp = keptDeltaIsUp,
            totalAccountsBalanceFormatted = wealthAndDebt.totalAccountsBalanceFormatted,
            accountCount = ledger.wallets.size,
            accountSegments = accountSegments,
            debtToPayFormatted = wealthAndDebt.debtToPayFormatted,
            debtToReceiveFormatted = wealthAndDebt.debtToReceiveFormatted,
            activeDebtCount = wealthAndDebt.activeDebtCount,
            hasDebtToPay = wealthAndDebt.hasDebtToPay,
            hasDebtToReceive = wealthAndDebt.hasDebtToReceive,
            budgetSpentFormatted = budgetStatus.spentFormatted,
            budgetLimitFormatted = budgetStatus.limitFormatted,
            budgetProgressFraction = budgetStatus.progressFraction,
            activeBudgetCount = budgetStatus.activeBudgetCount,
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

    @Volatile
    private var cachedAssetSymbols: List<String>? = null

    internal fun resolvePrimaryCurrencySymbol(primaryCurrency: CurrencyUnit?): String {
        val candidate = primaryCurrency ?: CurrencyManager.getDefaultCurrency()
        return candidate?.symbol?.trim()?.takeIf { it.isNotEmpty() }
            ?: candidate?.iso?.trim()?.takeIf { it.isNotEmpty() }
            ?: "₹"
    }

    internal fun resolveAllCurrencySymbols(
        context: Context,
        primarySymbol: String
    ): List<String> {
        val rawSymbols = CurrencyManager.getCurrencies()
            .mapNotNull { unit ->
                unit.symbol?.trim()?.takeIf { it.isNotEmpty() }
                    ?: unit.iso.trim().takeIf { it.isNotEmpty() }
            }
            .ifEmpty { loadCurrencySymbolsFromAssets(context) }
            .ifEmpty { FALLBACK_WORLD_CURRENCY_SYMBOLS }

        val ordered = LinkedHashSet<String>(rawSymbols.size + 1)
        ordered.add(primarySymbol)
        for (symbol in rawSymbols) {
            ordered.add(symbol)
        }
        return ordered.toList()
    }

    private fun loadCurrencySymbolsFromAssets(context: Context): List<String> {
        cachedAssetSymbols?.let { return it }
        val loaded = try {
            val json = context.assets.open("resources/currencies.json")
                .bufferedReader()
                .use { it.readText() }
            val array = JSONArray(json)
            val result = ArrayList<String>(array.length())
            for (i in 0 until array.length()) {
                val entry = array.optJSONObject(i) ?: continue
                val symbol = entry.optString("symbol").trim()
                val code = entry.optString("code").trim()
                val token = symbol.ifEmpty { code }
                if (token.isNotEmpty()) {
                    result.add(token)
                }
            }
            result.distinct()
        } catch (_: IOException) {
            emptyList()
        } catch (_: JSONException) {
            emptyList()
        }
        if (loaded.isNotEmpty()) {
            cachedAssetSymbols = loaded
        }
        return loaded
    }

    private val FALLBACK_WORLD_CURRENCY_SYMBOLS = listOf(
        "₹", "$", "€", "£", "¥", "₩", "₽", "₺", "฿", "₫",
        "₦", "₱", "₴", "₪", "₡", "₵", "₸", "৳", "֏", "؋",
        "ƒ", "CHF", "kr", "zł", "Kč", "Ft", "lei", "RM", "Rp", "S/",
        "R$", "лв", "د.إ", "ر.س", "د.ك", "Q", "L", "Kz", "Br", "P",
        "K", "T", "D", "Le", "m", "ман", "B/.", "₲", "Bs", "Nu."
    )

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

    private fun formatMoneyOrZero(
        formatter: MoneyFormatter,
        money: Money,
        primaryCurrency: CurrencyUnit?
    ): String {
        return if (money.numberOfCurrencies > 0) {
            formatter.getNotTintedString(money)
        } else {
            formatCompactAmount(formatter, primaryCurrency, 0L)
        }
    }

    private fun buildPeriodWindow(period: DashboardPeriod, now: Date): PeriodWindow {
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
                PeriodWindow(start, end, prevStart, prevEnd)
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
                PeriodWindow(start, end, prevStart, prevEnd)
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
                PeriodWindow(yearStart, end, prevYearStart, prevYearEnd)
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

    private fun queryRecurringCount(resolver: ContentResolver): Int {
        val txCount = countRows(
            resolver = resolver,
            uri = DataContentProvider.CONTENT_RECURRENT_TRANSACTIONS,
            projection = arrayOf(Contract.RecurrentTransaction.ID),
            selection = "${Contract.RecurrentTransaction.WALLET_ARCHIVED} = 0"
        )
        val transferCount = countRows(
            resolver = resolver,
            uri = DataContentProvider.CONTENT_RECURRENT_TRANSFERS,
            projection = arrayOf(Contract.RecurrentTransfer.ID),
            selection = "${Contract.RecurrentTransfer.WALLET_FROM_ARCHIVED} = 0 " +
                "AND ${Contract.RecurrentTransfer.WALLET_TO_ARCHIVED} = 0"
        )
        return txCount + transferCount
    }

    private fun countRows(
        resolver: ContentResolver,
        uri: Uri,
        projection: Array<String>,
        selection: String
    ): Int {
        return resolver.query(uri, projection, selection, null, null)?.use { it.count } ?: 0
    }

    private fun queryWealthAndDebtSummary(
        context: Context,
        resolver: ContentResolver,
        wallets: List<Wallet>,
        primaryCurrency: CurrencyUnit?,
        formatter: MoneyFormatter
    ): WealthAndDebtSummary {
        val balancesMoney = Money()
        wallets.forEach { wallet ->
            val iso = wallet.currency?.iso
            if (iso != null) {
                balancesMoney.addMoney(iso, wallet.startMoney + wallet.totalMoney)
            }
        }
        val netWorthMoney = Money().apply { addMoney(balancesMoney) }
        val liabilitiesMoney = Money()
        val receivablesMoney = Money()
        var activeDebtCount = 0

        val debtProjection = arrayOf(
            Contract.Debt.TYPE,
            Contract.Debt.MONEY,
            Contract.Debt.PROGRESS,
            Contract.Debt.WALLET_CURRENCY
        )
        val debtSelection = "${Contract.Debt.WALLET_ARCHIVED} = 0 AND ${Contract.Debt.ARCHIVED} = 0"
        resolver.query(
            DataContentProvider.CONTENT_DEBTS,
            debtProjection,
            debtSelection,
            null,
            null
        )?.use { cursor ->
            val typeIdx = cursor.getColumnIndexOrThrow(Contract.Debt.TYPE)
            val moneyIdx = cursor.getColumnIndexOrThrow(Contract.Debt.MONEY)
            val progressIdx = cursor.getColumnIndexOrThrow(Contract.Debt.PROGRESS)
            val currencyIdx = cursor.getColumnIndexOrThrow(Contract.Debt.WALLET_CURRENCY)
            while (cursor.moveToNext()) {
                val currencyIso = cursor.getString(currencyIdx) ?: continue
                val remaining = maxOf(0L, abs(cursor.getLong(moneyIdx)) - abs(cursor.getLong(progressIdx)))
                if (remaining <= 0L) {
                    continue
                }
                activeDebtCount++
                when (Contract.DebtType.fromValue(cursor.getInt(typeIdx))) {
                    Contract.DebtType.DEBT -> {
                        liabilitiesMoney.addMoney(currencyIso, remaining)
                        netWorthMoney.removeMoney(currencyIso, remaining)
                    }
                    Contract.DebtType.CREDIT -> {
                        receivablesMoney.addMoney(currencyIso, remaining)
                        netWorthMoney.addMoney(currencyIso, remaining)
                    }
                    null -> Unit
                }
            }
        }

        val totalAccountsFormatted = formatMoneyOrZero(formatter, balancesMoney, primaryCurrency)
        val netWorthFormatted = formatMoneyOrZero(formatter, netWorthMoney, primaryCurrency)

        val hasDebtToPay = liabilitiesMoney.currencyMoneys.values.any { it > 0L }
        val hasDebtToReceive = receivablesMoney.currencyMoneys.values.any { it > 0L }
        val breakdownText = if (hasDebtToPay) {
            val liabilitiesText = formatter.getNotTintedString(liabilitiesMoney)
            context.getString(R.string.overview_net_worth_breakdown, totalAccountsFormatted, liabilitiesText)
        } else {
            ""
        }

        val debtToPayFormatted = formatMoneyOrZero(formatter, liabilitiesMoney, primaryCurrency)
        val debtToReceiveFormatted = if (hasDebtToReceive) {
            formatter.getNotTintedString(receivablesMoney)
        } else {
            ""
        }

        return WealthAndDebtSummary(
            netWorthFormatted = netWorthFormatted,
            breakdownText = breakdownText,
            totalAccountsBalanceFormatted = totalAccountsFormatted,
            debtToPayFormatted = debtToPayFormatted,
            debtToReceiveFormatted = debtToReceiveFormatted,
            activeDebtCount = activeDebtCount,
            hasDebtToPay = hasDebtToPay,
            hasDebtToReceive = hasDebtToReceive
        )
    }

    private fun buildAccountSegments(
        wallets: List<Wallet>,
        primaryCurrency: CurrencyUnit?,
        formatter: MoneyFormatter
    ): List<DashboardAccountSegment> {
        val positiveWallets = wallets
            .map { wallet -> wallet to (wallet.startMoney + wallet.totalMoney) }
            .filter { (_, balance) -> balance > 0L }
            .sortedByDescending { (_, balance) -> balance }

        if (positiveWallets.isEmpty()) {
            return emptyList()
        }

        val totalPositive = positiveWallets.sumOf { it.second }.toDouble()
        if (totalPositive <= 0.0) {
            return emptyList()
        }

        return positiveWallets.take(MAX_ACCOUNT_SEGMENTS).map { (wallet, balance) ->
            DashboardAccountSegment(
                walletId = wallet.id,
                name = wallet.name.orEmpty(),
                balance = balance,
                formattedBalance = formatCompactAmount(formatter, wallet.currency ?: primaryCurrency, balance),
                fraction = (balance.toDouble() / totalPositive).toFloat().coerceIn(0.05f, 1f)
            )
        }
    }

    private fun queryBudgetStatus(
        resolver: ContentResolver,
        primaryCurrency: CurrencyUnit?,
        formatter: MoneyFormatter
    ): BudgetStatusSummary {
        val projection = arrayOf(
            Contract.Budget.MONEY,
            Contract.Budget.PROGRESS,
            Contract.Budget.CURRENCY
        )
        val selection = "${Contract.Budget.END_DATE} >= DATE('now', 'localtime')"
        val spentMoney = Money()
        val limitMoney = Money()
        var activeCount = 0
        var spentSum = 0L
        var limitSum = 0L

        resolver.query(
            DataContentProvider.CONTENT_BUDGETS,
            projection,
            selection,
            null,
            null
        )?.use { cursor ->
            val moneyIdx = cursor.getColumnIndexOrThrow(Contract.Budget.MONEY)
            val progressIdx = cursor.getColumnIndexOrThrow(Contract.Budget.PROGRESS)
            val currencyIdx = cursor.getColumnIndexOrThrow(Contract.Budget.CURRENCY)
            while (cursor.moveToNext()) {
                val limit = abs(cursor.getLong(moneyIdx))
                val spent = abs(cursor.getLong(progressIdx))
                val iso = cursor.getString(currencyIdx) ?: primaryCurrency?.iso
                activeCount++
                spentSum += spent
                limitSum += limit
                if (iso != null) {
                    spentMoney.addMoney(iso, spent)
                    limitMoney.addMoney(iso, limit)
                }
            }
        }

        val fraction = if (limitSum > 0L) {
            (spentSum.toDouble() / limitSum.toDouble()).toFloat().coerceIn(0f, 1f)
        } else {
            0f
        }

        return BudgetStatusSummary(
            activeBudgetCount = activeCount,
            spentFormatted = formatMoneyOrZero(formatter, spentMoney, primaryCurrency),
            limitFormatted = formatMoneyOrZero(formatter, limitMoney, primaryCurrency),
            progressFraction = fraction
        )
    }

    private fun queryPeriodFlows(
        resolver: ContentResolver,
        currentWalletId: Long,
        window: PeriodWindow
    ): PeriodFlowStats {
        val walletFilter = if (currentWalletId == PreferenceManager.TOTAL_WALLET_ID) {
            "${Contract.Transaction.WALLET_COUNT_IN_TOTAL} = 1" to null
        } else {
            "${Contract.Transaction.WALLET_ID} = ?" to arrayOf(currentWalletId.toString())
        }
        val minStart = if (window.previousStart.before(window.start)) window.previousStart else window.start
        val maxEnd = if (window.end.after(window.previousEnd)) window.end else window.previousEnd
        val selection = "${walletFilter.first} AND ${Contract.Transaction.CONFIRMED} = '1' " +
            "AND ${Contract.Transaction.COUNT_IN_TOTAL} = '1' " +
            "AND ${Contract.Transaction.REPORT_FILTER} " +
            "AND DATETIME(${Contract.Transaction.DATE}) >= DATETIME('${DateUtils.getSQLDateTimeString(minStart)}') " +
            "AND DATETIME(${Contract.Transaction.DATE}) <= DATETIME('${DateUtils.getSQLDateTimeString(maxEnd)}') " +
            "AND DATETIME(${Contract.Transaction.DATE}) <= DATETIME('now', 'localtime')"

        val projection = arrayOf(
            Contract.Transaction.DATE,
            Contract.Transaction.MONEY,
            Contract.Transaction.DIRECTION
        )

        var currentIncome = 0L
        var previousIncome = 0L
        var currentExpense = 0L
        var previousExpense = 0L

        resolver.query(
            DataContentProvider.CONTENT_CATEGORY_LINES,
            projection,
            selection,
            walletFilter.second,
            null
        )?.use { cursor ->
            val dateIdx = cursor.getColumnIndexOrThrow(Contract.Transaction.DATE)
            val moneyIdx = cursor.getColumnIndexOrThrow(Contract.Transaction.MONEY)
            val dirIdx = cursor.getColumnIndexOrThrow(Contract.Transaction.DIRECTION)

            while (cursor.moveToNext()) {
                val dateStr = cursor.getString(dateIdx) ?: continue
                val date = DateUtils.getDateFromSQLDateTimeString(dateStr)
                val amount = abs(cursor.getLong(moneyIdx))
                val direction = cursor.getInt(dirIdx)
                val inCurrent = !date.before(window.start) && !date.after(window.end)
                val inPrevious = !date.before(window.previousStart) && !date.after(window.previousEnd)

                when (direction) {
                    Contract.Direction.INCOME -> {
                        if (inCurrent) currentIncome += amount
                        if (inPrevious) previousIncome += amount
                    }
                    Contract.Direction.EXPENSE -> {
                        if (inCurrent) currentExpense += amount
                        if (inPrevious) previousExpense += amount
                    }
                }
            }
        }
        return PeriodFlowStats(
            currentIncome = currentIncome,
            previousIncome = previousIncome,
            currentExpense = currentExpense,
            previousExpense = previousExpense
        )
    }

    private fun computeDeltaPercent(
        current: Long,
        previous: Long
    ): Pair<Int?, Boolean?> {
        if (previous <= 0L) {
            return null to null
        }
        val diff = current - previous
        val pct = ((abs(diff).toDouble() / previous.toDouble()) * 100.0).roundToInt()
        return if (diff == 0L || pct == 0) {
            0 to null
        } else {
            pct to (diff > 0L)
        }
    }
}
