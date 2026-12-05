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

package com.oriondev.moneywallet.ui.fragment.multipanel

import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.os.Looper
import android.view.View
import androidx.compose.ui.platform.ComposeView
import androidx.core.view.WindowCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.database.TestDatabases
import com.oriondev.moneywallet.storage.database.TransferContentValuesBuilder
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.MainActivity
import com.oriondev.moneywallet.ui.activity.NewEditTransactionActivity
import com.oriondev.moneywallet.ui.activity.WalletListActivity
import com.oriondev.moneywallet.ui.fragment.singlepanel.InsightsHubFragment
import com.oriondev.moneywallet.ui.screen.TransactionComposeData
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.DateUtils
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.util.Date

@RunWith(RobolectricTestRunner::class)
class TransactionMultiPanelViewPagerFragmentTest {

    private lateinit var mContext: Context
    private lateinit var mResolver: ContentResolver
    private lateinit var mOriginalMode: ThemeEngine.Mode
    private var mWalletId: Long = 0L
    private var mSecondWalletId: Long = 0L

    @Before
    fun setUp() {
        mContext = ApplicationProvider.getApplicationContext()
        TestDatabases.useFreshDatabase(mContext)
        mResolver = mContext.contentResolver
        mOriginalMode = ThemeEngine.getTheme().mode
        PreferenceManager.setCollapsedPeriods(emptySet())
        mWalletId = insertWallet("Cash", 0)
        mSecondWalletId = insertWallet("Bank", 1)
        val catId = insertCategory("Groceries")
        insertTransaction(mWalletId, catId, "Bread", 1250L)
        insertTransfer(mWalletId, mSecondWalletId)
        PreferenceManager.setCurrentWallet(mContext, mWalletId, "Cash")
    }

    @After
    fun tearDown() {
        ThemeEngine.setMode(mOriginalMode)
        PreferenceManager.setCollapsedPeriods(emptySet())
    }

    @Test
    fun homeTransactionsScreenHostsComposeWithoutLegacyViewPagerOrToolbar() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.selectSection(MainActivity.ID_SECTION_TRANSACTIONS)
                activity.supportFragmentManager.executePendingTransactions()
                idleMainLooper()
                val fragment = activity.supportFragmentManager
                    .findFragmentById(R.id.fragment_container) as? TransactionMultiPanelViewPagerFragment
                assertNotNull(fragment)
                val root = fragment?.requireView()
                assertTrue(root is ComposeView)
                assertNull(root?.findViewById<View>(R.id.primary_toolbar))
                assertNull(root?.findViewById<View>(R.id.view_pager))
                assertFalse(fragment?.navigateBack() ?: true)
            }
        }
    }

    @Test
    @Config(qualifiers = "w840dp")
    fun expandedTwoPaneModeRendersCleanlyAndSurvivesRecreation() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.selectSection(MainActivity.ID_SECTION_TRANSACTIONS)
                activity.supportFragmentManager.executePendingTransactions()
                idleMainLooper()
                val fragment = activity.supportFragmentManager
                    .findFragmentById(R.id.fragment_container) as? TransactionMultiPanelViewPagerFragment
                assertNotNull(fragment)
                assertTrue(fragment?.view is ComposeView)
            }
            scenario.recreate()
            scenario.onActivity { activity ->
                idleMainLooper()
                val fragment = activity.supportFragmentManager
                    .findFragmentById(R.id.fragment_container) as? TransactionMultiPanelViewPagerFragment
                assertNotNull(fragment)
                assertTrue(fragment?.view is ComposeView)
            }
        }
    }

    @Test
    fun openDrawerOpensInsightsPageAndSystemBarColorsFollowM3Surface() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.selectSection(MainActivity.ID_SECTION_TRANSACTIONS)
                activity.supportFragmentManager.executePendingTransactions()
                idleMainLooper()
                activity.openDrawer()
                activity.supportFragmentManager.executePendingTransactions()
                idleMainLooper()
                assertTrue(
                    activity.supportFragmentManager.findFragmentById(R.id.fragment_container) is InsightsHubFragment
                )

                ThemeEngine.setMode(ThemeEngine.Mode.LIGHT)
                val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                assertTrue(controller.isAppearanceLightStatusBars)
                assertTrue(controller.isAppearanceLightNavigationBars)

                ThemeEngine.setMode(ThemeEngine.Mode.DARK)
                assertFalse(controller.isAppearanceLightStatusBars)
                assertFalse(controller.isAppearanceLightNavigationBars)
            }
        }
    }

    @Test
    fun loadWalletLedgerExcludesArchivedWalletsFromListAndComputesTotalRespectingCountInTotal() {
        insertWallet("Archived", 2, startMoney = 50000L, countInTotal = true, archived = true)
        insertWallet("Side", 3, startMoney = 70000L, countInTotal = false, archived = false)

        val ledger = TransactionComposeData.loadWalletLedger(mResolver)
        assertEquals(listOf("Cash", "Bank", "Side"), ledger.wallets.map { it.name })
        // From setUp(): Cash (0) - 1250 bread - 500 transfer = -1750; Bank (0) + 500 transfer = +500;
        // plus Archived (+50000, countInTotal = true); Side excluded (countInTotal = false) -> 48750L EUR
        val total = ledger.totalMoney
        assertNotNull(total)
        assertEquals(1, total?.numberOfCurrencies)
        assertEquals(48750L, total?.getMoney("EUR"))
    }

    @Test
    fun loadWalletLedgerReturnsNullTotalWhenNoWalletsCountInTotal() {
        val values = ContentValues().apply {
            put(Contract.Wallet.COUNT_IN_TOTAL, false)
        }
        for (id in longArrayOf(mWalletId, mSecondWalletId)) {
            mResolver.update(ContentUris.withAppendedId(DataContentProvider.CONTENT_WALLETS, id), values, null, null)
        }

        val ledger = TransactionComposeData.loadWalletLedger(mResolver)
        assertEquals(listOf("Cash", "Bank"), ledger.wallets.map { it.name })
        assertNull(ledger.totalMoney)
    }

    @Test
    fun manageWalletsActionFromHomeLaunchesWalletListActivity() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.selectSection(MainActivity.ID_SECTION_TRANSACTIONS)
                activity.supportFragmentManager.executePendingTransactions()
                idleMainLooper()
                val fragment = activity.supportFragmentManager
                    .findFragmentById(R.id.fragment_container) as? TransactionMultiPanelViewPagerFragment
                assertNotNull(fragment)
                fragment?.openManageWallets()
                val startedIntent = shadowOf(activity).nextStartedActivity
                assertNotNull(startedIntent)
                assertEquals(WalletListActivity::class.java.name, startedIntent.component?.className)
            }
        }
    }

    private fun idleMainLooper() {
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun insertWallet(
        name: String,
        index: Int,
        startMoney: Long = 0L,
        countInTotal: Boolean = true,
        archived: Boolean = false
    ): Long {
        val values = ContentValues().apply {
            put(Contract.Wallet.NAME, name)
            put(Contract.Wallet.ICON, ICON)
            put(Contract.Wallet.CURRENCY, "EUR")
            put(Contract.Wallet.START_MONEY, startMoney)
            put(Contract.Wallet.COUNT_IN_TOTAL, countInTotal)
            put(Contract.Wallet.ARCHIVED, archived)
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

    private fun insertTransaction(walletId: Long, categoryId: Long, description: String, money: Long): Long {
        val values = ContentValues().apply {
            put(Contract.Transaction.MONEY, money)
            put(Contract.Transaction.DATE, DateUtils.getSQLDateTimeString(Date()))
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

    private fun insertTransfer(fromWalletId: Long, toWalletId: Long) {
        val values = TransferContentValuesBuilder()
            .description("Move")
            .date(DateUtils.getSQLDateTimeString(Date()))
            .fromWalletId(fromWalletId)
            .toWalletId(toWalletId)
            .taxWalletId(fromWalletId)
            .fromMoney(500L)
            .toMoney(500L)
            .taxMoney(0L)
            .note("")
            .confirmed(true)
            .countInTotal(true)
            .build()
        mResolver.insert(DataContentProvider.CONTENT_TRANSFERS, values)
    }

    companion object {
        private const val ICON = "{\"type\":\"color\",\"color\":\"#000000\",\"name\":\"T\"}"
    }
}
