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
import android.text.TextUtils
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.broadcast.RecurrenceBroadcastReceiver
import com.oriondev.moneywallet.model.Category
import com.oriondev.moneywallet.model.CurrencyUnit
import com.oriondev.moneywallet.model.RecurrenceSetting
import com.oriondev.moneywallet.model.Wallet
import com.oriondev.moneywallet.picker.BudgetTypePicker
import com.oriondev.moneywallet.picker.CategoryPicker
import com.oriondev.moneywallet.picker.DateTimePicker
import com.oriondev.moneywallet.picker.MoneyPicker
import com.oriondev.moneywallet.picker.RecurrencePicker
import com.oriondev.moneywallet.picker.WalletPicker
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.database.SQLiteDataException
import com.oriondev.moneywallet.storage.database.SyncContentProvider
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity.Mode
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEditorPickerRow
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEditorScaffold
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
import java.util.Calendar
import java.util.Date

/**
 * Pure Jetpack Compose Material Design 3 Expressive screen for creating and editing budgets.
 */
class NewEditBudgetActivity :
    ThemedActivity(),
    MoneyPicker.Controller,
    BudgetTypePicker.Controller,
    CategoryPicker.MultiCategoryController,
    DateTimePicker.Controller,
    RecurrencePicker.Controller,
    WalletPicker.MultiWalletController {

    private var mMode: Mode = Mode.NEW_ITEM
    private var mItemId: Long = -1L

    private var mMoneyPicker: MoneyPicker? = null
    private var mBudgetTypePicker: BudgetTypePicker? = null
    private var mCategoryPicker: CategoryPicker? = null
    private var mRecurrencePicker: RecurrencePicker? = null
    private var mStartDatePicker: DateTimePicker? = null
    private var mEndDatePicker: DateTimePicker? = null
    private var mWalletsPicker: WalletPicker? = null

    private var mAnchored = false
    private var mClosedPeriod by mutableStateOf(false)

    private val mMoneyFormatter = MoneyFormatter.getInstance()

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    internal var moneyValue by mutableLongStateOf(0L)
        private set
    internal var currencyUnit by mutableStateOf<CurrencyUnit?>(null)
        private set
    internal var budgetType by mutableStateOf<Contract.BudgetType?>(null)
        private set
    internal var categoryText by mutableStateOf("")
        private set
    internal var repeats by mutableStateOf(false)
        private set
    internal var recurrenceText by mutableStateOf("")
        private set
    internal var startDate by mutableStateOf<Date?>(null)
        private set
    internal var endDate by mutableStateOf<Date?>(null)
        private set
    internal var walletsText by mutableStateOf("")
        private set

    private var mTypeError by mutableStateOf<String?>(null)
    private var mCategoryError by mutableStateOf<String?>(null)
    private var mRecurrenceError by mutableStateOf<String?>(null)
    private var mStartDateError by mutableStateOf<String?>(null)
    private var mEndDateError by mutableStateOf<String?>(null)
    private var mWalletsError by mutableStateOf<String?>(null)
    private var mDialogTitleRes by mutableStateOf<Int?>(null)
    private var mDialogMessageRes by mutableStateOf<Int?>(null)

    internal val isClosedPeriod: Boolean
        get() = mClosedPeriod

    internal val isCategoryFieldVisible: Boolean
        get() = budgetType == Contract.BudgetType.CATEGORY

    internal val isRecurrenceFieldVisible: Boolean
        get() = repeats

    internal val isStartEndDateFieldVisible: Boolean
        get() = !repeats

    internal val isRepeatToggleVisible: Boolean
        get() = !mClosedPeriod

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

        var money = 0L
        var type: Contract.BudgetType? = null
        var categories: Array<Category>? = null
        var initialStartDate: Date? = null
        var initialEndDate: Date? = null
        var rule: String? = null
        var ruleStart: Date? = null
        var wallets: Array<Wallet>? = null

        if (savedInstanceState == null) {
            if (mMode == Mode.EDIT_ITEM) {
                var uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_BUDGETS, mItemId)
                val projection = arrayOf(
                    Contract.Budget.TYPE,
                    Contract.Budget.CATEGORY_ID,
                    Contract.Budget.CATEGORY_NAME,
                    Contract.Budget.CATEGORY_ICON,
                    Contract.Budget.CATEGORY_TYPE,
                    Contract.Budget.START_DATE,
                    Contract.Budget.END_DATE,
                    Contract.Budget.MONEY,
                    Contract.Budget.RULE,
                    Contract.Budget.RULE_START
                )
                contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        type = Contract.BudgetType.fromValue(cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Budget.TYPE)))
                        money = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Budget.MONEY))
                        initialStartDate = DateUtils.getDateFromSQLDateString(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Budget.START_DATE)))
                        initialEndDate = DateUtils.getDateFromSQLDateString(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Budget.END_DATE)))
                        rule = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Budget.RULE))
                        val ruleStartString = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Budget.RULE_START))
                        if (ruleStartString != null) {
                            ruleStart = DateUtils.getDateFromSQLDateString(ruleStartString)
                        }
                    }
                }

                if (type == Contract.BudgetType.CATEGORY) {
                    val categoriesUri = Uri.withAppendedPath(uri, "categories")
                    val categoryProjection = arrayOf(
                        Contract.Category.ID,
                        Contract.Category.NAME,
                        Contract.Category.ICON,
                        Contract.Category.TYPE
                    )
                    contentResolver.query(
                        categoriesUri,
                        categoryProjection,
                        null,
                        null,
                        Contract.Category.ID + " ASC"
                    )?.use { cursor ->
                        val list = ArrayList<Category>(cursor.count)
                        while (cursor.moveToNext()) {
                            list.add(
                                Category(
                                    cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Category.ID)),
                                    cursor.getString(cursor.getColumnIndexOrThrow(Contract.Category.NAME)),
                                    IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Category.ICON))),
                                    Contract.CategoryType.fromValue(cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Category.TYPE)))
                                        ?: Contract.CategoryType.EXPENSE
                                )
                            )
                        }
                        categories = list.toTypedArray()
                    }
                }

                uri = Uri.withAppendedPath(uri, "wallets")
                val walletProjection = arrayOf(
                    Contract.Wallet.ID,
                    Contract.Wallet.NAME,
                    Contract.Wallet.ICON,
                    Contract.Wallet.CURRENCY,
                    Contract.Wallet.START_MONEY
                )
                contentResolver.query(uri, walletProjection, null, null, null)?.use { cursor ->
                    val list = ArrayList<Wallet>(cursor.count)
                    while (cursor.moveToNext()) {
                        list.add(
                            Wallet(
                                cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Wallet.ID)),
                                cursor.getString(cursor.getColumnIndexOrThrow(Contract.Wallet.NAME)),
                                IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Wallet.ICON))),
                                CurrencyManager.getCurrency(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Wallet.CURRENCY))),
                                cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Wallet.START_MONEY)),
                                0L
                            )
                        )
                    }
                    if (list.isNotEmpty()) {
                        wallets = list.toTypedArray()
                    }
                }
            } else {
                type = Contract.BudgetType.EXPENSES
                val calendar = Calendar.getInstance()
                initialStartDate = calendar.time
                initialEndDate = DateUtils.addMonths(calendar, 1)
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
                        wallets = arrayOf(
                            Wallet(
                                cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Wallet.ID)),
                                cursor.getString(cursor.getColumnIndexOrThrow(Contract.Wallet.NAME)),
                                IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Wallet.ICON))),
                                CurrencyManager.getCurrency(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Wallet.CURRENCY))),
                                cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Wallet.START_MONEY)),
                                cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Wallet.TOTAL_MONEY))
                            )
                        )
                    }
                }
            }
        }

        val fm = supportFragmentManager
        mMoneyPicker = MoneyPicker.createPicker(fm, TAG_MONEY_PICKER, wallets?.firstOrNull()?.currency, money)
        mBudgetTypePicker = BudgetTypePicker.createPicker(fm, TAG_BUDGET_TYPE_PICKER, type)
        mCategoryPicker = CategoryPicker.createPicker(fm, TAG_CATEGORY_PICKER, categories)
        mStartDatePicker = DateTimePicker.createPicker(fm, TAG_START_DATE_PICKER, initialStartDate)
        mEndDatePicker = DateTimePicker.createPicker(fm, TAG_END_DATE_PICKER, initialEndDate)
        mWalletsPicker = WalletPicker.createPicker(fm, TAG_WALLETS_PICKER, wallets)

        val recurrenceStartDate = ruleStart ?: (initialStartDate ?: Date())
        val savedRule = rule
        val initialRepeats = savedRule != null && RecurrenceSetting.periodEnd(savedRule, recurrenceStartDate, recurrenceStartDate) != null
        val recurrenceSetting = if (initialRepeats && savedRule != null) {
            RecurrenceSetting(recurrenceStartDate, savedRule)
        } else {
            monthlyOn(recurrenceStartDate)
        }
        mRecurrencePicker = RecurrencePicker.createPicker(fm, TAG_RECURRENCE_PICKER, recurrenceSetting, false, true)

        if (savedInstanceState == null) {
            mAnchored = ruleStart != null
            repeats = initialRepeats
            mClosedPeriod = !initialRepeats && isSupersededPeriod()
        } else {
            mAnchored = savedInstanceState.getBoolean(SS_ANCHORED, false)
            mClosedPeriod = savedInstanceState.getBoolean(SS_CLOSED_PERIOD, false)
            repeats = savedInstanceState.getBoolean(SS_REPEATS, false)
        }

        moneyValue = money
        budgetType = type
        categoryText = categories?.joinToString(", ") { it.name.orEmpty() }.orEmpty()
        startDate = initialStartDate
        endDate = initialEndDate
        walletsText = wallets?.joinToString(", ") { it.name.orEmpty() }.orEmpty()
        currencyUnit = wallets?.firstOrNull()?.currency
        recurrenceText = scheduleToSave().getUserReadableString(this)

        val titleRes = if (mMode == Mode.NEW_ITEM) {
            R.string.title_activity_new_budget
        } else {
            R.string.title_activity_edit_budget
        }

        setContent {
            val isDark = mTheme.isDark
            CashLedgerTheme(darkTheme = isDark) {
                val colorScheme = MaterialTheme.colorScheme
                val itemSurface = segmentedListItemColor(colorScheme, isDark)
                val formattedAmount = mMoneyFormatter.getNotTintedString(currencyUnit, moneyValue)
                val startText = startDate?.let { DateFormatter.getFormattedDate(it) }.orEmpty()
                val endText = endDate?.let { DateFormatter.getFormattedDate(it) }.orEmpty()

                val typeLabelRes = when (budgetType) {
                    Contract.BudgetType.INCOMES -> R.string.hint_incomes
                    Contract.BudgetType.EXPENSES -> R.string.hint_expenses
                    Contract.BudgetType.CATEGORY -> R.string.hint_category
                    null -> R.string.hint_type
                }

                ExpressiveEditorScaffold(
                    title = stringResource(id = titleRes),
                    isDark = isDark,
                    onNavigateBack = { finish() },
                    onSaveClick = ::triggerSave
                ) {
                    ExpressiveHeroAmountCard(
                        amountText = formattedAmount,
                        amountLabel = stringResource(id = typeLabelRes),
                        subtitle = walletsText.ifBlank { null },
                        onAmountClick = { mMoneyPicker?.showPicker() },
                        leadingContent = {
                            ExpressiveShapeBadge(
                                index = 0,
                                iconRes = R.drawable.ic_coin_24dp,
                                containerColor = colorScheme.onPrimaryContainer.copy(alpha = 0.14f),
                                contentColor = colorScheme.onPrimaryContainer
                            )
                        }
                    )

                    ExpressiveSectionHeader(title = stringResource(id = R.string.hint_type))
                    val typeOptions = listOf(
                        Contract.BudgetType.EXPENSES to stringResource(id = R.string.hint_expenses),
                        Contract.BudgetType.INCOMES to stringResource(id = R.string.hint_incomes),
                        Contract.BudgetType.CATEGORY to stringResource(id = R.string.hint_category)
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        typeOptions.forEachIndexed { index, (optionType, label) ->
                            SegmentedButton(
                                selected = budgetType == optionType,
                                onClick = {
                                    mBudgetTypePicker?.onBudgetTypeSelected(optionType)
                                    budgetType = optionType
                                    mTypeError = null
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = typeOptions.size),
                                label = { Text(text = label, maxLines = 1) }
                            )
                        }
                    }
                    if (!mTypeError.isNullOrBlank()) {
                        Text(
                            text = mTypeError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.error
                        )
                    }

                    ExpressiveSectionHeader(title = stringResource(id = R.string.menu_budget))
                    val showCategory = budgetType == Contract.BudgetType.CATEGORY
                    val showRepeat = !mClosedPeriod
                    val periodRowCount = if (repeats) 1 else 2
                    val totalRows = 1 + (if (showCategory) 1 else 0) + (if (showRepeat) 1 else 0) + periodRowCount
                    var cursor = 0

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ExpressiveEditorPickerRow(
                            title = walletsText.ifBlank { stringResource(id = R.string.hint_wallets) },
                            subtitle = stringResource(id = R.string.hint_wallets),
                            errorText = mWalletsError,
                            shape = expressiveSegmentedShape(cursor++, totalRows),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_icon_account_balance_wallet)
                            },
                            onClick = { mWalletsPicker?.showMultiWalletPicker() }
                        )
                        if (showCategory) {
                            ExpressiveEditorPickerRow(
                                title = categoryText.ifBlank { stringResource(id = R.string.hint_categories) },
                                subtitle = stringResource(id = R.string.hint_categories),
                                errorText = mCategoryError,
                                shape = expressiveSegmentedShape(cursor++, totalRows),
                                containerColor = itemSurface,
                                leadingContent = {
                                    ExpressiveShapeBadge(index = 1, iconRes = R.drawable.ic_table_large_24dp)
                                },
                                onClick = { mCategoryPicker?.showMultiPicker() }
                            )
                        }
                        if (showRepeat) {
                            ExpressiveSwitchRowCard(
                                title = stringResource(id = R.string.hint_budget_repeat),
                                checked = repeats,
                                onCheckedChange = ::setRepeatChecked,
                                shape = expressiveSegmentedShape(cursor++, totalRows),
                                containerColor = itemSurface,
                                leadingContent = {
                                    ExpressiveShapeBadge(index = 2, iconRes = R.drawable.ic_restore_24dp)
                                }
                            )
                        }
                        if (repeats) {
                            ExpressiveEditorPickerRow(
                                title = recurrenceText.ifBlank { stringResource(id = R.string.hint_recurrence) },
                                subtitle = stringResource(id = R.string.hint_recurrence),
                                errorText = mRecurrenceError,
                                shape = expressiveSegmentedShape(cursor++, totalRows),
                                containerColor = itemSurface,
                                leadingContent = {
                                    ExpressiveShapeBadge(index = 3, iconRes = R.drawable.ic_date_range_black_24dp)
                                },
                                onClick = { mRecurrencePicker?.showPicker() }
                            )
                        } else {
                            ExpressiveEditorPickerRow(
                                title = startText.ifBlank { stringResource(id = R.string.hint_start_date) },
                                subtitle = stringResource(id = R.string.hint_start_date),
                                errorText = mStartDateError,
                                shape = expressiveSegmentedShape(cursor++, totalRows),
                                containerColor = itemSurface,
                                leadingContent = {
                                    ExpressiveShapeBadge(index = 3, iconRes = R.drawable.ic_date_range_black_24dp)
                                },
                                onClick = { mStartDatePicker?.showDatePicker() }
                            )
                            ExpressiveEditorPickerRow(
                                title = endText.ifBlank { stringResource(id = R.string.hint_end_date) },
                                subtitle = stringResource(id = R.string.hint_end_date),
                                errorText = mEndDateError,
                                shape = expressiveSegmentedShape(cursor++, totalRows),
                                containerColor = itemSurface,
                                leadingContent = {
                                    ExpressiveShapeBadge(index = 4, iconRes = R.drawable.ic_event_24dp)
                                },
                                onClick = { mEndDatePicker?.showDatePicker() }
                            )
                        }
                    }
                }

                val dlgTitle = mDialogTitleRes
                val dlgMessage = mDialogMessageRes
                if (dlgTitle != null && dlgMessage != null) {
                    AlertDialog(
                        onDismissRequest = {
                            mDialogTitleRes = null
                            mDialogMessageRes = null
                        },
                        shape = RoundedCornerShape(28.dp),
                        title = { Text(text = stringResource(id = dlgTitle)) },
                        text = { Text(text = stringResource(id = dlgMessage)) },
                        confirmButton = {
                            Button(
                                onClick = {
                                    mDialogTitleRes = null
                                    mDialogMessageRes = null
                                },
                                shapes = ButtonDefaults.shapes()
                            ) {
                                Text(text = stringResource(id = android.R.string.ok))
                            }
                        }
                    )
                }
            }
        }
    }

    internal fun setRepeatChecked(checked: Boolean) {
        repeats = checked
        val start = mStartDatePicker?.currentDateTime
        if (checked && start != null && !mAnchored && mRecurrencePicker?.isChosen != true) {
            mRecurrencePicker?.currentSettings = rebuiltOn(start)
        }
    }

    internal fun triggerSave() {
        onSaveChanges(mMode)
    }

    internal fun validateType(): Boolean {
        val ok = mBudgetTypePicker?.isSelected == true
        mTypeError = if (ok) null else getString(R.string.error_input_missing_budget_type)
        return ok
    }

    internal fun validateWallets(): Boolean {
        val currentWallets = mWalletsPicker?.currentWallets
        mWalletsError = when {
            mWalletsPicker?.isSelected != true || currentWallets.isNullOrEmpty() -> {
                getString(R.string.error_input_missing_multiple_wallets)
            }
            currentWallets.any { it.currency == null } -> {
                getString(R.string.error_input_currency_not_valid)
            }
            currentWallets.map { it.currency }.distinct().size > 1 -> {
                getString(R.string.error_input_invalid_multiple_wallets)
            }
            else -> null
        }
        return mWalletsError == null
    }

    internal fun validateRecurrence(): Boolean {
        val ok = getRepeatingPeriod() != null
        mRecurrenceError = if (ok) null else getString(R.string.error_input_invalid_budget_recurrence)
        return ok
    }

    internal fun validateStartDate(): Boolean {
        val start = mStartDatePicker?.currentDateTime
        val end = mEndDatePicker?.currentDateTime
        mStartDateError = when {
            mStartDatePicker?.isSelected != true || start == null -> getString(R.string.error_input_missing_start_date)
            end != null && start.time > end.time -> getString(R.string.error_input_invalid_date_range)
            else -> null
        }
        return mStartDateError == null
    }

    internal fun validateEndDate(): Boolean {
        val ok = mEndDatePicker?.isSelected == true
        mEndDateError = if (ok) null else getString(R.string.error_input_missing_end_date)
        return ok
    }

    internal fun validateCategories(): Boolean {
        val ok = mCategoryPicker?.isSelected == true
        mCategoryError = if (ok) null else getString(R.string.error_input_missing_categories)
        return ok
    }

    internal fun getLastDialogMessageRes(): Int? = mDialogMessageRes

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

    private fun isSupersededPeriod(): Boolean {
        if (mMode != Mode.EDIT_ITEM) {
            return false
        }
        val uuid = storedColumn(Contract.BUDGET_UUID) ?: return false
        val chain = Contract.budgetChainOf(uuid)
        val selectionArgs = arrayOf(
            mItemId.toString(),
            likeLiteral(chain) + ":%",
            uuid
        )
        return contentResolver.query(
            SyncContentProvider.CONTENT_BUDGET,
            arrayOf(Contract.Budget.ID),
            Contract.LATER_PERIOD_OF_CHAIN_SELECTION,
            selectionArgs,
            null
        )?.use { cursor -> cursor.moveToFirst() } ?: false
    }

    private fun scheduleToSave(): RecurrenceSetting = rebuiltOn(anchorToSave())

    private fun anchorToSave(): Date {
        if (mMode == Mode.EDIT_ITEM) {
            val stored = storedColumn(Contract.Budget.RULE_START)
            if (stored != null) {
                val date = DateUtils.getDateFromSQLDateString(stored)
                if (date != null) return date
            }
            val fieldStart = mStartDatePicker?.currentDateTime
            if (fieldStart != null) {
                return fieldStart
            }
        }
        return mRecurrencePicker?.currentSettings?.getStartDate() ?: Date()
    }

    private fun storedColumn(column: String): String? {
        return contentResolver.query(
            SyncContentProvider.CONTENT_BUDGET,
            arrayOf(column),
            Contract.Budget.ID + " = ?",
            arrayOf(mItemId.toString()),
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(cursor.getColumnIndexOrThrow(column)) else null
        }
    }

    private fun getRepeatingPeriod(): Array<Date>? {
        val recurrenceSetting = mRecurrencePicker?.currentSettings ?: return null
        return RecurrenceSetting.periodOn(recurrenceSetting.rule, recurrenceSetting.getStartDate(), Date())
    }

    private fun rebuiltOn(startDate: Date): RecurrenceSetting {
        val current = mRecurrencePicker?.currentSettings ?: monthlyOn(startDate)
        val builder = RecurrenceSetting.Builder(startDate, current.getType())
        builder.setOffset(current.getOffsetValue())
        if (current.getType() == RecurrenceSetting.TYPE_MONTHLY) {
            builder.setRepeatSameMonthDay()
        } else if (current.getType() == RecurrenceSetting.TYPE_YEARLY) {
            builder.setRepeatSameYearDay()
        }
        return builder.build()
    }

    private fun periodToSave(mode: Mode): Array<Date>? {
        val schedule = scheduleToSave()
        val rule = schedule.rule
        val anchor = schedule.getStartDate()
        if (mode == Mode.EDIT_ITEM) {
            val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_BUDGETS, mItemId)
            val projection = arrayOf(
                Contract.Budget.START_DATE,
                Contract.Budget.END_DATE,
                Contract.Budget.RULE,
                Contract.Budget.RULE_START
            )
            contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val storedStart = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Budget.START_DATE))
                    val storedEnd = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Budget.END_DATE))
                    val storedRule = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Budget.RULE))
                    val storedRuleStart = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Budget.RULE_START))
                    val scheduleHeld = TextUtils.equals(rule, storedRule) &&
                        TextUtils.equals(DateUtils.getSQLDateString(anchor), storedRuleStart)
                    if (scheduleHeld) {
                        val start = DateUtils.getDateFromSQLDateString(storedStart)
                        val end = DateUtils.getDateFromSQLDateString(storedEnd)
                        if (start != null && end != null) {
                            return arrayOf(start, end)
                        }
                    }
                    val fieldStart = mStartDatePicker?.currentDateTime
                    val periodStart = fieldStart ?: DateUtils.getDateFromSQLDateString(storedStart)
                    val periodEnd = if (periodStart != null) RecurrenceSetting.periodEnd(rule, anchor, periodStart) else null
                    if (periodStart != null && periodEnd != null) {
                        return arrayOf(periodStart, periodEnd)
                    }
                    val startFallback = DateUtils.getDateFromSQLDateString(storedStart)
                    val endFallback = DateUtils.getDateFromSQLDateString(storedEnd)
                    if (startFallback != null && endFallback != null) {
                        return arrayOf(startFallback, endFallback)
                    }
                }
            }
        }
        return getRepeatingPeriod()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(SS_ANCHORED, mAnchored)
        outState.putBoolean(SS_CLOSED_PERIOD, mClosedPeriod)
        outState.putBoolean(SS_REPEATS, repeats)
    }

    private fun validate(): Boolean {
        val typeOk = validateType()
        val walletsOk = validateWallets()
        val datesOk = if (repeats) {
            validateRecurrence()
        } else {
            val s = validateStartDate()
            val e = validateEndDate()
            s && e
        }
        val categoryOk = mBudgetTypePicker?.currentType != Contract.BudgetType.CATEGORY || validateCategories()
        return typeOk && walletsOk && datesOk && categoryOk
    }

    private fun onSaveChanges(mode: Mode) {
        if (!validate()) {
            return
        }
        val type = mBudgetTypePicker?.currentType ?: return
        val contentValues = ContentValues().apply {
            put(Contract.Budget.TYPE, type.value)
            if (type == Contract.BudgetType.CATEGORY) {
                put(Contract.Budget.CATEGORY_IDS, Contract.getObjectIds(mCategoryPicker?.currentCategories))
            } else {
                putNull(Contract.Budget.CATEGORY_IDS)
                putNull(Contract.Budget.CATEGORY_ID)
            }
            if (repeats && isSupersededPeriod()) {
                mDialogTitleRes = R.string.title_warning
                mDialogMessageRes = R.string.message_budget_period_superseded
                return
            }
            if (repeats) {
                val period = periodToSave(mode)
                if (period != null && period.size >= 2) {
                    put(Contract.Budget.START_DATE, DateUtils.getSQLDateString(period[0]))
                    put(Contract.Budget.END_DATE, DateUtils.getSQLDateString(period[1]))
                }
                val schedule = scheduleToSave()
                put(Contract.Budget.RULE, schedule.rule)
                put(Contract.Budget.RULE_START, DateUtils.getSQLDateString(schedule.getStartDate()))
            } else {
                val start = mStartDatePicker?.currentDateTime
                val end = mEndDatePicker?.currentDateTime
                put(Contract.Budget.START_DATE, start?.let { DateUtils.getSQLDateString(it) })
                put(Contract.Budget.END_DATE, end?.let { DateUtils.getSQLDateString(it) })
                putNull(Contract.Budget.RULE)
                if (!isSupersededPeriod()) {
                    putNull(Contract.Budget.RULE_START)
                }
            }
            put(Contract.Budget.MONEY, mMoneyPicker?.currentMoney ?: 0L)
            put(Contract.Budget.WALLET_IDS, Contract.getObjectIds(mWalletsPicker?.currentWallets))
        }
        try {
            when (mode) {
                Mode.NEW_ITEM -> {
                    contentResolver.insert(DataContentProvider.CONTENT_BUDGETS, contentValues)
                }
                Mode.EDIT_ITEM -> {
                    val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_BUDGETS, mItemId)
                    contentResolver.update(uri, contentValues, null, null)
                }
            }
        } catch (e: SQLiteDataException) {
            val contentRes = when (e.errorCode) {
                Contract.ErrorCode.WALLETS_NOT_FOUND -> R.string.error_input_missing_multiple_wallets
                Contract.ErrorCode.WALLETS_NOT_CONSISTENT -> R.string.error_input_invalid_multiple_wallets
                else -> 0
            }
            if (contentRes != 0) {
                mDialogTitleRes = R.string.title_error
                mDialogMessageRes = contentRes
            }
            return
        }
        RecurrenceBroadcastReceiver.scheduleRecurrenceTask(this)
        setResult(Activity.RESULT_OK)
        finish()
    }

    override fun onMoneyChanged(tag: String?, currency: CurrencyUnit?, money: Long) {
        currencyUnit = currency
        moneyValue = money
    }

    override fun onTypeChanged(tag: String?, type: Contract.BudgetType?) {
        budgetType = type
        if (type != null) {
            mTypeError = null
        }
    }

    override fun onCategoryListChanged(tag: String?, categories: Array<Category>?) {
        categoryText = categories?.joinToString(", ") { it.name.orEmpty() }.orEmpty()
        if (!categories.isNullOrEmpty()) {
            mCategoryError = null
        }
    }

    override fun onDateTimeChanged(tag: String?, date: Date?) {
        when (tag) {
            TAG_START_DATE_PICKER -> {
                startDate = date
                if (date != null) {
                    mStartDateError = null
                }
            }
            TAG_END_DATE_PICKER -> {
                endDate = date
                if (date != null) {
                    mEndDateError = null
                }
            }
        }
    }

    override fun onRecurrenceSettingChanged(tag: String?, recurrenceSetting: RecurrenceSetting?) {
        recurrenceText = scheduleToSave().getUserReadableString(this)
    }

    override fun onWalletListChanged(tag: String?, wallets: Array<Wallet>?) {
        walletsText = wallets?.joinToString(", ") { it.name.orEmpty() }.orEmpty()
        currencyUnit = wallets?.firstOrNull()?.currency
        mMoneyPicker?.setCurrency(currencyUnit)
        if (!wallets.isNullOrEmpty()) {
            mWalletsError = null
        }
    }

    companion object {
        private const val TAG_MONEY_PICKER = "NewEditBudgetActivity::Tag::MoneyPicker"
        private const val TAG_BUDGET_TYPE_PICKER = "NewEditBudgetActivity::Tag::BudgetTypePicker"
        private const val TAG_CATEGORY_PICKER = "NewEditBudgetActivity::Tag::CategoryPicker"
        private const val TAG_START_DATE_PICKER = "NewEditBudgetActivity::Tag::StartDatePicker"
        private const val TAG_END_DATE_PICKER = "NewEditBudgetActivity::Tag::EndDatePicker"
        private const val TAG_WALLETS_PICKER = "NewEditBudgetActivity::Tag::WalletsPicker"
        private const val TAG_RECURRENCE_PICKER = "NewEditBudgetActivity::Tag::RecurrencePicker"

        private const val SS_ANCHORED = "NewEditBudgetActivity::SavedState::Anchored"
        private const val SS_CLOSED_PERIOD = "NewEditBudgetActivity::SavedState::ClosedPeriod"
        private const val SS_REPEATS = "NewEditBudgetActivity::SavedState::Repeats"

        private fun likeLiteral(text: String): String {
            return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
        }

        private fun monthlyOn(startDate: Date): RecurrenceSetting {
            val builder = RecurrenceSetting.Builder(startDate, RecurrenceSetting.TYPE_MONTHLY)
            builder.setRepeatSameMonthDay()
            return builder.build()
        }
    }
}
