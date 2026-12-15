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

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Attachment
import com.oriondev.moneywallet.ui.activity.NewEditTransactionActivity
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEmptyState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveLoadingState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveTwoPaneBody

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun FlatTransactionBrowseScreen(
    title: String,
    subtitle: String? = null,
    isDark: Boolean,
    appearance: FinancialAppearanceConfig,
    rows: List<TransactionRowItem>,
    isLoading: Boolean,
    @StringRes emptyMessageRes: Int,
    activeTransactionId: Long,
    isDetailOpenOnCompact: Boolean,
    detailState: TransactionDetailUi?,
    isDetailLoading: Boolean,
    dialogState: TransactionDialogState,
    onNavigateBack: () -> Unit,
    onCloseDetail: () -> Unit,
    onTransactionClick: (Long) -> Unit,
    onEditTransaction: (Long) -> Unit,
    onDuplicateTransaction: (Long) -> Unit,
    onRequestDeleteSingle: (Long) -> Unit,
    onConfirmDeleteSingle: (Long) -> Unit,
    onAttachmentClick: (Attachment) -> Unit,
    onDismissDialog: () -> Unit,
    topActions: @Composable RowScope.() -> Unit = {},
    topAccessory: @Composable ColumnScope.() -> Unit = {}
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp
        val isMediumWidth = maxWidth >= 600.dp && !isExpanded
        val compactDetailActive = !isExpanded && isDetailOpenOnCompact && activeTransactionId > 0L
        val canDuplicate = detailState?.type == NewEditTransactionActivity.TYPE_STANDARD
        var overflowExpanded by remember(activeTransactionId) { mutableStateOf(false) }

        ExpressiveScaffold(
            title = if (compactDetailActive) {
                stringResource(id = R.string.title_fragment_item_transaction)
            } else {
                title
            },
            subtitle = if (compactDetailActive) null else subtitle,
            isDark = isDark,
            onNavigateBack = if (compactDetailActive) onCloseDetail else onNavigateBack,
            actions = {
                if (compactDetailActive) {
                    IconButton(
                        onClick = { onEditTransaction(activeTransactionId) },
                        shapes = IconButtonDefaults.shapes()
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_mode_edit_black_24dp),
                            contentDescription = stringResource(id = R.string.menu_action_edit_item)
                        )
                    }
                    IconButton(
                        onClick = { onRequestDeleteSingle(activeTransactionId) },
                        shapes = IconButtonDefaults.shapes()
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_delete_black_24dp),
                            contentDescription = stringResource(id = R.string.menu_action_delete_item)
                        )
                    }
                    if (canDuplicate) {
                        Box {
                            IconButton(
                                onClick = { overflowExpanded = true },
                                shapes = IconButtonDefaults.shapes()
                            ) {
                                Icon(
                                    imageVector = MoreVertIcon,
                                    contentDescription = null
                                )
                            }
                            DropdownMenu(
                                expanded = overflowExpanded,
                                onDismissRequest = { overflowExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(id = R.string.menu_action_duplicate_item)) },
                                    onClick = {
                                        overflowExpanded = false
                                        onDuplicateTransaction(activeTransactionId)
                                    }
                                )
                            }
                        }
                    }
                } else {
                    topActions()
                }
            },
            topAccessory = {
                if (!compactDetailActive) {
                    topAccessory()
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
                isDark = isDark,
                isDetailOpenOnCompact = compactDetailActive,
                onCloseDetailOnCompact = onCloseDetail,
                listPane = { listModifier ->
                    val maxContentWidth = if (isMediumWidth) 600.dp else Dp.Unspecified
                    FlatTransactionListContent(
                        rows = rows,
                        isLoading = isLoading,
                        emptyMessageRes = emptyMessageRes,
                        appearance = appearance,
                        activeTransactionId = if (isExpanded) activeTransactionId else 0L,
                        maxContentWidth = maxContentWidth,
                        bottomPadding = if (isExpanded) 16.dp else 24.dp + bottomInset,
                        onTransactionClick = onTransactionClick,
                        modifier = listModifier
                    )
                },
                detailPane = { detailModifier ->
                    if (activeTransactionId > 0L) {
                        Column(modifier = detailModifier) {
                            if (isExpanded) {
                                DetailTopAppBar(
                                    showBackButton = false,
                                    titleRes = R.string.title_fragment_item_transaction,
                                    canDuplicate = canDuplicate,
                                    containerColor = if (isDark) {
                                        MaterialTheme.colorScheme.surfaceContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    onBackClick = onCloseDetail,
                                    onEditClick = { onEditTransaction(activeTransactionId) },
                                    onDuplicateClick = { onDuplicateTransaction(activeTransactionId) },
                                    onDeleteClick = { onRequestDeleteSingle(activeTransactionId) }
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                            TransactionDetailContent(
                                detail = detailState,
                                isLoading = isDetailLoading,
                                appearance = appearance,
                                onAttachmentClick = onAttachmentClick,
                                bottomContentPadding = if (isExpanded) 16.dp else 16.dp + bottomInset
                            )
                        }
                    } else {
                        Box(modifier = detailModifier) {
                            EmptyDetailPlaceholder()
                        }
                    }
                }
            )
        }

        TransactionDialogs(
            dialogState = dialogState,
            walletListState = WalletListState(),
            onDismiss = onDismissDialog,
            onConfirmDeleteSingle = onConfirmDeleteSingle,
            onConfirmDeleteSelected = {},
            onWalletPicked = {},
            onConfirmMove = {},
            onNewWalletClick = {}
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FlatTransactionListContent(
    rows: List<TransactionRowItem>,
    isLoading: Boolean,
    @StringRes emptyMessageRes: Int,
    appearance: FinancialAppearanceConfig,
    activeTransactionId: Long,
    maxContentWidth: Dp,
    bottomPadding: Dp,
    onTransactionClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        isLoading && rows.isEmpty() -> {
            ExpressiveLoadingState(
                modifier = modifier.padding(bottom = bottomPadding)
            )
        }
        rows.isEmpty() -> {
            ExpressiveEmptyState(
                message = stringResource(id = emptyMessageRes),
                iconRes = R.drawable.ic_shopping_cart_24dp,
                modifier = modifier.padding(bottom = bottomPadding)
            )
        }
        else -> {
            val palette = rememberTransactionRowPalette(appearance = appearance)
            Box(
                modifier = modifier,
                contentAlignment = Alignment.TopCenter
            ) {
                val listWidthModifier = if (maxContentWidth != Dp.Unspecified) {
                    Modifier.widthIn(max = maxContentWidth).fillMaxSize()
                } else {
                    Modifier.fillMaxSize()
                }
                LazyColumn(
                    modifier = listWidthModifier,
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = bottomPadding
                    ),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val total = rows.size
                    itemsIndexed(
                        items = rows,
                        key = { _, item -> "flat_tx_${item.id}" },
                        contentType = { _, _ -> "transaction_row" }
                    ) { index, row ->
                        val isActive = activeTransactionId > 0L && row.id == activeTransactionId
                        val itemShape = staticSegmentedItemShape(index = index, count = total)
                        TransactionRowCard(
                            item = row,
                            itemShape = itemShape,
                            isSelected = false,
                            isActive = isActive,
                            showPlusMinus = appearance.showPlusMinus,
                            palette = palette,
                            onItemClick = { onTransactionClick(it.id) },
                            onItemLongClick = { onTransactionClick(it.id) },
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
}
