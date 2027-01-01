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

import android.content.ContentUris
import android.content.ContentValues
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Coordinates
import com.oriondev.moneywallet.model.Icon as MoneyWalletIcon
import com.oriondev.moneywallet.model.Place
import com.oriondev.moneywallet.picker.IconPicker
import com.oriondev.moneywallet.picker.MapPlacePicker
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.ui.activity.NewEditItemActivity.Mode
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEditorPickerRow
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEditorScaffold
import com.oriondev.moneywallet.ui.screen.components.ExpressiveEditorTextFieldCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveHeroIconNameCard
import com.oriondev.moneywallet.ui.screen.components.ExpressiveSectionHeader
import com.oriondev.moneywallet.ui.screen.components.ExpressiveShapeBadge
import com.oriondev.moneywallet.ui.screen.components.expressiveSegmentedShape
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.IconLoader
import com.oriondev.moneywallet.view.MapViewWrapper

/**
 * Pure Jetpack Compose Material Design 3 Expressive screen for creating and editing places.
 */
class NewEditPlaceActivity :
    ThemedActivity(),
    IconPicker.Controller,
    MapPlacePicker.Controller {

    private var mMode: Mode = Mode.NEW_ITEM
    private var mItemId: Long = -1L

    private var mIconPicker: IconPicker? = null
    private var mPlacePicker: MapPlacePicker? = null
    private var mMapView: MapViewWrapper? = null

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    private var mName by mutableStateOf("")
    private var mNameError by mutableStateOf<String?>(null)
    private var mIcon by mutableStateOf<MoneyWalletIcon?>(null)
    private var mAddress by mutableStateOf("")
    private var mCoordinates by mutableStateOf<Coordinates?>(null)

    override fun getColorBehindStatusBar(theme: ITheme): Int {
        return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
    }

    override fun onThemeChanged(theme: ITheme) {
        super.onThemeChanged(theme)
        mTheme = theme
        mThemeVersion++
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        readIntentExtras()
        var initialIcon: MoneyWalletIcon? = null
        var initialPlace: Place? = null

        if (savedInstanceState == null && mMode == Mode.EDIT_ITEM) {
            val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_PLACES, mItemId)
            val projection = arrayOf(
                Contract.Place.ID,
                Contract.Place.NAME,
                Contract.Place.ICON,
                Contract.Place.ADDRESS,
                Contract.Place.LATITUDE,
                Contract.Place.LONGITUDE
            )
            contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val id = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Place.ID))
                    val name = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Place.NAME)).orEmpty()
                    initialIcon = IconLoader.parse(cursor.getString(cursor.getColumnIndexOrThrow(Contract.Place.ICON)))
                    val address = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Place.ADDRESS)).orEmpty()
                    val latIndex = cursor.getColumnIndexOrThrow(Contract.Place.LATITUDE)
                    val lonIndex = cursor.getColumnIndexOrThrow(Contract.Place.LONGITUDE)
                    val latitude = if (!cursor.isNull(latIndex)) cursor.getDouble(latIndex) else null
                    val longitude = if (!cursor.isNull(lonIndex)) cursor.getDouble(lonIndex) else null
                    mName = name
                    mAddress = address
                    if (latitude != null && longitude != null) {
                        mCoordinates = Coordinates(latitude, longitude)
                    }
                    initialPlace = Place(id, name, initialIcon, address, latitude, longitude)
                }
            }
        } else if (savedInstanceState != null) {
            mName = savedInstanceState.getString(SS_NAME).orEmpty()
            mAddress = savedInstanceState.getString(SS_ADDRESS).orEmpty()
        }

        mIcon = initialIcon
        val fm = supportFragmentManager
        val iconPicker = IconPicker.createPicker(fm, TAG_ICON_PICKER, initialIcon)
        mIconPicker = iconPicker
        mPlacePicker = MapPlacePicker.createPicker(fm, TAG_PLACE_PICKER, initialPlace)
        iconPicker.updateNameText(mName)

        val titleRes = if (mMode == Mode.NEW_ITEM) {
            R.string.title_activity_new_place
        } else {
            R.string.title_activity_edit_place
        }

        setContent {
            val isDark = mTheme.isDark
            CashLedgerTheme(darkTheme = isDark) {
                val itemSurface = segmentedListItemColor(MaterialTheme.colorScheme, isDark)
                val coords = mCoordinates
                val coordsLabel = coords?.let {
                    String.format(java.util.Locale.getDefault(), "%.5f, %.5f", it.latitude, it.longitude)
                }

                ExpressiveEditorScaffold(
                    title = stringResource(id = titleRes),
                    isDark = isDark,
                    onNavigateBack = { finish() },
                    onSaveClick = ::onSaveChanges
                ) {
                    ExpressiveHeroIconNameCard(
                        icon = mIcon,
                        name = mName,
                        nameError = mNameError,
                        nameLabel = stringResource(id = R.string.hint_name),
                        onIconClick = { mIconPicker?.showPicker() },
                        onNameChange = { value ->
                            mName = value
                            if (mNameError != null && value.isNotBlank()) {
                                mNameError = null
                            }
                            mIconPicker?.updateNameText(value)
                        },
                        isDark = isDark
                    )

                    ExpressiveSectionHeader(title = stringResource(id = R.string.title_fragment_item_place))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ExpressiveEditorTextFieldCard(
                            value = mAddress,
                            onValueChange = { mAddress = it },
                            label = stringResource(id = R.string.hint_address),
                            singleLine = false,
                            minLines = 1,
                            maxLines = 3,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            shape = expressiveSegmentedShape(0, 2),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 0, iconRes = R.drawable.ic_place_24dp)
                            }
                        )
                        ExpressiveEditorPickerRow(
                            title = coordsLabel ?: stringResource(id = R.string.title_activity_map),
                            subtitle = stringResource(id = R.string.title_activity_map),
                            shape = expressiveSegmentedShape(1, 2),
                            containerColor = itemSurface,
                            leadingContent = {
                                ExpressiveShapeBadge(index = 1, iconRes = R.drawable.ic_map_black_24dp)
                            },
                            onClick = { mPlacePicker?.showPicker() },
                            onClearClick = if (coords != null) {
                                {
                                    mPlacePicker?.currentPlace = null
                                    mCoordinates = null
                                }
                            } else {
                                null
                            }
                        )
                    }

                    if (coords != null) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = itemSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                        ) {
                            AndroidView(
                                factory = { context ->
                                    val mapView = MapViewWrapper.createMapView(context)
                                    val wrapper = MapViewWrapper(mapView)
                                    mMapView = wrapper
                                    wrapper.onCreate(null)
                                    wrapper.onStart()
                                    wrapper.onResume()
                                    wrapper.loadMapAsync(object : MapViewWrapper.OnMapLoadedCallback {
                                        override fun onMapReady() {
                                            wrapper.disableMapInteractions()
                                            wrapper.addCoordinates(coords)
                                        }
                                    })
                                    mapView
                                },
                                update = {
                                    val wrapper = mMapView
                                    if (wrapper != null && wrapper.isMapReady) {
                                        wrapper.clear()
                                        wrapper.addCoordinates(coords)
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        mMapView?.onStart()
    }

    override fun onResume() {
        super.onResume()
        mMapView?.onResume()
    }

    override fun onPause() {
        super.onPause()
        mMapView?.onPause()
    }

    override fun onStop() {
        super.onStop()
        mMapView?.onStop()
    }

    override fun onDestroy() {
        super.onDestroy()
        mMapView?.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(SS_NAME, mName)
        outState.putString(SS_ADDRESS, mAddress)
        mMapView?.onSaveInstanceState(outState)
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mMapView?.onLowMemory()
    }

    private fun readIntentExtras() {
        val callerIntent = intent ?: return
        val modeExtra = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            callerIntent.getSerializableExtra(NewEditItemActivity.MODE, Mode::class.java)
        } else {
            @Suppress("DEPRECATION")
            callerIntent.getSerializableExtra(NewEditItemActivity.MODE) as? Mode
        }
        if (modeExtra == Mode.EDIT_ITEM) {
            mMode = Mode.EDIT_ITEM
            mItemId = callerIntent.getLongExtra(NewEditItemActivity.ID, 0L)
            if (mItemId <= 0L) {
                throw RuntimeException("Trying to edit an item with an invalid id")
            }
        } else {
            mMode = Mode.NEW_ITEM
            mItemId = -1L
        }
    }

    private fun onSaveChanges() {
        if (mName.isBlank()) {
            mNameError = getString(R.string.error_input_name_not_valid)
            return
        }
        mNameError = null
        val contentValues = ContentValues().apply {
            put(Contract.Place.NAME, mName.trim())
            put(Contract.Place.ICON, mIconPicker?.currentIcon?.toString().orEmpty())
            put(Contract.Place.ADDRESS, mAddress)
            val currentPlace = mPlacePicker?.currentPlace
            val coordinates = if (mPlacePicker?.isSelected == true && currentPlace?.hasCoordinates() == true) {
                currentPlace.coordinates
            } else {
                mCoordinates
            }
            if (coordinates != null) {
                put(Contract.Place.LATITUDE, coordinates.latitude)
                put(Contract.Place.LONGITUDE, coordinates.longitude)
            } else {
                putNull(Contract.Place.LATITUDE)
                putNull(Contract.Place.LONGITUDE)
            }
        }
        when (mMode) {
            Mode.NEW_ITEM -> {
                contentResolver.insert(DataContentProvider.CONTENT_PLACES, contentValues)
            }
            Mode.EDIT_ITEM -> {
                val uri = ContentUris.withAppendedId(DataContentProvider.CONTENT_PLACES, mItemId)
                contentResolver.update(uri, contentValues, null, null)
            }
        }
        setResult(RESULT_OK)
        finish()
    }

    override fun onIconChanged(tag: String?, icon: MoneyWalletIcon?) {
        mIcon = icon
    }

    override fun onMapPlaceChanged(tag: String?, place: Place?) {
        if (place?.name != null) {
            mName = place.name.orEmpty()
            mAddress = place.address.orEmpty()
            mIconPicker?.updateNameText(mName)
        }
        mCoordinates = if (place != null && place.hasCoordinates()) place.coordinates else null
    }

    companion object {
        private const val TAG_ICON_PICKER = "NewEditPlaceActivity::Tag::IconPicker"
        private const val TAG_PLACE_PICKER = "NewEditPlaceActivity::Tag::PlacePicker"
        private const val SS_NAME = "NewEditPlaceActivity::State::Name"
        private const val SS_ADDRESS = "NewEditPlaceActivity::State::Address"
    }
}
