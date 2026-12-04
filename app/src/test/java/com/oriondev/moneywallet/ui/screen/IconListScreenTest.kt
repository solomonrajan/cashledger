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

import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.oriondev.moneywallet.background.IconGroupLoader
import com.oriondev.moneywallet.model.ColorIcon
import com.oriondev.moneywallet.model.IconGroup
import com.oriondev.moneywallet.model.VectorIcon
import com.oriondev.moneywallet.ui.activity.IconListActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class IconListScreenTest {

    @Test
    fun formatIconDisplayNameFormatsVectorAndColorIcons() {
        assertEquals(
            "Shopping Cart",
            formatIconDisplayName(VectorIcon("ic_icon_shopping_cart", "#E91E63"))
        )
        assertEquals(
            "Usb Stick 1",
            formatIconDisplayName(VectorIcon("ic_icon_usb_stick_1", "#607D8B"))
        )
        assertEquals(
            "FD",
            formatIconDisplayName(ColorIcon("#4CAF50", "FD"))
        )
    }

    @Test
    fun buildIconCategoryGroupsGeneratesUniqueEntryIds() {
        val duplicateIcon = VectorIcon("ic_icon_home", "#795548")
        val groups = listOf(
            IconGroup("Home", listOf(duplicateIcon, duplicateIcon)),
            IconGroup("Others", listOf(duplicateIcon))
        )

        val built = buildIconCategoryGroups(groups)
        assertEquals(2, built.size)
        val allIds = built.flatMap { group -> group.icons.map { it.id } }
        assertEquals(3, allIds.size)
        assertEquals(3, allIds.toSet().size)
    }

    @Test
    fun filterIconGroupsFiltersByQueryAndCategory() {
        val groups = buildIconCategoryGroups(
            listOf(
                IconGroup(
                    "Food And Drinks",
                    listOf(
                        VectorIcon("ic_icon_fastfood", "#F44336"),
                        VectorIcon("ic_icon_local_cafe", "#F44336")
                    )
                ),
                IconGroup(
                    "Shopping",
                    listOf(
                        VectorIcon("ic_icon_shopping_cart", "#E91E63"),
                        VectorIcon("ic_icon_storefront", "#E91E63")
                    )
                )
            )
        )

        val all = filterIconGroups(groups, query = "", selectedCategory = null)
        assertEquals(2, all.size)

        val byDisplayName = filterIconGroups(groups, query = "Shopping Cart", selectedCategory = null)
        assertEquals(1, byDisplayName.size)
        assertEquals("Shopping", byDisplayName[0].name)
        assertEquals(1, byDisplayName[0].icons.size)
        assertEquals("Shopping Cart", byDisplayName[0].icons[0].displayName)

        val byRawName = filterIconGroups(groups, query = "local_cafe", selectedCategory = null)
        assertEquals(1, byRawName.size)
        assertEquals("Food And Drinks", byRawName[0].name)
        assertEquals("Local Cafe", byRawName[0].icons[0].displayName)

        val byCategoryOnly = filterIconGroups(groups, query = "", selectedCategory = "Food And Drinks")
        assertEquals(1, byCategoryOnly.size)
        assertEquals(2, byCategoryOnly[0].icons.size)

        val combinedMismatch = filterIconGroups(
            groups,
            query = "fastfood",
            selectedCategory = "Shopping"
        )
        assertTrue(combinedMismatch.isEmpty())
    }

    @Test
    fun iconListActivityHostsComposeScreenAndSurvivesRecreate() {
        ActivityScenario.launch(IconListActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertFalse(activity.isFinishing)
                val root = activity.window.decorView.findViewById<android.view.ViewGroup>(android.R.id.content)
                assertTrue(root.childCount > 0)
                assertTrue(hasComposeView(root))
            }
            scenario.recreate()
            scenario.onActivity { activity ->
                assertFalse(activity.isFinishing)
            }
        }
    }

    @Test
    fun iconCatalogHasNoDuplicatesAndAllDrawablesResolve() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val groups = IconGroupLoader(context).loadInBackground()
        assertEquals(17, groups.size)

        val seenResources = HashSet<String>()
        var totalIcons = 0
        for (group in groups) {
            assertTrue("Group ${group.groupName} should not be empty", group.groupIcons.isNotEmpty())
            for (icon in group.groupIcons) {
                val vector = icon as? VectorIcon
                assertTrue("Expected VectorIcon in catalog", vector != null)
                val resourceName = vector?.getResourceName() ?: ""
                assertTrue("Duplicate icon resource $resourceName in catalog", seenResources.add(resourceName))
                assertTrue(
                    "Missing drawable for $resourceName",
                    icon.getDrawable(context) != null
                )
                totalIcons++
            }
        }
        assertEquals(277, totalIcons)
    }

    @Test
    fun iconListActivityUsesAdjustResizeAndSingleKeyboardInset() {
        ActivityScenario.launch(IconListActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                @Suppress("DEPRECATION")
                val adjustMode = activity.window.attributes.softInputMode and WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST
                @Suppress("DEPRECATION")
                assertEquals(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE, adjustMode)

                val content = activity.findViewById<android.view.ViewGroup>(android.R.id.content)
                val fakeInsets = WindowInsetsCompat.Builder()
                    .setInsets(WindowInsetsCompat.Type.systemBars(), Insets.of(0, 48, 0, 48))
                    .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, 320))
                    .build()
                ViewCompat.dispatchApplyWindowInsets(content, fakeInsets)
                assertEquals(272, content.paddingBottom)
            }
        }
    }

    private fun hasComposeView(view: android.view.View): Boolean {
        if (view is ComposeView) {
            return true
        }
        if (view is android.view.ViewGroup) {
            for (i in 0 until view.childCount) {
                if (hasComposeView(view.getChildAt(i))) {
                    return true
                }
            }
        }
        return false
    }
}
