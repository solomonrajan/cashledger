package com.oriondev.moneywallet.ui.activity

import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Looper
import android.view.View
import androidx.appcompat.widget.Toolbar
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.ComposeView
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.broadcast.LocalAction
import com.oriondev.moneywallet.model.Money
import com.oriondev.moneywallet.service.BackupHandlerIntentService
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.database.TestDatabases
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.fragment.multipanel.CategoryMultiPanelViewPagerFragment
import com.oriondev.moneywallet.ui.fragment.multipanel.TransactionMultiPanelViewPagerFragment
import com.oriondev.moneywallet.ui.fragment.singlepanel.OverviewSinglePanelFragment
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import com.oriondev.moneywallet.utils.MoneyFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/**
 * Drives the main screen's Compose Material 3 drawer on the JVM against the real content provider:
 * which section opens, what back does, and which wallet the header and the preference end up on.
 */
@RunWith(RobolectricTestRunner::class)
class MainActivityTest {

    companion object {
        private const val ICON = "{\"type\":\"color\",\"color\":\"#000000\",\"name\":\"T\"}"

        private fun drawer(activity: MainActivity): ComposeView {
            return activity.findViewById(R.id.navigation_view)
        }

        private fun section(activity: MainActivity): Fragment? {
            return activity.supportFragmentManager.findFragmentById(R.id.fragment_container)
        }

        private fun headerName(activity: MainActivity): String {
            return activity.currentWalletName
        }

        private fun runPending(activity: MainActivity) {
            activity.supportFragmentManager.executePendingTransactions()
        }

        /**
         * The wallets arrive through a cursor loader on a background thread and land on the main
         * looper, which the test drives by hand.
         */
        private fun awaitWallets(activity: MainActivity) {
            var i = 0
            while (i < 200 && headerName(activity).isEmpty()) {
                shadowOf(Looper.getMainLooper()).idle()
                sleep()
                i++
            }
            assertFalse("the wallets never loaded", headerName(activity).isEmpty())
        }

        private fun awaitTitle(toolbar: Toolbar, title: String) {
            var i = 0
            while (i < 200 && title != toolbar.title?.toString()) {
                shadowOf(Looper.getMainLooper()).idle()
                sleep()
                i++
            }
            assertEquals(title, toolbar.title?.toString().orEmpty())
        }

        private fun awaitSectionTitle(fragment: TransactionMultiPanelViewPagerFragment, title: String) {
            var i = 0
            while (i < 200 && title != fragment.currentTitle) {
                shadowOf(Looper.getMainLooper()).idle()
                sleep()
                i++
            }
            assertEquals(title, fragment.currentTitle)
        }

        private fun sleep() {
            try {
                Thread.sleep(25)
            } catch (e: InterruptedException) {
                throw AssertionError(e)
            }
        }
    }

    private lateinit var mResolver: ContentResolver
    private var mFirstWallet: Long = 0L
    private var mSecondWallet: Long = 0L

    @Before
    fun setUp() {
        val context: Context = ApplicationProvider.getApplicationContext()
        TestDatabases.useFreshDatabase(context)
        mResolver = context.contentResolver
        PreferenceManager.setCurrentWallet(context, PreferenceManager.NO_CURRENT_WALLET)
        // named against their order, so a list sorted by name instead of by index shows
        mFirstWallet = insertWallet("Cash", 0, 0L, countInTotal = true, archived = false)
        mSecondWallet = insertWallet("Bank", 1, 0L, countInTotal = true, archived = false)
    }

    @Test
    fun theFirstLaunchOpensTransactionsOnTheFirstWallet() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                assertEquals(mFirstWallet, PreferenceManager.getCurrentWallet())
                assertEquals("Cash", headerName(activity))
                assertEquals(MainActivity.ID_SECTION_TRANSACTIONS, activity.currentSectionId)
                assertTrue(section(activity) is TransactionMultiPanelViewPagerFragment)
                val drawerView = drawer(activity)
                assertNotNull(drawerView)
                assertTrue(drawerView.isClickable)

                val layout = activity.findViewById<DrawerLayout>(R.id.drawer_layout)
                layout.openDrawer(GravityCompat.START, false)
                val theme = ThemeEngine.getTheme()
                val expectedDrawerSurface = buildM3ColorScheme(activity, theme).surfaceContainerLow.toArgb()
                assertEquals(expectedDrawerSurface, activity.resolveColorBehindStatusBar(theme))
                assertEquals(expectedDrawerSurface, activity.resolveColorBehindNavigationBar(theme))
                layout.closeDrawer(GravityCompat.START, false)

                val expectedHomeCanvas = segmentedListCanvasColor(buildM3ColorScheme(activity, theme), theme.isDark).toArgb()
                assertEquals(expectedHomeCanvas, activity.resolveColorBehindStatusBar(theme))
                assertEquals(expectedHomeCanvas, activity.resolveColorBehindNavigationBar(theme))
            }
        }
    }

    @Test
    fun theMainScreenInflatesItsComposeTransactionsView() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                val sectionView = section(activity)?.view
                assertTrue(sectionView is ComposeView)
            }
        }
    }

    @Test
    fun aLaunchOpensOnTheWalletThePreferenceNames() {
        PreferenceManager.setCurrentWallet(ApplicationProvider.getApplicationContext(), mSecondWallet)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                assertEquals("Bank", headerName(activity))
                assertEquals(mSecondWallet, PreferenceManager.getCurrentWallet())
            }
        }
    }

    @Test
    fun anEmptyLedgerShowsNoWalletAndOffersOnlyTheTwoActions() {
        for (id in longArrayOf(mFirstWallet, mSecondWallet)) {
            mResolver.delete(ContentUris.withAppendedId(DataContentProvider.CONTENT_WALLETS, id), null, null)
        }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                assertEquals(activity.getString(R.string.msg_no_wallet_found), headerName(activity))
                assertEquals(PreferenceManager.NO_CURRENT_WALLET, PreferenceManager.getCurrentWallet())
                assertTrue(activity.drawerWallets.isEmpty())
                activity.toggleWalletList()
                assertTrue(activity.isWalletListVisible)
            }
        }
    }

    @Test
    fun aReloadRebuildsTheWalletRowsInsteadOfStackingThem() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                assertEquals(3, activity.drawerWallets.size)
                // a restore from backup asks the drawer to load the wallets again
                val restored = Intent(LocalAction.ACTION_BACKUP_SERVICE_FINISHED)
                    .putExtra(BackupHandlerIntentService.ACTION, BackupHandlerIntentService.ACTION_RESTORE)
                LocalBroadcastManager.getInstance(activity).sendBroadcast(restored)
                activity.currentWalletName = ""
                awaitWallets(activity)
                assertEquals(3, activity.drawerWallets.size)
                assertFalse(activity.isWalletListVisible)
                assertEquals("Cash", headerName(activity))
            }
        }
    }

    @Test
    fun aPreferenceNamingNoListedWalletShowsTheFirstAndIsLeftAlone() {
        PreferenceManager.setCurrentWallet(ApplicationProvider.getApplicationContext(), 999L)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                assertEquals("Cash", headerName(activity))
                assertEquals(999L, PreferenceManager.getCurrentWallet())
            }
        }
    }

    @Test
    fun aSectionTapLoadsItsFragmentAndBackReturnsToTransactions() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.onDrawerSectionSelected(MainActivity.ID_SECTION_CATEGORIES)
                runPending(activity)
                assertTrue(section(activity) is CategoryMultiPanelViewPagerFragment)
                activity.onBackPressed()
                runPending(activity)
                assertTrue(section(activity) is TransactionMultiPanelViewPagerFragment)
                assertEquals(MainActivity.ID_SECTION_TRANSACTIONS, activity.currentSectionId)
                assertFalse(activity.isFinishing)
                activity.onBackPressed()
                assertTrue(activity.isFinishing)
            }
        }
    }

    @Test
    fun backClosesAnOpenDrawerAndLeavesTheSectionAlone() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.onDrawerSectionSelected(MainActivity.ID_SECTION_CATEGORIES)
                runPending(activity)
                val layout = activity.findViewById<DrawerLayout>(R.id.drawer_layout)
                layout.openDrawer(GravityCompat.START, false)
                assertTrue(layout.isDrawerOpen(GravityCompat.START))
                activity.onBackPressed()
                runPending(activity)
                assertTrue(section(activity) is CategoryMultiPanelViewPagerFragment)
                assertEquals(MainActivity.ID_SECTION_CATEGORIES, activity.currentSectionId)
                assertFalse(activity.isFinishing)
            }
        }
    }

    @Test
    fun theSectionSurvivesARecreate() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.onDrawerSectionSelected(MainActivity.ID_SECTION_CATEGORIES)
                runPending(activity)
            }
            scenario.recreate()
            scenario.onActivity { activity ->
                runPending(activity)
                assertTrue(section(activity) is CategoryMultiPanelViewPagerFragment)
                assertEquals(MainActivity.ID_SECTION_CATEGORIES, activity.currentSectionId)
            }
        }
    }

    @Test
    fun pickingAWalletFromTheListMovesTheHeaderAndThePreference() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                activity.toggleWalletList()
                assertTrue(activity.isWalletListVisible)
                assertTrue(activity.selectWalletById(mSecondWallet))
                assertEquals(mSecondWallet, PreferenceManager.getCurrentWallet())
                assertEquals("Bank", headerName(activity))
                assertFalse(activity.isWalletListVisible)
                assertEquals(MainActivity.ID_SECTION_TRANSACTIONS, activity.currentSectionId)
                activity.toggleWalletList()
                assertTrue(activity.isWalletListVisible)
            }
        }
    }

    @Test
    fun externalWalletChangeSyncsDrawerHeader() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                assertEquals("Cash", headerName(activity))
                PreferenceManager.setCurrentWallet(activity, mSecondWallet, "Bank")
                shadowOf(Looper.getMainLooper()).idle()
                assertEquals("Bank", headerName(activity))
            }
        }
    }

    @Test
    fun pickingAWalletNamesItInTheToolbarBeforeItsLoaderLands() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                val txFragment = section(activity) as? TransactionMultiPanelViewPagerFragment
                assertNotNull(txFragment)
                val fragment = txFragment ?: return@onActivity
                awaitSectionTitle(fragment, "Cash")
                activity.toggleWalletList()
                shadowOf(Looper.getMainLooper()).idle()
                assertTrue(activity.selectWalletById(mSecondWallet))
                shadowOf(Looper.getMainLooper()).idle()
                assertEquals("Bank", fragment.currentTitle)
                awaitSectionTitle(fragment, "Bank")
                for (i in 0 until 20) {
                    shadowOf(Looper.getMainLooper()).idle()
                    sleep()
                }
                assertEquals("Bank", fragment.currentTitle)
                val values = ContentValues()
                values.put(Contract.Wallet.NAME, "Savings")
                mResolver.update(ContentUris.withAppendedId(DataContentProvider.CONTENT_WALLETS, mSecondWallet), values, null, null)
                awaitSectionTitle(fragment, "Savings")
            }
        }
    }

    @Test
    fun pickingAWalletNamesItInTheOverviewToolbarBeforeItsLoaderLands() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                activity.onDrawerSectionSelected(MainActivity.ID_SECTION_OVERVIEW)
                runPending(activity)
                assertTrue(section(activity) is OverviewSinglePanelFragment)
                val secView = section(activity)?.requireView()
                assertNotNull(secView)
                val toolbar = secView?.findViewById<Toolbar>(R.id.primary_toolbar)
                assertNotNull(toolbar)
                toolbar?.let { awaitTitle(it, "Cash") }
                activity.toggleWalletList()
                shadowOf(Looper.getMainLooper()).idle()
                assertTrue(activity.selectWalletById(mSecondWallet))
                shadowOf(Looper.getMainLooper()).idle()
                assertEquals("Bank", toolbar?.title?.toString().orEmpty())
                toolbar?.let { awaitTitle(it, "Bank") }
                for (i in 0 until 20) {
                    shadowOf(Looper.getMainLooper()).idle()
                    sleep()
                }
                assertEquals("Bank", toolbar?.title?.toString().orEmpty())
                val values = ContentValues()
                values.put(Contract.Wallet.NAME, "Savings")
                mResolver.update(ContentUris.withAppendedId(DataContentProvider.CONTENT_WALLETS, mSecondWallet), values, null, null)
                toolbar?.let { awaitTitle(it, "Savings") }
            }
        }
    }

    @Test
    fun aRowNamingAWalletThatIsGoneIsIgnored() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                activity.toggleWalletList()
                assertFalse(activity.selectWalletById(999L))
                assertEquals(mFirstWallet, PreferenceManager.getCurrentWallet())
                assertEquals("Cash", headerName(activity))
            }
        }
    }

    @Test
    fun theTotalEntryComesAfterTheWalletsAndIsItsOwnCurrentWallet() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                val total = activity.drawerWallets.lastOrNull()
                assertNotNull(total)
                assertTrue(total?.isTotalWallet == true)
                assertEquals(PreferenceManager.TOTAL_WALLET_ID, total?.id)
                assertEquals(activity.getString(R.string.total_wallet_name), total?.name)
                assertTrue(activity.selectWalletById(PreferenceManager.TOTAL_WALLET_ID))
                assertEquals(PreferenceManager.TOTAL_WALLET_ID, PreferenceManager.getCurrentWallet())
                assertEquals(activity.getString(R.string.total_wallet_name), headerName(activity))
            }
        }
    }

    @Test
    fun anArchivedWalletStaysOutOfTheListAndInTheTotalAndAnExcludedOneStaysOut() {
        insertWallet("Old", 2, 50000L, countInTotal = true, archived = true)
        insertWallet("Side", 3, 70000L, countInTotal = false, archived = false)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                val wallets = activity.drawerWallets
                assertNull(wallets.firstOrNull { it.name == "Old" })
                assertNotNull(wallets.firstOrNull { it.name == "Side" })
                val expected = MoneyFormatter.getInstance().getNotTintedString(Money("EUR", 50000L))
                val totalItem = wallets.firstOrNull { it.isTotalWallet }
                assertNotNull(totalItem)
                assertEquals(expected, totalItem?.formattedMoney)
                assertTrue(activity.selectWalletById(PreferenceManager.TOTAL_WALLET_ID))
                assertEquals(expected, activity.currentWalletMoney)
            }
        }
    }

    @Test
    fun noWalletCountingInTheTotalMeansNoTotalEntry() {
        val values = ContentValues()
        values.put(Contract.Wallet.COUNT_IN_TOTAL, false)
        for (id in longArrayOf(mFirstWallet, mSecondWallet)) {
            mResolver.update(ContentUris.withAppendedId(DataContentProvider.CONTENT_WALLETS, id), values, null, null)
        }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                assertTrue(activity.drawerWallets.none { it.isTotalWallet })
            }
        }
    }

    @Test
    fun newWalletOpensTheEditorAndPutsTheSectionsBack() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                activity.toggleWalletList()
                assertTrue(activity.isWalletListVisible)
                activity.openNewWallet()
                val next: Intent? = shadowOf(activity).nextStartedActivity
                assertNotNull(next)
                assertEquals(NewEditWalletActivity::class.java.name, next?.component?.className)
                assertFalse(activity.isWalletListVisible)
                assertEquals(MainActivity.ID_SECTION_TRANSACTIONS, activity.currentSectionId)
            }
        }
    }

    @Test
    fun togglingHeaderBackToSectionsLeavesWalletListHidden() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                assertFalse(activity.isWalletListVisible)
                activity.toggleWalletList()
                assertTrue(activity.isWalletListVisible)
                activity.toggleWalletList()
                assertFalse(activity.isWalletListVisible)
            }
        }
    }

    private fun insertWallet(name: String, index: Int, startMoney: Long, countInTotal: Boolean, archived: Boolean): Long {
        val values = ContentValues()
        values.put(Contract.Wallet.NAME, name)
        values.put(Contract.Wallet.ICON, ICON)
        values.put(Contract.Wallet.CURRENCY, "EUR")
        values.put(Contract.Wallet.START_MONEY, startMoney)
        values.put(Contract.Wallet.COUNT_IN_TOTAL, countInTotal)
        values.put(Contract.Wallet.ARCHIVED, archived)
        values.put(Contract.Wallet.INDEX, index)
        val uri = mResolver.insert(DataContentProvider.CONTENT_WALLETS, values)
        return if (uri != null) ContentUris.parseId(uri) else -1L
    }
}
