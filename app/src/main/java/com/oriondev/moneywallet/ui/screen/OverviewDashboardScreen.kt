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

import android.animation.ValueAnimator
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.material3.toPath
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.Morph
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

private fun isAmbientAnimationEnabled(): Boolean {
    if (Build.FINGERPRINT.equals("robolectric", ignoreCase = true)) {
        return false
    }
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        ValueAnimator.areAnimatorsEnabled()
    } else {
        true
    }
}

private data class HeroAmbientShapeState(
    val primaryMorphProgress: Float,
    val secondaryMorphProgress: Float,
    val primaryRotation: Float,
    val secondaryRotation: Float,
    val silverShimmerProgress: Float
)

@Composable
private fun rememberHeroAmbientShapes(enabled: Boolean): HeroAmbientShapeState {
    if (!enabled) {
        return remember {
            HeroAmbientShapeState(
                primaryMorphProgress = 0.5f,
                secondaryMorphProgress = 0.5f,
                primaryRotation = 18f,
                secondaryRotation = -14f,
                silverShimmerProgress = 0.45f
            )
        }
    }
    val ambientTransition = rememberInfiniteTransition(label = "HeroShapesAmbient")
    val primaryMorphAnim by ambientTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PrimaryMorphProgress"
    )
    val secondaryMorphAnim by ambientTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "SecondaryMorphProgress"
    )
    val primaryRotAnim by ambientTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "PrimaryRotation"
    )
    val secondaryRotAnim by ambientTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 34000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SecondaryRotation"
    )
    val silverShimmerAnim by ambientTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "SilverStripeShimmer"
    )
    return HeroAmbientShapeState(
        primaryMorphProgress = primaryMorphAnim,
        secondaryMorphProgress = secondaryMorphAnim,
        primaryRotation = primaryRotAnim,
        secondaryRotation = secondaryRotAnim,
        silverShimmerProgress = silverShimmerAnim
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Modifier.expressivePressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.97f
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "ExpressivePressScale"
    )
    return this.scale(scale)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun DrawScope.drawMorphPolygon(
    morph: Morph,
    progress: Float,
    center: Offset,
    targetSize: Float,
    rotationDeg: Float,
    color: Color
) {
    val path = morph.toPath(progress = progress)
    val bounds = path.getBounds()
    val maxDim = maxOf(bounds.width, bounds.height, 0.001f)
    val scaleFactor = targetSize / maxDim
    withTransform({
        translate(left = center.x, top = center.y)
        rotate(degrees = rotationDeg, pivot = Offset.Zero)
        scale(scaleX = scaleFactor, scaleY = scaleFactor, pivot = Offset.Zero)
        translate(left = -bounds.center.x, top = -bounds.center.y)
    }) {
        drawPath(path = path, color = color)
    }
}

private fun DrawScope.drawWorldCurrencyPattern(
    layouts: List<Pair<Boolean, TextLayoutResult>>,
    primaryTint: Color,
    symbolTint: Color,
    driftOffsetPx: Float
) {
    if (layouts.isEmpty() || size.width <= 0f || size.height <= 0f) {
        return
    }
    val rows = 7
    val cols = 16
    val cellW = size.width / cols
    val cellH = size.height / rows
    withTransform({
        rotate(degrees = -8f, pivot = Offset(size.width * 0.5f, size.height * 0.5f))
        translate(left = driftOffsetPx, top = 0f)
    }) {
        var idx = 0
        for (row in 0 until rows) {
            val rowStagger = if (row % 2 == 1) cellW * 0.45f else 0f
            for (col in 0 until cols) {
                val (isPrimary, layout) = layouts[idx % layouts.size]
                idx++
                val cx = col * cellW + cellW * 0.5f + rowStagger - cellW * 0.25f
                val cy = row * cellH + cellH * 0.5f
                val topLeft = Offset(
                    x = cx - layout.size.width * 0.5f,
                    y = cy - layout.size.height * 0.5f
                )
                drawText(
                    textLayoutResult = layout,
                    color = if (isPrimary) primaryTint else symbolTint,
                    topLeft = topLeft
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun DrawScope.drawPrimaryCurrencyMedallion(
    morph: Morph,
    progress: Float,
    center: Offset,
    targetSize: Float,
    rotationDeg: Float,
    shapeColor: Color,
    glyphLayout: TextLayoutResult,
    glyphColor: Color,
    glyphTiltDeg: Float
) {
    drawMorphPolygon(
        morph = morph,
        progress = progress,
        center = center,
        targetSize = targetSize,
        rotationDeg = rotationDeg,
        color = shapeColor
    )
    withTransform({
        rotate(degrees = glyphTiltDeg, pivot = center)
    }) {
        drawText(
            textLayoutResult = glyphLayout,
            color = glyphColor,
            topLeft = Offset(
                x = center.x - glyphLayout.size.width * 0.5f,
                y = center.y - glyphLayout.size.height * 0.5f
            )
        )
    }
}

private fun DrawScope.drawCurrencyNoteSilverStripe(
    centerX: Float,
    shimmerProgress: Float,
    etchedGlyph: TextLayoutResult
) {
    if (size.width <= 0f || size.height <= 0f) {
        return
    }
    val stripeWidth = 10.dp.toPx()
    val left = (centerX - stripeWidth * 0.5f).coerceIn(0f, (size.width - stripeWidth).coerceAtLeast(0f))
    val shimmerBandY = size.height * (-0.15f + 1.30f * shimmerProgress)

    val ribbonBrush = Brush.horizontalGradient(
        colors = listOf(
            Color(0x5876808B),
            Color(0xA6DFE6EE),
            Color(0xD4FFFFFF),
            Color(0xA6C6CFD9),
            Color(0x586A747E)
        ),
        startX = left,
        endX = left + stripeWidth
    )
    drawRect(
        brush = ribbonBrush,
        topLeft = Offset(left, 0f),
        size = Size(stripeWidth, size.height)
    )

    val windowHeight = 14.dp.toPx()
    val windowGap = 6.dp.toPx()
    val step = windowHeight + windowGap
    val cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())
    val insetX = 1.dp.toPx()
    val windowWidth = (stripeWidth - insetX * 2f).coerceAtLeast(2f)

    var y = 4.dp.toPx()
    var windowIndex = 0
    while (y < size.height) {
        val clippedHeight = (size.height - y).coerceAtMost(windowHeight)
        if (clippedHeight >= 5.dp.toPx()) {
            val windowTop = Offset(left + insetX, y)
            val windowSize = Size(windowWidth, clippedHeight)
            val distFromShimmer = kotlin.math.abs((y + clippedHeight * 0.5f) - shimmerBandY)
            val shimmerBoost = (1f - (distFromShimmer / (size.height * 0.28f))).coerceIn(0f, 1f)

            val windowMetallicBrush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xCC8A949E),
                    Color(0xEAE6ECF2),
                    Color(0xFFFFFFFF),
                    Color(0xDDA9D6D0),
                    Color(0xEEEDF2F7),
                    Color(0xCC7B8590)
                ),
                startX = windowTop.x,
                endX = windowTop.x + windowWidth
            )
            drawRoundRect(
                brush = windowMetallicBrush,
                topLeft = windowTop,
                size = windowSize,
                cornerRadius = cornerRadius
            )

            if (shimmerBoost > 0.01f) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.55f * shimmerBoost),
                    topLeft = windowTop,
                    size = windowSize,
                    cornerRadius = cornerRadius
                )
            }

            if (windowIndex % 2 == 0 && clippedHeight >= windowHeight * 0.7f) {
                val glyphCenter = Offset(
                    x = windowTop.x + windowWidth * 0.5f,
                    y = windowTop.y + clippedHeight * 0.5f
                )
                withTransform({
                    rotate(degrees = -90f, pivot = glyphCenter)
                }) {
                    drawText(
                        textLayoutResult = etchedGlyph,
                        color = Color(0x99353F4B),
                        topLeft = Offset(
                            x = glyphCenter.x - etchedGlyph.size.width * 0.5f,
                            y = glyphCenter.y - etchedGlyph.size.height * 0.5f
                        )
                    )
                }
            }
        }
        y += step
        windowIndex++
    }

    drawLine(
        color = Color(0x88FFFFFF),
        start = Offset(left + 0.5f, 0f),
        end = Offset(left + 0.5f, size.height),
        strokeWidth = 0.8f
    )
    drawLine(
        color = Color(0x5556606B),
        start = Offset(left + stripeWidth - 0.5f, 0f),
        end = Offset(left + stripeWidth - 0.5f, size.height),
        strokeWidth = 0.8f
    )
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
                var sectionsVisible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    sectionsVisible = true
                }
                val motionScheme = MaterialTheme.motionScheme

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("overview_dashboard_body"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnimatedVisibility(
                        visible = sectionsVisible,
                        enter = fadeIn(motionScheme.defaultEffectsSpec()) +
                            slideInVertically(motionScheme.defaultSpatialSpec()) { -it / 8 },
                        modifier = Modifier.weight(1.16f)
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
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    AnimatedVisibility(
                        visible = sectionsVisible,
                        enter = fadeIn(motionScheme.slowEffectsSpec()) +
                            slideInVertically(motionScheme.slowSpatialSpec()) { it / 6 },
                        modifier = Modifier.weight(1.20f)
                    ) {
                        OverviewSectionContent(
                            uiState = uiState,
                            isDark = isDark,
                            hideAmounts = hideAmounts,
                            onOpenAccountsClick = onOpenAccountsClick,
                            onOpenDebtsClick = onOpenDebtsClick,
                            onOpenBudgetsClick = onOpenBudgetsClick,
                            incomeColor = incomeColor,
                            expenseColor = expenseColor,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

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
    val sunnyShape = MaterialShapes.Sunny.toShape()
    val heroTopShape = RoundedCornerShape(
        topStart = 32.dp,
        topEnd = 32.dp,
        bottomStart = 12.dp,
        bottomEnd = 12.dp
    )
    val flowStartShape = RoundedCornerShape(
        topStart = 8.dp,
        topEnd = 8.dp,
        bottomStart = 24.dp,
        bottomEnd = 8.dp
    )
    val flowMiddleShape = RoundedCornerShape(8.dp)
    val flowEndShape = RoundedCornerShape(
        topStart = 8.dp,
        topEnd = 8.dp,
        bottomStart = 8.dp,
        bottomEnd = 24.dp
    )

    val primaryMorph = remember { Morph(MaterialShapes.SoftBurst, MaterialShapes.Cookie9Sided) }
    val secondaryMorph = remember { Morph(MaterialShapes.Clover4Leaf, MaterialShapes.Sunny) }
    val accentMorph = remember { Morph(MaterialShapes.Flower, MaterialShapes.Puffy) }
    val runAmbientAnimation = remember { isAmbientAnimationEnabled() }
    val ambientShapes = rememberHeroAmbientShapes(enabled = runAmbientAnimation)

    val primaryCurrencySymbol = uiState.primaryCurrencySymbol.ifBlank { "₹" }
    val allCurrencySymbols = remember(uiState.allCurrencySymbols, primaryCurrencySymbol) {
        if (uiState.allCurrencySymbols.isEmpty()) {
            listOf(
                primaryCurrencySymbol, "$", "€", "£", "¥", "₩", "₽", "₺", "฿", "₫",
                "₦", "₱", "₴", "₪", "₡", "₵", "₸", "৳", "CHF", "kr"
            ).distinct()
        } else {
            uiState.allCurrencySymbols
        }
    }
    val textMeasurer = rememberTextMeasurer()
    val heroGlyphLarge = remember(primaryCurrencySymbol, textMeasurer) {
        textMeasurer.measure(
            text = primaryCurrencySymbol,
            style = TextStyle(
                fontWeight = FontWeight.Bold,
                fontSize = 54.sp
            )
        )
    }
    val heroGlyphMedium = remember(primaryCurrencySymbol, textMeasurer) {
        textMeasurer.measure(
            text = primaryCurrencySymbol,
            style = TextStyle(
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp
            )
        )
    }
    val stripeEtchedGlyph = remember(primaryCurrencySymbol, textMeasurer) {
        textMeasurer.measure(
            text = primaryCurrencySymbol,
            style = TextStyle(
                fontWeight = FontWeight.Bold,
                fontSize = 7.sp
            )
        )
    }
    val worldCurrencyLayouts = remember(allCurrencySymbols, primaryCurrencySymbol, textMeasurer) {
        allCurrencySymbols.map { symbol ->
            val isPrimary = symbol == primaryCurrencySymbol
            isPrimary to textMeasurer.measure(
                text = symbol,
                style = TextStyle(
                    fontWeight = if (isPrimary) FontWeight.Bold else FontWeight.Medium,
                    fontSize = if (isPrimary) 10.5.sp else 8.5.sp
                )
            )
        }
    }

    val heroBrush = remember(colorScheme) {
        Brush.linearGradient(
            colors = listOf(
                colorScheme.primaryContainer,
                colorScheme.secondaryContainer.copy(alpha = 0.65f),
                colorScheme.tertiaryContainer.copy(alpha = 0.52f)
            ),
            start = Offset.Zero,
            end = Offset(900f, 620f)
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(heroTopShape)
                .background(colorScheme.primaryContainer)
                .background(heroBrush)
        ) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .testTag("overview_hero_currency_canvas")
            ) {
                drawWorldCurrencyPattern(
                    layouts = worldCurrencyLayouts,
                    primaryTint = colorScheme.primary.copy(alpha = 0.16f),
                    symbolTint = colorScheme.onPrimaryContainer.copy(alpha = 0.085f),
                    driftOffsetPx = (ambientShapes.silverShimmerProgress - 0.5f) * 8.dp.toPx()
                )
                drawPrimaryCurrencyMedallion(
                    morph = primaryMorph,
                    progress = ambientShapes.primaryMorphProgress,
                    center = Offset(size.width * 0.88f, size.height * 0.25f),
                    targetSize = size.height * 1.04f,
                    rotationDeg = ambientShapes.primaryRotation,
                    shapeColor = colorScheme.primary.copy(alpha = 0.14f),
                    glyphLayout = heroGlyphLarge,
                    glyphColor = colorScheme.primary.copy(alpha = 0.28f),
                    glyphTiltDeg = -10f
                )
                drawPrimaryCurrencyMedallion(
                    morph = secondaryMorph,
                    progress = ambientShapes.secondaryMorphProgress,
                    center = Offset(size.width * 0.10f, size.height * 0.87f),
                    targetSize = size.height * 0.82f,
                    rotationDeg = ambientShapes.secondaryRotation,
                    shapeColor = colorScheme.tertiary.copy(alpha = 0.14f),
                    glyphLayout = heroGlyphMedium,
                    glyphColor = colorScheme.tertiary.copy(alpha = 0.26f),
                    glyphTiltDeg = 12f
                )
                drawMorphPolygon(
                    morph = accentMorph,
                    progress = ambientShapes.primaryMorphProgress,
                    center = Offset(size.width * 0.56f, size.height * 0.96f),
                    targetSize = size.height * 0.50f,
                    rotationDeg = -ambientShapes.primaryRotation * 0.6f,
                    color = colorScheme.secondary.copy(alpha = 0.10f)
                )
                drawCurrencyNoteSilverStripe(
                    centerX = size.width * 0.725f,
                    shimmerProgress = ambientShapes.silverShimmerProgress,
                    etchedGlyph = stripeEtchedGlyph
                )
            }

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
                    Surface(
                        modifier = Modifier.testTag("overview_net_worth_button"),
                        shape = CircleShape,
                        color = colorScheme.surface.copy(alpha = 0.66f),
                        onClick = onNetWorthClick
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.overview_net_worth),
                                style = MaterialTheme.typography.labelLargeEmphasized,
                                color = colorScheme.onSurface
                            )
                            Icon(
                                painter = painterResource(R.drawable.ic_chevron_right_black_24dp),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = colorScheme.onSurface.copy(alpha = 0.80f)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PeriodSelectorChip(
                            selectedPeriod = uiState.selectedPeriod,
                            onPeriodSelected = onPeriodSelected
                        )

                        Surface(
                            shape = CircleShape,
                            color = colorScheme.surface.copy(alpha = 0.66f)
                        ) {
                            IconButton(
                                onClick = onToggleHideAmounts,
                                shapes = IconButtonDefaults.shapes(),
                                modifier = Modifier
                                    .size(30.dp)
                                    .testTag("overview_toggle_visibility")
                            ) {
                                Icon(
                                    imageVector = if (hideAmounts) VisibilityOnIcon else VisibilityOffIcon,
                                    contentDescription = stringResource(
                                        if (hideAmounts) R.string.overview_show_amounts else R.string.overview_hide_amounts
                                    ),
                                    modifier = Modifier.size(16.dp),
                                    tint = colorScheme.onSurface.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }

                AnimatedContent(
                    targetState = netWorthDisplay,
                    transitionSpec = {
                        (fadeIn(motionScheme.defaultEffectsSpec()) +
                            slideInVertically(motionScheme.fastSpatialSpec()) { it / 4 } +
                            scaleIn(motionScheme.fastSpatialSpec(), initialScale = 0.90f)) togetherWith
                            (fadeOut(motionScheme.fastEffectsSpec()) +
                                scaleOut(motionScheme.fastEffectsSpec(), targetScale = 0.95f))
                    },
                    label = "NetWorthDisplayTransition"
                ) { valueText ->
                    val netWorthFontSize = when {
                        valueText.length >= 16 -> 32.sp
                        valueText.length >= 13 -> 36.sp
                        else -> 41.sp
                    }
                    Text(
                        text = valueText,
                        style = MaterialTheme.typography.displayMediumEmphasized.copy(
                            fontFamily = GoogleSansCodeFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = netWorthFontSize,
                            lineHeight = 45.sp,
                            letterSpacing = (-1.1).sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        softWrap = false,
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
                                color = colorScheme.surface.copy(alpha = 0.84f)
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
                                color = colorScheme.onPrimaryContainer.copy(alpha = 0.82f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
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
                shape = flowStartShape,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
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
                shape = flowMiddleShape,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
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
                shape = flowEndShape,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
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
            color = colorScheme.surface.copy(alpha = 0.66f),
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
                    color = colorScheme.onSurface,
                    maxLines = 1
                )
                Icon(
                    painter = painterResource(R.drawable.ic_expand_more_black_24dp),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = colorScheme.onSurface.copy(alpha = 0.80f)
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
    shape: RoundedCornerShape,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = shape,
        color = containerColor
    ) {
        HeroFlowTileBody(
            label = label,
            amount = amount,
            badgeContent = {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
    shape: RoundedCornerShape,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val sunnyBadgeShape = MaterialShapes.Sunny.toShape()
    Surface(
        modifier = modifier,
        shape = shape,
        color = containerColor
    ) {
        HeroFlowTileBody(
            label = label,
            amount = amount,
            badgeContent = {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(sunnyBadgeShape)
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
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
    val motionScheme = MaterialTheme.motionScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
        ) {
            badgeContent()
            Text(
                text = label,
                style = MaterialTheme.typography.labelMediumEmphasized,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }

        AnimatedContent(
            targetState = amount,
            contentAlignment = Alignment.Center,
            transitionSpec = {
                (fadeIn(motionScheme.defaultEffectsSpec()) +
                    slideInVertically(motionScheme.fastSpatialSpec()) { it / 3 }) togetherWith
                    (fadeOut(motionScheme.fastEffectsSpec()) +
                        slideOutVertically(motionScheme.fastEffectsSpec()) { -it / 3 })
            },
            modifier = Modifier.fillMaxWidth(),
            label = "FlowTileAmountTransition"
        ) { displayValue ->
            val tileFontSize = when {
                displayValue.length >= 14 -> 11.sp
                displayValue.length >= 11 -> 12.sp
                displayValue.length >= 8 -> 13.sp
                else -> 15.sp
            }
            Text(
                text = displayValue,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = GoogleSansCodeFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = tileFontSize,
                    lineHeight = 18.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = valueColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (deltaPercent != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally)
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
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false
                )
            }
        } else {
            Text(
                text = "—",
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth()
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
            onClick = onOpenAccountsClick,
            modifier = Modifier.weight(1.06f)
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
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val motionScheme = MaterialTheme.motionScheme
    val interactionSource = remember { MutableInteractionSource() }
    val badgeShape = MaterialShapes.Cookie9Sided.toShape()
    val countText = if (uiState.accountCount > 0) {
        pluralStringResource(R.plurals.overview_accounts_count, uiState.accountCount, uiState.accountCount)
    } else {
        stringResource(R.string.overview_no_accounts)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .expressivePressScale(interactionSource)
            .testTag("overview_accounts_card"),
        shape = MaterialTheme.shapes.large,
        color = cardColor,
        interactionSource = interactionSource,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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

            val segments = uiState.accountSegments
            if (segments.isNotEmpty()) {
                val leadSegment = segments.first()
                val trailingSegments = segments.drop(1)
                val targetLeadWeight = if (trailingSegments.isEmpty()) {
                    1f
                } else {
                    leadSegment.fraction.coerceIn(0.45f, 0.72f)
                }
                val animatedLeadWeight by animateFloatAsState(
                    targetValue = targetLeadWeight,
                    animationSpec = motionScheme.defaultSpatialSpec(),
                    label = "AccountsLeadBarWeight"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .heightIn(min = 64.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(animatedLeadWeight)
                            .fillMaxHeight()
                            .clip(MaterialTheme.shapes.medium)
                            .background(colorScheme.primary)
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = leadSegment.name,
                                style = MaterialTheme.typography.labelLargeEmphasized,
                                color = colorScheme.onPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (hideAmounts) maskedText else leadSegment.formattedBalance,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = GoogleSansCodeFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = colorScheme.onPrimary.copy(alpha = 0.92f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (trailingSegments.isNotEmpty()) {
                        val topSecondary = trailingSegments.first()
                        val remaining = trailingSegments.drop(1).take(2)
                        val trailingContainers = listOf(
                            colorScheme.tertiaryContainer to colorScheme.onTertiaryContainer,
                            colorScheme.surfaceContainerHighest to colorScheme.onSurface
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f - animatedLeadWeight)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1.1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colorScheme.secondaryContainer)
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                contentAlignment = Alignment.BottomStart
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = topSecondary.name,
                                        style = MaterialTheme.typography.labelSmallEmphasized,
                                        color = colorScheme.onSecondaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (remaining.isEmpty()) {
                                        Text(
                                            text = if (hideAmounts) maskedText else topSecondary.formattedBalance,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = GoogleSansCodeFontFamily,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            if (remaining.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(0.9f),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    remaining.forEachIndexed { idx, seg ->
                                        val (bg, fg) = trailingContainers[idx % trailingContainers.size]
                                        Box(
                                            modifier = Modifier
                                                .weight(seg.fraction.coerceAtLeast(0.20f))
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(bg)
                                                .padding(horizontal = 6.dp, vertical = 4.dp),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            Text(
                                                text = seg.name,
                                                style = MaterialTheme.typography.labelSmallEmphasized,
                                                color = fg,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(MaterialTheme.shapes.medium)
                        .background(colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.overview_no_accounts),
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.onSurfaceVariant
                    )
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
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        modifier = modifier
            .expressivePressScale(interactionSource)
            .testTag("overview_debt_card"),
        shape = MaterialTheme.shapes.large,
        color = cardColor,
        interactionSource = interactionSource,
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
    val interactionSource = remember { MutableInteractionSource() }
    val animatedProgress by animateFloatAsState(
        targetValue = uiState.budgetProgressFraction,
        animationSpec = motionScheme.defaultSpatialSpec(),
        label = "BudgetProgressAnimation"
    )

    Surface(
        modifier = modifier
            .expressivePressScale(interactionSource)
            .testTag("overview_budget_card"),
        shape = MaterialTheme.shapes.large,
        color = cardColor,
        interactionSource = interactionSource,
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
    val interactionSource = remember { MutableInteractionSource() }
    val runAmbientAnimation = remember { isAmbientAnimationEnabled() }
    val badgeScale = if (runAmbientAnimation && recurringCount > 0) {
        val badgePulseTransition = rememberInfiniteTransition(label = "RecurringBadgePulse")
        val animatedScale by badgePulseTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.10f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "RecurringBadgeScale"
        )
        animatedScale
    } else {
        1f
    }
    val recurringText = if (recurringCount > 0) {
        pluralStringResource(R.plurals.overview_recurring_count, recurringCount, recurringCount)
    } else {
        stringResource(R.string.overview_no_recurring)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .expressivePressScale(interactionSource, pressedScale = 0.98f)
            .testTag("overview_recurring_card"),
        shape = MaterialTheme.shapes.medium,
        color = cardColor,
        interactionSource = interactionSource,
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
                        .scale(badgeScale)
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
