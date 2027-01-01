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

import android.content.ContentUris
import android.content.ContentValues
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Icon as MoneyWalletIcon
import com.oriondev.moneywallet.picker.IconPicker
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity.Mode
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEditorScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEditorTextFieldCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveHeroIconNameCard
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
 * Pure Jetpack Compose Material Design 3 Expressive screen for creating and editing people.
 */
class NewEditPersonActivity : ThemedActivity(), IconPicker.Controller {

    private var mMode: Mode = Mode.NEW_ITEM
    private var mItemId: Long = -1L
    private var mIconPicker: IconPicker? = null

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    private var mName by mutableStateOf("")
    private var mNameError by mutableStateOf<String?>(null)
    private var mIcon by mutableStateOf<MoneyWalletIcon?>(null)
    private var mNote by mutableStateOf("")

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
        var initialIcon: MoneyWalletIcon? = null
        if (savedInstanceState == null && mMode == Mode.EDIT_ITEM) {
            val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_PEOPLE, mItemId)
            val projection = arrayOf(
                Contract.Person.ID,
                Contract.Person.NAME,
                Contract.Person.ICON,
                Contract.Person.NOTE
            )
            contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    mName = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Person.NAME)).orEmpty()
                    initialIcon = IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Person.ICON)))
                    mNote = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Person.NOTE)).orEmpty()
                }
            }
        } else if (savedInstanceState != null) {
            mName = savedInstanceState.getString(SS_NAME).orEmpty()
            mNote = savedInstanceState.getString(SS_NOTE).orEmpty()
        }
        mIcon = initialIcon
        val picker = IconPicker.createPicker(supportFragmentManager, TAG_ICON_PICKER, initialIcon)
        mIconPicker = picker
        picker.updateNameText(mName)

        val titleRes = if (mMode == Mode.NEW_ITEM) {
            R.string.title_activity_new_person
        } else {
            R.string.title_activity_edit_person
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
                    ExpressiveHeroIconNameCard(
                        icon = mIcon,
                        name = mName,
                        nameError = mNameError,
                        nameLabel = stringResource(id = R.string.hint_name),
                        onIconClick = { mIconPicker?.showPicker() },
                        onNameChange = { value ->
                            mName = value
                            if (mNameError != null && value.isNotBlank()) {
                                mNameError = null
                            }
                            mIconPicker?.updateNameText(value)
                        },
                        isDark = isDark
                    )
                    ExpressiveSectionHeader(title = stringResource(id = R.string.title_fragment_item_person))
                    ExpressiveEditorTextFieldCard(
                        value = mNote,
                        onValueChange = { mNote = it },
                        label = stringResource(id = R.string.hint_note),
                        singleLine = false,
                        minLines = 3,
                        maxLines = 6,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        shape = expressiveSegmentedShape(0, 1),
                        containerColor = itemSurface,
                        leadingContent = {
                            ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_mode_edit_black_24dp)
                        }
                    )
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(SS_NAME, mName)
        outState.putString(SS_NOTE, mNote)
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
        if (mName.isBlank()) {
            mNameError = getString(R.string.error_input_name_not_valid)
            return
        }
        mNameError = null
        val contentValues = ContentValues().apply {
            put(Contract.Person.NAME, mName.trim())
            put(Contract.Person.ICON, mIconPicker?.currentIcon?.toString().orEmpty())
            put(Contract.Person.NOTE, mNote)
        }
        when (mMode) {
            Mode.NEW_ITEM -> {
                contentResolver.insert(DataContentProvider.CONTENT_PEOPLE, contentValues)
            }
            Mode.EDIT_ITEM -> {
                val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_PEOPLE, mItemId)
                contentResolver.update(uri, contentValues, null, null)
            }
        }
        setResult(RESULT_OK)
        finish()
    }

    override fun onIconChanged(tag: String?, icon: MoneyWalletIcon?) {
        mIcon = icon
    }

    companion object {
        private const val TAG_ICON_PICKER = "NewEditPersonActivity::Tag::IconPicker"
        private const val SS_NAME = "NewEditPersonActivity::State::Name"
        private const val SS_NOTE = "NewEditPersonActivity::State::Note"
    }
}
