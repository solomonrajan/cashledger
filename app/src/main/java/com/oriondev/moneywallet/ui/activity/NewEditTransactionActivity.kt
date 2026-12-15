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
import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.fragment.app.FragmentManager
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Attachment
import com.oriondev.moneywallet.model.Category
import com.oriondev.moneywallet.model.CurrencyUnit
import com.oriondev.moneywallet.model.Event
import com.oriondev.moneywallet.model.Icon
import com.oriondev.moneywallet.model.Person
import com.oriondev.moneywallet.model.Place
import com.oriondev.moneywallet.model.Wallet
import com.oriondev.moneywallet.picker.AttachmentPicker
import com.oriondev.moneywallet.picker.CategoryPicker
import com.oriondev.moneywallet.picker.DateTimePicker
import com.oriondev.moneywallet.picker.EventPicker
import com.oriondev.moneywallet.picker.MoneyPicker
import com.oriondev.moneywallet.picker.PersonPicker
import com.oriondev.moneywallet.picker.PlacePicker
import com.oriondev.moneywallet.picker.WalletPicker
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.database.SQLiteDataException
import com.oriondev.moneywallet.storage.database.TransactionContentValuesBuilder
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity.Mode
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.screen.NewEditTransactionScreen
import com.oriondev.moneywallet.ui.screen.NewEditTransactionUiState
import com.oriondev.moneywallet.ui.screen.rememberFinancialAppearanceConfig
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.ui.view.theme.ThemedDialog
import com.oriondev.moneywallet.utils.CurrencyManager
import com.oriondev.moneywallet.utils.DateFormatter
import com.oriondev.moneywallet.utils.DateUtils
import com.oriondev.moneywallet.utils.IconLoader
import com.oriondev.moneywallet.utils.MoneyFormatter
import java.util.Date

/**
 * Pure Jetpack Compose Material Design 3 Expressive screen for creating and editing transactions.
 */
class NewEditTransactionActivity : ThemedActivity(),
    MoneyPicker.Controller,
    CategoryPicker.Controller,
    DateTimePicker.Controller,
    WalletPicker.SingleWalletController,
    EventPicker.Controller,
    PersonPicker.Controller,
    PlacePicker.Controller,
    AttachmentPicker.Controller {

    private data class InitialPickerValues(
        val money: Long = 0L,
        val category: Category? = null,
        val datetime: Date? = null,
        val wallet: Wallet? = null,
        val event: Event? = null,
        val people: Array<Person>? = null,
        val place: Place? = null,
        val attachments: ArrayList<Attachment>? = null
    )

    private var mMode: Mode = Mode.NEW_ITEM
    private var mItemId: Long = 0L

    private var mMoneyPicker: MoneyPicker? = null
    private var mCategoryPicker: CategoryPicker? = null
    private var mDateTimePicker: DateTimePicker? = null
    private var mWalletPicker: WalletPicker? = null
    private var mEventPicker: EventPicker? = null
    private var mPlacePicker: PlacePicker? = null
    private var mPersonPicker: PersonPicker? = null
    private var mAttachmentPicker: AttachmentPicker? = null
    private var mPartCategoryPicker: CategoryPicker? = null
    private var mPartMoneyPicker: MoneyPicker? = null

    private var mSplitPartsEditor: SplitPartsEditor? = null
    private var mRules = TransactionEditorRules()
    private var mCategoryFilledByRule = false

    private val mMoneyFormatter = MoneyFormatter.getInstance()

    // Reactive Compose state
    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)
    private var mTitle by mutableStateOf("")
    private var mCurrencySymbol by mutableStateOf("?")
    private var mMoneyFormatted by mutableStateOf("0.00")
    private var mCategoryDirection by mutableStateOf<Int?>(null)
    private var mTransactionType by mutableIntStateOf(TYPE_STANDARD)
    private var mDescription by mutableStateOf("")
    private var mShowCategoryField by mutableStateOf(true)
    private var mCategoryName by mutableStateOf("")
    private var mCategoryIcon by mutableStateOf<Icon?>(null)
    private var mCategoryError by mutableStateOf<String?>(null)
    private var mDateFormatted by mutableStateOf("")
    private var mTimeFormatted by mutableStateOf("")
    private var mDateError by mutableStateOf<String?>(null)
    private var mShowWalletField by mutableStateOf(true)
    private var mWalletName by mutableStateOf("")
    private var mWalletIcon by mutableStateOf<Icon?>(null)
    private var mWalletCurrencyIso by mutableStateOf<String?>(null)
    private var mWalletError by mutableStateOf<String?>(null)
    private var mEventName by mutableStateOf("")
    private var mPeopleNames by mutableStateOf("")
    private var mPlaceName by mutableStateOf("")
    private var mNote by mutableStateOf("")
    private var mConfirmed by mutableStateOf(true)
    private var mCountInTotal by mutableStateOf(true)
    private var mAttachments by mutableStateOf<List<Attachment>>(emptyList())

    internal val isWalletFieldVisible: Boolean get() = mShowWalletField
    internal val walletFieldText: String get() = mWalletName
    internal val isCategoryFieldVisible: Boolean get() = mShowCategoryField
    internal val descriptionFieldText: String get() = mDescription
    internal val peopleFieldText: String get() = mPeopleNames
    internal val isSplitActionVisible: Boolean get() = mSplitPartsEditor?.uiState?.offered == true
    internal val isSplitPartsVisible: Boolean get() = mSplitPartsEditor?.uiState?.parts?.isNotEmpty() == true
    internal val splitRemainingLabel: String get() = mSplitPartsEditor?.uiState?.remainingLabel.orEmpty()
    internal val splitRemainingText: String get() = mSplitPartsEditor?.uiState?.remainingFormatted.orEmpty()

    internal fun splitPartLabels(): List<String> {
        return mSplitPartsEditor?.uiState?.parts?.map { it.category.name.orEmpty() } ?: emptyList()
    }

    internal fun triggerSave() {
        onSaveChanges(mMode)
    }

    internal fun triggerAddSplitPart() {
        mSplitPartsEditor?.openAddPart()
    }

    internal fun openSplitPartActions(index: Int) {
        mSplitPartsEditor?.showPartActions(index)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        parseIntentModeAndId()
        mTheme = ThemeEngine.getTheme()
        mTitle = getString(
            when (mMode) {
                Mode.NEW_ITEM -> R.string.title_activity_new_transaction
                Mode.EDIT_ITEM -> R.string.title_activity_edit_transaction
            }
        )
        mSplitPartsEditor = SplitPartsEditor(this) {
            validateCategoryField()
        }

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    mAttachmentPicker?.cleanUp(true)
                    finish()
                }
            }
        )

        setContent {
            CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                val appearance = rememberFinancialAppearanceConfig(mTheme, themeVersion = mThemeVersion)
                val uiState = NewEditTransactionUiState(
                    title = mTitle,
                    currencySymbol = mCurrencySymbol,
                    moneyFormatted = mMoneyFormatted,
                    categoryDirection = mCategoryDirection,
                    transactionType = mTransactionType,
                    description = mDescription,
                    showCategoryField = mShowCategoryField,
                    categoryName = mCategoryName,
                    categoryIcon = mCategoryIcon,
                    categoryError = mCategoryError,
                    dateFormatted = mDateFormatted,
                    timeFormatted = mTimeFormatted,
                    dateError = mDateError,
                    showWalletField = mShowWalletField,
                    walletName = mWalletName,
                    walletIcon = mWalletIcon,
                    walletCurrencyIso = mWalletCurrencyIso,
                    walletError = mWalletError,
                    eventName = mEventName,
                    peopleNames = mPeopleNames,
                    placeName = mPlaceName,
                    note = mNote,
                    confirmed = mConfirmed,
                    countInTotal = mCountInTotal,
                    attachments = mAttachments,
                    splitState = mSplitPartsEditor?.uiState ?: SplitEditorUiState()
                )
                NewEditTransactionScreen(
                    uiState = uiState,
                    appearance = appearance,
                    onNavigateBack = { onBackPressedDispatcher.onBackPressed() },
                    onAttachClick = { mAttachmentPicker?.showPicker() },
                    onSaveClick = { onSaveChanges(mMode) },
                    onAmountClick = { mMoneyPicker?.showPicker() },
                    onDescriptionChange = { mDescription = it },
                    onDescriptionFocusLost = { fillCategoryFromRules() },
                    onCategoryClick = { mCategoryPicker?.showPicker() },
                    onDateClick = { mDateTimePicker?.showDatePicker() },
                    onTimeClick = { mDateTimePicker?.showTimePicker() },
                    onWalletClick = { mWalletPicker?.showSingleWalletPicker() },
                    onAddSplitPartClick = { mSplitPartsEditor?.openAddPart() },
                    onSplitPartClick = { index -> mSplitPartsEditor?.showPartActions(index) },
                    onEventClick = { mEventPicker?.showPicker(mDateTimePicker?.currentDateTime) },
                    onClearEventClick = { mEventPicker?.currentEvent = null },
                    onPeopleClick = { mPersonPicker?.showPicker() },
                    onClearPeopleClick = { mPersonPicker?.setPeople(null) },
                    onPlaceClick = { mPlacePicker?.showPicker() },
                    onClearPlaceClick = { mPlacePicker?.currentPlace = null },
                    onNoteChange = { mNote = it },
                    onConfirmedChange = { mConfirmed = it },
                    onCountInTotalChange = { mCountInTotal = it },
                    onAttachmentClick = { attachment -> Attachment.openAttachment(this, attachment) },
                    onAttachmentDeleteClick = { attachment -> mAttachmentPicker?.remove(attachment) }
                )
            }
        }

        if (!initializeEditor(savedInstanceState)) {
            return
        }
    }

    @Suppress("DEPRECATION")
    private fun parseIntentModeAndId() {
        val extraMode = intent.getSerializableExtra(NewEditItemActivity.MODE) as? Mode
        mMode = extraMode ?: Mode.NEW_ITEM
        mItemId = intent.getLongExtra(NewEditItemActivity.ID, 0L)
    }

    @Suppress("DEPRECATION")
    private fun initializeEditor(savedInstanceState: Bundle?): Boolean {
        val initial = if (savedInstanceState == null) {
            loadInitialPickerValues() ?: return false
        } else {
            val restored = savedInstanceState.getSerializable(SS_RULES) as? TransactionEditorRules
            if (restored != null) {
                mRules = restored
            }
            mDescription = savedInstanceState.getString(SS_DESCRIPTION, "")
            mNote = savedInstanceState.getString(SS_NOTE, "")
            mConfirmed = savedInstanceState.getBoolean(SS_CONFIRMED, true)
            mCountInTotal = savedInstanceState.getBoolean(SS_COUNT_IN_TOTAL, true)
            mCategoryFilledByRule = savedInstanceState.getBoolean(SS_CATEGORY_FILLED_BY_RULE, false)
            mSplitPartsEditor?.restoreState(savedInstanceState)
            InitialPickerValues()
        }

        if (savedInstanceState == null && initial.category != null) {
            mRules.isDebtPayment = TransactionEditorRules.isDebtPaymentTag(initial.category.tag)
        }

        mTransactionType = mRules.type
        mShowCategoryField = !mRules.hidesCategoryField()
        mShowWalletField = !mRules.hidesWalletField()

        attachPickers(initial)

        if (savedInstanceState == null) {
            fillFieldsFromIntent(intent)
            if (mMode == Mode.NEW_ITEM && intent.getBooleanExtra(AUTO_OPEN_CALCULATOR, false)) {
                supportFragmentManager.executePendingTransactions()
                mMoneyPicker?.showPicker()
            }
        }
        return true
    }

    private fun attachPickers(initial: InitialPickerValues) {
        val fragmentManager: FragmentManager = supportFragmentManager
        val moneyPicker = MoneyPicker.createPicker(fragmentManager, TAG_MONEY_PICKER, null, initial.money)
        val categoryPicker = CategoryPicker.createPicker(fragmentManager, TAG_CATEGORY_PICKER, initial.category)
        mMoneyPicker = moneyPicker
        mCategoryPicker = categoryPicker
        mDateTimePicker = DateTimePicker.createPicker(fragmentManager, TAG_DATETIME_PICKER, initial.datetime)
        mWalletPicker = WalletPicker.createPicker(fragmentManager, TAG_WALLET_PICKER, initial.wallet)
        mEventPicker = EventPicker.createPicker(fragmentManager, TAG_EVENT_PICKER, initial.event)
        mPersonPicker = PersonPicker.createPicker(fragmentManager, TAG_PERSON_PICKER, initial.people)
        mPlacePicker = PlacePicker.createPicker(fragmentManager, TAG_PLACE_PICKER, initial.place)
        mAttachmentPicker = AttachmentPicker.createPicker(fragmentManager, TAG_ATTACHMENT_PICKER, initial.attachments)
        val partCategoryPicker = CategoryPicker.createPicker(
            fragmentManager,
            TAG_PART_CATEGORY_PICKER,
            null as Category?
        )
        val partMoneyPicker = MoneyPicker.createPicker(fragmentManager, TAG_PART_MONEY_PICKER, null, 0L)
        mPartCategoryPicker = partCategoryPicker
        mPartMoneyPicker = partMoneyPicker
        mSplitPartsEditor?.attach(mRules, moneyPicker, categoryPicker, partCategoryPicker, partMoneyPicker)
    }

    private fun loadInitialPickerValues(): InitialPickerValues? {
        val duplicateId = if (mMode == Mode.NEW_ITEM) intent.getLongExtra(DUPLICATE_ID, 0L) else 0L
        val duplicating = duplicateId > 0L && isPlainTransaction(contentResolver, duplicateId)
        if (mMode == Mode.EDIT_ITEM || duplicating) {
            return loadExistingOrDuplicatedTransaction(
                targetId = if (duplicating) duplicateId else mItemId,
                duplicating = duplicating
            )
        }
        mRules.type = intent.getIntExtra(TYPE, TYPE_STANDARD)
        val initial = when (mRules.type) {
            TYPE_STANDARD -> loadStandardDefaults()
            TYPE_TRANSFER -> {
                val transferIntent = Intent(this, NewEditTransferActivity::class.java).apply {
                    if (intent.getBooleanExtra(AUTO_OPEN_CALCULATOR, false)) {
                        putExtra(NewEditTransferActivity.AUTO_OPEN_CALCULATOR, true)
                    }
                }
                startActivity(transferIntent)
                finish()
                return null
            }
            TYPE_DEBT -> loadDebtPrefill()
            TYPE_SAVING -> loadSavingPrefill() ?: return null
            TYPE_MODEL -> loadModelPrefill().also { mRules.type = TYPE_STANDARD }
            else -> InitialPickerValues()
        }
        return initial.copy(datetime = Date())
    }

    private fun loadExistingOrDuplicatedTransaction(
        targetId: Long,
        duplicating: Boolean
    ): InitialPickerValues? {
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_TRANSACTIONS, targetId)
        var money = 0L
        var category: Category? = null
        var datetime: Date? = if (duplicating) Date() else null
        var wallet: Wallet? = null
        var event: Event? = null
        var place: Place? = null

        val projection = arrayOf(
            Contract.Transaction.MONEY,
            Contract.Transaction.DATE,
            Contract.Transaction.DESCRIPTION,
            Contract.Transaction.CATEGORY_ID,
            Contract.Transaction.CATEGORY_NAME,
            Contract.Transaction.CATEGORY_ICON,
            Contract.Transaction.CATEGORY_TYPE,
            Contract.Transaction.CATEGORY_TAG,
            Contract.Transaction.TYPE,
            Contract.Transaction.WALLET_ID,
            Contract.Transaction.WALLET_NAME,
            Contract.Transaction.WALLET_ICON,
            Contract.Transaction.WALLET_CURRENCY,
            Contract.Transaction.PLACE_ID,
            Contract.Transaction.PLACE_NAME,
            Contract.Transaction.PLACE_ICON,
            Contract.Transaction.PLACE_ADDRESS,
            Contract.Transaction.PLACE_LATITUDE,
            Contract.Transaction.PLACE_LONGITUDE,
            Contract.Transaction.NOTE,
            Contract.Transaction.EVENT_ID,
            Contract.Transaction.EVENT_NAME,
            Contract.Transaction.EVENT_ICON,
            Contract.Transaction.EVENT_START_DATE,
            Contract.Transaction.EVENT_END_DATE,
            Contract.Transaction.SAVING_ID,
            Contract.Transaction.DEBT_ID,
            Contract.Transaction.RECURRENCE_ID,
            Contract.Transaction.CONFIRMED,
            Contract.Transaction.COUNT_IN_TOTAL
        )
        contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                money = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Transaction.MONEY))
                if (!duplicating) {
                    datetime = DateUtils.getDateFromSQLDateTimeString(
                        cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transaction.DATE))
                    )
                }
                mDescription = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transaction.DESCRIPTION)).orEmpty()
                category = readCategoryFromCursor(
                    cursor = cursor,
                    idCol = Contract.Transaction.CATEGORY_ID,
                    nameCol = Contract.Transaction.CATEGORY_NAME,
                    iconCol = Contract.Transaction.CATEGORY_ICON,
                    typeCol = Contract.Transaction.CATEGORY_TYPE,
                    tagCol = Contract.Transaction.CATEGORY_TAG
                )
                mRules.type = cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Transaction.TYPE))
                wallet = readWalletFromCursor(
                    cursor = cursor,
                    idCol = Contract.Transaction.WALLET_ID,
                    nameCol = Contract.Transaction.WALLET_NAME,
                    iconCol = Contract.Transaction.WALLET_ICON,
                    currencyCol = Contract.Transaction.WALLET_CURRENCY
                )
                place = readPlaceFromCursor(
                    cursor = cursor,
                    idCol = Contract.Transaction.PLACE_ID,
                    nameCol = Contract.Transaction.PLACE_NAME,
                    iconCol = Contract.Transaction.PLACE_ICON,
                    addressCol = Contract.Transaction.PLACE_ADDRESS,
                    latCol = Contract.Transaction.PLACE_LATITUDE,
                    lonCol = Contract.Transaction.PLACE_LONGITUDE
                )
                mNote = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transaction.NOTE)).orEmpty()
                event = readEventFromCursor(
                    cursor = cursor,
                    idCol = Contract.Transaction.EVENT_ID,
                    nameCol = Contract.Transaction.EVENT_NAME,
                    iconCol = Contract.Transaction.EVENT_ICON,
                    startCol = Contract.Transaction.EVENT_START_DATE,
                    endCol = Contract.Transaction.EVENT_END_DATE
                )
                if (!cursor.isNull(cursor.getColumnIndexOrThrow(Contract.Transaction.DEBT_ID))) {
                    mRules.debtId = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Transaction.DEBT_ID))
                }
                if (!cursor.isNull(cursor.getColumnIndexOrThrow(Contract.Transaction.SAVING_ID))) {
                    mRules.savingId = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Transaction.SAVING_ID))
                }
                mRules.isRecurrent = !duplicating && !cursor.isNull(
                    cursor.getColumnIndexOrThrow(Contract.Transaction.RECURRENCE_ID)
                )
                mConfirmed = cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Transaction.CONFIRMED)) == 1
                mCountInTotal = cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Transaction.COUNT_IN_TOTAL)) == 1
            }
        }

        if (mRules.offersSplit()) {
            readParts(contentResolver, Uri.withAppendedPath(uri, "splits"))
        }

        if (mRules.type == TYPE_TRANSFER && redirectTransferTransaction(mItemId)) {
            return null
        }

        val people = loadPeopleForUri(Uri.withAppendedPath(uri, "people"))
        val attachments = if (duplicating) null else loadAttachmentsForUri(Uri.withAppendedPath(uri, "attachments"))
        return InitialPickerValues(
            money = money,
            category = category,
            datetime = datetime,
            wallet = wallet,
            event = event,
            people = people,
            place = place,
            attachments = attachments
        )
    }

    private fun redirectTransferTransaction(transactionId: Long): Boolean {
        val transferProjection = arrayOf(Contract.Transfer.ID)
        val selection = "${Contract.Transfer.TRANSACTION_FROM_ID} = ? OR " +
            "${Contract.Transfer.TRANSACTION_TO_ID} = ? OR " +
            "${Contract.Transfer.TRANSACTION_TAX_ID} = ?"
        val idArg = transactionId.toString()
        val selectionArgs = arrayOf(idArg, idArg, idArg)
        contentResolver.query(
            DataContentProvider.CONTENT_TRANSFERS,
            transferProjection,
            selection,
            selectionArgs,
            null
        )?.use { transferCursor ->
            if (transferCursor.moveToFirst()) {
                val transferId = transferCursor.getLong(transferCursor.getColumnIndexOrThrow(Contract.Transfer.ID))
                val editIntent = Intent(this, NewEditTransferActivity::class.java).apply {
                    putExtra(NewEditItemActivity.MODE, Mode.EDIT_ITEM)
                    putExtra(NewEditItemActivity.ID, transferId)
                }
                startActivity(editIntent)
                finish()
                return true
            }
        }
        return false
    }

    private fun loadStandardDefaults(): InitialPickerValues {
        val projection = arrayOf(
            Contract.Wallet.ID,
            Contract.Wallet.NAME,
            Contract.Wallet.ICON,
            Contract.Wallet.CURRENCY,
            Contract.Wallet.START_MONEY,
            Contract.Wallet.TOTAL_MONEY
        )
        val currentWallet = intent.getLongExtra(WALLET_ID, PreferenceManager.getCurrentWallet())
        val walletUri = if (currentWallet == PreferenceManager.TOTAL_WALLET_ID) {
            DataContentProvider.CONTENT_WALLETS
        } else {
            ContentUris.withAppendedId(DataContentProvider.CONTENT_WALLETS, currentWallet)
        }
        var wallet: Wallet? = null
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

        var people: Array<Person>? = null
        if (intent.hasExtra(PERSON_ID)) {
            val personUri = ContentUris.withAppendedId(
                DataContentProvider.CONTENT_PEOPLE,
                intent.getLongExtra(PERSON_ID, 0L)
            )
            people = loadPeopleForUri(personUri)
        }
        return InitialPickerValues(wallet = wallet, people = people)
    }

    private fun loadDebtPrefill(): InitialPickerValues {
        val debtId = intent.getLongExtra(DEBT_ID, 0L)
        mRules.debtId = debtId
        var money = 0L
        var debtType: Contract.DebtType? = null
        var wallet: Wallet? = null
        var place: Place? = null
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_DEBTS, debtId)
        val projection = arrayOf(
            Contract.Debt.TYPE,
            Contract.Debt.DESCRIPTION,
            Contract.Debt.MONEY,
            Contract.Debt.PROGRESS,
            Contract.Debt.WALLET_ID,
            Contract.Debt.WALLET_NAME,
            Contract.Debt.WALLET_ICON,
            Contract.Debt.WALLET_CURRENCY,
            Contract.Debt.PLACE_ID,
            Contract.Debt.PLACE_NAME,
            Contract.Debt.PLACE_ICON,
            Contract.Debt.PLACE_ADDRESS,
            Contract.Debt.PLACE_LATITUDE,
            Contract.Debt.PLACE_LONGITUDE
        )
        contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                debtType = Contract.DebtType.fromValue(
                    cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Debt.TYPE))
                )
                mDescription = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Debt.DESCRIPTION)).orEmpty()
                if (TransactionEditorRules.settlesInFull(intent.getIntExtra(DEBT_ACTION, 0))) {
                    money = TransactionEditorRules.settleDebtPrefill(
                        cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Debt.MONEY)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Debt.PROGRESS))
                    )
                }
                wallet = readWalletFromCursor(
                    cursor = cursor,
                    idCol = Contract.Debt.WALLET_ID,
                    nameCol = Contract.Debt.WALLET_NAME,
                    iconCol = Contract.Debt.WALLET_ICON,
                    currencyCol = Contract.Debt.WALLET_CURRENCY
                )
                place = readPlaceFromCursor(
                    cursor = cursor,
                    idCol = Contract.Debt.PLACE_ID,
                    nameCol = Contract.Debt.PLACE_NAME,
                    iconCol = Contract.Debt.PLACE_ICON,
                    addressCol = Contract.Debt.PLACE_ADDRESS,
                    latCol = Contract.Debt.PLACE_LATITUDE,
                    lonCol = Contract.Debt.PLACE_LONGITUDE
                )
            }
        }
        val people = loadPeopleForUri(Uri.withAppendedPath(uri, "people"))
        val resolvedDebtType = debtType ?: TransactionEditorRules.debtTypeFor(intent.getIntExtra(DEBT_ACTION, 0))
        val debtTag = TransactionEditorRules.debtCategoryTag(resolvedDebtType)
        val category = if (debtTag != null) queryCategoryByTag(debtTag) else null
        return InitialPickerValues(
            money = money,
            category = category,
            wallet = wallet,
            people = people,
            place = place
        )
    }

    private fun loadSavingPrefill(): InitialPickerValues? {
        val savingId = intent.getLongExtra(SAVING_ID, 0L)
        mRules.savingId = savingId
        var startMoney = 0L
        var money = 0L
        var wallet: Wallet? = null
        val savingUri = ContentUris.withAppendedId(DataContentProvider.CONTENT_SAVINGS, savingId)
        val savingProjection = arrayOf(
            Contract.Saving.START_MONEY,
            Contract.Saving.WALLET_ID,
            Contract.Saving.WALLET_NAME,
            Contract.Saving.WALLET_ICON,
            Contract.Saving.WALLET_CURRENCY
        )
        contentResolver.query(savingUri, savingProjection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                startMoney = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Saving.START_MONEY))
                wallet = readWalletFromCursor(
                    cursor = cursor,
                    idCol = Contract.Saving.WALLET_ID,
                    nameCol = Contract.Saving.WALLET_NAME,
                    iconCol = Contract.Saving.WALLET_ICON,
                    currencyCol = Contract.Saving.WALLET_CURRENCY
                )
            }
        }
        val action = intent.getIntExtra(SAVING_ACTION, 0)
        val savingTag = TransactionEditorRules.savingCategoryTag(action)
        if (savingTag == null) {
            finish()
            return null
        }
        if (TransactionEditorRules.completesTheSaving(action)) {
            val lowest = readLowestSavingBalanceFrom(
                contentResolver,
                savingUri,
                startMoney,
                DateUtils.getSQLDateTimeString(Date()),
                -1L
            )
            money = TransactionEditorRules.withdrawEverythingPrefill(lowest)
            mRules.isSavingCompleted = true
        }
        val category = queryCategoryByTag(savingTag)
        return InitialPickerValues(money = money, category = category, wallet = wallet)
    }

    private fun loadModelPrefill(): InitialPickerValues {
        val modelId = intent.getLongExtra(MODEL_ID, 0L)
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_TRANSACTION_MODELS, modelId)
        var money = 0L
        var category: Category? = null
        var wallet: Wallet? = null
        var place: Place? = null
        var event: Event? = null
        val projection = arrayOf(
            Contract.TransactionModel.MONEY,
            Contract.TransactionModel.DESCRIPTION,
            Contract.TransactionModel.CATEGORY_ID,
            Contract.TransactionModel.CATEGORY_NAME,
            Contract.TransactionModel.CATEGORY_ICON,
            Contract.TransactionModel.CATEGORY_TYPE,
            Contract.TransactionModel.WALLET_ID,
            Contract.TransactionModel.WALLET_NAME,
            Contract.TransactionModel.WALLET_ICON,
            Contract.TransactionModel.WALLET_CURRENCY,
            Contract.TransactionModel.PLACE_ID,
            Contract.TransactionModel.PLACE_NAME,
            Contract.TransactionModel.PLACE_ICON,
            Contract.TransactionModel.PLACE_ADDRESS,
            Contract.TransactionModel.PLACE_LATITUDE,
            Contract.TransactionModel.PLACE_LONGITUDE,
            Contract.TransactionModel.NOTE,
            Contract.TransactionModel.EVENT_ID,
            Contract.TransactionModel.EVENT_NAME,
            Contract.TransactionModel.EVENT_ICON,
            Contract.TransactionModel.EVENT_START_DATE,
            Contract.TransactionModel.EVENT_END_DATE,
            Contract.TransactionModel.CONFIRMED,
            Contract.TransactionModel.COUNT_IN_TOTAL
        )
        contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                money = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.TransactionModel.MONEY))
                mDescription = cursor.getString(
                    cursor.getColumnIndexOrThrow(Contract.TransactionModel.DESCRIPTION)
                ).orEmpty()
                category = readCategoryFromCursor(
                    cursor = cursor,
                    idCol = Contract.TransactionModel.CATEGORY_ID,
                    nameCol = Contract.TransactionModel.CATEGORY_NAME,
                    iconCol = Contract.TransactionModel.CATEGORY_ICON,
                    typeCol = Contract.TransactionModel.CATEGORY_TYPE,
                    tagCol = null
                )
                wallet = readWalletFromCursor(
                    cursor = cursor,
                    idCol = Contract.TransactionModel.WALLET_ID,
                    nameCol = Contract.TransactionModel.WALLET_NAME,
                    iconCol = Contract.TransactionModel.WALLET_ICON,
                    currencyCol = Contract.TransactionModel.WALLET_CURRENCY
                )
                place = readPlaceFromCursor(
                    cursor = cursor,
                    idCol = Contract.TransactionModel.PLACE_ID,
                    nameCol = Contract.TransactionModel.PLACE_NAME,
                    iconCol = Contract.TransactionModel.PLACE_ICON,
                    addressCol = Contract.TransactionModel.PLACE_ADDRESS,
                    latCol = Contract.TransactionModel.PLACE_LATITUDE,
                    lonCol = Contract.TransactionModel.PLACE_LONGITUDE
                )
                mNote = cursor.getString(cursor.getColumnIndexOrThrow(Contract.TransactionModel.NOTE)).orEmpty()
                event = readEventFromCursor(
                    cursor = cursor,
                    idCol = Contract.TransactionModel.EVENT_ID,
                    nameCol = Contract.TransactionModel.EVENT_NAME,
                    iconCol = Contract.TransactionModel.EVENT_ICON,
                    startCol = Contract.TransactionModel.EVENT_START_DATE,
                    endCol = Contract.TransactionModel.EVENT_END_DATE
                )
                mConfirmed = cursor.getInt(cursor.getColumnIndexOrThrow(Contract.TransactionModel.CONFIRMED)) == 1
                mCountInTotal = cursor.getInt(
                    cursor.getColumnIndexOrThrow(Contract.TransactionModel.COUNT_IN_TOTAL)
                ) == 1
            }
        }
        return InitialPickerValues(
            money = money,
            category = category,
            wallet = wallet,
            event = event,
            place = place
        )
    }

    private fun queryCategoryByTag(tag: String): Category? {
        val projection = arrayOf(
            Contract.Category.ID,
            Contract.Category.NAME,
            Contract.Category.ICON,
            Contract.Category.TYPE,
            Contract.Category.TAG
        )
        contentResolver.query(
            DataContentProvider.CONTENT_CATEGORIES,
            projection,
            "${Contract.Category.TAG} = ?",
            arrayOf(tag),
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                return readCategoryFromCursor(
                    cursor = cursor,
                    idCol = Contract.Category.ID,
                    nameCol = Contract.Category.NAME,
                    iconCol = Contract.Category.ICON,
                    typeCol = Contract.Category.TYPE,
                    tagCol = Contract.Category.TAG
                )
            }
        }
        return null
    }

    private fun loadPeopleForUri(uri: Uri): Array<Person>? {
        val projection = arrayOf(Contract.Person.ID, Contract.Person.NAME, Contract.Person.ICON)
        contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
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

    private fun loadAttachmentsForUri(uri: Uri): ArrayList<Attachment> {
        val attachments = ArrayList<Attachment>()
        val projection = arrayOf(
            Contract.Attachment.ID,
            Contract.Attachment.FILE,
            Contract.Attachment.NAME,
            Contract.Attachment.TYPE,
            Contract.Attachment.SIZE
        )
        contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            while (cursor.moveToNext()) {
                attachments.add(
                    Attachment(
                        cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Attachment.ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(Contract.Attachment.FILE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(Contract.Attachment.NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(Contract.Attachment.TYPE)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Attachment.SIZE))
                    )
                )
            }
        }
        return attachments
    }

    private fun readCategoryFromCursor(
        cursor: Cursor,
        idCol: String,
        nameCol: String,
        iconCol: String,
        typeCol: String,
        tagCol: String?
    ): Category {
        val tag = if (tagCol != null) cursor.getString(cursor.getColumnIndexOrThrow(tagCol)) else null
        return Category(
            cursor.getLong(cursor.getColumnIndexOrThrow(idCol)),
            cursor.getString(cursor.getColumnIndexOrThrow(nameCol)),
            IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(iconCol))),
            Contract.CategoryType.fromValue(cursor.getInt(cursor.getColumnIndexOrThrow(typeCol)))
                ?: Contract.CategoryType.EXPENSE,
            tag
        )
    }

    private fun readWalletFromCursor(
        cursor: Cursor,
        idCol: String,
        nameCol: String,
        iconCol: String,
        currencyCol: String
    ): Wallet {
        return Wallet(
            cursor.getLong(cursor.getColumnIndexOrThrow(idCol)),
            cursor.getString(cursor.getColumnIndexOrThrow(nameCol)),
            IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(iconCol))),
            CurrencyManager.getCurrency(cursor.getString(cursor.getColumnIndexOrThrow(currencyCol))),
            0L,
            0L
        )
    }

    private fun readPlaceFromCursor(
        cursor: Cursor,
        idCol: String,
        nameCol: String,
        iconCol: String,
        addressCol: String,
        latCol: String,
        lonCol: String
    ): Place? {
        val idIndex = cursor.getColumnIndexOrThrow(idCol)
        if (cursor.isNull(idIndex)) {
            return null
        }
        val latIndex = cursor.getColumnIndexOrThrow(latCol)
        val lonIndex = cursor.getColumnIndexOrThrow(lonCol)
        val lat = if (cursor.isNull(latIndex)) null else cursor.getDouble(latIndex)
        val lon = if (cursor.isNull(lonIndex)) null else cursor.getDouble(lonIndex)
        return Place(
            cursor.getLong(idIndex),
            cursor.getString(cursor.getColumnIndexOrThrow(nameCol)),
            IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(iconCol))),
            cursor.getString(cursor.getColumnIndexOrThrow(addressCol)),
            lat,
            lon
        )
    }

    private fun readEventFromCursor(
        cursor: Cursor,
        idCol: String,
        nameCol: String,
        iconCol: String,
        startCol: String,
        endCol: String
    ): Event? {
        val idIndex = cursor.getColumnIndexOrThrow(idCol)
        if (cursor.isNull(idIndex)) {
            return null
        }
        return Event(
            cursor.getLong(idIndex),
            cursor.getString(cursor.getColumnIndexOrThrow(nameCol)),
            IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(iconCol))),
            DateUtils.getDateFromSQLDateString(cursor.getString(cursor.getColumnIndexOrThrow(startCol))),
            DateUtils.getDateFromSQLDateString(cursor.getString(cursor.getColumnIndexOrThrow(endCol)))
        )
    }

    private fun fillCategoryFromRules() {
        if (mMode != Mode.NEW_ITEM || mRules.hidesCategoryField()) {
            return
        }
        if (mCategoryPicker?.isSelected == true && !mCategoryFilledByRule) {
            return
        }
        val category = if (TextUtils.isEmpty(mDescription)) {
            null
        } else {
            readCategoryNamedBy(contentResolver, mDescription)
        }
        if (category == null && !mCategoryFilledByRule) {
            return
        }
        mCategoryPicker?.setCategory(category)
        mCategoryFilledByRule = category != null
    }

    @Suppress("DEPRECATION")
    private fun fillFieldsFromIntent(intent: Intent) {
        if (Intent.ACTION_SEND == intent.action) {
            val fileUri = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
            if (fileUri != null) {
                mAttachmentPicker?.addFileFromUri(fileUri)
            }
        }
        if (Intent.ACTION_SEND_MULTIPLE == intent.action) {
            val fileUris = intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM)
            if (fileUris != null) {
                for (uri in fileUris) {
                    if (uri != null) {
                        mAttachmentPicker?.addFileFromUri(uri)
                    }
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putSerializable(SS_RULES, mRules)
        outState.putString(SS_DESCRIPTION, mDescription)
        outState.putString(SS_NOTE, mNote)
        outState.putBoolean(SS_CONFIRMED, mConfirmed)
        outState.putBoolean(SS_COUNT_IN_TOTAL, mCountInTotal)
        outState.putBoolean(SS_CATEGORY_FILLED_BY_RULE, mCategoryFilledByRule)
        mSplitPartsEditor?.saveState(outState)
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

    private fun readParts(contentResolver: ContentResolver, uri: Uri) {
        val projection = arrayOf(
            Contract.TransactionSplit.CATEGORY_ID,
            Contract.TransactionSplit.CATEGORY_NAME,
            Contract.TransactionSplit.CATEGORY_ICON,
            Contract.TransactionSplit.CATEGORY_TYPE,
            Contract.TransactionSplit.MONEY,
            Contract.TransactionSplit.NOTE
        )
        contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            val typeIndex = cursor.getColumnIndexOrThrow(Contract.TransactionSplit.CATEGORY_TYPE)
            val idIndex = cursor.getColumnIndexOrThrow(Contract.TransactionSplit.CATEGORY_ID)
            val nameIndex = cursor.getColumnIndexOrThrow(Contract.TransactionSplit.CATEGORY_NAME)
            val iconIndex = cursor.getColumnIndexOrThrow(Contract.TransactionSplit.CATEGORY_ICON)
            val moneyIndex = cursor.getColumnIndexOrThrow(Contract.TransactionSplit.MONEY)
            val noteIndex = cursor.getColumnIndexOrThrow(Contract.TransactionSplit.NOTE)
            while (cursor.moveToNext()) {
                val categoryType = if (cursor.isNull(typeIndex)) {
                    null
                } else {
                    Contract.CategoryType.fromValue(cursor.getInt(typeIndex))
                }
                val category = Category(
                    cursor.getLong(idIndex),
                    cursor.getString(nameIndex),
                    IconLoader.parse(cursor.getString(iconIndex)),
                    categoryType
                )
                mSplitPartsEditor?.addPart(
                    category,
                    cursor.getLong(moneyIndex),
                    cursor.getString(noteIndex)
                )
            }
        }
    }

    private fun validateDateField(): Boolean {
        val valid = mDateTimePicker?.isSelected == true
        mDateError = if (valid) null else getString(R.string.error_input_missing_date)
        return valid
    }

    private fun validateCategoryField(): Boolean {
        val valid = mCategoryPicker?.isSelected == true
        mCategoryError = if (valid) null else getString(R.string.error_input_missing_category)
        return valid
    }

    private fun validateWalletField(): Boolean {
        val valid = mWalletPicker?.isSelected == true
        mWalletError = if (valid) null else getString(R.string.error_input_missing_wallet)
        return valid
    }

    private fun validate(): Boolean {
        val dateValid = validateDateField()
        val categoryValid = validateCategoryField()
        val walletValid = validateWalletField()
        if (!dateValid || !categoryValid || !walletValid) {
            return false
        }
        if (mAttachmentPicker?.areAllAttachmentsReady() != true) {
            return false
        }
        return validateSavingWithdraw()
    }

    private fun readLowestSavingBalanceFrom(
        contentResolver: ContentResolver,
        savingUri: Uri,
        startMoney: Long,
        from: String,
        excludedId: Long
    ): Long? {
        val projection = arrayOf(
            Contract.Transaction.ID,
            Contract.Transaction.DATE,
            Contract.Transaction.MONEY,
            Contract.Transaction.DIRECTION,
            Contract.Transaction.CONFIRMED
        )
        val selection = "${Contract.Transaction.CATEGORY_TAG} IN (?, ?)"
        val selectionArgs = arrayOf(
            Contract.CategoryTag.SAVING_DEPOSIT,
            Contract.CategoryTag.SAVING_WITHDRAW
        )
        val cursor = contentResolver.query(
            Uri.withAppendedPath(savingUri, "transactions"),
            projection,
            selection,
            selectionArgs,
            "${Contract.Transaction.DATE} ASC"
        ) ?: return null
        val rows = ArrayList<TransactionEditorRules.SavingRow>()
        cursor.use {
            while (it.moveToNext()) {
                rows.add(
                    TransactionEditorRules.SavingRow(
                        it.getLong(it.getColumnIndexOrThrow(Contract.Transaction.ID)),
                        it.getString(it.getColumnIndexOrThrow(Contract.Transaction.DATE)),
                        it.getLong(it.getColumnIndexOrThrow(Contract.Transaction.MONEY)),
                        it.getInt(it.getColumnIndexOrThrow(Contract.Transaction.DIRECTION)),
                        it.getInt(it.getColumnIndexOrThrow(Contract.Transaction.CONFIRMED)) == 1
                    )
                )
            }
        }
        return TransactionEditorRules.lowestSavingBalanceFrom(startMoney, rows, excludedId, from)
    }

    private fun isStoredWithdrawalKeptOrLowered(
        contentResolver: ContentResolver,
        money: Long,
        date: String
    ): Boolean {
        if (mMode != Mode.EDIT_ITEM) {
            return false
        }
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_TRANSACTIONS, mItemId)
        val projection = arrayOf(Contract.Transaction.MONEY, Contract.Transaction.DATE)
        var unchangedOrSmaller = false
        contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                unchangedOrSmaller = TransactionEditorRules.isStoredWithdrawalKeptOrLowered(
                    money,
                    date,
                    cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Transaction.MONEY)),
                    cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transaction.DATE))
                )
            }
        }
        return unchangedOrSmaller
    }

    private fun validateSavingWithdraw(): Boolean {
        val savingId = mRules.savingId ?: return true
        val category = mCategoryPicker?.currentCategory
        if (category == null || Contract.CategoryTag.SAVING_WITHDRAW != category.tag) {
            return true
        }
        val savingUri = ContentUris.withAppendedId(DataContentProvider.CONTENT_SAVINGS, savingId)
        val projection = arrayOf(Contract.Saving.START_MONEY, Contract.Saving.WALLET_CURRENCY)
        var startMoney = 0L
        var currencyIso: String? = null
        contentResolver.query(savingUri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                startMoney = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Saving.START_MONEY))
                currencyIso = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Saving.WALLET_CURRENCY))
            }
        }
        val currency = currencyIso?.let { CurrencyManager.getCurrency(it) }
        val walletCurrency = mWalletPicker?.currentWallet?.currency
        if (!TransactionEditorRules.ceilingApplies(currency?.iso, walletCurrency?.iso)) {
            return true
        }
        val money = mMoneyPicker?.currentMoney ?: 0L
        val dateTime = mDateTimePicker?.currentDateTime
        val date = if (dateTime != null) DateUtils.getSQLDateTimeString(dateTime) else ""
        if (isStoredWithdrawalKeptOrLowered(contentResolver, money, date)) {
            return true
        }
        val lowest = readLowestSavingBalanceFrom(contentResolver, savingUri, startMoney, date, mItemId)
            ?: return true
        val limit = TransactionEditorRules.withdrawLimit(lowest)
        if (TransactionEditorRules.isWithinLimit(money, limit)) {
            return true
        }
        val message = getString(
            R.string.error_saving_withdraw_over_balance,
            mMoneyFormatter.getNotTintedString(currency, limit)
        )
        ThemedDialog.buildMaterialDialog(this)
            .setTitle(R.string.title_error)
            .setMessage(message)
            .setPositiveButton(android.R.string.ok, null)
            .show()
        return false
    }

    private fun onSaveChanges(mode: Mode) {
        fillCategoryFromRules()
        if (!validate() || mSplitPartsEditor?.validate() == false) {
            return
        }
        val category = mCategoryPicker?.currentCategory ?: return
        val wallet = mWalletPicker?.currentWallet ?: return
        val dateTime = mDateTimePicker?.currentDateTime
        val dateStr = if (dateTime != null) DateUtils.getSQLDateTimeString(dateTime) else ""
        val contentValues = TransactionContentValuesBuilder()
            .money(mMoneyPicker?.currentMoney ?: 0L)
            .date(dateStr)
            .description(mDescription)
            .categoryId(category.id)
            .direction(category.direction)
            .type(mRules.type)
            .walletId(wallet.id)
            .placeId(if (mPlacePicker?.isSelected == true) mPlacePicker?.currentPlace?.id else null)
            .note(mNote)
            .eventId(if (mEventPicker?.isSelected == true) mEventPicker?.currentEvent?.id else null)
            .savingId(mRules.savingId)
            .debtId(mRules.debtId)
            .confirmed(mConfirmed)
            .countInTotal(mCountInTotal)
            .peopleIds(Contract.getObjectIds(mPersonPicker?.currentPeople))
            .attachmentIds(Contract.getObjectIds(mAttachmentPicker?.currentAttachments))
            .build()
        if (mRules.offersSplit()) {
            mSplitPartsEditor?.encodeParts()?.let { encoded ->
                contentValues.put(Contract.Transaction.SPLIT_PARTS, encoded)
            }
        }
        try {
            when (mode) {
                Mode.NEW_ITEM -> {
                    contentResolver.insert(DataContentProvider.CONTENT_TRANSACTIONS, contentValues)
                    val savingId = mRules.savingId
                    if (savingId != null && mRules.isSavingCompleted) {
                        setSavingCompleted(contentResolver, savingId)
                    }
                }
                Mode.EDIT_ITEM -> {
                    val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_TRANSACTIONS, mItemId)
                    contentResolver.update(uri, contentValues, null, null)
                }
            }
        } catch (e: SQLiteDataException) {
            val message = when (e.errorCode) {
                Contract.ErrorCode.WALLETS_NOT_CONSISTENT -> R.string.error_debt_wallet_currency_not_consistent
                Contract.ErrorCode.SPLIT_NOT_VALID -> R.string.error_split_not_saved
                else -> throw e
            }
            Log.w("NewEditTransactionActivity", "The save was refused", e)
            ThemedDialog.buildMaterialDialog(this)
                .setTitle(R.string.title_error)
                .setMessage(message)
                .setPositiveButton(android.R.string.ok, null)
                .show()
            return
        }
        mAttachmentPicker?.cleanUp(false)
        setResult(Activity.RESULT_OK)
        finishSaveDatedAt(mDateTimePicker?.currentDateTime)
    }

    private fun finishSaveDatedAt(date: Date?) {
        if (date != null && date.after(Date())) {
            Toast.makeText(this, R.string.message_saved_dated_ahead, Toast.LENGTH_LONG).show()
        }
        finish()
    }

    private fun setSavingCompleted(contentResolver: ContentResolver, savingId: Long) {
        val contentValues = ContentValues().apply {
            put(Contract.Saving.COMPLETE, true)
        }
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_SAVINGS, savingId)
        contentResolver.update(uri, contentValues, null, null)
    }

    override fun onMoneyChanged(tag: String?, currency: CurrencyUnit?, money: Long) {
        if (TAG_PART_MONEY_PICKER == tag) {
            mSplitPartsEditor?.onPartMoneyChanged(money)
            return
        }
        mCurrencySymbol = currency?.symbol ?: "?"
        mMoneyFormatted = mMoneyFormatter.getNotTintedString(
            currency,
            money,
            MoneyFormatter.CurrencyMode.ALWAYS_HIDDEN
        )
        mSplitPartsEditor?.showParts()
    }

    override fun onCategoryChanged(tag: String?, category: Category?) {
        if (TAG_PART_CATEGORY_PICKER == tag) {
            mSplitPartsEditor?.onPartCategoryChanged(category)
            return
        }
        mCategoryFilledByRule = false
        mCategoryName = category?.name.orEmpty()
        mCategoryIcon = category?.icon
        mCategoryDirection = category?.direction
        if (category != null) {
            mCategoryError = null
        }
        mSplitPartsEditor?.showParts()
    }

    override fun onDateTimeChanged(tag: String?, date: Date?) {
        if (date != null) {
            mDateFormatted = DateFormatter.getFormattedDate(date)
            mTimeFormatted = DateFormatter.getFormattedTime(date)
            mDateError = null
        } else {
            mDateFormatted = ""
            mTimeFormatted = ""
        }
    }

    override fun onWalletChanged(tag: String?, wallet: Wallet?) {
        if (wallet != null) {
            mWalletName = wallet.name.orEmpty()
            mWalletIcon = wallet.icon
            mWalletCurrencyIso = wallet.currency?.iso
            mWalletError = null
            mMoneyPicker?.setCurrency(wallet.currency)
        } else {
            mWalletName = ""
            mWalletIcon = null
            mWalletCurrencyIso = null
            mMoneyPicker?.setCurrency(null)
        }
    }

    override fun onEventChanged(tag: String?, event: Event?) {
        mEventName = event?.name.orEmpty()
    }

    override fun onPeopleChanged(tag: String?, people: Array<Person>?) {
        mPeopleNames = people?.joinToString(separator = ", ") { it.name.orEmpty() }.orEmpty()
    }

    override fun onPlaceChanged(tag: String?, place: Place?) {
        mPlaceName = place?.name.orEmpty()
    }

    override fun onAttachmentListChanged(attachments: List<Attachment>) {
        mAttachments = attachments.toList()
    }

    companion object {
        const val TYPE = "NewEditTransactionActivity::Type"
        const val DEBT_ID = "NewEditTransactionActivity::DebtId"
        const val DEBT_ACTION = "NewEditTransactionActivity::DebtAction"
        const val SAVING_ID = "NewEditTransactionActivity::SavingId"
        const val SAVING_ACTION = "NewEditTransactionActivity::SavingAction"
        const val AUTO_OPEN_CALCULATOR = "auto_open_calculator"
        const val PERSON_ID = "NewEditTransactionActivity::PersonId"
        const val MODEL_ID = "NewEditTransactionActivity::ModelId"
        const val DUPLICATE_ID = "NewEditTransactionActivity::DuplicateId"
        const val WALLET_ID = "NewEditTransactionActivity::WalletId"

        const val TYPE_STANDARD = TransactionEditorRules.TYPE_STANDARD
        const val TYPE_TRANSFER = TransactionEditorRules.TYPE_TRANSFER
        const val TYPE_DEBT = TransactionEditorRules.TYPE_DEBT
        const val TYPE_SAVING = TransactionEditorRules.TYPE_SAVING
        const val TYPE_MODEL = TransactionEditorRules.TYPE_MODEL

        const val DEBT_PAY = TransactionEditorRules.DEBT_PAY
        const val DEBT_RECEIVE = TransactionEditorRules.DEBT_RECEIVE
        const val DEBT_PAY_IN_FULL = TransactionEditorRules.DEBT_PAY_IN_FULL
        const val DEBT_RECEIVE_IN_FULL = TransactionEditorRules.DEBT_RECEIVE_IN_FULL

        const val SAVING_DEPOSIT = TransactionEditorRules.SAVING_DEPOSIT
        const val SAVING_WITHDRAW = TransactionEditorRules.SAVING_WITHDRAW
        const val SAVING_WITHDRAW_EVERYTHING = TransactionEditorRules.SAVING_WITHDRAW_EVERYTHING

        private const val TAG_MONEY_PICKER = "NewEditTransactionActivity::Tag::MoneyPicker"
        private const val TAG_CATEGORY_PICKER = "NewEditTransactionActivity::Tag::CategoryPicker"
        private const val TAG_DATETIME_PICKER = "NewEditTransactionActivity::Tag::DateTimePicker"
        private const val TAG_WALLET_PICKER = "NewEditTransactionActivity::Tag::WalletPicker"
        private const val TAG_EVENT_PICKER = "NewEditTransactionActivity::Tag::EventPicker"
        private const val TAG_PLACE_PICKER = "NewEditTransactionActivity::Tag::PlacePicker"
        private const val TAG_PERSON_PICKER = "NewEditTransactionActivity::Tag::PersonPicker"
        private const val TAG_ATTACHMENT_PICKER = "NewEditTransactionActivity::Tag::AttachmentPicker"
        private const val TAG_PART_CATEGORY_PICKER = "NewEditTransactionActivity::Tag::PartCategoryPicker"
        private const val TAG_PART_MONEY_PICKER = "NewEditTransactionActivity::Tag::PartMoneyPicker"

        private const val SS_RULES = "NewEditTransactionActivity::SavedState::Rules"
        private const val SS_DESCRIPTION = "NewEditTransactionActivity::SavedState::Description"
        private const val SS_NOTE = "NewEditTransactionActivity::SavedState::Note"
        private const val SS_CONFIRMED = "NewEditTransactionActivity::SavedState::Confirmed"
        private const val SS_COUNT_IN_TOTAL = "NewEditTransactionActivity::SavedState::CountInTotal"
        private const val SS_CATEGORY_FILLED_BY_RULE = "NewEditTransactionActivity::SavedState::CategoryFilled"

        private fun isPlainTransaction(contentResolver: ContentResolver, transactionId: Long): Boolean {
            val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_TRANSACTIONS, transactionId)
            contentResolver.query(uri, arrayOf(Contract.Transaction.TYPE), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    return cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Transaction.TYPE)) == TYPE_STANDARD
                }
            }
            return false
        }

        private fun readCategoryNamedBy(contentResolver: ContentResolver, description: String): Category? {
            val matchUri = DataContentProvider.CONTENT_CATEGORY_RULES.buildUpon()
                .appendPath("match")
                .appendPath(description)
                .build()
            var categoryId: Long? = null
            contentResolver.query(
                matchUri,
                arrayOf(Contract.CategoryRule.CATEGORY_ID),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    categoryId = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.CategoryRule.CATEGORY_ID))
                }
            }
            val resolvedId = categoryId ?: return null
            val categoryUri = ContentUris.withAppendedId(DataContentProvider.CONTENT_CATEGORIES, resolvedId)
            val projection = arrayOf(
                Contract.Category.ID,
                Contract.Category.NAME,
                Contract.Category.ICON,
                Contract.Category.TYPE,
                Contract.Category.TAG
            )
            contentResolver.query(categoryUri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    return Category(
                        cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Category.ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(Contract.Category.NAME)),
                        IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Category.ICON))),
                        Contract.CategoryType.fromValue(cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Category.TYPE)))
                            ?: Contract.CategoryType.EXPENSE,
                        cursor.getString(cursor.getColumnIndexOrThrow(Contract.Category.TAG))
                    )
                }
            }
            return null
        }

        @JvmStatic
        fun insertTransactionFromModel(context: Context, modelId: Long): Uri? {
            val contentResolver = context.contentResolver
            val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_TRANSACTION_MODELS, modelId)
            val projection = arrayOf(
                Contract.TransactionModel.MONEY,
                Contract.TransactionModel.DESCRIPTION,
                Contract.TransactionModel.CATEGORY_ID,
                Contract.TransactionModel.DIRECTION,
                Contract.TransactionModel.WALLET_ID,
                Contract.TransactionModel.PLACE_ID,
                Contract.TransactionModel.NOTE,
                Contract.TransactionModel.EVENT_ID,
                Contract.TransactionModel.CONFIRMED,
                Contract.TransactionModel.COUNT_IN_TOTAL
            )
            contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val placeCol = cursor.getColumnIndexOrThrow(Contract.TransactionModel.PLACE_ID)
                    val eventCol = cursor.getColumnIndexOrThrow(Contract.TransactionModel.EVENT_ID)
                    val placeId = if (cursor.isNull(placeCol)) null else cursor.getLong(placeCol)
                    val eventId = if (cursor.isNull(eventCol)) null else cursor.getLong(eventCol)
                    val contentValues = TransactionContentValuesBuilder()
                        .money(cursor.getLong(cursor.getColumnIndexOrThrow(Contract.TransactionModel.MONEY)))
                        .date(DateUtils.getSQLDateTimeString(Date()))
                        .description(cursor.getString(cursor.getColumnIndexOrThrow(Contract.TransactionModel.DESCRIPTION)))
                        .categoryId(cursor.getLong(cursor.getColumnIndexOrThrow(Contract.TransactionModel.CATEGORY_ID)))
                        .direction(cursor.getInt(cursor.getColumnIndexOrThrow(Contract.TransactionModel.DIRECTION)))
                        .type(Contract.TransactionType.STANDARD)
                        .walletId(cursor.getLong(cursor.getColumnIndexOrThrow(Contract.TransactionModel.WALLET_ID)))
                        .placeId(placeId)
                        .note(cursor.getString(cursor.getColumnIndexOrThrow(Contract.TransactionModel.NOTE)))
                        .eventId(eventId)
                        .confirmed(cursor.getInt(cursor.getColumnIndexOrThrow(Contract.TransactionModel.CONFIRMED)))
                        .countInTotal(cursor.getInt(cursor.getColumnIndexOrThrow(Contract.TransactionModel.COUNT_IN_TOTAL)))
                        .build()
                    return contentResolver.insert(DataContentProvider.CONTENT_TRANSACTIONS, contentValues)
                }
            }
            return null
        }
    }
}
