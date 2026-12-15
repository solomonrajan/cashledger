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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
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
import com.oriondev.moneywallet.model.Icon as MoneyWalletIcon
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity
import com.oriondev.moneywallet.ui.activity.NewEditPersonActivity
import com.oriondev.moneywallet.ui.activity.NewEditTransactionActivity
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
import java.util.concurrent.Executor
import java.util.concurrent.Executors

@Immutable
private data class PersonRowUi(
    val id: Long,
    val name: String,
    val icon: MoneyWalletIcon?,
    val note: String?
)

/**
 * People screen implemented exclusively in Jetpack Compose with Material Design 3 Expressive.
 */
class PersonMultiPanelFragment :
    Fragment(),
    NavigableFragment,
    ThemeEngine.ThemeObserver {

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    private var mPeople by mutableStateOf<List<PersonRowUi>>(emptyList())
    private var mIsLoading by mutableStateOf(true)
    private var mSelectedPersonId by mutableLongStateOf(0L)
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
            mSelectedPersonId = savedInstanceState.getLong(SS_SELECTED_PERSON_ID, 0L)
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
                    val selectedDetail = mPeople.firstOrNull { it.id == mSelectedPersonId }

                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isExpanded = maxWidth >= 840.dp
                        val compactDetailActive = !isExpanded && mIsDetailOpenOnCompact && selectedDetail != null

                        ExpressiveScaffold(
                            title = if (compactDetailActive) {
                                stringResource(id = R.string.title_fragment_item_person)
                            } else {
                                stringResource(id = R.string.menu_people)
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
                                    PersonDetailActionButtons(
                                        onNewTransaction = { openNewTransactionForPerson(selectedDetail.id) },
                                        onShowTransactions = { openTransactions(selectedDetail.id) },
                                        onEdit = { openEditPerson(selectedDetail.id) },
                                        onDelete = { mDeleteConfirmId = selectedDetail.id }
                                    )
                                }
                            },
                            floatingActionButton = {
                                if (!compactDetailActive) {
                                    ExpressiveFloatingActionButton(
                                        onClick = { openNewPerson() },
                                        contentDescription = stringResource(id = R.string.menu_people)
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
                                    PersonListPane(
                                        rows = mPeople,
                                        isLoading = mIsLoading,
                                        isDark = mTheme.isDark,
                                        selectedPersonId = if (isExpanded) mSelectedPersonId else 0L,
                                        bottomPadding = if (isExpanded) 16.dp else 88.dp + bottomInset,
                                        onPersonClick = { id ->
                                            mSelectedPersonId = id
                                            mIsDetailOpenOnCompact = true
                                        },
                                        modifier = listModifier
                                    )
                                },
                                detailPane = { detailModifier ->
                                    if (selectedDetail != null) {
                                        PersonDetailPane(
                                            person = selectedDetail,
                                            isDark = mTheme.isDark,
                                            showTopActions = isExpanded,
                                            bottomPadding = if (isExpanded) 16.dp else 24.dp + bottomInset,
                                            onNewTransaction = { openNewTransactionForPerson(selectedDetail.id) },
                                            onShowTransactions = { openTransactions(selectedDetail.id) },
                                            onEdit = { openEditPerson(selectedDetail.id) },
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
                                message = stringResource(id = R.string.message_delete_person),
                                confirmText = stringResource(id = android.R.string.ok),
                                isDestructive = true,
                                onConfirm = { deletePerson(targetId) },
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
        LoaderManager.getInstance(this).initLoader(LOADER_PEOPLE, null, personCallbacks)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(SS_SELECTED_PERSON_ID, mSelectedPersonId)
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

    private fun openNewPerson() {
        val intent = Intent(requireContext(), NewEditPersonActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
        }
        startActivity(intent)
    }

    private fun openEditPerson(id: Long) {
        val intent = Intent(requireContext(), NewEditPersonActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.EDIT_ITEM)
            putExtra(NewEditItemActivity.ID, id)
        }
        startActivity(intent)
    }

    private fun openTransactions(id: Long) {
        val intent = Intent(requireContext(), TransactionListActivity::class.java).apply {
            putExtra(TransactionListActivity.PERSON_ID, id)
        }
        startActivity(intent)
    }

    private fun openNewTransactionForPerson(id: Long) {
        val intent = Intent(requireContext(), NewEditTransactionActivity::class.java).apply {
            putExtra(NewEditItemActivity.MODE, NewEditItemActivity.Mode.NEW_ITEM)
            putExtra(NewEditTransactionActivity.PERSON_ID, id)
        }
        startActivity(intent)
    }

    private fun deletePerson(id: Long) {
        mDeleteConfirmId = null
        val resolver = requireContext().applicationContext.contentResolver
        val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_PEOPLE, id)
        sBackgroundExecutor.execute {
            resolver.delete(uri, null, null)
            sMainHandler.post {
                if (!isAdded) {
                    return@post
                }
                mIsDetailOpenOnCompact = false
                if (mSelectedPersonId == id) {
                    mSelectedPersonId = 0L
                }
                LoaderManager.getInstance(this).restartLoader(LOADER_PEOPLE, null, personCallbacks)
            }
        }
    }

    private val personCallbacks = object : LoaderManager.LoaderCallbacks<List<PersonRowUi>> {
        override fun onCreateLoader(id: Int, args: Bundle?): Loader<List<PersonRowUi>> {
            return ObservingAsyncLoader(
                context = requireContext(),
                uris = listOf(DataContentProvider.CONTENT_PEOPLE)
            ) { loadPeople(requireContext()) }
        }

        override fun onLoadFinished(loader: Loader<List<PersonRowUi>>, data: List<PersonRowUi>?) {
            mPeople = data ?: emptyList()
            mIsLoading = false
        }

        override fun onLoaderReset(loader: Loader<List<PersonRowUi>>) = Unit
    }

    private fun loadPeople(context: Context): List<PersonRowUi> {
        val projection = arrayOf(
            Contract.Person.ID,
            Contract.Person.NAME,
            Contract.Person.ICON,
            Contract.Person.NOTE
        )
        val sortOrder = "${Contract.Person.NAME} ASC"
        val out = ArrayList<PersonRowUi>()
        context.contentResolver.query(
            DataContentProvider.CONTENT_PEOPLE,
            projection,
            null,
            null,
            sortOrder
        )?.use { cursor ->
            val idxId = cursor.getColumnIndexOrThrow(Contract.Person.ID)
            val idxName = cursor.getColumnIndexOrThrow(Contract.Person.NAME)
            val idxIcon = cursor.getColumnIndexOrThrow(Contract.Person.ICON)
            val idxNote = cursor.getColumnIndexOrThrow(Contract.Person.NOTE)
            while (cursor.moveToNext()) {
                out.add(
                    PersonRowUi(
                        id = cursor.getLong(idxId),
                        name = cursor.getString(idxName).orEmpty(),
                        icon = IconLoader.parse(cursor.getString(idxIcon)),
                        note = if (cursor.isNull(idxNote)) null else cursor.getString(idxNote)
                    )
                )
            }
        }
        return out
    }

    companion object {
        private const val LOADER_PEOPLE = 6971
        private const val SS_SELECTED_PERSON_ID = "PersonMultiPanel::SelectedPersonId"
        private const val SS_DETAIL_OPEN = "PersonMultiPanel::DetailOpen"

        private val sBackgroundExecutor: Executor = Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "PersonWorker")
        }
        private val sMainHandler = Handler(Looper.getMainLooper())
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PersonListPane(
    rows: List<PersonRowUi>,
    isLoading: Boolean,
    isDark: Boolean,
    selectedPersonId: Long,
    bottomPadding: Dp,
    onPersonClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        isLoading && rows.isEmpty() -> {
            ExpressiveLoadingState(modifier = modifier.padding(bottom = bottomPadding))
        }
        rows.isEmpty() -> {
            ExpressiveEmptyState(
                message = stringResource(id = R.string.message_no_person_found),
                iconRes = R.drawable.ic_people_black_24dp,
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
                itemsIndexed(rows, key = { _, item -> "person_${item.id}" }) { index, person ->
                    ExpressiveListRowCard(
                        title = person.name,
                        subtitle = person.note?.takeIf { it.isNotBlank() },
                        shape = expressiveSegmentedShape(index, rows.size),
                        containerColor = itemSurface,
                        selected = selectedPersonId > 0L && selectedPersonId == person.id,
                        leadingContent = {
                            CategoryAvatar(
                                icon = person.icon,
                                size = 40.dp,
                                containerSurface = itemSurface,
                                isDarkSurface = isDark
                            )
                        },
                        onClick = { onPersonClick(person.id) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PersonDetailActionButtons(
    onNewTransaction: () -> Unit,
    onShowTransactions: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    IconButton(onClick = onNewTransaction, shapes = IconButtonDefaults.shapes()) {
        Icon(
            painter = painterResource(id = R.drawable.ic_add_24dp),
            contentDescription = stringResource(id = R.string.menu_action_new_transaction_for_person)
        )
    }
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
private fun PersonDetailPane(
    person: PersonRowUi,
    isDark: Boolean,
    showTopActions: Boolean,
    bottomPadding: Dp,
    onNewTransaction: () -> Unit,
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
                PersonDetailActionButtons(
                    onNewTransaction = onNewTransaction,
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
                    icon = person.icon,
                    size = 56.dp,
                    containerSurface = cardColor,
                    isDarkSurface = isDark
                )
                Text(
                    text = person.name,
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    color = colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onNewTransaction,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.weight(1f)
            ) {
                Text(text = stringResource(id = R.string.menu_action_new_transaction_for_person))
            }
            FilledTonalButton(
                onClick = onShowTransactions,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.weight(1f)
            ) {
                Text(text = stringResource(id = R.string.menu_action_show_transaction_list))
            }
        }

        person.note?.takeIf { it.isNotBlank() }?.let { noteText ->
            ExpressiveListRowCard(
                title = noteText,
                subtitle = stringResource(id = R.string.hint_note),
                shape = RoundedCornerShape(24.dp),
                containerColor = cardColor,
                onClick = {}
            )
        }
    }
}
