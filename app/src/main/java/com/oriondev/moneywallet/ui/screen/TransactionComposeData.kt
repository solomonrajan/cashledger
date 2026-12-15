/*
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

package com.oriondev.moneywallet.ui.screen

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.database.ContentObserver
import android.database.Cursor
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Immutable
import androidx.loader.content.AsyncTaskLoader
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Attachment
import com.oriondev.moneywallet.model.CurrencyUnit
import com.oriondev.moneywallet.model.Icon
import com.oriondev.moneywallet.model.Money
import com.oriondev.moneywallet.model.Wallet
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.storage.wrapper.TransactionHeaderCursor
import com.oriondev.moneywallet.storage.wrapper.TransferHeaderCursor
import com.oriondev.moneywallet.ui.activity.NewEditTransactionActivity
import com.oriondev.moneywallet.ui.adapter.recycler.TransactionCursorAdapter
import com.oriondev.moneywallet.utils.CurrencyManager
import com.oriondev.moneywallet.utils.DateFormatter
import com.oriondev.moneywallet.utils.DateUtils
import com.oriondev.moneywallet.utils.IconLoader
import com.oriondev.moneywallet.utils.MoneyFormatter
import com.oriondev.moneywallet.utils.Utils
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Immutable
data class TransferRowItem(
    val id: Long,
    val walletFromName: String,
    val walletToName: String,
    val walletToIcon: Icon?,
    val description: String,
    val date: Date?,
    val currency: CurrencyUnit?,
    val moneyFrom: Long,
    val formattedAmount: String? = null,
    val formattedDate: String? = null
)

@Immutable
data class TransferPeriodGroup(
    val key: String,
    val startDate: Date,
    val endDate: Date,
    val transfers: List<TransferRowItem>,
    val formattedDateRange: String? = null
)

@Immutable
data class HomeWalletLedgerResult(
    val wallets: List<Wallet>,
    val totalMoney: Money?
)

@Immutable
data class TransferDetailUi(
    val id: Long,
    val currency: CurrencyUnit?,
    val moneyFrom: Long,
    val description: String?,
    val date: Date?,
    val walletFromName: String?,
    val walletToName: String?,
    val taxMoney: Long?,
    val eventName: String?,
    val peopleNames: String?,
    val placeName: String?,
    val note: String?,
    val confirmed: Boolean,
    val countInTotal: Boolean,
    val attachments: List<Attachment>
)

abstract class ObservingAsyncLoader<T>(
    context: Context,
    private val observeUris: List<Uri> = listOf(DataContentProvider.CONTENT_ALL)
) : AsyncTaskLoader<T>(context) {

    private var mCachedResult: T? = null
    private var mObserverRegistered = false
    private val mObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            onContentChanged()
        }
    }

    override fun onStartLoading() {
        val cached = mCachedResult
        if (cached != null) {
            deliverResult(cached)
        }
        if (!mObserverRegistered) {
            observeUris.forEach { uri ->
                context.contentResolver.registerContentObserver(
                    uri,
                    true,
                    mObserver
                )
            }
            mObserverRegistered = true
        }
        if (takeContentChanged() || mCachedResult == null) {
            forceLoad()
        }
    }

    override fun deliverResult(data: T?) {
        mCachedResult = data
        if (isStarted) {
            super.deliverResult(data)
        }
    }

    override fun onStopLoading() {
        cancelLoad()
    }

    override fun onReset() {
        super.onReset()
        onStopLoading()
        mCachedResult = null
        if (mObserverRegistered) {
            context.contentResolver.unregisterContentObserver(mObserver)
            mObserverRegistered = false
        }
    }
}

fun <T> ObservingAsyncLoader(
    context: Context,
    uris: List<Uri> = listOf(DataContentProvider.CONTENT_ALL),
    loader: () -> T
): ObservingAsyncLoader<T> = object : ObservingAsyncLoader<T>(context, uris) {
    override fun loadInBackground(): T = loader()
}

object TransactionComposeData {

    fun resolveWalletTitle(context: Context, walletId: Long): String {
        return when (walletId) {
            PreferenceManager.TOTAL_WALLET_ID -> context.getString(R.string.total_wallet_name)
            PreferenceManager.NO_CURRENT_WALLET -> context.getString(R.string.menu_transaction)
            else -> {
                val walletUri = ContentUris.withAppendedId(DataContentProvider.CONTENT_WALLETS, walletId)
                context.contentResolver.query(
                    walletUri,
                    arrayOf(Contract.Wallet.NAME),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    Utils.readWalletName(cursor)
                } ?: context.getString(R.string.menu_transaction)
            }
        }
    }

    fun currentFormattingSignature(): String {
        return buildString {
            append(PreferenceManager.getCurrentDateFormatIndex()).append('|')
            append(DateFormatter.is24HourFormat()).append('|')
            append(Locale.getDefault().toLanguageTag()).append('|')
            append(PreferenceManager.isCurrencyEnabled()).append('|')
            append(PreferenceManager.isGroupDigitEnabled()).append('|')
            append(PreferenceManager.isRoundDecimalsEnabled()).append('|')
            append(PreferenceManager.isShowPlusMinusSymbolEnabled())
        }
    }

    fun readGroupedTransactions(
        cursor: TransactionHeaderCursor,
        context: Context? = PreferenceManager.getApplicationContext()
    ): List<TransactionPeriodGroup> {
        val formatter = MoneyFormatter.getInstance()
        val showPlusMinus = formatter.isShowSymbolEnabled
        val outGroups = ArrayList<TransactionPeriodGroup>()
        val idxType = cursor.getColumnIndexOrThrow(TransactionHeaderCursor.COLUMN_ITEM_TYPE)
        val idxStart = cursor.getColumnIndexOrThrow(TransactionHeaderCursor.COLUMN_HEADER_START_DATE)
        val idxEnd = cursor.getColumnIndexOrThrow(TransactionHeaderCursor.COLUMN_HEADER_END_DATE)
        val idxMoney = cursor.getColumnIndexOrThrow(TransactionHeaderCursor.COLUMN_HEADER_MONEY)
        val idxIncome = cursor.getColumnIndexOrThrow(TransactionHeaderCursor.COLUMN_HEADER_INCOME)
        val idxExpense = cursor.getColumnIndexOrThrow(TransactionHeaderCursor.COLUMN_HEADER_EXPENSE)
        val idxGroupType = cursor.getColumnIndexOrThrow(TransactionHeaderCursor.COLUMN_HEADER_GROUP_TYPE)

        val idxTxId = cursor.getColumnIndexOrThrow(Contract.Transaction.ID)
        val idxTxType = cursor.getColumnIndexOrThrow(Contract.Transaction.TYPE)
        val idxTxDirection = cursor.getColumnIndexOrThrow(Contract.Transaction.DIRECTION)
        val idxCatName = cursor.getColumnIndexOrThrow(Contract.Transaction.CATEGORY_NAME)
        val idxCatIcon = cursor.getColumnIndexOrThrow(Contract.Transaction.CATEGORY_ICON)
        val idxTxDesc = cursor.getColumnIndexOrThrow(Contract.Transaction.DESCRIPTION)
        val idxTxDate = cursor.getColumnIndexOrThrow(Contract.Transaction.DATE)
        val idxTxMoney = cursor.getColumnIndexOrThrow(Contract.Transaction.MONEY)
        val idxCurrency = cursor.getColumnIndexOrThrow(Contract.Transaction.WALLET_CURRENCY)
        val idxSplit = cursor.getColumnIndex(Contract.Transaction.SPLIT_CATEGORIES)

        var currentHeader: TransactionPeriodHeaderItem? = null
        var currentItems = ArrayList<TransactionRowItem>()

        for (pos in 0 until cursor.count) {
            cursor.moveToPosition(pos)
            if (cursor.getInt(idxType) == TransactionHeaderCursor.TYPE_HEADER) {
                val prevHeader = currentHeader
                if (prevHeader != null) {
                    outGroups.add(TransactionPeriodGroup(prevHeader, currentItems))
                }
                val startString = cursor.getString(idxStart) ?: ""
                val endString = cursor.getString(idxEnd) ?: ""
                val groupType = cursor.getInt(idxGroupType)
                val startDate = if (startString.isNotEmpty()) DateUtils.getDateFromSQLDateTimeString(startString) else Date()
                val endDate = if (endString.isNotEmpty()) DateUtils.getDateFromSQLDateTimeString(endString) else Date()
                val netMoney = Money.parse(cursor.getString(idxMoney))
                val incomeMoney = Money.parse(cursor.getString(idxIncome))
                val expenseMoney = Money.parse(cursor.getString(idxExpense))
                val resolvedIncome = TransactionCursorAdapter.orZero(incomeMoney, netMoney)
                val resolvedExpense = TransactionCursorAdapter.orZero(expenseMoney, netMoney)
                currentHeader = TransactionPeriodHeaderItem(
                    key = "$groupType:$startString",
                    startDate = startDate,
                    endDate = endDate,
                    netMoney = netMoney,
                    incomeMoney = incomeMoney,
                    expenseMoney = expenseMoney,
                    formattedDateRange = context?.let { DateFormatter.getDateRange(it, startDate, endDate) },
                    formattedNetAmount = formatter.getNotTintedString(netMoney),
                    formattedIncomeAmount = formatter.getFlowDisplayText(resolvedIncome, MoneyFormatter.TintMode.INCOME),
                    formattedExpenseAmount = formatter.getFlowDisplayText(resolvedExpense, MoneyFormatter.TintMode.EXPENSE)
                )
                currentItems = ArrayList()
            } else {
                val row = readTransactionRowAtCursor(
                    cursor = cursor,
                    formatter = formatter,
                    showPlusMinus = showPlusMinus,
                    idxTxId = idxTxId,
                    idxTxType = idxTxType,
                    idxTxDirection = idxTxDirection,
                    idxCatName = idxCatName,
                    idxCatIcon = idxCatIcon,
                    idxTxDesc = idxTxDesc,
                    idxTxDate = idxTxDate,
                    idxTxMoney = idxTxMoney,
                    idxCurrency = idxCurrency,
                    idxSplit = idxSplit
                )
                currentItems.add(row)
            }
        }
        val lastHeader = currentHeader
        if (lastHeader != null) {
            outGroups.add(TransactionPeriodGroup(lastHeader, currentItems))
        }
        return outGroups
    }

    fun readFlatTransactions(cursor: Cursor): List<TransactionRowItem> {
        if (cursor.count == 0) {
            return emptyList()
        }
        val formatter = MoneyFormatter.getInstance()
        val showPlusMinus = formatter.isShowSymbolEnabled
        val idxTxId = cursor.getColumnIndexOrThrow(Contract.Transaction.ID)
        val idxTxType = cursor.getColumnIndexOrThrow(Contract.Transaction.TYPE)
        val idxTxDirection = cursor.getColumnIndexOrThrow(Contract.Transaction.DIRECTION)
        val idxCatName = cursor.getColumnIndexOrThrow(Contract.Transaction.CATEGORY_NAME)
        val idxCatIcon = cursor.getColumnIndexOrThrow(Contract.Transaction.CATEGORY_ICON)
        val idxTxDesc = cursor.getColumnIndexOrThrow(Contract.Transaction.DESCRIPTION)
        val idxTxDate = cursor.getColumnIndexOrThrow(Contract.Transaction.DATE)
        val idxTxMoney = cursor.getColumnIndexOrThrow(Contract.Transaction.MONEY)
        val idxCurrency = cursor.getColumnIndexOrThrow(Contract.Transaction.WALLET_CURRENCY)
        val idxSplit = cursor.getColumnIndex(Contract.Transaction.SPLIT_CATEGORIES)
        val rows = ArrayList<TransactionRowItem>(cursor.count)
        cursor.moveToPosition(-1)
        while (cursor.moveToNext()) {
            rows.add(
                readTransactionRowAtCursor(
                    cursor = cursor,
                    formatter = formatter,
                    showPlusMinus = showPlusMinus,
                    idxTxId = idxTxId,
                    idxTxType = idxTxType,
                    idxTxDirection = idxTxDirection,
                    idxCatName = idxCatName,
                    idxCatIcon = idxCatIcon,
                    idxTxDesc = idxTxDesc,
                    idxTxDate = idxTxDate,
                    idxTxMoney = idxTxMoney,
                    idxCurrency = idxCurrency,
                    idxSplit = idxSplit
                )
            )
        }
        return rows
    }

    private fun readTransactionRowAtCursor(
        cursor: Cursor,
        formatter: MoneyFormatter,
        showPlusMinus: Boolean,
        idxTxId: Int,
        idxTxType: Int,
        idxTxDirection: Int,
        idxCatName: Int,
        idxCatIcon: Int,
        idxTxDesc: Int,
        idxTxDate: Int,
        idxTxMoney: Int,
        idxCurrency: Int,
        idxSplit: Int
    ): TransactionRowItem {
        val dateStr = cursor.getString(idxTxDate)
        val date = if (dateStr != null) DateUtils.getDateFromSQLDateTimeString(dateStr) else null
        val currencyIso = cursor.getString(idxCurrency)
        val currency = if (currencyIso != null) CurrencyManager.getCurrency(currencyIso) else null
        val direction = cursor.getInt(idxTxDirection)
        val money = cursor.getLong(idxTxMoney)
        val isIncome = direction == Contract.Direction.INCOME
        val absMoney = abs(money)
        val displayMoney = if (!isIncome && showPlusMinus) -absMoney else absMoney
        val formattedAmount = if (currency != null) {
            formatter.getNotTintedString(currency, displayMoney)
        } else {
            formatter.getNotTintedString(
                null,
                displayMoney,
                MoneyFormatter.CurrencyMode.USER_PREFERENCE
            )
        }
        val formattedDate = date?.let { DateFormatter.getFormattedDateTime(it) }.orEmpty()
        return TransactionRowItem(
            id = cursor.getLong(idxTxId),
            type = cursor.getInt(idxTxType),
            direction = direction,
            categoryName = cursor.getString(idxCatName) ?: "",
            categoryIcon = IconLoader.parse(cursor.getString(idxCatIcon)),
            description = cursor.getString(idxTxDesc) ?: "",
            date = date,
            currency = currency,
            money = money,
            splitCategories = if (idxSplit != -1) cursor.getInt(idxSplit) else 0,
            formattedAmount = formattedAmount,
            formattedDate = formattedDate
        )
    }

    fun readGroupedTransfers(
        cursor: TransferHeaderCursor,
        context: Context? = PreferenceManager.getApplicationContext()
    ): List<TransferPeriodGroup> {
        val formatter = MoneyFormatter.getInstance()
        val outGroups = ArrayList<TransferPeriodGroup>()
        val idxType = cursor.getColumnIndexOrThrow(TransferHeaderCursor.COLUMN_ITEM_TYPE)
        val idxStart = cursor.getColumnIndexOrThrow(TransferHeaderCursor.COLUMN_HEADER_START_DATE)
        val idxEnd = cursor.getColumnIndexOrThrow(TransferHeaderCursor.COLUMN_HEADER_END_DATE)
        val idxGroupType = cursor.getColumnIndexOrThrow(TransferHeaderCursor.COLUMN_HEADER_GROUP_TYPE)

        val idxId = cursor.getColumnIndexOrThrow(Contract.Transfer.ID)
        val idxFromName = cursor.getColumnIndexOrThrow(Contract.Transfer.TRANSACTION_FROM_WALLET_NAME)
        val idxFromCurrency = cursor.getColumnIndexOrThrow(Contract.Transfer.TRANSACTION_FROM_WALLET_CURRENCY)
        val idxToName = cursor.getColumnIndexOrThrow(Contract.Transfer.TRANSACTION_TO_WALLET_NAME)
        val idxToIcon = cursor.getColumnIndexOrThrow(Contract.Transfer.TRANSACTION_TO_WALLET_ICON)
        val idxMoneyFrom = cursor.getColumnIndexOrThrow(Contract.Transfer.TRANSACTION_FROM_MONEY)
        val idxDate = cursor.getColumnIndexOrThrow(Contract.Transfer.DATE)
        val idxDesc = cursor.getColumnIndexOrThrow(Contract.Transfer.DESCRIPTION)

        var currentKey: String? = null
        var currentStart: Date? = null
        var currentEnd: Date? = null
        var currentItems = ArrayList<TransferRowItem>()

        for (pos in 0 until cursor.count) {
            cursor.moveToPosition(pos)
            if (cursor.getInt(idxType) == TransferHeaderCursor.TYPE_HEADER) {
                val prevKey = currentKey
                val prevStart = currentStart
                val prevEnd = currentEnd
                if (prevKey != null && prevStart != null && prevEnd != null) {
                    outGroups.add(
                        TransferPeriodGroup(
                            key = prevKey,
                            startDate = prevStart,
                            endDate = prevEnd,
                            transfers = currentItems,
                            formattedDateRange = context?.let { DateFormatter.getDateRange(it, prevStart, prevEnd) }
                        )
                    )
                }
                val startString = cursor.getString(idxStart) ?: ""
                val endString = cursor.getString(idxEnd) ?: ""
                val groupType = cursor.getInt(idxGroupType)
                currentKey = "$groupType:$startString"
                currentStart = if (startString.isNotEmpty()) DateUtils.getDateFromSQLDateTimeString(startString) else Date()
                currentEnd = if (endString.isNotEmpty()) DateUtils.getDateFromSQLDateTimeString(endString) else Date()
                currentItems = ArrayList()
            } else {
                val dateStr = cursor.getString(idxDate)
                val date = if (dateStr != null) DateUtils.getDateFromSQLDateTimeString(dateStr) else null
                val currencyIso = cursor.getString(idxFromCurrency)
                val currency = if (currencyIso != null) CurrencyManager.getCurrency(currencyIso) else null
                val moneyFrom = cursor.getLong(idxMoneyFrom)
                currentItems.add(
                    TransferRowItem(
                        id = cursor.getLong(idxId),
                        walletFromName = cursor.getString(idxFromName) ?: "",
                        walletToName = cursor.getString(idxToName) ?: "",
                        walletToIcon = IconLoader.parse(cursor.getString(idxToIcon)),
                        description = cursor.getString(idxDesc) ?: "",
                        date = date,
                        currency = currency,
                        moneyFrom = moneyFrom,
                        formattedAmount = formatter.getNotTintedString(currency, moneyFrom),
                        formattedDate = date?.let { DateFormatter.getFormattedDate(it) }.orEmpty()
                    )
                )
            }
        }
        val lastKey = currentKey
        val lastStart = currentStart
        val lastEnd = currentEnd
        if (lastKey != null && lastStart != null && lastEnd != null) {
            outGroups.add(
                TransferPeriodGroup(
                    key = lastKey,
                    startDate = lastStart,
                    endDate = lastEnd,
                    transfers = currentItems,
                    formattedDateRange = context?.let { DateFormatter.getDateRange(it, lastStart, lastEnd) }
                )
            )
        }
        return outGroups
    }

    fun loadTransactionDetail(resolver: ContentResolver, transactionId: Long): TransactionDetailUi? {
        if (transactionId <= 0L) {
            return null
        }
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_TRANSACTIONS, transactionId)
        var type = NewEditTransactionActivity.TYPE_STANDARD
        var direction = Contract.Direction.EXPENSE
        var currency: CurrencyUnit? = null
        var money = 0L
        var description: String? = null
        var categoryName: String? = null
        var categoryIcon: Icon? = null
        var date: Date? = null
        var walletName: String? = null
        var eventName: String? = null
        var placeName: String? = null
        var note: String? = null
        var confirmed = false
        var countInTotal = false
        var splitCounted = false
        var found = false

        resolver.query(uri, arrayOf("*"), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                found = true
                val iso = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transaction.WALLET_CURRENCY))
                currency = if (iso != null) CurrencyManager.getCurrency(iso) else null
                type = cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Transaction.TYPE))
                direction = cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Transaction.DIRECTION))
                money = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Transaction.MONEY))
                description = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transaction.DESCRIPTION))
                categoryName = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transaction.CATEGORY_NAME))
                val iconIndex = cursor.getColumnIndex(Contract.Transaction.CATEGORY_ICON)
                categoryIcon = if (iconIndex != -1) IconLoader.parse(cursor.getString(iconIndex)) else null
                val splitIndex = cursor.getColumnIndex(Contract.Transaction.SPLIT_CATEGORIES)
                splitCounted = splitIndex != -1 && cursor.getInt(splitIndex) > 0
                val dateStr = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transaction.DATE))
                date = if (dateStr != null) DateUtils.getDateFromSQLDateTimeString(dateStr) else null
                walletName = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transaction.WALLET_NAME))
                eventName = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transaction.EVENT_NAME))
                placeName = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transaction.PLACE_NAME))
                note = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transaction.NOTE))
                confirmed = cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Transaction.CONFIRMED)) == 1
                countInTotal = cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Transaction.COUNT_IN_TOTAL)) == 1
            }
        }
        if (!found) {
            return null
        }

        val peopleNames = queryPeopleNames(resolver, uri)
        val attachments = queryAttachments(resolver, uri)
        val splitLines = ArrayList<TransactionSplitLineUi>()
        val splitProjection = arrayOf(
            Contract.TransactionSplit.CATEGORY_NAME,
            Contract.TransactionSplit.MONEY,
            Contract.TransactionSplit.NOTE
        )
        resolver.query(Uri.withAppendedPath(uri, "splits"), splitProjection, null, null, null)?.use { cursor ->
            val catIdx = cursor.getColumnIndexOrThrow(Contract.TransactionSplit.CATEGORY_NAME)
            val moneyIdx = cursor.getColumnIndexOrThrow(Contract.TransactionSplit.MONEY)
            val noteIdx = cursor.getColumnIndexOrThrow(Contract.TransactionSplit.NOTE)
            while (cursor.moveToNext()) {
                splitLines.add(
                    TransactionSplitLineUi(
                        category = cursor.getString(catIdx),
                        money = cursor.getLong(moneyIdx),
                        note = cursor.getString(noteIdx)
                    )
                )
            }
        }

        return TransactionDetailUi(
            id = transactionId,
            type = type,
            direction = direction,
            currency = currency,
            money = money,
            description = description,
            categoryName = categoryName,
            categoryIcon = categoryIcon,
            date = date,
            walletName = walletName,
            eventName = eventName,
            peopleNames = peopleNames,
            placeName = placeName,
            note = note,
            confirmed = confirmed,
            countInTotal = countInTotal,
            splitLines = splitLines,
            splitCounted = splitCounted,
            attachments = attachments
        )
    }

    fun loadTransferDetail(resolver: ContentResolver, transferId: Long): TransferDetailUi? {
        if (transferId <= 0L) {
            return null
        }
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_TRANSFERS, transferId)
        var currency: CurrencyUnit? = null
        var moneyFrom = 0L
        var description: String? = null
        var date: Date? = null
        var walletFromName: String? = null
        var walletToName: String? = null
        var taxMoney: Long? = null
        var eventName: String? = null
        var placeName: String? = null
        var note: String? = null
        var confirmed = false
        var countInTotal = false
        var found = false

        resolver.query(uri, arrayOf("*"), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                found = true
                val iso = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.TRANSACTION_FROM_WALLET_CURRENCY))
                currency = if (iso != null) CurrencyManager.getCurrency(iso) else null
                moneyFrom = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Transfer.TRANSACTION_FROM_MONEY))
                description = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.DESCRIPTION))
                val dateStr = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.DATE))
                date = if (dateStr != null) DateUtils.getDateFromSQLDateTimeString(dateStr) else null
                walletFromName = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.TRANSACTION_FROM_WALLET_NAME))
                walletToName = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.TRANSACTION_TO_WALLET_NAME))
                val taxIdIndex = cursor.getColumnIndexOrThrow(Contract.Transfer.TRANSACTION_TAX_ID)
                if (!cursor.isNull(taxIdIndex)) {
                    taxMoney = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Transfer.TRANSACTION_TAX_MONEY))
                }
                eventName = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.EVENT_NAME))
                placeName = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.PLACE_NAME))
                note = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Transfer.NOTE))
                confirmed = cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Transfer.CONFIRMED)) == 1
                countInTotal = cursor.getInt(cursor.getColumnIndexOrThrow(Contract.Transfer.COUNT_IN_TOTAL)) == 1
            }
        }
        if (!found) {
            return null
        }

        val peopleNames = queryPeopleNames(resolver, uri)
        val attachments = queryAttachments(resolver, uri)

        return TransferDetailUi(
            id = transferId,
            currency = currency,
            moneyFrom = moneyFrom,
            description = description,
            date = date,
            walletFromName = walletFromName,
            walletToName = walletToName,
            taxMoney = taxMoney,
            eventName = eventName,
            peopleNames = peopleNames,
            placeName = placeName,
            note = note,
            confirmed = confirmed,
            countInTotal = countInTotal,
            attachments = attachments
        )
    }

    fun loadActiveWallets(resolver: ContentResolver): List<Wallet> {
        return loadWalletLedger(resolver).wallets
    }

    fun loadWalletLedger(resolver: ContentResolver): HomeWalletLedgerResult {
        val wallets = ArrayList<Wallet>()
        val total = Money()
        val projection = arrayOf(
            Contract.Wallet.ID,
            Contract.Wallet.NAME,
            Contract.Wallet.ICON,
            Contract.Wallet.CURRENCY,
            Contract.Wallet.START_MONEY,
            Contract.Wallet.TOTAL_MONEY,
            Contract.Wallet.ARCHIVED,
            Contract.Wallet.COUNT_IN_TOTAL
        )
        val sortOrder = "${Contract.Wallet.INDEX} ASC, ${Contract.Wallet.NAME} ASC"
        resolver.query(
            DataContentProvider.CONTENT_WALLETS,
            projection,
            null,
            null,
            sortOrder
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(Contract.Wallet.ID)
            val nameIdx = cursor.getColumnIndexOrThrow(Contract.Wallet.NAME)
            val iconIdx = cursor.getColumnIndexOrThrow(Contract.Wallet.ICON)
            val currencyIdx = cursor.getColumnIndexOrThrow(Contract.Wallet.CURRENCY)
            val startMoneyIdx = cursor.getColumnIndexOrThrow(Contract.Wallet.START_MONEY)
            val totalMoneyIdx = cursor.getColumnIndexOrThrow(Contract.Wallet.TOTAL_MONEY)
            val archivedIdx = cursor.getColumnIndexOrThrow(Contract.Wallet.ARCHIVED)
            val countInTotalIdx = cursor.getColumnIndexOrThrow(Contract.Wallet.COUNT_IN_TOTAL)
            while (cursor.moveToNext()) {
                val iso = cursor.getString(currencyIdx)
                val startMoney = cursor.getLong(startMoneyIdx)
                val totalMoney = cursor.getLong(totalMoneyIdx)
                if (cursor.getInt(archivedIdx) == 0) {
                    wallets.add(
                        Wallet(
                            cursor.getLong(idIdx),
                            cursor.getString(nameIdx),
                            IconLoader.parse(cursor.getString(iconIdx)),
                            if (iso != null) CurrencyManager.getCurrency(iso) else null,
                            startMoney,
                            totalMoney
                        )
                    )
                }
                if (cursor.getInt(countInTotalIdx) == 1 && iso != null) {
                    total.addMoney(iso, startMoney + totalMoney)
                }
            }
        }
        val summaryTotal = if (wallets.isNotEmpty() && total.numberOfCurrencies > 0) total else null
        return HomeWalletLedgerResult(wallets = wallets, totalMoney = summaryTotal)
    }

    private fun queryPeopleNames(resolver: ContentResolver, itemUri: Uri): String? {
        val builder = StringBuilder()
        resolver.query(Uri.withAppendedPath(itemUri, "people"), arrayOf("*"), null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndexOrThrow(Contract.Person.NAME)
            var index = 0
            while (cursor.moveToPosition(index)) {
                if (index > 0) {
                    builder.append(", ")
                }
                builder.append(cursor.getString(nameIndex))
                index++
            }
        }
        return if (builder.isNotEmpty()) builder.toString() else null
    }

    private fun queryAttachments(resolver: ContentResolver, itemUri: Uri): List<Attachment> {
        val attachments = ArrayList<Attachment>()
        val projection = arrayOf(
            Contract.Attachment.ID,
            Contract.Attachment.FILE,
            Contract.Attachment.NAME,
            Contract.Attachment.TYPE,
            Contract.Attachment.SIZE
        )
        resolver.query(Uri.withAppendedPath(itemUri, "attachments"), projection, null, null, null)?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(Contract.Attachment.ID)
            val fileIdx = cursor.getColumnIndexOrThrow(Contract.Attachment.FILE)
            val nameIdx = cursor.getColumnIndexOrThrow(Contract.Attachment.NAME)
            val typeIdx = cursor.getColumnIndexOrThrow(Contract.Attachment.TYPE)
            val sizeIdx = cursor.getColumnIndexOrThrow(Contract.Attachment.SIZE)
            while (cursor.moveToNext()) {
                attachments.add(
                    Attachment(
                        cursor.getLong(idIdx),
                        cursor.getString(fileIdx),
                        cursor.getString(nameIdx),
                        cursor.getString(typeIdx),
                        cursor.getLong(sizeIdx)
                    )
                )
            }
        }
        return attachments
    }
}
