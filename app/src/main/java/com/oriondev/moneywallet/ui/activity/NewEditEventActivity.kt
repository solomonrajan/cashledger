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
import com.oriondev.moneywallet.model.Icon as MoneyWalletIcon
import com.oriondev.moneywallet.picker.DateTimePicker
import com.oriondev.moneywallet.picker.IconPicker
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity.Mode
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEditorPickerRow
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
import com.oriondev.moneywallet.utils.DateFormatter
import com.oriondev.moneywallet.utils.DateUtils
import com.oriondev.moneywallet.utils.IconLoader
import java.util.Calendar
import java.util.Date

/**
 * Pure Jetpack Compose Material Design 3 Expressive screen for creating and editing events.
 */
class NewEditEventActivity :
    ThemedActivity(),
    IconPicker.Controller,
    DateTimePicker.Controller {

    private var mMode: Mode = Mode.NEW_ITEM
    private var mItemId: Long = -1L

    private var mIconPicker: IconPicker? = null
    private var mStartDatePicker: DateTimePicker? = null
    private var mEndDatePicker: DateTimePicker? = null

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    private var mName by mutableStateOf("")
    private var mNameError by mutableStateOf<String?>(null)
    private var mIcon by mutableStateOf<MoneyWalletIcon?>(null)
    private var mStartDate by mutableStateOf<Date?>(null)
    private var mStartDateError by mutableStateOf<String?>(null)
    private var mEndDate by mutableStateOf<Date?>(null)
    private var mEndDateError by mutableStateOf<String?>(null)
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
        val calendar = Calendar.getInstance()
        var initialStart: Date? = calendar.time
        var initialEnd: Date? = DateUtils.addMonths(calendar, 1)

        if (savedInstanceState == null && mMode == Mode.EDIT_ITEM) {
            val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_EVENTS, mItemId)
            val projection = arrayOf(
                Contract.Event.NAME,
                Contract.Event.ICON,
                Contract.Event.START_DATE,
                Contract.Event.END_DATE,
                Contract.Event.NOTE
            )
            contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    mName = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Event.NAME)).orEmpty()
                    initialIcon = IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Event.ICON)))
                    initialStart = DateUtils.getDateFromSQLDateString(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Event.START_DATE)))
                    initialEnd = DateUtils.getDateFromSQLDateString(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Event.END_DATE)))
                    mNote = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Event.NOTE)).orEmpty()
                }
            }
        } else if (savedInstanceState != null) {
            mName = savedInstanceState.getString(SS_NAME).orEmpty()
            mNote = savedInstanceState.getString(SS_NOTE).orEmpty()
        }

        mIcon = initialIcon
        mStartDate = initialStart
        mEndDate = initialEnd

        val fm = supportFragmentManager
        val iconPicker = IconPicker.createPicker(fm, TAG_ICON_PICKER, initialIcon)
        mIconPicker = iconPicker
        mStartDatePicker = DateTimePicker.createPicker(fm, TAG_START_DATE_PICKER, initialStart)
        mEndDatePicker = DateTimePicker.createPicker(fm, TAG_END_DATE_PICKER, initialEnd)
        iconPicker.updateNameText(mName)

        val titleRes = if (mMode == Mode.NEW_ITEM) {
            R.string.title_activity_new_event
        } else {
            R.string.title_activity_edit_event
        }

        setContent {
            val isDark = mTheme.isDark
            CashLedgerTheme(darkTheme = isDark) {
                val itemSurface = segmentedListItemColor(MaterialTheme.colorScheme, isDark)
                val startText = mStartDate?.let { DateFormatter.getFormattedDate(it) }.orEmpty()
                val endText = mEndDate?.let { DateFormatter.getFormattedDate(it) }.orEmpty()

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

                    ExpressiveSectionHeader(title = stringResource(id = R.string.title_fragment_item_event))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ExpressiveEditorPickerRow(
                            title = startText.ifBlank { stringResource(id = R.string.hint_start_date) },
                            subtitle = if (startText.isNotBlank()) stringResource(id = R.string.hint_start_date) else null,
                            errorText = mStartDateError,
                            shape = expressiveSegmentedShape(0, 3),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_date_range_black_24dp)
                            },
                            onClick = { mStartDatePicker?.showDatePicker() }
                        )
                        ExpressiveEditorPickerRow(
                            title = endText.ifBlank { stringResource(id = R.string.hint_end_date) },
                            subtitle = if (endText.isNotBlank()) stringResource(id = R.string.hint_end_date) else null,
                            errorText = mEndDateError,
                            shape = expressiveSegmentedShape(1, 3),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 1, iconRes = R.drawable.ic_event_24dp)
                            },
                            onClick = { mEndDatePicker?.showDatePicker() }
                        )
                        ExpressiveEditorTextFieldCard(
                            value = mNote,
                            onValueChange = { mNote = it },
                            label = stringResource(id = R.string.hint_note),
                            singleLine = false,
                            minLines = 2,
                            maxLines = 5,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                            shape = expressiveSegmentedShape(2, 3),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 2, iconRes = R.drawable.ic_mode_edit_black_24dp)
                            }
                        )
                    }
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
        var valid = true
        if (mName.isBlank()) {
            mNameError = getString(R.string.error_input_name_not_valid)
            valid = false
        } else {
            mNameError = null
        }
        val startDate = mStartDatePicker?.currentDateTime
        val endDate = mEndDatePicker?.currentDateTime
        mStartDateError = when {
            startDate == null -> {
                valid = false
                getString(R.string.error_input_missing_start_date)
            }
            endDate != null && startDate.time > endDate.time -> {
                valid = false
                getString(R.string.error_input_invalid_date_range)
            }
            else -> null
        }
        mEndDateError = if (endDate == null) {
            valid = false
            getString(R.string.error_input_missing_end_date)
        } else {
            null
        }
        if (!valid || startDate == null || endDate == null) {
            return
        }

        val contentValues = ContentValues().apply {
            put(Contract.Event.NAME, mName.trim())
            put(Contract.Event.ICON, mIconPicker?.currentIcon?.toString().orEmpty())
            put(Contract.Event.START_DATE, DateUtils.getSQLDateString(startDate))
            put(Contract.Event.END_DATE, DateUtils.getSQLDateString(endDate))
            put(Contract.Event.NOTE, mNote)
        }
        when (mMode) {
            Mode.NEW_ITEM -> {
                contentResolver.insert(DataContentProvider.CONTENT_EVENTS, contentValues)
            }
            Mode.EDIT_ITEM -> {
                val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_EVENTS, mItemId)
                contentResolver.update(uri, contentValues, null, null)
            }
        }
        setResult(Activity.RESULT_OK)
        finish()
    }

    override fun onIconChanged(tag: String?, icon: MoneyWalletIcon?) {
        mIcon = icon
    }

    override fun onDateTimeChanged(tag: String?, date: Date?) {
        when (tag) {
            TAG_START_DATE_PICKER -> {
                mStartDate = date
                if (date != null) {
                    mStartDateError = null
                }
            }
            TAG_END_DATE_PICKER -> {
                mEndDate = date
                if (date != null) {
                    mEndDateError = null
                }
            }
        }
    }

    companion object {
        private const val TAG_ICON_PICKER = "NewEditEventActivity::Tag::IconPicker"
        private const val TAG_START_DATE_PICKER = "NewEditEventActivity::Tag::StartDatePicker"
        private const val TAG_END_DATE_PICKER = "NewEditEventActivity::Tag::EndDatePicker"
        private const val SS_NAME = "NewEditEventActivity::State::Name"
        private const val SS_NOTE = "NewEditEventActivity::State::Note"
    }
}
