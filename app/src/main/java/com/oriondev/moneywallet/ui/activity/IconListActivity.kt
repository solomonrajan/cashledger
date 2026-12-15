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

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.background.IconGroupLoader
import com.oriondev.moneywallet.model.Icon
import com.oriondev.moneywallet.model.IconGroup
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.screen.CategoryAvatar
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEmptyState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveLoadingState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSectionHeader
import com.oriondev.moneywallet.ui.screen.components.expressivePressScale
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Categorized icon picker implemented exclusively in Jetpack Compose with Material Design 3 Expressive.
 */
class IconListActivity : ThemedActivity() {

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mTheme = ThemeEngine.getTheme()
        setContent {
            var iconGroups by remember { mutableStateOf<List<IconGroup>?>(null) }
            var query by remember { mutableStateOf("") }
            var selectedGroupIndex by remember { mutableIntStateOf(-1) }

            LaunchedEffect(Unit) {
                iconGroups = withContext(Dispatchers.IO) {
                    IconGroupLoader(this@IconListActivity).loadInBackground()
                }
            }

            CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                IconPickerScreen(
                    isDark = mTheme.isDark,
                    groups = iconGroups,
                    query = query,
                    selectedGroupIndex = selectedGroupIndex,
                    onQueryChange = { query = it },
                    onSelectGroup = { index ->
                        selectedGroupIndex = if (selectedGroupIndex == index) -1 else index
                    },
                    onIconSelected = { icon ->
                        setResult(RESULT_OK, Intent().putExtra(RESULT_ICON, icon))
                        finish()
                    },
                    onNavigateBack = { finish() }
                )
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

    companion object {
        const val RESULT_ICON = "IconListActivity::Result::SelectedIcon"
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun IconPickerScreen(
    isDark: Boolean,
    groups: List<IconGroup>?,
    query: String,
    selectedGroupIndex: Int,
    onQueryChange: (String) -> Unit,
    onSelectGroup: (Int) -> Unit,
    onIconSelected: (Icon) -> Unit,
    onNavigateBack: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val itemColor = segmentedListItemColor(colorScheme, isDark)
    val trimmedQuery = query.trim().lowercase()

    val filteredGroups = remember(groups, trimmedQuery, selectedGroupIndex) {
        val source = groups.orEmpty()
        source.mapIndexedNotNull { idx, group ->
            if (selectedGroupIndex in source.indices && idx != selectedGroupIndex) {
                return@mapIndexedNotNull null
            }
            val matchingIcons = if (trimmedQuery.isEmpty()) {
                group.groupIcons
            } else {
                group.groupIcons.filter { icon ->
                    icon.toString().lowercase().contains(trimmedQuery) ||
                        group.groupName.lowercase().contains(trimmedQuery)
                }
            }
            if (matchingIcons.isEmpty()) null else IconGroup(group.groupName, matchingIcons)
        }
    }

    ExpressiveScaffold(
        title = stringResource(id = R.string.title_activity_icon_list),
        isDark = isDark,
        onNavigateBack = onNavigateBack,
        topAccessory = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = { Text(text = stringResource(id = R.string.action_search)) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_search_black_24dp),
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                shapes = IconButtonDefaults.shapes()
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_clear_black_24dp),
                                    contentDescription = null
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = itemColor,
                        unfocusedContainerColor = itemColor,
                        focusedBorderColor = colorScheme.primary,
                        unfocusedBorderColor = colorScheme.outlineVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("icon_picker_search")
                )

                val allGroups = groups.orEmpty()
                if (allGroups.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(end = 8.dp)
                    ) {
                        itemsIndexed(allGroups) { index, group ->
                            FilterChip(
                                selected = selectedGroupIndex == index,
                                onClick = { onSelectGroup(index) },
                                label = {
                                    Text(
                                        text = group.groupName,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            when {
                groups == null -> ExpressiveLoadingState()
                filteredGroups.isEmpty() -> ExpressiveEmptyState(
                    message = stringResource(id = R.string.message_no_icon_found),
                    iconRes = R.drawable.ic_search_black_24dp
                )
                else -> LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 64.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("icon_picker_grid"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    filteredGroups.forEach { group ->
                        item(
                            key = "header_${group.groupName}",
                            span = { GridItemSpan(maxLineSpan) }
                        ) {
                            ExpressiveSectionHeader(title = group.groupName)
                        }
                        items(
                            items = group.groupIcons,
                            key = { icon -> "${group.groupName}_${icon.hashCode()}_$icon" }
                        ) { icon ->
                            val interactionSource = remember { MutableInteractionSource() }
                            Surface(
                                modifier = Modifier
                                    .size(64.dp)
                                    .expressivePressScale(interactionSource, pressedScale = 0.92f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = null
                                    ) { onIconSelected(icon) },
                                shape = RoundedCornerShape(18.dp),
                                color = itemColor
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    CategoryAvatar(
                                        icon = icon,
                                        size = 38.dp,
                                        containerSurface = itemColor,
                                        isDarkSurface = isDark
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
