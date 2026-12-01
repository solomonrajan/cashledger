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
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Icon as WalletIcon
import com.oriondev.moneywallet.ui.theme.GoogleSansCodeFontFamily
import com.oriondev.moneywallet.ui.view.theme.ITheme

@Immutable
data class DrawerSectionItem(
    val id: Int,
    @StringRes val titleRes: Int,
    @DrawableRes val iconRes: Int
)

@Immutable
data class DrawerWalletItem(
    val id: Long,
    val name: String,
    val icon: WalletIcon,
    val formattedMoney: String,
    val isTotalWallet: Boolean = false
)

/**
 * Official Material Design 3 Navigation Drawer Sheet (`ModalDrawerSheet` + `NavigationDrawerItem`).
 * Strictly follows https://m3.material.io/components/navigation-drawer/guidelines:
 * - `surfaceContainerLow` container with `16.dp` trailing corners (`360.dp` max width).
 * - `56.dp` `NavigationDrawerItem` rows with full pill (`28.dp`) active indicator (`secondaryContainer`),
 *   `onSecondaryContainer` active icon/label, `onSurfaceVariant` inactive icon/label, and `labelLarge` typography.
 * - `28.dp`-inset `HorizontalDivider` separating distinct destination groups only.
 * - Wallet balances rendered in the official `badge` slot.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NavigationDrawerSheet(
    walletName: String,
    walletMoney: String,
    activeWallet: DrawerWalletItem?,
    isTotalWallet: Boolean,
    isWalletListShown: Boolean,
    selectedSectionId: Int,
    sections: List<DrawerSectionItem>,
    settingsSection: DrawerSectionItem,
    wallets: List<DrawerWalletItem>,
    theme: ITheme,
    onHeaderClick: () -> Unit,
    onSelectSection: (Int) -> Unit,
    onSelectWallet: (Long) -> Unit,
    onNewWalletClick: () -> Unit,
    onManageWalletsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val motionScheme = MaterialTheme.motionScheme
    val systemAndCutoutInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
    val bottomInsetPadding = systemAndCutoutInsets.asPaddingValues().calculateBottomPadding()

    ModalDrawerSheet(
        modifier = modifier.fillMaxSize(),
        drawerShape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp),
        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        drawerContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        windowInsets = WindowInsets(0, 0, 0, 0)
    ) {
        val layoutDirection = LocalLayoutDirection.current
        val topAndStartInsets = systemAndCutoutInsets.asPaddingValues()
        val startInset = topAndStartInsets.calculateStartPadding(layoutDirection)
        val topInset = topAndStartInsets.calculateTopPadding()

        Spacer(modifier = Modifier.height(topInset))

        NavigationDrawerHeader(
            walletName = walletName,
            walletMoney = walletMoney,
            isExpanded = isWalletListShown,
            theme = theme,
            onHeaderClick = onHeaderClick,
            walletIcon = activeWallet?.icon,
            isTotalWallet = isTotalWallet,
            modifier = Modifier.padding(start = startInset)
        )

        AnimatedContent(
            targetState = isWalletListShown,
            modifier = Modifier
                .weight(1f)
                .padding(start = startInset),
            transitionSpec = {
                fadeIn(motionScheme.defaultEffectsSpec()) togetherWith
                    fadeOut(motionScheme.fastEffectsSpec())
            },
            label = "DrawerSectionsOrWallets"
        ) { showWallets ->
            if (showWallets) {
                DrawerWalletListContent(
                    wallets = wallets,
                    activeWalletId = activeWallet?.id,
                    bottomInsetPadding = bottomInsetPadding,
                    onSelectWallet = onSelectWallet,
                    onNewWalletClick = onNewWalletClick,
                    onManageWalletsClick = onManageWalletsClick
                )
            } else {
                DrawerSectionsContent(
                    sections = sections,
                    settingsSection = settingsSection,
                    selectedSectionId = selectedSectionId,
                    bottomInsetPadding = bottomInsetPadding,
                    onSelectSection = onSelectSection
                )
            }
        }
    }
}

@Composable
private fun drawerItemColors() = NavigationDrawerItemDefaults.colors(
    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
    unselectedContainerColor = Color.Transparent,
    selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    selectedTextColor = MaterialTheme.colorScheme.onSecondaryContainer,
    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
    selectedBadgeColor = MaterialTheme.colorScheme.onSecondaryContainer,
    unselectedBadgeColor = MaterialTheme.colorScheme.onSurfaceVariant
)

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

@Composable
private fun DrawerSectionsContent(
    sections: List<DrawerSectionItem>,
    settingsSection: DrawerSectionItem,
    selectedSectionId: Int,
    bottomInsetPadding: Dp,
    onSelectSection: (Int) -> Unit
) {
    val itemColors = drawerItemColors()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("drawer_sections_list"),
        contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp + bottomInsetPadding)
    ) {
        items(
            items = sections,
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

        item(key = "drawer_sections_divider") {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 12.dp),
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

@Composable
private fun DrawerWalletListContent(
    wallets: List<DrawerWalletItem>,
    activeWalletId: Long?,
    bottomInsetPadding: Dp,
    onSelectWallet: (Long) -> Unit,
    onNewWalletClick: () -> Unit,
    onManageWalletsClick: () -> Unit
) {
    val itemColors = drawerItemColors()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("drawer_wallets_list"),
        contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp + bottomInsetPadding)
    ) {
        item(key = "drawer_wallets_headline") {
            Text(
                text = stringResource(id = R.string.dialog_wallet_picker_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp, vertical = 12.dp)
            )
        }

        if (wallets.isEmpty()) {
            item(key = "drawer_wallets_empty") {
                Text(
                    text = stringResource(id = R.string.msg_no_wallet_found),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 12.dp)
                )
            }
        } else {
            items(
                items = wallets,
                key = { wallet -> "drawer_wallet_${wallet.id}" }
            ) { wallet ->
                val isSelected = wallet.id == activeWalletId
                NavigationDrawerItem(
                    label = {
                        Text(
                            text = wallet.name,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    selected = isSelected,
                    onClick = { onSelectWallet(wallet.id) },
                    icon = {
                        WalletDrawerAvatar(
                            icon = wallet.icon,
                            isTotalWallet = wallet.isTotalWallet,
                            size = 24.dp
                        )
                    },
                    badge = {
                        Text(
                            text = wallet.formattedMoney,
                            fontFamily = GoogleSansCodeFontFamily,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    },
                    colors = itemColors,
                    modifier = Modifier
                        .padding(NavigationDrawerItemDefaults.ItemPadding)
                        .testTag("drawer_wallet_${wallet.id}")
                )
            }
        }

        item(key = "drawer_wallets_divider") {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }

        item(key = "drawer_action_new_wallet") {
            DrawerNavDestinationItem(
                label = stringResource(id = R.string.action_new_wallet),
                iconRes = R.drawable.ic_add_24dp,
                selected = false,
                colors = itemColors,
                tag = "drawer_action_new_wallet",
                onClick = onNewWalletClick
            )
        }

        item(key = "drawer_action_manage_wallets") {
            DrawerNavDestinationItem(
                label = stringResource(id = R.string.action_manage_wallets),
                iconRes = R.drawable.ic_settings_24dp,
                selected = false,
                colors = itemColors,
                tag = "drawer_action_manage_wallets",
                onClick = onManageWalletsClick
            )
        }
    }
}
