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

import android.app.Activity
import android.content.ContentUris
import android.content.ContentValues
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Category
import com.oriondev.moneywallet.model.Icon as MoneyWalletIcon
import com.oriondev.moneywallet.picker.CategoryPicker
import com.oriondev.moneywallet.picker.IconPicker
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.database.SQLiteDataException
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity.Mode
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.screen.CategoryAvatar
import com.oriondev.moneywallet.ui.screen.components.ExpressiveCenteredColumnBody
import com.oriondev.moneywallet.ui.screen.components.ExpressiveListRowCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSectionHeader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveShapeBadge
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSwitchRowCard
import com.oriondev.moneywallet.ui.screen.components.expressivePressScale
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.ui.view.theme.ThemedDialog
import com.oriondev.moneywallet.utils.IconLoader

/**
 * Pure Jetpack Compose Material Design 3 Expressive screen for creating and editing categories.
 */
class NewEditCategoryActivity :
    ThemedActivity(),
    IconPicker.Controller,
    CategoryPicker.Controller {

    private var mMode: Mode = Mode.NEW_ITEM
    private var mItemId: Long = 0L

    private var mIconPicker: IconPicker? = null
    private var mCategoryPicker: CategoryPicker? = null

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)
    private var mTitle by mutableStateOf("")
    private var mName by mutableStateOf("")
    private var mNameError by mutableStateOf<String?>(null)
    private var mIcon by mutableStateOf<MoneyWalletIcon?>(null)
    private var mCategoryType by mutableStateOf(Contract.CategoryType.INCOME)
    private var mParentName by mutableStateOf("")
    private var mParentIcon by mutableStateOf<MoneyWalletIcon?>(null)
    private var mShowReport by mutableStateOf(true)
    private var mIsSystemCategory by mutableStateOf(false)

    internal val nameFieldText: String get() = mName
    internal val categoryTypeValue: Contract.CategoryType get() = mCategoryType
    internal val parentCategoryName: String get() = mParentName
    internal val isShowReportChecked: Boolean get() = mShowReport

    internal fun triggerSave() {
        onSaveChanges(mMode)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        parseIntentModeAndId()
        mTheme = ThemeEngine.getTheme()
        mTitle = getString(
            when (mMode) {
                Mode.NEW_ITEM -> R.string.title_activity_new_category
                Mode.EDIT_ITEM -> R.string.title_activity_edit_category
            }
        )

        var initialIcon: MoneyWalletIcon? = null
        var initialParent: Category? = null

        if (savedInstanceState == null) {
            if (mMode == Mode.EDIT_ITEM) {
                val loaded = loadCategoryForEdit(mItemId)
                initialIcon = loaded.first
                initialParent = loaded.second
            } else {
                val requestedType = readRequestedType() ?: Contract.CategoryType.INCOME
                mCategoryType = requestedType
            }
        } else {
            mName = savedInstanceState.getString(SS_NAME, "")
            mShowReport = savedInstanceState.getBoolean(SS_SHOW_REPORT, true)
            mIsSystemCategory = savedInstanceState.getBoolean(SS_SYSTEM_CATEGORY, false)
            val savedTypeOrdinal = savedInstanceState.getInt(SS_TYPE_ORDINAL, Contract.CategoryType.INCOME.ordinal)
            mCategoryType = Contract.CategoryType.entries.getOrElse(savedTypeOrdinal) { Contract.CategoryType.INCOME }
        }

        val iconPicker = IconPicker.createPicker(supportFragmentManager, TAG_ICON_PICKER, initialIcon)
        mIconPicker = iconPicker
        mCategoryPicker = CategoryPicker.createPicker(supportFragmentManager, TAG_CATEGORY_PICKER, initialParent)
        iconPicker.updateNameText(mName)

        setContent {
            CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                NewEditCategoryScreen(
                    title = mTitle,
                    isDark = mTheme.isDark,
                    name = mName,
                    nameError = mNameError,
                    icon = mIcon,
                    categoryType = mCategoryType,
                    parentName = mParentName,
                    parentIcon = mParentIcon,
                    showReport = mShowReport,
                    isSystemCategory = mIsSystemCategory,
                    onNavigateBack = { finish() },
                    onSaveClick = { onSaveChanges(mMode) },
                    onIconClick = { mIconPicker?.showPicker() },
                    onNameChange = { updated ->
                        mName = updated
                        if (updated.isNotBlank()) {
                            mNameError = null
                        }
                        mIconPicker?.updateNameText(updated)
                    },
                    onTypeSelected = { selectedType ->
                        selectCategoryType(selectedType)
                    },
                    onParentClick = {
                        mCategoryPicker?.showParentPicker(mItemId, mCategoryType)
                    },
                    onClearParentClick = {
                        mCategoryPicker?.setCategory(null)
                    },
                    onShowReportChange = { mShowReport = it }
                )
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(SS_SYSTEM_CATEGORY, mIsSystemCategory)
        outState.putString(SS_NAME, mName)
        outState.putBoolean(SS_SHOW_REPORT, mShowReport)
        outState.putInt(SS_TYPE_ORDINAL, mCategoryType.ordinal)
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

    @Suppress("DEPRECATION")
    private fun parseIntentModeAndId() {
        val extraMode = intent.getSerializableExtra(NewEditItemActivity.MODE) as? Mode
        mMode = extraMode ?: Mode.NEW_ITEM
        mItemId = intent.getLongExtra(NewEditItemActivity.ID, 0L)
    }

    private fun readRequestedType(): Contract.CategoryType? {
        val callerIntent = intent ?: return null
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            callerIntent.getSerializableExtra(TYPE, Contract.CategoryType::class.java)
        } else {
            @Suppress("DEPRECATION")
            callerIntent.getSerializableExtra(TYPE) as? Contract.CategoryType
        }
    }

    private fun loadCategoryForEdit(id: Long): Pair<MoneyWalletIcon?, Category?> {
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_CATEGORIES, id)
        val projection = arrayOf(
            Contract.Category.NAME,
            Contract.Category.ICON,
            Contract.Category.PARENT,
            Contract.Category.PARENT_NAME,
            Contract.Category.PARENT_ICON,
            Contract.Category.PARENT_TYPE,
            Contract.Category.TYPE,
            Contract.Category.SHOW_REPORT
        )
        var icon: MoneyWalletIcon? = null
        var parentCategory: Category? = null
        contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                mName = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Category.NAME)).orEmpty()
                icon = IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Category.ICON)))
                val parentIdx = cursor.getColumnIndexOrThrow(Contract.Category.PARENT)
                if (!cursor.isNull(parentIdx)) {
                    parentCategory = Category(
                        cursor.getLong(parentIdx),
                        cursor.getString(cursor.getColumnIndexOrThrow(Contract.Category.PARENT_NAME)),
                        IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Category.PARENT_ICON))),
                        Contract.CategoryType.fromValue(
                            cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Category.PARENT_TYPE))
                        ) ?: Contract.CategoryType.EXPENSE
                    )
                }
                val loadedType = Contract.CategoryType.fromValue(
                    cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Category.TYPE))
                ) ?: Contract.CategoryType.EXPENSE
                mCategoryType = loadedType
                mShowReport = cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Category.SHOW_REPORT)) == 1
                mIsSystemCategory = loadedType == Contract.CategoryType.SYSTEM
            }
        }
        return icon to parentCategory
    }

    private fun selectCategoryType(type: Contract.CategoryType) {
        mCategoryType = type
        val parent = mCategoryPicker?.currentCategory
        if (parent != null && parent.type != type) {
            mCategoryPicker?.setCategory(null)
        }
    }

    private fun validate(): Boolean {
        if (mName.isBlank()) {
            mNameError = getString(R.string.error_input_name_not_valid)
            return false
        }
        mNameError = null
        val parent = mCategoryPicker?.currentCategory
        return mIsSystemCategory || parent == null || parent.type == mCategoryType
    }

    private fun onSaveChanges(mode: Mode) {
        if (!validate()) {
            return
        }
        val contentValues = ContentValues().apply {
            put(Contract.Category.NAME, mName)
            put(Contract.Category.ICON, mIconPicker?.currentIcon?.toString() ?: "")
            if (!mIsSystemCategory) {
                val parentId = if (mCategoryPicker?.isSelected == true) {
                    mCategoryPicker?.currentCategory?.id
                } else {
                    null
                }
                put(Contract.Category.PARENT, parentId)
                put(Contract.Category.TYPE, mCategoryType.value)
            }
            put(Contract.Category.SHOW_REPORT, mShowReport)
        }
        try {
            when (mode) {
                Mode.NEW_ITEM -> {
                    contentResolver.insert(DataContentProvider.CONTENT_CATEGORIES, contentValues)
                }
                Mode.EDIT_ITEM -> {
                    val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_CATEGORIES, mItemId)
                    contentResolver.update(uri, contentValues, null, null)
                }
            }
            setResult(Activity.RESULT_OK)
            finish()
        } catch (e: SQLiteDataException) {
            val contentRes = resolveSaveErrorRes(mode, e.errorCode)
            if (contentRes != 0) {
                ThemedDialog.buildMaterialDialog(this)
                    .setTitle(R.string.title_error)
                    .setMessage(contentRes)
                    .setPositiveButton(android.R.string.ok, null)
                    .show()
            }
        }
    }

    private fun resolveSaveErrorRes(mode: Mode, errorCode: Int): Int {
        return when {
            errorCode == Contract.ErrorCode.CATEGORY_HIERARCHY_NOT_SUPPORTED && mode == Mode.NEW_ITEM -> {
                R.string.message_error_insert_category_deep_hierarchy
            }
            errorCode == Contract.ErrorCode.CATEGORY_HIERARCHY_NOT_SUPPORTED && mode == Mode.EDIT_ITEM -> {
                R.string.message_error_update_category_deep_hierarchy
            }
            errorCode == Contract.ErrorCode.CATEGORY_NOT_CONSISTENT && mode == Mode.NEW_ITEM -> {
                R.string.message_error_insert_category_not_consistent
            }
            errorCode == Contract.ErrorCode.CATEGORY_NOT_CONSISTENT && mode == Mode.EDIT_ITEM -> {
                R.string.message_error_update_category_not_consistent
            }
            errorCode == Contract.ErrorCode.CATEGORY_IN_USE -> {
                R.string.message_error_update_category_type_in_split
            }
            else -> 0
        }
    }

    override fun onIconChanged(tag: String?, icon: MoneyWalletIcon?) {
        mIcon = icon
    }

    override fun onCategoryChanged(tag: String?, category: Category?) {
        if (category != null) {
            mParentName = category.name.orEmpty()
            mParentIcon = category.icon
            val parentType = category.type
            if (parentType != null && parentType != mCategoryType && !mIsSystemCategory) {
                mCategoryType = parentType
            }
        } else {
            mParentName = ""
            mParentIcon = null
        }
    }

    companion object {
        const val TYPE = "NewEditCategoryActivity::Type"

        private const val TAG_ICON_PICKER = "NewEditCategoryActivity::Tag::IconPicker"
        private const val TAG_CATEGORY_PICKER = "NewEditCategoryActivity::Tag::CategoryPicker"

        private const val SS_SYSTEM_CATEGORY = "NewEditCategoryActivity::SavedState::IsSystemCategory"
        private const val SS_NAME = "NewEditCategoryActivity::SavedState::Name"
        private const val SS_SHOW_REPORT = "NewEditCategoryActivity::SavedState::ShowReport"
        private const val SS_TYPE_ORDINAL = "NewEditCategoryActivity::SavedState::TypeOrdinal"
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NewEditCategoryScreen(
    title: String,
    isDark: Boolean,
    name: String,
    nameError: String?,
    icon: MoneyWalletIcon?,
    categoryType: Contract.CategoryType,
    parentName: String,
    parentIcon: MoneyWalletIcon?,
    showReport: Boolean,
    isSystemCategory: Boolean,
    onNavigateBack: () -> Unit,
    onSaveClick: () -> Unit,
    onIconClick: () -> Unit,
    onNameChange: (String) -> Unit,
    onTypeSelected: (Contract.CategoryType) -> Unit,
    onParentClick: () -> Unit,
    onClearParentClick: () -> Unit,
    onShowReportChange: (Boolean) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val itemSurface = segmentedListItemColor(colorScheme, isDark)
    val heroContainer = if (categoryType == Contract.CategoryType.INCOME) {
        colorScheme.primaryContainer
    } else {
        colorScheme.secondaryContainer
    }
    val onHeroContainer = if (categoryType == Contract.CategoryType.INCOME) {
        colorScheme.onPrimaryContainer
    } else {
        colorScheme.onSecondaryContainer
    }

    ExpressiveScaffold(
        title = title,
        isDark = isDark,
        onNavigateBack = onNavigateBack,
        actions = {
            Button(
                onClick = onSaveClick,
                shapes = ButtonDefaults.shapes(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                modifier = Modifier.padding(end = 8.dp)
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
                // Hero card with expressive avatar + category name input
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = heroContainer,
                    modifier = Modifier.fillMaxWidth()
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
                                        text = name.ifBlank { stringResource(id = R.string.hint_name) },
                                        style = MaterialTheme.typography.titleLargeEmphasized,
                                        fontWeight = FontWeight.SemiBold,
                                        color = onHeroContainer
                                    )
                                    Text(
                                        text = stringResource(id = R.string.bottom_sheet_icon_picker_action_change_icon),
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
                                    label = { Text(text = stringResource(id = R.string.hint_name)) },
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
                                )
                            }
                        }
                    }
                }

                if (!isSystemCategory) {
                    ExpressiveSectionHeader(title = stringResource(id = R.string.hint_category))
                    val types = listOf(
                        Contract.CategoryType.INCOME to stringResource(id = R.string.hint_income),
                        Contract.CategoryType.EXPENSE to stringResource(id = R.string.hint_expense)
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        types.forEachIndexed { index, (type, label) ->
                            SegmentedButton(
                                selected = categoryType == type,
                                onClick = { onTypeSelected(type) },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = types.size),
                                label = { Text(text = label, maxLines = 1) }
                            )
                        }
                    }
                }

                ExpressiveSectionHeader(title = stringResource(id = R.string.title_fragment_item_category))
                val optionCount = if (isSystemCategory) 1 else 2
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (!isSystemCategory) {
                        ExpressiveListRowCard(
                            title = parentName.ifBlank { stringResource(id = R.string.hint_parent_category) },
                            subtitle = if (parentName.isNotBlank()) stringResource(id = R.string.hint_parent_category) else null,
                            shape = expressiveSegmentedShape(0, optionCount),
                            containerColor = itemSurface,
                            leadingContent = {
                                if (parentIcon != null) {
                                    CategoryAvatar(
                                        icon = parentIcon,
                                        size = 40.dp,
                                        containerSurface = itemSurface,
                                        isDarkSurface = isDark
                                    )
                                } else {
                                    ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_table_large_24dp)
                                }
                            },
                            trailingContent = if (parentName.isNotBlank()) {
                                {
                                    FilledTonalIconButton(
                                        onClick = onClearParentClick,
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
                            onClick = onParentClick
                        )
                    }
                    ExpressiveSwitchRowCard(
                        title = stringResource(id = R.string.hint_show_category_report),
                        checked = showReport,
                        onCheckedChange = onShowReportChange,
                        shape = expressiveSegmentedShape(optionCount - 1, optionCount),
                        containerColor = itemSurface,
                        leadingContent = {
                            ExpressiveShapeBadge(index = 2, iconRes = R.drawable.ic_equalizer_24dp)
                        }
                    )
                }
            }
        }
    }
}
