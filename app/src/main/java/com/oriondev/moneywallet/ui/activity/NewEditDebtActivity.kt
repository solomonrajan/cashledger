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
import android.net.Uri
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
import androidx.compose.material3.TextButton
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
import com.oriondev.moneywallet.model.Person
import com.oriondev.moneywallet.model.Place
import com.oriondev.moneywallet.model.Wallet
import com.oriondev.moneywallet.picker.DateTimePicker
import com.oriondev.moneywallet.picker.IconPicker
import com.oriondev.moneywallet.picker.MoneyPicker
import com.oriondev.moneywallet.picker.PersonPicker
import com.oriondev.moneywallet.picker.PlacePicker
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
import java.util.Calendar
import java.util.Date

/**
 * Pure Jetpack Compose Material Design 3 Expressive screen for creating and editing debts and credits.
 */
class NewEditDebtActivity :
    ThemedActivity(),
    IconPicker.Controller,
    MoneyPicker.Controller,
    DateTimePicker.Controller,
    WalletPicker.SingleWalletController,
    PersonPicker.Controller,
    PlacePicker.Controller {

    private var mMode: Mode = Mode.NEW_ITEM
    private var mItemId: Long = -1L

    private var mIconPicker: IconPicker? = null
    private var mMoneyPicker: MoneyPicker? = null
    private var mDatePicker: DateTimePicker? = null
    private var mExpDatePicker: DateTimePicker? = null
    private var mWalletPicker: WalletPicker? = null
    private var mPersonPicker: PersonPicker? = null
    private var mPlacePicker: PlacePicker? = null

    private var mDebtType: Contract.DebtType? = null
    private val mMoneyFormatter: MoneyFormatter = MoneyFormatter.getInstance()

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    private var mIcon by mutableStateOf<MoneyWalletIcon?>(null)
    private var mDescription by mutableStateOf("")
    private var mDescriptionError by mutableStateOf<String?>(null)
    private var mMoney by mutableLongStateOf(0L)
    private var mCurrency by mutableStateOf<CurrencyUnit?>(null)
    private var mDate by mutableStateOf<Date?>(null)
    private var mDateError by mutableStateOf<String?>(null)
    private var mExpirationDate by mutableStateOf<Date?>(null)
    private var mWallet by mutableStateOf<Wallet?>(null)
    private var mWalletError by mutableStateOf<String?>(null)
    private var mPeopleText by mutableStateOf("")
    private var mPlaceName by mutableStateOf("")
    private var mNote by mutableStateOf("")
    private var mShowMasterTxPrompt by mutableStateOf(false)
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
        var date: Date? = Calendar.getInstance().time
        var expirationDate: Date? = null
        var wallet: Wallet? = null
        var people: Array<Person>? = null
        var place: Place? = null

        if (savedInstanceState == null) {
            if (mMode == Mode.EDIT_ITEM) {
                var uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_DEBTS, mItemId)
                val projection = arrayOf(
                    Contract.Debt.ICON,
                    Contract.Debt.DESCRIPTION,
                    Contract.Debt.TYPE,
                    Contract.Debt.MONEY,
                    Contract.Debt.DATE,
                    Contract.Debt.EXPIRATION_DATE,
                    Contract.Debt.WALLET_ID,
                    Contract.Debt.WALLET_NAME,
                    Contract.Debt.WALLET_ICON,
                    Contract.Debt.WALLET_CURRENCY,
                    Contract.Debt.NOTE,
                    Contract.Debt.PLACE_ID,
                    Contract.Debt.PLACE_NAME,
                    Contract.Debt.PLACE_ICON,
                    Contract.Debt.PLACE_ADDRESS,
                    Contract.Debt.PLACE_LATITUDE,
                    Contract.Debt.PLACE_LONGITUDE
                )
                contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        mDebtType = Contract.DebtType.fromValue(cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Debt.TYPE)))
                        mDescription = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Debt.DESCRIPTION)).orEmpty()
                        mNote = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Debt.NOTE)).orEmpty()
                        initialIcon = IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Debt.ICON)))
                        money = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Debt.MONEY))
                        date = DateUtils.getDateFromSQLDateString(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Debt.DATE)))
                        val expIndex = cursor.getColumnIndexOrThrow(Contract.Debt.EXPIRATION_DATE)
                        if (!cursor.isNull(expIndex)) {
                            expirationDate = DateUtils.getDateFromSQLDateString(cursor.getString(expIndex))
                        }
                        wallet = Wallet(
                            cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Debt.WALLET_ID)),
                            cursor.getString(cursor.getColumnIndexOrThrow(Contract.Debt.WALLET_NAME)),
                            IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Debt.WALLET_ICON))),
                            CurrencyManager.getCurrency(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Debt.WALLET_CURRENCY))),
                            0L,
                            0L
                        )
                        val placeIdIndex = cursor.getColumnIndexOrThrow(Contract.Debt.PLACE_ID)
                        if (!cursor.isNull(placeIdIndex)) {
                            val latIndex = cursor.getColumnIndexOrThrow(Contract.Debt.PLACE_LATITUDE)
                            val lonIndex = cursor.getColumnIndexOrThrow(Contract.Debt.PLACE_LONGITUDE)
                            val lat = if (cursor.isNull(latIndex)) null else cursor.getDouble(latIndex)
                            val lon = if (cursor.isNull(lonIndex)) null else cursor.getDouble(lonIndex)
                            place = Place(
                                cursor.getLong(placeIdIndex),
                                cursor.getString(cursor.getColumnIndexOrThrow(Contract.Debt.PLACE_NAME)),
                                IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Debt.PLACE_ICON))),
                                cursor.getString(cursor.getColumnIndexOrThrow(Contract.Debt.PLACE_ADDRESS)),
                                lat,
                                lon
                            )
                        }
                    }
                }
                uri = Uri.withAppendedPath(uri, "people")
                val peopleProjection = arrayOf(Contract.Person.ID, Contract.Person.NAME, Contract.Person.ICON)
                contentResolver.query(uri, peopleProjection, null, null, null)?.use { cursor ->
                    val peopleList = ArrayList<Person>()
                    while (cursor.moveToNext()) {
                        peopleList.add(
                            Person(
                                cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Person.ID)),
                                cursor.getString(cursor.getColumnIndexOrThrow(Contract.Person.NAME)),
                                IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Person.ICON)))
                            )
                        )
                    }
                    if (peopleList.isNotEmpty()) {
                        people = peopleList.toTypedArray()
                    }
                }
            } else {
                mDebtType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent?.getSerializableExtra(TYPE, Contract.DebtType::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent?.getSerializableExtra(TYPE) as? Contract.DebtType
                }
                val walletProjection = arrayOf(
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
                contentResolver.query(walletUri, walletProjection, null, null, null)?.use { cursor ->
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
            mDebtType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                savedInstanceState.getSerializable(SS_TYPE, Contract.DebtType::class.java)
            } else {
                @Suppress("DEPRECATION")
                savedInstanceState.getSerializable(SS_TYPE) as? Contract.DebtType
            }
            mDescription = savedInstanceState.getString(SS_DESCRIPTION).orEmpty()
            mNote = savedInstanceState.getString(SS_NOTE).orEmpty()
        }

        mIcon = initialIcon
        mMoney = money
        mDate = date
        mExpirationDate = expirationDate
        mWallet = wallet
        mCurrency = wallet?.currency
        mPeopleText = people?.joinToString(", ") { it.name.orEmpty() }.orEmpty()
        mPlaceName = place?.name.orEmpty()

        val fm = supportFragmentManager
        val iconPicker = IconPicker.createPicker(fm, TAG_ICON_PICKER, initialIcon)
        mIconPicker = iconPicker
        mMoneyPicker = MoneyPicker.createPicker(fm, TAG_MONEY_PICKER, wallet?.currency, money)
        mDatePicker = DateTimePicker.createPicker(fm, TAG_DATE_PICKER, date)
        mExpDatePicker = DateTimePicker.createPicker(fm, TAG_EXP_DATE_PICKER, expirationDate)
        mWalletPicker = WalletPicker.createPicker(fm, TAG_WALLET_PICKER, wallet)
        mPersonPicker = PersonPicker.createPicker(fm, TAG_PERSON_PICKER, people)
        mPlacePicker = PlacePicker.createPicker(fm, TAG_PLACE_PICKER, place)
        iconPicker.updateNameText(mDescription)

        val titleRes = if (mMode == Mode.NEW_ITEM) {
            R.string.title_activity_new_debt
        } else {
            R.string.title_activity_edit_debt
        }

        setContent {
            val isDark = mTheme.isDark
            CashLedgerTheme(darkTheme = isDark) {
                val colorScheme = MaterialTheme.colorScheme
                val itemSurface = segmentedListItemColor(colorScheme, isDark)
                val isCredit = mDebtType == Contract.DebtType.CREDIT
                val heroContainer = if (isCredit) colorScheme.primaryContainer else colorScheme.errorContainer
                val onHeroContainer = if (isCredit) colorScheme.onPrimaryContainer else colorScheme.onErrorContainer
                val amountText = mMoneyFormatter.getNotTintedString(mCurrency, mMoney)
                val dateText = mDate?.let { DateFormatter.getFormattedDate(it) }.orEmpty()
                val expText = mExpirationDate?.let { DateFormatter.getFormattedDate(it) }.orEmpty()

                ExpressiveEditorScaffold(
                    title = stringResource(id = titleRes),
                    isDark = isDark,
                    onNavigateBack = { finish() },
                    onSaveClick = ::onSaveChanges
                ) {
                    ExpressiveHeroAmountCard(
                        amountText = amountText,
                        amountLabel = stringResource(id = if (isCredit) R.string.menu_debt_tab_credit else R.string.menu_debt_tab_debt),
                        subtitle = mDescription.ifBlank { mWallet?.name },
                        heroContainer = heroContainer,
                        onHeroContainer = onHeroContainer,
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
                                    containerSurface = heroContainer,
                                    isDarkSurface = isDark
                                )
                            }
                        }
                    )

                    ExpressiveSectionHeader(title = stringResource(id = R.string.title_fragment_item_debt))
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
                            shape = expressiveSegmentedShape(0, 7),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_format_align_left_black_24dp)
                            }
                        )
                        ExpressiveEditorPickerRow(
                            title = mWallet?.name ?: stringResource(id = R.string.hint_wallet),
                            subtitle = if (mWallet != null) stringResource(id = R.string.hint_wallet) else null,
                            errorText = mWalletError,
                            shape = expressiveSegmentedShape(1, 7),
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
                                    ExpressiveShapeBadge(index = 1, iconRes = R.drawable.ic_icon_account_balance_wallet)
                                }
                            },
                            onClick = { mWalletPicker?.showSingleWalletPicker() }
                        )
                        ExpressiveEditorPickerRow(
                            title = dateText.ifBlank { stringResource(id = R.string.hint_date) },
                            subtitle = if (dateText.isNotBlank()) stringResource(id = R.string.hint_date) else null,
                            errorText = mDateError,
                            shape = expressiveSegmentedShape(2, 7),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 2, iconRes = R.drawable.ic_date_range_black_24dp)
                            },
                            onClick = { mDatePicker?.showDatePicker() }
                        )
                        ExpressiveEditorPickerRow(
                            title = expText.ifBlank { stringResource(id = R.string.hint_end_date) },
                            subtitle = if (expText.isNotBlank()) stringResource(id = R.string.hint_end_date) else null,
                            shape = expressiveSegmentedShape(3, 7),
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
                        ExpressiveEditorPickerRow(
                            title = mPeopleText.ifBlank { stringResource(id = R.string.hint_people) },
                            subtitle = if (mPeopleText.isNotBlank()) stringResource(id = R.string.hint_people) else null,
                            shape = expressiveSegmentedShape(4, 7),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 4, iconRes = R.drawable.ic_people_black_24dp)
                            },
                            onClick = { mPersonPicker?.showPicker() },
                            onClearClick = if (mPeopleText.isNotBlank()) {
                                {
                                    mPersonPicker?.setPeople(null)
                                    mPeopleText = ""
                                }
                            } else {
                                null
                            }
                        )
                        ExpressiveEditorPickerRow(
                            title = mPlaceName.ifBlank { stringResource(id = R.string.hint_place) },
                            subtitle = if (mPlaceName.isNotBlank()) stringResource(id = R.string.hint_place) else null,
                            shape = expressiveSegmentedShape(5, 7),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 5, iconRes = R.drawable.ic_place_24dp)
                            },
                            onClick = { mPlacePicker?.showPicker() },
                            onClearClick = if (mPlaceName.isNotBlank()) {
                                {
                                    mPlacePicker?.currentPlace = null
                                    mPlaceName = ""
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
                            shape = expressiveSegmentedShape(6, 7),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_mode_edit_black_24dp)
                            }
                        )
                    }
                }

                if (mShowMasterTxPrompt) {
                    AlertDialog(
                        onDismissRequest = { mShowMasterTxPrompt = false },
                        shape = RoundedCornerShape(28.dp),
                        title = { Text(text = stringResource(id = R.string.title_debt_insert_master_transaction)) },
                        text = { Text(text = stringResource(id = R.string.message_debt_insert_master_transaction)) },
                        confirmButton = {
                            Button(
                                onClick = {
                                    mShowMasterTxPrompt = false
                                    updateDatabase(mMode, true)
                                },
                                shapes = ButtonDefaults.shapes()
                            ) {
                                Text(text = stringResource(id = android.R.string.ok))
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    mShowMasterTxPrompt = false
                                    updateDatabase(mMode, false)
                                },
                                shapes = ButtonDefaults.shapes()
                            ) {
                                Text(text = stringResource(id = android.R.string.cancel))
                            }
                        }
                    )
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
        outState.putSerializable(SS_TYPE, mDebtType)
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
        if (mDatePicker?.isSelected != true) {
            mDateError = getString(R.string.error_input_missing_date)
            valid = false
        } else {
            mDateError = null
        }
        if (mWalletPicker?.isSelected != true) {
            mWalletError = getString(R.string.error_input_missing_wallet)
            valid = false
        } else {
            mWalletError = null
        }
        if (!valid) {
            return
        }
        if (mMode == Mode.NEW_ITEM) {
            mShowMasterTxPrompt = true
        } else {
            updateDatabase(mMode, false)
        }
    }

    private fun updateDatabase(mode: Mode, addMasterTransaction: Boolean) {
        val debtType = mDebtType ?: return
        val wallet = mWalletPicker?.currentWallet ?: return
        val date = mDatePicker?.currentDateTime
        val contentValues = ContentValues().apply {
            put(Contract.Debt.TYPE, debtType.value)
            put(Contract.Debt.ICON, mIconPicker?.currentIcon?.toString().orEmpty())
            put(Contract.Debt.DESCRIPTION, mDescription.trim())
            put(Contract.Debt.DATE, if (date != null) DateUtils.getSQLDateString(date) else "")
            val expDate = if (mExpDatePicker?.isSelected == true) {
                mExpDatePicker?.currentDateTime?.let { DateUtils.getSQLDateString(it) }
            } else {
                null
            }
            put(Contract.Debt.EXPIRATION_DATE, expDate)
            put(Contract.Debt.WALLET_ID, wallet.id)
            put(Contract.Debt.NOTE, mNote)
            val placeId = if (mPlacePicker?.isSelected == true) mPlacePicker?.currentPlace?.id else null
            put(Contract.Debt.PLACE_ID, placeId)
            put(Contract.Debt.MONEY, mMoneyPicker?.currentMoney ?: 0L)
            put(Contract.Debt.ARCHIVED, false)
            put(Contract.Debt.PEOPLE_IDS, Contract.getObjectIds(mPersonPicker?.currentPeople))
            put(Contract.Debt.INSERT_MASTER_TRANSACTION, addMasterTransaction)
        }
        try {
            when (mode) {
                Mode.NEW_ITEM -> {
                    contentResolver.insert(DataContentProvider.CONTENT_DEBTS, contentValues)
                }
                Mode.EDIT_ITEM -> {
                    val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_DEBTS, mItemId)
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
        mCurrency = currency
        mMoney = money
    }

    override fun onDateTimeChanged(tag: String?, date: Date?) {
        when (tag) {
            TAG_DATE_PICKER -> {
                mDate = date
                if (date != null) {
                    mDateError = null
                }
            }
            TAG_EXP_DATE_PICKER -> mExpirationDate = date
        }
    }

    override fun onWalletChanged(tag: String?, wallet: Wallet?) {
        mWallet = wallet
        if (wallet != null) {
            mWalletError = null
        }
        mCurrency = wallet?.currency
        mMoneyPicker?.setCurrency(wallet?.currency)
    }

    override fun onPeopleChanged(tag: String?, people: Array<Person>?) {
        mPeopleText = people?.joinToString(", ") { it.name.orEmpty() }.orEmpty()
    }

    override fun onPlaceChanged(tag: String?, place: Place?) {
        mPlaceName = place?.name.orEmpty()
    }

    companion object {
        const val TYPE = "NewEditDebtActivity::Argument::Type"
        const val SS_TYPE = "NewEditDebtActivity::SavedState::Type"

        private const val TAG_ICON_PICKER = "NewEditDebtActivity::Tag::IconPicker"
        private const val TAG_MONEY_PICKER = "NewEditDebtActivity::Tag::MoneyPicker"
        private const val TAG_DATE_PICKER = "NewEditDebtActivity::Tag::DatePicker"
        private const val TAG_EXP_DATE_PICKER = "NewEditDebtActivity::Tag::ExpDatePicker"
        private const val TAG_WALLET_PICKER = "NewEditDebtActivity::Tag::WalletPicker"
        private const val TAG_PERSON_PICKER = "NewEditDebtActivity::Tag::PersonPicker"
        private const val TAG_PLACE_PICKER = "NewEditDebtActivity::Tag::PlacePicker"
        private const val SS_DESCRIPTION = "NewEditDebtActivity::State::Description"
        private const val SS_NOTE = "NewEditDebtActivity::State::Note"
    }
}
