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
        PreferenceManager.setOverviewQuickActionOrder("")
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
    fun topCategoriesRankByUsageFrequencyAndHeroShowsAllWalletsTotal() {
        val secondWalletId = insertWallet("Savings", 1, startMoney = 5000L)
        assertTrue(secondWalletId > 0L)

        val foodId = insertCategory("Food")
        val travelId = insertCategory("Travel")
        val shoppingId = insertCategory("Shopping")
        val utilitiesId = insertCategory("Utilities")

        val now = Date()
        val prevMonthCal = Calendar.getInstance().apply {
            time = now
            add(Calendar.MONTH, -1)
        }

        // Shopping: 4 tx (total 200), Food: 3 tx (total 300), Travel: 2 tx (total 400), Utilities: 1 tx (total 5000)
        repeat(4) { i ->
            val t = Calendar.getInstance().apply {
                time = now
                add(Calendar.MINUTE, -(i + 1))
            }.time
            insertTransaction(mWalletId, shoppingId, "Shop $i", 50L, t)
        }
        repeat(3) { i ->
            val t = Calendar.getInstance().apply {
                time = now
                add(Calendar.MINUTE, -(i + 10))
            }.time
            insertTransaction(mWalletId, foodId, "Meal $i", 100L, t)
        }
        repeat(2) { i ->
            val t = Calendar.getInstance().apply {
                time = now
                add(Calendar.MINUTE, -(i + 20))
            }.time
            insertTransaction(mWalletId, travelId, "Trip $i", 200L, t)
        }
        insertTransaction(mWalletId, utilitiesId, "Power", 5000L, now)

        // Previous month expense: Shopping 1000
        insertTransaction(mWalletId, shoppingId, "Prev Store", 1000L, prevMonthCal.time)

        val state = OverviewDashboardData.load(mContext, DashboardPeriod.THIS_MONTH, now)
        assertEquals(3, state.topCategories.size)
        assertEquals(
            listOf("Shopping", "Food", "Travel"),
            state.topCategories.map { it.name }
        )
        assertEquals(listOf(4, 3, 2), state.topCategories.map { it.usageCount })
        // Total balance of all wallets = 10000 + 5000 - expenses(200 + 300 + 400 + 5000 + 1000 = 6900) = 8100 (₹81.00)
        assertFalse(state.totalBalanceFormatted == state.totalExpenseFormatted)
        assertTrue(state.totalBalanceFormatted.contains("81"))
        assertEquals(7, state.chartPoints.size)
        assertEquals(5900L, state.chartPoints.last().amount)
        assertTrue(state.chartPoints.last().isHighlighted)
    }

    @Test
    fun quickActionsPinExpenseAndTransferAndPersistDraggableOrder() {
        val initial = OverviewQuickAction.loadOrderedActions()
        assertEquals(
            listOf(
                OverviewQuickAction.EXPENSE,
                OverviewQuickAction.TRANSFER,
                OverviewQuickAction.SPENDING_OVERVIEW,
                OverviewQuickAction.CALCULATOR
            ),
            initial.take(4)
        )
        assertFalse(mContext.getString(R.string.overview_action_add_expense).contains('\n'))
        assertEquals("Spending Overview", mContext.getString(R.string.overview_action_spending_overview))

        // Attempt to move TRANSFER/EXPENSE in saveOrderedActions -> pinned positions stay locked first & second
        val reorderedAttempt = listOf(
            OverviewQuickAction.EXPORT,
            OverviewQuickAction.TRANSFER,
            OverviewQuickAction.SPENDING_OVERVIEW,
            OverviewQuickAction.EXPENSE,
            OverviewQuickAction.CALENDAR
        )
        val saved = OverviewQuickAction.saveOrderedActions(reorderedAttempt)
        val reloaded = OverviewQuickAction.loadOrderedActions()
        assertEquals(saved, reloaded)
        assertEquals(
            listOf(
                OverviewQuickAction.EXPENSE,
                OverviewQuickAction.TRANSFER,
                OverviewQuickAction.EXPORT,
                OverviewQuickAction.SPENDING_OVERVIEW
            ),
            reloaded.take(4)
        )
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
