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

package com.oriondev.moneywallet.ui.view.drawer

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemColors
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oriondev.moneywallet.ui.theme.GoogleSansFontFamily

@Immutable
data class DrawerSectionItem(
    val id: Int,
    @StringRes val titleRes: Int,
    @DrawableRes val iconRes: Int
)

@Immutable
data class DrawerSectionGroup(
    @StringRes val headerRes: Int? = null,
    val items: List<DrawerSectionItem>
)

@Immutable
data class DrawerSectionCatalog(
    val groups: List<DrawerSectionGroup>,
    val settingsSection: DrawerSectionItem
)

/**
 * Official Material Design 3 Navigation Drawer Sheet (`ModalDrawerSheet` + `NavigationDrawerItem`).
 * Focuses strictly on top-level navigation with concise, divided groups and section headers,
 * `16.dp` trailing corners, `surfaceContainerLow` background, and M3 tonal active indicators.
 */
@Composable
fun NavigationDrawerSheet(
    selectedSectionId: Int,
    catalog: DrawerSectionCatalog,
    isDark: Boolean,
    onSelectSection: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val sectionGroups = catalog.groups
    val settingsSection = catalog.settingsSection
    val systemAndCutoutInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
    val layoutDirection = LocalLayoutDirection.current
    val insetsPadding = systemAndCutoutInsets.asPaddingValues()
    val startInset = insetsPadding.calculateStartPadding(layoutDirection)
    val topInset = insetsPadding.calculateTopPadding()
    val bottomInset = insetsPadding.calculateBottomPadding()

    val drawerShape = DrawerSheetShape
    val colorScheme = MaterialTheme.colorScheme
    val activeContainerColor = if (isDark) {
        remember(colorScheme.secondaryContainer, colorScheme.surfaceContainerHighest) {
            lerp(
                colorScheme.secondaryContainer,
                colorScheme.surfaceContainerHighest,
                0.30f
            )
        }
    } else {
        colorScheme.secondaryContainer
    }
    val itemColors = NavigationDrawerItemDefaults.colors(
        selectedContainerColor = activeContainerColor,
        unselectedContainerColor = Color.Transparent,
        selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        selectedTextColor = MaterialTheme.colorScheme.onSecondaryContainer,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    ModalDrawerSheet(
        modifier = modifier.fillMaxSize(),
        drawerShape = drawerShape,
        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        drawerContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        windowInsets = WindowInsets(0, 0, 0, 0)
    ) {
        Spacer(modifier = Modifier.height(topInset))

        NavigationDrawerHeader(
            modifier = Modifier.padding(start = startInset)
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(start = startInset)
                .testTag("drawer_sections_list"),
            contentPadding = PaddingValues(top = 8.dp, bottom = 20.dp + bottomInset)
        ) {
            sectionGroups.forEachIndexed { groupIndex, group ->
                if (groupIndex > 0) {
                    item(key = "drawer_group_divider_$groupIndex") {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 28.dp, vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }

                if (group.headerRes != null) {
                    item(key = "drawer_group_header_$groupIndex") {
                        Text(
                            text = stringResource(id = group.headerRes),
                            fontFamily = GoogleSansFontFamily,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 28.dp, end = 28.dp, top = 6.dp, bottom = 6.dp)
                        )
                    }
                }

                items(
                    items = group.items,
                    key = { item -> "drawer_section_${item.id}" }
                ) { item ->
                    DrawerNavDestinationItem(
                        label = stringResource(id = item.titleRes),
                        iconRes = item.iconRes,
                        selected = item.id == selectedSectionId,
                        colors = itemColors,
                        tag = "drawer_section_${item.id}",
                        onClick = { onSelectSection(item.id) }
                    )
                }
            }

            item(key = "drawer_sections_divider") {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }

            item(key = "drawer_section_${settingsSection.id}") {
                DrawerNavDestinationItem(
                    label = stringResource(id = settingsSection.titleRes),
                    iconRes = settingsSection.iconRes,
                    selected = settingsSection.id == selectedSectionId,
                    colors = itemColors,
                    tag = "drawer_section_${settingsSection.id}",
                    onClick = { onSelectSection(settingsSection.id) }
                )
            }
        }
    }
}

@Composable
private fun DrawerNavDestinationItem(
    label: String,
    @DrawableRes iconRes: Int,
    selected: Boolean,
    colors: NavigationDrawerItemColors,
    tag: String,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = {
            Text(
                text = label,
                fontFamily = GoogleSansFontFamily,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        selected = selected,
        onClick = onClick,
        icon = {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
        },
        colors = colors,
        modifier = Modifier
            .padding(NavigationDrawerItemDefaults.ItemPadding)
            .testTag(tag)
    )
}

private val DrawerSheetShape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp)
