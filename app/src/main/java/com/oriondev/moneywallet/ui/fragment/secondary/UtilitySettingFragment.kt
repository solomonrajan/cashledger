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

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.LockMode
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.CategoryRuleListActivity
import com.oriondev.moneywallet.ui.activity.CurrencyListActivity
import com.oriondev.moneywallet.ui.activity.LockActivity
import com.oriondev.moneywallet.ui.screen.components.ExpressiveListRowCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSectionHeader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveShapeBadge
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSingleChoiceDialog
import com.oriondev.moneywallet.ui.screen.components.ExpressiveTextInputDialog
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.theme.AppThemeMode
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.ThemePreferencesStore
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.utils.DateFormatter
import com.oriondev.moneywallet.utils.Urls
import com.oriondev.moneywallet.utils.Utils
import com.oriondev.moneywallet.view.MapViewWrapper
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private enum class UtilityDialogState {
    NONE,
    DAILY_REMINDER,
    SECURITY_MODE,
    MAP_TILE_SERVER
}

/**
 * Utility settings screen implemented exclusively in Jetpack Compose with Material Design 3 Expressive.
 */
class UtilitySettingFragment : Fragment() {

    private val mNotificationPermissionLauncher: ActivityResultLauncher<String> =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private val mLockActivityLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            refreshState()
        }

    private var mDailyReminderHour by mutableIntStateOf(PreferenceManager.DAILY_REMINDER_DISABLED)
    private var mLockMode by mutableStateOf(LockMode.NONE)
    private var mMapTileServer by mutableStateOf("")
    private var mDialogState by mutableStateOf(UtilityDialogState.NONE)
    private var mSupportsFingerprint by mutableStateOf(false)
    private var mSupportsCustomTileServer by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        refreshState()
    }

    override fun onResume() {
        super.onResume()
        refreshState()
    }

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
                    UtilitySettingsScreen(
                        isDark = isDark,
                        fillsWindow = fillsWindow,
                        dailyReminderHour = mDailyReminderHour,
                        lockMode = mLockMode,
                        supportsFingerprint = mSupportsFingerprint,
                        supportsCustomTileServer = mSupportsCustomTileServer,
                        mapTileServer = mMapTileServer,
                        dialogState = mDialogState,
                        onOpenDialog = { mDialogState = it },
                        onSelectDailyReminder = { hour ->
                            mDialogState = UtilityDialogState.NONE
                            PreferenceManager.setCurrentDailyReminder(requireContext(), hour)
                            mDailyReminderHour = PreferenceManager.getCurrentDailyReminder()
                            if (hour != PreferenceManager.DAILY_REMINDER_DISABLED) {
                                requestNotificationPermission()
                            }
                        },
                        onSelectSecurityMode = { selectedMode ->
                            mDialogState = UtilityDialogState.NONE
                            if (selectedMode != mLockMode) {
                                launchLockModeChange(selectedMode)
                            }
                        },
                        onChangeSecurityKey = {
                            activity?.let { startActivity(LockActivity.changeKey(it)) }
                        },
                        onSaveMapTileServer = { url ->
                            val trimmed = url.trim()
                            PreferenceManager.setMapTileServer(trimmed.ifEmpty { null })
                            mMapTileServer = PreferenceManager.getMapTileServer().orEmpty()
                            mDialogState = UtilityDialogState.NONE
                        },
                        onOpenCurrencies = {
                            activity?.let { act ->
                                startActivity(
                                    Intent(act, CurrencyListActivity::class.java).apply {
                                        putExtra(
                                            CurrencyListActivity.ACTIVITY_MODE,
                                            CurrencyListActivity.CURRENCY_MANAGER
                                        )
                                    }
                                )
                            }
                        },
                        onOpenCategoryRules = {
                            activity?.let { act ->
                                startActivity(Intent(act, CategoryRuleListActivity::class.java))
                            }
                        }
                    )
                }
            }
        }
    }

    private fun refreshState() {
        mDailyReminderHour = PreferenceManager.getCurrentDailyReminder()
        mLockMode = PreferenceManager.getCurrentLockMode()
        mMapTileServer = PreferenceManager.getMapTileServer().orEmpty()
        mSupportsFingerprint = context?.let { isFingerprintAuthSupported(it) } == true
        mSupportsCustomTileServer = MapViewWrapper.supportsCustomTileServer()
    }

    private fun launchLockModeChange(targetMode: LockMode) {
        val act = activity ?: return
        val intent = when (targetMode) {
            LockMode.NONE -> LockActivity.disableLock(act)
            LockMode.PIN,
            LockMode.SEQUENCE,
            LockMode.FINGERPRINT -> {
                if (mLockMode == LockMode.NONE) {
                    LockActivity.enableLock(act, targetMode)
                } else {
                    LockActivity.changeMode(act, targetMode)
                }
            }
        }
        if (intent != null) {
            mLockActivityLauncher.launch(intent)
        }
    }

    private fun isFingerprintAuthSupported(context: Context): Boolean {
        val status = BiometricManager.from(context).canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG
        )
        return status == BiometricManager.BIOMETRIC_SUCCESS ||
            status == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED
    }

    private fun requestNotificationPermission() {
        val act = activity
        if (act != null && Utils.shouldAskNotificationPermission(act)) {
            PreferenceManager.setAskedNotificationPermission()
            mNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    companion object {
        private const val HOURS_IN_DAY = 24

        internal fun hourOfDayFormat(): DateFormat {
            val format = SimpleDateFormat(DateFormatter.getTimePattern(), Locale.getDefault())
            format.timeZone = TimeZone.getTimeZone("UTC")
            return format
        }

        internal fun formatHourOfDay(format: DateFormat, hour: Int): String {
            return format.format(Date(hour * DateUtils.HOUR_IN_MILLIS))
        }
    }
}

@Composable
private fun UtilitySettingsScreen(
    isDark: Boolean,
    fillsWindow: Boolean,
    dailyReminderHour: Int,
    lockMode: LockMode,
    supportsFingerprint: Boolean,
    supportsCustomTileServer: Boolean,
    mapTileServer: String,
    dialogState: UtilityDialogState,
    onOpenDialog: (UtilityDialogState) -> Unit,
    onSelectDailyReminder: (Int) -> Unit,
    onSelectSecurityMode: (LockMode) -> Unit,
    onChangeSecurityKey: () -> Unit,
    onSaveMapTileServer: (String) -> Unit,
    onOpenCurrencies: () -> Unit,
    onOpenCategoryRules: () -> Unit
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

    val timeFormat = UtilitySettingFragment.hourOfDayFormat()
    val reminderSummary = if (dailyReminderHour == PreferenceManager.DAILY_REMINDER_DISABLED) {
        stringResource(id = R.string.setting_item_daily_reminder_none)
    } else {
        stringResource(
            id = R.string.setting_summary_daily_reminder,
            UtilitySettingFragment.formatHourOfDay(timeFormat, dailyReminderHour)
        )
    }

    val lockSummary = when (lockMode) {
        LockMode.NONE -> stringResource(id = R.string.setting_item_security_none)
        LockMode.PIN -> stringResource(id = R.string.setting_item_security_pin)
        LockMode.SEQUENCE -> stringResource(id = R.string.setting_item_security_sequence)
        LockMode.FINGERPRINT -> stringResource(id = R.string.setting_item_security_fingerprint)
    }
    val hasChangeKeyRow = lockMode == LockMode.PIN || lockMode == LockMode.SEQUENCE
    val securityItemCount = if (hasChangeKeyRow) 2 else 1

    val mapSummary = if (mapTileServer.isBlank()) {
        stringResource(id = R.string.setting_summary_map_tile_server_default)
    } else {
        stringResource(id = R.string.setting_summary_map_tile_server, mapTileServer)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasColor)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("utility_settings_list"),
            contentPadding = PaddingValues(
                start = 16.dp + startInset,
                end = 16.dp + endInset,
                top = 12.dp,
                bottom = 24.dp + bottomInset
            ),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            item(key = "notification_header") {
                ExpressiveSectionHeader(title = stringResource(id = R.string.setting_category_utility_notification))
            }

            item(key = "daily_reminder") {
                ExpressiveListRowCard(
                    title = stringResource(id = R.string.setting_title_daily_reminder),
                    subtitle = reminderSummary,
                    shape = expressiveSegmentedShape(index = 0, count = 1),
                    containerColor = itemColor,
                    leadingContent = {
                        ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_restore_24dp)
                    },
                    onClick = { onOpenDialog(UtilityDialogState.DAILY_REMINDER) }
                )
            }

            item(key = "security_spacer") {
                Spacer(modifier = Modifier.height(14.dp))
            }

            item(key = "security_header") {
                ExpressiveSectionHeader(title = stringResource(id = R.string.setting_category_utility_security))
            }

            item(key = "security_mode") {
                ExpressiveListRowCard(
                    title = stringResource(id = R.string.setting_title_security),
                    subtitle = lockSummary,
                    shape = expressiveSegmentedShape(index = 0, count = securityItemCount),
                    containerColor = itemColor,
                    leadingContent = {
                        ExpressiveShapeBadge(index = 1, iconRes = R.drawable.ic_vpn_key_black_24dp)
                    },
                    onClick = { onOpenDialog(UtilityDialogState.SECURITY_MODE) }
                )
            }

            if (hasChangeKeyRow) {
                item(key = "security_change_key") {
                    val titleRes = if (lockMode == LockMode.PIN) {
                        R.string.setting_title_security_change_pin
                    } else {
                        R.string.setting_title_security_change_sequence
                    }
                    ExpressiveListRowCard(
                        title = stringResource(id = titleRes),
                        shape = expressiveSegmentedShape(index = 1, count = securityItemCount),
                        containerColor = itemColor,
                        leadingContent = {
                            ExpressiveShapeBadge(index = 2, iconRes = R.drawable.ic_mode_edit_black_24dp)
                        },
                        onClick = onChangeSecurityKey
                    )
                }
            }

            if (supportsCustomTileServer) {
                item(key = "map_spacer") {
                    Spacer(modifier = Modifier.height(14.dp))
                }

                item(key = "map_header") {
                    ExpressiveSectionHeader(title = stringResource(id = R.string.setting_category_utility_map))
                }

                item(key = "map_tile_server") {
                    ExpressiveListRowCard(
                        title = stringResource(id = R.string.setting_title_map_tile_server),
                        subtitle = mapSummary,
                        shape = expressiveSegmentedShape(index = 0, count = 1),
                        containerColor = itemColor,
                        leadingContent = {
                            ExpressiveShapeBadge(index = 3, iconRes = R.drawable.ic_place_24dp)
                        },
                        onClick = { onOpenDialog(UtilityDialogState.MAP_TILE_SERVER) }
                    )
                }
            }

            item(key = "tools_spacer") {
                Spacer(modifier = Modifier.height(14.dp))
            }

            item(key = "tools_header") {
                ExpressiveSectionHeader(title = stringResource(id = R.string.setting_title_currency_management))
            }

            item(key = "currency_management") {
                ExpressiveListRowCard(
                    title = stringResource(id = R.string.setting_title_currency_management),
                    subtitle = stringResource(id = R.string.setting_summary_currency_management),
                    shape = expressiveSegmentedShape(index = 0, count = 2),
                    containerColor = itemColor,
                    leadingContent = {
                        ExpressiveShapeBadge(index = 4, iconRes = R.drawable.ic_cash_multiple_24dp)
                    },
                    onClick = onOpenCurrencies
                )
            }

            item(key = "category_rules") {
                ExpressiveListRowCard(
                    title = stringResource(id = R.string.setting_title_category_rules),
                    subtitle = stringResource(id = R.string.setting_summary_category_rules),
                    shape = expressiveSegmentedShape(index = 1, count = 2),
                    containerColor = itemColor,
                    leadingContent = {
                        ExpressiveShapeBadge(index = 5, iconRes = R.drawable.ic_table_large_24dp)
                    },
                    onClick = onOpenCategoryRules
                )
            }
        }
    }

    when (dialogState) {
        UtilityDialogState.NONE -> Unit
        UtilityDialogState.DAILY_REMINDER -> {
            val disabledLabel = stringResource(id = R.string.setting_item_daily_reminder_none)
            val options = buildList {
                add(PreferenceManager.DAILY_REMINDER_DISABLED.toString() to disabledLabel)
                for (hour in 0 until 24) {
                    add(hour.toString() to UtilitySettingFragment.formatHourOfDay(timeFormat, hour))
                }
            }
            ExpressiveSingleChoiceDialog(
                title = stringResource(id = R.string.setting_title_daily_reminder),
                options = options,
                selectedKey = dailyReminderHour.toString(),
                onSelect = { key -> onSelectDailyReminder(key.toInt()) },
                onDismiss = { onOpenDialog(UtilityDialogState.NONE) }
            )
        }
        UtilityDialogState.SECURITY_MODE -> {
            val options = buildList {
                add(LockMode.NONE.valueAsString to stringResource(id = R.string.setting_item_security_none))
                add(LockMode.PIN.valueAsString to stringResource(id = R.string.setting_item_security_pin))
                add(LockMode.SEQUENCE.valueAsString to stringResource(id = R.string.setting_item_security_sequence))
                if (supportsFingerprint) {
                    add(
                        LockMode.FINGERPRINT.valueAsString to
                            stringResource(id = R.string.setting_item_security_fingerprint)
                    )
                }
            }
            ExpressiveSingleChoiceDialog(
                title = stringResource(id = R.string.setting_title_security),
                options = options,
                selectedKey = lockMode.valueAsString,
                onSelect = { key -> onSelectSecurityMode(LockMode.get(key.toInt())) },
                onDismiss = { onOpenDialog(UtilityDialogState.NONE) }
            )
        }
        UtilityDialogState.MAP_TILE_SERVER -> {
            val invalidMsg = stringResource(id = R.string.setting_summary_map_tile_server_invalid)
            ExpressiveTextInputDialog(
                title = stringResource(id = R.string.setting_title_map_tile_server),
                initialValue = mapTileServer,
                label = stringResource(id = R.string.setting_hint_map_tile_server),
                isError = { input ->
                    val trimmed = input.trim()
                    if (trimmed.isNotEmpty() && !Urls.isUsableTileAddress(trimmed)) {
                        invalidMsg
                    } else {
                        null
                    }
                },
                onConfirm = onSaveMapTileServer,
                onDismiss = { onOpenDialog(UtilityDialogState.NONE) }
            )
        }
    }
}
