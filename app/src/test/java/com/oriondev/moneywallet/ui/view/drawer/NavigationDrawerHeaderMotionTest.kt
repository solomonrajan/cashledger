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

package com.oriondev.moneywallet.ui.view.drawer

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MotionScheme
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * Tests for Material Design 3 MotionScheme integration in the navigation drawer.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
class NavigationDrawerHeaderMotionTest {

    @Test
    fun expressiveMotionSchemeProvidesValidAnimationSpecs() {
        val motionScheme = MotionScheme.expressive()
        assertNotNull(motionScheme.fastSpatialSpec<Float>())
        assertNotNull(motionScheme.defaultSpatialSpec<Float>())
        assertNotNull(motionScheme.slowSpatialSpec<Float>())
        assertNotNull(motionScheme.fastEffectsSpec<Float>())
        assertNotNull(motionScheme.defaultEffectsSpec<Float>())
        assertNotNull(motionScheme.slowEffectsSpec<Float>())
    }

    @Test
    fun standardMotionSchemeProvidesValidAnimationSpecs() {
        val motionScheme = MotionScheme.standard()
        assertNotNull(motionScheme.fastSpatialSpec<Float>())
        assertNotNull(motionScheme.defaultSpatialSpec<Float>())
        assertNotNull(motionScheme.slowSpatialSpec<Float>())
        assertNotNull(motionScheme.fastEffectsSpec<Float>())
        assertNotNull(motionScheme.defaultEffectsSpec<Float>())
        assertNotNull(motionScheme.slowEffectsSpec<Float>())
    }
}
