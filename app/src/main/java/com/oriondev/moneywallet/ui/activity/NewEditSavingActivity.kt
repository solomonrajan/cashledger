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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.CurrencyUnit
import com.oriondev.moneywallet.model.Icon as MoneyWalletIcon
import com.oriondev.moneywallet.model.Wallet
import com.oriondev.moneywallet.picker.DateTimePicker
import com.oriondev.moneywallet.picker.IconPicker
import com.oriondev.moneywallet.picker.MoneyPicker
import com.oriondev.moneywallet.picker.WalletPicker
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.database.SQLiteDataException
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity.Mode
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.screen.CategoryAvatar
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEditorPickerRow
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEditorScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEditorTextFieldCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveHeroAmountCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSectionHeader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveShapeBadge
import com.oriondev.moneywallet.ui.screen.components.expressivePressScale
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.CurrencyManager
import com.oriondev.moneywallet.utils.DateFormatter
import com.oriondev.moneywallet.utils.DateUtils
import com.oriondev.moneywallet.utils.IconLoader
import com.oriondev.moneywallet.utils.MoneyFormatter
import java.util.Date

/**
 * Pure Jetpack Compose Material Design 3 Expressive screen for creating and editing savings goals.
 */
class NewEditSavingActivity :
    ThemedActivity(),
    IconPicker.Controller,
    MoneyPicker.Controller,
    DateTimePicker.Controller,
    WalletPicker.SingleWalletController {

    private var mMode: Mode = Mode.NEW_ITEM
    private var mItemId: Long = -1L

    private var mIconPicker: IconPicker? = null
    private var mMoneyPicker: MoneyPicker? = null
    private var mStartMoneyPicker: MoneyPicker? = null
    private var mExpDatePicker: DateTimePicker? = null
    private var mWalletPicker: WalletPicker? = null

    private val mMoneyFormatter = MoneyFormatter.getInstance()

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    private var mIcon by mutableStateOf<MoneyWalletIcon?>(null)
    private var mDescription by mutableStateOf("")
    private var mDescriptionError by mutableStateOf<String?>(null)
    private var mTargetMoney by mutableLongStateOf(0L)
    private var mStartMoney by mutableLongStateOf(0L)
    private var mCurrency by mutableStateOf<CurrencyUnit?>(null)
    private var mExpirationDate by mutableStateOf<Date?>(null)
    private var mWallet by mutableStateOf<Wallet?>(null)
    private var mWalletError by mutableStateOf<String?>(null)
    private var mNote by mutableStateOf("")
    private var mErrorMessage by mutableStateOf<String?>(null)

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
        var initialIcon: MoneyWalletIcon? = null
        var money = 0L
        var startMoney = 0L
        var expirationDate: Date? = null
        var wallet: Wallet? = null

        if (savedInstanceState == null) {
            if (mMode == Mode.EDIT_ITEM) {
                val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_SAVINGS, mItemId)
                val projection = arrayOf(
                    Contract.Saving.DESCRIPTION,
                    Contract.Saving.ICON,
                    Contract.Saving.START_MONEY,
                    Contract.Saving.END_MONEY,
                    Contract.Saving.WALLET_ID,
                    Contract.Saving.WALLET_NAME,
                    Contract.Saving.WALLET_ICON,
                    Contract.Saving.WALLET_CURRENCY,
                    Contract.Saving.END_DATE,
                    Contract.Saving.NOTE
                )
                contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        mDescription = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Saving.DESCRIPTION)).orEmpty()
                        initialIcon = IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Saving.ICON)))
                        startMoney = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Saving.START_MONEY))
                        money = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Saving.END_MONEY))
                        val endDateIdx = cursor.getColumnIndexOrThrow(Contract.Saving.END_DATE)
                        if (!cursor.isNull(endDateIdx)) {
                            expirationDate = DateUtils.getDateFromSQLDateString(cursor.getString(endDateIdx))
                        }
                        mNote = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Saving.NOTE)).orEmpty()
                        wallet = Wallet(
                            cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Saving.WALLET_ID)),
                            cursor.getString(cursor.getColumnIndexOrThrow(Contract.Saving.WALLET_NAME)),
                            IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Saving.WALLET_ICON))),
                            CurrencyManager.getCurrency(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Saving.WALLET_CURRENCY))),
                            0L,
                            0L
                        )
                    }
                }
            } else {
                val projection = arrayOf(
                    Contract.Wallet.ID,
                    Contract.Wallet.NAME,
                    Contract.Wallet.ICON,
                    Contract.Wallet.CURRENCY,
                    Contract.Wallet.START_MONEY,
                    Contract.Wallet.TOTAL_MONEY
                )
                val currentWallet = PreferenceManager.getCurrentWallet()
                val walletUri = if (currentWallet == PreferenceManager.TOTAL_WALLET_ID) {
                    DataContentProvider.CONTENT_WALLETS
                } else {
                    ContentUris.withAppendedId(DataContentProvider.CONTENT_WALLETS, currentWallet)
                }
                contentResolver.query(walletUri, projection, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        wallet = Wallet(
                            cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Wallet.ID)),
                            cursor.getString(cursor.getColumnIndexOrThrow(Contract.Wallet.NAME)),
                            IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Wallet.ICON))),
                            CurrencyManager.getCurrency(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Wallet.CURRENCY))),
                            cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Wallet.START_MONEY)),
                            cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Wallet.TOTAL_MONEY))
                        )
                    }
                }
            }
        } else {
            mDescription = savedInstanceState.getString(SS_DESCRIPTION).orEmpty()
            mNote = savedInstanceState.getString(SS_NOTE).orEmpty()
        }

        mIcon = initialIcon
        mTargetMoney = money
        mStartMoney = startMoney
        mExpirationDate = expirationDate
        mWallet = wallet
        mCurrency = wallet?.currency

        val fm = supportFragmentManager
        val iconPicker = IconPicker.createPicker(fm, TAG_ICON_PICKER, initialIcon)
        mIconPicker = iconPicker
        mMoneyPicker = MoneyPicker.createPicker(fm, TAG_MONEY_PICKER, wallet?.currency, money)
        mStartMoneyPicker = MoneyPicker.createPicker(fm, TAG_START_MONEY_PICKER, wallet?.currency, startMoney)
        mExpDatePicker = DateTimePicker.createPicker(fm, TAG_EXP_DATE_PICKER, expirationDate)
        mWalletPicker = WalletPicker.createPicker(fm, TAG_WALLET_PICKER, wallet)
        iconPicker.updateNameText(mDescription)

        val titleRes = if (mMode == Mode.NEW_ITEM) {
            R.string.title_activity_new_saving
        } else {
            R.string.title_activity_edit_saving
        }

        setContent {
            val isDark = mTheme.isDark
            CashLedgerTheme(darkTheme = isDark) {
                val colorScheme = MaterialTheme.colorScheme
                val itemSurface = segmentedListItemColor(colorScheme, isDark)
                val targetAmountText = mMoneyFormatter.getNotTintedString(mCurrency, mTargetMoney)
                val startAmountText = mMoneyFormatter.getNotTintedString(mCurrency, mStartMoney)
                val expDateText = mExpirationDate?.let { DateFormatter.getFormattedDate(it) }.orEmpty()

                ExpressiveEditorScaffold(
                    title = stringResource(id = titleRes),
                    isDark = isDark,
                    onNavigateBack = { finish() },
                    onSaveClick = ::onSaveChanges
                ) {
                    ExpressiveHeroAmountCard(
                        amountText = targetAmountText,
                        amountLabel = stringResource(id = R.string.hint_money),
                        subtitle = mDescription.ifBlank { mWallet?.name },
                        onAmountClick = { mMoneyPicker?.showPicker() },
                        leadingContent = {
                            Box(
                                modifier = Modifier
                                    .expressivePressScale()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { mIconPicker?.showPicker() }
                            ) {
                                CategoryAvatar(
                                    icon = mIcon,
                                    size = 52.dp,
                                    containerSurface = colorScheme.primaryContainer,
                                    isDarkSurface = isDark
                                )
                            }
                        }
                    )

                    ExpressiveSectionHeader(title = stringResource(id = R.string.title_fragment_item_saving))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ExpressiveEditorTextFieldCard(
                            value = mDescription,
                            onValueChange = { value ->
                                mDescription = value
                                if (mDescriptionError != null && value.isNotBlank()) {
                                    mDescriptionError = null
                                }
                                mIconPicker?.updateNameText(value)
                            },
                            label = stringResource(id = R.string.hint_description),
                            errorText = mDescriptionError,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            shape = expressiveSegmentedShape(0, 5),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_format_align_left_black_24dp)
                            }
                        )
                        ExpressiveEditorPickerRow(
                            title = startAmountText,
                            subtitle = stringResource(id = R.string.hint_start_money),
                            shape = expressiveSegmentedShape(1, 5),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 1, iconRes = R.drawable.ic_coin_24dp)
                            },
                            onClick = { mStartMoneyPicker?.showPicker() }
                        )
                        ExpressiveEditorPickerRow(
                            title = mWallet?.name ?: stringResource(id = R.string.hint_wallet),
                            subtitle = if (mWallet != null) stringResource(id = R.string.hint_wallet) else null,
                            errorText = mWalletError,
                            shape = expressiveSegmentedShape(2, 5),
                            containerColor = itemSurface,
                            leadingContent = {
                                val w = mWallet
                                if (w?.icon != null) {
                                    CategoryAvatar(
                                        icon = w.icon,
                                        size = 40.dp,
                                        containerSurface = itemSurface,
                                        isDarkSurface = isDark
                                    )
                                } else {
                                    ExpressiveShapeBadge(index = 2, iconRes = R.drawable.ic_icon_account_balance_wallet)
                                }
                            },
                            onClick = { mWalletPicker?.showSingleWalletPicker() }
                        )
                        ExpressiveEditorPickerRow(
                            title = expDateText.ifBlank { stringResource(id = R.string.hint_end_date) },
                            subtitle = if (expDateText.isNotBlank()) stringResource(id = R.string.hint_end_date) else null,
                            shape = expressiveSegmentedShape(3, 5),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 3, iconRes = R.drawable.ic_event_24dp)
                            },
                            onClick = { mExpDatePicker?.showDatePicker() },
                            onClearClick = if (mExpirationDate != null) {
                                {
                                    mExpDatePicker?.currentDateTime = null
                                    mExpirationDate = null
                                }
                            } else {
                                null
                            }
                        )
                        ExpressiveEditorTextFieldCard(
                            value = mNote,
                            onValueChange = { mNote = it },
                            label = stringResource(id = R.string.hint_note),
                            singleLine = false,
                            minLines = 2,
                            maxLines = 5,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                            shape = expressiveSegmentedShape(4, 5),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 4, iconRes = R.drawable.ic_mode_edit_black_24dp)
                            }
                        )
                    }
                }

                val errorMsg = mErrorMessage
                if (errorMsg != null) {
                    AlertDialog(
                        onDismissRequest = { mErrorMessage = null },
                        shape = RoundedCornerShape(28.dp),
                        title = { Text(text = stringResource(id = R.string.title_error)) },
                        text = { Text(text = errorMsg) },
                        confirmButton = {
                            Button(onClick = { mErrorMessage = null }, shapes = ButtonDefaults.shapes()) {
                                Text(text = stringResource(id = android.R.string.ok))
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(SS_DESCRIPTION, mDescription)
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
        if (mDescription.isBlank()) {
            mDescriptionError = getString(R.string.error_input_missing_description)
            valid = false
        } else {
            mDescriptionError = null
        }
        val wallet = mWalletPicker?.currentWallet
        if (wallet == null) {
            mWalletError = getString(R.string.error_input_missing_wallet)
            valid = false
        } else {
            mWalletError = null
        }
        if (!valid || wallet == null) {
            return
        }

        val contentValues = ContentValues().apply {
            put(Contract.Saving.DESCRIPTION, mDescription.trim())
            put(Contract.Saving.ICON, mIconPicker?.currentIcon?.toString().orEmpty())
            put(Contract.Saving.START_MONEY, mStartMoneyPicker?.currentMoney ?: 0L)
            put(Contract.Saving.END_MONEY, mMoneyPicker?.currentMoney ?: 0L)
            put(Contract.Saving.WALLET_ID, wallet.id)
            val expDate = if (mExpDatePicker?.isSelected == true) {
                mExpDatePicker?.currentDateTime?.let { DateUtils.getSQLDateString(it) }
            } else {
                null
            }
            put(Contract.Saving.END_DATE, expDate)
            put(Contract.Saving.COMPLETE, false)
            put(Contract.Saving.NOTE, mNote)
        }
        try {
            when (mMode) {
                Mode.NEW_ITEM -> {
                    contentResolver.insert(DataContentProvider.CONTENT_SAVINGS, contentValues)
                }
                Mode.EDIT_ITEM -> {
                    val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_SAVINGS, mItemId)
                    contentResolver.update(uri, contentValues, null, null)
                }
            }
        } catch (e: SQLiteDataException) {
            if (e.errorCode != Contract.ErrorCode.WALLETS_NOT_CONSISTENT) {
                throw e
            }
            mErrorMessage = getString(R.string.error_wallet_currency_not_consistent)
            return
        }
        setResult(Activity.RESULT_OK)
        finish()
    }

    override fun onIconChanged(tag: String?, icon: MoneyWalletIcon?) {
        mIcon = icon
    }

    override fun onMoneyChanged(tag: String?, currency: CurrencyUnit?, money: Long) {
        when (tag) {
            TAG_MONEY_PICKER -> {
                mCurrency = currency
                mTargetMoney = money
            }
            TAG_START_MONEY_PICKER -> {
                mCurrency = currency
                mStartMoney = money
            }
        }
    }

    override fun onDateTimeChanged(tag: String?, date: Date?) {
        mExpirationDate = date
    }

    override fun onWalletChanged(tag: String?, wallet: Wallet?) {
        mWallet = wallet
        if (wallet != null) {
            mWalletError = null
        }
        mCurrency = wallet?.currency
        mMoneyPicker?.setCurrency(wallet?.currency)
        mStartMoneyPicker?.setCurrency(wallet?.currency)
    }

    companion object {
        private const val TAG_ICON_PICKER = "NewEditSavingActivity::Tag::IconPicker"
        private const val TAG_MONEY_PICKER = "NewEditSavingActivity::Tag::MoneyPicker"
        private const val TAG_START_MONEY_PICKER = "NewEditSavingActivity::Tag::StartMoneyPicker"
        private const val TAG_EXP_DATE_PICKER = "NewEditSavingActivity::Tag::ExpDatePicker"
        private const val TAG_WALLET_PICKER = "NewEditSavingActivity::Tag::WalletPicker"
        private const val SS_DESCRIPTION = "NewEditSavingActivity::State::Description"
        private const val SS_NOTE = "NewEditSavingActivity::State::Note"
    }
}
