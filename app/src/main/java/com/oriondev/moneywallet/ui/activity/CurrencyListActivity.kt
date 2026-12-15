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
import android.content.Intent
import android.database.ContentObserver
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.loader.app.LoaderManager
import androidx.loader.content.Loader
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.CurrencyUnit
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.screen.ObservingAsyncLoader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveCenteredColumnBody
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEmptyState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveFloatingActionButton
import com.oriondev.moneywallet.ui.screen.components.ExpressiveListRowCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveLoadingState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.GoogleSansCodeFontFamily
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.CurrencyManager

@Immutable
private data class CurrencyRowUi(
    val iso: String,
    val name: String,
    val symbol: String,
    val decimals: Int,
    val isFavourite: Boolean
)

/**
 * Currency manager & picker implemented exclusively in Jetpack Compose with Material Design 3 Expressive.
 */
class CurrencyListActivity : ThemedActivity() {

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)
    private var mActivityMode by mutableIntStateOf(CURRENCY_MANAGER)
    private var mQuery by mutableStateOf("")
    private var mCurrencies by mutableStateOf<List<CurrencyRowUi>?>(null)
    private var mObserver: ContentObserver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mTheme = ThemeEngine.getTheme()
        mActivityMode = intent?.getIntExtra(ACTIVITY_MODE, CURRENCY_MANAGER) ?: CURRENCY_MANAGER
        if (savedInstanceState != null) {
            mQuery = savedInstanceState.getString(SS_QUERY, "")
        }

        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                LoaderManager.getInstance(this@CurrencyListActivity).restartLoader(LOADER_ID, null, mCallbacks)
            }
        }
        mObserver = observer
        contentResolver.registerContentObserver(DataContentProvider.CONTENT_CURRENCIES, true, observer)
        LoaderManager.getInstance(this).initLoader(LOADER_ID, null, mCallbacks)

        setContent {
            CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                CurrencyListScreen(
                    isDark = mTheme.isDark,
                    isManagerMode = mActivityMode == CURRENCY_MANAGER,
                    query = mQuery,
                    currencies = mCurrencies,
                    onQueryChange = { mQuery = it },
                    onCurrencyClick = { iso -> handleCurrencyClick(iso) },
                    onToggleFavourite = { iso, newValue ->
                        val values = ContentValues().apply { put(Contract.Currency.FAVOURITE, newValue) }
                        val uri = Uri.withAppendedPath(DataContentProvider.CONTENT_CURRENCIES, iso)
                        contentResolver.update(uri, values, null, null)
                    },
                    onAddCurrencyClick = {
                        startActivity(
                            Intent(this, NewEditCurrencyActivity::class.java).apply {
                                putExtra(NewEditCurrencyActivity.MODE, NewEditCurrencyActivity.Mode.NEW_ITEM)
                            }
                        )
                    },
                    onNavigateBack = { finish() }
                )
            }
        }
    }

    override fun onDestroy() {
        mObserver?.let { contentResolver.unregisterContentObserver(it) }
        mObserver = null
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(SS_QUERY, mQuery)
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

    private fun handleCurrencyClick(iso: String) {
        if (mActivityMode == CURRENCY_MANAGER) {
            startActivity(
                Intent(this, NewEditCurrencyActivity::class.java).apply {
                    putExtra(NewEditCurrencyActivity.MODE, NewEditCurrencyActivity.Mode.EDIT_ITEM)
                    putExtra(NewEditCurrencyActivity.ISO, iso)
                }
            )
        } else if (mActivityMode == CURRENCY_PICKER) {
            val currency: CurrencyUnit? = CurrencyManager.getCurrency(iso)
            setResult(Activity.RESULT_OK, Intent().putExtra(RESULT_CURRENCY, currency))
            finish()
        }
    }

    private val mCallbacks = object : LoaderManager.LoaderCallbacks<List<CurrencyRowUi>> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<List<CurrencyRowUi>> {
            return ObservingAsyncLoader(
                context = this@CurrencyListActivity,
                uris = listOf(DataContentProvider.CONTENT_CURRENCIES)
            ) { loadCurrencies() }
        }

        override fun onLoadFinished(loader: Loader<List<CurrencyRowUi>>, data: List<CurrencyRowUi>) {
            mCurrencies = data
        }

        override fun onLoaderReset(loader: Loader<List<CurrencyRowUi>>) = Unit
    }

    private fun loadCurrencies(): List<CurrencyRowUi> {
        val projection = arrayOf(
            Contract.Currency.ISO,
            Contract.Currency.NAME,
            Contract.Currency.SYMBOL,
            Contract.Currency.DECIMALS,
            Contract.Currency.FAVOURITE
        )
        val sortBy = "${Contract.Currency.FAVOURITE} DESC, ${Contract.Currency.NAME} ASC"
        val items = ArrayList<CurrencyRowUi>()
        contentResolver.query(
            DataContentProvider.CONTENT_CURRENCIES,
            projection,
            null,
            null,
            sortBy
        )?.use { cursor ->
            val idxIso = cursor.getColumnIndexOrThrow(Contract.Currency.ISO)
            val idxName = cursor.getColumnIndexOrThrow(Contract.Currency.NAME)
            val idxSymbol = cursor.getColumnIndexOrThrow(Contract.Currency.SYMBOL)
            val idxDecimals = cursor.getColumnIndexOrThrow(Contract.Currency.DECIMALS)
            val idxFav = cursor.getColumnIndexOrThrow(Contract.Currency.FAVOURITE)
            while (cursor.moveToNext()) {
                val iso = cursor.getString(idxIso).orEmpty()
                val symbol = cursor.getString(idxSymbol)?.trim()?.ifEmpty { iso } ?: iso
                items.add(
                    CurrencyRowUi(
                        iso = iso,
                        name = cursor.getString(idxName).orEmpty(),
                        symbol = symbol,
                        decimals = cursor.getInt(idxDecimals),
                        isFavourite = cursor.getInt(idxFav) == 1
                    )
                )
            }
        }
        return items
    }

    companion object {
        const val ACTIVITY_MODE = "CurrencyListActivity::ActivityMode"
        const val RESULT_CURRENCY = "CurrencyListActivity::Result::SelectedCurrency"
        const val CURRENCY_MANAGER = 0
        const val CURRENCY_PICKER = 1
        private const val SS_QUERY = "CurrencyListActivity::SavedState::Query"
        private const val LOADER_ID = 8291
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CurrencyListScreen(
    isDark: Boolean,
    isManagerMode: Boolean,
    query: String,
    currencies: List<CurrencyRowUi>?,
    onQueryChange: (String) -> Unit,
    onCurrencyClick: (String) -> Unit,
    onToggleFavourite: (String, Boolean) -> Unit,
    onAddCurrencyClick: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val itemColor = segmentedListItemColor(colorScheme, isDark)
    val q = query.trim().lowercase()
    val filtered = remember(currencies, q) {
        val list = currencies.orEmpty()
        if (q.isEmpty()) {
            list
        } else {
            list.filter {
                it.name.lowercase().contains(q) ||
                    it.iso.lowercase().contains(q) ||
                    it.symbol.lowercase().contains(q)
            }
        }
    }

    ExpressiveScaffold(
        title = stringResource(id = R.string.title_activity_currency_list),
        isDark = isDark,
        onNavigateBack = onNavigateBack,
        topAccessory = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = { Text(text = stringResource(id = R.string.action_search)) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_search_black_24dp),
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                shapes = IconButtonDefaults.shapes()
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_clear_black_24dp),
                                    contentDescription = null
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = itemColor,
                        unfocusedContainerColor = itemColor,
                        focusedBorderColor = colorScheme.primary,
                        unfocusedBorderColor = colorScheme.outlineVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        floatingActionButton = {
            if (isManagerMode) {
                ExpressiveFloatingActionButton(
                    onClick = onAddCurrencyClick,
                    contentDescription = stringResource(id = R.string.title_activity_currency_list)
                )
            }
        }
    ) { innerPadding ->
        ExpressiveCenteredColumnBody(
            innerPadding = innerPadding,
            modifier = Modifier.imePadding()
        ) { bodyPadding ->
            when {
                currencies == null -> ExpressiveLoadingState()
                filtered.isEmpty() -> ExpressiveEmptyState(
                    message = stringResource(id = R.string.message_no_currency_found),
                    iconRes = R.drawable.ic_cash_multiple_24dp
                )
                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("currency_list"),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = (if (isManagerMode) 96.dp else 24.dp) + bodyPadding.calculateBottomPadding()
                    ),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    itemsIndexed(filtered, key = { _, item -> item.iso }) { index, item ->
                        ExpressiveListRowCard(
                            title = item.name,
                            subtitle = "${item.iso}  •  ${item.decimals}",
                            shape = expressiveSegmentedShape(index, filtered.size),
                            containerColor = itemColor,
                            leadingContent = {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(MaterialShapes.Cookie9Sided.toShape())
                                        .background(colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = item.symbol,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = GoogleSansCodeFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = colorScheme.onPrimaryContainer,
                                        maxLines = 1
                                    )
                                }
                            },
                            trailingContent = {
                                IconButton(
                                    onClick = { onToggleFavourite(item.iso, !item.isFavourite) },
                                    shapes = IconButtonDefaults.shapes()
                                ) {
                                    Icon(
                                        painter = painterResource(
                                            id = if (item.isFavourite) {
                                                R.drawable.ic_star_black_24dp
                                            } else {
                                                R.drawable.ic_star_border_black_24dp
                                            }
                                        ),
                                        contentDescription = null,
                                        tint = if (item.isFavourite) {
                                            colorScheme.primary
                                        } else {
                                            colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            },
                            onClick = { onCurrencyClick(item.iso) }
                        )
                    }
                }
            }
        }
    }
}
