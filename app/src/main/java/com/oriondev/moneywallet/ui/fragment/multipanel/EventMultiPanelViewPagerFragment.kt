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

package com.oriondev.moneywallet.ui.fragment.multipanel

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import androidx.loader.app.LoaderManager
import androidx.loader.content.Loader
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Icon as MoneyWalletIcon
import com.oriondev.moneywallet.model.Money
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.ui.activity.NewEditEventActivity
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity
import com.oriondev.moneywallet.ui.activity.TransactionListActivity
import com.oriondev.moneywallet.ui.fragment.base.NavigableFragment
import com.oriondev.moneywallet.ui.screen.CategoryAvatar
import com.oriondev.moneywallet.ui.screen.EmptyDetailPlaceholder
import com.oriondev.moneywallet.ui.screen.FinancialAppearanceConfig
import com.oriondev.moneywallet.ui.screen.ObservingAsyncLoader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveConfirmDialog
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEmptyState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveFloatingActionButton
import com.oriondev.moneywallet.ui.screen.components.ExpressiveListRowCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveLoadingState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveTabBar
import com.oriondev.moneywallet.ui.screen.components.ExpressiveTwoPaneBody
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.screen.ensureReadableColor
import com.oriondev.moneywallet.ui.screen.rememberFinancialAppearanceConfig
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.GoogleSansCodeFontFamily
import com.oriondev.moneywallet.ui.theme.LocalCashLedgerColors
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.DateFormatter
import com.oriondev.moneywallet.utils.DateUtils
import com.oriondev.moneywallet.utils.IconLoader
import com.oriondev.moneywallet.utils.MoneyFormatter
import java.util.concurrent.Executor
import java.util.concurrent.Executors

@Immutable
private data class EventRowUi(
    val id: Long,
    val name: String,
    val icon: MoneyWalletIcon?,
    val startDateFormatted: String?,
    val endDateFormatted: String?,
    val relativeEndLabel: String,
    val progressFormatted: String,
    val isPositive: Boolean,
    val isNeutral: Boolean,
    val note: String?
)

/**
 * Events screen implemented exclusively in Jetpack Compose with Material Design 3 Expressive.
 */
class EventMultiPanelViewPagerFragment :
    Fragment(),
    NavigableFragment,
    ThemeEngine.ThemeObserver {

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    private var mSelectedTab by mutableIntStateOf(0) // 0 = Running, 1 = Completed
    private var mRunningEvents by mutableStateOf<List<EventRowUi>>(emptyList())
    private var mCompletedEvents by mutableStateOf<List<EventRowUi>>(emptyList())
    private var mIsLoading by mutableStateOf(true)
    private var mSelectedEventId by mutableLongStateOf(0L)
    private var mIsDetailOpenOnCompact by mutableStateOf(false)
    private var mDeleteConfirmId by mutableStateOf<Long?>(null)

    override fun onAttach(context: Context) {
        super.onAttach(context)
        ThemeEngine.registerObserver(this)
    }

    override fun onDetach() {
        ThemeEngine.unregisterObserver(this)
        super.onDetach()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) {
            mSelectedTab = savedInstanceState.getInt(SS_SELECTED_TAB, 0)
            mSelectedEventId = savedInstanceState.getLong(SS_SELECTED_EVENT_ID, 0L)
            mIsDetailOpenOnCompact = savedInstanceState.getBoolean(SS_DETAIL_OPEN, false)
        }
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                CashLedgerTheme(theme = mTheme, themeVersion = mThemeVersion) {
                    val appearance = rememberFinancialAppearanceConfig(mTheme, themeVersion = mThemeVersion)
                    val allEvents = remember(mRunningEvents, mCompletedEvents) { mRunningEvents + mCompletedEvents }
                    val visibleRows = if (mSelectedTab == 0) mRunningEvents else mCompletedEvents
                    val selectedDetail = allEvents.firstOrNull { it.id == mSelectedEventId }
                    val tabs = listOf(
                        stringResource(id = R.string.menu_event_tab_running),
                        stringResource(id = R.string.menu_event_tab_completed)
                    )

                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isExpanded = maxWidth >= 840.dp
                        val compactDetailActive = !isExpanded && mIsDetailOpenOnCompact && selectedDetail != null

                        ExpressiveScaffold(
                            title = if (compactDetailActive) {
                                stringResource(id = R.string.title_fragment_item_event)
                            } else {
                                stringResource(id = R.string.menu_event)
                            },
                            isDark = mTheme.isDark,
                            onNavigateBack = {
                                if (compactDetailActive) {
                                    mIsDetailOpenOnCompact = false
                                } else {
                                    @Suppress("DEPRECATION")
                                    activity?.onBackPressed()
                                }
                            },
                            actions = {
                                if (compactDetailActive && selectedDetail != null) {
                                    EventDetailActionButtons(
                                        onShowTransactions = { openTransactions(selectedDetail.id) },
                                        onEdit = { openEditEvent(selectedDetail.id) },
                                        onDelete = { mDeleteConfirmId = selectedDetail.id }
                                    )
                                }
                            },
                            topAccessory = {
                                if (!compactDetailActive) {
                                    ExpressiveTabBar(
                                        tabs = tabs,
                                        selectedIndex = mSelectedTab,
                                        onSelectTab = { index ->
                                            mSelectedTab = index
                                            mIsDetailOpenOnCompact = false
                                        },
                                        isDark = mTheme.isDark
                                    )
                                }
                            },
                            floatingActionButton = {
                                if (!compactDetailActive) {
                                    ExpressiveFloatingActionButton(
                                        onClick = { openNewEvent() },
                                        contentDescription = stringResource(id = R.string.menu_event)
                                    )
                                }
                            }
                        ) { innerPadding ->
                            val layoutDirection = LocalLayoutDirection.current
                            val bottomInset = innerPadding.calculateBottomPadding()
                            val bodyPadding = PaddingValues(
                                start = innerPadding.calculateStartPadding(layoutDirection),
                                top = innerPadding.calculateTopPadding(),
                                end = innerPadding.calculateEndPadding(layoutDirection),
                                bottom = if (isExpanded) bottomInset else 0.dp
                            )

                            ExpressiveTwoPaneBody(
                                innerPadding = bodyPadding,
                                isDark = mTheme.isDark,
                                isDetailOpenOnCompact = compactDetailActive,
                                onCloseDetailOnCompact = { mIsDetailOpenOnCompact = false },
                                listPane = { listModifier ->
                                    EventListPane(
                                        rows = visibleRows,
                                        isLoading = mIsLoading,
                                        appearance = appearance,
                                        selectedEventId = if (isExpanded) mSelectedEventId else 0L,
                                        bottomPadding = if (isExpanded) 16.dp else 88.dp + bottomInset,
                                        onEventClick = { id ->
                                            mSelectedEventId = id
                                            mIsDetailOpenOnCompact = true
                                        },
                                        modifier = listModifier
                                    )
                                },
                                detailPane = { detailModifier ->
                                    if (selectedDetail != null) {
                                        EventDetailPane(
                                            event = selectedDetail,
                                            isDark = mTheme.isDark,
                                            showTopActions = isExpanded,
                                            bottomPadding = if (isExpanded) 16.dp else 24.dp + bottomInset,
                                            onShowTransactions = { openTransactions(selectedDetail.id) },
                                            onEdit = { openEditEvent(selectedDetail.id) },
                                            onDelete = { mDeleteConfirmId = selectedDetail.id },
                                            modifier = detailModifier
                                        )
                                    } else {
                                        Box(modifier = detailModifier) {
                                            EmptyDetailPlaceholder()
                                        }
                                    }
                                }
                            )
                        }

                        mDeleteConfirmId?.let { targetId ->
                            ExpressiveConfirmDialog(
                                title = stringResource(id = R.string.title_warning),
                                message = stringResource(id = R.string.message_delete_event),
                                confirmText = stringResource(id = android.R.string.ok),
                                isDestructive = true,
                                onConfirm = { deleteEvent(targetId) },
                                onDismiss = { mDeleteConfirmId = null }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        LoaderManager.getInstance(this).initLoader(LOADER_EVENTS, null, eventCallbacks)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(SS_SELECTED_TAB, mSelectedTab)
        outState.putLong(SS_SELECTED_EVENT_ID, mSelectedEventId)
        outState.putBoolean(SS_DETAIL_OPEN, mIsDetailOpenOnCompact)
    }

    override fun navigateBack(): Boolean {
        if (mIsDetailOpenOnCompact) {
            mIsDetailOpenOnCompact = false
            return true
        }
        return false
    }

    override fun onThemeChanged(theme: ITheme) {
        mTheme = theme
        mThemeVersion += 1
    }

    private fun openNewEvent() {
        val intent = Intent(requireContext(), NewEditEventActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
        }
        startActivity(intent)
    }

    private fun openEditEvent(id: Long) {
        val intent = Intent(requireContext(), NewEditEventActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.EDIT_ITEM)
            putExtra(NewEditItemActivity.ID, id)
        }
        startActivity(intent)
    }

    private fun openTransactions(id: Long) {
        val intent = Intent(requireContext(), TransactionListActivity::class.java).apply {
            putExtra(TransactionListActivity.EVENT_ID, id)
        }
        startActivity(intent)
    }

    private fun deleteEvent(id: Long) {
        mDeleteConfirmId = null
        val resolver = requireContext().applicationContext.contentResolver
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_EVENTS, id)
        sBackgroundExecutor.execute {
            resolver.delete(uri, null, null)
            sMainHandler.post {
                if (!isAdded) {
                    return@post
                }
                mIsDetailOpenOnCompact = false
                if (mSelectedEventId == id) {
                    mSelectedEventId = 0L
                }
                LoaderManager.getInstance(this).restartLoader(LOADER_EVENTS, null, eventCallbacks)
            }
        }
    }

    private val eventCallbacks = object : LoaderManager.LoaderCallbacks<Pair<List<EventRowUi>, List<EventRowUi>>> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<Pair<List<EventRowUi>, List<EventRowUi>>> {
            return ObservingAsyncLoader(
                context = requireContext(),
                uris = listOf(DataContentProvider.CONTENT_EVENTS, DataContentProvider.CONTENT_TRANSACTIONS)
            ) { loadEvents(requireContext()) }
        }

        override fun onLoadFinished(
            loader: Loader<Pair<List<EventRowUi>, List<EventRowUi>>>,
            data: Pair<List<EventRowUi>, List<EventRowUi>>?
        ) {
            mRunningEvents = data?.first ?: emptyList()
            mCompletedEvents = data?.second ?: emptyList()
            mIsLoading = false
        }

        override fun onLoaderReset(loader: Loader<Pair<List<EventRowUi>, List<EventRowUi>>>) = Unit
    }

    private fun loadEvents(context: Context): Pair<List<EventRowUi>, List<EventRowUi>> {
        val running = queryEvents(context, completed = false)
        val completed = queryEvents(context, completed = true)
        return running to completed
    }

    private fun queryEvents(context: Context, completed: Boolean): List<EventRowUi> {
        val formatter = MoneyFormatter.getInstance()
        val projection = arrayOf(
            Contract.Event.ID,
            Contract.Event.ICON,
            Contract.Event.NAME,
            Contract.Event.START_DATE,
            Contract.Event.END_DATE,
            Contract.Event.NOTE,
            Contract.Event.PROGRESS
        )
        val selection = if (completed) {
            "DATE(${Contract.Event.END_DATE}) < DATE('now')"
        } else {
            "DATE(${Contract.Event.END_DATE}) >= DATE('now')"
        }
        val sortOrder = if (completed) "${Contract.Event.END_DATE} DESC" else "${Contract.Event.END_DATE} ASC"
        val out = ArrayList<EventRowUi>()
        context.contentResolver.query(
            DataContentProvider.CONTENT_EVENTS,
            projection,
            selection,
            null,
            sortOrder
        )?.use { cursor ->
            val idxId = cursor.getColumnIndexOrThrow(Contract.Event.ID)
            val idxIcon = cursor.getColumnIndexOrThrow(Contract.Event.ICON)
            val idxName = cursor.getColumnIndexOrThrow(Contract.Event.NAME)
            val idxStart = cursor.getColumnIndexOrThrow(Contract.Event.START_DATE)
            val idxEnd = cursor.getColumnIndexOrThrow(Contract.Event.END_DATE)
            val idxNote = cursor.getColumnIndexOrThrow(Contract.Event.NOTE)
            val idxProgress = cursor.getColumnIndexOrThrow(Contract.Event.PROGRESS)

            while (cursor.moveToNext()) {
                val startRaw = cursor.getString(idxStart).orEmpty()
                val endRaw = cursor.getString(idxEnd).orEmpty()
                val startDate = if (startRaw.isNotEmpty()) DateUtils.getDateFromSQLDateString(startRaw) else null
                val endDate = if (endRaw.isNotEmpty()) DateUtils.getDateFromSQLDateString(endRaw) else null
                val endFormatted = endDate?.let { DateFormatter.getFormattedDate(it) }
                val relativeEnd = if (endDate != null) {
                    val res = if (endDate.time <= System.currentTimeMillis()) {
                        R.string.relative_string_ended_on
                    } else {
                        R.string.relative_string_will_end_on
                    }
                    context.getString(res, endFormatted.orEmpty())
                } else {
                    ""
                }
                val money = Money.parse(cursor.getString(idxProgress))
                val netSum = money.currencyMoneys.values.sum()
                out.add(
                    EventRowUi(
                        id = cursor.getLong(idxId),
                        name = cursor.getString(idxName).orEmpty(),
                        icon = IconLoader.parse(cursor.getString(idxIcon)),
                        startDateFormatted = startDate?.let { DateFormatter.getFormattedDate(it) },
                        endDateFormatted = endFormatted,
                        relativeEndLabel = relativeEnd,
                        progressFormatted = formatter.getNotTintedString(money),
                        isPositive = netSum > 0L,
                        isNeutral = netSum == 0L,
                        note = if (cursor.isNull(idxNote)) null else cursor.getString(idxNote)
                    )
                )
            }
        }
        return out
    }

    companion object {
        private const val LOADER_EVENTS = 6931
        private const val SS_SELECTED_TAB = "EventMultiPanel::SelectedTab"
        private const val SS_SELECTED_EVENT_ID = "EventMultiPanel::SelectedEventId"
        private const val SS_DETAIL_OPEN = "EventMultiPanel::DetailOpen"

        private val sBackgroundExecutor: Executor = Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "EventWorker")
        }
        private val sMainHandler = Handler(Looper.getMainLooper())
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EventListPane(
    rows: List<EventRowUi>,
    isLoading: Boolean,
    appearance: FinancialAppearanceConfig,
    selectedEventId: Long,
    bottomPadding: Dp,
    onEventClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        isLoading && rows.isEmpty() -> {
            ExpressiveLoadingState(modifier = modifier.padding(bottom = bottomPadding))
        }
        rows.isEmpty() -> {
            ExpressiveEmptyState(
                message = stringResource(id = R.string.message_no_event_found),
                iconRes = R.drawable.ic_event_24dp,
                modifier = modifier.padding(bottom = bottomPadding)
            )
        }
        else -> {
            val colorScheme = MaterialTheme.colorScheme
            val semanticColors = LocalCashLedgerColors.current
            val itemSurface = segmentedListItemColor(colorScheme, appearance.isDark)
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomPadding),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                itemsIndexed(rows, key = { _, item -> "event_${item.id}" }) { index, event ->
                    val amountColor = when {
                        event.isNeutral -> colorScheme.onSurfaceVariant
                        event.isPositive -> ensureReadableColor(
                            appearance.customIncomeColor ?: semanticColors.incomeColor,
                            itemSurface,
                            isIncome = true
                        )
                        else -> ensureReadableColor(
                            appearance.customExpenseColor ?: semanticColors.expenseColor,
                            itemSurface,
                            isIncome = false
                        )
                    }
                    ExpressiveListRowCard(
                        title = event.name,
                        subtitle = event.relativeEndLabel.takeIf { it.isNotBlank() },
                        shape = expressiveSegmentedShape(index, rows.size),
                        containerColor = itemSurface,
                        selected = selectedEventId > 0L && selectedEventId == event.id,
                        leadingContent = {
                            CategoryAvatar(
                                icon = event.icon,
                                size = 40.dp,
                                containerSurface = itemSurface,
                                isDarkSurface = appearance.isDark
                            )
                        },
                        trailingContent = {
                            Text(
                                text = event.progressFormatted,
                                fontFamily = GoogleSansCodeFontFamily,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = amountColor,
                                maxLines = 1
                            )
                        },
                        onClick = { onEventClick(event.id) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EventDetailActionButtons(
    onShowTransactions: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    IconButton(onClick = onShowTransactions, shapes = IconButtonDefaults.shapes()) {
        Icon(
            painter = painterResource(id = R.drawable.ic_receipt_black_24dp),
            contentDescription = stringResource(id = R.string.menu_action_show_transaction_list)
        )
    }
    IconButton(onClick = onEdit, shapes = IconButtonDefaults.shapes()) {
        Icon(
            painter = painterResource(id = R.drawable.ic_mode_edit_black_24dp),
            contentDescription = stringResource(id = R.string.menu_action_edit_item)
        )
    }
    IconButton(onClick = onDelete, shapes = IconButtonDefaults.shapes()) {
        Icon(
            painter = painterResource(id = R.drawable.ic_delete_black_24dp),
            contentDescription = stringResource(id = R.string.menu_action_delete_item)
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EventDetailPane(
    event: EventRowUi,
    isDark: Boolean,
    showTopActions: Boolean,
    bottomPadding: Dp,
    onShowTransactions: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val cardColor = if (isDark) colorScheme.surfaceContainerHigh else colorScheme.surfaceContainerLowest

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showTopActions) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                EventDetailActionButtons(
                    onShowTransactions = onShowTransactions,
                    onEdit = onEdit,
                    onDelete = onDelete
                )
            }
            HorizontalDivider(color = colorScheme.outlineVariant)
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = cardColor
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CategoryAvatar(
                    icon = event.icon,
                    size = 56.dp,
                    containerSurface = cardColor,
                    isDarkSurface = isDark
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = event.name,
                        style = MaterialTheme.typography.headlineSmallEmphasized,
                        color = colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = event.progressFormatted,
                        fontFamily = GoogleSansCodeFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.primary
                    )
                }
            }
        }

        val fields = buildList<Pair<String, String>> {
            event.startDateFormatted?.let { add(stringResource(id = R.string.hint_start_date) to it) }
            event.endDateFormatted?.let { add(stringResource(id = R.string.hint_end_date) to it) }
            event.note?.takeIf { it.isNotBlank() }?.let { add(stringResource(id = R.string.hint_note) to it) }
        }
        if (fields.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                fields.forEachIndexed { index, (label, value) ->
                    ExpressiveListRowCard(
                        title = value,
                        subtitle = label,
                        shape = expressiveSegmentedShape(index, fields.size),
                        containerColor = cardColor,
                        onClick = {}
                    )
                }
            }
        }
    }
}
