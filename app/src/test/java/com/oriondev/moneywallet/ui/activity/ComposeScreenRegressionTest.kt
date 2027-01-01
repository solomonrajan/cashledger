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

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.background.ChangeLogLoader
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.database.TestDatabases
import com.oriondev.moneywallet.ui.screen.components.groupChangeLogsByVersion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/**
 * Regression tests for Compose host activities (About, Manage Wallets, Calendar, Search),
 * auto-opening calculator on new transfers, and Compose Category editor/picker screens.
 */
@RunWith(RobolectricTestRunner::class)
class ComposeScreenRegressionTest {

    private lateinit var appContext: Context

    @Before
    fun setUp() {
        appContext = ApplicationProvider.getApplicationContext()
        TestDatabases.useFreshDatabase(appContext)
    }

    @Test
    fun aboutActivityLaunchesAndRecreatesWithoutCrashing() {
        ActivityScenario.launch(AboutActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertNotNull(activity.window.decorView)
            }
            scenario.recreate()
            scenario.onActivity { activity ->
                assertNotNull(activity.window.decorView)
            }
        }
    }

    @Test
    fun walletListActivityLaunchesAndRecreatesWithoutCrashing() {
        ActivityScenario.launch(WalletListActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertNotNull(activity.findViewById(R.id.fragment_container))
            }
            scenario.recreate()
            scenario.onActivity { activity ->
                assertNotNull(activity.findViewById(R.id.fragment_container))
            }
        }
    }

    @Test
    fun calendarActivityLaunchesAndRecreatesWithoutCrashing() {
        ActivityScenario.launch(CalendarActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertNotNull(activity.findViewById(R.id.fragment_container))
            }
            scenario.recreate()
            scenario.onActivity { activity ->
                assertNotNull(activity.findViewById(R.id.fragment_container))
            }
        }
    }

    @Test
    fun searchActivityLaunchesAndRecreatesWithoutCrashing() {
        ActivityScenario.launch(SearchActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertNotNull(activity.findViewById(R.id.fragment_container))
            }
            scenario.recreate()
            scenario.onActivity { activity ->
                assertNotNull(activity.findViewById(R.id.fragment_container))
            }
        }
    }

    @Test
    fun newTransferAutoOpensCalculatorWhenExtraSet() {
        val intent = Intent(appContext, NewEditTransferActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
            putExtra(NewEditTransferActivity.AUTO_OPEN_CALCULATOR, true)
        }
        ActivityScenario.launch<NewEditTransferActivity>(intent).use { scenario ->
            scenario.onActivity { activity ->
                val started = shadowOf(activity).nextStartedActivity
                assertNotNull("Expected CalculatorActivity to open automatically", started)
                assertEquals(CalculatorActivity::class.java.name, started.component?.className)
            }
        }
    }

    @Test
    fun newTransferDoesNotAutoOpenCalculatorWithoutExtra() {
        val intent = Intent(appContext, NewEditTransferActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
        }
        ActivityScenario.launch<NewEditTransferActivity>(intent).use { scenario ->
            scenario.onActivity { activity ->
                assertNull(shadowOf(activity).nextStartedActivity)
            }
        }
    }

    @Test
    fun newEditCategoryActivitySavesNewExpenseCategory() {
        val intent = Intent(appContext, NewEditCategoryActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
            putExtra(NewEditCategoryActivity.TYPE, Contract.CategoryType.EXPENSE)
        }
        ActivityScenario.launch<NewEditCategoryActivity>(intent).use { scenario ->
            scenario.onActivity { activity ->
                assertEquals(Contract.CategoryType.EXPENSE, activity.categoryTypeValue)
                // Verify validation blocks blank names before saving
                activity.triggerSave()
                assertTrue(!activity.isFinishing)
            }
        }

        // Insert directly and verify edit mode loads and preserves fields in Compose state
        val insertedUri = appContext.contentResolver.insert(
            DataContentProvider.CONTENT_CATEGORIES,
            ContentValues().apply {
                put(Contract.Category.NAME, "Subscriptions")
                put(Contract.Category.ICON, "android_color_icon|#1A73E8|S")
                put(Contract.Category.TYPE, Contract.CategoryType.EXPENSE.value)
                put(Contract.Category.SHOW_REPORT, true)
            }
        )
        val id = android.content.ContentUris.parseId(checkNotNull(insertedUri))
        val editIntent = Intent(appContext, NewEditCategoryActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.EDIT_ITEM)
            putExtra(NewEditItemActivity.ID, id)
        }
        ActivityScenario.launch<NewEditCategoryActivity>(editIntent).use { scenario ->
            scenario.onActivity { activity ->
                assertEquals("Subscriptions", activity.nameFieldText)
                assertEquals(Contract.CategoryType.EXPENSE, activity.categoryTypeValue)
                assertTrue(activity.isShowReportChecked)
                activity.triggerSave()
                assertTrue(activity.isFinishing)
            }
        }
    }

    @Test
    fun tutorialActivityLaunchesAndRecreatesWithoutCrashing() {
        ActivityScenario.launch(TutorialActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertNotNull(activity.window.decorView)
            }
            scenario.recreate()
            scenario.onActivity { activity ->
                assertNotNull(activity.window.decorView)
            }
        }
    }

    @Test
    fun changeLogLoaderIncludesLatestAndGroupsIntoSegmentedSections() {
        val entries = ChangeLogLoader(appContext).loadInBackground()
        val sections = groupChangeLogsByVersion(entries)
        assertTrue("Expected at least one changelog version section", sections.isNotEmpty())
        val latest = sections.first()
        assertEquals("3.1.0-alpha", latest.versionName)
        assertTrue("Expected latest version to contain changelog entries", latest.changes.isNotEmpty())
        assertTrue("Expected version 3.0.1 section to remain present", sections.any { it.versionName == "3.0.1" })
    }
}
