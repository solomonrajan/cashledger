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

import android.content.ActivityNotFoundException
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import androidx.loader.app.LoaderManager
import androidx.loader.content.Loader
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Coordinates
import com.oriondev.moneywallet.model.Icon as MoneyWalletIcon
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.ui.activity.MapActivity
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity
import com.oriondev.moneywallet.ui.activity.NewEditPlaceActivity
import com.oriondev.moneywallet.ui.activity.TransactionListActivity
import com.oriondev.moneywallet.ui.fragment.base.NavigableFragment
import com.oriondev.moneywallet.ui.screen.CategoryAvatar
import com.oriondev.moneywallet.ui.screen.EmptyDetailPlaceholder
import com.oriondev.moneywallet.ui.screen.ObservingAsyncLoader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveConfirmDialog
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEmptyState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveFloatingActionButton
import com.oriondev.moneywallet.ui.screen.components.ExpressiveListRowCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveLoadingState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveTwoPaneBody
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.IconLoader
import java.util.Locale
import java.util.concurrent.Executor
import java.util.concurrent.Executors

@Immutable
private data class PlaceRowUi(
    val id: Long,
    val name: String,
    val icon: MoneyWalletIcon?,
    val address: String?,
    val coordinates: Coordinates?
)

private sealed interface PlaceDialogState {
    data object None : PlaceDialogState
    data class ConfirmDelete(val id: Long) : PlaceDialogState
    data object MapAppNotFound : PlaceDialogState
}

/**
 * Places screen implemented exclusively in Jetpack Compose with Material Design 3 Expressive.
 */
class PlaceMultiPanelFragment :
    Fragment(),
    NavigableFragment,
    ThemeEngine.ThemeObserver {

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    private var mPlaces by mutableStateOf<List<PlaceRowUi>>(emptyList())
    private var mIsLoading by mutableStateOf(true)
    private var mSelectedPlaceId by mutableLongStateOf(0L)
    private var mIsDetailOpenOnCompact by mutableStateOf(false)
    private var mDialogState by mutableStateOf<PlaceDialogState>(PlaceDialogState.None)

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
            mSelectedPlaceId = savedInstanceState.getLong(SS_SELECTED_PLACE_ID, 0L)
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
                    val selectedDetail = mPlaces.firstOrNull { it.id == mSelectedPlaceId }

                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isExpanded = maxWidth >= 840.dp
                        val compactDetailActive = !isExpanded && mIsDetailOpenOnCompact && selectedDetail != null

                        ExpressiveScaffold(
                            title = if (compactDetailActive) {
                                stringResource(id = R.string.title_fragment_item_place)
                            } else {
                                stringResource(id = R.string.menu_place)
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
                                    PlaceDetailActionButtons(
                                        onShowTransactions = { openTransactions(selectedDetail.id) },
                                        onEdit = { openEditPlace(selectedDetail.id) },
                                        onDelete = { mDialogState = PlaceDialogState.ConfirmDelete(selectedDetail.id) }
                                    )
                                } else {
                                    IconButton(
                                        onClick = { startActivity(Intent(requireContext(), MapActivity::class.java)) },
                                        shapes = IconButtonDefaults.shapes()
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_map_black_24dp),
                                            contentDescription = stringResource(id = R.string.menu_action_open_map)
                                        )
                                    }
                                }
                            },
                            floatingActionButton = {
                                if (!compactDetailActive) {
                                    ExpressiveFloatingActionButton(
                                        onClick = { openNewPlace() },
                                        contentDescription = stringResource(id = R.string.menu_place)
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
                                    PlaceListPane(
                                        rows = mPlaces,
                                        isLoading = mIsLoading,
                                        isDark = mTheme.isDark,
                                        selectedPlaceId = if (isExpanded) mSelectedPlaceId else 0L,
                                        bottomPadding = if (isExpanded) 16.dp else 88.dp + bottomInset,
                                        onPlaceClick = { id ->
                                            mSelectedPlaceId = id
                                            mIsDetailOpenOnCompact = true
                                        },
                                        modifier = listModifier
                                    )
                                },
                                detailPane = { detailModifier ->
                                    if (selectedDetail != null) {
                                        PlaceDetailPane(
                                            place = selectedDetail,
                                            isDark = mTheme.isDark,
                                            showTopActions = isExpanded,
                                            bottomPadding = if (isExpanded) 16.dp else 24.dp + bottomInset,
                                            onShowTransactions = { openTransactions(selectedDetail.id) },
                                            onEdit = { openEditPlace(selectedDetail.id) },
                                            onDelete = { mDialogState = PlaceDialogState.ConfirmDelete(selectedDetail.id) },
                                            onOpenCoordinates = { coords -> openInExternalMap(coords) },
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

                        when (val dialog = mDialogState) {
                            PlaceDialogState.None -> Unit
                            is PlaceDialogState.ConfirmDelete -> {
                                ExpressiveConfirmDialog(
                                    title = stringResource(id = R.string.title_warning),
                                    message = stringResource(id = R.string.message_delete_place),
                                    confirmText = stringResource(id = android.R.string.ok),
                                    isDestructive = true,
                                    onConfirm = { deletePlace(dialog.id) },
                                    onDismiss = { mDialogState = PlaceDialogState.None }
                                )
                            }
                            PlaceDialogState.MapAppNotFound -> {
                                ExpressiveConfirmDialog(
                                    title = stringResource(id = R.string.title_error),
                                    message = stringResource(id = R.string.message_error_activity_not_found),
                                    confirmText = stringResource(id = android.R.string.ok),
                                    dismissText = "",
                                    onConfirm = { mDialogState = PlaceDialogState.None },
                                    onDismiss = { mDialogState = PlaceDialogState.None }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        LoaderManager.getInstance(this).initLoader(LOADER_PLACES, null, placeCallbacks)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(SS_SELECTED_PLACE_ID, mSelectedPlaceId)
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

    private fun openNewPlace() {
        val intent = Intent(requireContext(), NewEditPlaceActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
        }
        startActivity(intent)
    }

    private fun openEditPlace(id: Long) {
        val intent = Intent(requireContext(), NewEditPlaceActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.EDIT_ITEM)
            putExtra(NewEditItemActivity.ID, id)
        }
        startActivity(intent)
    }

    private fun openTransactions(id: Long) {
        val intent = Intent(requireContext(), TransactionListActivity::class.java).apply {
            putExtra(TransactionListActivity.PLACE_ID, id)
        }
        startActivity(intent)
    }

    private fun openInExternalMap(coords: Coordinates) {
        try {
            val uri = Uri.parse(
                String.format(Locale.ENGLISH, "geo:0,0?q=%f,%f", coords.latitude, coords.longitude)
            )
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: ActivityNotFoundException) {
            mDialogState = PlaceDialogState.MapAppNotFound
        }
    }

    private fun deletePlace(id: Long) {
        mDialogState = PlaceDialogState.None
        val resolver = requireContext().applicationContext.contentResolver
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_PLACES, id)
        sBackgroundExecutor.execute {
            resolver.delete(uri, null, null)
            sMainHandler.post {
                if (!isAdded) {
                    return@post
                }
                mIsDetailOpenOnCompact = false
                if (mSelectedPlaceId == id) {
                    mSelectedPlaceId = 0L
                }
                LoaderManager.getInstance(this).restartLoader(LOADER_PLACES, null, placeCallbacks)
            }
        }
    }

    private val placeCallbacks = object : LoaderManager.LoaderCallbacks<List<PlaceRowUi>> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<List<PlaceRowUi>> {
            return ObservingAsyncLoader(
                context = requireContext(),
                uris = listOf(DataContentProvider.CONTENT_PLACES)
            ) { loadPlaces(requireContext()) }
        }

        override fun onLoadFinished(loader: Loader<List<PlaceRowUi>>, data: List<PlaceRowUi>?) {
            mPlaces = data ?: emptyList()
            mIsLoading = false
        }

        override fun onLoaderReset(loader: Loader<List<PlaceRowUi>>) = Unit
    }

    private fun loadPlaces(context: Context): List<PlaceRowUi> {
        val projection = arrayOf(
            Contract.Place.ID,
            Contract.Place.NAME,
            Contract.Place.ICON,
            Contract.Place.ADDRESS,
            Contract.Place.LATITUDE,
            Contract.Place.LONGITUDE
        )
        val sortOrder = "${Contract.Place.NAME} ASC"
        val out = ArrayList<PlaceRowUi>()
        context.contentResolver.query(
            DataContentProvider.CONTENT_PLACES,
            projection,
            null,
            null,
            sortOrder
        )?.use { cursor ->
            val idxId = cursor.getColumnIndexOrThrow(Contract.Place.ID)
            val idxName = cursor.getColumnIndexOrThrow(Contract.Place.NAME)
            val idxIcon = cursor.getColumnIndexOrThrow(Contract.Place.ICON)
            val idxAddress = cursor.getColumnIndexOrThrow(Contract.Place.ADDRESS)
            val idxLat = cursor.getColumnIndexOrThrow(Contract.Place.LATITUDE)
            val idxLng = cursor.getColumnIndexOrThrow(Contract.Place.LONGITUDE)

            while (cursor.moveToNext()) {
                val coords = if (!cursor.isNull(idxLat) && !cursor.isNull(idxLng)) {
                    Coordinates(cursor.getDouble(idxLat), cursor.getDouble(idxLng))
                } else {
                    null
                }
                out.add(
                    PlaceRowUi(
                        id = cursor.getLong(idxId),
                        name = cursor.getString(idxName).orEmpty(),
                        icon = IconLoader.parse(cursor.getString(idxIcon)),
                        address = if (cursor.isNull(idxAddress)) null else cursor.getString(idxAddress),
                        coordinates = coords
                    )
                )
            }
        }
        return out
    }

    companion object {
        private const val LOADER_PLACES = 6961
        private const val SS_SELECTED_PLACE_ID = "PlaceMultiPanel::SelectedPlaceId"
        private const val SS_DETAIL_OPEN = "PlaceMultiPanel::DetailOpen"

        private val sBackgroundExecutor: Executor = Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "PlaceWorker")
        }
        private val sMainHandler = Handler(Looper.getMainLooper())
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PlaceListPane(
    rows: List<PlaceRowUi>,
    isLoading: Boolean,
    isDark: Boolean,
    selectedPlaceId: Long,
    bottomPadding: Dp,
    onPlaceClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        isLoading && rows.isEmpty() -> {
            ExpressiveLoadingState(modifier = modifier.padding(bottom = bottomPadding))
        }
        rows.isEmpty() -> {
            ExpressiveEmptyState(
                message = stringResource(id = R.string.message_no_place_found),
                iconRes = R.drawable.ic_place_24dp,
                modifier = modifier.padding(bottom = bottomPadding)
            )
        }
        else -> {
            val itemSurface = segmentedListItemColor(MaterialTheme.colorScheme, isDark)
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomPadding),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                itemsIndexed(rows, key = { _, item -> "place_${item.id}" }) { index, place ->
                    ExpressiveListRowCard(
                        title = place.name,
                        subtitle = place.address?.takeIf { it.isNotBlank() },
                        shape = expressiveSegmentedShape(index, rows.size),
                        containerColor = itemSurface,
                        selected = selectedPlaceId > 0L && selectedPlaceId == place.id,
                        leadingContent = {
                            CategoryAvatar(
                                icon = place.icon,
                                size = 40.dp,
                                containerSurface = itemSurface,
                                isDarkSurface = isDark
                            )
                        },
                        onClick = { onPlaceClick(place.id) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PlaceDetailActionButtons(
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
private fun PlaceDetailPane(
    place: PlaceRowUi,
    isDark: Boolean,
    showTopActions: Boolean,
    bottomPadding: Dp,
    onShowTransactions: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onOpenCoordinates: (Coordinates) -> Unit,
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
                PlaceDetailActionButtons(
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
                    icon = place.icon,
                    size = 56.dp,
                    containerSurface = cardColor,
                    isDarkSurface = isDark
                )
                Text(
                    text = place.name,
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    color = colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        val addressValue = place.address?.takeIf { it.isNotBlank() }
            ?: stringResource(id = R.string.hint_address_unknown)
        ExpressiveListRowCard(
            title = addressValue,
            subtitle = stringResource(id = R.string.hint_address),
            shape = RoundedCornerShape(24.dp),
            containerColor = cardColor,
            onClick = {}
        )

        place.coordinates?.let { coords ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = cardColor
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(id = R.string.menu_action_open_map),
                            style = MaterialTheme.typography.titleMediumEmphasized,
                            color = colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = String.format(Locale.ENGLISH, "%.5f, %.5f", coords.latitude, coords.longitude),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { onOpenCoordinates(coords) },
                        shapes = ButtonDefaults.shapes()
                    ) {
                        Text(text = stringResource(id = R.string.action_open))
                    }
                }
            }
        }
    }
}
