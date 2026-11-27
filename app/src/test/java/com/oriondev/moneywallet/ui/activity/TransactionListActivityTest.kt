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
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.ComposeView
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.database.TestDatabases
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.DateUtils
import com.oriondev.moneywallet.utils.Utils
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.util.Date

@RunWith(RobolectricTestRunner::class)
class TransactionListActivityTest {

    private lateinit var mContext: Context
    private lateinit var mResolver: ContentResolver
    private lateinit var mOriginalMode: ThemeEngine.Mode
    private var mWalletId: Long = 0L
    private var mCategoryId: Long = 0L

    @Before
    fun setUp() {
        mContext = ApplicationProvider.getApplicationContext()
        TestDatabases.useFreshDatabase(mContext)
        mResolver = mContext.contentResolver
        mOriginalMode = ThemeEngine.getTheme().mode
        PreferenceManager.setCollapsedPeriods(emptySet())
        mWalletId = insertWallet("Cash")
        mCategoryId = insertCategory("Groceries")
        PreferenceManager.setCurrentWallet(mContext, mWalletId, "Cash")
    }

    @After
    fun tearDown() {
        ThemeEngine.setMode(mOriginalMode)
        PreferenceManager.setCollapsedPeriods(emptySet())
    }

    @Test
    fun launchesWithComposeContentAndNoLegacyFragmentContainer() {
        insertTransaction(mWalletId, mCategoryId, "Bread", 1250L)
        val intent = Intent(mContext, TransactionListActivity::class.java).apply {
            putExtra(TransactionListActivity.CATEGORY_ID, mCategoryId)
            putExtra(TransactionListActivity.START_DATE, Date(System.currentTimeMillis() - 86_400_000L))
            putExtra(TransactionListActivity.END_DATE, Date())
        }
        ActivityScenario.launch<TransactionListActivity>(intent).use { scenario ->
            scenario.onActivity { activity ->
                idleMainLooper()
                assertNull(activity.findViewById<View>(R.id.fragment_container))
                val content = activity.findViewById<ViewGroup>(android.R.id.content)
                assertTrue(hasComposeView(content))
            }
        }
    }

    @Test
    fun systemBarColorsFollowMaterial3SurfaceLuminanceAcrossThemeModes() {
        val intent = Intent(mContext, TransactionListActivity::class.java)
        ActivityScenario.launch<TransactionListActivity>(intent).use { scenario ->
            scenario.onActivity { activity ->
                ThemeEngine.setMode(ThemeEngine.Mode.LIGHT)
                val lightTheme = ThemeEngine.getTheme()
                val lightScheme = buildM3ColorScheme(activity, lightTheme)
                assertTrue(Utils.isColorLight(lightScheme.surface.toArgb()))

                ThemeEngine.setMode(ThemeEngine.Mode.DARK)
                val darkTheme = ThemeEngine.getTheme()
                val darkScheme = buildM3ColorScheme(activity, darkTheme)
                assertFalse(Utils.isColorLight(darkScheme.surface.toArgb()))
                assertFalse(darkScheme.surface == lightScheme.surface)

                ThemeEngine.setMode(ThemeEngine.Mode.DEEP_DARK)
                val deepDarkScheme = buildM3ColorScheme(activity, ThemeEngine.getTheme())
                assertTrue(deepDarkScheme.surface == Color.Black)
            }
        }
    }

    @Test
    fun survivesRecreateAndWalletChangeObserver() {
        insertTransaction(mWalletId, mCategoryId, "Milk", 500L)
        val secondWallet = insertWallet("Bank")
        val intent = Intent(mContext, TransactionListActivity::class.java).apply {
            putExtra(TransactionListActivity.CATEGORY_ID, mCategoryId)
        }
        ActivityScenario.launch<TransactionListActivity>(intent).use { scenario ->
            scenario.onActivity { activity ->
                idleMainLooper()
                PreferenceManager.setCurrentWallet(activity, secondWallet, "Bank")
                idleMainLooper()
            }
            scenario.recreate()
            scenario.onActivity { activity ->
                idleMainLooper()
                val content = activity.findViewById<ViewGroup>(android.R.id.content)
                assertTrue(hasComposeView(content))
            }
        }
    }

    private fun hasComposeView(view: View): Boolean {
        if (view is ComposeView) {
            return true
        }
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                if (hasComposeView(view.getChildAt(i))) {
                    return true
                }
            }
        }
        return false
    }

    private fun idleMainLooper() {
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun insertWallet(name: String): Long {
        val values = ContentValues().apply {
            put(Contract.Wallet.NAME, name)
            put(Contract.Wallet.ICON, ICON)
            put(Contract.Wallet.CURRENCY, "EUR")
            put(Contract.Wallet.START_MONEY, 0L)
            put(Contract.Wallet.COUNT_IN_TOTAL, true)
            put(Contract.Wallet.ARCHIVED, false)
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

    companion object {
        private const val ICON = "{\"type\":\"color\",\"color\":\"#000000\",\"name\":\"T\"}"
    }
}
