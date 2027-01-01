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
import android.content.ActivityNotFoundException
import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Attachment
import com.oriondev.moneywallet.model.CurrencyUnit
import com.oriondev.moneywallet.model.Event
import com.oriondev.moneywallet.model.Person
import com.oriondev.moneywallet.model.Place
import com.oriondev.moneywallet.model.Wallet
import com.oriondev.moneywallet.picker.AttachmentPicker
import com.oriondev.moneywallet.picker.DateTimePicker
import com.oriondev.moneywallet.picker.EventPicker
import com.oriondev.moneywallet.picker.MoneyPicker
import com.oriondev.moneywallet.picker.PersonPicker
import com.oriondev.moneywallet.picker.PlacePicker
import com.oriondev.moneywallet.picker.WalletPicker
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.database.TransferContentValuesBuilder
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
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSwitchRowCard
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
 * Pure Jetpack Compose Material Design 3 Expressive screen for creating and editing transfers.
 */
class NewEditTransferActivity :
    ThemedActivity(),
    MoneyPicker.Controller,
    DateTimePicker.Controller,
    WalletPicker.SingleWalletController,
    EventPicker.Controller,
    PersonPicker.Controller,
    PlacePicker.Controller,
    AttachmentPicker.Controller {

    private var mMode: Mode = Mode.NEW_ITEM
    private var mItemId: Long = -1L

    private var mMoneyPicker: MoneyPicker? = null
    private var mDateTimePicker: DateTimePicker? = null
    private var mWalletFromPicker: WalletPicker? = null
    private var mWalletToPicker: WalletPicker? = null
    private var mTaxPicker: MoneyPicker? = null
    private var mEventPicker: EventPicker? = null
    private var mPlacePicker: PlacePicker? = null
    private var mPersonPicker: PersonPicker? = null
    private var mAttachmentPicker: AttachmentPicker? = null

    private val mMoneyFormatter = MoneyFormatter.getInstance()

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    private var mDescription by mutableStateOf("")
    private var mMoneyFrom by mutableLongStateOf(0L)
    private var mTax by mutableLongStateOf(0L)
    private var mCurrency by mutableStateOf<CurrencyUnit?>(null)
    private var mDateTime by mutableStateOf<Date?>(null)
    private var mWalletFrom by mutableStateOf<Wallet?>(null)
    private var mWalletFromError by mutableStateOf<String?>(null)
    private var mWalletTo by mutableStateOf<Wallet?>(null)
    private var mWalletToError by mutableStateOf<String?>(null)
    private var mEventName by mutableStateOf("")
    private var mPeopleText by mutableStateOf("")
    private var mPlaceName by mutableStateOf("")
    private var mNote by mutableStateOf("")
    private var mConfirmed by mutableStateOf(true)
    private var mCountInTotal by mutableStateOf(true)
    private var mAttachments by mutableStateOf<List<Attachment>>(emptyList())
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
        var moneyFrom = 0L
        var tax = 0L
        var datetime: Date? = null
        var walletFrom: Wallet? = null
        var walletTo: Wallet? = null
        var event: Event? = null
        var place: Place? = null
        var people: Array<Person>? = null
        var attachments: ArrayList<Attachment>? = null

        if (savedInstanceState == null) {
            if (mMode == Mode.EDIT_ITEM) {
                val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_TRANSFERS, mItemId)
                val projection = arrayOf(
                    Contract.Transfer.DESCRIPTION,
                    Contract.Transfer.DATE,
                    Contract.Transfer.TRANSACTION_FROM_WALLET_ID,
                    Contract.Transfer.TRANSACTION_FROM_WALLET_NAME,
                    Contract.Transfer.TRANSACTION_FROM_WALLET_ICON,
                    Contract.Transfer.TRANSACTION_FROM_WALLET_CURRENCY,
                    Contract.Transfer.TRANSACTION_TO_WALLET_ID,
                    Contract.Transfer.TRANSACTION_TO_WALLET_NAME,
                    Contract.Transfer.TRANSACTION_TO_WALLET_ICON,
                    Contract.Transfer.TRANSACTION_TO_WALLET_CURRENCY,
                    Contract.Transfer.TRANSACTION_FROM_MONEY,
                    Contract.Transfer.TRANSACTION_TO_MONEY,
                    Contract.Transfer.TRANSACTION_TAX_MONEY,
                    Contract.Transfer.NOTE,
                    Contract.Transfer.EVENT_ID,
                    Contract.Transfer.EVENT_NAME,
                    Contract.Transfer.EVENT_ICON,
                    Contract.Transfer.EVENT_START_DATE,
                    Contract.Transfer.EVENT_END_DATE,
                    Contract.Transfer.PLACE_ID,
                    Contract.Transfer.PLACE_NAME,
                    Contract.Transfer.PLACE_ICON,
                    Contract.Transfer.PLACE_ADDRESS,
                    Contract.Transfer.PLACE_LATITUDE,
                    Contract.Transfer.PLACE_LONGITUDE,
                    Contract.Transfer.CONFIRMED,
                    Contract.Transfer.COUNT_IN_TOTAL
                )
                contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        mDescription = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.DESCRIPTION)).orEmpty()
                        datetime = DateUtils.getDateFromSQLDateTimeString(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.DATE)))
                        walletFrom = Wallet(
                            cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Transfer.TRANSACTION_FROM_WALLET_ID)),
                            cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.TRANSACTION_FROM_WALLET_NAME)),
                            IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.TRANSACTION_FROM_WALLET_ICON))),
                            CurrencyManager.getCurrency(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.TRANSACTION_FROM_WALLET_CURRENCY))),
                            0L,
                            0L
                        )
                        walletTo = Wallet(
                            cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Transfer.TRANSACTION_TO_WALLET_ID)),
                            cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.TRANSACTION_TO_WALLET_NAME)),
                            IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.TRANSACTION_TO_WALLET_ICON))),
                            CurrencyManager.getCurrency(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.TRANSACTION_TO_WALLET_CURRENCY))),
                            0L,
                            0L
                        )
                        moneyFrom = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Transfer.TRANSACTION_FROM_MONEY))
                        tax = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Transfer.TRANSACTION_TAX_MONEY))
                        val placeIdIdx = cursor.getColumnIndexOrThrow(Contract.Transfer.PLACE_ID)
                        if (!cursor.isNull(placeIdIdx)) {
                            val latIdx = cursor.getColumnIndexOrThrow(Contract.Transfer.PLACE_LATITUDE)
                            val lonIdx = cursor.getColumnIndexOrThrow(Contract.Transfer.PLACE_LONGITUDE)
                            place = Place(
                                cursor.getLong(placeIdIdx),
                                cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.PLACE_NAME)),
                                IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.PLACE_ICON))),
                                cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.PLACE_ADDRESS)),
                                if (cursor.isNull(latIdx)) null else cursor.getDouble(latIdx),
                                if (cursor.isNull(lonIdx)) null else cursor.getDouble(lonIdx)
                            )
                        }
                        mNote = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.NOTE)).orEmpty()
                        val eventIdIdx = cursor.getColumnIndexOrThrow(Contract.Transfer.EVENT_ID)
                        if (!cursor.isNull(eventIdIdx)) {
                            event = Event(
                                cursor.getLong(eventIdIdx),
                                cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.EVENT_NAME)),
                                IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.EVENT_ICON))),
                                DateUtils.getDateFromSQLDateString(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.EVENT_START_DATE))),
                                DateUtils.getDateFromSQLDateString(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.EVENT_END_DATE)))
                            )
                        }
                        mConfirmed = cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Transfer.CONFIRMED)) == 1
                        mCountInTotal = cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Transfer.COUNT_IN_TOTAL)) == 1
                    }
                }
                val peopleUri = Uri.withAppendedPath(uri, "people")
                contentResolver.query(
                    peopleUri,
                    arrayOf(Contract.Person.ID, Contract.Person.NAME, Contract.Person.ICON),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    val list = ArrayList<Person>()
                    while (cursor.moveToNext()) {
                        list.add(
                            Person(
                                cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Person.ID)),
                                cursor.getString(cursor.getColumnIndexOrThrow(Contract.Person.NAME)),
                                IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Person.ICON)))
                            )
                        )
                    }
                    if (list.isNotEmpty()) {
                        people = list.toTypedArray()
                    }
                }
                attachments = ArrayList()
                val attachmentsUri = Uri.withAppendedPath(uri, "attachments")
                contentResolver.query(
                    attachmentsUri,
                    arrayOf(
                        Contract.Attachment.ID,
                        Contract.Attachment.FILE,
                        Contract.Attachment.NAME,
                        Contract.Attachment.TYPE,
                        Contract.Attachment.SIZE
                    ),
                    null,
                    null,
                    null
                )?.use { cursor ->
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
            } else {
                if (intent.getIntExtra(TYPE, TYPE_STANDARD) == TYPE_MODEL) {
                    val modelId = intent.getLongExtra(MODEL_ID, 0L)
                    val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_TRANSFER_MODELS, modelId)
                    val projection = arrayOf(
                        Contract.TransferModel.DESCRIPTION,
                        Contract.TransferModel.WALLET_FROM_ID,
                        Contract.TransferModel.WALLET_FROM_NAME,
                        Contract.TransferModel.WALLET_FROM_ICON,
                        Contract.TransferModel.WALLET_FROM_CURRENCY,
                        Contract.TransferModel.WALLET_TO_ID,
                        Contract.TransferModel.WALLET_TO_NAME,
                        Contract.TransferModel.WALLET_TO_ICON,
                        Contract.TransferModel.WALLET_TO_CURRENCY,
                        Contract.TransferModel.MONEY_FROM,
                        Contract.TransferModel.MONEY_TO,
                        Contract.TransferModel.MONEY_TAX,
                        Contract.TransferModel.NOTE,
                        Contract.TransferModel.EVENT_ID,
                        Contract.TransferModel.EVENT_NAME,
                        Contract.TransferModel.EVENT_ICON,
                        Contract.TransferModel.EVENT_START_DATE,
                        Contract.TransferModel.EVENT_END_DATE,
                        Contract.TransferModel.PLACE_ID,
                        Contract.TransferModel.PLACE_NAME,
                        Contract.TransferModel.PLACE_ICON,
                        Contract.TransferModel.PLACE_ADDRESS,
                        Contract.TransferModel.PLACE_LATITUDE,
                        Contract.TransferModel.PLACE_LONGITUDE,
                        Contract.TransferModel.CONFIRMED,
                        Contract.TransferModel.COUNT_IN_TOTAL
                    )
                    contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            mDescription = cursor.getString(cursor.getColumnIndexOrThrow(Contract.TransferModel.DESCRIPTION)).orEmpty()
                            walletFrom = Wallet(
                                cursor.getLong(cursor.getColumnIndexOrThrow(Contract.TransferModel.WALLET_FROM_ID)),
                                cursor.getString(cursor.getColumnIndexOrThrow(Contract.TransferModel.WALLET_FROM_NAME)),
                                IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.TransferModel.WALLET_FROM_ICON))),
                                CurrencyManager.getCurrency(cursor.getString(cursor.getColumnIndexOrThrow(Contract.TransferModel.WALLET_FROM_CURRENCY))),
                                0L,
                                0L
                            )
                            walletTo = Wallet(
                                cursor.getLong(cursor.getColumnIndexOrThrow(Contract.TransferModel.WALLET_TO_ID)),
                                cursor.getString(cursor.getColumnIndexOrThrow(Contract.TransferModel.WALLET_TO_NAME)),
                                IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.TransferModel.WALLET_TO_ICON))),
                                CurrencyManager.getCurrency(cursor.getString(cursor.getColumnIndexOrThrow(Contract.TransferModel.WALLET_TO_CURRENCY))),
                                0L,
                                0L
                            )
                            moneyFrom = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.TransferModel.MONEY_FROM))
                            tax = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.TransferModel.MONEY_TAX))
                            val placeIdIdx = cursor.getColumnIndexOrThrow(Contract.TransferModel.PLACE_ID)
                            if (!cursor.isNull(placeIdIdx)) {
                                val latIdx = cursor.getColumnIndexOrThrow(Contract.TransferModel.PLACE_LATITUDE)
                                val lonIdx = cursor.getColumnIndexOrThrow(Contract.TransferModel.PLACE_LONGITUDE)
                                place = Place(
                                    cursor.getLong(placeIdIdx),
                                    cursor.getString(cursor.getColumnIndexOrThrow(Contract.TransferModel.PLACE_NAME)),
                                    IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.TransferModel.PLACE_ICON))),
                                    cursor.getString(cursor.getColumnIndexOrThrow(Contract.TransferModel.PLACE_ADDRESS)),
                                    if (cursor.isNull(latIdx)) null else cursor.getDouble(latIdx),
                                    if (cursor.isNull(lonIdx)) null else cursor.getDouble(lonIdx)
                                )
                            }
                            mNote = cursor.getString(cursor.getColumnIndexOrThrow(Contract.TransferModel.NOTE)).orEmpty()
                            val eventIdIdx = cursor.getColumnIndexOrThrow(Contract.TransferModel.EVENT_ID)
                            if (!cursor.isNull(eventIdIdx)) {
                                event = Event(
                                    cursor.getLong(eventIdIdx),
                                    cursor.getString(cursor.getColumnIndexOrThrow(Contract.TransferModel.EVENT_NAME)),
                                    IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.TransferModel.EVENT_ICON))),
                                    DateUtils.getDateFromSQLDateString(cursor.getString(cursor.getColumnIndexOrThrow(Contract.TransferModel.EVENT_START_DATE))),
                                    DateUtils.getDateFromSQLDateString(cursor.getString(cursor.getColumnIndexOrThrow(Contract.TransferModel.EVENT_END_DATE)))
                                )
                            }
                            mConfirmed = cursor.getInt(cursor.getColumnIndexOrThrow(Contract.TransferModel.CONFIRMED)) == 1
                            mCountInTotal = cursor.getInt(cursor.getColumnIndexOrThrow(Contract.TransferModel.COUNT_IN_TOTAL)) == 1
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
                            walletFrom = Wallet(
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
                datetime = Date()
            }
        } else {
            mDescription = savedInstanceState.getString(SS_DESCRIPTION).orEmpty()
            mNote = savedInstanceState.getString(SS_NOTE).orEmpty()
            mConfirmed = savedInstanceState.getBoolean(SS_CONFIRMED, true)
            mCountInTotal = savedInstanceState.getBoolean(SS_COUNT_IN_TOTAL, true)
        }

        mMoneyFrom = moneyFrom
        mTax = tax
        mDateTime = datetime
        mWalletFrom = walletFrom
        mWalletTo = walletTo
        mCurrency = walletFrom?.currency
        mEventName = event?.name.orEmpty()
        mPeopleText = people?.joinToString(", ") { it.name.orEmpty() }.orEmpty()
        mPlaceName = place?.name.orEmpty()
        mAttachments = attachments.orEmpty()

        val fm = supportFragmentManager
        mMoneyPicker = MoneyPicker.createPicker(fm, TAG_MONEY_PICKER, walletFrom?.currency, moneyFrom)
        mTaxPicker = MoneyPicker.createPicker(fm, TAG_TAX_PICKER, walletFrom?.currency, tax)
        mDateTimePicker = DateTimePicker.createPicker(fm, TAG_DATETIME_PICKER, datetime)
        mWalletFromPicker = WalletPicker.createPicker(fm, TAG_WALLET_FROM_PICKER, walletFrom)
        mWalletToPicker = WalletPicker.createPicker(fm, TAG_WALLET_TO_PICKER, walletTo)
        mEventPicker = EventPicker.createPicker(fm, TAG_EVENT_PICKER, event)
        mPersonPicker = PersonPicker.createPicker(fm, TAG_PERSON_PICKER, people)
        mPlacePicker = PlacePicker.createPicker(fm, TAG_PLACE_PICKER, place)
        mAttachmentPicker = AttachmentPicker.createPicker(fm, TAG_ATTACHMENT_PICKER, attachments)

        if (savedInstanceState == null &&
            mMode == Mode.NEW_ITEM &&
            intent.getBooleanExtra(AUTO_OPEN_CALCULATOR, false)
        ) {
            fm.executePendingTransactions()
            mMoneyPicker?.showPicker()
        }

        val titleRes = if (mMode == Mode.NEW_ITEM) {
            R.string.title_activity_new_transfer
        } else {
            R.string.title_activity_edit_transfer
        }

        setContent {
            BackHandler {
                mAttachmentPicker?.cleanUp(true)
                finish()
            }
            val isDark = mTheme.isDark
            CashLedgerTheme(darkTheme = isDark) {
                val colorScheme = MaterialTheme.colorScheme
                val itemSurface = segmentedListItemColor(colorScheme, isDark)
                val amountText = mMoneyFormatter.getNotTintedString(mCurrency, mMoneyFrom)
                val taxText = mMoneyFormatter.getNotTintedString(mCurrency, mTax)
                val dateText = mDateTime?.let { DateFormatter.getFormattedDate(it) }.orEmpty()
                val timeText = mDateTime?.let { DateFormatter.getFormattedTime(it) }.orEmpty()

                ExpressiveEditorScaffold(
                    title = stringResource(id = titleRes),
                    isDark = isDark,
                    onNavigateBack = {
                        mAttachmentPicker?.cleanUp(true)
                        finish()
                    },
                    onSaveClick = ::onSaveChanges,
                    extraActions = {
                        IconButton(
                            onClick = { mAttachmentPicker?.showPicker() },
                            shapes = IconButtonDefaults.shapes()
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_attach_file_black_24dp),
                                contentDescription = stringResource(id = R.string.menu_action_attach_file),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                ) {
                    ExpressiveHeroAmountCard(
                        amountText = amountText,
                        amountLabel = stringResource(id = R.string.menu_transaction_tab_transfers),
                        subtitle = if (mWalletFrom != null && mWalletTo != null) {
                            "${mWalletFrom?.name.orEmpty()} → ${mWalletTo?.name.orEmpty()}"
                        } else {
                            mWalletFrom?.name
                        },
                        heroContainer = colorScheme.tertiaryContainer,
                        onHeroContainer = colorScheme.onTertiaryContainer,
                        onAmountClick = { mMoneyPicker?.showPicker() },
                        leadingContent = {
                            ExpressiveShapeBadge(
                                index = 1,
                                iconRes = R.drawable.ic_transfer_24dp,
                                containerColor = colorScheme.onTertiaryContainer.copy(alpha = 0.14f),
                                contentColor = colorScheme.onTertiaryContainer
                            )
                        }
                    )

                    ExpressiveSectionHeader(title = stringResource(id = R.string.title_fragment_item_transfer))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ExpressiveEditorPickerRow(
                            title = mWalletFrom?.name ?: stringResource(id = R.string.hint_wallet_from),
                            subtitle = stringResource(id = R.string.hint_wallet_from),
                            errorText = mWalletFromError,
                            shape = expressiveSegmentedShape(0, 6),
                            containerColor = itemSurface,
                            leadingContent = {
                                val w = mWalletFrom
                                if (w?.icon != null) {
                                    CategoryAvatar(w.icon, 40.dp, itemSurface, isDark)
                                } else {
                                    ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_icon_account_balance_wallet)
                                }
                            },
                            onClick = { mWalletFromPicker?.showSingleWalletPicker() }
                        )
                        ExpressiveEditorPickerRow(
                            title = mWalletTo?.name ?: stringResource(id = R.string.hint_wallet_to),
                            subtitle = stringResource(id = R.string.hint_wallet_to),
                            errorText = mWalletToError,
                            shape = expressiveSegmentedShape(1, 6),
                            containerColor = itemSurface,
                            leadingContent = {
                                val w = mWalletTo
                                if (w?.icon != null) {
                                    CategoryAvatar(w.icon, 40.dp, itemSurface, isDark)
                                } else {
                                    ExpressiveShapeBadge(index = 1, iconRes = R.drawable.ic_icon_account_balance_wallet)
                                }
                            },
                            onClick = { mWalletToPicker?.showSingleWalletPicker() }
                        )
                        ExpressiveEditorTextFieldCard(
                            value = mDescription,
                            onValueChange = { mDescription = it },
                            label = stringResource(id = R.string.hint_description),
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            shape = expressiveSegmentedShape(2, 6),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 2, iconRes = R.drawable.ic_format_align_left_black_24dp)
                            }
                        )
                        ExpressiveEditorPickerRow(
                            title = taxText,
                            subtitle = stringResource(id = R.string.hint_tax),
                            shape = expressiveSegmentedShape(3, 6),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 3, iconRes = R.drawable.ic_coin_24dp)
                            },
                            onClick = { mTaxPicker?.showPicker() }
                        )
                        ExpressiveEditorPickerRow(
                            title = dateText.ifBlank { stringResource(id = R.string.hint_date) },
                            subtitle = stringResource(id = R.string.hint_date),
                            shape = expressiveSegmentedShape(4, 6),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 4, iconRes = R.drawable.ic_date_range_black_24dp)
                            },
                            onClick = { mDateTimePicker?.showDatePicker() }
                        )
                        ExpressiveEditorPickerRow(
                            title = timeText.ifBlank { stringResource(id = R.string.hint_time) },
                            subtitle = stringResource(id = R.string.hint_time),
                            shape = expressiveSegmentedShape(5, 6),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 5, iconRes = R.drawable.ic_icon_clock)
                            },
                            onClick = { mDateTimePicker?.showTimePicker() }
                        )
                    }

                    ExpressiveSectionHeader(title = stringResource(id = R.string.hint_note))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ExpressiveEditorPickerRow(
                            title = mEventName.ifBlank { stringResource(id = R.string.hint_event) },
                            subtitle = if (mEventName.isNotBlank()) stringResource(id = R.string.hint_event) else null,
                            shape = expressiveSegmentedShape(0, 6),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_event_24dp)
                            },
                            onClick = { mEventPicker?.showPicker(mDateTimePicker?.currentDateTime) },
                            onClearClick = if (mEventName.isNotBlank()) {
                                {
                                    mEventPicker?.currentEvent = null
                                    mEventName = ""
                                }
                            } else {
                                null
                            }
                        )
                        ExpressiveEditorPickerRow(
                            title = mPeopleText.ifBlank { stringResource(id = R.string.hint_people) },
                            subtitle = if (mPeopleText.isNotBlank()) stringResource(id = R.string.hint_people) else null,
                            shape = expressiveSegmentedShape(1, 6),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 1, iconRes = R.drawable.ic_people_black_24dp)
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
                            shape = expressiveSegmentedShape(2, 6),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 2, iconRes = R.drawable.ic_place_24dp)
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
                            maxLines = 4,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                            shape = expressiveSegmentedShape(3, 6),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 3, iconRes = R.drawable.ic_mode_edit_black_24dp)
                            }
                        )
                        ExpressiveSwitchRowCard(
                            title = stringResource(id = R.string.hint_confirmed),
                            checked = mConfirmed,
                            onCheckedChange = { mConfirmed = it },
                            shape = expressiveSegmentedShape(4, 6),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 4, iconRes = R.drawable.ic_check_black_24dp)
                            }
                        )
                        ExpressiveSwitchRowCard(
                            title = stringResource(id = R.string.hint_show_in_total),
                            checked = mCountInTotal,
                            onCheckedChange = { mCountInTotal = it },
                            shape = expressiveSegmentedShape(5, 6),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 5, iconRes = R.drawable.ic_equalizer_24dp)
                            }
                        )
                    }

                    if (mAttachments.isNotEmpty()) {
                        ExpressiveSectionHeader(title = stringResource(id = R.string.menu_action_attach_file))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            mAttachments.forEachIndexed { idx, attachment ->
                                ExpressiveEditorPickerRow(
                                    title = attachment.name.orEmpty(),
                                    subtitle = attachment.type,
                                    shape = expressiveSegmentedShape(idx, mAttachments.size),
                                    containerColor = itemSurface,
                                    leadingContent = {
                                        ExpressiveShapeBadge(index = idx, iconRes = R.drawable.ic_attach_file_black_24dp)
                                    },
                                    onClick = {
                                        try {
                                            startActivity(attachment.getActionViewIntent(this@NewEditTransferActivity))
                                        } catch (_: ActivityNotFoundException) {
                                            mErrorMessage = getString(R.string.message_error_activity_not_found)
                                        }
                                    },
                                    onClearClick = { mAttachmentPicker?.remove(attachment) }
                                )
                            }
                        }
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
        outState.putBoolean(SS_CONFIRMED, mConfirmed)
        outState.putBoolean(SS_COUNT_IN_TOTAL, mCountInTotal)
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
        val walletFrom = mWalletFromPicker?.currentWallet
        val walletTo = mWalletToPicker?.currentWallet
        if (walletFrom == null) {
            mWalletFromError = getString(R.string.error_input_missing_wallet)
            valid = false
        } else {
            mWalletFromError = null
        }
        if (walletTo == null) {
            mWalletToError = getString(R.string.error_input_missing_wallet)
            valid = false
        } else {
            mWalletToError = null
        }
        if (!valid || walletFrom == null || walletTo == null || mAttachmentPicker?.areAllAttachmentsReady() != true) {
            return
        }

        val dateTime = mDateTimePicker?.currentDateTime
        val dateStr = if (dateTime != null) DateUtils.getSQLDateTimeString(dateTime) else ""
        val contentValues = TransferContentValuesBuilder()
            .description(mDescription.trim())
            .date(dateStr)
            .fromWalletId(walletFrom.id)
            .toWalletId(walletTo.id)
            .taxWalletId(walletFrom.id)
            .fromMoney(mMoneyPicker?.currentMoney ?: 0L)
            .toMoney(mMoneyPicker?.currentMoney ?: 0L)
            .taxMoney(mTaxPicker?.currentMoney ?: 0L)
            .note(mNote)
            .placeId(if (mPlacePicker?.isSelected == true) mPlacePicker?.currentPlace?.id else null)
            .eventId(if (mEventPicker?.isSelected == true) mEventPicker?.currentEvent?.id else null)
            .confirmed(mConfirmed)
            .countInTotal(mCountInTotal)
            .peopleIds(Contract.getObjectIds(mPersonPicker?.currentPeople))
            .attachmentIds(Contract.getObjectIds(mAttachmentPicker?.currentAttachments))
            .build()
        when (mMode) {
            Mode.NEW_ITEM -> {
                contentResolver.insert(DataContentProvider.CONTENT_TRANSFERS, contentValues)
            }
            Mode.EDIT_ITEM -> {
                val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_TRANSFERS, mItemId)
                contentResolver.update(uri, contentValues, null, null)
            }
        }
        mAttachmentPicker?.cleanUp(false)
        setResult(Activity.RESULT_OK)
        if (dateTime != null && dateTime.after(Date())) {
            Toast.makeText(this, R.string.message_saved_dated_ahead, Toast.LENGTH_LONG).show()
        }
        finish()
    }

    override fun onMoneyChanged(tag: String?, currency: CurrencyUnit?, money: Long) {
        when (tag) {
            TAG_MONEY_PICKER -> {
                mCurrency = currency
                mMoneyFrom = money
            }
            TAG_TAX_PICKER -> mTax = money
        }
    }

    override fun onDateTimeChanged(tag: String?, date: Date?) {
        mDateTime = date
    }

    override fun onWalletChanged(tag: String?, wallet: Wallet?) {
        when (tag) {
            TAG_WALLET_FROM_PICKER -> {
                mWalletFrom = wallet
                if (wallet != null) {
                    mWalletFromError = null
                }
                mCurrency = wallet?.currency
                mMoneyPicker?.setCurrency(wallet?.currency)
                mTaxPicker?.setCurrency(wallet?.currency)
            }
            TAG_WALLET_TO_PICKER -> {
                mWalletTo = wallet
                if (wallet != null) {
                    mWalletToError = null
                }
            }
        }
    }

    override fun onEventChanged(tag: String?, event: Event?) {
        mEventName = event?.name.orEmpty()
    }

    override fun onPeopleChanged(tag: String?, people: Array<Person>?) {
        mPeopleText = people?.joinToString(", ") { it.name.orEmpty() }.orEmpty()
    }

    override fun onPlaceChanged(tag: String?, place: Place?) {
        mPlaceName = place?.name.orEmpty()
    }

    override fun onAttachmentListChanged(attachments: List<Attachment>) {
        mAttachments = attachments
    }

    companion object {
        const val TYPE = "NewEditTransferActivity::Type"
        const val MODEL_ID = "NewEditTransferActivity::ModelId"
        const val AUTO_OPEN_CALCULATOR = "auto_open_calculator"

        const val TYPE_STANDARD = 0
        const val TYPE_MODEL = 1

        private const val TAG_MONEY_PICKER = "NewEditTransferModelActivity::Tag::MoneyPicker"
        private const val TAG_DATETIME_PICKER = "NewEditTransferModelActivity::Tag::DateTimePicker"
        private const val TAG_WALLET_FROM_PICKER = "NewEditTransferModelActivity::Tag::WalletFromPicker"
        private const val TAG_WALLET_TO_PICKER = "NewEditTransferModelActivity::Tag::WalletToPicker"
        private const val TAG_TAX_PICKER = "NewEditTransferModelActivity::Tag::TaxPicker"
        private const val TAG_EVENT_PICKER = "NewEditTransferModelActivity::Tag::EventPicker"
        private const val TAG_PLACE_PICKER = "NewEditTransferModelActivity::Tag::PlacePicker"
        private const val TAG_PERSON_PICKER = "NewEditTransferModelActivity::Tag::PersonPicker"
        private const val TAG_ATTACHMENT_PICKER = "NewEditTransferModelActivity::Tag::AttachmentPicker"
        private const val SS_DESCRIPTION = "NewEditTransferActivity::State::Description"
        private const val SS_NOTE = "NewEditTransferActivity::State::Note"
        private const val SS_CONFIRMED = "NewEditTransferActivity::State::Confirmed"
        private const val SS_COUNT_IN_TOTAL = "NewEditTransferActivity::State::CountInTotal"

        @JvmStatic
        fun insertTransferFromModel(context: Context, modelId: Long): Uri? {
            val contentResolver = context.contentResolver
            val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_TRANSFER_MODELS, modelId)
            val projection = arrayOf(
                Contract.TransferModel.DESCRIPTION,
                Contract.TransferModel.WALLET_FROM_ID,
                Contract.TransferModel.WALLET_TO_ID,
                Contract.TransferModel.MONEY_FROM,
                Contract.TransferModel.MONEY_TO,
                Contract.TransferModel.MONEY_TAX,
                Contract.TransferModel.NOTE,
                Contract.TransferModel.EVENT_ID,
                Contract.TransferModel.PLACE_ID,
                Contract.TransferModel.CONFIRMED,
                Contract.TransferModel.COUNT_IN_TOTAL
            )
            return contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val placeIdIdx = cursor.getColumnIndexOrThrow(Contract.TransferModel.PLACE_ID)
                    val eventIdIdx = cursor.getColumnIndexOrThrow(Contract.TransferModel.EVENT_ID)
                    val contentValues = TransferContentValuesBuilder()
                        .description(cursor.getString(cursor.getColumnIndexOrThrow(Contract.TransferModel.DESCRIPTION)))
                        .date(DateUtils.getSQLDateTimeString(Date()))
                        .fromWalletId(cursor.getLong(cursor.getColumnIndexOrThrow(Contract.TransferModel.WALLET_FROM_ID)))
                        .toWalletId(cursor.getLong(cursor.getColumnIndexOrThrow(Contract.TransferModel.WALLET_TO_ID)))
                        .taxWalletId(cursor.getLong(cursor.getColumnIndexOrThrow(Contract.TransferModel.WALLET_FROM_ID)))
                        .fromMoney(cursor.getLong(cursor.getColumnIndexOrThrow(Contract.TransferModel.MONEY_FROM)))
                        .toMoney(cursor.getLong(cursor.getColumnIndexOrThrow(Contract.TransferModel.MONEY_TO)))
                        .taxMoney(cursor.getLong(cursor.getColumnIndexOrThrow(Contract.TransferModel.MONEY_TAX)))
                        .note(cursor.getString(cursor.getColumnIndexOrThrow(Contract.TransferModel.NOTE)))
                        .placeId(if (cursor.isNull(placeIdIdx)) null else cursor.getLong(placeIdIdx))
                        .eventId(if (cursor.isNull(eventIdIdx)) null else cursor.getLong(eventIdIdx))
                        .confirmed(cursor.getInt(cursor.getColumnIndexOrThrow(Contract.TransferModel.CONFIRMED)))
                        .countInTotal(cursor.getInt(cursor.getColumnIndexOrThrow(Contract.TransferModel.COUNT_IN_TOTAL)))
                        .build()
                    contentResolver.insert(DataContentProvider.CONTENT_TRANSFERS, contentValues)
                } else {
                    null
                }
            }
        }
    }
}
