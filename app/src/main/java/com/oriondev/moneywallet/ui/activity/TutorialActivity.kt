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

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.model.Category
import com.oriondev.moneywallet.model.ColorIcon
import com.oriondev.moneywallet.model.Icon
import com.oriondev.moneywallet.model.VectorIcon
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.ui.theme.AppThemeMode
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.ThemePreferencesStore
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.utils.IconLoader
import com.oriondev.moneywallet.utils.Utils
import kotlinx.coroutines.launch
import org.json.JSONException
import org.json.JSONObject

/**
 * Initial onboarding flow implemented in pure Jetpack Compose using Cash Ledger's
 * Material Design 3 Expressive design language.
 */
class TutorialActivity : AppCompatActivity() {

    private val newWalletLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            insertDefaultCategories()
            setResult(RESULT_OK)
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val settings by ThemePreferencesStore.state.collectAsState()
            val systemDark = isSystemInDarkTheme()
            val isDark = when (settings.mode) {
                AppThemeMode.SYSTEM_DEFAULT -> systemDark
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            CashLedgerTheme {
                OnboardingTutorialScreen(
                    isDark = isDark,
                    onGetStarted = {
                        newWalletLauncher.launch(Intent(this@TutorialActivity, NewEditWalletActivity::class.java))
                    }
                )
            }
        }
    }

    private fun insertDefaultCategories() {
        val resolver = contentResolver
        val uri = DataContentProvider.CONTENT_CATEGORIES
        for (category in generateDefaultCategories(this)) {
            val contentValues = ContentValues().apply {
                put(Contract.Category.NAME, category.name)
                put(Contract.Category.ICON, category.icon.toString())
                put(Contract.Category.TYPE, category.type?.value ?: Contract.CategoryType.EXPENSE.value)
                put(Contract.Category.SHOW_REPORT, true)
                put(Contract.Category.TAG, category.tag)
            }
            resolver.insert(uri, contentValues)
        }
    }

    companion object {
        private fun generateDefaultCategories(context: Context): List<Category> {
            val categoryList = ArrayList<Category>()
            categoryList.add(getDefaultCategory(context, R.string.default_category_tip, Contract.CategoryType.INCOME, "default::tip", Utils.getRandomMDColor(), "ic_coin_24dp"))
            categoryList.add(getDefaultCategory(context, R.string.default_category_prize, Contract.CategoryType.INCOME, "default::prize", Utils.getRandomMDColor(), "ic_star_black_24dp"))
            categoryList.add(getDefaultCategory(context, R.string.default_category_salary, Contract.CategoryType.INCOME, "default::salary", Utils.getRandomMDColor(), "ic_account_balance_24dp"))
            categoryList.add(getDefaultCategory(context, R.string.default_category_interests, Contract.CategoryType.INCOME, "default::interests", Utils.getRandomMDColor(), "ic_equalizer_24dp"))
            categoryList.add(getDefaultCategory(context, R.string.default_category_sale, Contract.CategoryType.INCOME, "default::sale", Utils.getRandomMDColor(), "ic_shopping_cart_24dp"))
            // add expense categories
            categoryList.add(getDefaultCategory(context, R.string.default_category_car_expenses, Contract.CategoryType.EXPENSE, "default::car_expenses", Utils.getRandomMDColor(), "ic_map_black_24dp"))
            categoryList.add(getDefaultCategory(context, R.string.default_category_travel, Contract.CategoryType.EXPENSE, "default::travel", Utils.getRandomMDColor(), "ic_airplanemode_on_24dp"))
            categoryList.add(getDefaultCategory(context, R.string.default_category_friends, Contract.CategoryType.EXPENSE, "default::friends", Utils.getRandomMDColor(), "ic_people_black_24dp"))
            categoryList.add(getDefaultCategory(context, R.string.default_category_technology, Contract.CategoryType.EXPENSE, "default::technology", Utils.getRandomMDColor(), "ic_storage_black_24dp"))
            categoryList.add(getDefaultCategory(context, R.string.default_category_food_drinks, Contract.CategoryType.EXPENSE, "default::food_drinks", Utils.getRandomMDColor(), "ic_receipt_black_24dp"))
            categoryList.add(getDefaultCategory(context, R.string.default_category_hobby, Contract.CategoryType.EXPENSE, "default::hobby", Utils.getRandomMDColor(), "ic_color_lens_black_24dp"))
            return categoryList
        }

        private fun getDefaultCategory(
            context: Context,
            nameRes: Int,
            type: Contract.CategoryType,
            tag: String,
            color: Int,
            iconName: String
        ): Category {
            val icon: Icon = try {
                val json = JSONObject().apply {
                    put("resource", iconName)
                    put("color", Utils.getHexColor(color))
                }
                VectorIcon(json)
            } catch (_: JSONException) {
                val name = context.getString(nameRes)
                val label = IconLoader.getColorIconString(name)
                ColorIcon(Utils.getHexColor(color), label)
            }
            return Category(-1L, context.getString(nameRes), icon, type, tag)
        }
    }
}

private enum class SlideToneRole {
    PRIMARY,
    SECONDARY,
    TERTIARY
}

@Immutable
private data class OnboardingSlide(
    @DrawableRes val iconRes: Int,
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    val toneRole: SlideToneRole,
    val shapeIndex: Int
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OnboardingTutorialScreen(
    isDark: Boolean,
    onGetStarted: () -> Unit
) {
    val slides = remember {
        listOf(
            OnboardingSlide(
                iconRes = R.drawable.ic_icon_account_balance_wallet,
                titleRes = R.string.activity_intro_title_slide_1,
                descriptionRes = R.string.activity_intro_description_slide_1,
                toneRole = SlideToneRole.PRIMARY,
                shapeIndex = 0
            ),
            OnboardingSlide(
                iconRes = R.drawable.ic_icon_trending_up,
                titleRes = R.string.activity_intro_title_slide_2,
                descriptionRes = R.string.activity_intro_description_slide_2,
                toneRole = SlideToneRole.SECONDARY,
                shapeIndex = 1
            ),
            OnboardingSlide(
                iconRes = R.drawable.ic_code_array_24dp,
                titleRes = R.string.activity_intro_title_slide_3,
                descriptionRes = R.string.activity_intro_description_slide_3,
                toneRole = SlideToneRole.TERTIARY,
                shapeIndex = 2
            ),
            OnboardingSlide(
                iconRes = R.drawable.ic_vpn_key_black_24dp,
                titleRes = R.string.activity_intro_title_slide_4,
                descriptionRes = R.string.activity_intro_description_slide_4,
                toneRole = SlideToneRole.PRIMARY,
                shapeIndex = 3
            ),
            OnboardingSlide(
                iconRes = R.drawable.ic_check_black_24dp,
                titleRes = R.string.activity_intro_title_slide_5,
                descriptionRes = R.string.activity_intro_description_slide_5,
                toneRole = SlideToneRole.SECONDARY,
                shapeIndex = 4
            )
        )
    }

    val colorScheme = MaterialTheme.colorScheme
    val canvasColor = segmentedListCanvasColor(colorScheme, isDark)
    val cardColor = segmentedListItemColor(colorScheme, isDark)
    val pagerState = rememberPagerState(pageCount = { slides.size })
    val coroutineScope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == slides.lastIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasColor)
            .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout))
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag("onboarding_root")
    ) {
        // Top brand + Skip bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(MaterialShapes.SoftBurst.toShape())
                        .background(colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_icon_account_balance_wallet),
                        contentDescription = null,
                        tint = colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = stringResource(id = R.string.app_name),
                    style = MaterialTheme.typography.titleSmallEmphasized,
                    color = colorScheme.onSurface
                )
            }

            AnimatedVisibility(
                visible = !isLastPage,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                TextButton(
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(slides.lastIndex)
                        }
                    },
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.testTag("onboarding_skip")
                ) {
                    Text(
                        text = stringResource(id = R.string.action_skip),
                        style = MaterialTheme.typography.labelLargeEmphasized
                    )
                }
            }
        }

        // Slide pager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) { page ->
            val slide = slides[page]
            val isCurrent = pagerState.currentPage == page
            OnboardingSlideCard(
                slide = slide,
                stepNumber = page + 1,
                totalSteps = slides.size,
                isActive = isCurrent,
                cardColor = cardColor
            )
        }

        // Page indicators
        OnboardingPageIndicator(
            pageCount = slides.size,
            currentPage = pagerState.currentPage,
            onSelectPage = { targetPage ->
                coroutineScope.launch {
                    pagerState.animateScrollToPage(targetPage)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp)
        )

        // Bottom Back / Next / Get Started controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (pagerState.currentPage > 0) {
                FilledTonalIconButton(
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage - 1)
                        }
                    },
                    shapes = IconButtonDefaults.shapes(),
                    modifier = Modifier
                        .size(ButtonDefaults.MediumContainerHeight)
                        .testTag("onboarding_back")
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back_black_24dp),
                        contentDescription = stringResource(id = R.string.action_back),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Button(
                onClick = {
                    if (isLastPage) {
                        onGetStarted()
                    } else {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier
                    .weight(1f)
                    .height(ButtonDefaults.MediumContainerHeight)
                    .testTag("onboarding_primary_action")
            ) {
                AnimatedContent(
                    targetState = isLastPage,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "OnboardingPrimaryLabel"
                ) { done ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(
                                id = if (done) R.string.action_get_started else R.string.action_next
                            ),
                            style = MaterialTheme.typography.titleSmallEmphasized
                        )
                        if (!done) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_chevron_right_black_24dp),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OnboardingSlideCard(
    slide: OnboardingSlide,
    stepNumber: Int,
    totalSteps: Int,
    isActive: Boolean,
    cardColor: Color
) {
    val colorScheme = MaterialTheme.colorScheme
    val (containerColor, contentColor) = when (slide.toneRole) {
        SlideToneRole.PRIMARY -> colorScheme.primaryContainer to colorScheme.onPrimaryContainer
        SlideToneRole.SECONDARY -> colorScheme.secondaryContainer to colorScheme.onSecondaryContainer
        SlideToneRole.TERTIARY -> colorScheme.tertiaryContainer to colorScheme.onTertiaryContainer
    }
    val heroShape = when (slide.shapeIndex) {
        0 -> MaterialShapes.SoftBurst.toShape()
        1 -> MaterialShapes.Cookie9Sided.toShape()
        2 -> MaterialShapes.Sunny.toShape()
        3 -> MaterialShapes.Clover4Leaf.toShape()
        else -> MaterialShapes.Flower.toShape()
    }
    val outerHaloShape = when (slide.shapeIndex) {
        0 -> MaterialShapes.Cookie9Sided.toShape()
        1 -> MaterialShapes.SoftBurst.toShape()
        2 -> MaterialShapes.Puffy.toShape()
        3 -> MaterialShapes.Flower.toShape()
        else -> MaterialShapes.Sunny.toShape()
    }

    val badgeScale by animateFloatAsState(
        targetValue = if (isActive) 1f else 0.88f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "OnboardingBadgeScale"
    )
    val haloRotation by animateFloatAsState(
        targetValue = if (isActive) 12f else -8f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "OnboardingHaloRotation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            shape = RoundedCornerShape(32.dp),
            color = cardColor
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp, vertical = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(164.dp)
                        .scale(badgeScale),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .rotate(haloRotation)
                            .clip(outerHaloShape)
                            .background(containerColor.copy(alpha = 0.35f))
                    )
                    Box(
                        modifier = Modifier
                            .size(108.dp)
                            .clip(heroShape)
                            .background(containerColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = slide.iconRes),
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(46.dp)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = colorScheme.surfaceContainerHigh
                ) {
                    Text(
                        text = stringResource(id = R.string.onboarding_step_format, stepNumber, totalSteps),
                        style = MaterialTheme.typography.labelSmallEmphasized,
                        color = colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Text(
                    text = stringResource(id = slide.titleRes),
                    style = MaterialTheme.typography.headlineMediumEmphasized,
                    color = colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = stringResource(id = slide.descriptionRes),
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OnboardingPageIndicator(
    pageCount: Int,
    currentPage: Int,
    onSelectPage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            val selected = index == currentPage
            val width by animateDpAsState(
                targetValue = if (selected) 28.dp else 8.dp,
                animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                label = "OnboardingDotWidth"
            )
            val dotColor by animateColorAsState(
                targetValue = if (selected) colorScheme.primary else colorScheme.outlineVariant,
                label = "OnboardingDotColor"
            )
            Box(
                modifier = Modifier
                    .height(8.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(dotColor)
                    .clickable(role = Role.Tab) { onSelectPage(index) }
            )
        }
    }
}
