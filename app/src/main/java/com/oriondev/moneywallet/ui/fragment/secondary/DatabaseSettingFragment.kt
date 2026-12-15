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

package com.oriondev.moneywallet.ui.fragment.secondary

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.ui.activity.BackupListActivity
import com.oriondev.moneywallet.ui.activity.ImportExportActivity
import com.oriondev.moneywallet.ui.screen.components.ExpressiveListRowCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSectionHeader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveShapeBadge
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.theme.AppThemeMode
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.ThemePreferencesStore
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor

/**
 * Database settings screen implemented exclusively in Jetpack Compose with Material Design 3 Expressive.
 */
class DatabaseSettingFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val fillsWindow = resources.getBoolean(R.bool.secondary_panel_fills_window)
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
                CashLedgerTheme {
                    DatabaseSettingsScreen(
                        isDark = isDark,
                        fillsWindow = fillsWindow,
                        onOpenBackupServices = {
                            startActivity(
                                Intent(activity, BackupListActivity::class.java).apply {
                                    putExtra(BackupListActivity.BACKUP_MODE, BackupListActivity.FULL)
                                }
                            )
                        },
                        onOpenImportData = {
                            startActivity(
                                Intent(activity, ImportExportActivity::class.java).apply {
                                    putExtra(ImportExportActivity.MODE, ImportExportActivity.MODE_IMPORT)
                                }
                            )
                        },
                        onOpenExportData = {
                            startActivity(
                                Intent(activity, ImportExportActivity::class.java).apply {
                                    putExtra(ImportExportActivity.MODE, ImportExportActivity.MODE_EXPORT)
                                }
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DatabaseSettingsScreen(
    isDark: Boolean,
    fillsWindow: Boolean,
    onOpenBackupServices: () -> Unit,
    onOpenImportData: () -> Unit,
    onOpenExportData: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val canvasColor = segmentedListCanvasColor(colorScheme, isDark)
    val itemColor = segmentedListItemColor(colorScheme, isDark)
    val layoutDirection = LocalLayoutDirection.current
    val insets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
        .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
        .asPaddingValues()
    val startInset = if (fillsWindow) insets.calculateStartPadding(layoutDirection) else 0.dp
    val endInset = if (fillsWindow) insets.calculateEndPadding(layoutDirection) else 0.dp
    val bottomInset = insets.calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasColor)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("database_settings_list"),
            contentPadding = PaddingValues(
                start = 16.dp + startInset,
                end = 16.dp + endInset,
                top = 12.dp,
                bottom = 24.dp + bottomInset
            ),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            item(key = "backup_header") {
                ExpressiveSectionHeader(title = stringResource(id = R.string.setting_category_database_backup))
            }

            item(key = "backup_services") {
                ExpressiveListRowCard(
                    title = stringResource(id = R.string.setting_title_database_backup_services),
                    subtitle = stringResource(id = R.string.setting_summary_database_backup_services),
                    shape = expressiveSegmentedShape(index = 0, count = 1),
                    containerColor = itemColor,
                    leadingContent = {
                        ExpressiveShapeBadge(
                            index = 0,
                            iconRes = R.drawable.ic_sd_24dp
                        )
                    },
                    onClick = onOpenBackupServices
                )
            }

            item(key = "import_export_spacer") {
                Spacer(modifier = Modifier.height(14.dp))
            }

            item(key = "import_export_header") {
                ExpressiveSectionHeader(title = stringResource(id = R.string.setting_category_database_import_export))
            }

            item(key = "import_data") {
                ExpressiveListRowCard(
                    title = stringResource(id = R.string.setting_title_import_data),
                    subtitle = stringResource(id = R.string.setting_summary_import_data),
                    shape = expressiveSegmentedShape(index = 0, count = 2),
                    containerColor = itemColor,
                    leadingContent = {
                        ExpressiveShapeBadge(
                            index = 1,
                            iconRes = R.drawable.ic_restore_24dp
                        )
                    },
                    onClick = onOpenImportData
                )
            }

            item(key = "export_data") {
                ExpressiveListRowCard(
                    title = stringResource(id = R.string.setting_title_export_data),
                    subtitle = stringResource(id = R.string.setting_summary_export_data),
                    shape = expressiveSegmentedShape(index = 1, count = 2),
                    containerColor = itemColor,
                    leadingContent = {
                        ExpressiveShapeBadge(
                            index = 2,
                            iconRes = R.drawable.ic_swap_vert_black_24dp
                        )
                    },
                    onClick = onOpenExportData
                )
            }
        }
    }
}
