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

package com.oriondev.moneywallet.ui.theme

import android.content.Context
import android.os.Build
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/**
 * Supported in-app theme modes for Cash Ledger.
 */
enum class AppThemeMode(
    val storageKey: String,
    @StringRes val labelRes: Int
) {
    SYSTEM_DEFAULT(
        storageKey = "system_default",
        labelRes = R.string.setting_item_ui_theme_type_system_default
    ),
    LIGHT(
        storageKey = "light",
        labelRes = R.string.setting_item_ui_theme_type_light
    ),
    DARK(
        storageKey = "dark",
        labelRes = R.string.setting_item_ui_theme_type_dark
    );

    fun toThemeEngineMode(): ThemeEngine.Mode {
        return when (this) {
            SYSTEM_DEFAULT -> ThemeEngine.Mode.SYSTEM_DEFAULT
            LIGHT -> ThemeEngine.Mode.LIGHT
            DARK -> ThemeEngine.Mode.DARK
        }
    }

    companion object {
        fun fromStorageKey(key: String?): AppThemeMode {
            return entries.firstOrNull { it.storageKey == key } ?: SYSTEM_DEFAULT
        }

        fun fromThemeEngineMode(mode: ThemeEngine.Mode): AppThemeMode {
            return when (mode) {
                ThemeEngine.Mode.LIGHT -> LIGHT
                ThemeEngine.Mode.DARK,
                ThemeEngine.Mode.DEEP_DARK -> DARK
                ThemeEngine.Mode.SYSTEM_DEFAULT -> SYSTEM_DEFAULT
            }
        }
    }
}

/**
 * Curated seed color palettes used when Dynamic Color is disabled or unavailable (< Android 12).
 */
enum class ThemePalette(
    val storageKey: String,
    val seedColorArgb: Int,
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int
) {
    COOL_BLUE_SLATE(
        storageKey = "cool_blue_slate",
        seedColorArgb = 0xFF336799.toInt(),
        titleRes = R.string.palette_cool_blue_slate_title,
        descriptionRes = R.string.palette_cool_blue_slate_subtitle
    ),
    WARM_AMBER_SAND(
        storageKey = "warm_amber_sand",
        seedColorArgb = AMBER_SEED_COLOR_ARGB,
        titleRes = R.string.palette_warm_amber_sand_title,
        descriptionRes = R.string.palette_warm_amber_sand_subtitle
    ),
    FOREST_SAGE_GREEN(
        storageKey = "forest_sage_green",
        seedColorArgb = 0xFF2E6B4F.toInt(),
        titleRes = R.string.palette_forest_sage_green_title,
        descriptionRes = R.string.palette_forest_sage_green_subtitle
    );

    companion object {
        fun fromStorageKey(key: String?): ThemePalette {
            return entries.firstOrNull { it.storageKey == key } ?: WARM_AMBER_SAND
        }
    }
}

@Immutable
data class ThemeSettingsState(
    val mode: AppThemeMode = AppThemeMode.SYSTEM_DEFAULT,
    val useDynamicColor: Boolean = false,
    val palette: ThemePalette = ThemePalette.WARM_AMBER_SAND
)

/**
 * Persists and broadcasts user theme preferences via Jetpack DataStore Preferences while keeping
 * [ThemeEngine] synchronized so legacy and Compose surfaces update together immediately.
 */
object ThemePreferencesStore {

    private const val DATASTORE_NAME = "cash_ledger_theme_preferences"
    private val KEY_THEME_MODE = stringPreferencesKey("app_theme_mode")
    private val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color_enabled")
    private val KEY_COLOR_PALETTE = stringPreferencesKey("color_palette")

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val dataStoreCache = ConcurrentHashMap<String, DataStore<Preferences>>()

    private val _state = MutableStateFlow(ThemeSettingsState())
    val state: StateFlow<ThemeSettingsState> = _state.asStateFlow()

    @Volatile
    private var appContext: Context? = null

    fun isDynamicColorSupported(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    }

    fun initialize(context: Context, initial: ThemeSettingsState) {
        val application = context.applicationContext ?: context
        appContext = application
        _state.value = initial
        val store = getOrCreateDataStore(application)
        scope.launch {
            val prefs = store.data.first()
            val persisted = if (prefs.asMap().isEmpty()) {
                store.edit { mutable ->
                    mutable[KEY_THEME_MODE] = initial.mode.storageKey
                    mutable[KEY_DYNAMIC_COLOR] = initial.useDynamicColor
                    mutable[KEY_COLOR_PALETTE] = initial.palette.storageKey
                }
                initial
            } else {
                parsePreferences(prefs, fallback = initial)
            }
            if (persisted != _state.value) {
                _state.value = persisted
                withContext(Dispatchers.Main.immediate) {
                    ThemeEngine.applyPersistedSettings(
                        mode = persisted.mode,
                        dynamicColorEnabled = persisted.useDynamicColor,
                        palette = persisted.palette
                    )
                }
            }
        }
    }

    fun setMode(context: Context, mode: AppThemeMode) {
        val current = _state.value
        if (current.mode == mode) {
            return
        }
        val updated = current.copy(mode = mode)
        _state.value = updated
        ThemeEngine.applyPersistedSettings(
            mode = updated.mode,
            dynamicColorEnabled = updated.useDynamicColor,
            palette = updated.palette
        )
        persistAsync(context, updated)
    }

    fun setDynamicColorEnabled(context: Context, enabled: Boolean) {
        val effectiveEnabled = enabled && isDynamicColorSupported()
        val current = _state.value
        if (current.useDynamicColor == effectiveEnabled) {
            return
        }
        val updated = current.copy(useDynamicColor = effectiveEnabled)
        _state.value = updated
        ThemeEngine.applyPersistedSettings(
            mode = updated.mode,
            dynamicColorEnabled = updated.useDynamicColor,
            palette = updated.palette
        )
        persistAsync(context, updated)
    }

    fun setPalette(context: Context, palette: ThemePalette) {
        val current = _state.value
        if (current.palette == palette) {
            return
        }
        val updated = current.copy(palette = palette)
        _state.value = updated
        ThemeEngine.applyPersistedSettings(
            mode = updated.mode,
            dynamicColorEnabled = updated.useDynamicColor,
            palette = updated.palette
        )
        persistAsync(context, updated)
    }

    suspend fun updateSettings(
        context: Context,
        mode: AppThemeMode = _state.value.mode,
        useDynamicColor: Boolean = _state.value.useDynamicColor,
        palette: ThemePalette = _state.value.palette
    ): ThemeSettingsState {
        val updated = ThemeSettingsState(
            mode = mode,
            useDynamicColor = useDynamicColor && isDynamicColorSupported(),
            palette = palette
        )
        _state.value = updated
        withContext(Dispatchers.Main.immediate) {
            ThemeEngine.applyPersistedSettings(
                mode = updated.mode,
                dynamicColorEnabled = updated.useDynamicColor,
                palette = updated.palette
            )
        }
        writeToDataStore(context, updated)
        return updated
    }

    suspend fun readPersistedState(context: Context): ThemeSettingsState {
        val store = getOrCreateDataStore(context.applicationContext ?: context)
        return parsePreferences(store.data.first(), fallback = ThemeSettingsState())
    }

    internal fun syncModeFromThemeEngine(mode: ThemeEngine.Mode) {
        val mapped = AppThemeMode.fromThemeEngineMode(mode)
        val current = _state.value
        if (current.mode != mapped) {
            val updated = current.copy(mode = mapped)
            _state.value = updated
            appContext?.let { persistAsync(it, updated) }
        }
    }

    private fun persistAsync(context: Context, state: ThemeSettingsState) {
        val application = context.applicationContext ?: context
        appContext = application
        scope.launch {
            writeToDataStore(application, state)
        }
    }

    private suspend fun writeToDataStore(context: Context, state: ThemeSettingsState) {
        val store = getOrCreateDataStore(context.applicationContext ?: context)
        store.edit { prefs ->
            prefs[KEY_THEME_MODE] = state.mode.storageKey
            prefs[KEY_DYNAMIC_COLOR] = state.useDynamicColor
            prefs[KEY_COLOR_PALETTE] = state.palette.storageKey
        }
    }

    private fun parsePreferences(
        prefs: Preferences,
        fallback: ThemeSettingsState
    ): ThemeSettingsState {
        return ThemeSettingsState(
            mode = AppThemeMode.fromStorageKey(prefs[KEY_THEME_MODE] ?: fallback.mode.storageKey),
            useDynamicColor = prefs[KEY_DYNAMIC_COLOR] ?: fallback.useDynamicColor,
            palette = ThemePalette.fromStorageKey(prefs[KEY_COLOR_PALETTE] ?: fallback.palette.storageKey)
        )
    }

    private fun getOrCreateDataStore(context: Context): DataStore<Preferences> {
        val file = context.preferencesDataStoreFile(DATASTORE_NAME)
        val key = file.canonicalPath
        return dataStoreCache.getOrPut(key) {
            PreferenceDataStoreFactory.create(
                produceFile = { file }
            )
        }
    }
}
