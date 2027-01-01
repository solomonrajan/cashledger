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
import android.content.ContentValues
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.TextUtils
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.CurrencyUnit
import com.oriondev.moneywallet.model.MoneyScale
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.database.SQLiteDataException
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.screen.components.ExpressiveConfirmDialog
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
import com.oriondev.moneywallet.utils.CurrencyManager

/**
 * Pure Jetpack Compose Material Design 3 Expressive screen for creating and editing currencies.
 */
class NewEditCurrencyActivity : ThemedActivity() {

    enum class Mode {
        NEW_ITEM,
        EDIT_ITEM
    }

    private var mMode: Mode = Mode.NEW_ITEM
    private var mIso: String? = null

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    private var mName by mutableStateOf("")
    private var mNameError by mutableStateOf<String?>(null)
    private var mIsoCode by mutableStateOf("")
    private var mIsoError by mutableStateOf<String?>(null)
    private var mSymbol by mutableStateOf("")
    private var mDecimals by mutableStateOf("")
    private var mDecimalsError by mutableStateOf<String?>(null)

    private var mShowDeleteDialog by mutableStateOf(false)
    private var mDeleteErrorMessage by mutableStateOf<String?>(null)
    private var mPendingDecimalRescale by mutableStateOf<PendingRescale?>(null)

    private data class PendingRescale(
        val uri: Uri,
        val contentValues: ContentValues,
        val message: String
    )

    override fun getColorBehindStatusBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }

    override fun onThemeChanged(theme: ITheme) {
        super.onThemeChanged(theme)
        mTheme = theme
        mThemeVersion++
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        readIntentExtras()
        val iso = mIso
        if (savedInstanceState == null && mMode == Mode.EDIT_ITEM && iso != null) {
            val uri = Uri.withAppendedPath(DataContentProvider.CONTENT_CURRENCIES, iso)
            val projections = arrayOf(
                Contract.Currency.NAME,
                Contract.Currency.ISO,
                Contract.Currency.SYMBOL,
                Contract.Currency.DECIMALS
            )
            contentResolver.query(uri, projections, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    mName = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Currency.NAME)).orEmpty()
                    mIsoCode = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Currency.ISO)).orEmpty()
                    mSymbol = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Currency.SYMBOL)).orEmpty()
                    mDecimals = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Currency.DECIMALS)).orEmpty()
                }
            }
        } else if (savedInstanceState != null) {
            mName = savedInstanceState.getString(SS_NAME).orEmpty()
            mIsoCode = savedInstanceState.getString(SS_ISO).orEmpty()
            mSymbol = savedInstanceState.getString(SS_SYMBOL).orEmpty()
            mDecimals = savedInstanceState.getString(SS_DECIMALS).orEmpty()
        }

        val titleRes = if (mMode == Mode.NEW_ITEM) {
            R.string.title_activity_new_currency
        } else {
            R.string.title_activity_edit_currency
        }

        setContent {
            val isDark = mTheme.isDark
            CashLedgerTheme(darkTheme = isDark) {
                val itemSurface = segmentedListItemColor(MaterialTheme.colorScheme, isDark)
                ExpressiveEditorScaffold(
                    title = stringResource(id = titleRes),
                    isDark = isDark,
                    onNavigateBack = { finish() },
                    onSaveClick = ::onSaveChanges,
                    extraActions = {
                        if (mMode == Mode.EDIT_ITEM) {
                            IconButton(
                                onClick = { mShowDeleteDialog = true },
                                shapes = IconButtonDefaults.shapes()
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_delete_black_24dp),
                                    contentDescription = stringResource(id = R.string.menu_action_delete_item)
                                )
                            }
                        }
                    }
                ) {
                    ExpressiveSectionHeader(title = stringResource(id = R.string.title_activity_currency_list))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ExpressiveEditorTextFieldCard(
                            value = mName,
                            onValueChange = { value ->
                                mName = value
                                if (mNameError != null && value.isNotBlank()) {
                                    mNameError = null
                                }
                            },
                            label = stringResource(id = R.string.hint_name),
                            errorText = mNameError,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            shape = expressiveSegmentedShape(0, 4),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_icon_attach_money)
                            }
                        )
                        ExpressiveEditorTextFieldCard(
                            value = mIsoCode,
                            onValueChange = { value ->
                                if (mMode == Mode.NEW_ITEM) {
                                    val upper = value.uppercase().take(3)
                                    mIsoCode = upper
                                    if (mIsoError != null && upper.length == 3) {
                                        mIsoError = null
                                    }
                                }
                            },
                            enabled = mMode == Mode.NEW_ITEM,
                            label = stringResource(id = R.string.hint_iso_code),
                            errorText = mIsoError,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                            shape = expressiveSegmentedShape(1, 4),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 1, iconRes = R.drawable.ic_code_array_24dp)
                            }
                        )
                        ExpressiveEditorTextFieldCard(
                            value = mSymbol,
                            onValueChange = { mSymbol = it },
                            label = stringResource(id = R.string.hint_symbol),
                            shape = expressiveSegmentedShape(2, 4),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 2, iconRes = R.drawable.ic_coin_24dp)
                            }
                        )
                        ExpressiveEditorTextFieldCard(
                            value = mDecimals,
                            onValueChange = { value ->
                                mDecimals = value.filter { it.isDigit() }.take(1)
                                if (mDecimalsError != null) {
                                    mDecimalsError = null
                                }
                            },
                            label = stringResource(id = R.string.hint_decimals),
                            errorText = mDecimalsError,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = expressiveSegmentedShape(3, 4),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 3, iconRes = R.drawable.ic_equalizer_24dp)
                            }
                        )
                    }
                }

                if (mShowDeleteDialog) {
                    ExpressiveConfirmDialog(
                        title = stringResource(id = R.string.title_warning),
                        message = stringResource(id = R.string.message_delete_currency),
                        confirmText = stringResource(id = android.R.string.ok),
                        isDestructive = true,
                        onConfirm = {
                            mShowDeleteDialog = false
                            onDelete()
                        },
                        onDismiss = { mShowDeleteDialog = false }
                    )
                }

                val deleteError = mDeleteErrorMessage
                if (deleteError != null) {
                    AlertDialog(
                        onDismissRequest = { mDeleteErrorMessage = null },
                        shape = RoundedCornerShape(28.dp),
                        title = { Text(text = stringResource(id = R.string.title_error)) },
                        text = { Text(text = deleteError) },
                        confirmButton = {
                            Button(onClick = { mDeleteErrorMessage = null }, shapes = ButtonDefaults.shapes()) {
                                Text(text = stringResource(id = android.R.string.ok))
                            }
                        }
                    )
                }

                val pending = mPendingDecimalRescale
                if (pending != null) {
                    AlertDialog(
                        onDismissRequest = { mPendingDecimalRescale = null },
                        shape = RoundedCornerShape(28.dp),
                        title = { Text(text = stringResource(id = R.string.title_warning)) },
                        text = { Text(text = pending.message) },
                        confirmButton = {
                            Button(
                                onClick = {
                                    pending.contentValues.put(Contract.Currency.FIX_MONEY_DECIMALS, true)
                                    contentResolver.update(pending.uri, pending.contentValues, null, null)
                                    CurrencyManager.invalidateCache(this@NewEditCurrencyActivity)
                                    mPendingDecimalRescale = null
                                    setResult(Activity.RESULT_OK)
                                    finish()
                                },
                                shapes = ButtonDefaults.shapes()
                            ) {
                                Text(text = stringResource(id = android.R.string.ok))
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    pending.contentValues.put(Contract.Currency.FIX_MONEY_DECIMALS, false)
                                    contentResolver.update(pending.uri, pending.contentValues, null, null)
                                    CurrencyManager.invalidateCache(this@NewEditCurrencyActivity)
                                    mPendingDecimalRescale = null
                                    setResult(Activity.RESULT_OK)
                                    finish()
                                },
                                shapes = ButtonDefaults.shapes()
                            ) {
                                Text(text = stringResource(id = R.string.action_skip))
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(SS_NAME, mName)
        outState.putString(SS_ISO, mIsoCode)
        outState.putString(SS_SYMBOL, mSymbol)
        outState.putString(SS_DECIMALS, mDecimals)
    }

    private fun readIntentExtras() {
        val callerIntent = intent ?: return
        val modeExtra = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            callerIntent.getSerializableExtra(MODE, Mode::class.java)
        } else {
            @Suppress("DEPRECATION")
            callerIntent.getSerializableExtra(MODE) as? Mode
        }
        if (modeExtra == Mode.EDIT_ITEM) {
            mMode = Mode.EDIT_ITEM
            val isoExtra = callerIntent.getStringExtra(ISO)
            if (TextUtils.isEmpty(isoExtra)) {
                throw RuntimeException("Trying to edit a currency with an invalid iso")
            }
            mIso = isoExtra
        } else {
            mMode = Mode.NEW_ITEM
            mIso = null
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
        if (mIsoCode.trim().length != 3) {
            mIsoError = getString(R.string.error_input_iso_not_valid)
            valid = false
        } else {
            mIsoError = null
        }
        val decimalCount = mDecimals.toIntOrNull()
        if (decimalCount == null || decimalCount !in 0..8) {
            mDecimalsError = getString(R.string.error_input_decimals_not_valid)
            valid = false
        } else {
            mDecimalsError = null
        }
        if (!valid || decimalCount == null) {
            return
        }

        val contentValues = ContentValues().apply {
            put(Contract.Currency.NAME, mName.trim())
            val symbolText = mSymbol.trim()
            put(Contract.Currency.SYMBOL, if (symbolText.isEmpty()) null else symbolText)
            put(Contract.Currency.DECIMALS, decimalCount)
        }
        when (mMode) {
            Mode.NEW_ITEM -> {
                contentValues.put(Contract.Currency.ISO, mIsoCode.trim())
                contentResolver.insert(DataContentProvider.CONTENT_CURRENCIES, contentValues)
                CurrencyManager.invalidateCache(this)
            }
            Mode.EDIT_ITEM -> {
                val iso = mIso
                val currencyUnit: CurrencyUnit? = if (iso != null) CurrencyManager.getCurrency(iso) else null
                if (iso != null && currencyUnit != null) {
                    val uri = Uri.withAppendedPath(DataContentProvider.CONTENT_CURRENCIES, iso)
                    if (currencyUnit.decimals != decimalCount) {
                        val message = if (currencyUnit.decimals < decimalCount) {
                            val multiplier = MoneyScale.rescale(1L, decimalCount - currencyUnit.decimals).toInt()
                            getString(R.string.message_multiply_currency_decimals, multiplier)
                        } else {
                            val divider = MoneyScale.rescale(1L, currencyUnit.decimals - decimalCount).toInt()
                            getString(R.string.message_divide_currency_decimals, divider)
                        }
                        mPendingDecimalRescale = PendingRescale(uri, contentValues, message)
                        return
                    } else {
                        contentResolver.update(uri, contentValues, null, null)
                        CurrencyManager.invalidateCache(this)
                    }
                }
            }
        }
        setResult(Activity.RESULT_OK)
        finish()
    }

    private fun onDelete() {
        val iso = mIso
        if (mMode == Mode.EDIT_ITEM && iso != null) {
            val uri = Uri.withAppendedPath(DataContentProvider.CONTENT_CURRENCIES, iso)
            try {
                contentResolver.delete(uri, null, null)
                CurrencyManager.invalidateCache(this)
                setResult(Activity.RESULT_OK)
                finish()
            } catch (e: SQLiteDataException) {
                if (e.errorCode == Contract.ErrorCode.CURRENCY_IN_USE) {
                    mDeleteErrorMessage = getString(R.string.message_error_delete_currency)
                }
            }
        }
    }

    companion object {
        const val MODE = "NewEditCurrencyActivity::Mode"
        const val ISO = "NewEditCurrencyActivity::Iso"
        private const val SS_NAME = "NewEditCurrencyActivity::State::Name"
        private const val SS_ISO = "NewEditCurrencyActivity::State::Iso"
        private const val SS_SYMBOL = "NewEditCurrencyActivity::State::Symbol"
        private const val SS_DECIMALS = "NewEditCurrencyActivity::State::Decimals"
    }
}
