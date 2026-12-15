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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Icon
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.screen.CategoryAvatar
import com.oriondev.moneywallet.ui.screen.components.ExpressiveCenteredColumnBody
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEmptyState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveListRowCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveLoadingState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.IconLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Immutable
private data class SortableCategoryUi(
    val id: Long,
    val name: String,
    val icon: Icon?
)

/**
 * Category sort screen implemented exclusively in Jetpack Compose with Material Design 3 Expressive.
 */
class CategorySortActivity : ThemedActivity() {

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)
    private var mCategoryType: Contract.CategoryType = Contract.CategoryType.INCOME

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mTheme = ThemeEngine.getTheme()
        @Suppress("DEPRECATION")
        val type = intent?.getSerializableExtra(TYPE) as? Contract.CategoryType
        if (type != null) {
            mCategoryType = type
        }

        setContent {
            val sortableItems = remember { mutableStateListOf<SortableCategoryUi>() }
            var loaded by remember { mutableStateOf(false) }
            var saving by remember { mutableStateOf(false) }
            val scope = rememberCoroutineScope()

            LaunchedEffect(mCategoryType) {
                val items = withContext(Dispatchers.IO) { loadCategories(mCategoryType) }
                sortableItems.clear()
                sortableItems.addAll(items)
                loaded = true
            }

            CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                val itemColor = segmentedListItemColor(MaterialTheme.colorScheme, mTheme.isDark)
                ExpressiveScaffold(
                    title = stringResource(id = R.string.title_activity_category_sort),
                    isDark = mTheme.isDark,
                    onNavigateBack = { finish() },
                    actions = {
                        TextButton(
                            onClick = {
                                if (!saving) {
                                    saving = true
                                    val snapshot = sortableItems.toList()
                                    scope.launch {
                                        withContext(Dispatchers.IO) { saveChanges(snapshot) }
                                        setResult(Activity.RESULT_OK)
                                        finish()
                                    }
                                }
                            },
                            enabled = loaded && !saving
                        ) {
                            Text(text = stringResource(id = android.R.string.ok))
                        }
                    }
                ) { innerPadding ->
                    ExpressiveCenteredColumnBody(innerPadding = innerPadding) { bodyPadding ->
                        when {
                            !loaded -> ExpressiveLoadingState()
                            sortableItems.isEmpty() -> ExpressiveEmptyState(
                                message = stringResource(id = R.string.message_no_category_found),
                                iconRes = R.drawable.ic_label_outline_black_24dp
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
                                itemsIndexed(sortableItems, key = { _, cat -> cat.id }) { index, category ->
                                    ExpressiveListRowCard(
                                        title = category.name,
                                        shape = expressiveSegmentedShape(index, sortableItems.size),
                                        containerColor = itemColor,
                                        leadingContent = {
                                            CategoryAvatar(
                                                icon = category.icon,
                                                size = 40.dp,
                                                containerSurface = itemColor,
                                                isDarkSurface = mTheme.isDark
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

    override fun onThemeChanged(theme: ITheme) {
        mTheme = theme
        mThemeVersion += 1
        super.onThemeChanged(theme)
    }

    override fun getColorBehindStatusBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }

    override fun getColorBehindNavigationBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }

    private fun loadCategories(categoryType: Contract.CategoryType): List<SortableCategoryUi> {
        val projection = arrayOf(
            Contract.Category.ID,
            Contract.Category.ICON,
            Contract.Category.NAME
        )
        val selection = "${Contract.Category.TYPE} = ? AND ${Contract.Category.PARENT} IS NULL"
        val selectionArgs = arrayOf(categoryType.value.toString())
        val sortOrder = "${Contract.Category.GROUP_INDEX} ASC, ${Contract.Category.GROUP_NAME} ASC, " +
            "${Contract.Category.GROUP_ID} ASC, ${Contract.Category.PARENT} IS NULL DESC, ${Contract.Category.NAME} ASC"
        val list = ArrayList<SortableCategoryUi>()
        contentResolver.query(
            DataContentProvider.CONTENT_CATEGORIES,
            projection,
            selection,
            selectionArgs,
            sortOrder
        )?.use { cursor ->
            val idxId = cursor.getColumnIndexOrThrow(Contract.Category.ID)
            val idxIcon = cursor.getColumnIndexOrThrow(Contract.Category.ICON)
            val idxName = cursor.getColumnIndexOrThrow(Contract.Category.NAME)
            while (cursor.moveToNext()) {
                list.add(
                    SortableCategoryUi(
                        id = cursor.getLong(idxId),
                        name = cursor.getString(idxName).orEmpty(),
                        icon = IconLoader.parse(cursor.getString(idxIcon))
                    )
                )
            }
        }
        return list
    }

    private fun saveChanges(items: List<SortableCategoryUi>) {
        val baseUri = DataContentProvider.CONTENT_CATEGORIES
        items.forEachIndexed { index, item ->
            val uri = ContentUris.withAppendedId(baseUri, item.id)
            val values = ContentValues().apply {
                put(Contract.Category.INDEX, index + 1)
            }
            contentResolver.update(uri, values, null, null)
        }
    }

    companion object {
        const val TYPE = "CategorySortActivity::Arguments::CategoryType"
    }
}
