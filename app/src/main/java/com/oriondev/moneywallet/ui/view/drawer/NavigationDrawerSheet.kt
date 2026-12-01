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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Icon as WalletIcon
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.screen.CategoryAvatar
import com.oriondev.moneywallet.ui.screen.ensureReadableColor
import com.oriondev.moneywallet.ui.theme.GoogleSansCodeFontFamily
import com.oriondev.moneywallet.ui.theme.GoogleSansFontFamily
import com.oriondev.moneywallet.ui.view.theme.ITheme

enum class LedgerBalancePolarity {
    POSITIVE,
    NEGATIVE,
    ZERO
}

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
    val balancePolarity: LedgerBalancePolarity = LedgerBalancePolarity.ZERO,
    val isTotalWallet: Boolean = false
)

/**
 * Official Material Design 3 Navigation Drawer Sheet (`ModalDrawerSheet` + `NavigationDrawerItem`).
 * Displays the Cash Ledger logo header, a non-touchable wallet ledger summary with a divider
 * above the final total, and the M3 navigation destinations.
 */
@Composable
fun NavigationDrawerSheet(
    selectedSectionId: Int,
    sections: List<DrawerSectionItem>,
    settingsSection: DrawerSectionItem,
    wallets: List<DrawerWalletItem>,
    theme: ITheme,
    onSelectSection: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val systemAndCutoutInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
    val layoutDirection = LocalLayoutDirection.current
    val insetsPadding = systemAndCutoutInsets.asPaddingValues()
    val startInset = insetsPadding.calculateStartPadding(layoutDirection)
    val topInset = insetsPadding.calculateTopPadding()
    val bottomInset = insetsPadding.calculateBottomPadding()

    val drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
    val incomeColor = remember(theme, drawerContainerColor) {
        val raw = theme.getVisibleColor(
            PreferenceManager.getCurrentIncomeColor(),
            PreferenceManager.getDefaultColorIncome()
        )
        ensureReadableColor(Color(raw), drawerContainerColor, isIncome = true)
    }
    val expenseColor = remember(theme, drawerContainerColor) {
        val raw = theme.getVisibleColor(
            PreferenceManager.getCurrentExpenseColor(),
            PreferenceManager.getDefaultColorExpense()
        )
        ensureReadableColor(Color(raw), drawerContainerColor, isIncome = false)
    }
    val neutralAmountColor = MaterialTheme.colorScheme.onSurface

    val itemColors = NavigationDrawerItemDefaults.colors(
        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
        unselectedContainerColor = Color.Transparent,
        selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        selectedTextColor = MaterialTheme.colorScheme.onSecondaryContainer,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    val regularWallets = wallets.filter { !it.isTotalWallet }
    val totalWallet = wallets.firstOrNull { it.isTotalWallet }

    ModalDrawerSheet(
        modifier = modifier.fillMaxSize(),
        drawerShape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp),
        drawerContainerColor = drawerContainerColor,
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
            contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp + bottomInset)
        ) {
            item(key = "drawer_ledger_headline") {
                Text(
                    text = stringResource(id = R.string.dialog_wallet_picker_title),
                    fontFamily = GoogleSansFontFamily,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 8.dp)
                )
            }

            if (regularWallets.isEmpty()) {
                item(key = "drawer_ledger_empty") {
                    Text(
                        text = stringResource(id = R.string.msg_no_wallet_found),
                        fontFamily = GoogleSansFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 28.dp, vertical = 6.dp)
                    )
                }
            } else {
                items(
                    items = regularWallets,
                    key = { wallet -> "drawer_ledger_wallet_${wallet.id}" }
                ) { wallet ->
                    DrawerLedgerWalletRow(
                        wallet = wallet,
                        amountColor = resolveBalanceColor(
                            polarity = wallet.balancePolarity,
                            incomeColor = incomeColor,
                            expenseColor = expenseColor,
                            neutralColor = neutralAmountColor
                        )
                    )
                }

                if (totalWallet != null) {
                    item(key = "drawer_ledger_total_divider") {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 28.dp, vertical = 6.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }

                    item(key = "drawer_ledger_total") {
                        DrawerLedgerTotalRow(
                            totalWallet = totalWallet,
                            amountColor = resolveBalanceColor(
                                polarity = totalWallet.balancePolarity,
                                incomeColor = incomeColor,
                                expenseColor = expenseColor,
                                neutralColor = neutralAmountColor
                            )
                        )
                    }
                }
            }

            item(key = "drawer_ledger_sections_divider") {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 12.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }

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
}

private fun resolveBalanceColor(
    polarity: LedgerBalancePolarity,
    incomeColor: Color,
    expenseColor: Color,
    neutralColor: Color
): Color {
    return when (polarity) {
        LedgerBalancePolarity.POSITIVE -> incomeColor
        LedgerBalancePolarity.NEGATIVE -> expenseColor
        LedgerBalancePolarity.ZERO -> neutralColor
    }
}

@Composable
private fun DrawerLedgerWalletRow(
    wallet: DrawerWalletItem,
    amountColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 7.dp)
            .testTag("drawer_ledger_wallet_${wallet.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CategoryAvatar(icon = wallet.icon, size = 24.dp)
        Text(
            text = wallet.name,
            fontFamily = GoogleSansFontFamily,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = wallet.formattedMoney,
            fontFamily = GoogleSansCodeFontFamily,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = amountColor,
            maxLines = 1
        )
    }
}

@Composable
private fun DrawerLedgerTotalRow(
    totalWallet: DrawerWalletItem,
    amountColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 7.dp)
            .testTag("drawer_ledger_total"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_cash_multiple_24dp),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(15.dp)
            )
        }
        Text(
            text = totalWallet.name,
            fontFamily = GoogleSansFontFamily,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = totalWallet.formattedMoney,
            fontFamily = GoogleSansCodeFontFamily,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = amountColor,
            maxLines = 1
        )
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
