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
import com.oriondev.moneywallet.broadcast.RecurrenceBroadcastReceiver
import com.oriondev.moneywallet.model.Category
import com.oriondev.moneywallet.model.CurrencyUnit
import com.oriondev.moneywallet.model.Event
import com.oriondev.moneywallet.model.Place
import com.oriondev.moneywallet.model.RecurrenceSetting
import com.oriondev.moneywallet.model.Wallet
import com.oriondev.moneywallet.picker.CategoryPicker
import com.oriondev.moneywallet.picker.EventPicker
import com.oriondev.moneywallet.picker.MoneyPicker
import com.oriondev.moneywallet.picker.PlacePicker
import com.oriondev.moneywallet.picker.RecurrencePicker
import com.oriondev.moneywallet.picker.WalletPicker
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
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
import com.oriondev.moneywallet.utils.DateUtils
import com.oriondev.moneywallet.utils.IconLoader
import com.oriondev.moneywallet.utils.MoneyFormatter
import java.util.Date

/**
 * Pure Jetpack Compose Material Design 3 Expressive screen for creating and editing recurrent transactions.
 */
class NewEditRecurrentTransactionActivity :
    ThemedActivity(),
    MoneyPicker.Controller,
    CategoryPicker.Controller,
    WalletPicker.SingleWalletController,
    RecurrencePicker.Controller,
    EventPicker.Controller,
    PlacePicker.Controller {

    private var mMode: Mode = Mode.NEW_ITEM
    private var mItemId: Long = -1L

    private var mMoneyPicker: MoneyPicker? = null
    private var mCategoryPicker: CategoryPicker? = null
    private var mWalletPicker: WalletPicker? = null
    private var mRecurrencePicker: RecurrencePicker? = null
    private var mEventPicker: EventPicker? = null
    private var mPlacePicker: PlacePicker? = null

    private val mMoneyFormatter = MoneyFormatter.getInstance()

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    private var mMoney by mutableLongStateOf(0L)
    private var mCurrency by mutableStateOf<CurrencyUnit?>(null)
    private var mDescription by mutableStateOf("")
    private var mCategory by mutableStateOf<Category?>(null)
    private var mCategoryError by mutableStateOf<String?>(null)
    private var mWallet by mutableStateOf<Wallet?>(null)
    private var mWalletError by mutableStateOf<String?>(null)
    private var mRecurrenceText by mutableStateOf("")
    private var mEventName by mutableStateOf("")
    private var mPlaceName by mutableStateOf("")
    private var mNote by mutableStateOf("")
    private var mConfirmed by mutableStateOf(true)
    private var mCountInTotal by mutableStateOf(true)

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
        var money = 0L
        var category: Category? = null
        var wallet: Wallet? = null
        var recurrenceSetting: RecurrenceSetting? = null
        var event: Event? = null
        var place: Place? = null

        if (savedInstanceState == null) {
            if (mMode == Mode.EDIT_ITEM) {
                val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_RECURRENT_TRANSACTIONS, mItemId)
                val projection = arrayOf(
                    Contract.RecurrentTransaction.MONEY,
                    Contract.RecurrentTransaction.DESCRIPTION,
                    Contract.RecurrentTransaction.CATEGORY_ID,
                    Contract.RecurrentTransaction.CATEGORY_NAME,
                    Contract.RecurrentTransaction.CATEGORY_ICON,
                    Contract.RecurrentTransaction.CATEGORY_TYPE,
                    Contract.RecurrentTransaction.CATEGORY_SHOW_REPORT,
                    Contract.RecurrentTransaction.DIRECTION,
                    Contract.RecurrentTransaction.WALLET_ID,
                    Contract.RecurrentTransaction.WALLET_NAME,
                    Contract.RecurrentTransaction.WALLET_ICON,
                    Contract.RecurrentTransaction.WALLET_CURRENCY,
                    Contract.RecurrentTransaction.PLACE_ID,
                    Contract.RecurrentTransaction.PLACE_NAME,
                    Contract.RecurrentTransaction.PLACE_ICON,
                    Contract.RecurrentTransaction.PLACE_ADDRESS,
                    Contract.RecurrentTransaction.PLACE_LATITUDE,
                    Contract.RecurrentTransaction.PLACE_LONGITUDE,
                    Contract.RecurrentTransaction.NOTE,
                    Contract.RecurrentTransaction.EVENT_ID,
                    Contract.RecurrentTransaction.EVENT_NAME,
                    Contract.RecurrentTransaction.EVENT_ICON,
                    Contract.RecurrentTransaction.EVENT_START_DATE,
                    Contract.RecurrentTransaction.EVENT_END_DATE,
                    Contract.RecurrentTransaction.CONFIRMED,
                    Contract.RecurrentTransaction.COUNT_IN_TOTAL,
                    Contract.RecurrentTransaction.START_DATE,
                    Contract.RecurrentTransaction.RULE
                )
                contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        money = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.MONEY))
                        mDescription = cursor.getString(cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.DESCRIPTION)).orEmpty()
                        category = Category(
                            cursor.getLong(cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.CATEGORY_ID)),
                            cursor.getString(cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.CATEGORY_NAME)),
                            IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.CATEGORY_ICON))),
                            Contract.CategoryType.fromValue(cursor.getInt(cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.CATEGORY_TYPE)))
                                ?: Contract.CategoryType.EXPENSE
                        )
                        wallet = Wallet(
                            cursor.getLong(cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.WALLET_ID)),
                            cursor.getString(cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.WALLET_NAME)),
                            IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.WALLET_ICON))),
                            CurrencyManager.getCurrency(cursor.getString(cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.WALLET_CURRENCY))),
                            0L,
                            0L
                        )
                        val placeIdIdx = cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.PLACE_ID)
                        if (!cursor.isNull(placeIdIdx)) {
                            val latIdx = cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.PLACE_LATITUDE)
                            val lonIdx = cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.PLACE_LONGITUDE)
                            place = Place(
                                cursor.getLong(placeIdIdx),
                                cursor.getString(cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.PLACE_NAME)),
                                IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.PLACE_ICON))),
                                cursor.getString(cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.PLACE_ADDRESS)),
                                if (cursor.isNull(latIdx)) null else cursor.getDouble(latIdx),
                                if (cursor.isNull(lonIdx)) null else cursor.getDouble(lonIdx)
                            )
                        }
                        mNote = cursor.getString(cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.NOTE)).orEmpty()
                        val eventIdIdx = cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.EVENT_ID)
                        if (!cursor.isNull(eventIdIdx)) {
                            event = Event(
                                cursor.getLong(eventIdIdx),
                                cursor.getString(cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.EVENT_NAME)),
                                IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.EVENT_ICON))),
                                DateUtils.getDateFromSQLDateString(cursor.getString(cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.EVENT_START_DATE))),
                                DateUtils.getDateFromSQLDateString(cursor.getString(cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.EVENT_END_DATE)))
                            )
                        }
                        mConfirmed = cursor.getInt(cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.CONFIRMED)) == 1
                        mCountInTotal = cursor.getInt(cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.COUNT_IN_TOTAL)) == 1
                        val startDate = DateUtils.getDateFromSQLDateString(cursor.getString(cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.START_DATE)))
                        val rule = cursor.getString(cursor.getColumnIndexOrThrow(Contract.RecurrentTransaction.RULE))
                        if (startDate != null && rule != null) {
                            recurrenceSetting = RecurrenceSetting(startDate, rule)
                        }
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
                recurrenceSetting = RecurrenceSetting(Date(), RecurrenceSetting.TYPE_DAILY)
            }
        } else {
            mDescription = savedInstanceState.getString(SS_DESCRIPTION).orEmpty()
            mNote = savedInstanceState.getString(SS_NOTE).orEmpty()
            mConfirmed = savedInstanceState.getBoolean(SS_CONFIRMED, true)
            mCountInTotal = savedInstanceState.getBoolean(SS_COUNT_IN_TOTAL, true)
        }

        mMoney = money
        mCategory = category
        mWallet = wallet
        mCurrency = wallet?.currency
        mRecurrenceText = recurrenceSetting?.getUserReadableString(this).orEmpty()
        mEventName = event?.name.orEmpty()
        mPlaceName = place?.name.orEmpty()

        val fm = supportFragmentManager
        mMoneyPicker = MoneyPicker.createPicker(fm, TAG_MONEY_PICKER, wallet?.currency, money)
        mCategoryPicker = CategoryPicker.createPicker(fm, TAG_CATEGORY_PICKER, category)
        mWalletPicker = WalletPicker.createPicker(fm, TAG_WALLET_PICKER, wallet)
        mRecurrencePicker = RecurrencePicker.createPicker(fm, TAG_RECURRENCE_PICKER, recurrenceSetting)
        mEventPicker = EventPicker.createPicker(fm, TAG_EVENT_PICKER, event)
        mPlacePicker = PlacePicker.createPicker(fm, TAG_PLACE_PICKER, place)

        val titleRes = if (mMode == Mode.NEW_ITEM) {
            R.string.title_activity_new_recurrence
        } else {
            R.string.title_activity_edit_recurrence
        }

        setContent {
            val isDark = mTheme.isDark
            CashLedgerTheme(darkTheme = isDark) {
                val colorScheme = MaterialTheme.colorScheme
                val itemSurface = segmentedListItemColor(colorScheme, isDark)
                val isIncome = mCategory?.type == Contract.CategoryType.INCOME
                val heroContainer = if (isIncome) colorScheme.primaryContainer else colorScheme.secondaryContainer
                val onHeroContainer = if (isIncome) colorScheme.onPrimaryContainer else colorScheme.onSecondaryContainer

                ExpressiveEditorScaffold(
                    title = stringResource(id = titleRes),
                    isDark = isDark,
                    onNavigateBack = { finish() },
                    onSaveClick = ::onSaveChanges
                ) {
                    ExpressiveHeroAmountCard(
                        amountText = mMoneyFormatter.getNotTintedString(mCurrency, mMoney),
                        amountLabel = stringResource(id = R.string.menu_recurrences),
                        subtitle = mRecurrenceText.ifBlank { mCategory?.name },
                        heroContainer = heroContainer,
                        onHeroContainer = onHeroContainer,
                        onAmountClick = { mMoneyPicker?.showPicker() },
                        leadingContent = {
                            ExpressiveShapeBadge(
                                index = 0,
                                iconRes = R.drawable.ic_restore_24dp,
                                containerColor = onHeroContainer.copy(alpha = 0.14f),
                                contentColor = onHeroContainer
                            )
                        }
                    )

                    ExpressiveSectionHeader(title = stringResource(id = R.string.menu_transaction_tab_transactions))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ExpressiveEditorPickerRow(
                            title = mCategory?.name ?: stringResource(id = R.string.hint_category),
                            subtitle = stringResource(id = R.string.hint_category),
                            errorText = mCategoryError,
                            shape = expressiveSegmentedShape(0, 4),
                            containerColor = itemSurface,
                            leadingContent = {
                                val c = mCategory
                                if (c?.icon != null) {
                                    CategoryAvatar(c.icon, 40.dp, itemSurface, isDark)
                                } else {
                                    ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_table_large_24dp)
                                }
                            },
                            onClick = { mCategoryPicker?.showPicker() }
                        )
                        ExpressiveEditorPickerRow(
                            title = mWallet?.name ?: stringResource(id = R.string.hint_wallet),
                            subtitle = stringResource(id = R.string.hint_wallet),
                            errorText = mWalletError,
                            shape = expressiveSegmentedShape(1, 4),
                            containerColor = itemSurface,
                            leadingContent = {
                                val w = mWallet
                                if (w?.icon != null) {
                                    CategoryAvatar(w.icon, 40.dp, itemSurface, isDark)
                                } else {
                                    ExpressiveShapeBadge(index = 1, iconRes = R.drawable.ic_icon_account_balance_wallet)
                                }
                            },
                            onClick = { mWalletPicker?.showSingleWalletPicker() }
                        )
                        ExpressiveEditorPickerRow(
                            title = mRecurrenceText.ifBlank { stringResource(id = R.string.hint_recurrence) },
                            subtitle = stringResource(id = R.string.hint_recurrence),
                            shape = expressiveSegmentedShape(2, 4),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 2, iconRes = R.drawable.ic_date_range_black_24dp)
                            },
                            onClick = { mRecurrencePicker?.showPicker() }
                        )
                        ExpressiveEditorTextFieldCard(
                            value = mDescription,
                            onValueChange = { mDescription = it },
                            label = stringResource(id = R.string.hint_description),
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            shape = expressiveSegmentedShape(3, 4),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 3, iconRes = R.drawable.ic_format_align_left_black_24dp)
                            }
                        )
                    }

                    ExpressiveSectionHeader(title = stringResource(id = R.string.hint_note))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ExpressiveEditorPickerRow(
                            title = mEventName.ifBlank { stringResource(id = R.string.hint_event) },
                            subtitle = if (mEventName.isNotBlank()) stringResource(id = R.string.hint_event) else null,
                            shape = expressiveSegmentedShape(0, 5),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_event_24dp)
                            },
                            onClick = { mEventPicker?.showPicker(null) },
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
                            title = mPlaceName.ifBlank { stringResource(id = R.string.hint_place) },
                            subtitle = if (mPlaceName.isNotBlank()) stringResource(id = R.string.hint_place) else null,
                            shape = expressiveSegmentedShape(1, 5),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 1, iconRes = R.drawable.ic_place_24dp)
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
                            shape = expressiveSegmentedShape(2, 5),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 2, iconRes = R.drawable.ic_mode_edit_black_24dp)
                            }
                        )
                        ExpressiveSwitchRowCard(
                            title = stringResource(id = R.string.hint_confirmed),
                            checked = mConfirmed,
                            onCheckedChange = { mConfirmed = it },
                            shape = expressiveSegmentedShape(3, 5),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 3, iconRes = R.drawable.ic_check_black_24dp)
                            }
                        )
                        ExpressiveSwitchRowCard(
                            title = stringResource(id = R.string.hint_show_in_total),
                            checked = mCountInTotal,
                            onCheckedChange = { mCountInTotal = it },
                            shape = expressiveSegmentedShape(4, 5),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 4, iconRes = R.drawable.ic_equalizer_24dp)
                            }
                        )
                    }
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
        val category = mCategoryPicker?.currentCategory
        val wallet = mWalletPicker?.currentWallet
        val recurrenceSetting = mRecurrencePicker?.currentSettings
        if (category == null) {
            mCategoryError = getString(R.string.error_input_missing_category)
            valid = false
        } else {
            mCategoryError = null
        }
        if (wallet == null) {
            mWalletError = getString(R.string.error_input_missing_wallet)
            valid = false
        } else {
            mWalletError = null
        }
        if (!valid || category == null || wallet == null || recurrenceSetting == null) {
            return
        }

        val contentValues = ContentValues().apply {
            put(Contract.RecurrentTransaction.MONEY, mMoneyPicker?.currentMoney ?: 0L)
            put(Contract.RecurrentTransaction.DESCRIPTION, mDescription.trim())
            put(Contract.RecurrentTransaction.CATEGORY_ID, category.id)
            put(Contract.RecurrentTransaction.DIRECTION, category.direction)
            put(Contract.RecurrentTransaction.WALLET_ID, wallet.id)
            val placeId = if (mPlacePicker?.isSelected == true) mPlacePicker?.currentPlace?.id else null
            put(Contract.RecurrentTransaction.PLACE_ID, placeId)
            val eventId = if (mEventPicker?.isSelected == true) mEventPicker?.currentEvent?.id else null
            put(Contract.RecurrentTransaction.EVENT_ID, eventId)
            put(Contract.RecurrentTransaction.NOTE, mNote)
            put(Contract.RecurrentTransaction.CONFIRMED, mConfirmed)
            put(Contract.RecurrentTransaction.COUNT_IN_TOTAL, mCountInTotal)
            put(Contract.RecurrentTransaction.START_DATE, DateUtils.getSQLDateString(recurrenceSetting.getStartDate()))
            put(Contract.RecurrentTransaction.RULE, recurrenceSetting.rule)
        }
        when (mMode) {
            Mode.NEW_ITEM -> {
                contentResolver.insert(DataContentProvider.CONTENT_RECURRENT_TRANSACTIONS, contentValues)
            }
            Mode.EDIT_ITEM -> {
                val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_RECURRENT_TRANSACTIONS, mItemId)
                contentResolver.update(uri, contentValues, null, null)
            }
        }
        RecurrenceBroadcastReceiver.scheduleRecurrenceTask(this)
        setResult(Activity.RESULT_OK)
        finish()
    }

    override fun onMoneyChanged(tag: String?, currency: CurrencyUnit?, money: Long) {
        mCurrency = currency
        mMoney = money
    }

    override fun onCategoryChanged(tag: String?, category: Category?) {
        mCategory = category
        if (category != null) {
            mCategoryError = null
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

    override fun onRecurrenceSettingChanged(tag: String?, recurrenceSetting: RecurrenceSetting?) {
        mRecurrenceText = recurrenceSetting?.getUserReadableString(this).orEmpty()
    }

    override fun onEventChanged(tag: String?, event: Event?) {
        mEventName = event?.name.orEmpty()
    }

    override fun onPlaceChanged(tag: String?, place: Place?) {
        mPlaceName = place?.name.orEmpty()
    }

    companion object {
        private const val TAG_MONEY_PICKER = "NewEditRecurrentTransactionActivity::Tag::MoneyPicker"
        private const val TAG_CATEGORY_PICKER = "NewEditRecurrentTransactionActivity::Tag::CategoryPicker"
        private const val TAG_WALLET_PICKER = "NewEditRecurrentTransactionActivity::Tag::WalletPicker"
        private const val TAG_RECURRENCE_PICKER = "NewEditRecurrentTransactionActivity::Tag::RecurrencePicker"
        private const val TAG_EVENT_PICKER = "NewEditRecurrentTransactionActivity::Tag::EventPicker"
        private const val TAG_PLACE_PICKER = "NewEditRecurrentTransactionActivity::Tag::PlacePicker"
        private const val SS_DESCRIPTION = "NewEditRecurrentTransactionActivity::State::Description"
        private const val SS_NOTE = "NewEditRecurrentTransactionActivity::State::Note"
        private const val SS_CONFIRMED = "NewEditRecurrentTransactionActivity::State::Confirmed"
        private const val SS_COUNT_IN_TOTAL = "NewEditRecurrentTransactionActivity::State::CountInTotal"
    }
}
