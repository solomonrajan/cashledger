/*
 * Copyright (c) 2018.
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

import android.app.Activity
import android.content.ContentUris
import android.content.ContentValues
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.screen.components.ExpressiveCenteredColumnBody
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEmptyState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveListRowCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveLoadingState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveShapeBadge
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Immutable
private data class SortableRuleUi(
    val id: Long,
    val pattern: String,
    val categoryName: String
)

/**
 * Category rule sort screen implemented exclusively in Jetpack Compose with Material Design 3 Expressive.
 */
class CategoryRuleSortActivity : ThemedActivity() {

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mTheme = ThemeEngine.getTheme()
        setContent {
            val sortableItems = remember { mutableStateListOf<SortableRuleUi>() }
            var loaded by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                val items = withContext(Dispatchers.IO) { loadRules() }
                sortableItems.clear()
                sortableItems.addAll(items)
                loaded = true
            }

            CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                val itemColor = segmentedListItemColor(MaterialTheme.colorScheme, mTheme.isDark)
                ExpressiveScaffold(
                    title = stringResource(id = R.string.title_activity_category_rule_sort),
                    isDark = mTheme.isDark,
                    onNavigateBack = { finish() },
                    actions = {
                        TextButton(onClick = { saveChanges(sortableItems) }) {
                            Text(text = stringResource(id = android.R.string.ok))
                        }
                    }
                ) { innerPadding ->
                    ExpressiveCenteredColumnBody(innerPadding = innerPadding) { bodyPadding ->
                        when {
                            !loaded -> ExpressiveLoadingState()
                            sortableItems.isEmpty() -> ExpressiveEmptyState(
                                message = stringResource(id = R.string.message_no_category_rule_found_sort),
                                iconRes = R.drawable.ic_table_large_24dp
                            )
                            else -> LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 12.dp,
                                    bottom = 24.dp + bodyPadding.calculateBottomPadding()
                                ),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                itemsIndexed(sortableItems, key = { _, rule -> rule.id }) { index, rule ->
                                    ExpressiveListRowCard(
                                        title = rule.pattern,
                                        subtitle = rule.categoryName,
                                        shape = expressiveSegmentedShape(index, sortableItems.size),
                                        containerColor = itemColor,
                                        leadingContent = {
                                            ExpressiveShapeBadge(
                                                index = index,
                                                iconRes = R.drawable.ic_table_large_24dp
                                            )
                                        },
                                        trailingContent = {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(
                                                    onClick = {
                                                        if (index > 0) {
                                                            val item = sortableItems.removeAt(index)
                                                            sortableItems.add(index - 1, item)
                                                        }
                                                    },
                                                    enabled = index > 0,
                                                    shapes = IconButtonDefaults.shapes()
                                                ) {
                                                    Icon(
                                                        painter = painterResource(id = R.drawable.ic_expand_more_black_24dp),
                                                        contentDescription = null,
                                                        modifier = Modifier.graphicsLayer { rotationZ = 180f }
                                                    )
                                                }
                                                IconButton(
                                                    onClick = {
                                                        if (index < sortableItems.lastIndex) {
                                                            val item = sortableItems.removeAt(index)
                                                            sortableItems.add(index + 1, item)
                                                        }
                                                    },
                                                    enabled = index < sortableItems.lastIndex,
                                                    shapes = IconButtonDefaults.shapes()
                                                ) {
                                                    Icon(
                                                        painter = painterResource(id = R.drawable.ic_expand_more_black_24dp),
                                                        contentDescription = null
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {},
                                        modifier = Modifier.animateItem()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onThemeSetup(theme: ITheme) {
        super.onThemeSetup(theme)
        mTheme = theme
        mThemeVersion++
    }

    override fun getColorBehindStatusBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }

    override fun getColorBehindNavigationBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }

    private fun loadRules(): List<SortableRuleUi> {
        val projection = arrayOf(
            Contract.CategoryRule.ID,
            Contract.CategoryRule.PATTERN,
            Contract.CategoryRule.CATEGORY_NAME
        )
        val sortOrder = "${Contract.CategoryRule.INDEX} ASC, ${Contract.CategoryRule.ID} ASC"
        val items = ArrayList<SortableRuleUi>()
        contentResolver.query(
            DataContentProvider.CONTENT_CATEGORY_RULES,
            projection,
            null,
            null,
            sortOrder
        )?.use { cursor ->
            val idxId = cursor.getColumnIndexOrThrow(Contract.CategoryRule.ID)
            val idxPattern = cursor.getColumnIndexOrThrow(Contract.CategoryRule.PATTERN)
            val idxCat = cursor.getColumnIndexOrThrow(Contract.CategoryRule.CATEGORY_NAME)
            while (cursor.moveToNext()) {
                items.add(
                    SortableRuleUi(
                        id = cursor.getLong(idxId),
                        pattern = cursor.getString(idxPattern).orEmpty(),
                        categoryName = cursor.getString(idxCat).orEmpty()
                    )
                )
            }
        }
        return items
    }

    private fun saveChanges(sorted: List<SortableRuleUi>) {
        val baseUri = DataContentProvider.CONTENT_CATEGORY_RULES
        sorted.forEachIndexed { index, rule ->
            val uri = ContentUris.withAppendedId(baseUri, rule.id)
            val values = ContentValues().apply { put(Contract.CategoryRule.INDEX, index + 1) }
            contentResolver.update(uri, values, null, null)
        }
        setResult(Activity.RESULT_OK)
        finish()
    }
}
