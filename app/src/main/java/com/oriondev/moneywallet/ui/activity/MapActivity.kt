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

import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.loader.app.LoaderManager
import androidx.loader.content.CursorLoader
import androidx.loader.content.Loader
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Place
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.screen.components.ExpressiveScaffold
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.view.MapViewWrapper
import java.util.ArrayList

/**
 * Pure Jetpack Compose Material Design 3 Expressive host for the places map.
 */
class MapActivity :
    ThemedActivity(),
    LoaderManager.LoaderCallbacks<Cursor>,
    MapViewWrapper.OnMapLoadedCallback,
    MapViewWrapper.OnInfoWindowClickListener {

    private var mMapView: MapViewWrapper? = null
    private var mPlacesDelivered = false

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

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
        setContent {
            val isDark = mTheme.isDark
            CashLedgerTheme(darkTheme = isDark) {
                ExpressiveScaffold(
                    title = stringResource(id = R.string.title_activity_map),
                    isDark = isDark,
                    onNavigateBack = { finish() }
                ) { innerPadding ->
                    AndroidView(
                        factory = { context ->
                            val view = MapViewWrapper.createMapView(context)
                            val wrapper = MapViewWrapper(view)
                            mMapView = wrapper
                            wrapper.keepCopyrightClearOfSystemBars()
                            wrapper.onCreate(savedInstanceState)
                            wrapper.onStart()
                            wrapper.onResume()
                            wrapper.loadMapAsync(this@MapActivity)
                            view
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = innerPadding.calculateTopPadding())
                    )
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
        mMapView?.onSaveInstanceState(outState)
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mMapView?.onLowMemory()
    }

    override fun onCreateLoader(id: Int, args: Bundle?): Loader<Cursor> {
        val uri: Uri = DataContentProvider.CONTENT_PLACES
        val projection = arrayOf(
            Contract.Place.ID,
            Contract.Place.NAME,
            Contract.Place.ICON,
            Contract.Place.ADDRESS,
            Contract.Place.LATITUDE,
            Contract.Place.LONGITUDE
        )
        val selection = "${Contract.Place.LATITUDE} IS NOT NULL AND ${Contract.Place.LONGITUDE} IS NOT NULL"
        return CursorLoader(this, uri, projection, selection, null, null)
    }

    override fun onLoadFinished(loader: Loader<Cursor>, cursor: Cursor?) {
        if (mPlacesDelivered) {
            return
        }
        mPlacesDelivered = true
        val mapView = mMapView
        if (cursor != null && mapView != null && mapView.isMapReady && cursor.moveToFirst()) {
            val placeList: MutableList<Place> = ArrayList()
            do {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Place.ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Place.NAME))
                val address = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Place.ADDRESS))
                val latitude = cursor.getDouble(cursor.getColumnIndexOrThrow(Contract.Place.LATITUDE))
                val longitude = cursor.getDouble(cursor.getColumnIndexOrThrow(Contract.Place.LONGITUDE))
                placeList.add(Place(id, name, null, address, latitude, longitude))
            } while (cursor.moveToNext())
            mapView.addPlaces(placeList)
        }
    }

    override fun onLoaderReset(loader: Loader<Cursor>) {
        // nothing to release
    }

    override fun onMapReady() {
        mMapView?.setOnInfoClickListener(this)
        LoaderManager.getInstance(this).restartLoader(LOADER_PLACES, null, this)
    }

    override fun onInfoWindowClick(placeId: Long) {
        val intent = Intent(this, TransactionListActivity::class.java).apply {
            putExtra(TransactionListActivity.PLACE_ID, placeId)
        }
        startActivity(intent)
    }

    companion object {
        private const val LOADER_PLACES = 23748
    }
}
