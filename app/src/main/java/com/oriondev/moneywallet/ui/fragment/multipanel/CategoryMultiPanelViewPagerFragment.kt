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

package com.oriondev.moneywallet.ui.fragment.multipanel

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import androidx.loader.app.LoaderManager
import androidx.loader.content.Loader
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Icon as MoneyWalletIcon
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.database.SQLiteDataException
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.CategorySortActivity
import com.oriondev.moneywallet.ui.activity.NewEditCategoryActivity
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity
import com.oriondev.moneywallet.ui.activity.TransactionListActivity
import com.oriondev.moneywallet.ui.activity.filterCategoryHierarchy
import com.oriondev.moneywallet.ui.fragment.base.NavigableFragment
import com.oriondev.moneywallet.ui.fragment.secondary.CategoryItemFragment
import com.oriondev.moneywallet.ui.screen.CategoryAvatar
import com.oriondev.moneywallet.ui.screen.EmptyDetailPlaceholder
import com.oriondev.moneywallet.ui.screen.ObservingAsyncLoader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveConfirmDialog
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEmptyState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveFloatingActionButton
import com.oriondev.moneywallet.ui.screen.components.ExpressiveListRowCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveLoadingState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSearchPill
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSectionHeader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveShapeBadge
import com.oriondev.moneywallet.ui.screen.components.ExpressiveTabBar
import com.oriondev.moneywallet.ui.screen.components.ExpressiveTwoPaneBody
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.IconLoader
import java.util.concurrent.Executor
import java.util.concurrent.Executors

@Immutable
private data class CategoryRowUi(
    val id: Long,
    val name: String,
    val icon: MoneyWalletIcon?,
    val parentId: Long?,
    val parentName: String?,
    val type: Contract.CategoryType,
    val showReport: Boolean,
    val parentShowReport: Boolean?,
    val tag: String?,
    val hasChildren: Boolean
)

private sealed interface CategoryDialogState {
    data object None : CategoryDialogState
    data class ConfirmDelete(val categoryId: Long) : CategoryDialogState
    data class ErrorMessage(val message: String) : CategoryDialogState
}

/**
 * Categories screen implemented exclusively in Jetpack Compose with Material Design 3 Expressive.
 */
class CategoryMultiPanelViewPagerFragment :
    Fragment(),
    NavigableFragment,
    ThemeEngine.ThemeObserver {

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    private var mSelectedTab by mutableIntStateOf(1) // Expenses default
    private var mQuery by mutableStateOf("")
    private var mAllCategories by mutableStateOf<List<CategoryRowUi>>(emptyList())
    private var mIsLoading by mutableStateOf(true)
    private var mCollapsedIds by mutableStateOf<Set<Long>>(emptySet())
    private var mSelectedCategoryId by mutableLongStateOf(0L)
    private var mIsDetailOpenOnCompact by mutableStateOf(false)
    private var mDialogState by mutableStateOf<CategoryDialogState>(CategoryDialogState.None)

    override fun onAttach(context: Context) {
        super.onAttach(context)
        ThemeEngine.registerObserver(this)
    }

    override fun onDetach() {
        ThemeEngine.unregisterObserver(this)
        super.onDetach()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) {
            mSelectedTab = savedInstanceState.getInt(SS_SELECTED_TAB, 1)
            mSelectedCategoryId = savedInstanceState.getLong(SS_SELECTED_CATEGORY_ID, 0L)
            mIsDetailOpenOnCompact = savedInstanceState.getBoolean(SS_DETAIL_OPEN, false)
        }
        mCollapsedIds = readCollapsedIds()
    }

    override fun onResume() {
        super.onResume()
        mCollapsedIds = readCollapsedIds()
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                    val activeType = when (mSelectedTab) {
                        0 -> Contract.CategoryType.INCOME
                        1 -> Contract.CategoryType.EXPENSE
                        else -> Contract.CategoryType.SYSTEM
                    }
                    val typeRows = mAllCategories.filter { it.type == activeType }
                    val visibleRows = filterCategoryHierarchy(
                        rows = typeRows,
                        query = mQuery,
                        collapsedIds = mCollapsedIds,
                        idOf = { it.id },
                        parentIdOf = { it.parentId },
                        nameOf = { it.name }
                    )
                    val selectedDetail = mAllCategories.firstOrNull { it.id == mSelectedCategoryId }
                    val tabs = listOf(
                        stringResource(id = R.string.menu_category_tab_income),
                        stringResource(id = R.string.menu_category_tab_expense),
                        stringResource(id = R.string.menu_category_tab_system)
                    )

                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isExpanded = maxWidth >= 840.dp
                        val compactDetailActive = !isExpanded && mIsDetailOpenOnCompact && selectedDetail != null

                        ExpressiveScaffold(
                            title = if (compactDetailActive) {
                                stringResource(id = R.string.title_fragment_item_category)
                            } else {
                                stringResource(id = R.string.menu_category)
                            },
                            isDark = mTheme.isDark,
                            onNavigateBack = {
                                if (compactDetailActive) {
                                    mIsDetailOpenOnCompact = false
                                } else {
                                    (activity as? ComponentActivity)?.onBackPressedDispatcher?.onBackPressed()
                                        ?: activity?.finish()
                                }
                            },
                            actions = {
                                if (compactDetailActive && selectedDetail != null) {
                                    CategoryDetailActionButtons(
                                        categoryId = selectedDetail.id,
                                        onShowTransactions = { openTransactions(it) },
                                        onEdit = { openEditCategory(it) },
                                        onDelete = {
                                            mDialogState = CategoryDialogState.ConfirmDelete(it)
                                        }
                                    )
                                } else {
                                    IconButton(
                                        onClick = { openSortCategories(activeType) },
                                        shapes = IconButtonDefaults.shapes()
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_sort_black_24dp),
                                            contentDescription = stringResource(id = R.string.menu_action_sort_items)
                                        )
                                    }
                                }
                            },
                            topAccessory = {
                                if (!compactDetailActive) {
                                    Column {
                                        ExpressiveSearchPill(
                                            query = mQuery,
                                            isDark = mTheme.isDark,
                                            placeholder = stringResource(id = R.string.hint_search_something),
                                            onQueryChange = { mQuery = it }
                                        )
                                        ExpressiveTabBar(
                                            tabs = tabs,
                                            selectedIndex = mSelectedTab,
                                            onSelectTab = { index ->
                                                mSelectedTab = index
                                                mIsDetailOpenOnCompact = false
                                            },
                                            isDark = mTheme.isDark
                                        )
                                    }
                                }
                            },
                            floatingActionButton = {
                                if (!compactDetailActive) {
                                    ExpressiveFloatingActionButton(
                                        onClick = { openNewCategory(activeType) },
                                        contentDescription = stringResource(id = R.string.menu_category)
                                    )
                                }
                            }
                        ) { innerPadding ->
                            val layoutDirection = LocalLayoutDirection.current
                            val bottomInset = innerPadding.calculateBottomPadding()
                            val bodyPadding = PaddingValues(
                                start = innerPadding.calculateStartPadding(layoutDirection),
                                top = innerPadding.calculateTopPadding(),
                                end = innerPadding.calculateEndPadding(layoutDirection),
                                bottom = if (isExpanded) bottomInset else 0.dp
                            )

                            ExpressiveTwoPaneBody(
                                innerPadding = bodyPadding,
                                isDark = mTheme.isDark,
                                isDetailOpenOnCompact = compactDetailActive,
                                onCloseDetailOnCompact = { mIsDetailOpenOnCompact = false },
                                listPane = { listModifier ->
                                    CategoryListPane(
                                        rows = visibleRows,
                                        isLoading = mIsLoading,
                                        isDark = mTheme.isDark,
                                        collapsedIds = mCollapsedIds,
                                        selectedCategoryId = if (isExpanded) mSelectedCategoryId else 0L,
                                        showCollapseChevrons = mQuery.isBlank(),
                                        bottomPadding = if (isExpanded) 16.dp else 88.dp + bottomInset,
                                        onCategoryClick = { id ->
                                            mSelectedCategoryId = id
                                            mIsDetailOpenOnCompact = true
                                        },
                                        onToggleCollapse = { id -> toggleCollapse(id) },
                                        modifier = listModifier
                                    )
                                },
                                detailPane = { detailModifier ->
                                    if (selectedDetail != null) {
                                        CategoryDetailPane(
                                            category = selectedDetail,
                                            isDark = mTheme.isDark,
                                            showTopActions = isExpanded,
                                            bottomPadding = if (isExpanded) 16.dp else 24.dp + bottomInset,
                                            onShowTransactions = { openTransactions(selectedDetail.id) },
                                            onEdit = { openEditCategory(selectedDetail.id) },
                                            onDelete = {
                                                mDialogState = CategoryDialogState.ConfirmDelete(selectedDetail.id)
                                            },
                                            modifier = detailModifier
                                        )
                                    } else {
                                        Box(modifier = detailModifier) {
                                            EmptyDetailPlaceholder()
                                        }
                                    }
                                }
                            )
                        }

                        when (val dialog = mDialogState) {
                            CategoryDialogState.None -> Unit
                            is CategoryDialogState.ConfirmDelete -> {
                                ExpressiveConfirmDialog(
                                    title = stringResource(id = R.string.title_warning),
                                    message = stringResource(id = R.string.message_delete_category),
                                    confirmText = stringResource(id = android.R.string.ok),
                                    isDestructive = true,
                                    onConfirm = { deleteCategory(dialog.categoryId) },
                                    onDismiss = { mDialogState = CategoryDialogState.None }
                                )
                            }
                            is CategoryDialogState.ErrorMessage -> {
                                ExpressiveConfirmDialog(
                                    title = stringResource(id = R.string.title_error),
                                    message = dialog.message,
                                    confirmText = stringResource(id = android.R.string.ok),
                                    dismissText = "",
                                    onConfirm = { mDialogState = CategoryDialogState.None },
                                    onDismiss = { mDialogState = CategoryDialogState.None }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        LoaderManager.getInstance(this).initLoader(LOADER_CATEGORIES, null, categoryCallbacks)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(SS_SELECTED_TAB, mSelectedTab)
        outState.putLong(SS_SELECTED_CATEGORY_ID, mSelectedCategoryId)
        outState.putBoolean(SS_DETAIL_OPEN, mIsDetailOpenOnCompact)
    }

    override fun navigateBack(): Boolean {
        if (mIsDetailOpenOnCompact) {
            mIsDetailOpenOnCompact = false
            return true
        }
        return false
    }

    override fun onThemeChanged(theme: ITheme) {
        mTheme = theme
        mThemeVersion += 1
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

    private fun openSortCategories(activeType: Contract.CategoryType) {
        val intent = Intent(requireContext(), CategorySortActivity::class.java).apply {
            putExtra(CategorySortActivity.TYPE, activeType)
        }
        startActivity(intent)
    }

    private fun openNewCategory(activeType: Contract.CategoryType) {
        val createType = if (activeType == Contract.CategoryType.EXPENSE) {
            Contract.CategoryType.EXPENSE
        } else {
            Contract.CategoryType.INCOME
        }
        val intent = Intent(requireContext(), NewEditCategoryActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
            putExtra(NewEditCategoryActivity.TYPE, createType)
        }
        startActivity(intent)
    }

    private fun openEditCategory(id: Long) {
        val intent = Intent(requireContext(), NewEditCategoryActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.EDIT_ITEM)
            putExtra(NewEditItemActivity.ID, id)
        }
        startActivity(intent)
    }

    private fun openTransactions(id: Long) {
        val intent = Intent(requireContext(), TransactionListActivity::class.java).apply {
            putExtra(TransactionListActivity.CATEGORY_ID, id)
        }
        startActivity(intent)
    }

    private fun deleteCategory(categoryId: Long) {
        mDialogState = CategoryDialogState.None
        val appContext = requireContext().applicationContext
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_CATEGORIES, categoryId)
        sBackgroundExecutor.execute {
            var errorMessage: String? = null
            try {
                appContext.contentResolver.delete(uri, null, null)
            } catch (e: SQLiteDataException) {
                errorMessage = when (e.errorCode) {
                    Contract.ErrorCode.CATEGORY_IN_SPLIT ->
                        CategoryItemFragment.describeSplitRefusal(appContext, e.itemIds)
                    Contract.ErrorCode.CATEGORY_HAS_CHILDREN ->
                        appContext.getString(R.string.message_error_delete_category_with_children)
                    Contract.ErrorCode.CATEGORY_IN_USE ->
                        appContext.getString(R.string.message_error_delete_category_in_use)
                    Contract.ErrorCode.SYSTEM_CATEGORY_NOT_MODIFIABLE ->
                        appContext.getString(R.string.message_error_delete_system_category)
                    else -> null
                }
            }
            sMainHandler.post {
                if (!isAdded) {
                    return@post
                }
                if (errorMessage != null) {
                    mDialogState = CategoryDialogState.ErrorMessage(errorMessage)
                } else {
                    mIsDetailOpenOnCompact = false
                    if (mSelectedCategoryId == categoryId) {
                        mSelectedCategoryId = 0L
                    }
                }
            }
        }
    }

    private val categoryCallbacks = object : LoaderManager.LoaderCallbacks<List<CategoryRowUi>> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<List<CategoryRowUi>> {
            return ObservingAsyncLoader(
                context = requireContext(),
                uris = listOf(DataContentProvider.CONTENT_CATEGORIES)
            ) { loadCategories(requireContext()) }
        }

        override fun onLoadFinished(loader: Loader<List<CategoryRowUi>>, data: List<CategoryRowUi>?) {
            mAllCategories = data ?: emptyList()
            mIsLoading = false
        }

        override fun onLoaderReset(loader: Loader<List<CategoryRowUi>>) = Unit
    }

    private fun loadCategories(context: Context): List<CategoryRowUi> {
        val projection = arrayOf(
            Contract.Category.ID,
            Contract.Category.ICON,
            Contract.Category.NAME,
            Contract.Category.PARENT,
            Contract.Category.PARENT_NAME,
            Contract.Category.TYPE,
            Contract.Category.SHOW_REPORT,
            Contract.Category.PARENT_SHOW_REPORT,
            Contract.Category.TAG
        )
        val sortOrder = "${Contract.Category.GROUP_INDEX} ASC, ${Contract.Category.GROUP_NAME} ASC, " +
            "${Contract.Category.GROUP_ID} ASC, ${Contract.Category.PARENT} IS NULL DESC, ${Contract.Category.NAME} ASC"
        val rawRows = ArrayList<CategoryRowUi>()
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
            val idxShowReport = cursor.getColumnIndexOrThrow(Contract.Category.SHOW_REPORT)
            val idxParentShowReport = cursor.getColumnIndexOrThrow(Contract.Category.PARENT_SHOW_REPORT)
            val idxTag = cursor.getColumnIndexOrThrow(Contract.Category.TAG)
            while (cursor.moveToNext()) {
                val parentId = if (cursor.isNull(idxParent)) null else cursor.getLong(idxParent)
                if (parentId != null) {
                    parentIdsWithChildren.add(parentId)
                }
                val type = Contract.CategoryType.fromValue(cursor.getInt(idxType))
                    ?: Contract.CategoryType.EXPENSE
                rawRows.add(
                    CategoryRowUi(
                        id = cursor.getLong(idxId),
                        name = cursor.getString(idxName).orEmpty(),
                        icon = IconLoader.parse(cursor.getString(idxIcon)),
                        parentId = parentId,
                        parentName = if (cursor.isNull(idxParentName)) null else cursor.getString(idxParentName),
                        type = type,
                        showReport = cursor.getInt(idxShowReport) == 1,
                        parentShowReport = if (cursor.isNull(idxParentShowReport)) {
                            null
                        } else {
                            cursor.getInt(idxParentShowReport) == 1
                        },
                        tag = if (cursor.isNull(idxTag)) null else cursor.getString(idxTag),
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
        private const val LOADER_CATEGORIES = 6721
        private const val SS_SELECTED_TAB = "CategoryMultiPanel::SelectedTab"
        private const val SS_SELECTED_CATEGORY_ID = "CategoryMultiPanel::SelectedCategoryId"
        private const val SS_DETAIL_OPEN = "CategoryMultiPanel::DetailOpen"

        private val sBackgroundExecutor: Executor = Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "CategoryWorker")
        }
        private val sMainHandler = Handler(Looper.getMainLooper())
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CategoryListPane(
    rows: List<CategoryRowUi>,
    isLoading: Boolean,
    isDark: Boolean,
    collapsedIds: Set<Long>,
    selectedCategoryId: Long,
    showCollapseChevrons: Boolean,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onCategoryClick: (Long) -> Unit,
    onToggleCollapse: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        isLoading && rows.isEmpty() -> {
            ExpressiveLoadingState(modifier = modifier.padding(bottom = bottomPadding))
        }
        rows.isEmpty() -> {
            ExpressiveEmptyState(
                message = stringResource(id = R.string.message_no_category_found),
                iconRes = R.drawable.ic_label_outline_black_24dp,
                modifier = modifier.padding(bottom = bottomPadding)
            )
        }
        else -> {
            val itemSurface = segmentedListItemColor(MaterialTheme.colorScheme, isDark)
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = bottomPadding
                ),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                itemsIndexed(rows, key = { _, item -> "cat_${item.id}" }) { index, category ->
                    val isChild = category.parentId != null
                    val isCollapsed = collapsedIds.contains(category.id)
                    val arrowRotation by animateFloatAsState(
                        targetValue = if (isCollapsed) -90f else 0f,
                        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                        label = "CategoryChevronRotation"
                    )
                    ExpressiveListRowCard(
                        title = category.name,
                        subtitle = if (isChild && !category.parentName.isNullOrBlank()) {
                            category.parentName
                        } else {
                            null
                        },
                        shape = expressiveSegmentedShape(index = index, count = rows.size),
                        containerColor = itemSurface,
                        selected = selectedCategoryId > 0L && selectedCategoryId == category.id,
                        leadingContent = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (isChild) {
                                    Spacer(modifier = Modifier.width(18.dp))
                                }
                                CategoryAvatar(
                                    icon = category.icon,
                                    size = if (isChild) 34.dp else 40.dp,
                                    containerSurface = itemSurface,
                                    isDarkSurface = isDark
                                )
                            }
                        },
                        trailingContent = if (category.hasChildren && showCollapseChevrons) {
                            {
                                IconButton(
                                    onClick = { onToggleCollapse(category.id) },
                                    shapes = IconButtonDefaults.shapes()
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_expand_more_black_24dp),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.graphicsLayer { rotationZ = arrowRotation }
                                    )
                                }
                            }
                        } else {
                            null
                        },
                        onClick = { onCategoryClick(category.id) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CategoryDetailActionButtons(
    categoryId: Long,
    onShowTransactions: (Long) -> Unit,
    onEdit: (Long) -> Unit,
    onDelete: (Long) -> Unit
) {
    IconButton(
        onClick = { onShowTransactions(categoryId) },
        shapes = IconButtonDefaults.shapes()
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_receipt_black_24dp),
            contentDescription = stringResource(id = R.string.menu_action_show_transaction_list)
        )
    }
    IconButton(
        onClick = { onEdit(categoryId) },
        shapes = IconButtonDefaults.shapes()
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_mode_edit_black_24dp),
            contentDescription = stringResource(id = R.string.menu_action_edit_item)
        )
    }
    IconButton(
        onClick = { onDelete(categoryId) },
        shapes = IconButtonDefaults.shapes()
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_delete_black_24dp),
            contentDescription = stringResource(id = R.string.menu_action_delete_item)
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CategoryDetailPane(
    category: CategoryRowUi,
    isDark: Boolean,
    showTopActions: Boolean,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onShowTransactions: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val cardColor = if (isDark) colorScheme.surfaceContainerHigh else colorScheme.surfaceContainerLowest
    val typeLabel = when (category.type) {
        Contract.CategoryType.INCOME -> stringResource(id = R.string.hint_income)
        Contract.CategoryType.EXPENSE -> stringResource(id = R.string.hint_expense)
        Contract.CategoryType.SYSTEM -> stringResource(id = R.string.menu_category_tab_system)
    }
    val reportSummary = when {
        !category.showReport -> stringResource(id = R.string.hint_show_category_report_off)
        category.parentShowReport == false -> stringResource(
            id = R.string.hint_show_category_report_off_parent,
            category.parentName.orEmpty()
        )
        else -> stringResource(id = R.string.hint_show_category_report_on)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showTopActions) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryDetailActionButtons(
                    categoryId = category.id,
                    onShowTransactions = { onShowTransactions() },
                    onEdit = { onEdit() },
                    onDelete = { onDelete() }
                )
            }
            HorizontalDivider(color = colorScheme.outlineVariant)
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = cardColor
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CategoryAvatar(
                    icon = category.icon,
                    size = 56.dp,
                    containerSurface = cardColor,
                    isDarkSurface = isDark
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category.name,
                        style = MaterialTheme.typography.headlineSmallEmphasized,
                        color = colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = typeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        ExpressiveSectionHeader(title = stringResource(id = R.string.title_fragment_item_category))

        val detailCards = buildList<Triple<String, String, Int>> {
            if (!category.parentName.isNullOrBlank()) {
                add(Triple(stringResource(id = R.string.hint_parent_category), category.parentName, R.drawable.ic_table_large_24dp))
            }
            add(Triple(stringResource(id = R.string.hint_category), typeLabel, R.drawable.ic_label_outline_black_24dp))
            add(Triple(stringResource(id = R.string.menu_overview), reportSummary, R.drawable.ic_equalizer_24dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            detailCards.forEachIndexed { index, (label, value, iconRes) ->
                ExpressiveListRowCard(
                    title = value,
                    subtitle = label,
                    shape = expressiveSegmentedShape(index = index, count = detailCards.size),
                    containerColor = cardColor,
                    leadingContent = {
                        ExpressiveShapeBadge(index = index, iconRes = iconRes)
                    },
                    onClick = {}
                )
            }
        }
    }
}
