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
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.database.TestDatabases
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.NewEditTransactionActivity
import com.oriondev.moneywallet.utils.DateFormatter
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
    fun recentActivityCapsAtLatestThreeTransactionsAndUsesTransactionListFormatting() {
        val foodId = insertCategory("Food")
        val now = Date()
        var latestDate = now
        for (i in 1..6) {
            val cal = Calendar.getInstance().apply {
                time = now
                add(Calendar.HOUR_OF_DAY, -i)
            }
            if (i == 1) {
                latestDate = cal.time
            }
            insertTransaction(
                walletId = mWalletId,
                categoryId = foodId,
                description = "Item $i",
                money = i * 100L,
                date = cal.time
            )
        }

        val state = OverviewDashboardData.load(mContext, DashboardPeriod.THIS_MONTH, now)
        assertEquals(3, state.recentTransactions.size)
        assertTrue(state.hasMoreTransactions)
        assertEquals(
            listOf("Item 1", "Item 2", "Item 3"),
            state.recentTransactions.map { it.description }
        )
        assertEquals(listOf("Food", "Food", "Food"), state.recentTransactions.map { it.categoryName })
        assertEquals(
            DateFormatter.getFormattedDateTime(latestDate),
            state.recentTransactions.first().formattedDate
        )
    }

    @Test
    fun netWorthCombinesAllWalletsBalancesLiabilitiesAndReceivables() {
        val secondWalletId = insertWallet("Savings", 1, startMoney = 5000L)
        assertTrue(secondWalletId > 0L)

        val foodId = insertCategory("Food")
        val now = Date()
        val prevMonthCal = Calendar.getInstance().apply {
            time = now
            add(Calendar.MONTH, -1)
        }

        // Current month expense: 3000; previous month expense: 2000 -> total balances = 10000 + 5000 - 5000 = 10000
        insertTransaction(mWalletId, foodId, "Meal", 3000L, now)
        insertTransaction(mWalletId, foodId, "Prev Meal", 2000L, prevMonthCal.time)

        // Add unsettled liability (DEBT) of 4000 and receivable (CREDIT) of 1000 without master cash tx
        // Net worth = 10000 + 1000 - 4000 = 7000 (₹70.00)
        insertDebt(mWalletId, Contract.DebtType.DEBT, "Credit Card", 4000L, now)
        insertDebt(secondWalletId, Contract.DebtType.CREDIT, "Friend", 1000L, now)

        val state = OverviewDashboardData.load(mContext, DashboardPeriod.THIS_MONTH, now)
        assertFalse(state.netWorthFormatted == state.totalExpenseFormatted)
        assertTrue("Expected net worth around ₹70, got ${state.netWorthFormatted}", state.netWorthFormatted.contains("70"))
        assertTrue(
            "Expected breakdown to include balances and liabilities, got ${state.netWorthBreakdownText}",
            state.netWorthBreakdownText.contains("100") && state.netWorthBreakdownText.contains("40")
        )
        assertEquals(7, state.chartPoints.size)
        assertEquals(3000L, state.chartPoints.last().amount)
        assertTrue(state.chartPoints.last().isHighlighted)
        assertEquals(50, state.deltaPercent)
        assertFalse(state.deltaIsDecrease)
    }

    @Test
    fun primaryActionButtonLabelsResolveCleanly() {
        assertEquals("Add Transaction", mContext.getString(R.string.overview_action_add_transaction))
        assertEquals("Add Transfer", mContext.getString(R.string.overview_action_add_transfer))
        assertEquals("Net worth", mContext.getString(R.string.overview_net_worth))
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

    private fun insertWallet(name: String, index: Int, startMoney: Long = 0L): Long {
        val values = ContentValues().apply {
            put(Contract.Wallet.NAME, name)
            put(Contract.Wallet.ICON, ICON)
            put(Contract.Wallet.CURRENCY, "INR")
            put(Contract.Wallet.START_MONEY, startMoney)
            put(Contract.Wallet.COUNT_IN_TOTAL, true)
            put(Contract.Wallet.ARCHIVED, false)
            put(Contract.Wallet.INDEX, index)
        }
        val uri = mResolver.insert(DataContentProvider.CONTENT_WALLETS, values)
        return if (uri != null) ContentUris.parseId(uri) else -1L
    }

    private fun insertCategory(name: String): Long {
        val values = ContentValues().apply {
            put(Contract.Category.NAME, name)
            put(Contract.Category.ICON, ICON)
            put(Contract.Category.TYPE, Contract.CategoryType.EXPENSE.value)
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
        date: Date
    ): Long {
        val values = ContentValues().apply {
            put(Contract.Transaction.MONEY, money)
            put(Contract.Transaction.DATE, DateUtils.getSQLDateTimeString(date))
            put(Contract.Transaction.DESCRIPTION, description)
            put(Contract.Transaction.CATEGORY_ID, categoryId)
            put(Contract.Transaction.DIRECTION, Contract.Direction.EXPENSE)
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
