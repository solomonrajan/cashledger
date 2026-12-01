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

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.Cursor
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.widget.Toolbar
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.broadcast.LocalAction
import com.oriondev.moneywallet.model.Money
import com.oriondev.moneywallet.model.VectorIcon
import com.oriondev.moneywallet.model.WalletAccount
import com.oriondev.moneywallet.service.BackupHandlerIntentService
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.preference.CurrentWalletController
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
import com.oriondev.moneywallet.ui.theme.CashLedgerTheme
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.view.drawer.DrawerSectionItem
import com.oriondev.moneywallet.ui.view.drawer.DrawerWalletItem
import com.oriondev.moneywallet.ui.view.drawer.NavigationDrawerSheet
import com.oriondev.moneywallet.ui.view.theme.ITheme
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.IconLoader
import com.oriondev.moneywallet.utils.MoneyFormatter
import java.util.Locale
import kotlin.math.min

class MainActivity : BaseActivity(),
    DrawerController,
    CurrentWalletController,
    LoaderManager.LoaderCallbacks<Cursor> {

    private val mMoneyFormatter: MoneyFormatter = MoneyFormatter.getInstance()
    private val mWallets: MutableList<WalletAccount> = ArrayList()

    private var mDrawerLayout: DrawerLayout? = null
    private var mDrawerToggle: ActionBarDrawerToggle? = null
    private var mCurrentWalletObserver: BroadcastReceiver? = null

    private var mHeaderWalletName by mutableStateOf("")
    private var mHeaderWalletMoney by mutableStateOf("")
    private var mDrawerWallets by mutableStateOf<List<DrawerWalletItem>>(emptyList())
    private var mCurrentWalletId by mutableLongStateOf(PreferenceManager.NO_CURRENT_WALLET)
    private var mWalletListShown by mutableStateOf(false)
    private var mCurrentSelection by mutableIntStateOf(ID_SECTION_TRANSACTIONS)
    private var mDrawerTheme by mutableStateOf(ThemeEngine.getTheme())

    var currentWalletName: String
        get() = mHeaderWalletName
        internal set(value) {
            mHeaderWalletName = value
        }

    val currentWalletMoney: String
        get() = mHeaderWalletMoney

    internal val currentSectionId: Int
        get() = mCurrentSelection

    internal val isWalletListVisible: Boolean
        get() = mWalletListShown

    internal val drawerWallets: List<DrawerWalletItem>
        get() = mDrawerWallets

    private var mCurrentWallet: WalletAccount? = null
    private var mCurrentFragment: Fragment? = null
    private var mCursor: Cursor? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initializeUi()
        loadUi(savedInstanceState)
        registerReceivers()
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

        val drawerComposeView = ComposeView(this).apply {
            id = R.id.navigation_view
            isClickable = true
            layoutParams = DrawerLayout.LayoutParams(
                drawerWidthPx,
                DrawerLayout.LayoutParams.MATCH_PARENT,
                GravityCompat.START
            )
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                CashLedgerTheme(theme = mDrawerTheme) {
                    val activeWalletItem = mDrawerWallets.firstOrNull { it.id == mCurrentWalletId }
                    NavigationDrawerSheet(
                        walletName = mHeaderWalletName,
                        walletMoney = mHeaderWalletMoney,
                        activeWallet = activeWalletItem,
                        isTotalWallet = mCurrentWalletId == PreferenceManager.TOTAL_WALLET_ID,
                        isWalletListShown = mWalletListShown,
                        selectedSectionId = mCurrentSelection,
                        sections = DRAWER_SECTIONS,
                        settingsSection = SETTINGS_SECTION,
                        wallets = mDrawerWallets,
                        theme = mDrawerTheme,
                        onHeaderClick = { toggleWalletList() },
                        onSelectSection = { sectionId -> onDrawerSectionSelected(sectionId) },
                        onSelectWallet = { walletId -> selectWalletById(walletId) },
                        onNewWalletClick = { openNewWallet() },
                        onManageWalletsClick = { openManageWallets() }
                    )
                }
            }
        }
        drawerLayout.addView(drawerComposeView)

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

    private fun registerReceivers() {
        val filter = IntentFilter(LocalAction.ACTION_BACKUP_SERVICE_FINISHED)
        LocalBroadcastManager.getInstance(this).registerReceiver(mBroadcastReceiver, filter)
        mCurrentWalletObserver = PreferenceManager.registerCurrentWalletObserver(this, this)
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

    internal fun toggleWalletList() {
        showWalletList(!mWalletListShown)
    }

    private fun showWalletList(show: Boolean) {
        mWalletListShown = show
    }

    internal fun selectWalletById(walletId: Long): Boolean {
        val wallet = findWallet(walletId) ?: return false
        switchWallet(wallet)
        return true
    }

    internal fun openNewWallet() {
        startActivity(Intent(this, NewEditWalletActivity::class.java))
        showWalletList(false)
        closeDrawer()
    }

    internal fun openManageWallets() {
        startActivity(Intent(this, WalletListActivity::class.java))
        showWalletList(false)
        closeDrawer()
    }

    private fun closeDrawer() {
        mDrawerLayout?.closeDrawer(GravityCompat.START)
    }

    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager.getInstance(this).unregisterReceiver(mBroadcastReceiver)
        mCurrentWalletObserver?.let {
            PreferenceManager.unregisterCurrentWalletObserver(this, it)
        }
        mCurrentWalletObserver = null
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
     * Make a wallet the current one: the header shows it, the preference that every screen
     * filters by is written, and the drawer goes back to the sections and closes.
     */
    private fun switchWallet(wallet: WalletAccount) {
        mCurrentWallet = wallet
        mCurrentWalletId = wallet.id
        PreferenceManager.setCurrentWallet(this, wallet.id, wallet.name)
        bindHeader()
        showWalletList(false)
        closeDrawer()
    }

    override fun onCurrentWalletChanged(walletId: Long) {
        val wallet = findWallet(walletId) ?: return
        mCurrentWallet = wallet
        mCurrentWalletId = wallet.id
        bindHeader()
    }

    /**
     * Load the fragment of the specified section inside the frame of the activity.
     * If the fragment is already in the stack of the fragment manager this method will
     * reuse it without spending time in recreating a new one.
     * @param identifier of the section.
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
     * Query content resolver to retrieve all wallets from the database.
     */
    override fun onCreateLoader(id: Int, args: Bundle?): Loader<Cursor> {
        val projection = arrayOf(
            Contract.Wallet.ID,
            Contract.Wallet.NAME,
            Contract.Wallet.ICON,
            Contract.Wallet.COUNT_IN_TOTAL,
            Contract.Wallet.CURRENCY,
            Contract.Wallet.START_MONEY,
            Contract.Wallet.TOTAL_MONEY,
            Contract.Wallet.ARCHIVED
        )
        val uri = DataContentProvider.CONTENT_WALLETS
        val sortOrder = Contract.Wallet.INDEX + " ASC, " + Contract.Wallet.NAME + " ASC"
        return CursorLoader(this, uri, projection, null, null, sortOrder)
    }

    override fun onLoadFinished(loader: Loader<Cursor>, cursor: Cursor?) {
        mCursor = cursor
        mWallets.clear()
        val total = Money()
        if (cursor != null) {
            val indexWalletId = cursor.getColumnIndexOrThrow(Contract.Wallet.ID)
            val indexWalletName = cursor.getColumnIndexOrThrow(Contract.Wallet.NAME)
            val indexWalletIcon = cursor.getColumnIndexOrThrow(Contract.Wallet.ICON)
            val indexCurrency = cursor.getColumnIndexOrThrow(Contract.Wallet.CURRENCY)
            val indexWalletInitial = cursor.getColumnIndexOrThrow(Contract.Wallet.START_MONEY)
            val indexWalletTotal = cursor.getColumnIndexOrThrow(Contract.Wallet.TOTAL_MONEY)
            val indexWalletArchived = cursor.getColumnIndexOrThrow(Contract.Wallet.ARCHIVED)
            val indexInTotal = cursor.getColumnIndexOrThrow(Contract.Wallet.COUNT_IN_TOTAL)
            for (i in 0 until cursor.count) {
                cursor.moveToPosition(i)
                val currency = cursor.getString(indexCurrency)
                val money = cursor.getLong(indexWalletInitial) + cursor.getLong(indexWalletTotal)
                if (cursor.getInt(indexWalletArchived) == 0) {
                    mWallets.add(
                        WalletAccount(
                            cursor.getLong(indexWalletId),
                            cursor.getString(indexWalletName),
                            IconLoader.parse(cursor.getString(indexWalletIcon)),
                            Money(currency, money)
                        )
                    )
                }
                // an archived wallet stays out of the list but still counts toward the total
                if (cursor.getInt(indexInTotal) == 1) {
                    total.addMoney(currency, money)
                }
            }
        }
        if (mWallets.isNotEmpty() && total.numberOfCurrencies > 0) {
            val name = getString(R.string.total_wallet_name)
            mWallets.add(
                WalletAccount(
                    PreferenceManager.TOTAL_WALLET_ID,
                    name,
                    VectorIcon("ic_cash_multiple_24dp"),
                    total
                )
            )
        }
        val currentWalletId = PreferenceManager.getCurrentWallet()
        mCurrentWallet = findWallet(currentWalletId)
        if (mCurrentWallet == null && mWallets.isNotEmpty()) {
            // the header falls back to the first wallet. Only when no wallet has ever been chosen
            // is that choice written as the current one, which also broadcasts the change
            mCurrentWallet = mWallets[0]
            val wallet = mCurrentWallet
            if (currentWalletId == PreferenceManager.NO_CURRENT_WALLET && wallet != null) {
                PreferenceManager.setCurrentWallet(this, wallet.id, wallet.name)
            }
        }
        mCurrentWalletId = mCurrentWallet?.id ?: PreferenceManager.NO_CURRENT_WALLET
        rebuildDrawerWallets()
        bindHeader()
    }

    private fun findWallet(id: Long): WalletAccount? {
        for (wallet in mWallets) {
            if (wallet.id == id) {
                return wallet
            }
        }
        return null
    }

    private fun rebuildDrawerWallets() {
        mDrawerWallets = mWallets.map { wallet ->
            DrawerWalletItem(
                id = wallet.id,
                name = wallet.name,
                icon = wallet.icon,
                formattedMoney = mMoneyFormatter.getNotTintedString(wallet.money),
                isTotalWallet = wallet.id == PreferenceManager.TOTAL_WALLET_ID
            )
        }
    }

    private fun bindHeader() {
        val currentWallet = mCurrentWallet
        if (currentWallet != null) {
            mHeaderWalletName = currentWallet.name
            mHeaderWalletMoney = mMoneyFormatter.getNotTintedString(currentWallet.money)
        } else {
            mHeaderWalletName = getString(R.string.msg_no_wallet_found)
            mHeaderWalletMoney = getString(R.string.msg_add_one_wallet)
        }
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
        return super.getColorBehindStatusBar(theme)
    }

    override fun getColorBehindNavigationBar(theme: ITheme): Int {
        if (mDrawerLayout?.isDrawerOpen(GravityCompat.START) == true) {
            return buildM3ColorScheme(this, theme).surfaceContainerLow.toArgb()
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

        private val DRAWER_SECTIONS = listOf(
            DrawerSectionItem(ID_SECTION_TRANSACTIONS, R.string.menu_transaction, R.drawable.ic_shopping_cart_24dp),
            DrawerSectionItem(ID_SECTION_CATEGORIES, R.string.menu_category, R.drawable.ic_table_large_24dp),
            DrawerSectionItem(ID_SECTION_OVERVIEW, R.string.menu_overview, R.drawable.ic_equalizer_24dp),
            DrawerSectionItem(ID_SECTION_DEBTS, R.string.menu_debt, R.drawable.ic_debt_24dp),
            DrawerSectionItem(ID_SECTION_BUDGETS, R.string.menu_budget, R.drawable.ic_budget_24dp),
            DrawerSectionItem(ID_SECTION_SAVINGS, R.string.menu_saving, R.drawable.ic_saving_24dp),
            DrawerSectionItem(ID_SECTION_EVENTS, R.string.menu_event, R.drawable.ic_assistant_photo_24dp),
            DrawerSectionItem(ID_SECTION_RECURRENCES, R.string.menu_recurrences, R.drawable.ic_restore_24dp),
            DrawerSectionItem(ID_SECTION_MODELS, R.string.menu_models, R.drawable.ic_bookmark_black_24dp),
            DrawerSectionItem(ID_SECTION_PLACES, R.string.menu_place, R.drawable.ic_place_24dp),
            DrawerSectionItem(ID_SECTION_PEOPLE, R.string.menu_people, R.drawable.ic_people_black_24dp)
        )

        private val SETTINGS_SECTION = DrawerSectionItem(
            ID_SECTION_SETTING,
            R.string.menu_setting,
            R.drawable.ic_settings_24dp
        )
    }
}
