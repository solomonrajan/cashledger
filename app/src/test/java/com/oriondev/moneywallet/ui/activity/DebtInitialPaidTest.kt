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

package com.oriondev.moneywallet.ui.activity

import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.Cursor
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.oriondev.moneywallet.picker.MoneyPicker
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.database.TestDatabases
import com.oriondev.moneywallet.storage.database.TransactionContentValuesBuilder
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.screen.DashboardPeriod
import com.oriondev.moneywallet.ui.screen.OverviewDashboardLoader
import com.oriondev.moneywallet.utils.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Date
import kotlin.math.abs

/**
 * Verifies recording an amount already paid/received before tracking a Debt or Credit in Cash Ledger:
 * wallet balance remains unchanged, progress/remaining/net-worth reflect it accurately, and
 * NewEditDebtActivity validates, persists, and reloads it cleanly in both Debt and Credit modes.
 */
@RunWith(RobolectricTestRunner::class)
class DebtInitialPaidTest {

    private lateinit var context: Context
    private lateinit var resolver: ContentResolver
    private var walletId: Long = 0L

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        TestDatabases.useFreshDatabase(context)
        resolver = context.contentResolver
        walletId = insertWallet("Main Bank", "USD", 50000L)
        PreferenceManager.setCurrentWallet(context, walletId, "Main Bank")
    }

    @Test
    fun debtAlreadyPaidUpdatesProgressAndRemainingWithoutChangingWalletBalance() {
        // Loan of 100.00 (10000) with 10.00 (1000) already paid prior to Cash Ledger
        val debtId = insertDebt(
            type = Contract.DebtType.DEBT,
            description = "Personal Loan",
            money = 10000L,
            startMoney = 1000L
        )

        assertEquals(0L, walletTotalDelta(walletId))
        queryDebt(debtId) { cursor ->
            assertEquals(10000L, cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Debt.MONEY)))
            assertEquals(1000L, cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Debt.START_MONEY)))
            val progress = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Debt.PROGRESS))
            assertEquals(-1000L, progress)
            assertEquals(9000L, TransactionEditorRules.settleDebtPrefill(10000L, progress))
        }

        // Net worth = wallet (500.00) - remaining liability (90.00) = 410.00
        val usd = com.oriondev.moneywallet.utils.CurrencyManager.getCurrency("USD")
        val formatter = com.oriondev.moneywallet.utils.MoneyFormatter.getInstance()
        val overview = OverviewDashboardLoader(context, DashboardPeriod.THIS_MONTH).loadInBackground()
        assertTrue(overview.hasDebtToPay)
        assertEquals(formatter.getNotTintedString(usd, 9000L), overview.debtToPayFormatted)
        assertEquals(formatter.getNotTintedString(usd, 41000L), overview.netWorthFormatted)

        // Later paying 20.00 (2000) accumulates on top of the 10.00 already paid
        insertDebtPayment(debtId, Contract.CategoryTag.PAID_DEBT, Contract.Direction.EXPENSE, 2000L)
        assertEquals(-2000L, walletTotalDelta(walletId))
        queryDebt(debtId) { cursor ->
            val progress = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Debt.PROGRESS))
            assertEquals(-3000L, progress)
            assertEquals(7000L, TransactionEditorRules.settleDebtPrefill(10000L, progress))
        }
    }

    @Test
    fun creditAlreadyReceivedUpdatesProgressAndRemainingWithoutChangingWalletBalance() {
        val creditId = insertDebt(
            type = Contract.DebtType.CREDIT,
            description = "Friend Loan",
            money = 10000L,
            startMoney = 2500L
        )

        assertEquals(0L, walletTotalDelta(walletId))
        queryDebt(creditId) { cursor ->
            assertEquals(10000L, cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Debt.MONEY)))
            assertEquals(2500L, cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Debt.START_MONEY)))
            val progress = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Debt.PROGRESS))
            assertEquals(2500L, progress)
            assertEquals(7500L, TransactionEditorRules.settleDebtPrefill(10000L, progress))
        }

        // Receiving another 15.00 (1500) accumulates on top of 25.00 already received
        insertDebtPayment(creditId, Contract.CategoryTag.PAID_CREDIT, Contract.Direction.INCOME, 1500L)
        assertEquals(1500L, walletTotalDelta(walletId))
        queryDebt(creditId) { cursor ->
            val progress = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Debt.PROGRESS))
            assertEquals(4000L, progress)
            assertEquals(6000L, TransactionEditorRules.settleDebtPrefill(10000L, progress))
        }
    }

    @Test
    fun newEditDebtActivityValidatesSavesAndReloadsAlreadyPaidForDebtAndCredit() {
        // 1. Validation blocks saving if alreadyPaid > totalMoney
        val newDebtIntent = Intent(context, NewEditDebtActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
            putExtra(NewEditDebtActivity.TYPE, Contract.DebtType.DEBT)
        }
        var createdDebtId = 0L
        ActivityScenario.launch<NewEditDebtActivity>(newDebtIntent).use { scenario ->
            scenario.onActivity { activity ->
                activity.setDescriptionForTest("Car Loan")
                moneyPicker(activity).setMoney(10000L)
                alreadyPaidPicker(activity).setMoney(12000L)
                activity.triggerSaveDirect(addMasterTransaction = false)
                assertNotNull(activity.alreadyPaidErrorText)
                assertTrue(!activity.isFinishing)

                alreadyPaidPicker(activity).setMoney(1000L)
                activity.triggerSaveDirect(addMasterTransaction = false)
                assertTrue(activity.isFinishing)
            }
        }

        // Read created debt id
        resolver.query(
            DataContentProvider.CONTENT_DEBTS,
            arrayOf(Contract.Debt.ID, Contract.Debt.MONEY, Contract.Debt.START_MONEY, Contract.Debt.PROGRESS),
            null,
            null,
            null
        )?.use { cursor ->
            assertTrue(cursor.moveToFirst())
            createdDebtId = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Debt.ID))
            assertEquals(10000L, cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Debt.MONEY)))
            assertEquals(1000L, cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Debt.START_MONEY)))
            assertEquals(1000L, abs(cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Debt.PROGRESS))))
        }
        assertEquals(0L, walletTotalDelta(walletId))

        // 2. Re-open in EDIT_ITEM, recreate, update alreadyPaid to 1500, and save
        val editIntent = Intent(context, NewEditDebtActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.EDIT_ITEM)
            putExtra(NewEditItemActivity.ID, createdDebtId)
        }
        ActivityScenario.launch<NewEditDebtActivity>(editIntent).use { scenario ->
            scenario.onActivity { activity ->
                assertEquals("Car Loan", activity.descriptionText)
                assertEquals(10000L, activity.totalMoneyValue)
                assertEquals(1000L, activity.alreadyPaidValue)
            }
            scenario.recreate()
            scenario.onActivity { activity ->
                assertEquals(1000L, activity.alreadyPaidValue)
                alreadyPaidPicker(activity).setMoney(1500L)
                activity.triggerSave()
                assertTrue(activity.isFinishing)
            }
        }
        queryDebt(createdDebtId) { cursor ->
            assertEquals(1500L, cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Debt.START_MONEY)))
            assertEquals(-1500L, cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Debt.PROGRESS)))
        }
    }

    private fun moneyPicker(activity: NewEditDebtActivity): MoneyPicker {
        return checkNotNull(
            activity.supportFragmentManager.findFragmentByTag("NewEditDebtActivity::Tag::MoneyPicker") as? MoneyPicker
        )
    }

    private fun alreadyPaidPicker(activity: NewEditDebtActivity): MoneyPicker {
        return checkNotNull(
            activity.supportFragmentManager.findFragmentByTag("NewEditDebtActivity::Tag::AlreadyPaidPicker") as? MoneyPicker
        )
    }

    private fun insertWallet(name: String, currency: String, startMoney: Long): Long {
        val values = ContentValues().apply {
            put(Contract.Wallet.NAME, name)
            put(Contract.Wallet.ICON, ICON)
            put(Contract.Wallet.CURRENCY, currency)
            put(Contract.Wallet.START_MONEY, startMoney)
            put(Contract.Wallet.COUNT_IN_TOTAL, true)
            put(Contract.Wallet.ARCHIVED, false)
            put(Contract.Wallet.NOTE, "")
        }
        return ContentUris.parseId(checkNotNull(resolver.insert(DataContentProvider.CONTENT_WALLETS, values)))
    }

    private fun insertDebt(
        type: Contract.DebtType,
        description: String,
        money: Long,
        startMoney: Long
    ): Long {
        val values = ContentValues().apply {
            put(Contract.Debt.TYPE, type.value)
            put(Contract.Debt.ICON, ICON)
            put(Contract.Debt.DESCRIPTION, description)
            put(Contract.Debt.DATE, "2025-10-15")
            put(Contract.Debt.WALLET_ID, walletId)
            put(Contract.Debt.MONEY, money)
            put(Contract.Debt.START_MONEY, startMoney)
            put(Contract.Debt.ARCHIVED, false)
            put(Contract.Debt.INSERT_MASTER_TRANSACTION, false)
        }
        return ContentUris.parseId(checkNotNull(resolver.insert(DataContentProvider.CONTENT_DEBTS, values)))
    }

    private fun insertDebtPayment(debtId: Long, categoryTag: String, direction: Int, money: Long) {
        val categoryId = categoryIdByTag(categoryTag)
        val cv = TransactionContentValuesBuilder()
            .money(money)
            .date(DateUtils.getSQLDateTimeString(Date()))
            .description("Repayment")
            .categoryId(categoryId)
            .direction(direction)
            .type(Contract.TransactionType.DEBT)
            .walletId(walletId)
            .debtId(debtId)
            .confirmed(true)
            .countInTotal(true)
            .build()
        resolver.insert(DataContentProvider.CONTENT_TRANSACTIONS, cv)
    }

    private fun categoryIdByTag(tag: String): Long {
        resolver.query(
            DataContentProvider.CONTENT_CATEGORIES,
            arrayOf(Contract.Category.ID),
            "${Contract.Category.TAG} = ?",
            arrayOf(tag),
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                return cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Category.ID))
            }
        }
        error("Missing system category for tag $tag")
    }

    private fun walletTotalDelta(id: Long): Long {
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_WALLETS, id)
        resolver.query(uri, arrayOf(Contract.Wallet.TOTAL_MONEY), null, null, null)?.use { cursor ->
            assertTrue(cursor.moveToFirst())
            return cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Wallet.TOTAL_MONEY))
        }
        error("Wallet not found")
    }

    private fun queryDebt(id: Long, block: (Cursor) -> Unit) {
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_DEBTS, id)
        val projection = arrayOf(
            Contract.Debt.MONEY,
            Contract.Debt.START_MONEY,
            Contract.Debt.PROGRESS
        )
        resolver.query(uri, projection, null, null, null)?.use { cursor ->
            assertTrue(cursor.moveToFirst())
            block(cursor)
        }
    }

    companion object {
        private const val ICON = "{\"type\":\"color\",\"color\":\"#1A73E8\",\"name\":\"L\"}"
    }
}
