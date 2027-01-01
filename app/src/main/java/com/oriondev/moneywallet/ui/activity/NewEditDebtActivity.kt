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
import android.content.DialogInterface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentManager
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.CurrencyUnit
import com.oriondev.moneywallet.model.Icon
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
import com.oriondev.moneywallet.ui.screen.FinancialAppearanceConfig
import com.oriondev.moneywallet.ui.screen.components.ExpressiveCenteredColumnBody
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSectionHeader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveShapeBadge
import com.oriondev.moneywallet.ui.screen.components.expressivePressScale
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.screen.ensureReadableColor
import com.oriondev.moneywallet.ui.screen.rememberFinancialAppearanceConfig
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.GoogleSansCodeFontFamily
import com.oriondev.moneywallet.ui.theme.LocalCashLedgerColors
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.ui.view.theme.ThemedDialog
import com.oriondev.moneywallet.utils.CurrencyManager
import com.oriondev.moneywallet.utils.DateFormatter
import com.oriondev.moneywallet.utils.DateUtils
import com.oriondev.moneywallet.utils.IconLoader
import com.oriondev.moneywallet.utils.MoneyFormatter
import java.util.Calendar
import java.util.Date

@Immutable
private data class NewEditDebtUiState(
    val title: String = "",
    val debtType: Contract.DebtType = Contract.DebtType.DEBT,
    val icon: Icon? = null,
    val currencySymbol: String = "?",
    val moneyFormatted: String = "0.00",
    val alreadyPaidMoney: Long = 0L,
    val alreadyPaidFormatted: String = "0.00",
    val alreadyPaidError: String? = null,
    val remainingFormatted: String = "0.00",
    val description: String = "",
    val descriptionError: String? = null,
    val dateFormatted: String = "",
    val dateError: String? = null,
    val expirationDateFormatted: String = "",
    val walletName: String = "",
    val walletIcon: Icon? = null,
    val walletCurrencyIso: String? = null,
    val walletError: String? = null,
    val peopleNames: String = "",
    val placeName: String = "",
    val note: String = ""
)

/**
 * Pure Jetpack Compose Material Design 3 Expressive screen for creating and editing Debts & Credits,
 * including support for recording amounts already paid or received prior to tracking in Cash Ledger.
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
    private var mItemId: Long = 0L

    private var mIconPicker: IconPicker? = null
    private var mMoneyPicker: MoneyPicker? = null
    private var mAlreadyPaidPicker: MoneyPicker? = null
    private var mDatePicker: DateTimePicker? = null
    private var mExpDatePicker: DateTimePicker? = null
    private var mWalletPicker: WalletPicker? = null
    private var mPersonPicker: PersonPicker? = null
    private var mPlacePicker: PlacePicker? = null

    private val mMoneyFormatter: MoneyFormatter = MoneyFormatter.getInstance()

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)
    private var mTitle by mutableStateOf("")
    private var mDebtType by mutableStateOf(Contract.DebtType.DEBT)
    private var mIcon by mutableStateOf<Icon?>(null)
    private var mCurrencySymbol by mutableStateOf("?")
    private var mMoneyFormatted by mutableStateOf("0.00")
    private var mTotalMoney by mutableLongStateOf(0L)
    private var mAlreadyPaidMoney by mutableLongStateOf(0L)
    private var mAlreadyPaidFormatted by mutableStateOf("0.00")
    private var mAlreadyPaidError by mutableStateOf<String?>(null)
    private var mRemainingFormatted by mutableStateOf("0.00")
    private var mDescription by mutableStateOf("")
    private var mDescriptionError by mutableStateOf<String?>(null)
    private var mDateFormatted by mutableStateOf("")
    private var mDateError by mutableStateOf<String?>(null)
    private var mExpirationDateFormatted by mutableStateOf("")
    private var mWalletName by mutableStateOf("")
    private var mWalletIcon by mutableStateOf<Icon?>(null)
    private var mWalletCurrencyIso by mutableStateOf<String?>(null)
    private var mWalletError by mutableStateOf<String?>(null)
    private var mPeopleNames by mutableStateOf("")
    private var mPlaceName by mutableStateOf("")
    private var mNote by mutableStateOf("")

    internal val descriptionText: String get() = mDescription
    internal val alreadyPaidValue: Long get() = mAlreadyPaidMoney
    internal val totalMoneyValue: Long get() = mTotalMoney
    internal val alreadyPaidErrorText: String? get() = mAlreadyPaidError
    internal val descriptionErrorText: String? get() = mDescriptionError
    internal val debtTypeValue: Contract.DebtType get() = mDebtType

    internal fun setDescriptionForTest(text: String) {
        mDescription = text
        if (text.isNotBlank()) {
            mDescriptionError = null
        }
    }

    internal fun triggerSave() {
        onSaveChanges(mMode)
    }

    internal fun triggerSaveDirect(addMasterTransaction: Boolean) {
        if (validate()) {
            updateDatabase(mMode, addMasterTransaction)
        }
    }

    private data class LoadedDebtDefaults(
        val icon: Icon? = null,
        val money: Long = 0L,
        val alreadyPaid: Long = 0L,
        val date: Date? = Calendar.getInstance().time,
        val expirationDate: Date? = null,
        val wallet: Wallet? = null,
        val people: Array<Person>? = null,
        val place: Place? = null
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        parseIntentModeAndId()
        mTheme = ThemeEngine.getTheme()
        mTitle = getString(
            when (mMode) {
                Mode.NEW_ITEM -> R.string.title_activity_new_debt
                Mode.EDIT_ITEM -> R.string.title_activity_edit_debt
            }
        )

        val defaults = if (savedInstanceState == null) {
            if (mMode == Mode.EDIT_ITEM) {
                loadDebtForEdit(mItemId)
            } else {
                mDebtType = readRequestedDebtType() ?: Contract.DebtType.DEBT
                LoadedDebtDefaults(wallet = loadDefaultWallet())
            }
        } else {
            val savedTypeOrdinal = savedInstanceState.getInt(SS_TYPE_ORDINAL, Contract.DebtType.DEBT.ordinal)
            mDebtType = Contract.DebtType.entries.getOrElse(savedTypeOrdinal) { Contract.DebtType.DEBT }
            mDescription = savedInstanceState.getString(SS_DESCRIPTION, "")
            mNote = savedInstanceState.getString(SS_NOTE, "")
            LoadedDebtDefaults(date = null)
        }

        val fm: FragmentManager = supportFragmentManager
        val iconPicker = IconPicker.createPicker(fm, TAG_ICON_PICKER, defaults.icon)
        mIconPicker = iconPicker
        mMoneyPicker = MoneyPicker.createPicker(fm, TAG_MONEY_PICKER, null, defaults.money)
        mAlreadyPaidPicker = MoneyPicker.createPicker(fm, TAG_ALREADY_PAID_PICKER, null, defaults.alreadyPaid)
        mDatePicker = DateTimePicker.createPicker(fm, TAG_DATE_PICKER, defaults.date)
        mExpDatePicker = DateTimePicker.createPicker(fm, TAG_EXP_DATE_PICKER, defaults.expirationDate)
        mWalletPicker = WalletPicker.createPicker(fm, TAG_WALLET_PICKER, defaults.wallet)
        mPersonPicker = PersonPicker.createPicker(fm, TAG_PERSON_PICKER, defaults.people)
        mPlacePicker = PlacePicker.createPicker(fm, TAG_PLACE_PICKER, defaults.place)
        iconPicker.updateNameText(mDescription)

        setContent {
            CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                val appearance = rememberFinancialAppearanceConfig(mTheme, themeVersion = mThemeVersion)
                val uiState = NewEditDebtUiState(
                    title = mTitle,
                    debtType = mDebtType,
                    icon = mIcon,
                    currencySymbol = mCurrencySymbol,
                    moneyFormatted = mMoneyFormatted,
                    alreadyPaidMoney = mAlreadyPaidMoney,
                    alreadyPaidFormatted = mAlreadyPaidFormatted,
                    alreadyPaidError = mAlreadyPaidError,
                    remainingFormatted = mRemainingFormatted,
                    description = mDescription,
                    descriptionError = mDescriptionError,
                    dateFormatted = mDateFormatted,
                    dateError = mDateError,
                    expirationDateFormatted = mExpirationDateFormatted,
                    walletName = mWalletName,
                    walletIcon = mWalletIcon,
                    walletCurrencyIso = mWalletCurrencyIso,
                    walletError = mWalletError,
                    peopleNames = mPeopleNames,
                    placeName = mPlaceName,
                    note = mNote
                )
                NewEditDebtScreen(
                    uiState = uiState,
                    appearance = appearance,
                    onNavigateBack = { finish() },
                    onSaveClick = { onSaveChanges(mMode) },
                    onIconClick = { mIconPicker?.showPicker() },
                    onAmountClick = { mMoneyPicker?.showPicker() },
                    onAlreadyPaidClick = { mAlreadyPaidPicker?.showPicker() },
                    onClearAlreadyPaidClick = { mAlreadyPaidPicker?.setMoney(0L) },
                    onDebtTypeChange = { mDebtType = it },
                    onDescriptionChange = { updated ->
                        mDescription = updated
                        if (updated.isNotBlank()) {
                            mDescriptionError = null
                        }
                        mIconPicker?.updateNameText(updated)
                    },
                    onDateClick = { mDatePicker?.showDatePicker() },
                    onExpirationDateClick = { mExpDatePicker?.showDatePicker() },
                    onClearExpirationDateClick = { mExpDatePicker?.currentDateTime = null },
                    onWalletClick = { mWalletPicker?.showSingleWalletPicker() },
                    onPeopleClick = { mPersonPicker?.showPicker() },
                    onClearPeopleClick = { mPersonPicker?.setPeople(null) },
                    onPlaceClick = { mPlacePicker?.showPicker() },
                    onClearPlaceClick = { mPlacePicker?.currentPlace = null },
                    onNoteChange = { mNote = it }
                )
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(SS_TYPE_ORDINAL, mDebtType.ordinal)
        outState.putString(SS_DESCRIPTION, mDescription)
        outState.putString(SS_NOTE, mNote)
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
        val extraMode = intent?.getSerializableExtra(NewEditItemActivity.MODE) as? Mode
        mMode = extraMode ?: Mode.NEW_ITEM
        mItemId = intent?.getLongExtra(NewEditItemActivity.ID, 0L) ?: 0L
    }

    private fun readRequestedDebtType(): Contract.DebtType? {
        val callerIntent = intent ?: return null
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            callerIntent.getSerializableExtra(TYPE, Contract.DebtType::class.java)
        } else {
            @Suppress("DEPRECATION")
            callerIntent.getSerializableExtra(TYPE) as? Contract.DebtType
        }
    }

    private fun loadDebtForEdit(debtId: Long): LoadedDebtDefaults {
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_DEBTS, debtId)
        val projection = arrayOf(
            Contract.Debt.ICON,
            Contract.Debt.DESCRIPTION,
            Contract.Debt.TYPE,
            Contract.Debt.MONEY,
            Contract.Debt.START_MONEY,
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
        var icon: Icon? = null
        var money = 0L
        var alreadyPaid = 0L
        var date: Date? = null
        var expirationDate: Date? = null
        var wallet: Wallet? = null
        var place: Place? = null
        contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                mDebtType = Contract.DebtType.fromValue(
                    cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Debt.TYPE))
                ) ?: Contract.DebtType.DEBT
                mDescription = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Debt.DESCRIPTION)).orEmpty()
                mNote = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Debt.NOTE)).orEmpty()
                icon = IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Debt.ICON)))
                money = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Debt.MONEY))
                alreadyPaid = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Debt.START_MONEY))
                date = DateUtils.getDateFromSQLDateString(
                    cursor.getString(cursor.getColumnIndexOrThrow(Contract.Debt.DATE))
                )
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
        val people = loadDebtPeople(Uri.withAppendedPath(uri, "people"))
        return LoadedDebtDefaults(
            icon = icon,
            money = money,
            alreadyPaid = alreadyPaid,
            date = date,
            expirationDate = expirationDate,
            wallet = wallet,
            people = people,
            place = place
        )
    }

    private fun loadDebtPeople(peopleUri: Uri): Array<Person>? {
        val projection = arrayOf(Contract.Person.ID, Contract.Person.NAME, Contract.Person.ICON)
        contentResolver.query(peopleUri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val list = ArrayList<Person>(cursor.count)
                do {
                    list.add(
                        Person(
                            cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Person.ID)),
                            cursor.getString(cursor.getColumnIndexOrThrow(Contract.Person.NAME)),
                            IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Person.ICON)))
                        )
                    )
                } while (cursor.moveToNext())
                return list.toTypedArray()
            }
        }
        return null
    }

    private fun loadDefaultWallet(): Wallet? {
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
                return Wallet(
                    cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Wallet.ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(Contract.Wallet.NAME)),
                    IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Wallet.ICON))),
                    CurrencyManager.getCurrency(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Wallet.CURRENCY))),
                    cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Wallet.START_MONEY)),
                    cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Wallet.TOTAL_MONEY))
                )
            }
        }
        return null
    }

    private fun validate(): Boolean {
        val descValid = mDescription.isNotBlank()
        mDescriptionError = if (descValid) null else getString(R.string.error_input_missing_description)

        val dateValid = mDatePicker?.isSelected == true
        mDateError = if (dateValid) null else getString(R.string.error_input_missing_date)

        val walletValid = mWalletPicker?.isSelected == true
        mWalletError = if (walletValid) null else getString(R.string.error_input_missing_wallet)

        val totalMoney = mMoneyPicker?.currentMoney ?: 0L
        val alreadyPaid = mAlreadyPaidPicker?.currentMoney ?: 0L
        val paidValid = alreadyPaid in 0L..totalMoney
        mAlreadyPaidError = if (paidValid) {
            null
        } else {
            getString(R.string.error_debt_already_paid_exceeds_total)
        }

        return descValid && dateValid && walletValid && paidValid
    }

    private fun onSaveChanges(mode: Mode) {
        if (!validate()) {
            return
        }
        if (mode == Mode.NEW_ITEM) {
            val listener = DialogInterface.OnClickListener { _, which ->
                updateDatabase(mode, which == DialogInterface.BUTTON_POSITIVE)
            }
            ThemedDialog.buildMaterialDialog(this)
                .setTitle(R.string.title_debt_insert_master_transaction)
                .setMessage(R.string.message_debt_insert_master_transaction)
                .setPositiveButton(android.R.string.yes, listener)
                .setNegativeButton(android.R.string.no, listener)
                .show()
        } else {
            updateDatabase(mode, false)
        }
    }

    private fun updateDatabase(mode: Mode, addMasterTransaction: Boolean) {
        val wallet = mWalletPicker?.currentWallet ?: return
        val contentValues = ContentValues().apply {
            put(Contract.Debt.TYPE, mDebtType.value)
            put(Contract.Debt.ICON, mIconPicker?.currentIcon?.toString() ?: "")
            put(Contract.Debt.DESCRIPTION, mDescription)
            val date = mDatePicker?.currentDateTime
            val dateStr = if (date != null) DateUtils.getSQLDateString(date) else ""
            put(Contract.Debt.DATE, dateStr)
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
            put(Contract.Debt.START_MONEY, mAlreadyPaidPicker?.currentMoney ?: 0L)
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
            ThemedDialog.buildMaterialDialog(this)
                .setTitle(R.string.title_error)
                .setMessage(R.string.error_wallet_currency_not_consistent)
                .setPositiveButton(android.R.string.ok, null)
                .show()
            return
        }
        setResult(Activity.RESULT_OK)
        finish()
    }

    override fun onIconChanged(tag: String?, icon: Icon?) {
        mIcon = icon
    }

    override fun onMoneyChanged(tag: String?, currency: CurrencyUnit?, money: Long) {
        when (tag) {
            TAG_MONEY_PICKER -> {
                mTotalMoney = money
                mCurrencySymbol = currency?.symbol ?: "?"
                mMoneyFormatted = mMoneyFormatter.getNotTintedString(
                    currency,
                    money,
                    MoneyFormatter.CurrencyMode.ALWAYS_HIDDEN
                )
            }
            TAG_ALREADY_PAID_PICKER -> {
                mAlreadyPaidMoney = money
                mAlreadyPaidFormatted = mMoneyFormatter.getNotTintedString(currency, money)
            }
        }
        if (mAlreadyPaidMoney <= mTotalMoney) {
            mAlreadyPaidError = null
        }
        val activeCurrency = currency ?: mWalletPicker?.currentWallet?.currency
        val remaining = (mTotalMoney - mAlreadyPaidMoney).coerceAtLeast(0L)
        mRemainingFormatted = mMoneyFormatter.getNotTintedString(activeCurrency, remaining)
    }

    override fun onDateTimeChanged(tag: String?, date: Date?) {
        when (tag) {
            TAG_DATE_PICKER -> {
                if (date != null) {
                    mDateFormatted = DateFormatter.getFormattedDate(date)
                    mDateError = null
                } else {
                    mDateFormatted = ""
                }
            }
            TAG_EXP_DATE_PICKER -> {
                mExpirationDateFormatted = if (date != null) {
                    DateFormatter.getFormattedDate(date)
                } else {
                    ""
                }
            }
        }
    }

    override fun onWalletChanged(tag: String?, wallet: Wallet?) {
        if (wallet != null) {
            mWalletName = wallet.name.orEmpty()
            mWalletIcon = wallet.icon
            mWalletCurrencyIso = wallet.currency?.iso
            mWalletError = null
            mMoneyPicker?.setCurrency(wallet.currency)
            mAlreadyPaidPicker?.setCurrency(wallet.currency)
        } else {
            mWalletName = ""
            mWalletIcon = null
            mWalletCurrencyIso = null
            mMoneyPicker?.setCurrency(null)
            mAlreadyPaidPicker?.setCurrency(null)
        }
    }

    override fun onPeopleChanged(tag: String?, people: Array<Person>?) {
        mPeopleNames = people?.joinToString(separator = ", ") { it.name.orEmpty() }.orEmpty()
    }

    override fun onPlaceChanged(tag: String?, place: Place?) {
        mPlaceName = place?.name.orEmpty()
    }

    companion object {
        const val TYPE = "NewEditDebtActivity::Argument::Type"

        private const val TAG_ICON_PICKER = "NewEditDebtActivity::Tag::IconPicker"
        private const val TAG_MONEY_PICKER = "NewEditDebtActivity::Tag::MoneyPicker"
        private const val TAG_ALREADY_PAID_PICKER = "NewEditDebtActivity::Tag::AlreadyPaidPicker"
        private const val TAG_DATE_PICKER = "NewEditDebtActivity::Tag::DatePicker"
        private const val TAG_EXP_DATE_PICKER = "NewEditDebtActivity::Tag::ExpDatePicker"
        private const val TAG_WALLET_PICKER = "NewEditDebtActivity::Tag::WalletPicker"
        private const val TAG_PERSON_PICKER = "NewEditDebtActivity::Tag::PersonPicker"
        private const val TAG_PLACE_PICKER = "NewEditDebtActivity::Tag::PlacePicker"

        private const val SS_TYPE_ORDINAL = "NewEditDebtActivity::SavedState::TypeOrdinal"
        private const val SS_DESCRIPTION = "NewEditDebtActivity::SavedState::Description"
        private const val SS_NOTE = "NewEditDebtActivity::SavedState::Note"
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NewEditDebtScreen(
    uiState: NewEditDebtUiState,
    appearance: FinancialAppearanceConfig,
    onNavigateBack: () -> Unit,
    onSaveClick: () -> Unit,
    onIconClick: () -> Unit,
    onAmountClick: () -> Unit,
    onAlreadyPaidClick: () -> Unit,
    onClearAlreadyPaidClick: () -> Unit,
    onDebtTypeChange: (Contract.DebtType) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onDateClick: () -> Unit,
    onExpirationDateClick: () -> Unit,
    onClearExpirationDateClick: () -> Unit,
    onWalletClick: () -> Unit,
    onPeopleClick: () -> Unit,
    onClearPeopleClick: () -> Unit,
    onPlaceClick: () -> Unit,
    onClearPlaceClick: () -> Unit,
    onNoteChange: (String) -> Unit
) {
    val isDark = appearance.isDark
    val colorScheme = MaterialTheme.colorScheme
    val itemSurface = segmentedListItemColor(colorScheme, isDark)

    ExpressiveScaffold(
        title = uiState.title,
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
                DebtAmountHeroCard(
                    uiState = uiState,
                    appearance = appearance,
                    onIconClick = onIconClick,
                    onAmountClick = onAmountClick
                )

                val types = listOf(
                    Contract.DebtType.DEBT to stringResource(id = R.string.menu_debt_tab_debt),
                    Contract.DebtType.CREDIT to stringResource(id = R.string.menu_debt_tab_credit)
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    types.forEachIndexed { index, (type, label) ->
                        SegmentedButton(
                            selected = uiState.debtType == type,
                            onClick = { onDebtTypeChange(type) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = types.size),
                            label = { Text(text = label, maxLines = 1) }
                        )
                    }
                }

                // Core debt / credit details + Already Paid/Received field
                val alreadyPaidLabel = stringResource(
                    id = if (uiState.debtType == Contract.DebtType.DEBT) {
                        R.string.hint_debt_already_paid
                    } else {
                        R.string.hint_credit_already_received
                    }
                )
                val alreadyPaidSupporting = stringResource(
                    id = if (uiState.debtType == Contract.DebtType.DEBT) {
                        R.string.hint_debt_already_paid_supporting
                    } else {
                        R.string.hint_credit_already_received_supporting
                    }
                )

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    DebtPickerRowCard(
                        label = alreadyPaidLabel,
                        value = uiState.alreadyPaidFormatted,
                        supportingText = alreadyPaidSupporting,
                        errorText = uiState.alreadyPaidError,
                        shape = expressiveSegmentedShape(0, 5),
                        containerColor = itemSurface,
                        leadingContent = {
                            ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_calculator_24dp)
                        },
                        trailingContent = if (uiState.alreadyPaidMoney > 0L) {
                            { DebtClearButton(onClick = onClearAlreadyPaidClick) }
                        } else {
                            null
                        },
                        onClick = onAlreadyPaidClick
                    )
                    DebtTextInputCard(
                        value = uiState.description,
                        label = stringResource(id = R.string.hint_description),
                        errorText = uiState.descriptionError,
                        iconRes = R.drawable.ic_format_align_left_black_24dp,
                        badgeIndex = 1,
                        shape = expressiveSegmentedShape(1, 5),
                        containerColor = itemSurface,
                        singleLine = false,
                        maxLines = 3,
                        capitalization = KeyboardCapitalization.Words,
                        onValueChange = onDescriptionChange
                    )
                    DebtPickerRowCard(
                        label = stringResource(id = R.string.hint_date),
                        value = uiState.dateFormatted,
                        errorText = uiState.dateError,
                        shape = expressiveSegmentedShape(2, 5),
                        containerColor = itemSurface,
                        leadingContent = {
                            ExpressiveShapeBadge(index = 2, iconRes = R.drawable.ic_today_black_24dp)
                        },
                        onClick = onDateClick
                    )
                    DebtPickerRowCard(
                        label = stringResource(id = R.string.hint_expiration_date),
                        value = uiState.expirationDateFormatted,
                        errorText = null,
                        shape = expressiveSegmentedShape(3, 5),
                        containerColor = itemSurface,
                        leadingContent = {
                            ExpressiveShapeBadge(index = 3, iconRes = R.drawable.ic_calendar_black_24dp)
                        },
                        trailingContent = if (uiState.expirationDateFormatted.isNotBlank()) {
                            { DebtClearButton(onClick = onClearExpirationDateClick) }
                        } else {
                            null
                        },
                        onClick = onExpirationDateClick
                    )
                    DebtPickerRowCard(
                        label = stringResource(id = R.string.hint_wallet),
                        value = uiState.walletName,
                        errorText = uiState.walletError,
                        shape = expressiveSegmentedShape(4, 5),
                        containerColor = itemSurface,
                        leadingContent = {
                            if (uiState.walletIcon != null) {
                                CategoryAvatar(
                                    icon = uiState.walletIcon,
                                    size = 40.dp,
                                    containerSurface = itemSurface,
                                    isDarkSurface = isDark
                                )
                            } else {
                                ExpressiveShapeBadge(index = 4, iconRes = R.drawable.ic_folder_black_24dp)
                            }
                        },
                        trailingContent = uiState.walletCurrencyIso?.takeIf { it.isNotBlank() }?.let { iso ->
                            {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = iso,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        },
                        onClick = onWalletClick
                    )
                }

                // Optional context group
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    ExpressiveSectionHeader(title = stringResource(id = R.string.title_fragment_item_debt))
                    DebtPickerRowCard(
                        label = stringResource(id = R.string.hint_people),
                        value = uiState.peopleNames,
                        errorText = null,
                        shape = expressiveSegmentedShape(0, 3),
                        containerColor = itemSurface,
                        leadingContent = {
                            ExpressiveShapeBadge(index = 5, iconRes = R.drawable.ic_people_black_24dp)
                        },
                        trailingContent = if (uiState.peopleNames.isNotBlank()) {
                            { DebtClearButton(onClick = onClearPeopleClick) }
                        } else {
                            null
                        },
                        onClick = onPeopleClick
                    )
                    DebtPickerRowCard(
                        label = stringResource(id = R.string.hint_place),
                        value = uiState.placeName,
                        errorText = null,
                        shape = expressiveSegmentedShape(1, 3),
                        containerColor = itemSurface,
                        leadingContent = {
                            ExpressiveShapeBadge(index = 6, iconRes = R.drawable.ic_place_24dp)
                        },
                        trailingContent = if (uiState.placeName.isNotBlank()) {
                            { DebtClearButton(onClick = onClearPlaceClick) }
                        } else {
                            null
                        },
                        onClick = onPlaceClick
                    )
                    DebtTextInputCard(
                        value = uiState.note,
                        label = stringResource(id = R.string.hint_note),
                        errorText = null,
                        iconRes = R.drawable.ic_content_paste_black_24dp,
                        badgeIndex = 7,
                        shape = expressiveSegmentedShape(2, 3),
                        containerColor = itemSurface,
                        singleLine = false,
                        maxLines = 4,
                        capitalization = KeyboardCapitalization.Sentences,
                        onValueChange = onNoteChange
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DebtAmountHeroCard(
    uiState: NewEditDebtUiState,
    appearance: FinancialAppearanceConfig,
    onIconClick: () -> Unit,
    onAmountClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val semanticColors = LocalCashLedgerColors.current
    val isCredit = uiState.debtType == Contract.DebtType.CREDIT
    val heroContainer by animateColorAsState(
        targetValue = if (isCredit) colorScheme.primaryContainer else colorScheme.secondaryContainer,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "DebtHeroContainer"
    )
    val onHeroContainer = if (isCredit) colorScheme.onPrimaryContainer else colorScheme.onSecondaryContainer
    val rawAmountColor = if (isCredit) {
        appearance.customIncomeColor ?: semanticColors.incomeColor
    } else {
        appearance.customExpenseColor ?: semanticColors.expenseColor
    }
    val amountColor = ensureReadableColor(rawAmountColor, heroContainer, isIncome = isCredit)
    val typeLabel = stringResource(
        id = if (isCredit) R.string.menu_debt_tab_credit else R.string.menu_debt_tab_debt
    )

    Surface(
        onClick = onAmountClick,
        modifier = Modifier
            .fillMaxWidth()
            .expressivePressScale(),
        shape = RoundedCornerShape(28.dp),
        color = heroContainer
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 14.dp)
                    .size(72.dp)
                    .clip(MaterialShapes.Cookie9Sided.toShape())
                    .background(colorScheme.onSurface.copy(alpha = 0.05f))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onIconClick,
                        shape = RoundedCornerShape(50),
                        color = colorScheme.surface.copy(alpha = 0.72f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CategoryAvatar(
                                icon = uiState.icon,
                                size = 24.dp,
                                containerSurface = colorScheme.surface,
                                isDarkSurface = appearance.isDark
                            )
                            Text(
                                text = typeLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onSurface
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colorScheme.surface.copy(alpha = 0.72f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_calculator_24dp),
                                contentDescription = null,
                                tint = onHeroContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = uiState.currencySymbol,
                                fontFamily = GoogleSansCodeFontFamily,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = onHeroContainer
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = uiState.currencySymbol,
                        fontFamily = GoogleSansCodeFontFamily,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Medium,
                        color = amountColor.copy(alpha = 0.85f),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Text(
                        text = uiState.moneyFormatted,
                        fontFamily = GoogleSansCodeFontFamily,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = amountColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (uiState.alreadyPaidMoney > 0L) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colorScheme.surface.copy(alpha = 0.65f)
                    ) {
                        Text(
                            text = "${stringResource(id = R.string.hint_debt_remaining)}: ${uiState.remainingFormatted}",
                            fontFamily = GoogleSansCodeFontFamily,
                            style = MaterialTheme.typography.labelLarge,
                            color = colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DebtTextInputCard(
    value: String,
    label: String,
    errorText: String?,
    iconRes: Int,
    badgeIndex: Int,
    shape: Shape,
    containerColor: Color,
    singleLine: Boolean,
    maxLines: Int,
    capitalization: KeyboardCapitalization,
    onValueChange: (String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val hasError = !errorText.isNullOrBlank()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = if (hasError) colorScheme.errorContainer.copy(alpha = 0.45f) else containerColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ExpressiveShapeBadge(index = badgeIndex, iconRes = iconRes)
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = { Text(text = label) },
                isError = hasError,
                supportingText = if (hasError && errorText != null) {
                    { Text(text = errorText) }
                } else {
                    null
                },
                singleLine = singleLine,
                maxLines = maxLines,
                keyboardOptions = KeyboardOptions(capitalization = capitalization),
                trailingIcon = if (value.isNotEmpty()) {
                    { DebtClearButton(onClick = { onValueChange("") }) }
                } else {
                    null
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                ),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DebtPickerRowCard(
    label: String,
    value: String,
    supportingText: String? = null,
    errorText: String?,
    shape: Shape,
    containerColor: Color,
    leadingContent: @Composable () -> Unit,
    trailingContent: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val hasError = !errorText.isNullOrBlank()
    val hasValue = value.isNotBlank()
    val cardColor = if (hasError) colorScheme.errorContainer.copy(alpha = 0.45f) else containerColor
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .expressivePressScale(interactionSource = interactionSource)
            .clip(shape)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        shape = shape,
        color = cardColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            leadingContent()
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (hasError) colorScheme.error else colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (hasValue) value else label,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (hasValue) FontWeight.Medium else FontWeight.Normal,
                    color = if (hasValue) {
                        colorScheme.onSurface
                    } else {
                        colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (hasError && errorText != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.error
                    )
                } else if (!supportingText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = supportingText,
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }
            if (trailingContent != null) {
                trailingContent()
            } else {
                Icon(
                    painter = painterResource(id = R.drawable.ic_chevron_right_black_24dp),
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DebtClearButton(onClick: () -> Unit) {
    FilledTonalIconButton(
        onClick = onClick,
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
