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

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.ui.theme.AppThemeMode
import com.oriondev.moneywallet.ui.theme.DynamicPaletteStyle
import com.oriondev.moneywallet.ui.theme.GoogleSansCodeFontFamily
import com.oriondev.moneywallet.ui.theme.LocalCashLedgerColors
import com.oriondev.moneywallet.ui.theme.ThemeSettingsState
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor

@Immutable
data class SelectionOption(
    val value: String,
    val label: String
)

@Immutable
data class CustomDigitsConfig(
    val currencyEnabled: Boolean,
    val groupDigitsEnabled: Boolean,
    val roundDecimalsEnabled: Boolean,
    val showPlusMinusEnabled: Boolean
)

@Immutable
data class UserInterfaceSettingsUiState(
    val themeSettings: ThemeSettingsState,
    val isDynamicColorSupported: Boolean,
    val dateFormatIndex: Int,
    val dateFormatSummary: String,
    val dateFormatOptions: List<SelectionOption>,
    val timeFormatSummary: String,
    val firstDayOfWeek: Int,
    val firstDayOfWeekSummary: String,
    val firstDayOfWeekOptions: List<SelectionOption>,
    val firstDayOfMonth: Int,
    val firstDayOfMonthSummary: String,
    val firstDayOfMonthOptions: List<SelectionOption>,
    val groupType: Int,
    val groupTypeSummary: String,
    val groupTypeOptions: List<SelectionOption>,
    val customDigitsConfig: CustomDigitsConfig
)

sealed interface UserInterfaceDialogState {
    data object None : UserInterfaceDialogState
    data object CustomDigits : UserInterfaceDialogState
    data object DateFormat : UserInterfaceDialogState
    data object FirstDayOfWeek : UserInterfaceDialogState
    data object FirstDayOfMonth : UserInterfaceDialogState
    data object GroupType : UserInterfaceDialogState
    data object TimeSettingsUnavailable : UserInterfaceDialogState
}

@Composable
fun UserInterfaceSettingsScreen(
    uiState: UserInterfaceSettingsUiState,
    dialogState: UserInterfaceDialogState,
    fillsWindow: Boolean,
    formatSampleMoney: (CustomDigitsConfig) -> String,
    onThemeModeSelected: (AppThemeMode) -> Unit,
    onDynamicColorChanged: (Boolean) -> Unit,
    onPaletteStyleSelected: (DynamicPaletteStyle) -> Unit = {},
    onOpenDialog: (UserInterfaceDialogState) -> Unit,
    onDismissDialog: () -> Unit,
    onSaveCustomDigits: (CustomDigitsConfig) -> Unit,
    onDateFormatSelected: (Int) -> Unit,
    onOpenTimeFormatSettings: () -> Unit,
    onFirstDayOfWeekSelected: (Int) -> Unit,
    onFirstDayOfMonthSelected: (Int) -> Unit,
    onGroupTypeSelected: (Int) -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (uiState.themeSettings.mode) {
        AppThemeMode.SYSTEM_DEFAULT -> systemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
    val canvasColor = segmentedListCanvasColor(MaterialTheme.colorScheme, isDark)
    val itemColor = segmentedListItemColor(MaterialTheme.colorScheme, isDark)

    val layoutDirection = LocalLayoutDirection.current
    val insetsPadding = WindowInsets.systemBars.union(WindowInsets.displayCutout)
        .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
        .asPaddingValues()
    val startInset = if (fillsWindow) insetsPadding.calculateStartPadding(layoutDirection) else 0.dp
    val endInset = if (fillsWindow) insetsPadding.calculateEndPadding(layoutDirection) else 0.dp
    val bottomInset = insetsPadding.calculateBottomPadding()

    val showPaletteStyleSelector = uiState.isDynamicColorSupported && uiState.themeSettings.useDynamicColor
    val themeItemCount = when {
        showPaletteStyleSelector -> 4
        uiState.isDynamicColorSupported -> 3
        else -> 2
    }
    val appearanceRows = remember(uiState) {
        listOf(
            AppearanceSettingItem(
                key = "custom_digits",
                titleRes = R.string.setting_title_ui_custom_digits,
                summary = null,
                summaryRes = R.string.setting_summary_ui_custom_digits,
                onClick = { onOpenDialog(UserInterfaceDialogState.CustomDigits) }
            ),
            AppearanceSettingItem(
                key = "date_format",
                titleRes = R.string.setting_title_ui_date_format,
                summary = uiState.dateFormatSummary,
                summaryRes = null,
                onClick = { onOpenDialog(UserInterfaceDialogState.DateFormat) }
            ),
            AppearanceSettingItem(
                key = "time_format",
                titleRes = R.string.setting_title_ui_time_format,
                summary = uiState.timeFormatSummary,
                summaryRes = null,
                onClick = onOpenTimeFormatSettings
            ),
            AppearanceSettingItem(
                key = "first_day_week",
                titleRes = R.string.setting_title_ui_first_day_week,
                summary = uiState.firstDayOfWeekSummary,
                summaryRes = null,
                onClick = { onOpenDialog(UserInterfaceDialogState.FirstDayOfWeek) }
            ),
            AppearanceSettingItem(
                key = "first_day_month",
                titleRes = R.string.setting_title_ui_first_day_month,
                summary = uiState.firstDayOfMonthSummary,
                summaryRes = null,
                onClick = { onOpenDialog(UserInterfaceDialogState.FirstDayOfMonth) }
            ),
            AppearanceSettingItem(
                key = "group_type",
                titleRes = R.string.setting_title_ui_group_type,
                summary = uiState.groupTypeSummary,
                summaryRes = null,
                onClick = { onOpenDialog(UserInterfaceDialogState.GroupType) }
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasColor)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("ui_settings_list"),
            contentPadding = PaddingValues(
                start = 16.dp + startInset,
                end = 16.dp + endInset,
                top = 12.dp,
                bottom = 24.dp + bottomInset
            ),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            item(key = "section_theme_header") {
                SettingsSectionHeader(title = stringResource(id = R.string.setting_category_ui_theme))
            }

            item(key = "theme_mode_item") {
                AppThemeModeCard(
                    selectedMode = uiState.themeSettings.mode,
                    shape = settingsSegmentedShape(index = 0, count = themeItemCount),
                    containerColor = itemColor,
                    onModeSelected = onThemeModeSelected
                )
            }

            if (uiState.isDynamicColorSupported) {
                item(key = "dynamic_color_item") {
                    DynamicColorToggleCard(
                        checked = uiState.themeSettings.useDynamicColor,
                        shape = settingsSegmentedShape(index = 1, count = themeItemCount),
                        containerColor = itemColor,
                        onCheckedChange = onDynamicColorChanged
                    )
                }
            }

            if (showPaletteStyleSelector) {
                item(key = "dynamic_palette_style_item") {
                    DynamicPaletteStyleCard(
                        selectedStyle = uiState.themeSettings.paletteStyle,
                        shape = settingsSegmentedShape(index = 2, count = themeItemCount),
                        containerColor = itemColor,
                        onStyleSelected = onPaletteStyleSelected
                    )
                }
            }

            item(key = "semantic_colors_preview_item") {
                val semanticIndex = when {
                    showPaletteStyleSelector -> 3
                    uiState.isDynamicColorSupported -> 2
                    else -> 1
                }
                SemanticColorsPreviewCard(
                    shape = settingsSegmentedShape(index = semanticIndex, count = themeItemCount),
                    containerColor = itemColor
                )
            }

            item(key = "section_spacer") {
                Spacer(modifier = Modifier.height(14.dp))
            }

            item(key = "section_appearance_header") {
                SettingsSectionHeader(title = stringResource(id = R.string.setting_category_ui_appearance))
            }

            itemsIndexed(
                items = appearanceRows,
                key = { _, item -> item.key }
            ) { index, row ->
                val summaryText = row.summary ?: row.summaryRes?.let { stringResource(id = it) }.orEmpty()
                SettingsClickableItemCard(
                    title = stringResource(id = row.titleRes),
                    summary = summaryText,
                    shape = settingsSegmentedShape(index = index, count = appearanceRows.size),
                    containerColor = itemColor,
                    onClick = row.onClick
                )
            }
        }
    }

    UserInterfaceDialogs(
        uiState = uiState,
        dialogState = dialogState,
        formatSampleMoney = formatSampleMoney,
        onDismiss = onDismissDialog,
        onSaveCustomDigits = onSaveCustomDigits,
        onDateFormatSelected = onDateFormatSelected,
        onFirstDayOfWeekSelected = onFirstDayOfWeekSelected,
        onFirstDayOfMonthSelected = onFirstDayOfMonthSelected,
        onGroupTypeSelected = onGroupTypeSelected
    )
}

@Immutable
private data class AppearanceSettingItem(
    val key: String,
    val titleRes: Int,
    val summary: String?,
    val summaryRes: Int?,
    val onClick: () -> Unit
)

private val SettingsSingleShape = RoundedCornerShape(24.dp)
private val SettingsTopShape = RoundedCornerShape(
    topStart = 24.dp,
    topEnd = 24.dp,
    bottomStart = 6.dp,
    bottomEnd = 6.dp
)
private val SettingsMiddleShape = RoundedCornerShape(6.dp)
private val SettingsBottomShape = RoundedCornerShape(
    topStart = 6.dp,
    topEnd = 6.dp,
    bottomStart = 24.dp,
    bottomEnd = 24.dp
)

private fun settingsSegmentedShape(index: Int, count: Int): Shape {
    return when {
        count <= 1 -> SettingsSingleShape
        index == 0 -> SettingsTopShape
        index == count - 1 -> SettingsBottomShape
        else -> SettingsMiddleShape
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmallEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp)
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AppThemeModeCard(
    selectedMode: AppThemeMode,
    shape: Shape,
    containerColor: Color,
    onModeSelected: (AppThemeMode) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(id = R.string.setting_title_ui_app_theme),
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(id = R.string.setting_summary_ui_app_theme),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("theme_mode_segmented_row")
            ) {
                val modes = AppThemeMode.entries
                modes.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = selectedMode == mode,
                        onClick = { onModeSelected(mode) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier.testTag("theme_mode_${mode.storageKey}"),
                        label = {
                            Text(
                                text = stringResource(id = mode.labelRes),
                                style = if (selectedMode == mode) {
                                    MaterialTheme.typography.labelMediumEmphasized
                                } else {
                                    MaterialTheme.typography.labelMedium
                                },
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DynamicColorToggleCard(
    checked: Boolean,
    shape: Shape,
    containerColor: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Switch) { onCheckedChange(!checked) }
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("dynamic_color_row"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.setting_title_ui_dynamic_color),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(id = R.string.setting_summary_ui_dynamic_color),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = null,
                modifier = Modifier.testTag("dynamic_color_switch")
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DynamicPaletteStyleCard(
    selectedStyle: DynamicPaletteStyle,
    shape: Shape,
    containerColor: Color,
    onStyleSelected: (DynamicPaletteStyle) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(id = R.string.setting_title_ui_palette_style),
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(id = R.string.setting_summary_ui_palette_style),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dynamic_palette_style_segmented_row")
            ) {
                val styles = DynamicPaletteStyle.entries
                styles.forEachIndexed { index, style ->
                    SegmentedButton(
                        selected = selectedStyle == style,
                        onClick = { onStyleSelected(style) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = styles.size),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        modifier = Modifier.testTag("palette_style_${style.storageKey}"),
                        label = {
                            Text(
                                text = stringResource(id = style.labelRes),
                                style = if (selectedStyle == style) {
                                    MaterialTheme.typography.labelMediumEmphasized
                                } else {
                                    MaterialTheme.typography.labelMedium
                                },
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SemanticColorsPreviewCard(
    shape: Shape,
    containerColor: Color
) {
    val semanticColors = LocalCashLedgerColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(id = R.string.setting_title_ui_semantic_colors),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(id = R.string.setting_summary_ui_semantic_colors),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SemanticColorChip(
                    label = stringResource(id = R.string.setting_label_ui_income_sample),
                    sampleText = "+ 1,250.00",
                    accentColor = semanticColors.incomeColor,
                    surfaceColor = containerColor,
                    modifier = Modifier.weight(1f)
                )
                SemanticColorChip(
                    label = stringResource(id = R.string.setting_label_ui_expense_sample),
                    sampleText = "- 420.00",
                    accentColor = semanticColors.expenseColor,
                    surfaceColor = containerColor,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SemanticColorChip(
    label: String,
    sampleText: String,
    accentColor: Color,
    surfaceColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(surfaceColor)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = sampleText,
            fontFamily = GoogleSansCodeFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = accentColor,
            maxLines = 1
        )
    }
}

@Composable
private fun SettingsClickableItemCard(
    title: String,
    summary: String,
    shape: Shape,
    containerColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (summary.isNotBlank()) {
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun UserInterfaceDialogs(
    uiState: UserInterfaceSettingsUiState,
    dialogState: UserInterfaceDialogState,
    formatSampleMoney: (CustomDigitsConfig) -> String,
    onDismiss: () -> Unit,
    onSaveCustomDigits: (CustomDigitsConfig) -> Unit,
    onDateFormatSelected: (Int) -> Unit,
    onFirstDayOfWeekSelected: (Int) -> Unit,
    onFirstDayOfMonthSelected: (Int) -> Unit,
    onGroupTypeSelected: (Int) -> Unit
) {
    when (dialogState) {
        UserInterfaceDialogState.None -> Unit
        UserInterfaceDialogState.CustomDigits -> {
            CustomDigitsDialog(
                initialConfig = uiState.customDigitsConfig,
                formatSampleMoney = formatSampleMoney,
                onDismiss = onDismiss,
                onConfirm = onSaveCustomDigits
            )
        }
        UserInterfaceDialogState.DateFormat -> {
            SingleChoiceSelectionDialog(
                title = stringResource(id = R.string.setting_title_ui_date_format),
                options = uiState.dateFormatOptions,
                selectedValue = uiState.dateFormatIndex.toString(),
                onDismiss = onDismiss,
                onSelect = { value ->
                    value.toIntOrNull()?.let(onDateFormatSelected)
                }
            )
        }
        UserInterfaceDialogState.FirstDayOfWeek -> {
            SingleChoiceSelectionDialog(
                title = stringResource(id = R.string.setting_title_ui_first_day_week),
                options = uiState.firstDayOfWeekOptions,
                selectedValue = uiState.firstDayOfWeek.toString(),
                onDismiss = onDismiss,
                onSelect = { value ->
                    value.toIntOrNull()?.let(onFirstDayOfWeekSelected)
                }
            )
        }
        UserInterfaceDialogState.FirstDayOfMonth -> {
            SingleChoiceSelectionDialog(
                title = stringResource(id = R.string.setting_title_ui_first_day_month),
                options = uiState.firstDayOfMonthOptions,
                selectedValue = uiState.firstDayOfMonth.toString(),
                onDismiss = onDismiss,
                onSelect = { value ->
                    value.toIntOrNull()?.let(onFirstDayOfMonthSelected)
                }
            )
        }
        UserInterfaceDialogState.GroupType -> {
            SingleChoiceSelectionDialog(
                title = stringResource(id = R.string.setting_title_ui_group_type),
                options = uiState.groupTypeOptions,
                selectedValue = uiState.groupType.toString(),
                onDismiss = onDismiss,
                onSelect = { value ->
                    value.toIntOrNull()?.let(onGroupTypeSelected)
                }
            )
        }
        UserInterfaceDialogState.TimeSettingsUnavailable -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(text = stringResource(id = R.string.title_error)) },
                text = { Text(text = stringResource(id = R.string.message_error_activity_not_found)) },
                confirmButton = {
                    TextButton(onClick = onDismiss) {
                        Text(text = stringResource(id = android.R.string.ok))
                    }
                }
            )
        }
    }
}

@Composable
private fun SingleChoiceSelectionDialog(
    title: String,
    options: List<SelectionOption>,
    selectedValue: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
            ) {
                itemsIndexed(
                    items = options,
                    key = { _, option -> option.value }
                ) { _, option ->
                    val isSelected = option.value == selectedValue
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.RadioButton) {
                                onSelect(option.value)
                                onDismiss()
                            }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = null
                        )
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(id = android.R.string.cancel))
            }
        }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CustomDigitsDialog(
    initialConfig: CustomDigitsConfig,
    formatSampleMoney: (CustomDigitsConfig) -> String,
    onDismiss: () -> Unit,
    onConfirm: (CustomDigitsConfig) -> Unit
) {
    var config by remember(initialConfig) { mutableStateOf(initialConfig) }
    val formattedPreview = remember(config) { formatSampleMoney(config) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        title = {
            Text(
                text = stringResource(id = R.string.setting_title_ui_custom_digits),
                style = MaterialTheme.typography.titleLargeEmphasized
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = formattedPreview,
                        fontFamily = GoogleSansCodeFontFamily,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    )
                }

                DialogSwitchRow(
                    label = stringResource(id = R.string.hint_show_currency_symbol),
                    checked = config.currencyEnabled,
                    onCheckedChange = { checked ->
                        config = config.copy(currencyEnabled = checked)
                    }
                )
                DialogSwitchRow(
                    label = stringResource(id = R.string.hint_group_digits),
                    checked = config.groupDigitsEnabled,
                    onCheckedChange = { checked ->
                        config = config.copy(groupDigitsEnabled = checked)
                    }
                )
                DialogSwitchRow(
                    label = stringResource(id = R.string.hint_round_decimals),
                    checked = config.roundDecimalsEnabled,
                    onCheckedChange = { checked ->
                        config = config.copy(roundDecimalsEnabled = checked)
                    }
                )
                DialogSwitchRow(
                    label = stringResource(id = R.string.hint_show_always_plus_minus),
                    checked = config.showPlusMinusEnabled,
                    onCheckedChange = { checked ->
                        config = config.copy(showPlusMinusEnabled = checked)
                    }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(config)
                    onDismiss()
                },
                shapes = ButtonDefaults.shapes()
            ) {
                Text(
                    text = stringResource(id = android.R.string.ok),
                    style = MaterialTheme.typography.labelLargeEmphasized
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                shapes = ButtonDefaults.shapes()
            ) {
                Text(text = stringResource(id = android.R.string.cancel))
            }
        }
    )
}

@Composable
private fun DialogSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Switch) { onCheckedChange(!checked) }
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = null
        )
    }
}
