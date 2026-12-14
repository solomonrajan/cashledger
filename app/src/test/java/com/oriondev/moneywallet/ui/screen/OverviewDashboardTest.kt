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
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.background.OverviewDataLoader
import com.oriondev.moneywallet.model.Group
import com.oriondev.moneywallet.model.OverviewSetting
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.database.TestDatabases
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.NewEditTransactionActivity
import com.oriondev.moneywallet.ui.fragment.singlepanel.OverviewSinglePanelFragment
import com.oriondev.moneywallet.utils.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Calendar
import java.util.Date

@RunWith(RobolectricTestRunner::class)
class OverviewDashboardTest {

    private lateinit var mContext: Context
    private lateinit var mResolver: ContentResolver
    private var mWalletId: Long = 0L

    @Before
    fun setUp() {
        mContext = ApplicationProvider.getApplicationContext()
        TestDatabases.useFreshDatabase(mContext)
        mResolver = mContext.contentResolver
        mWalletId = insertWallet("Main", 0, startMoney = 10000L)
        PreferenceManager.setCurrentWallet(mContext, mWalletId, "Main")
    }

    @Test
    fun flowsKeptPercentageAndAccountSegmentsReflectLedger() {
        val savingsId = insertWallet("Savings", 1, startMoney = 25000L)
        assertTrue(savingsId > 0L)

        val salaryId = insertCategory("Salary", Contract.CategoryType.INCOME)
        val foodId = insertCategory("Food", Contract.CategoryType.EXPENSE)
        val now = Date()
        val prevMonth = Calendar.getInstance().apply {
            time = now
            add(Calendar.MONTH, -1)
        }.time

        insertTransaction(mWalletId, salaryId, "Salary", 10000L, now, Contract.Direction.INCOME)
        insertTransaction(mWalletId, foodId, "Lunch", 4000L, now, Contract.Direction.EXPENSE)
        insertTransaction(mWalletId, salaryId, "Prev Salary", 8000L, prevMonth, Contract.Direction.INCOME)
        insertTransaction(mWalletId, foodId, "Prev Lunch", 2000L, prevMonth, Contract.Direction.EXPENSE)

        val state = OverviewDashboardData.load(mContext, DashboardPeriod.THIS_MONTH, now)
        assertEquals(2, state.accountCount)
        assertEquals(2, state.accountSegments.size)
        assertEquals("Savings", state.accountSegments.first().name)
        assertTrue(state.periodIncomeFormatted.contains("100"))
        assertTrue(state.periodExpenseFormatted.contains("40"))
        assertTrue(state.periodKeptFormatted.contains("60"))
        assertEquals(60, state.keptPercent)
        assertEquals(25, state.incomeDeltaPercent)
        assertEquals(true, state.incomeDeltaIsUp)
        assertEquals(100, state.expenseDeltaPercent)
        assertEquals(false, state.expenseDeltaIsDecrease)
    }

    @Test
    fun netWorthDebtsAndRecurringCountsAggregateAccurately() {
        val secondWalletId = insertWallet("Savings", 1, startMoney = 5000L)
        assertTrue(secondWalletId > 0L)

        val foodId = insertCategory("Food", Contract.CategoryType.EXPENSE)
        val now = Date()

        // Main: 10000 - 3000 = 7000; Savings: 5000 -> total wallet balances = 12000 (₹120.00)
        insertTransaction(mWalletId, foodId, "Meal", 3000L, now, Contract.Direction.EXPENSE)

        // Add unsettled liability (DEBT) of 4000 and receivable (CREDIT) of 1000 without master cash tx
        // Net worth = 12000 + 1000 - 4000 = 9000 (₹90.00)
        insertDebt(mWalletId, Contract.DebtType.DEBT, "Credit Card", 4000L, now)
        insertDebt(secondWalletId, Contract.DebtType.CREDIT, "Friend", 1000L, now)

        val state = OverviewDashboardData.load(mContext, DashboardPeriod.THIS_MONTH, now)
        assertEquals(0, state.recurringCount)
        assertTrue(state.hasDebtToPay)
        assertTrue(state.hasDebtToReceive)
        assertEquals(2, state.activeDebtCount)
        assertFalse(state.netWorthFormatted == state.periodExpenseFormatted)
        assertTrue("Expected net worth around ₹90, got ${state.netWorthFormatted}", state.netWorthFormatted.contains("90"))
        assertTrue(
            "Expected breakdown to include balances and liabilities, got ${state.netWorthBreakdownText}",
            state.netWorthBreakdownText.contains("120") && state.netWorthBreakdownText.contains("40")
        )
    }

    @Test
    fun primaryActionAndCardLabelsResolveCleanly() {
        assertEquals("Add Transaction", mContext.getString(R.string.overview_action_add_transaction))
        assertEquals("Add Transfer", mContext.getString(R.string.overview_action_add_transfer))
        assertEquals("Net worth", mContext.getString(R.string.overview_net_worth))
        assertEquals("Accounts", mContext.getString(R.string.overview_accounts_title))
        assertEquals("Debt status", mContext.getString(R.string.overview_debt_status_title))
        assertEquals("Budget status", mContext.getString(R.string.overview_budget_status_title))
        assertEquals("All Wallets Overview", mContext.getString(R.string.overview_all_wallets_title))
    }

    @Test
    fun allWalletsOverviewModeIncludesTransactionsAcrossEveryCountInTotalWallet() {
        val secondWalletId = insertWallet("Second", 1, startMoney = 20000L)
        val salaryId = insertCategory("Salary", Contract.CategoryType.INCOME)
        val foodId = insertCategory("Food", Contract.CategoryType.EXPENSE)
        val now = Date()

        insertTransaction(mWalletId, salaryId, "Income 1", 10000L, now, Contract.Direction.INCOME)
        insertTransaction(secondWalletId, foodId, "Expense 2", 3000L, now, Contract.Direction.EXPENSE)

        val fragment = OverviewSinglePanelFragment.newInstance(allWallets = true)
        assertEquals(R.string.overview_all_wallets_title, fragment.resolveTitleRes())
        assertFalse(fragment.isShowingCurrentWallet())

        val startOfDay = Calendar.getInstance().apply {
            time = now
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.time
        val endOfDay = Calendar.getInstance().apply {
            time = now
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
        }.time

        val setting = OverviewSetting(startOfDay, endOfDay, Group.DAILY, OverviewSetting.CashFlow.NET_INCOMES)
        val allWalletsData = OverviewDataLoader(mContext, setting, mAllWallets = true).loadInBackground()
        assertTrue(allWalletsData.getPeriodCount() > 0)
        assertEquals(7000L, allWalletsData.getPeriodMoney(0).netIncomes.getMoney("INR"))
    }

    @Test
    fun heroCurrencyNoteMetadataPrioritizesActiveCurrencyAndIncludesWorldSymbols() {
        val usdWalletId = insertWallet("US Card", 1, startMoney = 50000L, currency = "USD")
        PreferenceManager.setCurrentWallet(mContext, mWalletId, "Main")
        val inrState = OverviewDashboardData.load(mContext, DashboardPeriod.THIS_MONTH, Date())
        assertEquals("₹", inrState.primaryCurrencySymbol)
        assertTrue(
            "Expected all world currency symbols to load from currencies.json, got ${inrState.allCurrencySymbols.size}",
            inrState.allCurrencySymbols.size >= 100
        )
        assertEquals("₹", inrState.allCurrencySymbols.first())
        assertTrue(inrState.allCurrencySymbols.containsAll(listOf("₹", "$", "€", "£", "¥")))

        PreferenceManager.setCurrentWallet(mContext, usdWalletId, "US Card")
        val usdState = OverviewDashboardData.load(mContext, DashboardPeriod.THIS_MONTH, Date())
        assertEquals("$", usdState.primaryCurrencySymbol)
        assertEquals("$", usdState.allCurrencySymbols.first())
    }

    private fun insertDebt(
        walletId: Long,
        type: Contract.DebtType,
        description: String,
        money: Long,
        date: Date
    ): Long {
        val values = ContentValues().apply {
            put(Contract.Debt.TYPE, type.value)
            put(Contract.Debt.ICON, ICON)
            put(Contract.Debt.DESCRIPTION, description)
            put(Contract.Debt.DATE, DateUtils.getSQLDateString(date))
            put(Contract.Debt.WALLET_ID, walletId)
            put(Contract.Debt.MONEY, money)
            put(Contract.Debt.ARCHIVED, false)
            put(Contract.Debt.INSERT_MASTER_TRANSACTION, false)
        }
        val uri = mResolver.insert(DataContentProvider.CONTENT_DEBTS, values)
        return if (uri != null) ContentUris.parseId(uri) else -1L
    }

    private fun insertWallet(
        name: String,
        index: Int,
        startMoney: Long = 0L,
        currency: String = "INR"
    ): Long {
        val values = ContentValues().apply {
            put(Contract.Wallet.NAME, name)
            put(Contract.Wallet.ICON, ICON)
            put(Contract.Wallet.CURRENCY, currency)
            put(Contract.Wallet.START_MONEY, startMoney)
            put(Contract.Wallet.COUNT_IN_TOTAL, true)
            put(Contract.Wallet.ARCHIVED, false)
            put(Contract.Wallet.INDEX, index)
        }
        val uri = mResolver.insert(DataContentProvider.CONTENT_WALLETS, values)
        return if (uri != null) ContentUris.parseId(uri) else -1L
    }

    private fun insertCategory(name: String, type: Contract.CategoryType): Long {
        val values = ContentValues().apply {
            put(Contract.Category.NAME, name)
            put(Contract.Category.ICON, ICON)
            put(Contract.Category.TYPE, type.value)
            put(Contract.Category.SHOW_REPORT, true)
        }
        val uri = mResolver.insert(DataContentProvider.CONTENT_CATEGORIES, values)
        return if (uri != null) ContentUris.parseId(uri) else -1L
    }

    private fun insertTransaction(
        walletId: Long,
        categoryId: Long,
        description: String,
        money: Long,
        date: Date,
        direction: Int
    ): Long {
        val values = ContentValues().apply {
            put(Contract.Transaction.MONEY, money)
            put(Contract.Transaction.DATE, DateUtils.getSQLDateTimeString(date))
            put(Contract.Transaction.DESCRIPTION, description)
            put(Contract.Transaction.CATEGORY_ID, categoryId)
            put(Contract.Transaction.DIRECTION, direction)
            put(Contract.Transaction.TYPE, NewEditTransactionActivity.TYPE_STANDARD)
            put(Contract.Transaction.WALLET_ID, walletId)
            put(Contract.Transaction.CONFIRMED, true)
            put(Contract.Transaction.COUNT_IN_TOTAL, true)
        }
        val uri = mResolver.insert(DataContentProvider.CONTENT_TRANSACTIONS, values)
        return if (uri != null) ContentUris.parseId(uri) else -1L
    }

    companion object {
        private const val ICON = "{\"type\":\"color\",\"color\":\"#000000\",\"name\":\"T\"}"
    }
}
