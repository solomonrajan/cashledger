package com.oriondev.moneywallet.ui.activity

import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Looper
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
import com.oriondev.moneywallet.ui.view.drawer.LedgerBalancePolarity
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
 * which section opens, what back does, and the read-only wallet ledger and total summary.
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

        private fun runPending(activity: MainActivity) {
            activity.supportFragmentManager.executePendingTransactions()
        }

        /**
         * The wallets arrive through a cursor loader on a background thread and land on the main
         * looper, which the test drives by hand.
         */
        private fun awaitWallets(activity: MainActivity) {
            var i = 0
            while (i < 200 && !activity.walletsLoaded) {
                shadowOf(Looper.getMainLooper()).idle()
                sleep()
                i++
            }
            assertTrue("the wallets never loaded", activity.walletsLoaded)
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
        mFirstWallet = insertWallet("Cash", 0, 1000L, countInTotal = true, archived = false)
        mSecondWallet = insertWallet("Bank", 1, 2500L, countInTotal = true, archived = false)
    }

    @Test
    fun theFirstLaunchOpensTransactionsAndPopulatesReadOnlyLedger() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                assertEquals(mFirstWallet, PreferenceManager.getCurrentWallet())
                assertEquals(MainActivity.ID_SECTION_TRANSACTIONS, activity.currentSectionId)
                assertTrue(section(activity) is TransactionMultiPanelViewPagerFragment)
                val drawerView = drawer(activity)
                assertNotNull(drawerView)
                assertTrue(drawerView.isClickable)
                assertEquals(listOf("Cash", "Bank", activity.getString(R.string.total_wallet_name)), activity.drawerWallets.map { it.name })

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
                assertEquals(mSecondWallet, PreferenceManager.getCurrentWallet())
                val txFragment = section(activity) as? TransactionMultiPanelViewPagerFragment
                assertNotNull(txFragment)
                txFragment?.let { awaitSectionTitle(it, "Bank") }
            }
        }
    }

    @Test
    fun anEmptyLedgerShowsNoWalletsAndNoTotal() {
        for (id in longArrayOf(mFirstWallet, mSecondWallet)) {
            mResolver.delete(ContentUris.withAppendedId(DataContentProvider.CONTENT_WALLETS, id), null, null)
        }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                assertEquals(PreferenceManager.NO_CURRENT_WALLET, PreferenceManager.getCurrentWallet())
                assertTrue(activity.drawerWallets.isEmpty())
            }
        }
    }

    @Test
    fun aReloadRebuildsTheWalletLedgerRowsInsteadOfStackingThem() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                assertEquals(3, activity.drawerWallets.size)
                // a restore from backup asks the drawer to load the wallets again
                val restored = Intent(LocalAction.ACTION_BACKUP_SERVICE_FINISHED)
                    .putExtra(BackupHandlerIntentService.ACTION, BackupHandlerIntentService.ACTION_RESTORE)
                LocalBroadcastManager.getInstance(activity).sendBroadcast(restored)
                activity.walletsLoaded = false
                awaitWallets(activity)
                assertEquals(3, activity.drawerWallets.size)
            }
        }
    }

    @Test
    fun aPreferenceNamingNoListedWalletIsLeftAlone() {
        PreferenceManager.setCurrentWallet(ApplicationProvider.getApplicationContext(), 999L)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                assertEquals(999L, PreferenceManager.getCurrentWallet())
                assertEquals(3, activity.drawerWallets.size)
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
    fun pickingAWalletFromHomeNamesItInTheToolbarBeforeItsLoaderLands() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                val txFragment = section(activity) as? TransactionMultiPanelViewPagerFragment
                assertNotNull(txFragment)
                val fragment = txFragment ?: return@onActivity
                awaitSectionTitle(fragment, "Cash")
                PreferenceManager.setCurrentWallet(activity, mSecondWallet, "Bank")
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
                PreferenceManager.setCurrentWallet(activity, mSecondWallet, "Bank")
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
    fun theTotalEntryComesAfterTheWalletsInTheLedger() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                val total = activity.drawerWallets.lastOrNull()
                assertNotNull(total)
                assertTrue(total?.isTotalWallet == true)
                assertEquals(PreferenceManager.TOTAL_WALLET_ID, total?.id)
                assertEquals(activity.getString(R.string.total_wallet_name), total?.name)
                val expectedTotal = MoneyFormatter.getInstance().getNotTintedString(Money("EUR", 3500L))
                assertEquals(expectedTotal, total?.formattedMoney)
                assertEquals(LedgerBalancePolarity.POSITIVE, total?.balancePolarity)
            }
        }
    }

    @Test
    fun walletLedgerTracksPositiveNegativeAndZeroPolarity() {
        insertWallet("DebtCard", 2, -6000L, countInTotal = true, archived = false)
        insertWallet("EmptyJar", 3, 0L, countInTotal = true, archived = false)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                val byName = activity.drawerWallets.associateBy { it.name }
                assertEquals(LedgerBalancePolarity.POSITIVE, byName["Cash"]?.balancePolarity)
                assertEquals(LedgerBalancePolarity.NEGATIVE, byName["DebtCard"]?.balancePolarity)
                assertEquals(LedgerBalancePolarity.ZERO, byName["EmptyJar"]?.balancePolarity)
                assertEquals(
                    LedgerBalancePolarity.NEGATIVE,
                    byName[activity.getString(R.string.total_wallet_name)]?.balancePolarity
                )
            }
        }
    }

    @Test
    fun anArchivedWalletStaysOutOfTheListAndInTheTotalAndAnExcludedOneStaysOutOfTotal() {
        insertWallet("Old", 2, 50000L, countInTotal = true, archived = true)
        insertWallet("Side", 3, 70000L, countInTotal = false, archived = false)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                val wallets = activity.drawerWallets
                assertNull(wallets.firstOrNull { it.name == "Old" })
                assertNotNull(wallets.firstOrNull { it.name == "Side" })
                val expected = MoneyFormatter.getInstance().getNotTintedString(Money("EUR", 53500L))
                val totalItem = wallets.firstOrNull { it.isTotalWallet }
                assertNotNull(totalItem)
                assertEquals(expected, totalItem?.formattedMoney)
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
