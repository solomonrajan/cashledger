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

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Group
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.screen.CustomDigitsConfig
import com.oriondev.moneywallet.ui.screen.SelectionOption
import com.oriondev.moneywallet.ui.screen.UserInterfaceDialogState
import com.oriondev.moneywallet.ui.screen.UserInterfaceSettingsScreen
import com.oriondev.moneywallet.ui.screen.UserInterfaceSettingsUiState
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.ThemePreferencesStore
import com.oriondev.moneywallet.utils.CurrencyManager
import com.oriondev.moneywallet.utils.DateFormatter
import com.oriondev.moneywallet.utils.MoneyFormatter
import java.text.DateFormatSymbols
import java.util.Calendar
import java.util.Locale

/**
 * User Interface settings page implemented exclusively in Jetpack Compose with Material Design 3.
 */
class UserInterfaceSettingFragment : Fragment() {

    private var mDateFormatIndex by mutableIntStateOf(PreferenceManager.DATE_FORMAT_TYPE_2)
    private var mDateFormatSummary by mutableStateOf("")
    private var mDateFormatOptions by mutableStateOf<List<SelectionOption>>(emptyList())
    private var mTimeFormatSummary by mutableStateOf("")
    private var mFirstDayOfWeek by mutableIntStateOf(Calendar.MONDAY)
    private var mFirstDayOfWeekSummary by mutableStateOf("")
    private var mFirstDayOfMonth by mutableIntStateOf(1)
    private var mFirstDayOfMonthSummary by mutableStateOf("")
    private var mGroupType by mutableIntStateOf(PreferenceManager.GROUP_TYPE_MONTHLY)
    private var mGroupTypeSummary by mutableStateOf("")
    private var mCustomDigitsConfig by mutableStateOf(readCustomDigitsConfig())
    private var mDialogState by mutableStateOf<UserInterfaceDialogState>(UserInterfaceDialogState.None)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        refreshPreferenceState()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val fillsWindow = resources.getBoolean(R.bool.secondary_panel_fills_window)
        val weekOptions = buildFirstDayOfWeekOptions()
        val monthOptions = buildFirstDayOfMonthOptions()
        val groupOptions = buildGroupTypeOptions()
        val isDynamicSupported = ThemePreferencesStore.isDynamicColorSupported()

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val themeSettings by ThemePreferencesStore.state.collectAsState()
                val formatSampleMoney = remember {
                    { config: CustomDigitsConfig ->
                        val formatter = MoneyFormatter.getInstance().apply {
                            isCurrencyEnabled = config.currencyEnabled
                            isGroupDigitEnabled = config.groupDigitsEnabled
                            isRoundDecimalsEnabled = config.roundDecimalsEnabled
                            isShowSymbolEnabled = config.showPlusMinusEnabled
                        }
                        formatter.getNotTintedString(
                            CurrencyManager.getDefaultCurrency(),
                            SAMPLE_MONEY_MINOR_UNITS
                        )
                    }
                }

                CashLedgerTheme {
                    val uiState = UserInterfaceSettingsUiState(
                        themeSettings = themeSettings,
                        isDynamicColorSupported = isDynamicSupported,
                        dateFormatIndex = mDateFormatIndex,
                        dateFormatSummary = mDateFormatSummary,
                        dateFormatOptions = mDateFormatOptions,
                        timeFormatSummary = mTimeFormatSummary,
                        firstDayOfWeek = mFirstDayOfWeek,
                        firstDayOfWeekSummary = mFirstDayOfWeekSummary,
                        firstDayOfWeekOptions = weekOptions,
                        firstDayOfMonth = mFirstDayOfMonth,
                        firstDayOfMonthSummary = mFirstDayOfMonthSummary,
                        firstDayOfMonthOptions = monthOptions,
                        groupType = mGroupType,
                        groupTypeSummary = mGroupTypeSummary,
                        groupTypeOptions = groupOptions,
                        customDigitsConfig = mCustomDigitsConfig
                    )
                    UserInterfaceSettingsScreen(
                        uiState = uiState,
                        dialogState = mDialogState,
                        fillsWindow = fillsWindow,
                        formatSampleMoney = formatSampleMoney,
                        onThemeModeSelected = { mode ->
                            context?.let { ThemePreferencesStore.setMode(it, mode) }
                        },
                        onDynamicColorChanged = { enabled ->
                            context?.let { ThemePreferencesStore.setDynamicColorEnabled(it, enabled) }
                        },
                        onPaletteStyleSelected = { paletteStyle ->
                            context?.let { ThemePreferencesStore.setPaletteStyle(it, paletteStyle) }
                        },
                        onOpenDialog = { dialog ->
                            mDialogState = dialog
                        },
                        onDismissDialog = {
                            mDialogState = UserInterfaceDialogState.None
                        },
                        onSaveCustomDigits = { config ->
                            PreferenceManager.setCurrencyEnabled(config.currencyEnabled)
                            PreferenceManager.setGroupDigitsEnabled(config.groupDigitsEnabled)
                            PreferenceManager.setRoundDecimalsEnabled(config.roundDecimalsEnabled)
                            PreferenceManager.setShowPlusMinusSymbolEnabled(config.showPlusMinusEnabled)
                            mCustomDigitsConfig = config
                        },
                        onDateFormatSelected = { index ->
                            PreferenceManager.setCurrentDateFormatIndex(index)
                            refreshDateAndTimeFormat()
                        },
                        onOpenTimeFormatSettings = {
                            openSystemDateSettings()
                        },
                        onFirstDayOfWeekSelected = { day ->
                            PreferenceManager.setCurrentFirstDayOfWeek(day)
                            refreshFirstDayOfWeek()
                        },
                        onFirstDayOfMonthSelected = { day ->
                            selectFirstDayOfMonth(day)
                        },
                        onGroupTypeSelected = { type ->
                            PreferenceManager.setCurrentGroupType(Group.fromType(type))
                            refreshGroupType()
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Re-read date/time formatting in case the user changed 12/24-hour clock in device settings.
        refreshPreferenceState()
    }

    private fun refreshPreferenceState() {
        refreshDateAndTimeFormat()
        refreshFirstDayOfWeek()
        refreshFirstDayOfMonth()
        refreshGroupType()
        mCustomDigitsConfig = readCustomDigitsConfig()
    }

    private fun refreshDateAndTimeFormat() {
        val now = Calendar.getInstance().time
        val index = PreferenceManager.getCurrentDateFormatIndex()
        mDateFormatIndex = index
        mDateFormatSummary = DateFormatter.getFormattedDateTime(now, index)
        mDateFormatOptions = DATE_FORMAT_INDICES.map { formatIndex ->
            SelectionOption(
                value = formatIndex.toString(),
                label = DateFormatter.getFormattedDateTime(now, formatIndex)
            )
        }
        val exampleTime = DateFormatter.getFormattedTime(now)
        mTimeFormatSummary = if (isAdded) {
            getString(R.string.setting_summary_ui_time_format, exampleTime)
        } else {
            exampleTime
        }
    }

    private fun refreshFirstDayOfWeek() {
        val day = PreferenceManager.getFirstDayOfWeek()
        val weekdays = DateFormatSymbols().weekdays
        mFirstDayOfWeek = day
        mFirstDayOfWeekSummary = weekdays.getOrNull(day).orEmpty()
    }

    private fun refreshFirstDayOfMonth() {
        val day = PreferenceManager.getFirstDayOfMonth()
        mFirstDayOfMonth = day
        mFirstDayOfMonthSummary = String.format(Locale.getDefault(), "%d", day)
    }

    private fun refreshGroupType() {
        val group = PreferenceManager.getCurrentGroupType()
        mGroupType = group.type
        mGroupTypeSummary = if (isAdded) {
            getString(groupTypeLabelRes(group))
        } else {
            ""
        }
    }

    private fun buildFirstDayOfWeekOptions(): List<SelectionOption> {
        val weekdays = DateFormatSymbols().weekdays
        return WEEK_DAYS.map { day ->
            SelectionOption(
                value = day.toString(),
                label = weekdays.getOrNull(day).orEmpty()
            )
        }
    }

    internal val currentFirstDayOfMonthSummary: String
        get() = mFirstDayOfMonthSummary

    internal fun selectFirstDayOfMonth(day: Int) {
        PreferenceManager.setCurrentFirstDayOfMonth(day)
        refreshFirstDayOfMonth()
    }

    internal fun buildFirstDayOfMonthOptions(): List<SelectionOption> {
        return (1..MAX_DAY_OF_MONTH).map { day ->
            SelectionOption(
                value = day.toString(),
                label = String.format(Locale.getDefault(), "%d", day)
            )
        }
    }

    private fun buildGroupTypeOptions(): List<SelectionOption> {
        return listOf(
            Group.DAILY,
            Group.WEEKLY,
            Group.MONTHLY,
            Group.YEARLY
        ).map { group ->
            SelectionOption(
                value = group.type.toString(),
                label = getString(groupTypeLabelRes(group))
            )
        }
    }

    private fun groupTypeLabelRes(group: Group): Int {
        return when (group) {
            Group.DAILY -> R.string.setting_item_ui_group_type_daily
            Group.WEEKLY -> R.string.setting_item_ui_group_type_weekly
            Group.MONTHLY -> R.string.setting_item_ui_group_type_monthly
            Group.YEARLY -> R.string.setting_item_ui_group_type_yearly
        }
    }

    private fun openSystemDateSettings() {
        try {
            startActivity(Intent(Settings.ACTION_DATE_SETTINGS))
        } catch (_: ActivityNotFoundException) {
            mDialogState = UserInterfaceDialogState.TimeSettingsUnavailable
        }
    }

    private fun readCustomDigitsConfig(): CustomDigitsConfig {
        return CustomDigitsConfig(
            currencyEnabled = PreferenceManager.isCurrencyEnabled(),
            groupDigitsEnabled = PreferenceManager.isGroupDigitEnabled(),
            roundDecimalsEnabled = PreferenceManager.isRoundDecimalsEnabled(),
            showPlusMinusEnabled = PreferenceManager.isShowPlusMinusSymbolEnabled()
        )
    }

    companion object {
        private const val SAMPLE_MONEY_MINOR_UNITS = 1258972L
        private const val MAX_DAY_OF_MONTH = 28

        private val DATE_FORMAT_INDICES = intArrayOf(
            PreferenceManager.DATE_FORMAT_TYPE_0,
            PreferenceManager.DATE_FORMAT_TYPE_1,
            PreferenceManager.DATE_FORMAT_TYPE_2,
            PreferenceManager.DATE_FORMAT_TYPE_3,
            PreferenceManager.DATE_FORMAT_TYPE_4,
            PreferenceManager.DATE_FORMAT_TYPE_5,
            PreferenceManager.DATE_FORMAT_TYPE_6,
            PreferenceManager.DATE_FORMAT_TYPE_7,
            PreferenceManager.DATE_FORMAT_TYPE_8
        )

        private val WEEK_DAYS = intArrayOf(
            Calendar.SUNDAY,
            Calendar.MONDAY,
            Calendar.TUESDAY,
            Calendar.WEDNESDAY,
            Calendar.THURSDAY,
            Calendar.FRIDAY,
            Calendar.SATURDAY
        )
    }
}
