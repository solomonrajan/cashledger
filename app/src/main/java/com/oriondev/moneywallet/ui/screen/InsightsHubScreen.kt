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

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Money
import com.oriondev.moneywallet.model.Wallet
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor

@Immutable
data class InsightsHubRowItem(
    val key: String,
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int? = null,
    @DrawableRes val iconRes: Int,
    val onClick: () -> Unit
)

@Immutable
data class InsightsHubSection(
    @StringRes val titleRes: Int,
    val items: List<InsightsHubRowItem>
)

@Immutable
data class InsightsHubUiState(
    val currentWalletId: Long = PreferenceManager.NO_CURRENT_WALLET,
    val activeWallet: Wallet? = null,
    val wallets: List<Wallet> = emptyList(),
    val totalWalletMoney: Money? = null,
    val sections: List<InsightsHubSection> = emptyList()
)

private val HubSingleShape = RoundedCornerShape(24.dp)
private val HubTopShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
private val HubMiddleShape = RoundedCornerShape(6.dp)
private val HubBottomShape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 24.dp, bottomEnd = 24.dp)

private fun hubItemShape(index: Int, count: Int): Shape {
    return when {
        count <= 1 -> HubSingleShape
        index == 0 -> HubTopShape
        index == count - 1 -> HubBottomShape
        else -> HubMiddleShape
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun InsightsHubScreen(
    uiState: InsightsHubUiState,
    appearance: FinancialAppearanceConfig,
    showWalletSelector: Boolean,
    onOpenWalletSelector: () -> Unit,
    onDismissWalletSelector: () -> Unit,
    onSelectWallet: (Long, String?) -> Unit,
    onManageWalletsClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = appearance.isDark
    val canvasColor = segmentedListCanvasColor(colorScheme, isDark)
    val itemColor = segmentedListItemColor(colorScheme, isDark)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = canvasColor,
        contentWindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(id = R.string.nav_insights),
                        style = MaterialTheme.typography.titleLargeEmphasized,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    IconButton(
                        onClick = onOpenWalletSelector,
                        modifier = Modifier.testTag("insights_wallet_selector_button")
                    ) {
                        when {
                            uiState.activeWallet != null -> CategoryAvatar(
                                icon = uiState.activeWallet.icon,
                                size = 32.dp,
                                containerSurface = canvasColor,
                                isDarkSurface = isDark,
                                contentDescription = stringResource(id = R.string.dialog_wallet_picker_title)
                            )
                            else -> Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(colorScheme.primaryContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(
                                        id = if (uiState.currentWalletId == PreferenceManager.TOTAL_WALLET_ID) {
                                            R.drawable.ic_cash_multiple_24dp
                                        } else {
                                            R.drawable.ic_icon_account_balance_wallet
                                        }
                                    ),
                                    contentDescription = stringResource(id = R.string.dialog_wallet_picker_title),
                                    tint = colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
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
                .padding(start = startPadding, top = topPadding, end = endPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            val listModifier = if (maxWidth >= 600.dp) {
                Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
            } else {
                Modifier.fillMaxSize()
            }

            LazyColumn(
                modifier = listModifier.testTag("insights_hub_list"),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 24.dp + bottomPadding
                ),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                uiState.sections.forEachIndexed { sectionIndex, section ->
                    if (sectionIndex > 0) {
                        item(key = "hub_spacer_$sectionIndex") {
                            Spacer(modifier = Modifier.height(14.dp))
                        }
                    }
                    item(key = "hub_header_$sectionIndex") {
                        Text(
                            text = stringResource(id = section.titleRes),
                            style = MaterialTheme.typography.titleSmallEmphasized,
                            color = colorScheme.primary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 8.dp)
                        )
                    }
                    itemsIndexed(
                        items = section.items,
                        key = { _, item -> item.key }
                    ) { index, row ->
                        InsightsHubItemCard(
                            item = row,
                            index = sectionIndex * 7 + index,
                            shape = hubItemShape(index, section.items.size),
                            containerColor = itemColor,
                            modifier = Modifier.animateItem(
                                fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                                placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                                fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec()
                            )
                        )
                    }
                }
            }
        }
    }

    if (showWalletSelector) {
        HomeWalletSelectorSheet(
            currentWalletId = uiState.currentWalletId,
            walletListState = WalletListState(uiState.wallets),
            totalWalletMoney = uiState.totalWalletMoney,
            appearance = appearance,
            onDismiss = onDismissWalletSelector,
            onSelectWallet = onSelectWallet,
            onManageWalletsClick = onManageWalletsClick
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun InsightsHubItemCard(
    item: InsightsHubRowItem,
    index: Int,
    shape: Shape,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "InsightsRowPressScale"
    )
    val expressiveBadges = listOf(
        MaterialShapes.SoftBurst.toShape(),
        MaterialShapes.Cookie9Sided.toShape(),
        MaterialShapes.Sunny.toShape(),
        MaterialShapes.Clover4Leaf.toShape(),
        MaterialShapes.Puffy.toShape(),
        MaterialShapes.Flower.toShape()
    )
    val badgeShape = expressiveBadges[index % expressiveBadges.size]

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .testTag("insights_item_${item.key}"),
        shape = shape,
        color = containerColor,
        interactionSource = interactionSource,
        onClick = item.onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(badgeShape)
                    .background(colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = item.iconRes),
                    contentDescription = null,
                    tint = colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(id = item.titleRes),
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.subtitleRes != null) {
                    Text(
                        text = stringResource(id = item.subtitleRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                painter = painterResource(id = R.drawable.ic_chevron_right_black_24dp),
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
