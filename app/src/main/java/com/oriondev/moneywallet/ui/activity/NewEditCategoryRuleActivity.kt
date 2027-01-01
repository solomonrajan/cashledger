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

import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Category
import com.oriondev.moneywallet.picker.CategoryPicker
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity.Mode
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.screen.CategoryAvatar
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEditorPickerRow
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEditorScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEditorTextFieldCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSectionHeader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveShapeBadge
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.IconLoader

/**
 * Pure Jetpack Compose Material Design 3 Expressive screen for creating and editing category rules.
 */
class NewEditCategoryRuleActivity : ThemedActivity(), CategoryPicker.Controller {

    private var mMode: Mode = Mode.NEW_ITEM
    private var mItemId: Long = -1L
    private var mCategoryPicker: CategoryPicker? = null

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    private var mPattern by mutableStateOf("")
    private var mPatternError by mutableStateOf<String?>(null)
    private var mCategory by mutableStateOf<Category?>(null)
    private var mCategoryError by mutableStateOf<String?>(null)

    override fun getColorBehindStatusBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }

    override fun onThemeChanged(theme: ITheme) {
        super.onThemeChanged(theme)
        mTheme = theme
        mThemeVersion++
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        readIntentExtras()
        var initialCategory: Category? = null
        if (savedInstanceState == null && mMode == Mode.EDIT_ITEM) {
            val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_CATEGORY_RULES, mItemId)
            val projection = arrayOf(
                Contract.CategoryRule.PATTERN,
                Contract.CategoryRule.CATEGORY_ID
            )
            contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    mPattern = cursor.getString(cursor.getColumnIndexOrThrow(Contract.CategoryRule.PATTERN)).orEmpty()
                    initialCategory = readCategory(
                        contentResolver,
                        cursor.getLong(cursor.getColumnIndexOrThrow(Contract.CategoryRule.CATEGORY_ID))
                    )
                }
            }
        } else if (savedInstanceState != null) {
            mPattern = savedInstanceState.getString(SS_PATTERN).orEmpty()
        }
        mCategory = initialCategory
        mCategoryPicker = CategoryPicker.createPicker(supportFragmentManager, TAG_CATEGORY_PICKER, initialCategory)

        val titleRes = if (mMode == Mode.NEW_ITEM) {
            R.string.title_activity_new_category_rule
        } else {
            R.string.title_activity_edit_category_rule
        }

        setContent {
            val isDark = mTheme.isDark
            CashLedgerTheme(darkTheme = isDark) {
                val itemSurface = segmentedListItemColor(MaterialTheme.colorScheme, isDark)
                ExpressiveEditorScaffold(
                    title = stringResource(id = titleRes),
                    isDark = isDark,
                    onNavigateBack = { finish() },
                    onSaveClick = ::onSaveChanges
                ) {
                    ExpressiveSectionHeader(title = stringResource(id = R.string.title_activity_category_rule_list))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ExpressiveEditorTextFieldCard(
                            value = mPattern,
                            onValueChange = { value ->
                                mPattern = value
                                if (mPatternError != null && value.isNotBlank()) {
                                    mPatternError = null
                                }
                            },
                            label = stringResource(id = R.string.hint_category_rule_pattern),
                            errorText = mPatternError,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            shape = expressiveSegmentedShape(0, 2),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_search_black_24dp)
                            }
                        )
                        ExpressiveEditorPickerRow(
                            title = mCategory?.name ?: stringResource(id = R.string.hint_category),
                            subtitle = if (mCategory != null) stringResource(id = R.string.hint_category) else null,
                            errorText = mCategoryError,
                            shape = expressiveSegmentedShape(1, 2),
                            containerColor = itemSurface,
                            leadingContent = {
                                val selected = mCategory
                                if (selected?.icon != null) {
                                    CategoryAvatar(
                                        icon = selected.icon,
                                        size = 40.dp,
                                        containerSurface = itemSurface,
                                        isDarkSurface = isDark
                                    )
                                } else {
                                    ExpressiveShapeBadge(index = 1, iconRes = R.drawable.ic_table_large_24dp)
                                }
                            },
                            onClick = { mCategoryPicker?.showPicker() }
                        )
                    }
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(SS_PATTERN, mPattern)
    }

    private fun readIntentExtras() {
        val callerIntent = intent ?: return
        val modeExtra = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            callerIntent.getSerializableExtra(NewEditItemActivity.MODE, Mode::class.java)
        } else {
            @Suppress("DEPRECATION")
            callerIntent.getSerializableExtra(NewEditItemActivity.MODE) as? Mode
        }
        if (modeExtra == Mode.EDIT_ITEM) {
            mMode = Mode.EDIT_ITEM
            mItemId = callerIntent.getLongExtra(NewEditItemActivity.ID, 0L)
            if (mItemId <= 0L) {
                throw RuntimeException("Trying to edit an item with an invalid id")
            }
        } else {
            mMode = Mode.NEW_ITEM
            mItemId = -1L
        }
    }

    private fun onSaveChanges() {
        var valid = true
        if (mPattern.isBlank()) {
            mPatternError = getString(R.string.error_input_pattern_not_valid)
            valid = false
        } else {
            mPatternError = null
        }
        val currentCategory = mCategoryPicker?.currentCategory
        if (currentCategory == null) {
            mCategoryError = getString(R.string.error_input_missing_category)
            valid = false
        } else {
            mCategoryError = null
        }
        if (!valid || currentCategory == null) {
            return
        }

        val contentValues = ContentValues().apply {
            put(Contract.CategoryRule.PATTERN, mPattern.trim())
            put(Contract.CategoryRule.CATEGORY_ID, currentCategory.id)
        }
        when (mMode) {
            Mode.NEW_ITEM -> {
                contentResolver.insert(DataContentProvider.CONTENT_CATEGORY_RULES, contentValues)
            }
            Mode.EDIT_ITEM -> {
                val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_CATEGORY_RULES, mItemId)
                contentResolver.update(uri, contentValues, null, null)
            }
        }
        setResult(RESULT_OK)
        finish()
    }

    override fun onCategoryChanged(tag: String?, category: Category?) {
        mCategory = category
        if (category != null) {
            mCategoryError = null
        }
    }

    companion object {
        private const val TAG_CATEGORY_PICKER = "NewEditCategoryRuleActivity::Tag::CategoryPicker"
        private const val SS_PATTERN = "NewEditCategoryRuleActivity::State::Pattern"

        @JvmStatic
        private fun readCategory(contentResolver: ContentResolver, categoryId: Long): Category? {
            val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_CATEGORIES, categoryId)
            val projection = arrayOf(
                Contract.Category.ID,
                Contract.Category.NAME,
                Contract.Category.ICON,
                Contract.Category.TYPE,
                Contract.Category.TAG
            )
            return contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    Category(
                        cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Category.ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(Contract.Category.NAME)),
                        IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Category.ICON))),
                        Contract.CategoryType.fromValue(cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Category.TYPE)))
                            ?: Contract.CategoryType.EXPENSE,
                        cursor.getString(cursor.getColumnIndexOrThrow(Contract.Category.TAG))
                    )
                } else {
                    null
                }
            }
        }
    }
}
