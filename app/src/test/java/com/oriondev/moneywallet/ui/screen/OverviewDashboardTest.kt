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
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.database.TestDatabases
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.NewEditTransactionActivity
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
        mWalletId = insertWallet("Main", 0)
        PreferenceManager.setCurrentWallet(mContext, mWalletId, "Main")
    }

    @Test
    fun recentActivityCapsAtLatestFiveTransactionsAndSetsHasMore() {
        val foodId = insertCategory("Food")
        val now = Date()
        for (i in 1..8) {
            val cal = Calendar.getInstance().apply {
                time = now
                add(Calendar.HOUR_OF_DAY, -i)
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
        assertEquals(5, state.recentTransactions.size)
        assertTrue(state.hasMoreTransactions)
        assertEquals(listOf("Item 1", "Item 2", "Item 3", "Item 4", "Item 5"), state.recentTransactions.map { it.title })
    }

    @Test
    fun topCategoriesChartAndDeltaReflectPeriodExpenses() {
        val foodId = insertCategory("Food")
        val travelId = insertCategory("Travel")
        val shoppingId = insertCategory("Shopping")
        val utilitiesId = insertCategory("Utilities")

        val now = Date()
        val prevMonthCal = Calendar.getInstance().apply {
            time = now
            add(Calendar.MONTH, -1)
        }

        // Current month expenses: Food 7940, Travel 5960, Shopping 4970, Utilities 1000
        insertTransaction(mWalletId, foodId, "Lunch", 7940L, now)
        insertTransaction(mWalletId, travelId, "Bus", 5960L, now)
        insertTransaction(mWalletId, shoppingId, "Store", 4970L, now)
        insertTransaction(mWalletId, utilitiesId, "Power", 1000L, now)

        // Previous month expense: Shopping 10000 -> current total 19870 > 10000, Shopping 50% less
        insertTransaction(mWalletId, shoppingId, "Prev Store", 10000L, prevMonthCal.time)

        val state = OverviewDashboardData.load(mContext, DashboardPeriod.THIS_MONTH, now)
        assertEquals(3, state.topCategories.size)
        assertEquals(listOf("Food", "Travel", "Shopping"), state.topCategories.map { it.name })
        assertEquals(7, state.chartPoints.size)
        assertEquals(19870L, state.chartPoints.last().amount)
        assertTrue(state.chartPoints.last().isHighlighted)
        assertFalse(state.hasMoreTransactions)
        assertEquals(99, state.deltaPercent)
        assertFalse(state.deltaIsDecrease)
    }

    private fun insertWallet(name: String, index: Int): Long {
        val values = ContentValues().apply {
            put(Contract.Wallet.NAME, name)
            put(Contract.Wallet.ICON, ICON)
            put(Contract.Wallet.CURRENCY, "INR")
            put(Contract.Wallet.START_MONEY, 0L)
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
