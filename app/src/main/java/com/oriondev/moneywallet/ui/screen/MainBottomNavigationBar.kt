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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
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

private val ActivityClockIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ActivityClock",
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
        selectedIcon = ActivityClockIcon,
        unselectedIcon = ActivityClockIcon,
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

@Composable
internal fun MainBottomNavigationBar(
    selectedSectionId: Int,
    isDark: Boolean,
    onSelectSection: (Int) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val barColor = if (isDark) colorScheme.surfaceContainerLow else colorScheme.surface

    Surface(
        color = barColor,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("main_bottom_navigation_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.navigationBars.union(WindowInsets.displayCutout)
                        .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                )
        ) {
            HorizontalDivider(
                thickness = 1.dp,
                color = colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MAIN_BOTTOM_TABS.forEach { tab ->
                    val isSelected = selectedSectionId == tab.sectionId
                    val contentColor = if (isSelected) colorScheme.primary else colorScheme.onSurfaceVariant
                    val interactionSource = remember { MutableInteractionSource() }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = false, radius = 36.dp),
                                role = Role.Tab,
                                onClick = { onSelectSection(tab.sectionId) }
                            )
                            .semantics { selected = isSelected }
                            .padding(top = 8.dp, bottom = 4.dp)
                            .testTag(tab.tag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = stringResource(id = tab.labelRes),
                            tint = contentColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(id = tab.labelRes),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(52.dp)
                                .height(3.dp)
                                .background(
                                    color = if (isSelected) colorScheme.primary else Color.Transparent,
                                    shape = CircleShape
                                )
                        )
                    }
                }
            }
        }
    }
}
