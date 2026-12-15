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

import android.content.ContentUris
import android.content.Intent
import android.database.ContentObserver
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.loader.app.LoaderManager
import androidx.loader.content.Loader
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.screen.ObservingAsyncLoader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveCenteredColumnBody
import com.oriondev.moneywallet.ui.screen.components.ExpressiveConfirmDialog
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEmptyState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveFloatingActionButton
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

@Immutable
private data class CategoryRuleRowUi(
    val id: Long,
    val pattern: String,
    val categoryName: String
)

/**
 * Category rules screen implemented exclusively in Jetpack Compose with Material Design 3 Expressive.
 */
class CategoryRuleListActivity : ThemedActivity() {

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)
    private var mRules by mutableStateOf<List<CategoryRuleRowUi>?>(null)
    private var mObserver: ContentObserver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mTheme = ThemeEngine.getTheme()

        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                LoaderManager.getInstance(this@CategoryRuleListActivity).restartLoader(LOADER_ID, null, mCallbacks)
            }
        }
        mObserver = observer
        contentResolver.registerContentObserver(DataContentProvider.CONTENT_CATEGORY_RULES, true, observer)
        LoaderManager.getInstance(this).initLoader(LOADER_ID, null, mCallbacks)

        setContent {
            var deleteCandidate by remember { mutableStateOf<CategoryRuleRowUi?>(null) }
            CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                CategoryRuleListScreen(
                    isDark = mTheme.isDark,
                    rules = mRules,
                    onSortClick = { startActivity(Intent(this, CategoryRuleSortActivity::class.java)) },
                    onAddRuleClick = {
                        startActivity(
                            Intent(this, NewEditCategoryRuleActivity::class.java).apply {
                                putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
                            }
                        )
                    },
                    onRuleClick = { id ->
                        startActivity(
                            Intent(this, NewEditCategoryRuleActivity::class.java).apply {
                                putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.EDIT_ITEM)
                                putExtra(NewEditItemActivity.ID, id)
                            }
                        )
                    },
                    onDeleteRequest = { deleteCandidate = it },
                    onNavigateBack = { finish() }
                )

                deleteCandidate?.let { rule ->
                    ExpressiveConfirmDialog(
                        title = stringResource(id = R.string.title_warning),
                        message = stringResource(id = R.string.message_delete_category_rule, rule.pattern),
                        confirmText = stringResource(id = android.R.string.ok),
                        isDestructive = true,
                        onConfirm = {
                            deleteCandidate = null
                            val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_CATEGORY_RULES, rule.id)
                            contentResolver.delete(uri, null, null)
                        },
                        onDismiss = { deleteCandidate = null }
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        mObserver?.let { contentResolver.unregisterContentObserver(it) }
        mObserver = null
        super.onDestroy()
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

    private val mCallbacks = object : LoaderManager.LoaderCallbacks<List<CategoryRuleRowUi>> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<List<CategoryRuleRowUi>> {
            return ObservingAsyncLoader(
                context = this@CategoryRuleListActivity,
                uris = listOf(DataContentProvider.CONTENT_CATEGORY_RULES)
            ) { loadRules() }
        }

        override fun onLoadFinished(loader: Loader<List<CategoryRuleRowUi>>, data: List<CategoryRuleRowUi>) {
            mRules = data
        }

        override fun onLoaderReset(loader: Loader<List<CategoryRuleRowUi>>) = Unit
    }

    private fun loadRules(): List<CategoryRuleRowUi> {
        val projection = arrayOf(
            Contract.CategoryRule.ID,
            Contract.CategoryRule.PATTERN,
            Contract.CategoryRule.CATEGORY_NAME
        )
        val sortBy = "${Contract.CategoryRule.INDEX} ASC, ${Contract.CategoryRule.ID} ASC"
        val items = ArrayList<CategoryRuleRowUi>()
        contentResolver.query(
            DataContentProvider.CONTENT_CATEGORY_RULES,
            projection,
            null,
            null,
            sortBy
        )?.use { cursor ->
            val idxId = cursor.getColumnIndexOrThrow(Contract.CategoryRule.ID)
            val idxPattern = cursor.getColumnIndexOrThrow(Contract.CategoryRule.PATTERN)
            val idxCategory = cursor.getColumnIndexOrThrow(Contract.CategoryRule.CATEGORY_NAME)
            while (cursor.moveToNext()) {
                items.add(
                    CategoryRuleRowUi(
                        id = cursor.getLong(idxId),
                        pattern = cursor.getString(idxPattern).orEmpty(),
                        categoryName = cursor.getString(idxCategory).orEmpty()
                    )
                )
            }
        }
        return items
    }

    companion object {
        private const val LOADER_ID = 8292
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CategoryRuleListScreen(
    isDark: Boolean,
    rules: List<CategoryRuleRowUi>?,
    onSortClick: () -> Unit,
    onAddRuleClick: () -> Unit,
    onRuleClick: (Long) -> Unit,
    onDeleteRequest: (CategoryRuleRowUi) -> Unit,
    onNavigateBack: () -> Unit
) {
    val itemColor = segmentedListItemColor(MaterialTheme.colorScheme, isDark)
    ExpressiveScaffold(
        title = stringResource(id = R.string.title_activity_category_rule_list),
        isDark = isDark,
        onNavigateBack = onNavigateBack,
        actions = {
            IconButton(onClick = onSortClick, shapes = IconButtonDefaults.shapes()) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_sort_black_24dp),
                    contentDescription = stringResource(id = R.string.menu_action_sort_items)
                )
            }
        },
        floatingActionButton = {
            ExpressiveFloatingActionButton(
                onClick = onAddRuleClick,
                contentDescription = stringResource(id = R.string.title_activity_category_rule_list)
            )
        }
    ) { innerPadding ->
        ExpressiveCenteredColumnBody(innerPadding = innerPadding) { bodyPadding ->
            when {
                rules == null -> ExpressiveLoadingState()
                rules.isEmpty() -> ExpressiveEmptyState(
                    message = stringResource(id = R.string.message_no_category_rule_found),
                    iconRes = R.drawable.ic_table_large_24dp
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = 96.dp + bodyPadding.calculateBottomPadding()
                    ),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    itemsIndexed(rules, key = { _, rule -> rule.id }) { index, rule ->
                        ExpressiveListRowCard(
                            title = rule.pattern,
                            subtitle = rule.categoryName,
                            shape = expressiveSegmentedShape(index, rules.size),
                            containerColor = itemColor,
                            leadingContent = {
                                ExpressiveShapeBadge(index = index, iconRes = R.drawable.ic_table_large_24dp)
                            },
                            trailingContent = {
                                IconButton(
                                    onClick = { onDeleteRequest(rule) },
                                    shapes = IconButtonDefaults.shapes()
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_delete_black_24dp),
                                        contentDescription = stringResource(id = R.string.menu_action_delete_item),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            onClick = { onRuleClick(rule.id) }
                        )
                    }
                }
            }
        }
    }
}
