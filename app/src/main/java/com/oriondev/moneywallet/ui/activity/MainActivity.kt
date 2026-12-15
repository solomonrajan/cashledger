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

import android.database.Cursor
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.appcompat.widget.Toolbar
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.loader.app.LoaderManager
import androidx.loader.content.CursorLoader
import androidx.loader.content.Loader
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.activity.base.BaseActivity
import com.oriondev.moneywallet.ui.fragment.base.NavigableFragment
import com.oriondev.moneywallet.ui.fragment.multipanel.BudgetMultiPanelViewPagerFragment
import com.oriondev.moneywallet.ui.fragment.multipanel.CategoryMultiPanelViewPagerFragment
import com.oriondev.moneywallet.ui.fragment.multipanel.DebtMultiPanelViewPagerFragment
import com.oriondev.moneywallet.ui.fragment.multipanel.EventMultiPanelViewPagerFragment
import com.oriondev.moneywallet.ui.fragment.multipanel.ModelMultiPanelViewPagerFragment
import com.oriondev.moneywallet.ui.fragment.multipanel.PersonMultiPanelFragment
import com.oriondev.moneywallet.ui.fragment.multipanel.PlaceMultiPanelFragment
import com.oriondev.moneywallet.ui.fragment.multipanel.RecurrenceMultiPanelViewPagerFragment
import com.oriondev.moneywallet.ui.fragment.multipanel.SavingMultiPanelViewPagerFragment
import com.oriondev.moneywallet.ui.fragment.multipanel.SettingMultiPanelFragment
import com.oriondev.moneywallet.ui.fragment.multipanel.TransactionMultiPanelViewPagerFragment
import com.oriondev.moneywallet.ui.fragment.singlepanel.InsightsHubFragment
import com.oriondev.moneywallet.ui.fragment.singlepanel.OverviewDashboardFragment
import com.oriondev.moneywallet.ui.fragment.singlepanel.OverviewSinglePanelFragment
import com.oriondev.moneywallet.ui.screen.MainBottomNavigationBar
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import java.util.Locale

class MainActivity : BaseActivity(),
    DrawerController,
    MainNavigationHost,
    LoaderManager.LoaderCallbacks<Cursor> {

    private var mFragmentContainer: FrameLayout? = null
    private var mBottomNavView: ComposeView? = null

    private var mWalletsLoaded by mutableStateOf(false)
    private var mCurrentSelection by mutableIntStateOf(ID_SECTION_DASHBOARD)
    private var mReturnPrimaryTab by mutableIntStateOf(ID_SECTION_DASHBOARD)
    private var mDrawerTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    internal val currentSectionId: Int
        get() = mCurrentSelection

    internal val isBottomBarVisible: Boolean
        get() = mBottomNavView?.isVisible == true

    internal var walletsLoaded: Boolean
        get() = mWalletsLoaded
        set(value) {
            mWalletsLoaded = value
        }

    private var mCurrentFragment: Fragment? = null
    private var mCursor: Cursor? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initializeUi()
        loadUi(savedInstanceState)
    }

    /**
     * Initialize the main fragment container and persistent bottom navigation bar.
     */
    private fun initializeUi() {
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val fragmentContainer = FrameLayout(this).apply {
            id = R.id.fragment_container
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        ViewCompat.setOnApplyWindowInsetsListener(fragmentContainer) { _, insets ->
            if (isPrimaryTab(mCurrentSelection)) {
                val sys = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                val nav = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
                val cutout = insets.getInsets(WindowInsetsCompat.Type.displayCutout())
                WindowInsetsCompat.Builder(insets)
                    .setInsets(
                        WindowInsetsCompat.Type.systemBars(),
                        Insets.of(sys.left, sys.top, sys.right, 0)
                    )
                    .setInsets(
                        WindowInsetsCompat.Type.navigationBars(),
                        Insets.of(nav.left, nav.top, nav.right, 0)
                    )
                    .setInsets(
                        WindowInsetsCompat.Type.displayCutout(),
                        Insets.of(cutout.left, cutout.top, cutout.right, 0)
                    )
                    .build()
            } else {
                insets
            }
        }
        mFragmentContainer = fragmentContainer
        rootLayout.addView(fragmentContainer)

        val bottomNavComposeView = ComposeView(this).apply {
            id = View.generateViewId()
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                key(mThemeVersion) {
                    CashLedgerTheme(theme = mDrawerTheme, themeVersion = mThemeVersion) {
                        MainBottomNavigationBar(
                            selectedSectionId = mCurrentSelection,
                            onSelectSection = { sectionId -> selectSection(sectionId) }
                        )
                    }
                }
            }
        }
        mBottomNavView = bottomNavComposeView
        rootLayout.addView(bottomNavComposeView)

        setContentView(rootLayout)
    }

    private fun loadUi(savedInstanceState: Bundle?) {
        var selection = ID_SECTION_DASHBOARD
        if (savedInstanceState != null) {
            selection = savedInstanceState.getInt(SAVED_SELECTION, ID_SECTION_DASHBOARD)
            mReturnPrimaryTab = savedInstanceState.getInt(SAVED_RETURN_TAB, ID_SECTION_DASHBOARD)
        }
        selectSection(selection)
        LoaderManager.getInstance(this).restartLoader(LOADER_WALLETS, null, this)
    }

    /**
     * Store all the instance information in order to restore them if the activity is recreated.
     */
    override fun onSaveInstanceState(savedState: Bundle) {
        super.onSaveInstanceState(savedState)
        savedState.putInt(SAVED_SELECTION, mCurrentSelection)
        savedState.putInt(SAVED_RETURN_TAB, mReturnPrimaryTab)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        val fragment = mCurrentFragment
        if (fragment is NavigableFragment && fragment.navigateBack()) {
            return
        }
        if (!isPrimaryTab(mCurrentSelection)) {
            selectSection(mReturnPrimaryTab)
            return
        }
        if (mCurrentSelection != ID_SECTION_DASHBOARD) {
            selectSection(ID_SECTION_DASHBOARD)
            return
        }
        @Suppress("DEPRECATION")
        super.onBackPressed()
    }

    override fun navigateToSection(sectionId: Int) {
        selectSection(sectionId)
    }

    override fun navigateToAllWalletsOverview() {
        if (isPrimaryTab(mCurrentSelection)) {
            mReturnPrimaryTab = mCurrentSelection
        }
        mCurrentSelection = ID_SECTION_OVERVIEW
        mBottomNavView?.isVisible = false
        mFragmentContainer?.requestApplyInsets()
        resetStatusBarIconsToAppBar()
        val fragment = OverviewSinglePanelFragment.newInstance(allWallets = true)
        mCurrentFragment = fragment
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.fragment_container, fragment, getTagById(ID_SECTION_OVERVIEW))
            .commit()
        onThemeSystemBarIcons(ThemeEngine.getTheme())
    }

    internal fun onDrawerSectionSelected(identifier: Int) {
        selectSection(identifier)
    }

    internal fun selectSection(identifier: Int) {
        if (isPrimaryTab(identifier)) {
            mReturnPrimaryTab = identifier
        } else if (isPrimaryTab(mCurrentSelection)) {
            mReturnPrimaryTab = mCurrentSelection
        }
        mCurrentSelection = identifier
        mBottomNavView?.isVisible = isPrimaryTab(identifier)
        mFragmentContainer?.requestApplyInsets()
        loadSection(identifier)
    }

    override fun setToolbar(toolbar: Toolbar) {
        if (isPrimaryTab(mCurrentSelection)) {
            toolbar.navigationIcon = null
        } else {
            toolbar.setNavigationIcon(R.drawable.ic_arrow_back_black_24dp)
            toolbar.setNavigationOnClickListener {
                @Suppress("DEPRECATION")
                onBackPressed()
            }
        }
    }

    override fun setDrawerLockMode(lockMode: Int) {
        // Navigation drawer replaced by bottom navigation bar and Insights hub page.
    }

    override fun openDrawer() {
        selectSection(ID_SECTION_INSIGHTS)
    }

    private fun loadSection(identifier: Int) {
        resetStatusBarIconsToAppBar()
        val manager: FragmentManager = supportFragmentManager
        val tag = getTagById(identifier)
        var fragment = manager.findFragmentByTag(tag)
        if (fragment == null) {
            fragment = buildFragmentById(identifier)
        }
        mCurrentFragment = fragment
        manager.beginTransaction().replace(R.id.fragment_container, fragment, tag).commit()
        onThemeSystemBarIcons(ThemeEngine.getTheme())
    }

    private fun getTagById(identifier: Int): String {
        return String.format(Locale.ENGLISH, "MainActivity::section::%d", identifier)
    }

    private fun buildFragmentById(identifier: Int): Fragment {
        return when (identifier) {
            ID_SECTION_DASHBOARD -> OverviewDashboardFragment()
            ID_SECTION_TRANSACTIONS -> TransactionMultiPanelViewPagerFragment()
            ID_SECTION_CATEGORIES -> CategoryMultiPanelViewPagerFragment()
            ID_SECTION_OVERVIEW -> OverviewSinglePanelFragment()
            ID_SECTION_DEBTS -> DebtMultiPanelViewPagerFragment()
            ID_SECTION_BUDGETS -> BudgetMultiPanelViewPagerFragment()
            ID_SECTION_SAVINGS -> SavingMultiPanelViewPagerFragment()
            ID_SECTION_EVENTS -> EventMultiPanelViewPagerFragment()
            ID_SECTION_RECURRENCES -> RecurrenceMultiPanelViewPagerFragment()
            ID_SECTION_MODELS -> ModelMultiPanelViewPagerFragment()
            ID_SECTION_PLACES -> PlaceMultiPanelFragment()
            ID_SECTION_PEOPLE -> PersonMultiPanelFragment()
            ID_SECTION_INSIGHTS -> InsightsHubFragment()
            ID_SECTION_SETTING -> SettingMultiPanelFragment()
            else -> throw IllegalArgumentException("Invalid section id: $identifier")
        }
    }

    /**
     * Query content resolver on launch so a fresh install selects the first active wallet.
     */
    override fun onCreateLoader(id: Int, args: Bundle?): Loader<Cursor> {
        val projection = arrayOf(
            Contract.Wallet.ID,
            Contract.Wallet.NAME
        )
        val selection = "${Contract.Wallet.ARCHIVED} = 0"
        val sortOrder = "${Contract.Wallet.INDEX} ASC, ${Contract.Wallet.NAME} ASC"
        return CursorLoader(this, DataContentProvider.CONTENT_WALLETS, projection, selection, null, sortOrder)
    }

    override fun onLoadFinished(loader: Loader<Cursor>, cursor: Cursor?) {
        mCursor = cursor
        val currentWalletId = PreferenceManager.getCurrentWallet()
        if (currentWalletId == PreferenceManager.NO_CURRENT_WALLET && cursor != null && cursor.moveToFirst()) {
            val walletId = cursor.getLong(cursor.getColumnIndexOrThrow(Contract.Wallet.ID))
            val walletName = cursor.getString(cursor.getColumnIndexOrThrow(Contract.Wallet.NAME))
            PreferenceManager.setCurrentWallet(this, walletId, walletName)
        }
        mWalletsLoaded = true
    }

    override fun onLoaderReset(loader: Loader<Cursor>) {
        val cursor = mCursor
        if (cursor != null) {
            if (!cursor.isClosed) {
                cursor.close()
            }
            mCursor = null
        }
    }

    override fun onThemeSetup(theme: ITheme) {
        super.onThemeSetup(theme)
        mDrawerTheme = theme
        mThemeVersion++
    }

    internal fun resolveColorBehindStatusBar(theme: ITheme): Int = getColorBehindStatusBar(theme)

    internal fun resolveColorBehindNavigationBar(theme: ITheme): Int = getColorBehindNavigationBar(theme)

    private fun isComposeSegmentedSection(fragment: Fragment?): Boolean {
        return fragment is TransactionMultiPanelViewPagerFragment ||
            fragment is BudgetMultiPanelViewPagerFragment ||
            fragment is OverviewSinglePanelFragment ||
            fragment is InsightsHubFragment ||
            fragment is SettingMultiPanelFragment ||
            fragment is CategoryMultiPanelViewPagerFragment ||
            fragment is DebtMultiPanelViewPagerFragment ||
            fragment is SavingMultiPanelViewPagerFragment ||
            fragment is EventMultiPanelViewPagerFragment ||
            fragment is RecurrenceMultiPanelViewPagerFragment ||
            fragment is ModelMultiPanelViewPagerFragment ||
            fragment is PlaceMultiPanelFragment ||
            fragment is PersonMultiPanelFragment
    }

    override fun getColorBehindStatusBar(theme: ITheme): Int {
        if (mCurrentFragment is OverviewDashboardFragment) {
            return buildM3ColorScheme(this, theme).background.toArgb()
        }
        if (isComposeSegmentedSection(mCurrentFragment)) {
            return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
        }
        return super.getColorBehindStatusBar(theme)
    }

    override fun getColorBehindNavigationBar(theme: ITheme): Int {
        if (isPrimaryTab(mCurrentSelection)) {
            return buildM3ColorScheme(this, theme).surfaceContainer.toArgb()
        }
        if (isComposeSegmentedSection(mCurrentFragment)) {
            return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
        }
        return super.getColorBehindNavigationBar(theme)
    }

    companion object {
        private const val SAVED_SELECTION = "MainActivity::current_selection"
        private const val SAVED_RETURN_TAB = "MainActivity::return_primary_tab"
        private const val LOADER_WALLETS = 1

        internal const val ID_SECTION_TRANSACTIONS = 0
        internal const val ID_SECTION_CATEGORIES = 1
        internal const val ID_SECTION_OVERVIEW = 2
        internal const val ID_SECTION_DEBTS = 3
        internal const val ID_SECTION_BUDGETS = 4
        internal const val ID_SECTION_SAVINGS = 5
        internal const val ID_SECTION_EVENTS = 6
        internal const val ID_SECTION_RECURRENCES = 7
        internal const val ID_SECTION_MODELS = 8
        internal const val ID_SECTION_PLACES = 9
        internal const val ID_SECTION_PEOPLE = 10
        internal const val ID_SECTION_SETTING = 15
        internal const val ID_SECTION_DASHBOARD = 16
        internal const val ID_SECTION_INSIGHTS = 17

        internal fun isPrimaryTab(sectionId: Int): Boolean {
            return sectionId == ID_SECTION_DASHBOARD ||
                sectionId == ID_SECTION_TRANSACTIONS ||
                sectionId == ID_SECTION_BUDGETS ||
                sectionId == ID_SECTION_INSIGHTS
        }
    }
}
