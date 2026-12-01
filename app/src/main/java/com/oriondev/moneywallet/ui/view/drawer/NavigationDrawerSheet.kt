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
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Icon as WalletIcon
import com.oriondev.moneywallet.ui.screen.rememberSegmentedItemShape
import com.oriondev.moneywallet.ui.screen.staticSegmentedItemShape
import com.oriondev.moneywallet.ui.theme.GoogleSansCodeFontFamily
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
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
 * Full Material Design 3 Jetpack Compose Navigation Drawer sheet aligned with the Home Screen
 * design language: segmented cards, expressive MotionScheme springs, Google Sans typography,
 * `GoogleSansCodeFontFamily` monetary balances, and edge-to-edge WindowInsets.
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
    val layoutDirection = LocalLayoutDirection.current
    val insets = WindowInsets.systemBars.union(WindowInsets.displayCutout).asPaddingValues()
    val canvasColor = segmentedListCanvasColor(MaterialTheme.colorScheme, theme.isDark)
    val defaultCardColor = segmentedListItemColor(MaterialTheme.colorScheme, theme.isDark)

    Surface(
        modifier = modifier.fillMaxSize(),
        shape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp),
        color = canvasColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = insets.calculateStartPadding(layoutDirection) + 16.dp,
                    top = insets.calculateTopPadding() + 12.dp,
                    end = 16.dp
                )
        ) {
            NavigationDrawerHeader(
                walletName = walletName,
                walletMoney = walletMoney,
                isExpanded = isWalletListShown,
                theme = theme,
                onHeaderClick = onHeaderClick,
                walletIcon = activeWallet?.icon,
                isTotalWallet = isTotalWallet
            )

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedContent(
                targetState = isWalletListShown,
                modifier = Modifier.weight(1f),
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
                        defaultCardColor = defaultCardColor,
                        bottomInsetPadding = insets.calculateBottomPadding(),
                        onSelectWallet = onSelectWallet,
                        onNewWalletClick = onNewWalletClick,
                        onManageWalletsClick = onManageWalletsClick
                    )
                } else {
                    DrawerSectionsContent(
                        sections = sections,
                        settingsSection = settingsSection,
                        selectedSectionId = selectedSectionId,
                        defaultCardColor = defaultCardColor,
                        bottomInsetPadding = insets.calculateBottomPadding(),
                        onSelectSection = onSelectSection
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerSectionsContent(
    sections: List<DrawerSectionItem>,
    settingsSection: DrawerSectionItem,
    selectedSectionId: Int,
    defaultCardColor: Color,
    bottomInsetPadding: androidx.compose.ui.unit.Dp,
    onSelectSection: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("drawer_sections_list"),
        contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp + bottomInsetPadding),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        itemsIndexed(
            items = sections,
            key = { _, item -> "drawer_section_${item.id}" }
        ) { index, item ->
            val isSelected = item.id == selectedSectionId
            val shape = rememberSegmentedItemShape(
                index = index,
                count = sections.size,
                isSelected = isSelected,
                animateShape = false
            )
            DrawerActionSegmentedRow(
                label = stringResource(id = item.titleRes),
                iconRes = item.iconRes,
                isSelected = isSelected,
                shape = shape,
                defaultCardColor = defaultCardColor,
                onClick = { onSelectSection(item.id) },
                modifier = Modifier.testTag("drawer_section_${item.id}")
            )
        }

        item(key = "drawer_sections_spacer") {
            Spacer(modifier = Modifier.height(10.dp))
        }

        item(key = "drawer_section_${settingsSection.id}") {
            val isSelected = settingsSection.id == selectedSectionId
            val shape = rememberSegmentedItemShape(
                index = 0,
                count = 1,
                isSelected = isSelected,
                animateShape = false
            )
            DrawerActionSegmentedRow(
                label = stringResource(id = settingsSection.titleRes),
                iconRes = settingsSection.iconRes,
                isSelected = isSelected,
                shape = shape,
                defaultCardColor = defaultCardColor,
                onClick = { onSelectSection(settingsSection.id) },
                modifier = Modifier.testTag("drawer_section_${settingsSection.id}")
            )
        }
    }
}

@Composable
private fun DrawerWalletListContent(
    wallets: List<DrawerWalletItem>,
    activeWalletId: Long?,
    defaultCardColor: Color,
    bottomInsetPadding: androidx.compose.ui.unit.Dp,
    onSelectWallet: (Long) -> Unit,
    onNewWalletClick: () -> Unit,
    onManageWalletsClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("drawer_wallets_list"),
        contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp + bottomInsetPadding),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        item(key = "drawer_wallets_subheader") {
            Text(
                text = stringResource(id = R.string.dialog_wallet_picker_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp)
            )
        }

        if (wallets.isEmpty()) {
            item(key = "drawer_wallets_empty") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = defaultCardColor
                ) {
                    Text(
                        text = stringResource(id = R.string.msg_no_wallet_found),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    )
                }
            }
        } else {
            itemsIndexed(
                items = wallets,
                key = { _, wallet -> "drawer_wallet_${wallet.id}" }
            ) { index, wallet ->
                val isSelected = wallet.id == activeWalletId
                val shape = rememberSegmentedItemShape(
                    index = index,
                    count = wallets.size,
                    isSelected = isSelected,
                    animateShape = false
                )
                DrawerWalletSegmentedRow(
                    wallet = wallet,
                    isSelected = isSelected,
                    shape = shape,
                    defaultCardColor = defaultCardColor,
                    onClick = { onSelectWallet(wallet.id) },
                    modifier = Modifier.testTag("drawer_wallet_${wallet.id}")
                )
            }
        }

        item(key = "drawer_wallets_actions_spacer") {
            Spacer(modifier = Modifier.height(10.dp))
        }

        item(key = "drawer_action_new_wallet") {
            DrawerActionSegmentedRow(
                label = stringResource(id = R.string.action_new_wallet),
                iconRes = R.drawable.ic_add_24dp,
                isSelected = false,
                shape = staticSegmentedItemShape(index = 0, count = 2),
                defaultCardColor = defaultCardColor,
                onClick = onNewWalletClick,
                modifier = Modifier.testTag("drawer_action_new_wallet")
            )
        }

        item(key = "drawer_action_manage_wallets") {
            DrawerActionSegmentedRow(
                label = stringResource(id = R.string.action_manage_wallets),
                iconRes = R.drawable.ic_settings_24dp,
                isSelected = false,
                shape = staticSegmentedItemShape(index = 1, count = 2),
                defaultCardColor = defaultCardColor,
                onClick = onManageWalletsClick,
                modifier = Modifier.testTag("drawer_action_manage_wallets")
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DrawerActionSegmentedRow(
    label: String,
    @DrawableRes iconRes: Int,
    isSelected: Boolean,
    shape: Shape,
    defaultCardColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val motionScheme = MaterialTheme.motionScheme
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else defaultCardColor,
        animationSpec = motionScheme.defaultEffectsSpec(),
        label = "DrawerActionRowBg"
    )
    val labelColor = if (isSelected) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val iconColor = if (isSelected) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DrawerWalletSegmentedRow(
    wallet: DrawerWalletItem,
    isSelected: Boolean,
    shape: Shape,
    defaultCardColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val motionScheme = MaterialTheme.motionScheme
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else defaultCardColor,
        animationSpec = motionScheme.defaultEffectsSpec(),
        label = "DrawerWalletRowBg"
    )
    val titleColor = if (isSelected) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val balanceColor = if (isSelected) {
        MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            WalletDrawerAvatar(
                icon = wallet.icon,
                isTotalWallet = wallet.isTotalWallet,
                size = 40.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = wallet.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = wallet.formattedMoney,
                    fontFamily = GoogleSansCodeFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = balanceColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isSelected) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_check_black_24dp),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
