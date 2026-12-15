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
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.loader.app.LoaderManager
import androidx.loader.content.Loader
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Category
import com.oriondev.moneywallet.model.Icon as MoneyWalletIcon
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.screen.CategoryAvatar
import com.oriondev.moneywallet.ui.screen.ObservingAsyncLoader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveCenteredColumnBody
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEmptyState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveFloatingActionButton
import com.oriondev.moneywallet.ui.screen.components.ExpressiveListRowCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveLoadingState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSearchPill
import com.oriondev.moneywallet.ui.screen.components.ExpressiveTabBar
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.IconLoader
import java.util.Locale

@Immutable
private data class PickerCategoryRow(
    val id: Long,
    val name: String,
    val icon: MoneyWalletIcon?,
    val parentId: Long?,
    val parentName: String?,
    val type: Contract.CategoryType,
    val hasChildren: Boolean
)

/**
 * Pure Jetpack Compose Material Design 3 Expressive category picker screen.
 */
class CategoryPickerActivity : ThemedActivity() {

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    private var mShowSubCategories: Boolean = true
    private var mShowSystemCategories: Boolean = false
    private var mOnlyType: Contract.CategoryType? = null

    private var mQuery by mutableStateOf("")
    private var mSelectedTab by mutableIntStateOf(0)
    private var mAllCategories by mutableStateOf<List<PickerCategoryRow>>(emptyList())
    private var mIsLoading by mutableStateOf(true)
    private var mCollapsedIds by mutableStateOf<Set<Long>>(emptySet())

    private var mTabs: List<Pair<Contract.CategoryType, Int>> = emptyList()

    internal val visibleTabTitles: List<String>
        get() = mTabs.map { getString(it.second) }

    internal fun visibleCategoryNames(): List<String> {
        val activeType = mTabs.getOrNull(mSelectedTab)?.first ?: return emptyList()
        return filterCategoriesForDisplay(activeType).map { it.name }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mTheme = ThemeEngine.getTheme()
        mShowSubCategories = intent?.getBooleanExtra(SHOW_SUB_CATEGORIES, true) ?: true
        mShowSystemCategories = intent?.getBooleanExtra(SHOW_SYSTEM_CATEGORIES, false) ?: false
        mOnlyType = readOnlyType()
        mTabs = buildTabSpecs(mShowSystemCategories, mOnlyType)
        mCollapsedIds = readCollapsedIds()

        if (savedInstanceState != null) {
            mQuery = savedInstanceState.getString(SS_QUERY, "")
            val defaultTab = if (mOnlyType == null && mTabs.size > 1) 1 else 0
            mSelectedTab = savedInstanceState.getInt(SS_TAB, defaultTab).coerceIn(0, (mTabs.size - 1).coerceAtLeast(0))
        } else {
            mSelectedTab = if (mOnlyType == null && mTabs.size > 1) 1 else 0
        }

        LoaderManager.getInstance(this).initLoader(LOADER_CATEGORIES, null, categoryCallbacks)

        setContent {
            CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                val tabTitles = mTabs.map { stringResource(id = it.second) }
                CategoryPickerScreen(
                    tabs = mTabs,
                    tabTitles = tabTitles,
                    selectedTab = mSelectedTab,
                    query = mQuery,
                    isLoading = mIsLoading,
                    isDark = mTheme.isDark,
                    collapsedIds = mCollapsedIds,
                    rowsForType = { type -> filterCategoriesForDisplay(type) },
                    onNavigateBack = { finish() },
                    onQueryChange = { mQuery = it },
                    onSelectTab = { index -> mSelectedTab = index },
                    onCategoryClick = { id -> onCategorySelected(id) },
                    onToggleCollapse = { id -> toggleCollapse(id) },
                    onAddCategoryClick = { launchNewCategory() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        mCollapsedIds = readCollapsedIds()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(SS_QUERY, mQuery)
        outState.putInt(SS_TAB, mSelectedTab)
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

    private fun readOnlyType(): Contract.CategoryType? {
        val callerIntent = intent ?: return null
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            callerIntent.getSerializableExtra(ONLY_TYPE, Contract.CategoryType::class.java)
        } else {
            @Suppress("DEPRECATION")
            callerIntent.getSerializableExtra(ONLY_TYPE) as? Contract.CategoryType
        }
    }

    private fun readCollapsedIds(): Set<Long> {
        return PreferenceManager.getCollapsedCategories().mapNotNull { it.toLongOrNull() }.toSet()
    }

    private fun toggleCollapse(parentId: Long) {
        val updated = mCollapsedIds.toMutableSet()
        if (!updated.add(parentId)) {
            updated.remove(parentId)
        }
        mCollapsedIds = updated
        PreferenceManager.setCollapsedCategories(updated.map { it.toString() }.toSet())
    }

    private fun filterCategoriesForDisplay(type: Contract.CategoryType): List<PickerCategoryRow> {
        val typed = mAllCategories.filter {
            it.type == type && (mShowSubCategories || it.parentId == null)
        }
        return filterCategoryHierarchy(
            rows = typed,
            query = mQuery,
            collapsedIds = mCollapsedIds,
            idOf = { it.id },
            parentIdOf = { it.parentId },
            nameOf = { it.name }
        )
    }

    private fun launchNewCategory() {
        val activeType = mTabs.getOrNull(mSelectedTab)?.first ?: Contract.CategoryType.EXPENSE
        val targetType = if (activeType == Contract.CategoryType.EXPENSE) {
            Contract.CategoryType.EXPENSE
        } else {
            Contract.CategoryType.INCOME
        }
        val createIntent = Intent(this, NewEditCategoryActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
            putExtra(NewEditCategoryActivity.TYPE, targetType)
        }
        startActivity(createIntent)
    }

    private fun onCategorySelected(id: Long) {
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_CATEGORIES, id)
        val projection = arrayOf(
            Contract.Category.ID,
            Contract.Category.NAME,
            Contract.Category.ICON,
            Contract.Category.TYPE,
            Contract.Category.TAG
        )
        var category: Category? = null
        contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                category = Category(
                    cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Category.ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(Contract.Category.NAME)),
                    IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Category.ICON))),
                    Contract.CategoryType.fromValue(cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Category.TYPE)))
                        ?: Contract.CategoryType.EXPENSE,
                    cursor.getString(cursor.getColumnIndexOrThrow(Contract.Category.TAG))
                )
            }
        }
        val result = Intent().apply {
            putExtra(RESULT_CATEGORY, category)
        }
        setResult(Activity.RESULT_OK, result)
        finish()
    }

    private val categoryCallbacks = object : LoaderManager.LoaderCallbacks<List<PickerCategoryRow>> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<List<PickerCategoryRow>> {
            return ObservingAsyncLoader(
                context = this@CategoryPickerActivity,
                uris = listOf(DataContentProvider.CONTENT_CATEGORIES)
            ) { loadCategories(this@CategoryPickerActivity) }
        }

        override fun onLoadFinished(loader: Loader<List<PickerCategoryRow>>, data: List<PickerCategoryRow>?) {
            mAllCategories = data ?: emptyList()
            mIsLoading = false
        }

        override fun onLoaderReset(loader: Loader<List<PickerCategoryRow>>) = Unit
    }

    private fun loadCategories(context: Context): List<PickerCategoryRow> {
        val projection = arrayOf(
            Contract.Category.ID,
            Contract.Category.ICON,
            Contract.Category.NAME,
            Contract.Category.PARENT,
            Contract.Category.PARENT_NAME,
            Contract.Category.TYPE
        )
        val sortOrder = "${Contract.Category.GROUP_INDEX} ASC, ${Contract.Category.GROUP_NAME} ASC, " +
            "${Contract.Category.GROUP_ID} ASC, ${Contract.Category.PARENT} IS NULL DESC, ${Contract.Category.NAME} ASC"
        val rawRows = ArrayList<PickerCategoryRow>()
        val parentIdsWithChildren = HashSet<Long>()
        context.contentResolver.query(
            DataContentProvider.CONTENT_CATEGORIES,
            projection,
            null,
            null,
            sortOrder
        )?.use { cursor ->
            val idxId = cursor.getColumnIndexOrThrow(Contract.Category.ID)
            val idxIcon = cursor.getColumnIndexOrThrow(Contract.Category.ICON)
            val idxName = cursor.getColumnIndexOrThrow(Contract.Category.NAME)
            val idxParent = cursor.getColumnIndexOrThrow(Contract.Category.PARENT)
            val idxParentName = cursor.getColumnIndexOrThrow(Contract.Category.PARENT_NAME)
            val idxType = cursor.getColumnIndexOrThrow(Contract.Category.TYPE)
            while (cursor.moveToNext()) {
                val parentId = if (cursor.isNull(idxParent)) null else cursor.getLong(idxParent)
                if (parentId != null) {
                    parentIdsWithChildren.add(parentId)
                }
                val type = Contract.CategoryType.fromValue(cursor.getInt(idxType))
                    ?: Contract.CategoryType.EXPENSE
                rawRows.add(
                    PickerCategoryRow(
                        id = cursor.getLong(idxId),
                        name = cursor.getString(idxName).orEmpty(),
                        icon = IconLoader.parse(cursor.getString(idxIcon)),
                        parentId = parentId,
                        parentName = if (cursor.isNull(idxParentName)) null else cursor.getString(idxParentName),
                        type = type,
                        hasChildren = false
                    )
                )
            }
        }
        return rawRows.map { row ->
            row.copy(hasChildren = parentIdsWithChildren.contains(row.id))
        }
    }

    companion object {
        const val SHOW_SUB_CATEGORIES = "CategoryPickerActivity::Argument::ShowSubCategories"
        const val SHOW_SYSTEM_CATEGORIES = "CategoryPickerActivity::Argument::ShowSystemCategories"
        const val RESULT_CATEGORY = "CategoryPickerActivity::Result::Category"
        const val ONLY_TYPE = "CategoryPickerActivity::Argument::OnlyType"

        private const val LOADER_CATEGORIES = 6741
        private const val SS_QUERY = "CategoryPickerActivity::SavedState::Query"
        private const val SS_TAB = "CategoryPickerActivity::SavedState::Tab"

        private fun buildTabSpecs(
            showSystemCategories: Boolean,
            onlyType: Contract.CategoryType?
        ): List<Pair<Contract.CategoryType, Int>> {
            if (onlyType != null) {
                return when (onlyType) {
                    Contract.CategoryType.INCOME -> listOf(onlyType to R.string.menu_category_tab_income)
                    Contract.CategoryType.EXPENSE -> listOf(onlyType to R.string.menu_category_tab_expense)
                    Contract.CategoryType.SYSTEM -> listOf(onlyType to R.string.menu_category_tab_system)
                }
            }
            return buildList {
                add(Contract.CategoryType.INCOME to R.string.menu_category_tab_income)
                add(Contract.CategoryType.EXPENSE to R.string.menu_category_tab_expense)
                if (showSystemCategories) {
                    add(Contract.CategoryType.SYSTEM to R.string.menu_category_tab_system)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CategoryPickerScreen(
    tabs: List<Pair<Contract.CategoryType, Int>>,
    tabTitles: List<String>,
    selectedTab: Int,
    query: String,
    isLoading: Boolean,
    isDark: Boolean,
    collapsedIds: Set<Long>,
    rowsForType: (Contract.CategoryType) -> List<PickerCategoryRow>,
    onNavigateBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSelectTab: (Int) -> Unit,
    onCategoryClick: (Long) -> Unit,
    onToggleCollapse: (Long) -> Unit,
    onAddCategoryClick: () -> Unit
) {
    val pagerState = rememberPagerState(
        initialPage = selectedTab.coerceIn(0, (tabs.size - 1).coerceAtLeast(0)),
        pageCount = { tabs.size.coerceAtLeast(1) }
    )
    LaunchedEffect(selectedTab) {
        if (selectedTab in tabs.indices && pagerState.currentPage != selectedTab) {
            pagerState.animateScrollToPage(selectedTab)
        }
    }
    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage != selectedTab) {
            onSelectTab(pagerState.currentPage)
        }
    }

    val colorScheme = MaterialTheme.colorScheme
    val itemSurface = segmentedListItemColor(colorScheme, isDark)

    ExpressiveScaffold(
        title = stringResource(id = R.string.title_activity_category_picker),
        isDark = isDark,
        onNavigateBack = onNavigateBack,
        topAccessory = {
            Column {
                ExpressiveSearchPill(
                    query = query,
                    isDark = isDark,
                    placeholder = stringResource(id = R.string.hint_search_something),
                    onQueryChange = onQueryChange
                )
                ExpressiveTabBar(
                    tabs = tabTitles,
                    selectedIndex = pagerState.currentPage,
                    onSelectTab = onSelectTab,
                    isDark = isDark
                )
            }
        },
        floatingActionButton = {
            ExpressiveFloatingActionButton(
                onClick = onAddCategoryClick,
                contentDescription = stringResource(id = R.string.title_activity_new_category)
            )
        }
    ) { innerPadding ->
        ExpressiveCenteredColumnBody(innerPadding = innerPadding) { bodyPadding ->
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { pageIndex ->
                val type = tabs[pageIndex].first
                val rows = rowsForType(type)
                when {
                    isLoading && rows.isEmpty() -> {
                        ExpressiveLoadingState(
                            modifier = Modifier.padding(bottom = bodyPadding.calculateBottomPadding())
                        )
                    }
                    rows.isEmpty() -> {
                        ExpressiveEmptyState(
                            message = stringResource(id = R.string.message_no_category_found),
                            iconRes = R.drawable.ic_label_outline_black_24dp,
                            modifier = Modifier.padding(bottom = bodyPadding.calculateBottomPadding())
                        )
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 12.dp,
                                bottom = 96.dp + bodyPadding.calculateBottomPadding()
                            ),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            itemsIndexed(rows, key = { _, row -> "pick_cat_${row.id}" }) { index, row ->
                                val isChild = row.parentId != null
                                val isCollapsed = collapsedIds.contains(row.id)
                                val arrowRotation by animateFloatAsState(
                                    targetValue = if (isCollapsed) -90f else 0f,
                                    animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                                    label = "CategoryPickerChevron"
                                )
                                ExpressiveListRowCard(
                                    title = row.name,
                                    subtitle = if (isChild && !row.parentName.isNullOrBlank()) row.parentName else null,
                                    shape = expressiveSegmentedShape(index = index, count = rows.size),
                                    containerColor = itemSurface,
                                    leadingContent = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (isChild) {
                                                Spacer(modifier = Modifier.width(18.dp))
                                            }
                                            CategoryAvatar(
                                                icon = row.icon,
                                                size = if (isChild) 34.dp else 40.dp,
                                                containerSurface = itemSurface,
                                                isDarkSurface = isDark
                                            )
                                        }
                                    },
                                    trailingContent = if (row.hasChildren && query.isBlank()) {
                                        {
                                            IconButton(
                                                onClick = { onToggleCollapse(row.id) },
                                                shapes = IconButtonDefaults.shapes()
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.ic_expand_more_black_24dp),
                                                    contentDescription = null,
                                                    tint = colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.graphicsLayer { rotationZ = arrowRotation }
                                                )
                                            }
                                        }
                                    } else {
                                        null
                                    },
                                    onClick = { onCategoryClick(row.id) },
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

/**
 * Shared parent/child category list filter keeping matching parents (with children) and parents
 * of matching children, bypassing collapsed parents when a search query is active.
 */
internal fun <T> filterCategoryHierarchy(
    rows: List<T>,
    query: String,
    collapsedIds: Set<Long>,
    idOf: (T) -> Long,
    parentIdOf: (T) -> Long?,
    nameOf: (T) -> String
): List<T> {
    val needle = query.trim().lowercase(Locale.getDefault())
    if (needle.isEmpty()) {
        return rows.filter { row ->
            val parentId = parentIdOf(row)
            parentId == null || !collapsedIds.contains(parentId)
        }
    }
    val matchingParentIds = HashSet<Long>()
    val parentsOfMatchingChildren = HashSet<Long>()
    for (row in rows) {
        if (nameOf(row).lowercase(Locale.getDefault()).contains(needle)) {
            val parentId = parentIdOf(row)
            if (parentId == null) {
                matchingParentIds.add(idOf(row))
            } else {
                parentsOfMatchingChildren.add(parentId)
            }
        }
    }
    return rows.filter { row ->
        val matches = nameOf(row).lowercase(Locale.getDefault()).contains(needle)
        val parentId = parentIdOf(row)
        if (parentId == null) {
            matches || parentsOfMatchingChildren.contains(idOf(row))
        } else {
            matches || matchingParentIds.contains(parentId)
        }
    }
}
