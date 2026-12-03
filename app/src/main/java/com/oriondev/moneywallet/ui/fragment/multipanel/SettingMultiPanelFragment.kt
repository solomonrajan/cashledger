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

package com.oriondev.moneywallet.ui.fragment.multipanel

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentContainerView
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.ui.activity.AboutActivity
import com.oriondev.moneywallet.ui.activity.DrawerController
import com.oriondev.moneywallet.ui.activity.base.ThemedActivity
import com.oriondev.moneywallet.ui.fragment.base.NavigableFragment
import com.oriondev.moneywallet.ui.fragment.secondary.DatabaseSettingFragment
import com.oriondev.moneywallet.ui.fragment.secondary.UserInterfaceSettingFragment
import com.oriondev.moneywallet.ui.fragment.secondary.UtilitySettingFragment
import com.oriondev.moneywallet.ui.screen.staticSegmentedItemShape
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.theme.segmentedListItemColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine

/**
 * Settings section implemented with Jetpack Compose Material Design 3 and a surface-matched
 * TopAppBar consistent with the Home screen.
 */
class SettingMultiPanelFragment :
    Fragment(),
    NavigableFragment,
    ThemeEngine.ThemeObserver {

    private var mTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mCurrentId by mutableIntStateOf(ID_USER_INTERFACE)
    private var mIsDetailOpenOnCompact by mutableStateOf(false)

    override fun onAttach(context: Context) {
        super.onAttach(context)
        ThemeEngine.registerObserver(this)
    }

    override fun onDetach() {
        ThemeEngine.unregisterObserver(this)
        super.onDetach()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mTheme = ThemeEngine.getTheme()
        if (savedInstanceState != null) {
            mCurrentId = savedInstanceState.getInt(SS_CURRENT_ID, ID_USER_INTERFACE)
            mIsDetailOpenOnCompact = savedInstanceState.getBoolean(SS_DETAIL_OPEN_COMPACT, false)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        updateDrawerLockMode()
        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val onOpenDrawerCb = remember(this) {
                    { (activity as? DrawerController)?.openDrawer() ?: Unit }
                }
                val onBackFromDetailCb = remember(this) {
                    { closeSecondaryPanel() }
                }
                val onCategorySelectedCb = remember(this) {
                    { categoryId: Int -> handleCategoryClick(categoryId) }
                }

                CashLedgerTheme(theme = mTheme) {
                    SettingScreen(
                        currentId = mCurrentId,
                        isDetailOpenOnCompact = mIsDetailOpenOnCompact,
                        theme = mTheme,
                        categories = SETTINGS_CATEGORIES,
                        onOpenDrawer = onOpenDrawerCb,
                        onBackFromDetail = onBackFromDetailCb,
                        onCategoryClick = onCategorySelectedCb,
                        bindDetailContainer = { containerView, categoryId ->
                            ensureSecondaryFragment(containerView, categoryId)
                        }
                    )
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(SS_CURRENT_ID, mCurrentId)
        outState.putBoolean(SS_DETAIL_OPEN_COMPACT, mIsDetailOpenOnCompact)
    }

    override fun onThemeChanged(theme: ITheme) {
        mTheme = theme
    }

    override fun navigateBack(): Boolean {
        if (!isExpandedLayout() && mIsDetailOpenOnCompact) {
            closeSecondaryPanel()
            return true
        }
        return false
    }

    private fun handleCategoryClick(id: Int) {
        if (id < FRAGMENT_TITLES.size) {
            mCurrentId = id
            mIsDetailOpenOnCompact = true
            updateDrawerLockMode()
        } else {
            activity?.let { act ->
                startActivity(Intent(act, AboutActivity::class.java))
            }
        }
    }

    private fun closeSecondaryPanel() {
        (activity as? ThemedActivity)?.resetStatusBarIconsToAppBar()
        mIsDetailOpenOnCompact = false
        updateDrawerLockMode()
    }

    private fun isExpandedLayout(): Boolean {
        return resources.configuration.screenWidthDp >= 840
    }

    private fun updateDrawerLockMode() {
        val locked = !isExpandedLayout() && mIsDetailOpenOnCompact
        (activity as? DrawerController)?.setDrawerLockMode(
            if (locked) DrawerLayout.LOCK_MODE_LOCKED_CLOSED else DrawerLayout.LOCK_MODE_UNLOCKED
        )
    }

    private fun ensureSecondaryFragment(containerView: FragmentContainerView, identifier: Int) {
        if (!isAdded || childFragmentManager.isStateSaved) {
            return
        }
        val targetTag = getSecondaryFragmentTag(identifier)
        val current = childFragmentManager.findFragmentById(containerView.id)
        if (current != null && current.tag == targetTag) {
            return
        }
        val existing = childFragmentManager.findFragmentByTag(targetTag)
        val fragment = existing ?: onCreateFragment(identifier)
        childFragmentManager.beginTransaction()
            .replace(containerView.id, fragment, targetTag)
            .commitNow()
    }

    private fun getSecondaryFragmentTag(identifier: Int): String {
        return "SettingMultiPanelFragment::Tag::SecondaryFragment$identifier"
    }

    private fun onCreateFragment(identifier: Int): Fragment {
        return when (identifier) {
            ID_USER_INTERFACE -> UserInterfaceSettingFragment()
            ID_UTILITY -> UtilitySettingFragment()
            ID_DATABASE -> DatabaseSettingFragment()
            else -> throw IllegalArgumentException("Invalid fragment id: $identifier")
        }
    }

    companion object {
        private const val SS_CURRENT_ID = "SettingMultiPanelFragment::SavedState::CurrentId"
        private const val SS_DETAIL_OPEN_COMPACT = "SettingMultiPanelFragment::SavedState::DetailOpenCompact"

        private const val ID_USER_INTERFACE = 0
        private const val ID_UTILITY = 1
        private const val ID_DATABASE = 2
        private const val ID_ABOUT = 3

        private val FRAGMENT_TITLES = intArrayOf(
            R.string.setting_title_user_interface,
            R.string.setting_title_utility,
            R.string.setting_title_database
        )

        private val SETTINGS_CATEGORIES = listOf(
            SettingCategoryUi(
                id = ID_USER_INTERFACE,
                iconRes = R.drawable.ic_color_lens_black_24dp,
                titleRes = R.string.setting_title_user_interface,
                subtitleRes = R.string.setting_subtitle_user_interface
            ),
            SettingCategoryUi(
                id = ID_UTILITY,
                iconRes = R.drawable.ic_vpn_key_black_24dp,
                titleRes = R.string.setting_title_utility,
                subtitleRes = R.string.setting_subtitle_utility
            ),
            SettingCategoryUi(
                id = ID_DATABASE,
                iconRes = R.drawable.ic_storage_black_24dp,
                titleRes = R.string.setting_title_database,
                subtitleRes = R.string.setting_subtitle_database
            ),
            SettingCategoryUi(
                id = ID_ABOUT,
                iconRes = R.drawable.ic_info_outline_24dp,
                titleRes = R.string.setting_title_about,
                subtitleRes = R.string.setting_subtitle_about
            )
        )
    }
}

@Immutable
private data class SettingCategoryUi(
    val id: Int,
    @DrawableRes val iconRes: Int,
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int
)

private val SettingsMenuIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "SettingsDrawerMenu",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(3f, 18f)
            horizontalLineToRelative(18f)
            verticalLineToRelative(-2f)
            lineTo(3f, 16f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 13f)
            horizontalLineToRelative(18f)
            verticalLineToRelative(-2f)
            lineTo(3f, 11f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 6f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(18f)
            lineTo(21f, 6f)
            lineTo(3f, 6f)
            close()
        }
    }.build()
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingScreen(
    currentId: Int,
    isDetailOpenOnCompact: Boolean,
    theme: ITheme,
    categories: List<SettingCategoryUi>,
    onOpenDrawer: () -> Unit,
    onBackFromDetail: () -> Unit,
    onCategoryClick: (Int) -> Unit,
    bindDetailContainer: (FragmentContainerView, Int) -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val isDark = if (theme.mode == ThemeEngine.Mode.SYSTEM_DEFAULT) systemDark else theme.isDark
    val canvasColor = segmentedListCanvasColor(MaterialTheme.colorScheme, isDark)
    val motionScheme = MaterialTheme.motionScheme
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val detailContainer = remember(context) {
        FragmentContainerView(context).apply {
            id = R.id.secondary_panel_fragment_container
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
    }

    val detailTitleRes = when (currentId) {
        0 -> R.string.setting_title_user_interface
        1 -> R.string.setting_title_utility
        2 -> R.string.setting_title_database
        else -> R.string.menu_setting
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedTwoPane = maxWidth >= 840.dp
        val isMediumWidth = maxWidth >= 600.dp && !isExpandedTwoPane
        val showCompactDetail = !isExpandedTwoPane && isDetailOpenOnCompact
        val detailVisible = isExpandedTwoPane || showCompactDetail

        LaunchedEffect(detailContainer, currentId, detailVisible) {
            if (detailVisible) {
                bindDetailContainer(detailContainer, currentId)
            }
        }

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = canvasColor,
            contentWindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout),
            topBar = {
                AnimatedContent(
                    targetState = showCompactDetail,
                    transitionSpec = {
                        fadeIn(motionScheme.defaultEffectsSpec()) togetherWith
                            fadeOut(motionScheme.fastEffectsSpec())
                    },
                    label = "SettingsTopBarTransition"
                ) { inDetail ->
                    if (inDetail) {
                        SettingsSurfaceTopAppBar(
                            title = stringResource(id = detailTitleRes),
                            showBackButton = true,
                            containerColor = canvasColor,
                            onNavigationClick = onBackFromDetail
                        )
                    } else {
                        SettingsSurfaceTopAppBar(
                            title = stringResource(id = R.string.menu_setting),
                            showBackButton = false,
                            containerColor = canvasColor,
                            onNavigationClick = onOpenDrawer
                        )
                    }
                }
            }
        ) { innerPadding ->
            val layoutDirection = LocalLayoutDirection.current
            val topAndSidePadding = PaddingValues(
                start = innerPadding.calculateStartPadding(layoutDirection),
                top = innerPadding.calculateTopPadding(),
                end = innerPadding.calculateEndPadding(layoutDirection)
            )
            val bottomInsetPadding = innerPadding.calculateBottomPadding()

            if (isExpandedTwoPane) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(topAndSidePadding)
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SettingsCategoryList(
                        categories = categories,
                        selectedId = currentId,
                        highlightSelection = true,
                        isDark = isDark,
                        maxContentWidth = Dp.Unspecified,
                        bottomInsetPadding = bottomInsetPadding,
                        onCategoryClick = onCategoryClick,
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight()
                    )

                    Surface(
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight()
                            .padding(bottom = 16.dp + bottomInsetPadding),
                        shape = RoundedCornerShape(24.dp),
                        color = canvasColor,
                        tonalElevation = 1.dp
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = stringResource(id = detailTitleRes),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                windowInsets = WindowInsets(0, 0, 0, 0),
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = canvasColor,
                                    titleContentColor = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            AndroidView(
                                factory = { detailContainer },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                        }
                    }
                }
            } else {
                val maxContentWidth = if (isMediumWidth) 600.dp else Dp.Unspecified
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(topAndSidePadding)
                ) {
                    if (showCompactDetail) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            val detailModifier = if (maxContentWidth != Dp.Unspecified) {
                                Modifier.widthIn(max = maxContentWidth).fillMaxSize()
                            } else {
                                Modifier.fillMaxSize()
                            }
                            AndroidView(
                                factory = { detailContainer },
                                modifier = detailModifier
                            )
                        }
                    } else {
                        SettingsCategoryList(
                            categories = categories,
                            selectedId = currentId,
                            highlightSelection = false,
                            isDark = isDark,
                            maxContentWidth = maxContentWidth,
                            bottomInsetPadding = bottomInsetPadding,
                            onCategoryClick = onCategoryClick,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsSurfaceTopAppBar(
    title: String,
    showBackButton: Boolean,
    containerColor: Color,
    onNavigationClick: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            IconButton(onClick = onNavigationClick) {
                if (showBackButton) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back_black_24dp),
                        contentDescription = stringResource(id = android.R.string.cancel)
                    )
                } else {
                    Icon(
                        imageVector = SettingsMenuIcon,
                        contentDescription = stringResource(id = R.string.description_navigation_drawer_open)
                    )
                }
            }
        },
        windowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = containerColor,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsCategoryList(
    categories: List<SettingCategoryUi>,
    selectedId: Int,
    highlightSelection: Boolean,
    isDark: Boolean,
    maxContentWidth: Dp,
    bottomInsetPadding: Dp,
    onCategoryClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val defaultItemColor = segmentedListItemColor(MaterialTheme.colorScheme, isDark)
    val selectedItemColor = MaterialTheme.colorScheme.secondaryContainer
    Box(
        modifier = modifier,
        contentAlignment = Alignment.TopCenter
    ) {
        val listModifier = if (maxContentWidth != Dp.Unspecified) {
            Modifier.widthIn(max = maxContentWidth).fillMaxSize()
        } else {
            Modifier.fillMaxSize()
        }
        LazyColumn(
            modifier = listModifier.testTag("settings_categories_list"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 24.dp + bottomInsetPadding
            ),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            itemsIndexed(
                items = categories,
                key = { _, category -> "setting_category_${category.id}" }
            ) { index, category ->
                val isSelected = highlightSelection && category.id == selectedId
                val shape = staticSegmentedItemShape(index = index, count = categories.size)
                val containerColor by animateColorAsState(
                    targetValue = if (isSelected) selectedItemColor else defaultItemColor,
                    animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                    label = "SettingCategoryContainerColor"
                )
                val titleColor = if (isSelected) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
                val subtitleColor = if (isSelected) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
                val iconContainerColor = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                }
                val iconTint = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("setting_category_${category.id}"),
                    shape = shape,
                    color = containerColor
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onCategoryClick(category.id) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(iconContainerColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = category.iconRes),
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = stringResource(id = category.titleRes),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = titleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(id = category.subtitleRes),
                                style = MaterialTheme.typography.bodyMedium,
                                color = subtitleColor,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
