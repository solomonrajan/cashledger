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

package com.oriondev.moneywallet.ui.screen

import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.ui.activity.MainActivity

private val HomeFilledIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "HomeFilled",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(10f, 20f)
            verticalLineToRelative(-6f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(5f)
            verticalLineToRelative(-8f)
            horizontalLineToRelative(3f)
            lineTo(12f, 3f)
            lineTo(2f, 12f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(8f)
            close()
        }
    }.build()
}

private val HomeOutlinedIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "HomeOutlined",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 5.69f)
            lineToRelative(5f, 4.5f)
            verticalLineTo(18f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-6f)
            horizontalLineTo(9f)
            verticalLineToRelative(6f)
            horizontalLineTo(7f)
            verticalLineToRelative(-7.81f)
            lineToRelative(5f, -4.5f)
            moveTo(12f, 3f)
            lineTo(2f, 12f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(8f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(-6f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(-8f)
            horizontalLineToRelative(3f)
            lineTo(12f, 3f)
            close()
        }
    }.build()
}

private val ActivityClockFilledIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ActivityClockFilled",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = SolidColor(Color.Black),
            pathFillType = PathFillType.EvenOdd
        ) {
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveTo(11.25f, 7f)
            horizontalLineTo(12.75f)
            verticalLineToRelative(5.25f)
            lineToRelative(4.25f, 2.52f)
            lineToRelative(-0.75f, 1.23f)
            lineToRelative(-5f, -3f)
            close()
        }
    }.build()
}

private val ActivityClockOutlinedIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ActivityClockOutlined",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(11.99f, 2f)
            curveTo(6.47f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.47f, 10f, 9.99f, 10f)
            curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
            reflectiveCurveTo(17.52f, 2f, 11.99f, 2f)
            close()
            moveTo(12f, 20f)
            curveToRelative(-4.42f, 0f, -8f, -3.58f, -8f, -8f)
            reflectiveCurveToRelative(3.58f, -8f, 8f, -8f)
            reflectiveCurveToRelative(8f, 3.58f, 8f, 8f)
            reflectiveCurveToRelative(-3.58f, 8f, -8f, 8f)
            close()
            moveTo(12.5f, 7f)
            horizontalLineTo(11f)
            verticalLineToRelative(6f)
            lineToRelative(5.25f, 3.15f)
            lineToRelative(0.75f, -1.23f)
            lineToRelative(-4.5f, -2.67f)
            close()
        }
    }.build()
}

private val BookmarkFilledIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "BookmarkFilled",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(17f, 3f)
            horizontalLineTo(7f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(16f)
            lineToRelative(7f, -3f)
            lineToRelative(7f, 3f)
            verticalLineTo(5f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
        }
    }.build()
}

private val BookmarkOutlinedIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "BookmarkOutlined",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(17f, 3f)
            horizontalLineTo(7f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(16f)
            lineToRelative(7f, -3f)
            lineToRelative(7f, 3f)
            verticalLineTo(5f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(17f, 18f)
            lineToRelative(-5f, -2.18f)
            lineTo(7f, 18f)
            verticalLineTo(5f)
            horizontalLineToRelative(10f)
            verticalLineToRelative(13f)
            close()
        }
    }.build()
}

private val InsightsSparkleIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "InsightsSparkle",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 2f)
            lineTo(14.35f, 9.65f)
            lineTo(22f, 12f)
            lineTo(14.35f, 14.35f)
            lineTo(12f, 22f)
            lineTo(9.65f, 14.35f)
            lineTo(2f, 12f)
            lineTo(9.65f, 9.65f)
            close()
        }
    }.build()
}

private val InsightsSparkleOutlinedIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "InsightsSparkleOutlined",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 2f)
            lineTo(14.35f, 9.65f)
            lineTo(22f, 12f)
            lineTo(14.35f, 14.35f)
            lineTo(12f, 22f)
            lineTo(9.65f, 14.35f)
            lineTo(2f, 12f)
            lineTo(9.65f, 9.65f)
            close()
            moveTo(12f, 6.8f)
            lineTo(10.8f, 10.8f)
            lineTo(6.8f, 12f)
            lineTo(10.8f, 13.2f)
            lineTo(12f, 17.2f)
            lineTo(13.2f, 13.2f)
            lineTo(17.2f, 12f)
            lineTo(13.2f, 10.8f)
            close()
        }
    }.build()
}

private data class BottomNavTab(
    val sectionId: Int,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val MAIN_BOTTOM_TABS = listOf(
    BottomNavTab(
        sectionId = MainActivity.ID_SECTION_DASHBOARD,
        labelRes = R.string.nav_overview,
        selectedIcon = HomeFilledIcon,
        unselectedIcon = HomeOutlinedIcon,
        tag = "bottom_nav_overview"
    ),
    BottomNavTab(
        sectionId = MainActivity.ID_SECTION_TRANSACTIONS,
        labelRes = R.string.nav_activity,
        selectedIcon = ActivityClockFilledIcon,
        unselectedIcon = ActivityClockOutlinedIcon,
        tag = "bottom_nav_activity"
    ),
    BottomNavTab(
        sectionId = MainActivity.ID_SECTION_BUDGETS,
        labelRes = R.string.nav_budgets,
        selectedIcon = BookmarkFilledIcon,
        unselectedIcon = BookmarkOutlinedIcon,
        tag = "bottom_nav_budgets"
    ),
    BottomNavTab(
        sectionId = MainActivity.ID_SECTION_INSIGHTS,
        labelRes = R.string.nav_insights,
        selectedIcon = InsightsSparkleIcon,
        unselectedIcon = InsightsSparkleOutlinedIcon,
        tag = "bottom_nav_insights"
    )
)

/**
 * Persistent top-level destination switcher implementing Material Design 3 Navigation Bar
 * specifications (80dp container height, `surfaceContainer` fill, `secondaryContainer`
 * stadium pill active indicator, and filled/outlined icon state transitions).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MainBottomNavigationBar(
    selectedSectionId: Int,
    onSelectSection: (Int) -> Unit
) {
    val motionScheme = MaterialTheme.motionScheme
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
        selectedTextColor = MaterialTheme.colorScheme.onSurface,
        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    NavigationBar(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("main_bottom_navigation_bar"),
        containerColor = NavigationBarDefaults.containerColor,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        windowInsets = WindowInsets.navigationBars.union(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
    ) {
        MAIN_BOTTOM_TABS.forEach { tab ->
            val isSelected = selectedSectionId == tab.sectionId
            val labelText = stringResource(id = tab.labelRes)
            val iconScale by animateFloatAsState(
                targetValue = if (isSelected) 1.08f else 1f,
                animationSpec = motionScheme.fastSpatialSpec(),
                label = "BottomNavIconScale"
            )

            NavigationBarItem(
                selected = isSelected,
                onClick = { onSelectSection(tab.sectionId) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = labelText,
                        modifier = Modifier
                            .size(24.dp)
                            .scale(iconScale)
                    )
                },
                label = {
                    Text(
                        text = labelText,
                        style = if (isSelected) {
                            MaterialTheme.typography.labelMediumEmphasized
                        } else {
                            MaterialTheme.typography.labelMedium
                        },
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                alwaysShowLabel = true,
                colors = itemColors,
                modifier = Modifier.testTag(tab.tag)
            )
        }
    }
}
