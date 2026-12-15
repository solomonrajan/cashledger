package com.oriondev.moneywallet.ui.activity

import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.os.Looper
import androidx.appcompat.widget.Toolbar
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.oriondev.moneywallet.R
import com.oriondev.moneywallet.storage.database.Contract
import com.oriondev.moneywallet.storage.database.DataContentProvider
import com.oriondev.moneywallet.storage.database.TestDatabases
import com.oriondev.moneywallet.storage.preference.PreferenceManager
import com.oriondev.moneywallet.ui.fragment.multipanel.CategoryMultiPanelViewPagerFragment
import com.oriondev.moneywallet.ui.fragment.multipanel.TransactionMultiPanelViewPagerFragment
import com.oriondev.moneywallet.ui.fragment.singlepanel.InsightsHubFragment
import com.oriondev.moneywallet.ui.fragment.singlepanel.OverviewDashboardFragment
import com.oriondev.moneywallet.ui.fragment.singlepanel.OverviewSinglePanelFragment
import com.oriondev.moneywallet.ui.theme.buildM3ColorScheme
import com.oriondev.moneywallet.ui.theme.segmentedListCanvasColor
import com.oriondev.moneywallet.ui.view.theme.ThemeEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/**
 * Drives the main screen's Compose Material 3 bottom navigation, Overview dashboard,
 * Activity transactions, Insights hub, and toolbar wallet sync against the real content provider.
 */
@RunWith(RobolectricTestRunner::class)
class MainActivityTest {

    companion object {
        private const val ICON = "{\"type\":\"color\",\"color\":\"#000000\",\"name\":\"T\"}"

        private fun section(activity: MainActivity): Fragment? {
            return activity.supportFragmentManager.findFragmentById(R.id.fragment_container)
        }

        private fun runPending(activity: MainActivity) {
            activity.supportFragmentManager.executePendingTransactions()
        }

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

        private fun awaitOverviewTitle(fragment: OverviewSinglePanelFragment, title: String) {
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
        mFirstWallet = insertWallet("Cash", 0, 1000L, countInTotal = true, archived = false)
        mSecondWallet = insertWallet("Bank", 1, 2500L, countInTotal = true, archived = false)
    }

    @Test
    fun theFirstLaunchOpensOverviewAndShowsBottomNavigationBar() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                assertEquals(mFirstWallet, PreferenceManager.getCurrentWallet())
                assertEquals(MainActivity.ID_SECTION_DASHBOARD, activity.currentSectionId)
                assertTrue(section(activity) is OverviewDashboardFragment)
                assertTrue(activity.isBottomBarVisible)

                val theme = ThemeEngine.getTheme()
                val scheme = buildM3ColorScheme(activity, theme)
                assertEquals(scheme.background.toArgb(), activity.resolveColorBehindStatusBar(theme))
                assertEquals(scheme.surfaceContainer.toArgb(), activity.resolveColorBehindNavigationBar(theme))

                activity.selectSection(MainActivity.ID_SECTION_TRANSACTIONS)
                runPending(activity)
                val expectedHomeCanvas = segmentedListCanvasColor(scheme, theme.isDark).toArgb()
                assertEquals(expectedHomeCanvas, activity.resolveColorBehindStatusBar(theme))
            }
        }
    }

    @Test
    fun theMainScreenInflatesItsComposeOverviewAndActivityViews() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                assertTrue(section(activity)?.view is ComposeView)
                activity.selectSection(MainActivity.ID_SECTION_TRANSACTIONS)
                runPending(activity)
                assertTrue(section(activity) is TransactionMultiPanelViewPagerFragment)
                assertTrue(section(activity)?.view is ComposeView)
                activity.selectSection(MainActivity.ID_SECTION_INSIGHTS)
                runPending(activity)
                assertTrue(section(activity) is InsightsHubFragment)
                assertTrue(section(activity)?.view is ComposeView)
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
                activity.selectSection(MainActivity.ID_SECTION_TRANSACTIONS)
                runPending(activity)
                val txFragment = section(activity) as? TransactionMultiPanelViewPagerFragment
                assertNotNull(txFragment)
                txFragment?.let { awaitSectionTitle(it, "Bank") }
            }
        }
    }

    @Test
    fun anEmptyWalletTableLeavesPreferenceUnset() {
        for (id in longArrayOf(mFirstWallet, mSecondWallet)) {
            mResolver.delete(ContentUris.withAppendedId(DataContentProvider.CONTENT_WALLETS, id), null, null)
        }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                assertEquals(PreferenceManager.NO_CURRENT_WALLET, PreferenceManager.getCurrentWallet())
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
            }
        }
    }

    @Test
    fun openingSubSectionFromInsightsHidesBottomBarAndBackReturnsToInsightsThenOverview() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.selectSection(MainActivity.ID_SECTION_INSIGHTS)
                runPending(activity)
                assertTrue(section(activity) is InsightsHubFragment)
                assertTrue(activity.isBottomBarVisible)

                activity.selectSection(MainActivity.ID_SECTION_CATEGORIES)
                runPending(activity)
                assertTrue(section(activity) is CategoryMultiPanelViewPagerFragment)
                assertFalse(activity.isBottomBarVisible)

                @Suppress("DEPRECATION")
                activity.onBackPressed()
                runPending(activity)
                assertTrue(section(activity) is InsightsHubFragment)
                assertEquals(MainActivity.ID_SECTION_INSIGHTS, activity.currentSectionId)
                assertTrue(activity.isBottomBarVisible)
                assertFalse(activity.isFinishing)

                @Suppress("DEPRECATION")
                activity.onBackPressed()
                runPending(activity)
                assertTrue(section(activity) is OverviewDashboardFragment)
                assertEquals(MainActivity.ID_SECTION_DASHBOARD, activity.currentSectionId)
                assertFalse(activity.isFinishing)

                @Suppress("DEPRECATION")
                activity.onBackPressed()
                assertTrue(activity.isFinishing)
            }
        }
    }

    @Test
    fun theSectionSurvivesARecreate() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.selectSection(MainActivity.ID_SECTION_CATEGORIES)
                runPending(activity)
            }
            scenario.recreate()
            scenario.onActivity { activity ->
                runPending(activity)
                assertTrue(section(activity) is CategoryMultiPanelViewPagerFragment)
                assertEquals(MainActivity.ID_SECTION_CATEGORIES, activity.currentSectionId)
                assertFalse(activity.isBottomBarVisible)
            }
        }
    }

    @Test
    fun pickingAWalletFromHomeNamesItInTheToolbarBeforeItsLoaderLands() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                awaitWallets(activity)
                activity.selectSection(MainActivity.ID_SECTION_TRANSACTIONS)
                runPending(activity)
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
                activity.selectSection(MainActivity.ID_SECTION_OVERVIEW)
                runPending(activity)
                val overviewFragment = section(activity) as? OverviewSinglePanelFragment
                assertNotNull(overviewFragment)
                val fragment = overviewFragment ?: return@onActivity
                awaitOverviewTitle(fragment, "Cash")
                PreferenceManager.setCurrentWallet(activity, mSecondWallet, "Bank")
                shadowOf(Looper.getMainLooper()).idle()
                assertEquals("Bank", fragment.currentTitle)
                awaitOverviewTitle(fragment, "Bank")
                for (i in 0 until 20) {
                    shadowOf(Looper.getMainLooper()).idle()
                    sleep()
                }
                assertEquals("Bank", fragment.currentTitle)
                val values = ContentValues()
                values.put(Contract.Wallet.NAME, "Savings")
                mResolver.update(ContentUris.withAppendedId(DataContentProvider.CONTENT_WALLETS, mSecondWallet), values, null, null)
                awaitOverviewTitle(fragment, "Savings")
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
