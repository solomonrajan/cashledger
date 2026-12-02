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
import android.graphics.Outline
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.widget.Toolbar
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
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
import com.oriondev.moneywallet.ui.fragment.singlepanel.OverviewSinglePanelFragment
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.view.drawer.NavigationDrawerHeader
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import java.util.Locale
import kotlin.math.min

class MainActivity : BaseActivity(),
    DrawerController,
    LoaderManager.LoaderCallbacks<Cursor> {

    private var mDrawerLayout: DrawerLayout? = null
    private var mDrawerToggle: ActionBarDrawerToggle? = null

    private var mWalletsLoaded by mutableStateOf(false)
    private var mCurrentSelection by mutableIntStateOf(ID_SECTION_TRANSACTIONS)
    private var mDrawerTheme by mutableStateOf(ThemeEngine.getTheme())
    private var mThemeVersion by mutableIntStateOf(0)

    internal val currentSectionId: Int
        get() = mCurrentSelection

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
     * Initialize the drawer layout, fragment host container, and Jetpack Compose M3 drawer sheet.
     */
    private fun initializeUi() {
        val drawerLayout = DrawerLayout(this).apply {
            id = R.id.drawer_layout
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
                override fun onDrawerOpened(drawerView: View) {
                    onThemeSystemBarIcons(ThemeEngine.getTheme())
                }

                override fun onDrawerClosed(drawerView: View) {
                    onThemeSystemBarIcons(ThemeEngine.getTheme())
                }
            })
        }

        val fragmentContainer = FrameLayout(this).apply {
            id = R.id.fragment_container
            layoutParams = DrawerLayout.LayoutParams(
                DrawerLayout.LayoutParams.MATCH_PARENT,
                DrawerLayout.LayoutParams.MATCH_PARENT
            )
        }
        drawerLayout.addView(fragmentContainer)

        val density = resources.displayMetrics.density
        val maxDrawerWidthPx = (360f * density).toInt()
        val minEndClearancePx = (56f * density).toInt()
        val drawerWidthPx = min(
            maxDrawerWidthPx,
            (resources.displayMetrics.widthPixels - minEndClearancePx).coerceAtLeast(1)
        )
        val trailingCornerRadiusPx = 16f * density

        val drawerComposeView = ComposeView(this).apply {
            id = R.id.navigation_view
            isClickable = true
            layoutParams = DrawerLayout.LayoutParams(
                drawerWidthPx,
                DrawerLayout.LayoutParams.MATCH_PARENT,
                GravityCompat.START
            )
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    if (view.width <= 0 || view.height <= 0) {
                        return
                    }
                    val radius = trailingCornerRadiusPx
                    val offset = radius.toInt()
                    val isRtl = view.layoutDirection == View.LAYOUT_DIRECTION_RTL
                    val left = if (isRtl) 0 else -offset
                    val right = if (isRtl) view.width + offset else view.width
                    outline.setRoundRect(left, 0, right, view.height, radius)
                }
            }
            clipToOutline = true
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                key(mThemeVersion) {
                    CashLedgerTheme(theme = mDrawerTheme) {
                        NavigationDrawerSheet(
                            selectedSectionId = mCurrentSelection,
                            sectionGroups = DRAWER_SECTION_GROUPS,
                            settingsSection = SETTINGS_SECTION,
                            theme = mDrawerTheme,
                            onSelectSection = { sectionId -> onDrawerSectionSelected(sectionId) }
                        )
                    }
                }
            }
        }
        mHeaderView = composeHeader
        navigationView.addHeaderView(composeHeader)
        for (i in 0 until navigationView.childCount) {
            val child = navigationView.getChildAt(i)
            if (child is RecyclerView) {
                SystemBars.pad(child, top = false, sides = false, bottom = true)
            }
        }
    }

        mDrawerLayout = drawerLayout
        setContentView(drawerLayout)
    }

    private fun loadUi(savedInstanceState: Bundle?) {
        var selection = ID_SECTION_TRANSACTIONS
        if (savedInstanceState != null) {
            selection = savedInstanceState.getInt(SAVED_SELECTION, ID_SECTION_TRANSACTIONS)
        }
        selectSection(selection)
        supportLoaderManager.restartLoader(LOADER_WALLETS, null, this)
    }

    /**
     * Store all the instance information in order to restore them if the activity is recreated.
     */
    override fun onSaveInstanceState(savedState: Bundle) {
        super.onSaveInstanceState(savedState)
        savedState.putInt(SAVED_SELECTION, mCurrentSelection)
    }

    /**
     * Override this method to check when the back button is pressed if the drawer is open.
     * If open it will be closed.
     */
    override fun onBackPressed() {
        if (mDrawerLayout?.isDrawerOpen(GravityCompat.START) == true) {
            closeDrawer()
        } else {
            val fragment = mCurrentFragment
            if (fragment is NavigableFragment) {
                if (!fragment.navigateBack() && !selectTransactionsSection()) {
                    super.onBackPressed()
                }
            } else if (!selectTransactionsSection()) {
                super.onBackPressed()
            }
        }
    }

    private fun selectTransactionsSection(): Boolean {
        if (mCurrentSelection == ID_SECTION_TRANSACTIONS) {
            return false
        }
        selectSection(ID_SECTION_TRANSACTIONS)
        return true
    }

    internal fun onDrawerSectionSelected(identifier: Int) {
        selectSection(identifier)
        closeDrawer()
    }

    /**
     * Highlight a section in the drawer and load its fragment.
     * @param identifier of the section.
     */
    internal fun selectSection(identifier: Int) {
        mCurrentSelection = identifier
        loadSection(identifier)
    }

    private fun closeDrawer() {
        mDrawerLayout?.closeDrawer(GravityCompat.START)
    }

    /**
     * Set toolbar for this activity. Every section brings its own toolbar, so the toggle that
     * draws the drawer icon on it and opens the drawer from it is rebuilt on each one.
     * @param toolbar to set as main toolbar.
     */
    override fun setToolbar(toolbar: Toolbar) {
        val drawerLayout = mDrawerLayout ?: return
        val currentToggle = mDrawerToggle
        if (currentToggle != null) {
            drawerLayout.removeDrawerListener(currentToggle)
        }
        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.description_navigation_drawer_open, R.string.description_navigation_drawer_close
        )
        mDrawerToggle = toggle
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()
    }

    /**
     * Set the lock mode for the activity drawer.
     * @param lockMode to set to the navigation drawer.
     */
    override fun setDrawerLockMode(lockMode: Int) {
        mDrawerLayout?.setDrawerLockMode(lockMode)
    }

    override fun openDrawer() {
        mDrawerLayout?.openDrawer(GravityCompat.START)
    }

    /**
     * Callback when a drawer entry is tapped, a section, a tool, or one of the wallet list
     * entries the header shows in their place.
     * @param item tapped.
     * @return true if the entry should be highlighted, which is only right for a section.
     */
    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        val identifier = item.itemId
        if (item.groupId == GROUP_WALLETS) {
            if (identifier == ID_ACTION_NEW_WALLET) {
                startActivity(Intent(this, NewEditWalletActivity::class.java))
            } else if (identifier == ID_ACTION_MANAGE_WALLET) {
                startActivity(Intent(this, WalletListActivity::class.java))
            } else {
                val wallet = findWallet((identifier - ID_WALLET_FIRST).toLong())
                if (wallet != null) {
                    switchWallet(wallet)
                    return false
                }
            }
            showWalletList(false)
            closeDrawer()
            return false
        }
        selectSection(identifier)
        closeDrawer()
        return true
    }

    /**
     * Make a wallet the current one: the header shows it, the preference that every screen
     * filters by is written, and the drawer goes back to the sections and closes.
     * @param wallet to switch to.
     */
    private fun switchWallet(wallet: WalletAccount) {
        mCurrentWallet = wallet
        PreferenceManager.setCurrentWallet(this, wallet.id, wallet.name)
        bindHeader()
        buildWalletMenu()
        showWalletList(false)
        closeDrawer()
    }

    /**
     * Swap the sections for the wallet list, or back. The highlighted entry follows: the
     * current wallet while the list is shown, the current section otherwise.
     * @param show true for the wallet list.
     */
    private fun showWalletList(show: Boolean) {
        mWalletListShown = show
        mHeaderExpanded = show
        val navigationView = mNavigationView ?: return
        val menu = navigationView.menu
        menu.setGroupVisible(GROUP_SECTIONS, !show)
        menu.setGroupVisible(GROUP_SETTINGS, !show)
        menu.setGroupVisible(GROUP_WALLETS, show)
        if (show) {
            val wallet = mCurrentWallet
            if (wallet != null) {
                navigationView.setCheckedItem(walletItemId(wallet))
            }
        } else {
            navigationView.setCheckedItem(mCurrentSelection)
        }
    }

    /**
     * Load the fragment of the specified section inside the frame of the activity.
     */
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
        return String.format(Locale.ENGLISH, "MainActivity::drawer::%d", identifier)
    }

    private fun buildFragmentById(identifier: Int): Fragment {
        return when (identifier) {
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

    /**
     * When the official M3 modal navigation drawer is open, system bars match its `surfaceContainerLow`
     * container color; otherwise the Home Screen uses `segmentedListCanvasColor`.
     */
    override fun getColorBehindStatusBar(theme: ITheme): Int {
        if (mDrawerLayout?.isDrawerOpen(GravityCompat.START) == true) {
            return buildM3ColorScheme(this, theme).surfaceContainerLow.toArgb()
        }
        if (mCurrentFragment is TransactionMultiPanelViewPagerFragment) {
            return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
        }
        if (mCurrentFragment is TransactionMultiPanelViewPagerFragment) {
            return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
        }
        return super.getColorBehindStatusBar(theme)
    }

    override fun getColorBehindNavigationBar(theme: ITheme): Int {
        if (mDrawerLayout?.isDrawerOpen(GravityCompat.START) == true) {
            return theme.drawerBackgroundColor
        }
        if (mCurrentFragment is TransactionMultiPanelViewPagerFragment) {
            return segmentedListCanvasColor(buildM3ColorScheme(this, theme), theme.isDark).toArgb()
        }
        return super.getColorBehindNavigationBar(theme)
    }

    private val mBroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent != null) {
                val action = intent.getIntExtra(BackupHandlerIntentService.ACTION, 0)
                if (action == BackupHandlerIntentService.ACTION_RESTORE) {
                    supportLoaderManager.restartLoader(LOADER_WALLETS, null, this@MainActivity)
                }
            }
        }
        return super.getColorBehindNavigationBar(theme)
    }

    companion object {
        private const val SAVED_SELECTION = "MainActivity::current_selection"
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

        private val DRAWER_SECTION_GROUPS = listOf(
            DrawerSectionGroup(
                headerRes = null,
                items = listOf(
                    DrawerSectionItem(ID_SECTION_TRANSACTIONS, R.string.menu_transaction, R.drawable.ic_shopping_cart_24dp),
                    DrawerSectionItem(ID_SECTION_OVERVIEW, R.string.menu_overview, R.drawable.ic_equalizer_24dp),
                    DrawerSectionItem(ID_SECTION_CATEGORIES, R.string.menu_category, R.drawable.ic_table_large_24dp)
                )
            ),
            DrawerSectionGroup(
                headerRes = R.string.drawer_section_planning,
                items = listOf(
                    DrawerSectionItem(ID_SECTION_BUDGETS, R.string.menu_budget, R.drawable.ic_budget_24dp),
                    DrawerSectionItem(ID_SECTION_SAVINGS, R.string.menu_saving, R.drawable.ic_saving_24dp),
                    DrawerSectionItem(ID_SECTION_DEBTS, R.string.menu_debt, R.drawable.ic_debt_24dp),
                    DrawerSectionItem(ID_SECTION_RECURRENCES, R.string.menu_recurrences, R.drawable.ic_restore_24dp)
                )
            ),
            DrawerSectionGroup(
                headerRes = R.string.drawer_section_organize,
                items = listOf(
                    DrawerSectionItem(ID_SECTION_EVENTS, R.string.menu_event, R.drawable.ic_assistant_photo_24dp),
                    DrawerSectionItem(ID_SECTION_MODELS, R.string.menu_models, R.drawable.ic_bookmark_black_24dp),
                    DrawerSectionItem(ID_SECTION_PLACES, R.string.menu_place, R.drawable.ic_place_24dp),
                    DrawerSectionItem(ID_SECTION_PEOPLE, R.string.menu_people, R.drawable.ic_people_black_24dp)
                )
            )
        )

        private val SETTINGS_SECTION = DrawerSectionItem(
            ID_SECTION_SETTING,
            R.string.menu_setting,
            R.drawable.ic_settings_24dp
        )
    }
}
