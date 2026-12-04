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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.ColorIcon
import com.oriondev.moneywallet.model.Icon
import com.oriondev.moneywallet.model.IconGroup
import com.oriondev.moneywallet.model.VectorIcon
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import java.util.Locale

@Immutable
data class IconEntryUi(
    val id: String,
    val icon: Icon,
    val displayName: String,
    val searchableName: String
)

@Immutable
data class IconCategoryGroupUi(
    val name: String,
    val icons: List<IconEntryUi>
)

@Immutable
data class IconListUiState(
    val groups: List<IconCategoryGroupUi> = emptyList(),
    val isInitialLoading: Boolean = true,
    val isRefreshing: Boolean = false
)

internal fun formatIconDisplayName(icon: Icon): String {
    return when (icon) {
        is VectorIcon -> {
            val rawName = icon.getResourceName()
                .removePrefix("ic_icon_")
                .removePrefix("ic_")
            val words = rawName.split('_')
                .filter { it.isNotBlank() }
                .map { token ->
                    token.replaceFirstChar { ch ->
                        if (ch.isLowerCase()) ch.titlecase(Locale.getDefault()) else ch.toString()
                    }
                }
            if (words.isEmpty()) icon.getResourceName() else words.joinToString(" ")
        }
        is ColorIcon -> icon.name
        else -> ""
    }
}

internal fun buildIconCategoryGroups(iconGroups: List<IconGroup>): List<IconCategoryGroupUi> {
    return iconGroups.map { group ->
        val entries = group.groupIcons.mapIndexed { index, icon ->
            val displayName = formatIconDisplayName(icon)
            val rawIdentifier = when (icon) {
                is VectorIcon -> icon.getResourceName()
                is ColorIcon -> icon.name
                else -> index.toString()
            }
            val searchable = "$displayName $rawIdentifier".lowercase(Locale.getDefault())
            IconEntryUi(
                id = "${group.groupName}:${rawIdentifier}:$index",
                icon = icon,
                displayName = displayName,
                searchableName = searchable
            )
        }
        IconCategoryGroupUi(
            name = group.groupName,
            icons = entries
        )
    }
}

internal fun filterIconGroups(
    groups: List<IconCategoryGroupUi>,
    query: String,
    selectedCategory: String?
): List<IconCategoryGroupUi> {
    val normalizedQuery = query.trim().lowercase(Locale.getDefault())
    val categoryFiltered = if (selectedCategory.isNullOrBlank()) {
        groups
    } else {
        groups.filter { it.name == selectedCategory }
    }
    if (normalizedQuery.isEmpty()) {
        return categoryFiltered.filter { it.icons.isNotEmpty() }
    }
    return categoryFiltered.mapNotNull { group ->
        val matchingIcons = group.icons.filter { entry ->
            entry.searchableName.contains(normalizedQuery)
        }
        if (matchingIcons.isEmpty()) {
            null
        } else {
            IconCategoryGroupUi(name = group.name, icons = matchingIcons)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun IconListScreen(
    uiState: IconListUiState,
    searchQuery: String,
    selectedCategory: String?,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onRefresh: () -> Unit,
    onIconClick: (Icon) -> Unit,
    onBackClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = remember(colorScheme.surface) {
        ColorUtils.calculateLuminance(colorScheme.surface.toArgb()) < 0.5
    }
    val canvasColor = segmentedListCanvasColor(colorScheme, isDark)
    val itemColor = segmentedListItemColor(colorScheme, isDark)

    val filteredGroups = remember(uiState.groups, searchQuery, selectedCategory) {
        filterIconGroups(
            groups = uiState.groups,
            query = searchQuery,
            selectedCategory = selectedCategory
        )
    }

    val gridState = rememberLazyGridState()
    LaunchedEffect(selectedCategory, searchQuery) {
        if (gridState.firstVisibleItemIndex != 0 || gridState.firstVisibleItemScrollOffset != 0) {
            gridState.scrollToItem(0)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = canvasColor,
        contentWindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(id = R.string.title_activity_icon_list),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_back_black_24dp),
                            contentDescription = stringResource(id = R.string.action_back)
                        )
                    }
                },
                windowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
                    .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = canvasColor,
                    scrolledContainerColor = canvasColor
                )
            )
        }
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        val startPadding = innerPadding.calculateStartPadding(layoutDirection)
        val endPadding = innerPadding.calculateEndPadding(layoutDirection)
        val topPadding = innerPadding.calculateTopPadding()
        val bottomPadding = innerPadding.calculateBottomPadding()

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = startPadding, top = topPadding, end = endPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            val contentModifier = if (maxWidth >= 600.dp) {
                Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize()
            } else {
                Modifier.fillMaxSize()
            }

            Column(modifier = contentModifier) {
                IconSearchField(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    containerColor = if (isDark) colorScheme.surfaceContainerHigh else colorScheme.surfaceContainerLowest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )

                if (uiState.groups.isNotEmpty()) {
                    IconCategoryFilterRow(
                        groups = uiState.groups,
                        selectedCategory = selectedCategory,
                        unselectedContainerColor = itemColor,
                        onCategorySelected = onCategorySelected
                    )
                }

                PullToRefreshBox(
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.fillMaxSize()
                ) {
                    when {
                        uiState.isInitialLoading && uiState.groups.isEmpty() -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = bottomPadding),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.testTag("icons_loading_indicator")
                                )
                            }
                        }

                        filteredGroups.isEmpty() -> {
                            IconEmptyState(
                                hasActiveFilter = searchQuery.isNotBlank() || !selectedCategory.isNullOrBlank(),
                                bottomPadding = bottomPadding,
                                onClearFilters = {
                                    onSearchQueryChange("")
                                    onCategorySelected(null)
                                }
                            )
                        }

                        else -> {
                            LazyVerticalGrid(
                                state = gridState,
                                columns = GridCells.Adaptive(minSize = 56.dp),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("icons_grid"),
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 8.dp,
                                    bottom = 24.dp + bottomPadding
                                ),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                filteredGroups.forEachIndexed { groupIndex, group ->
                                    item(
                                        key = "header_${group.name}",
                                        span = { GridItemSpan(maxLineSpan) },
                                        contentType = "icon_group_header"
                                    ) {
                                        IconGroupHeader(
                                            title = group.name,
                                            count = group.icons.size,
                                            topPadding = if (groupIndex > 0) 12.dp else 4.dp
                                        )
                                    }

                                    items(
                                        items = group.icons,
                                        key = { it.id },
                                        contentType = { "icon_tile" }
                                    ) { entry ->
                                        IconGridTile(
                                            entry = entry,
                                            containerColor = itemColor,
                                            isDark = isDark,
                                            onClick = { onIconClick(entry.icon) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun IconSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val motionScheme = MaterialTheme.motionScheme

    Surface(
        modifier = modifier
            .heightIn(min = 52.dp)
            .testTag("icons_search_bar"),
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_search_black_24dp),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(id = R.string.hint_search_icons),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = { focusManager.clearFocus() }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("icons_search_input")
                )
            }

            AnimatedVisibility(
                visible = query.isNotEmpty(),
                enter = fadeIn(motionScheme.fastEffectsSpec()) + scaleIn(
                    motionScheme.fastEffectsSpec(),
                    initialScale = 0.8f
                ),
                exit = fadeOut(motionScheme.fastEffectsSpec()) + scaleOut(
                    motionScheme.fastEffectsSpec(),
                    targetScale = 0.8f
                )
            ) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("icons_search_clear")
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_clear_black_24dp),
                        contentDescription = stringResource(id = R.string.action_clear_search),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun IconCategoryFilterRow(
    groups: List<IconCategoryGroupUi>,
    selectedCategory: String?,
    unselectedContainerColor: Color,
    onCategorySelected: (String?) -> Unit
) {
    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = unselectedContainerColor,
        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
        selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondaryContainer
    )

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("icons_category_chips"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "chip_all") {
            val isAllSelected = selectedCategory == null
            FilterChip(
                selected = isAllSelected,
                onClick = { onCategorySelected(null) },
                colors = chipColors,
                leadingIcon = if (isAllSelected) {
                    {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_check_black_24dp),
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                } else {
                    null
                },
                label = {
                    Text(
                        text = stringResource(id = R.string.filter_all_categories),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier.testTag("category_chip_all")
            )
        }

        items(
            items = groups,
            key = { "chip_${it.name}" }
        ) { group ->
            val isSelected = selectedCategory == group.name
            FilterChip(
                selected = isSelected,
                onClick = {
                    onCategorySelected(if (isSelected) null else group.name)
                },
                colors = chipColors,
                leadingIcon = if (isSelected) {
                    {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_check_black_24dp),
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                } else {
                    null
                },
                label = {
                    Text(
                        text = group.name,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier.testTag("category_chip_${group.name}")
            )
        }
    }
}

@Composable
private fun IconGroupHeader(
    title: String,
    count: Int,
    topPadding: Dp
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, top = topPadding, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        )
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHighest
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun IconGridTile(
    entry: IconEntryUi,
    containerColor: Color,
    isDark: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .semantics { role = Role.Button }
            .testTag("icon_tile_${entry.id}")
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CategoryAvatar(
                icon = entry.icon,
                size = 40.dp,
                containerSurface = containerColor,
                isDarkSurface = isDark,
                contentDescription = entry.displayName
            )
        }
    }
}

@Composable
private fun IconEmptyState(
    hasActiveFilter: Boolean,
    bottomPadding: Dp,
    onClearFilters: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 32.dp, top = 32.dp, end = 32.dp, bottom = 32.dp + bottomPadding)
            .testTag("icons_empty_state"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.widthIn(max = 360.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(
                            id = if (hasActiveFilter) {
                                R.drawable.ic_search_black_24dp
                            } else {
                                R.drawable.ic_material_design_icons_logo_24dp
                            }
                        ),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            Text(
                text = stringResource(id = R.string.message_no_icon_found),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (hasActiveFilter) {
                Spacer(modifier = Modifier.height(4.dp))
                FilledTonalButton(
                    onClick = onClearFilters,
                    modifier = Modifier.testTag("icons_clear_filters_button")
                ) {
                    Text(text = stringResource(id = R.string.action_clear_search))
                }
            }
        }
    }
}
