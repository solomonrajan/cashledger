/*
 * Copyright (c) 2026.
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

package com.oriondev.moneywallet.ui.fragment.secondary

import androidx.test.core.app.ActivityScenario
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.BackupListActivity
import com.oriondev.moneywallet.ui.screen.SelectionOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

/**
 * The first day of month setting writes its day numbers in the digits of the app's language,
 * while the values it stores stay ASCII, since they are read back with Integer.parseInt.
 */
@RunWith(RobolectricTestRunner::class)
class FirstDayOfMonthDigitsTest {

    companion object {
        private const val TAG_FRAGMENT = "FirstDayOfMonthDigitsTest::Fragment"

        private const val PERSIAN_ZERO = 0x06F0
        private const val PERSIAN_NINE = 0x06F9

        private fun onSetting(storedDay: Int, check: (UserInterfaceSettingFragment, List<SelectionOption>) -> Unit) {
            PreferenceManager.setCurrentFirstDayOfMonth(storedDay)
            ActivityScenario.launch(BackupListActivity::class.java).use { scenario ->
                scenario.onActivity { activity ->
                    val fragment = UserInterfaceSettingFragment()
                    activity.supportFragmentManager
                        .beginTransaction()
                        .add(android.R.id.content, fragment, TAG_FRAGMENT)
                        .commitNow()
                    check(fragment, fragment.buildFirstDayOfMonthOptions())
                }
            }
        }

        private fun assertDigitsIn(where: String, text: CharSequence, zero: Char, nine: Char) {
            assertTrue("$where is empty, so it carries no digits to check", text.isNotEmpty())
            for (at in 0 until text.length) {
                val character = text[at]
                assertTrue(
                    "$where reads $text, which carries the digit $character from outside the expected set",
                    character in zero..nine
                )
            }
        }

        private fun assertEntries(options: List<SelectionOption>, zero: Char, nine: Char) {
            assertEquals("the list does not offer the 28 days", 28, options.size)
            for (position in options.indices) {
                val option = options[position]
                assertEquals((position + 1).toString(), option.value)
                assertDigitsIn(
                    "the entry for day " + (position + 1),
                    option.label,
                    zero,
                    nine
                )
            }
        }
    }

    @Test
    @Config(qualifiers = "fa-rIR")
    fun theDaysAreListedAndSummarizedInPersianDigits() {
        assertEquals(
            "the qualifier did not reach the default locale, so nothing below is a check",
            "fa", Locale.getDefault().language
        )
        onSetting(12) { fragment, options ->
            assertEntries(options, PERSIAN_ZERO.toChar(), PERSIAN_NINE.toChar())
            assertEquals("۱۲", fragment.currentFirstDayOfMonthSummary)
            fragment.selectFirstDayOfMonth(15)
            assertEquals(15, PreferenceManager.getFirstDayOfMonth())
            assertEquals("۱۵", fragment.currentFirstDayOfMonthSummary)
        }
    }

    @Test
    @Config(qualifiers = "en")
    fun theDaysStayAsciiInEnglish() {
        onSetting(12) { fragment, options ->
            assertEntries(options, '0', '9')
            assertEquals("12", fragment.currentFirstDayOfMonthSummary)
            fragment.selectFirstDayOfMonth(15)
            assertEquals(15, PreferenceManager.getFirstDayOfMonth())
            assertEquals("15", fragment.currentFirstDayOfMonthSummary)
        }
    }
}
