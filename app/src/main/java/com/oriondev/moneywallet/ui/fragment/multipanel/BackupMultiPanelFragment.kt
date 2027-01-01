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

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentContainerView
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.BackupService
import com.oriondev.moneywallet.storage.database.backup.BackupManager
import com.oriondev.moneywallet.ui.fragment.base.NavigableFragment
import com.oriondev.moneywallet.ui.fragment.secondary.BackupHandlerFragment
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEmptyState
import com.oriondev.moneywallet.ui.screen.components.ExpressiveListRowCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSectionHeader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveShapeBadge
import com.oriondev.moneywallet.ui.screen.components.ExpressiveTwoPaneBody
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.theme.AppThemeMode
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.ThemePreferencesStore
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import androidx.compose.foundation.isSystemInDarkTheme

/**
 * Pure Jetpack Compose Material Design 3 Expressive backup services browser.
 */
class BackupMultiPanelFragment : Fragment(), NavigableFragment {

    private var allowBackup: Boolean = true
    private var allowRestore: Boolean = true
    private var selectedServiceId by mutableStateOf<String?>(null)
    private var detailContainerId: Int = View.NO_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val args = arguments ?: throw IllegalStateException(
            "Arguments bundle is null, please instantiate the fragment using newInstance()."
        )
        allowBackup = args.getBoolean(ARG_ALLOW_BACKUP, true)
        allowRestore = args.getBoolean(ARG_ALLOW_RESTORE, true)
        selectedServiceId = savedInstanceState?.getString(SS_SELECTED_SERVICE_ID)
        detailContainerId = savedInstanceState?.getInt(SS_DETAIL_CONTAINER_ID, View.NO_ID) ?: View.NO_ID
        if (detailContainerId == View.NO_ID) {
            detailContainerId = View.generateViewId()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(SS_SELECTED_SERVICE_ID, selectedServiceId)
        outState.putInt(SS_DETAIL_CONTAINER_ID, detailContainerId)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val services = BackupManager.getBackupServices()
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val settings by ThemePreferencesStore.state.collectAsState()
                val systemDark = isSystemInDarkTheme()
                val isDark = when (settings.mode) {
                    AppThemeMode.SYSTEM_DEFAULT -> systemDark
                    AppThemeMode.LIGHT -> false
                    AppThemeMode.DARK -> true
                }
                CashLedgerTheme(darkTheme = isDark) {
                    val itemSurface = segmentedListItemColor(MaterialTheme.colorScheme, isDark)
                    val activeId = selectedServiceId

                    ExpressiveScaffold(
                        title = stringResource(id = R.string.title_activity_backup_services),
                        isDark = isDark,
                        onNavigateBack = {
                            if (!navigateBack()) {
                                @Suppress("DEPRECATION")
                                activity?.onBackPressed()
                            }
                        }
                    ) { innerPadding ->
                        ExpressiveTwoPaneBody(
                            innerPadding = innerPadding,
                            isDark = isDark,
                            isDetailOpenOnCompact = activeId != null,
                            onCloseDetailOnCompact = { selectedServiceId = null },
                            listPane = { paneModifier ->
                                LazyColumn(
                                    modifier = paneModifier.fillMaxSize(),
                                    contentPadding = PaddingValues(
                                        start = 16.dp,
                                        end = 16.dp,
                                        top = 12.dp,
                                        bottom = 24.dp + innerPadding.calculateBottomPadding()
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    item(key = "header") {
                                        ExpressiveSectionHeader(title = stringResource(id = R.string.title_activity_backup_services))
                                    }
                                    itemsIndexed(
                                        items = services,
                                        key = { _, service -> service.identifier }
                                    ) { index, service ->
                                        ExpressiveListRowCard(
                                            title = stringResource(id = service.nameRes),
                                            selected = service.identifier == activeId,
                                            shape = expressiveSegmentedShape(index, services.size),
                                            containerColor = itemSurface,
                                            leadingContent = {
                                                ExpressiveShapeBadge(
                                                    index = index,
                                                    iconRes = service.iconRes
                                                )
                                            },
                                            onClick = { onBackupServiceClick(service) }
                                        )
                                    }
                                }
                            },
                            detailPane = { paneModifier ->
                                if (activeId == null) {
                                    ExpressiveEmptyState(
                                        message = stringResource(id = R.string.title_activity_backup_services),
                                        iconRes = R.drawable.ic_restore_24dp,
                                        modifier = paneModifier
                                    )
                                } else {
                                    AndroidView(
                                        factory = { context ->
                                            FragmentContainerView(context).apply {
                                                id = detailContainerId
                                            }
                                        },
                                        update = {
                                            attachHandlerFragment(activeId)
                                        },
                                        modifier = paneModifier.fillMaxSize()
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    private fun onBackupServiceClick(service: BackupService) {
        selectedServiceId = service.identifier
    }

    private fun attachHandlerFragment(backendId: String) {
        if (!isAdded) {
            return
        }
        val tag = "BackupMultiPanelFragment::Fragment::$backendId"
        val existing = childFragmentManager.findFragmentByTag(tag)
        val currentInContainer = childFragmentManager.findFragmentById(detailContainerId)
        if (currentInContainer != null && currentInContainer.tag == tag) {
            return
        }
        val target = existing ?: BackupHandlerFragment.newInstance(backendId, allowBackup, allowRestore)
        childFragmentManager.beginTransaction()
            .replace(detailContainerId, target, tag)
            .commitAllowingStateLoss()
    }

    override fun navigateBack(): Boolean {
        if (selectedServiceId != null) {
            selectedServiceId = null
            return true
        }
        return false
    }

    companion object {
        private const val ARG_ALLOW_BACKUP = "BackupMultiPanelFragment::Arguments::AllowBackup"
        private const val ARG_ALLOW_RESTORE = "BackupMultiPanelFragment::Arguments::AllowRestore"
        private const val SS_SELECTED_SERVICE_ID = "BackupMultiPanelFragment::State::SelectedServiceId"
        private const val SS_DETAIL_CONTAINER_ID = "BackupMultiPanelFragment::State::DetailContainerId"

        @JvmStatic
        fun newInstance(allowBackup: Boolean, allowRestore: Boolean): BackupMultiPanelFragment {
            return BackupMultiPanelFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(ARG_ALLOW_BACKUP, allowBackup)
                    putBoolean(ARG_ALLOW_RESTORE, allowRestore)
                }
            }
        }
    }
}
