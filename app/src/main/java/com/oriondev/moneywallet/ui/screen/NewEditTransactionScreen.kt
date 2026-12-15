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

import android.text.format.Formatter
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Attachment
import com.oriondev.moneywallet.model.Icon as MoneyWalletIcon
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.ui.activity.SplitEditorUiState
import com.oriondev.moneywallet.ui.activity.TransactionEditorRules
import com.oriondev.moneywallet.ui.screen.components.ExpressiveCenteredColumnBody
import com.oriondev.moneywallet.ui.screen.components.ExpressiveListRowCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSectionHeader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveShapeBadge
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSwitchRowCard
import com.oriondev.moneywallet.ui.screen.components.expressivePressScale
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.theme.GoogleSansCodeFontFamily
import com.oriondev.moneywallet.ui.theme.LocalCashLedgerColors
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor

@Immutable
internal data class NewEditTransactionUiState(
    val title: String = "",
    val currencySymbol: String = "?",
    val moneyFormatted: String = "0.00",
    val categoryDirection: Int? = null,
    val transactionType: Int = TransactionEditorRules.TYPE_STANDARD,
    val description: String = "",
    val showCategoryField: Boolean = true,
    val categoryName: String = "",
    val categoryIcon: MoneyWalletIcon? = null,
    val categoryError: String? = null,
    val dateFormatted: String = "",
    val timeFormatted: String = "",
    val dateError: String? = null,
    val showWalletField: Boolean = true,
    val walletName: String = "",
    val walletIcon: MoneyWalletIcon? = null,
    val walletCurrencyIso: String? = null,
    val walletError: String? = null,
    val eventName: String = "",
    val peopleNames: String = "",
    val placeName: String = "",
    val note: String = "",
    val confirmed: Boolean = true,
    val countInTotal: Boolean = true,
    val attachments: List<Attachment> = emptyList(),
    val splitState: SplitEditorUiState = SplitEditorUiState()
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun NewEditTransactionScreen(
    uiState: NewEditTransactionUiState,
    appearance: FinancialAppearanceConfig,
    onNavigateBack: () -> Unit,
    onAttachClick: () -> Unit,
    onSaveClick: () -> Unit,
    onAmountClick: () -> Unit,
    onDescriptionChange: (String) -> Unit,
    onDescriptionFocusLost: () -> Unit,
    onCategoryClick: () -> Unit,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit,
    onWalletClick: () -> Unit,
    onAddSplitPartClick: () -> Unit,
    onSplitPartClick: (Int) -> Unit,
    onEventClick: () -> Unit,
    onClearEventClick: () -> Unit,
    onPeopleClick: () -> Unit,
    onClearPeopleClick: () -> Unit,
    onPlaceClick: () -> Unit,
    onClearPlaceClick: () -> Unit,
    onNoteChange: (String) -> Unit,
    onConfirmedChange: (Boolean) -> Unit,
    onCountInTotalChange: (Boolean) -> Unit,
    onAttachmentClick: (Attachment) -> Unit,
    onAttachmentDeleteClick: (Attachment) -> Unit
) {
    val isDark = appearance.isDark
    val colorScheme = MaterialTheme.colorScheme
    val itemSurface = segmentedListItemColor(colorScheme, isDark)
    val context = LocalContext.current

    ExpressiveScaffold(
        title = uiState.title,
        isDark = isDark,
        onNavigateBack = onNavigateBack,
        actions = {
            IconButton(
                onClick = onAttachClick,
                shapes = IconButtonDefaults.shapes(),
                modifier = Modifier.testTag("tx_attach_button")
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_attach_file_black_24dp),
                    contentDescription = stringResource(id = R.string.menu_action_attach_file)
                )
            }
            Button(
                onClick = onSaveClick,
                shapes = ButtonDefaults.shapes(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                modifier = Modifier
                    .padding(end = 8.dp)
                    .testTag("tx_save_button")
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_check_black_24dp),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(id = R.string.menu_action_save_changes),
                    style = MaterialTheme.typography.labelLargeEmphasized,
                    maxLines = 1
                )
            }
        }
    ) { innerPadding ->
        ExpressiveCenteredColumnBody(innerPadding = innerPadding) { bodyPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = 28.dp + bodyPadding.calculateBottomPadding()
                    ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TransactionAmountHeroCard(
                    uiState = uiState,
                    appearance = appearance,
                    onClick = onAmountClick
                )

                // Essential fields group
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    val primarySlots = buildList<String> {
                        add("description")
                        if (uiState.showCategoryField) add("category")
                        add("datetime")
                        if (uiState.showWalletField) add("wallet")
                    }
                    primarySlots.forEachIndexed { index, slot ->
                        val shape = expressiveSegmentedShape(index, primarySlots.size)
                        when (slot) {
                            "description" -> TransactionTextInputCard(
                                value = uiState.description,
                                label = stringResource(id = R.string.hint_description),
                                iconRes = R.drawable.ic_format_align_left_black_24dp,
                                badgeIndex = 0,
                                shape = shape,
                                containerColor = itemSurface,
                                singleLine = false,
                                maxLines = 3,
                                capitalization = KeyboardCapitalization.Words,
                                onValueChange = onDescriptionChange,
                                onFocusLost = onDescriptionFocusLost,
                                modifier = Modifier.testTag("tx_description_field")
                            )
                            "category" -> TransactionPickerRowCard(
                                label = stringResource(id = R.string.hint_category),
                                value = uiState.categoryName,
                                errorText = uiState.categoryError,
                                shape = shape,
                                containerColor = itemSurface,
                                leadingContent = {
                                    if (uiState.categoryIcon != null) {
                                        CategoryAvatar(
                                            icon = uiState.categoryIcon,
                                            size = 40.dp,
                                            containerSurface = itemSurface,
                                            isDarkSurface = isDark
                                        )
                                    } else {
                                        ExpressiveShapeBadge(
                                            index = 1,
                                            iconRes = R.drawable.ic_table_large_24dp
                                        )
                                    }
                                },
                                onClick = onCategoryClick,
                                modifier = Modifier.testTag("tx_category_field")
                            )
                            "datetime" -> TransactionDateTimeRowCard(
                                dateFormatted = uiState.dateFormatted,
                                timeFormatted = uiState.timeFormatted,
                                dateError = uiState.dateError,
                                shape = shape,
                                containerColor = itemSurface,
                                onDateClick = onDateClick,
                                onTimeClick = onTimeClick
                            )
                            "wallet" -> TransactionPickerRowCard(
                                label = stringResource(id = R.string.hint_wallet),
                                value = uiState.walletName,
                                errorText = uiState.walletError,
                                shape = shape,
                                containerColor = itemSurface,
                                leadingContent = {
                                    if (uiState.walletIcon != null) {
                                        CategoryAvatar(
                                            icon = uiState.walletIcon,
                                            size = 40.dp,
                                            containerSurface = itemSurface,
                                            isDarkSurface = isDark
                                        )
                                    } else {
                                        ExpressiveShapeBadge(
                                            index = 2,
                                            iconRes = R.drawable.ic_folder_black_24dp
                                        )
                                    }
                                },
                                trailingContent = uiState.walletCurrencyIso?.takeIf { it.isNotBlank() }?.let { iso ->
                                    {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                text = iso,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Medium,
                                                color = colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                },
                                onClick = onWalletClick,
                                modifier = Modifier.testTag("tx_wallet_field")
                            )
                        }
                    }
                }

                // Split Categories section (when offered)
                if (uiState.splitState.offered) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ExpressiveSectionHeader(title = stringResource(id = R.string.hint_split))
                        val parts = uiState.splitState.parts
                        val totalSplitRows = if (parts.isEmpty()) 1 else parts.size + 2
                        var rowCursor = 0

                        parts.forEach { part ->
                            val rowShape = expressiveSegmentedShape(rowCursor++, totalSplitRows)
                            ExpressiveListRowCard(
                                title = part.category.name ?: "?",
                                subtitle = part.note?.takeIf { it.isNotBlank() },
                                shape = rowShape,
                                containerColor = itemSurface,
                                leadingContent = {
                                    CategoryAvatar(
                                        icon = part.category.icon,
                                        size = 38.dp,
                                        containerSurface = itemSurface,
                                        isDarkSurface = isDark
                                    )
                                },
                                trailingContent = {
                                    Text(
                                        text = part.formattedMoney,
                                        fontFamily = GoogleSansCodeFontFamily,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorScheme.onSurface
                                    )
                                },
                                onClick = { onSplitPartClick(part.index) }
                            )
                        }

                        if (parts.isNotEmpty()) {
                            val remainingShape = expressiveSegmentedShape(rowCursor++, totalSplitRows)
                            val semanticColors = LocalCashLedgerColors.current
                            val remainingColor = if (uiState.splitState.isRemainingNegative) {
                                colorScheme.error
                            } else {
                                ensureReadableColor(
                                    semanticColors.incomeColor,
                                    itemSurface,
                                    isIncome = true
                                )
                            }
                            ExpressiveListRowCard(
                                title = uiState.splitState.remainingFormatted,
                                subtitle = uiState.splitState.remainingLabel,
                                shape = remainingShape,
                                containerColor = itemSurface,
                                leadingContent = {
                                    ExpressiveShapeBadge(
                                        index = 4,
                                        iconRes = R.drawable.ic_table_large_24dp,
                                        containerColor = if (uiState.splitState.isRemainingNegative) {
                                            colorScheme.errorContainer
                                        } else {
                                            colorScheme.secondaryContainer
                                        },
                                        contentColor = if (uiState.splitState.isRemainingNegative) {
                                            colorScheme.onErrorContainer
                                        } else {
                                            colorScheme.onSecondaryContainer
                                        }
                                    )
                                },
                                onClick = {},
                                trailingContent = {
                                    Text(
                                        text = uiState.splitState.remainingFormatted,
                                        fontFamily = GoogleSansCodeFontFamily,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = remainingColor
                                    )
                                }
                            )
                        }

                        val addPartShape = expressiveSegmentedShape(rowCursor, totalSplitRows)
                        ExpressiveListRowCard(
                            title = stringResource(
                                id = if (parts.isEmpty()) {
                                    R.string.hint_split_into_categories
                                } else {
                                    R.string.hint_split_add_part
                                }
                            ),
                            shape = addPartShape,
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(
                                    index = 5,
                                    iconRes = R.drawable.ic_call_split_24dp
                                )
                            },
                            onClick = onAddSplitPartClick,
                            modifier = Modifier.testTag("tx_split_add_button")
                        )
                    }
                }

                // Context & optional fields group
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    ExpressiveSectionHeader(title = stringResource(id = R.string.title_fragment_item_transaction))
                    TransactionPickerRowCard(
                        label = stringResource(id = R.string.hint_event),
                        value = uiState.eventName,
                        errorText = null,
                        shape = expressiveSegmentedShape(0, 4),
                        containerColor = itemSurface,
                        leadingContent = {
                            ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_assistant_photo_24dp)
                        },
                        trailingContent = if (uiState.eventName.isNotBlank()) {
                            { ClearValueButton(onClick = onClearEventClick) }
                        } else {
                            null
                        },
                        onClick = onEventClick,
                        modifier = Modifier.testTag("tx_event_field")
                    )
                    TransactionPickerRowCard(
                        label = stringResource(id = R.string.hint_people),
                        value = uiState.peopleNames,
                        errorText = null,
                        shape = expressiveSegmentedShape(1, 4),
                        containerColor = itemSurface,
                        leadingContent = {
                            ExpressiveShapeBadge(index = 1, iconRes = R.drawable.ic_people_black_24dp)
                        },
                        trailingContent = if (uiState.peopleNames.isNotBlank()) {
                            { ClearValueButton(onClick = onClearPeopleClick) }
                        } else {
                            null
                        },
                        onClick = onPeopleClick,
                        modifier = Modifier.testTag("tx_people_field")
                    )
                    TransactionPickerRowCard(
                        label = stringResource(id = R.string.hint_place),
                        value = uiState.placeName,
                        errorText = null,
                        shape = expressiveSegmentedShape(2, 4),
                        containerColor = itemSurface,
                        leadingContent = {
                            ExpressiveShapeBadge(index = 2, iconRes = R.drawable.ic_place_24dp)
                        },
                        trailingContent = if (uiState.placeName.isNotBlank()) {
                            { ClearValueButton(onClick = onClearPlaceClick) }
                        } else {
                            null
                        },
                        onClick = onPlaceClick,
                        modifier = Modifier.testTag("tx_place_field")
                    )
                    TransactionTextInputCard(
                        value = uiState.note,
                        label = stringResource(id = R.string.hint_note),
                        iconRes = R.drawable.ic_content_paste_black_24dp,
                        badgeIndex = 3,
                        shape = expressiveSegmentedShape(3, 4),
                        containerColor = itemSurface,
                        singleLine = false,
                        maxLines = 4,
                        capitalization = KeyboardCapitalization.Sentences,
                        onValueChange = onNoteChange,
                        onFocusLost = {},
                        modifier = Modifier.testTag("tx_note_field")
                    )
                }

                // Ledger toggles
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    ExpressiveSwitchRowCard(
                        title = stringResource(id = R.string.hint_confirmed),
                        checked = uiState.confirmed,
                        onCheckedChange = onConfirmedChange,
                        shape = expressiveSegmentedShape(0, 2),
                        containerColor = itemSurface,
                        leadingContent = {
                            ExpressiveShapeBadge(index = 4, iconRes = R.drawable.ic_check_black_24dp)
                        }
                    )
                    ExpressiveSwitchRowCard(
                        title = stringResource(id = R.string.hint_show_in_total),
                        checked = uiState.countInTotal,
                        onCheckedChange = onCountInTotalChange,
                        shape = expressiveSegmentedShape(1, 2),
                        containerColor = itemSurface,
                        leadingContent = {
                            ExpressiveShapeBadge(index = 5, iconRes = R.drawable.ic_equalizer_24dp)
                        }
                    )
                }

                // Attachments section
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    ExpressiveSectionHeader(title = stringResource(id = R.string.hint_attachments))
                    val attachCount = uiState.attachments.size + 1
                    uiState.attachments.forEachIndexed { index, attachment ->
                        ExpressiveListRowCard(
                            title = attachment.name,
                            subtitle = Formatter.formatFileSize(context, attachment.size),
                            shape = expressiveSegmentedShape(index, attachCount),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(
                                    index = index,
                                    iconRes = Attachment.getIconResByType(attachment.type)
                                )
                            },
                            trailingContent = {
                                IconButton(
                                    onClick = { onAttachmentDeleteClick(attachment) },
                                    shapes = IconButtonDefaults.shapes()
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_clear_black_24dp),
                                        contentDescription = null,
                                        tint = colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            onClick = { onAttachmentClick(attachment) }
                        )
                    }
                    ExpressiveListRowCard(
                        title = stringResource(id = R.string.menu_action_attach_file),
                        shape = expressiveSegmentedShape(uiState.attachments.size, attachCount),
                        containerColor = itemSurface,
                        leadingContent = {
                            ExpressiveShapeBadge(
                                index = 6,
                                iconRes = R.drawable.ic_attach_file_black_24dp
                            )
                        },
                        onClick = onAttachClick
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TransactionAmountHeroCard(
    uiState: NewEditTransactionUiState,
    appearance: FinancialAppearanceConfig,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val semanticColors = LocalCashLedgerColors.current
    val isIncome = uiState.categoryDirection == Contract.Direction.INCOME
    val isKnownDirection = uiState.categoryDirection != null

    val targetContainer = when {
        uiState.categoryDirection == Contract.Direction.INCOME -> colorScheme.primaryContainer
        uiState.categoryDirection == Contract.Direction.EXPENSE -> colorScheme.secondaryContainer
        else -> colorScheme.surfaceContainerHigh
    }
    val heroContainer by animateColorAsState(
        targetValue = targetContainer,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "HeroContainerColor"
    )
    val amountColor = if (isKnownDirection) {
        val raw = if (isIncome) {
            appearance.customIncomeColor ?: semanticColors.incomeColor
        } else {
            appearance.customExpenseColor ?: semanticColors.expenseColor
        }
        ensureReadableColor(raw, heroContainer, isIncome = isIncome)
    } else {
        colorScheme.onSurface
    }
    val onHeroContainer = when {
        uiState.categoryDirection == Contract.Direction.INCOME -> colorScheme.onPrimaryContainer
        uiState.categoryDirection == Contract.Direction.EXPENSE -> colorScheme.onSecondaryContainer
        else -> colorScheme.onSurfaceVariant
    }

    val typeLabel = when {
        uiState.transactionType == TransactionEditorRules.TYPE_DEBT -> stringResource(id = R.string.title_fragment_item_debt)
        uiState.transactionType == TransactionEditorRules.TYPE_SAVING -> stringResource(id = R.string.title_fragment_item_saving)
        uiState.categoryDirection == Contract.Direction.INCOME -> stringResource(id = R.string.hint_income)
        uiState.categoryDirection == Contract.Direction.EXPENSE -> stringResource(id = R.string.hint_expense)
        else -> stringResource(id = R.string.hint_money)
    }

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .expressivePressScale()
            .testTag("tx_hero_amount_card"),
        shape = RoundedCornerShape(28.dp),
        color = heroContainer
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 14.dp)
                    .size(72.dp)
                    .clip(MaterialShapes.Cookie9Sided.toShape())
                    .background(colorScheme.onSurface.copy(alpha = 0.05f))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colorScheme.surface.copy(alpha = 0.72f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (uiState.categoryIcon != null) {
                                CategoryAvatar(
                                    icon = uiState.categoryIcon,
                                    size = 22.dp,
                                    containerSurface = colorScheme.surface,
                                    isDarkSurface = appearance.isDark
                                )
                            } else {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_coin_24dp),
                                    contentDescription = null,
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = uiState.categoryName.ifBlank { typeLabel },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colorScheme.surface.copy(alpha = 0.72f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_calculator_24dp),
                                contentDescription = null,
                                tint = onHeroContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = uiState.currencySymbol,
                                fontFamily = GoogleSansCodeFontFamily,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = onHeroContainer
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = uiState.currencySymbol,
                        fontFamily = GoogleSansCodeFontFamily,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Medium,
                        color = amountColor.copy(alpha = 0.85f),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Text(
                        text = uiState.moneyFormatted,
                        fontFamily = GoogleSansCodeFontFamily,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = amountColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TransactionTextInputCard(
    value: String,
    label: String,
    @DrawableRes iconRes: Int,
    badgeIndex: Int,
    shape: Shape,
    containerColor: Color,
    singleLine: Boolean,
    maxLines: Int,
    capitalization: KeyboardCapitalization,
    onValueChange: (String) -> Unit,
    onFocusLost: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ExpressiveShapeBadge(index = badgeIndex, iconRes = iconRes)
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = { Text(text = label) },
                singleLine = singleLine,
                maxLines = maxLines,
                keyboardOptions = KeyboardOptions(capitalization = capitalization),
                trailingIcon = if (value.isNotEmpty()) {
                    { ClearValueButton(onClick = { onValueChange("") }) }
                } else {
                    null
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                ),
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { state ->
                        if (!state.isFocused) {
                            onFocusLost()
                        }
                    }
            )
        }
    }
}

@Composable
private fun TransactionPickerRowCard(
    label: String,
    value: String,
    errorText: String?,
    shape: Shape,
    containerColor: Color,
    leadingContent: @Composable () -> Unit,
    trailingContent: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val hasError = !errorText.isNullOrBlank()
    val hasValue = value.isNotBlank()
    val cardColor = if (hasError) colorScheme.errorContainer.copy(alpha = 0.45f) else containerColor
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .expressivePressScale(interactionSource = interactionSource)
            .clip(shape)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        shape = shape,
        color = cardColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            leadingContent()
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (hasError) colorScheme.error else colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (hasValue) value else label,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (hasValue) FontWeight.Medium else FontWeight.Normal,
                    color = if (hasValue) {
                        colorScheme.onSurface
                    } else {
                        colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (hasError && errorText != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.error
                    )
                }
            }
            if (trailingContent != null) {
                trailingContent()
            } else {
                Icon(
                    painter = painterResource(id = R.drawable.ic_chevron_right_black_24dp),
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TransactionDateTimeRowCard(
    dateFormatted: String,
    timeFormatted: String,
    dateError: String?,
    shape: Shape,
    containerColor: Color,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val hasError = !dateError.isNullOrBlank()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = if (hasError) colorScheme.errorContainer.copy(alpha = 0.45f) else containerColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onDateClick,
                    modifier = Modifier.weight(1.4f),
                    shape = RoundedCornerShape(16.dp),
                    color = colorScheme.surfaceContainerHigh
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_today_black_24dp),
                            contentDescription = null,
                            tint = if (hasError) colorScheme.error else colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(id = R.string.hint_date),
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = dateFormatted.ifBlank { stringResource(id = R.string.hint_date) },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Surface(
                    onClick = onTimeClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = colorScheme.surfaceContainerHigh
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_icon_clock),
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(id = R.string.hint_time),
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = timeFormatted.ifBlank { stringResource(id = R.string.hint_time) },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            if (hasError && dateError != null) {
                Text(
                    text = dateError,
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.error,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ClearValueButton(onClick: () -> Unit) {
    FilledTonalIconButton(
        onClick = onClick,
        shapes = IconButtonDefaults.shapes(),
        modifier = Modifier.size(32.dp)
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_clear_black_24dp),
            contentDescription = stringResource(id = android.R.string.cancel),
            modifier = Modifier.size(16.dp)
        )
    }
}
