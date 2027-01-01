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

package com.oriondev.moneywallet.ui.screen.components

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Icon as MoneyWalletIcon
import com.oriondev.moneywallet.ui.screen.CategoryAvatar
import com.oriondev.moneywallet.ui.theme.GoogleSansCodeFontFamily

/**
 * Renders the official Cash Ledger launcher logo identically across initial setup, drawer, and about surfaces.
 */
@Composable
fun OfficialAppLogoBadge(
    size: Dp = 44.dp,
    cornerRadius: Dp = 12.dp,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(cornerRadius),
        color = Color.White,
        shadowElevation = if (size >= 64.dp) 2.dp else 0.dp
    ) {
        Image(
            painter = painterResource(id = R.mipmap.ic_launcher_foreground),
            contentDescription = stringResource(id = R.string.app_name),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1.38f
                    scaleY = 1.38f
                }
        )
    }
}

/**
 * Shared Material 3 Expressive scaffold for New/Edit item screens matching NewEditCategoryActivity
 * and NewEditTransactionScreen.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveEditorScaffold(
    title: String,
    isDark: Boolean,
    onNavigateBack: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
    @StringRes saveLabelRes: Int = R.string.menu_action_save_changes,
    extraActions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    ExpressiveScaffold(
        title = title,
        isDark = isDark,
        onNavigateBack = onNavigateBack,
        modifier = modifier,
        actions = {
            extraActions()
            Button(
                onClick = onSaveClick,
                shapes = ButtonDefaults.shapes(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                modifier = Modifier
                    .padding(end = 8.dp)
                    .testTag("editor_save_button")
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_check_black_24dp),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(id = saveLabelRes),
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
        }
    }
}

/**
 * Shared 28dp expressive hero header card with editable icon avatar and primary name input.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveHeroIconNameCard(
    icon: MoneyWalletIcon?,
    name: String,
    nameError: String?,
    onIconClick: () -> Unit,
    onNameChange: (String) -> Unit,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    nameLabel: String = stringResource(id = R.string.hint_name),
    heroContainer: Color = MaterialTheme.colorScheme.primaryContainer,
    onHeroContainer: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    subtitle: String? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = heroContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 14.dp)
                    .size(68.dp)
                    .clip(MaterialShapes.Cookie9Sided.toShape())
                    .background(colorScheme.onSurface.copy(alpha = 0.05f))
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .expressivePressScale()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(onClick = onIconClick)
                    ) {
                        CategoryAvatar(
                            icon = icon,
                            size = 64.dp,
                            containerSurface = heroContainer,
                            isDarkSurface = isDark
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = name.ifBlank { nameLabel },
                            style = MaterialTheme.typography.titleLargeEmphasized,
                            fontWeight = FontWeight.SemiBold,
                            color = onHeroContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitle ?: stringResource(id = R.string.bottom_sheet_icon_picker_action_change_icon),
                            style = MaterialTheme.typography.labelMedium,
                            color = onHeroContainer.copy(alpha = 0.78f),
                            modifier = Modifier.clickable(onClick = onIconClick)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colorScheme.surface.copy(alpha = 0.85f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = onNameChange,
                        label = { Text(text = nameLabel) },
                        isError = !nameError.isNullOrBlank(),
                        supportingText = if (!nameError.isNullOrBlank()) {
                            { Text(text = nameError) }
                        } else {
                            null
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp)
                            .testTag("editor_name_input")
                    )
                }
            }
        }
    }
}

/**
 * Shared 28dp expressive hero amount card with monospace Google Sans Code typography.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveHeroAmountCard(
    amountText: String,
    amountLabel: String,
    onAmountClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    errorText: String? = null,
    heroContainer: Color = MaterialTheme.colorScheme.primaryContainer,
    onHeroContainer: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    leadingContent: @Composable (() -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = heroContainer,
        onClick = onAmountClick,
        modifier = modifier
            .fillMaxWidth()
            .expressivePressScale()
            .testTag("editor_amount_card")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 12.dp)
                    .size(72.dp)
                    .clip(MaterialShapes.Cookie9Sided.toShape())
                    .background(colorScheme.onSurface.copy(alpha = 0.05f))
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (leadingContent != null) {
                        leadingContent()
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = amountLabel,
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            color = onHeroContainer.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = onHeroContainer.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Text(
                    text = amountText,
                    fontFamily = GoogleSansCodeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    lineHeight = 38.sp,
                    color = onHeroContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!errorText.isNullOrBlank()) {
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.error
                    )
                }
            }
        }
    }
}

/**
 * Segmented inline text field card for notes, descriptions, and form fields inside M3 Expressive groups.
 */
@Composable
fun ExpressiveEditorTextFieldCard(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    shape: Shape,
    containerColor: Color,
    modifier: Modifier = Modifier,
    errorText: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 4,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
    leadingContent: @Composable (() -> Unit)? = null,
    trailingContent: @Composable (() -> Unit)? = null
) {
    Surface(
        shape = shape,
        color = containerColor,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (leadingContent != null) {
                leadingContent()
            }
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = { Text(text = label) },
                enabled = enabled,
                isError = !errorText.isNullOrBlank(),
                supportingText = if (!errorText.isNullOrBlank()) {
                    { Text(text = errorText) }
                } else {
                    null
                },
                singleLine = singleLine,
                minLines = minLines,
                maxLines = maxLines,
                keyboardOptions = keyboardOptions,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    disabledBorderColor = Color.Transparent
                ),
                modifier = Modifier.weight(1f)
            )
            if (trailingContent != null) {
                trailingContent()
            }
        }
    }
}

/**
 * Segmented picker row card with optional error message and clear button.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveEditorPickerRow(
    title: String,
    shape: Shape,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    errorText: String? = null,
    leadingContent: @Composable (() -> Unit)? = null,
    onClearClick: (() -> Unit)? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        ExpressiveListRowCard(
            title = title,
            subtitle = subtitle,
            shape = shape,
            containerColor = containerColor,
            leadingContent = leadingContent,
            trailingContent = if (onClearClick != null) {
                {
                    FilledTonalIconButton(
                        onClick = onClearClick,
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
            } else {
                null
            },
            onClick = onClick
        )
        if (!errorText.isNullOrBlank()) {
            Text(
                text = errorText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}
