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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.CurrencyUnit
import com.oriondev.moneywallet.model.Icon as MoneyWalletIcon
import com.oriondev.moneywallet.picker.CurrencyPicker
import com.oriondev.moneywallet.picker.IconPicker
import com.oriondev.moneywallet.picker.MoneyPicker
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity.Mode
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEditorPickerRow
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEditorScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEditorTextFieldCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveHeroAmountCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveHeroIconNameCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSectionHeader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveShapeBadge
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSwitchRowCard
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.CurrencyManager
import com.oriondev.moneywallet.utils.IconLoader
import com.oriondev.moneywallet.utils.MoneyFormatter

/**
 * Pure Jetpack Compose Material Design 3 Expressive screen for creating and editing wallets.
 */
class NewEditWalletActivity :
    ThemedActivity(),
    IconPicker.Controller,
    CurrencyPicker.Controller,
    MoneyPicker.Controller {

    private var mMode: Mode = Mode.NEW_ITEM
    private var mItemId: Long = -1L

    private var mIconPicker: IconPicker? = null
    private var mCurrencyPicker: CurrencyPicker? = null
    private var mMoneyPicker: MoneyPicker? = null

    private val mMoneyFormatter: MoneyFormatter = MoneyFormatter.getInstance()

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    private var mName by mutableStateOf("")
    private var mNameError by mutableStateOf<String?>(null)
    private var mIcon by mutableStateOf<MoneyWalletIcon?>(null)
    private var mCurrency by mutableStateOf<CurrencyUnit?>(CurrencyManager.getDefaultCurrency())
    private var mCurrencyError by mutableStateOf<String?>(null)
    private var mStartMoney by mutableLongStateOf(0L)
    private var mCountInTotal by mutableStateOf(true)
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
        var initialCurrency: CurrencyUnit? = CurrencyManager.getDefaultCurrency()
        var initialStartMoney = 0L

        if (savedInstanceState == null && mMode == Mode.EDIT_ITEM) {
            var loadComplete = false
            val projection = arrayOf(
                Contract.Wallet.NAME,
                Contract.Wallet.ICON,
                Contract.Wallet.CURRENCY,
                Contract.Wallet.START_MONEY,
                Contract.Wallet.COUNT_IN_TOTAL,
                Contract.Wallet.NOTE
            )
            val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_WALLETS, mItemId)
            contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    mName = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Wallet.NAME)).orEmpty()
                    initialIcon = IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Wallet.ICON)))
                    initialCurrency = CurrencyManager.getCurrency(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Wallet.CURRENCY)))
                    initialStartMoney = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Wallet.START_MONEY))
                    mCountInTotal = cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Wallet.COUNT_IN_TOTAL)) == 1
                    mNote = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Wallet.NOTE)).orEmpty()
                    loadComplete = true
                }
            }
            if (!loadComplete) {
                setResult(Activity.RESULT_CANCELED)
                finish()
                return
            }
        } else if (savedInstanceState != null) {
            mName = savedInstanceState.getString(SS_NAME).orEmpty()
            mCountInTotal = savedInstanceState.getBoolean(SS_COUNT_IN_TOTAL, true)
            mNote = savedInstanceState.getString(SS_NOTE).orEmpty()
            initialStartMoney = savedInstanceState.getLong(SS_START_MONEY, 0L)
        }

        mIcon = initialIcon
        mCurrency = initialCurrency
        mStartMoney = initialStartMoney

        val fm = supportFragmentManager
        val iconPicker = IconPicker.createPicker(fm, TAG_ICON_PICKER, initialIcon)
        mIconPicker = iconPicker
        mCurrencyPicker = CurrencyPicker.createPicker(fm, TAG_CURRENCY_PICKER, initialCurrency)
        mMoneyPicker = MoneyPicker.createPicker(fm, TAG_MONEY_PICKER, initialCurrency, initialStartMoney, true)
        iconPicker.updateNameText(mName)

        val titleRes = if (mMode == Mode.NEW_ITEM) {
            R.string.title_activity_new_wallet
        } else {
            R.string.title_activity_edit_wallet
        }

        setContent {
            val isDark = mTheme.isDark
            CashLedgerTheme(darkTheme = isDark) {
                val colorScheme = MaterialTheme.colorScheme
                val itemSurface = segmentedListItemColor(colorScheme, isDark)
                val formattedMoney = mMoneyFormatter.getNotTintedString(mCurrency, mStartMoney)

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
                        heroContainer = colorScheme.primaryContainer,
                        onHeroContainer = colorScheme.onPrimaryContainer,
                        isDark = isDark
                    )

                    ExpressiveHeroAmountCard(
                        amountText = formattedMoney,
                        amountLabel = stringResource(id = R.string.hint_start_money),
                        subtitle = mCurrency?.name,
                        heroContainer = colorScheme.secondaryContainer,
                        onHeroContainer = colorScheme.onSecondaryContainer,
                        onAmountClick = { mMoneyPicker?.showPicker() },
                        leadingContent = {
                            ExpressiveShapeBadge(
                                index = 1,
                                iconRes = R.drawable.ic_coin_24dp,
                                containerColor = colorScheme.onSecondaryContainer.copy(alpha = 0.12f),
                                contentColor = colorScheme.onSecondaryContainer
                            )
                        }
                    )

                    ExpressiveSectionHeader(title = stringResource(id = R.string.title_fragment_item_wallet))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ExpressiveEditorPickerRow(
                            title = mCurrency?.name ?: stringResource(id = R.string.hint_currency),
                            subtitle = if (mCurrency != null) {
                                "${stringResource(id = R.string.hint_currency)} • ${mCurrency?.iso.orEmpty()}"
                            } else {
                                stringResource(id = R.string.hint_currency)
                            },
                            errorText = mCurrencyError,
                            shape = expressiveSegmentedShape(0, 3),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_icon_attach_money)
                            },
                            onClick = { mCurrencyPicker?.showPicker() }
                        )
                        ExpressiveSwitchRowCard(
                            title = stringResource(id = R.string.hint_not_exclude_wallet),
                            checked = mCountInTotal,
                            onCheckedChange = { mCountInTotal = it },
                            shape = expressiveSegmentedShape(1, 3),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 2, iconRes = R.drawable.ic_equalizer_24dp)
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
                            shape = expressiveSegmentedShape(2, 3),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 3, iconRes = R.drawable.ic_mode_edit_black_24dp)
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
        outState.putBoolean(SS_COUNT_IN_TOTAL, mCountInTotal)
        outState.putString(SS_NOTE, mNote)
        outState.putLong(SS_START_MONEY, mStartMoney)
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
        val selectedCurrency = mCurrencyPicker?.currentCurrency
        if (selectedCurrency == null) {
            mCurrencyError = getString(R.string.error_input_currency_not_valid)
            valid = false
        } else {
            mCurrencyError = null
        }
        if (!valid || selectedCurrency == null) {
            return
        }

        val contentValues = ContentValues().apply {
            put(Contract.Wallet.NAME, mName.trim())
            put(Contract.Wallet.ICON, mIconPicker?.currentIcon?.toString().orEmpty())
            put(Contract.Wallet.CURRENCY, selectedCurrency.iso)
            put(Contract.Wallet.START_MONEY, mMoneyPicker?.currentMoney ?: 0L)
            put(Contract.Wallet.COUNT_IN_TOTAL, mCountInTotal)
            put(Contract.Wallet.NOTE, mNote)
        }
        when (mMode) {
            Mode.NEW_ITEM -> {
                contentResolver.insert(DataContentProvider.CONTENT_WALLETS, contentValues)
            }
            Mode.EDIT_ITEM -> {
                val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_WALLETS, mItemId)
                contentResolver.update(uri, contentValues, null, null)
            }
        }
        setResult(RESULT_OK)
        finish()
    }

    override fun onIconChanged(tag: String?, icon: MoneyWalletIcon?) {
        mIcon = icon
    }

    override fun onCurrencyChanged(tag: String?, currency: CurrencyUnit?) {
        mCurrency = currency
        if (currency != null) {
            mCurrencyError = null
        }
        mMoneyPicker?.setCurrency(currency)
    }

    override fun onMoneyChanged(tag: String?, currency: CurrencyUnit?, money: Long) {
        mStartMoney = money
    }

    companion object {
        private const val TAG_ICON_PICKER = "NewEditWalletActivity::Tag::IconPicker"
        private const val TAG_CURRENCY_PICKER = "NewEditWalletActivity::Tag::CurrencyPicker"
        private const val TAG_MONEY_PICKER = "NewEditWalletActivity::Tag::MoneyPicker"
        private const val SS_NAME = "NewEditWalletActivity::State::Name"
        private const val SS_COUNT_IN_TOTAL = "NewEditWalletActivity::State::CountInTotal"
        private const val SS_NOTE = "NewEditWalletActivity::State::Note"
        private const val SS_START_MONEY = "NewEditWalletActivity::State::StartMoney"
    }
}
