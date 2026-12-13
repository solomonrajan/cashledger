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

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.ui.theme.GoogleSansCodeFontFamily
import com.oriondev.moneywallet.ui.theme.GoogleSansFlexSlantedAccentFontFamily
import com.oriondev.moneywallet.ui.theme.LocalCashLedgerColors
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor

private val VisibilityOnIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "VisibilityOn",
        defaultWidth = 20.dp,
        defaultHeight = 20.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 4.5f)
            curveTo(7f, 4.5f, 2.73f, 7.61f, 1f, 12f)
            curveTo(2.73f, 16.39f, 7f, 19.5f, 12f, 19.5f)
            reflectiveCurveTo(21.27f, 16.39f, 23f, 12f)
            curveTo(21.27f, 7.61f, 17f, 4.5f, 12f, 4.5f)
            close()
            moveTo(12f, 17f)
            curveTo(9.24f, 17f, 7f, 14.76f, 7f, 12f)
            reflectiveCurveTo(9.24f, 7f, 12f, 7f)
            reflectiveCurveTo(17f, 9.24f, 17f, 12f)
            reflectiveCurveTo(14.76f, 17f, 12f, 17f)
            close()
            moveTo(12f, 9f)
            curveTo(10.34f, 9f, 9f, 10.34f, 9f, 12f)
            reflectiveCurveTo(10.34f, 15f, 12f, 15f)
            reflectiveCurveTo(15f, 13.66f, 15f, 12f)
            reflectiveCurveTo(13.66f, 9f, 12f, 9f)
            close()
        }
    }.build()
}

private val VisibilityOffIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "VisibilityOff",
        defaultWidth = 20.dp,
        defaultHeight = 20.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 7f)
            curveTo(14.76f, 7f, 17f, 9.24f, 17f, 12f)
            curveTo(17f, 12.65f, 16.87f, 13.26f, 16.64f, 13.83f)
            lineTo(19.56f, 16.75f)
            curveTo(21.07f, 15.49f, 22.26f, 13.86f, 23f, 12f)
            curveTo(21.27f, 7.61f, 17f, 4.5f, 12f, 4.5f)
            curveTo(10.6f, 4.5f, 9.26f, 4.75f, 8.02f, 5.2f)
            lineTo(10.17f, 7.35f)
            curveTo(10.74f, 7.13f, 11.35f, 7f, 12f, 7f)
            close()
            moveTo(2f, 4.27f)
            lineTo(4.28f, 6.55f)
            lineTo(4.74f, 7.01f)
            curveTo(3.08f, 8.3f, 1.78f, 10.02f, 1f, 12f)
            curveTo(2.73f, 16.39f, 7f, 19.5f, 12f, 19.5f)
            curveTo(13.55f, 19.5f, 15.03f, 19.2f, 16.38f, 18.66f)
            lineTo(16.8f, 19.08f)
            lineTo(19.73f, 22f)
            lineTo(21f, 20.73f)
            lineTo(3.27f, 3f)
            lineTo(2f, 4.27f)
            close()
            moveTo(7.53f, 9.8f)
            lineTo(9.08f, 11.35f)
            curveTo(9.03f, 11.56f, 9f, 11.78f, 9f, 12f)
            curveTo(9f, 13.66f, 10.34f, 15f, 12f, 15f)
            curveTo(12.22f, 15f, 12.44f, 14.97f, 12.65f, 14.92f)
            lineTo(14.2f, 16.47f)
            curveTo(13.53f, 16.8f, 12.79f, 17f, 12f, 17f)
            curveTo(9.24f, 17f, 7f, 14.76f, 7f, 12f)
            curveTo(7f, 11.21f, 7.2f, 10.47f, 7.53f, 9.8f)
            close()
        }
    }.build()
}

private val ArrowDownSmallIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ArrowDownSmall",
        defaultWidth = 14.dp,
        defaultHeight = 14.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(20f, 12f)
            lineToRelative(-1.41f, -1.41f)
            lineTo(13f, 16.17f)
            verticalLineTo(4f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(12.17f)
            lineToRelative(-5.58f, -5.59f)
            lineTo(4f, 12f)
            lineToRelative(8f, 8f)
            lineToRelative(8f, -8f)
            close()
        }
    }.build()
}

private val ArrowUpSmallIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ArrowUpSmall",
        defaultWidth = 14.dp,
        defaultHeight = 14.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(4f, 12f)
            lineToRelative(1.41f, 1.41f)
            lineTo(11f, 7.83f)
            verticalLineTo(20f)
            horizontalLineToRelative(2f)
            verticalLineTo(7.83f)
            lineToRelative(5.58f, 5.59f)
            lineTo(20f, 12f)
            lineToRelative(-8f, -8f)
            lineToRelative(-8f, 8f)
            close()
        }
    }.build()
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun OverviewDashboardScreen(
    uiState: OverviewDashboardUiState,
    appearance: FinancialAppearanceConfig,
    showWalletSelector: Boolean,
    hideAmounts: Boolean,
    onDismissWalletSelector: () -> Unit,
    onSelectWallet: (Long, String?) -> Unit,
    onManageWalletsClick: () -> Unit,
    onPeriodSelected: (DashboardPeriod) -> Unit,
    onToggleHideAmounts: () -> Unit,
    onOpenNetWorthOverview: () -> Unit,
    onOpenRecurrencesClick: () -> Unit,
    onOpenAccountsClick: () -> Unit,
    onOpenDebtsClick: () -> Unit,
    onOpenBudgetsClick: () -> Unit,
    onAddTransactionClick: () -> Unit,
    onAddTransferClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = appearance.isDark
    val semanticColors = LocalCashLedgerColors.current
    val layoutDirection = LocalLayoutDirection.current
    val systemInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout).asPaddingValues()
    val startInset = systemInsets.calculateStartPadding(layoutDirection)
    val endInset = systemInsets.calculateEndPadding(layoutDirection)
    val topInset = systemInsets.calculateTopPadding()

    val incomeColor = appearance.customIncomeColor ?: semanticColors.incomeColor
    val expenseColor = appearance.customExpenseColor ?: semanticColors.expenseColor

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        val contentModifier = if (maxWidth >= 600.dp) {
            Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
        } else {
            Modifier.fillMaxSize()
        }

        Column(
            modifier = contentModifier
                .padding(
                    start = startInset + 16.dp,
                    top = topInset + 6.dp,
                    end = endInset + 16.dp,
                    bottom = 10.dp
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.overview_header_title),
                style = MaterialTheme.typography.headlineMediumEmphasized.copy(
                    letterSpacing = (-0.4).sp
                ),
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 2.dp)
                    .testTag("overview_brand_title")
            )

            if (uiState.isInitialLoading && uiState.netWorthFormatted.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingIndicator(
                        modifier = Modifier.size(48.dp),
                        color = colorScheme.primary
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("overview_dashboard_body"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OverviewHeroCompositeCard(
                        uiState = uiState,
                        isDark = isDark,
                        hideAmounts = hideAmounts,
                        incomeColor = incomeColor,
                        expenseColor = expenseColor,
                        onPeriodSelected = onPeriodSelected,
                        onToggleHideAmounts = onToggleHideAmounts,
                        onNetWorthClick = onOpenNetWorthOverview,
                        modifier = Modifier.weight(1.16f)
                    )

                    OverviewSectionContent(
                        uiState = uiState,
                        isDark = isDark,
                        hideAmounts = hideAmounts,
                        incomeColor = incomeColor,
                        expenseColor = expenseColor,
                        onOpenAccountsClick = onOpenAccountsClick,
                        onOpenDebtsClick = onOpenDebtsClick,
                        onOpenBudgetsClick = onOpenBudgetsClick,
                        modifier = Modifier.weight(1.20f)
                    )

                    OverviewRecurringCard(
                        recurringCount = uiState.recurringCount,
                        isDark = isDark,
                        onClick = onOpenRecurrencesClick
                    )

                    OverviewBottomActionRow(
                        onAddTransactionClick = onAddTransactionClick,
                        onAddTransferClick = onAddTransferClick
                    )
                }
            }
        }
    }

    if (showWalletSelector) {
        HomeWalletSelectorSheet(
            currentWalletId = uiState.currentWalletId,
            walletListState = WalletListState(uiState.wallets),
            totalWalletMoney = uiState.totalWalletMoney,
            appearance = appearance,
            onDismiss = onDismissWalletSelector,
            onSelectWallet = onSelectWallet,
            onManageWalletsClick = onManageWalletsClick
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OverviewHeroCompositeCard(
    uiState: OverviewDashboardUiState,
    isDark: Boolean,
    hideAmounts: Boolean,
    incomeColor: Color,
    expenseColor: Color,
    onPeriodSelected: (DashboardPeriod) -> Unit,
    onToggleHideAmounts: () -> Unit,
    onNetWorthClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme
    val subTileColor = segmentedListItemColor(colorScheme, isDark)
    val maskedText = stringResource(R.string.overview_masked_amount)
    val netWorthDisplay = if (hideAmounts) maskedText else uiState.netWorthFormatted
    val burstShape = MaterialShapes.SoftBurst.toShape()
    val sunnyShape = MaterialShapes.Sunny.toShape()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(colorScheme.primaryContainer)
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val blobPath = Path().apply {
                    moveTo(size.width * 0.42f, 0f)
                    cubicTo(
                        size.width * 0.60f,
                        size.height * 0.36f,
                        size.width * 0.52f,
                        size.height * 0.88f,
                        size.width * 0.88f,
                        size.height
                    )
                    lineTo(size.width, size.height)
                    lineTo(size.width, 0f)
                    close()
                }
                drawPath(
                    path = blobPath,
                    color = colorScheme.primary.copy(alpha = 0.08f)
                )
                drawCircle(
                    color = colorScheme.tertiary.copy(alpha = 0.07f),
                    radius = size.height * 0.42f,
                    center = Offset(size.width * 0.14f, size.height * 0.94f)
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 6.dp)
                    .size(92.dp)
                    .clip(burstShape)
                    .background(colorScheme.primary.copy(alpha = 0.06f))
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onNetWorthClick)
                            .padding(horizontal = 2.dp, vertical = 3.dp)
                            .testTag("overview_net_worth_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.overview_net_worth),
                            style = MaterialTheme.typography.titleSmallEmphasized,
                            color = colorScheme.onPrimaryContainer.copy(alpha = 0.90f)
                        )
                        Icon(
                            painter = painterResource(R.drawable.ic_chevron_right_black_24dp),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PeriodSelectorChip(
                            selectedPeriod = uiState.selectedPeriod,
                            onPeriodSelected = onPeriodSelected
                        )

                        IconButton(
                            onClick = onToggleHideAmounts,
                            shapes = IconButtonDefaults.shapes(),
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("overview_toggle_visibility")
                        ) {
                            Icon(
                                imageVector = if (hideAmounts) VisibilityOnIcon else VisibilityOffIcon,
                                contentDescription = stringResource(
                                    if (hideAmounts) R.string.overview_show_amounts else R.string.overview_hide_amounts
                                ),
                                modifier = Modifier.size(18.dp),
                                tint = colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                AnimatedContent(
                    targetState = netWorthDisplay,
                    transitionSpec = {
                        (fadeIn(motionScheme.defaultEffectsSpec()) +
                            scaleIn(motionScheme.fastSpatialSpec(), initialScale = 0.96f)) togetherWith
                            fadeOut(motionScheme.fastEffectsSpec())
                    },
                    label = "NetWorthDisplayTransition"
                ) { valueText ->
                    Text(
                        text = valueText,
                        style = MaterialTheme.typography.displaySmallEmphasized.copy(
                            fontFamily = GoogleSansCodeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 34.sp,
                            lineHeight = 38.sp,
                            letterSpacing = (-0.6).sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("overview_net_worth_value")
                    )
                }

                val keptPercent = uiState.keptPercent
                val summaryLine = when {
                    hideAmounts -> maskedText
                    uiState.netWorthBreakdownText.isNotEmpty() -> uiState.netWorthBreakdownText
                    else -> uiState.keptSummaryText
                }
                if (keptPercent != null || summaryLine.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (keptPercent != null) {
                            Surface(
                                shape = CircleShape,
                                color = colorScheme.surface.copy(alpha = 0.78f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(sunnyShape)
                                            .background(
                                                (if (keptPercent >= 0) incomeColor else expenseColor)
                                                    .copy(alpha = 0.16f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_saving_24dp),
                                            contentDescription = null,
                                            modifier = Modifier.size(10.dp),
                                            tint = if (keptPercent >= 0) incomeColor else expenseColor
                                        )
                                    }
                                    Text(
                                        text = stringResource(R.string.overview_kept_percent, keptPercent),
                                        style = MaterialTheme.typography.labelMediumEmphasized,
                                        color = if (keptPercent >= 0) incomeColor else expenseColor,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        if (summaryLine.isNotEmpty()) {
                            Text(
                                text = summaryLine,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFlexSlantedAccentFontFamily
                                ),
                                color = colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            HeroFlowSubTile(
                label = stringResource(R.string.overview_flow_in),
                amount = if (hideAmounts) maskedText else uiState.periodIncomeFormatted,
                iconVector = ArrowDownSmallIcon,
                chipBackground = incomeColor.copy(alpha = 0.14f),
                chipTint = incomeColor,
                deltaPercent = uiState.incomeDeltaPercent,
                deltaIsPositiveGood = uiState.incomeDeltaIsUp,
                deltaArrowUp = uiState.incomeDeltaIsUp == true,
                incomeColor = incomeColor,
                expenseColor = expenseColor,
                containerColor = subTileColor,
                modifier = Modifier.weight(1f)
            )

            HeroFlowSubTile(
                label = stringResource(R.string.overview_flow_out),
                amount = if (hideAmounts) maskedText else uiState.periodExpenseFormatted,
                iconVector = ArrowUpSmallIcon,
                chipBackground = expenseColor.copy(alpha = 0.14f),
                chipTint = expenseColor,
                deltaPercent = uiState.expenseDeltaPercent,
                deltaIsPositiveGood = uiState.expenseDeltaIsDecrease,
                deltaArrowUp = uiState.expenseDeltaIsDecrease == false,
                incomeColor = incomeColor,
                expenseColor = expenseColor,
                containerColor = subTileColor,
                modifier = Modifier.weight(1f)
            )

            HeroFlowKeptTile(
                label = stringResource(R.string.overview_flow_kept),
                amount = if (hideAmounts) maskedText else uiState.periodKeptFormatted,
                iconRes = R.drawable.ic_saving_24dp,
                accentColor = if ((uiState.keptPercent ?: 0) >= 0) incomeColor else expenseColor,
                deltaPercent = uiState.keptDeltaPercent,
                deltaIsPositiveGood = uiState.keptDeltaIsUp,
                deltaArrowUp = uiState.keptDeltaIsUp == true,
                incomeColor = incomeColor,
                expenseColor = expenseColor,
                containerColor = subTileColor,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PeriodSelectorChip(
    selectedPeriod: DashboardPeriod,
    onPeriodSelected: (DashboardPeriod) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var expanded by remember { mutableStateOf(false) }

    Box {
        Surface(
            modifier = Modifier.testTag("overview_period_pill"),
            shape = CircleShape,
            color = colorScheme.surface.copy(alpha = 0.62f),
            onClick = { expanded = true }
        ) {
            Row(
                modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(selectedPeriod.labelRes),
                    style = MaterialTheme.typography.labelLargeEmphasized,
                    color = colorScheme.onPrimaryContainer,
                    maxLines = 1
                )
                Icon(
                    painter = painterResource(R.drawable.ic_expand_more_black_24dp),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = colorScheme.onPrimaryContainer
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DashboardPeriod.entries.forEach { period ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(period.labelRes),
                            style = if (period == selectedPeriod) {
                                MaterialTheme.typography.labelLargeEmphasized
                            } else {
                                MaterialTheme.typography.bodyMedium
                            }
                        )
                    },
                    onClick = {
                        expanded = false
                        onPeriodSelected(period)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HeroFlowSubTile(
    label: String,
    amount: String,
    iconVector: ImageVector,
    chipBackground: Color,
    chipTint: Color,
    deltaPercent: Int?,
    deltaIsPositiveGood: Boolean?,
    deltaArrowUp: Boolean,
    incomeColor: Color,
    expenseColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        color = containerColor
    ) {
        HeroFlowTileBody(
            label = label,
            amount = amount,
            badgeContent = {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(chipBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = chipTint
                    )
                }
            },
            deltaPercent = deltaPercent,
            deltaColor = when (deltaIsPositiveGood) {
                true -> incomeColor
                false -> expenseColor
                null -> colorScheme.onSurfaceVariant
            },
            deltaArrowUp = deltaArrowUp,
            valueColor = colorScheme.onSurface
        )
    }
}

@Composable
private fun HeroFlowKeptTile(
    label: String,
    amount: String,
    @DrawableRes iconRes: Int,
    accentColor: Color,
    deltaPercent: Int?,
    deltaIsPositiveGood: Boolean?,
    deltaArrowUp: Boolean,
    incomeColor: Color,
    expenseColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        color = containerColor
    ) {
        HeroFlowTileBody(
            label = label,
            amount = amount,
            badgeContent = {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = accentColor
                    )
                }
            },
            deltaPercent = deltaPercent,
            deltaColor = when (deltaIsPositiveGood) {
                true -> incomeColor
                false -> expenseColor
                null -> colorScheme.onSurfaceVariant
            },
            deltaArrowUp = deltaArrowUp,
            valueColor = accentColor
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HeroFlowTileBody(
    label: String,
    amount: String,
    badgeContent: @Composable () -> Unit,
    deltaPercent: Int?,
    deltaColor: Color,
    deltaArrowUp: Boolean,
    valueColor: Color
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            badgeContent()
            Text(
                text = label,
                style = MaterialTheme.typography.labelMediumEmphasized,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }

        Text(
            text = amount,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = GoogleSansCodeFontFamily,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (deltaPercent != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    imageVector = if (deltaArrowUp) ArrowUpSmallIcon else ArrowDownSmallIcon,
                    contentDescription = null,
                    modifier = Modifier.size(11.dp),
                    tint = deltaColor
                )
                Text(
                    text = "$deltaPercent%",
                    style = MaterialTheme.typography.labelSmallEmphasized,
                    color = deltaColor,
                    maxLines = 1
                )
            }
        } else {
            Text(
                text = "—",
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OverviewSectionContent(
    uiState: OverviewDashboardUiState,
    isDark: Boolean,
    hideAmounts: Boolean,
    incomeColor: Color,
    expenseColor: Color,
    onOpenAccountsClick: () -> Unit,
    onOpenDebtsClick: () -> Unit,
    onOpenBudgetsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val cardColor = segmentedListItemColor(colorScheme, isDark)
    val maskedText = stringResource(R.string.overview_masked_amount)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.overview_section_title),
            style = MaterialTheme.typography.titleMediumEmphasized,
            color = colorScheme.onSurface,
            maxLines = 1
        )

        AccountsOverviewCard(
            uiState = uiState,
            cardColor = cardColor,
            hideAmounts = hideAmounts,
            maskedText = maskedText,
            incomeColor = incomeColor,
            onClick = onOpenAccountsClick,
            modifier = Modifier.weight(1.12f)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.92f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DebtStatusCard(
                uiState = uiState,
                cardColor = cardColor,
                hideAmounts = hideAmounts,
                maskedText = maskedText,
                incomeColor = incomeColor,
                expenseColor = expenseColor,
                onClick = onOpenDebtsClick,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )

            BudgetStatusCard(
                uiState = uiState,
                cardColor = cardColor,
                hideAmounts = hideAmounts,
                maskedText = maskedText,
                onClick = onOpenBudgetsClick,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AccountsOverviewCard(
    uiState: OverviewDashboardUiState,
    cardColor: Color,
    hideAmounts: Boolean,
    maskedText: String,
    incomeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val badgeShape = MaterialShapes.Cookie9Sided.toShape()
    val countText = if (uiState.accountCount > 0) {
        pluralStringResource(R.plurals.overview_accounts_count, uiState.accountCount, uiState.accountCount)
    } else {
        stringResource(R.string.overview_no_accounts)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("overview_accounts_card"),
        shape = MaterialTheme.shapes.large,
        color = cardColor,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(badgeShape)
                            .background(colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_icon_account_balance),
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            tint = colorScheme.onPrimaryContainer
                        )
                    }
                    Text(
                        text = stringResource(R.string.overview_accounts_title),
                        style = MaterialTheme.typography.titleSmallEmphasized,
                        color = colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = countText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = GoogleSansFlexSlantedAccentFontFamily
                    ),
                    color = colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = if (hideAmounts) maskedText else uiState.totalAccountsBalanceFormatted,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = GoogleSansCodeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            val segments = uiState.accountSegments
            if (segments.isNotEmpty()) {
                val leadSegment = segments.first()
                val trailingSegments = segments.drop(1)
                val leadWeight = if (trailingSegments.isEmpty()) 1f else leadSegment.fraction.coerceIn(0.45f, 0.78f)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(leadWeight)
                            .fillMaxHeight()
                            .clip(MaterialTheme.shapes.medium)
                            .background(colorScheme.primary)
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = leadSegment.name,
                                style = MaterialTheme.typography.labelMediumEmphasized,
                                color = colorScheme.onPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (hideAmounts) maskedText else leadSegment.formattedBalance,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = GoogleSansCodeFontFamily,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = colorScheme.onPrimary.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (trailingSegments.isNotEmpty()) {
                        val segmentColors = listOf(
                            incomeColor,
                            colorScheme.tertiary,
                            colorScheme.secondary,
                            colorScheme.surfaceContainerHighest
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f - leadWeight)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(segmentColors[0])
                            )
                            if (trailingSegments.size > 1) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    trailingSegments.drop(1).take(2).forEachIndexed { idx, seg ->
                                        Box(
                                            modifier = Modifier
                                                .weight(seg.fraction.coerceAtLeast(0.15f))
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(segmentColors[(idx + 1) % segmentColors.size])
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DebtStatusCard(
    uiState: OverviewDashboardUiState,
    cardColor: Color,
    hideAmounts: Boolean,
    maskedText: String,
    incomeColor: Color,
    expenseColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val badgeShape = MaterialShapes.Clover4Leaf.toShape()

    Surface(
        modifier = modifier.testTag("overview_debt_card"),
        shape = MaterialTheme.shapes.large,
        color = cardColor,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 13.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(badgeShape)
                        .background(colorScheme.tertiaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_debt_24dp),
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = colorScheme.onTertiaryContainer
                    )
                }
                Text(
                    text = stringResource(R.string.overview_debt_status_title),
                    style = MaterialTheme.typography.titleSmallEmphasized,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                when {
                    uiState.activeDebtCount == 0 -> {
                        Text(
                            text = stringResource(R.string.overview_debt_none),
                            style = MaterialTheme.typography.titleSmallEmphasized,
                            color = colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.overview_debt_settled),
                            style = MaterialTheme.typography.labelMedium,
                            color = incomeColor,
                            maxLines = 1
                        )
                    }
                    uiState.hasDebtToPay -> {
                        Text(
                            text = if (hideAmounts) maskedText else uiState.debtToPayFormatted,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = GoogleSansCodeFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = expenseColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val subtitle = if (uiState.hasDebtToReceive && !hideAmounts) {
                            stringResource(R.string.overview_debt_to_receive, uiState.debtToReceiveFormatted)
                        } else {
                            "${stringResource(R.string.overview_debt_to_pay)} • ${
                                stringResource(R.string.overview_active_count, uiState.activeDebtCount)
                            }"
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    else -> {
                        Text(
                            text = if (hideAmounts) maskedText else uiState.debtToReceiveFormatted,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = GoogleSansCodeFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = incomeColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.overview_active_count, uiState.activeDebtCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BudgetStatusCard(
    uiState: OverviewDashboardUiState,
    cardColor: Color,
    hideAmounts: Boolean,
    maskedText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme
    val badgeShape = MaterialShapes.Sunny.toShape()
    val animatedProgress by animateFloatAsState(
        targetValue = uiState.budgetProgressFraction,
        animationSpec = motionScheme.defaultSpatialSpec(),
        label = "BudgetProgressAnimation"
    )

    Surface(
        modifier = modifier.testTag("overview_budget_card"),
        shape = MaterialTheme.shapes.large,
        color = cardColor,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 13.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(badgeShape)
                        .background(colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_budget_24dp),
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = colorScheme.onSecondaryContainer
                    )
                }
                Text(
                    text = stringResource(R.string.overview_budget_status_title),
                    style = MaterialTheme.typography.titleSmallEmphasized,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (uiState.activeBudgetCount == 0) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = stringResource(R.string.overview_budget_none),
                        style = MaterialTheme.typography.titleSmallEmphasized,
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.overview_active_count, 0),
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (hideAmounts) maskedText else uiState.budgetSpentFormatted,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = GoogleSansCodeFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!hideAmounts) {
                            Text(
                                text = stringResource(R.string.overview_budget_of_limit, uiState.budgetLimitFormatted),
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape),
                        color = colorScheme.primary,
                        trackColor = colorScheme.surfaceContainerHighest,
                        strokeCap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OverviewRecurringCard(
    recurringCount: Int,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val cardColor = segmentedListItemColor(colorScheme, isDark)
    val badgeShape = MaterialShapes.Cookie7Sided.toShape()
    val recurringText = if (recurringCount > 0) {
        pluralStringResource(R.plurals.overview_recurring_count, recurringCount, recurringCount)
    } else {
        stringResource(R.string.overview_no_recurring)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("overview_recurring_card"),
        shape = MaterialTheme.shapes.medium,
        color = cardColor,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(badgeShape)
                        .background(colorScheme.tertiaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_icon_account_balance_wallet),
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = colorScheme.onTertiaryContainer
                    )
                }
                Text(
                    text = recurringText,
                    style = MaterialTheme.typography.titleSmallEmphasized.copy(
                        fontFamily = if (recurringCount == 0) {
                            GoogleSansFlexSlantedAccentFontFamily
                        } else {
                            MaterialTheme.typography.titleSmallEmphasized.fontFamily
                        }
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                painter = painterResource(R.drawable.ic_chevron_right_black_24dp),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OverviewBottomActionRow(
    onAddTransactionClick: () -> Unit,
    onAddTransferClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onAddTransactionClick,
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier
                .weight(1f)
                .height(ButtonDefaults.MediumContainerHeight)
                .testTag("overview_add_transaction"),
            contentPadding = PaddingValues(horizontal = 20.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_add_24dp),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.overview_action_add_transaction),
                style = MaterialTheme.typography.titleSmallEmphasized,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        FilledTonalIconButton(
            onClick = onAddTransferClick,
            shapes = IconButtonDefaults.shapes(),
            modifier = Modifier
                .size(width = 64.dp, height = ButtonDefaults.MediumContainerHeight)
                .testTag("overview_add_transfer")
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_transfer_24dp),
                contentDescription = stringResource(R.string.overview_action_add_transfer),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
