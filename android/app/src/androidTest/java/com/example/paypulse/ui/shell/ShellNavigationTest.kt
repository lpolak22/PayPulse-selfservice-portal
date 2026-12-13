package com.example.paypulse.ui.shell

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.paypulse.R
import com.example.paypulse.data.dashboard.fakeSummaryFor
import com.example.paypulse.domain.dashboard.DashboardPeriod
import com.example.paypulse.ui.dashboard.DashboardActions
import com.example.paypulse.ui.dashboard.DashboardContentState
import com.example.paypulse.ui.dashboard.DashboardScreen
import com.example.paypulse.ui.dashboard.DashboardUiState
import com.example.paypulse.ui.dashboard.charts.DashboardChartCallbacks
import com.example.paypulse.ui.theme.PayPulseTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.reflect.KClass

private val testClock = Clock.fixed(Instant.parse("2026-11-03T13:00:00Z"), ZoneOffset.UTC)
private val weekRange = DashboardPeriod.LAST_7_DAYS.toDateRange(testClock)
private val filledDashboard = DashboardUiState(
    period = DashboardPeriod.LAST_7_DAYS,
    content = DashboardContentState.Content(
        summary = fakeSummaryFor(weekRange, testClock.instant()),
        period = DashboardPeriod.LAST_7_DAYS,
        today = weekRange.to
    )
)

@RunWith(AndroidJUnit4::class)
class ShellNavigationTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val showAll = InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.dashboard_show_all)
    private val dashboardScrollState = ScrollState(initial = 0)
    private lateinit var navController: NavHostController
    private lateinit var scope: CoroutineScope

    @Before
    fun showShellDestinations() {
        composeRule.setContent {
            navController = rememberNavController()
            scope = rememberCoroutineScope()
            NavHost(navController = navController, startDestination = ShellRoute.Home) {
                composable<ShellRoute.Home> { Dashboard() }
                composable<ShellRoute.Merchants> {}
                composable<ShellRoute.MerchantDetails> {}
                composable<ShellRoute.OutletDetails> {}
                composable<ShellRoute.OutletTransactions> {}
                composable<ShellRoute.Transactions> {}
                composable<ShellRoute.TransactionDetails> {}
            }
        }
        composeRule.waitForIdle()
    }

    @Composable
    private fun Dashboard() = PayPulseTheme {
        DashboardScreen(
            state = filledDashboard,
            firstName = "Ana",
            actions = DashboardActions(
                onMenuClick = {},
                onPeriodSelected = {},
                onRetry = {},
                onRefresh = {},
                onShowAllTransactions = { navController.navigateToTopLevel(ShellRoute.Transactions) },
                onTransactionClick = {},
                charts = DashboardChartCallbacks({}, {}, {})
            ),
            scrollState = dashboardScrollState
        )
    }

    private fun scrollDashboardDown(): Int {
        composeRule.onNodeWithText(showAll).performScrollTo()
        val position = composeRule.runOnIdle { dashboardScrollState.value }
        assertTrue("dashboard is scrolled", position > 0)
        return position
    }

    private fun openDrawerItem(item: DrawerItem) = navigate {
        scope.launch { openDrawerItem(item, dashboardScrollState) }
    }

    private fun assertDashboardAt(position: Int) {
        assertShowing(ShellRoute.Home::class, DrawerItem.HOME)
        assertEquals(position, composeRule.runOnIdle { dashboardScrollState.value })
    }

    private fun navigate(action: NavHostController.() -> Unit) {
        composeRule.runOnIdle { navController.action() }
        composeRule.waitForIdle()
    }

    private fun openOutletTransactions() = navigate {
        navigateToTopLevel(ShellRoute.Merchants)
        navigate(ShellRoute.MerchantDetails(7))
        navigate(ShellRoute.OutletDetails(11))
        navigate(ShellRoute.OutletTransactions(outletId = 11, outletName = "PM Ilica 12"))
    }

    private fun assertShowing(route: KClass<out ShellRoute>, drawerItem: DrawerItem?) {
        val destination = navController.currentBackStackEntry!!.destination
        assertTrue("showing ${destination.route}", destination.hasRoute(route))
        assertEquals(drawerItem, destination.toDrawerItem())
    }

    @Test
    fun outletTransactions_highlightTransactionsAndBackReturnsToTheOutlet() {
        openOutletTransactions()
        assertShowing(ShellRoute.OutletTransactions::class, DrawerItem.TRANSACTIONS)

        navigate { popBackStack() }

        assertShowing(ShellRoute.OutletDetails::class, null)
    }

    @Test
    fun merchantsDrawerItem_afterOutletTransactions_opensTheMerchantsSection() {
        openOutletTransactions()

        navigate { navigateToTopLevel(ShellRoute.Merchants) }

        assertShowing(ShellRoute.OutletDetails::class, null)
        navigate { popBackStack(); popBackStack() }
        assertShowing(ShellRoute.Merchants::class, DrawerItem.MERCHANTS)
    }

    @Test
    fun transactionsDrawerItem_afterOutletTransactions_opensAllTransactions() {
        openOutletTransactions()

        navigate { navigateToTopLevel(ShellRoute.Transactions) }
        assertShowing(ShellRoute.Transactions::class, DrawerItem.TRANSACTIONS)

        navigate { navigateToTopLevel(ShellRoute.Merchants) }
        assertShowing(ShellRoute.OutletDetails::class, null)
    }

    @Test
    fun drawerItem_afterTransactionDetailsOfAnOutlet_opensItsOwnSection() {
        openOutletTransactions()
        navigate { navigate(ShellRoute.TransactionDetails(5)) }

        navigate { navigateToTopLevel(ShellRoute.Merchants) }

        assertShowing(ShellRoute.OutletDetails::class, null)
    }

    @Test
    fun otherSections_keepTheirSavedScreens() {
        navigate {
            navigateToTopLevel(ShellRoute.Transactions)
            navigate(ShellRoute.TransactionDetails(5))
            navigateToTopLevel(ShellRoute.Home)
            navigateToTopLevel(ShellRoute.Transactions)
        }

        assertShowing(ShellRoute.TransactionDetails::class, null)
    }

    @Test
    fun backFromShowAll_keepsTheDashboardPosition() {
        val position = scrollDashboardDown()
        composeRule.onNodeWithText(showAll).performClick()
        composeRule.waitForIdle()
        assertShowing(ShellRoute.Transactions::class, DrawerItem.TRANSACTIONS)

        navigate { popBackStack() }

        assertDashboardAt(position)
        composeRule.onNodeWithText(showAll).assertIsDisplayed()
    }

    @Test
    fun homeDrawerItem_afterShowAll_opensTheDashboardAtTheTop() {
        scrollDashboardDown()
        composeRule.onNodeWithText(showAll).performClick()
        composeRule.waitForIdle()

        openDrawerItem(DrawerItem.HOME)

        assertDashboardAt(0)
    }

    @Test
    fun homeDrawerItem_onTheDashboard_scrollsToTheTop() {
        scrollDashboardDown()

        openDrawerItem(DrawerItem.HOME)

        assertDashboardAt(0)
    }

    @Test
    fun otherDrawerItem_thenBack_keepsTheDashboardPosition() {
        val position = scrollDashboardDown()

        openDrawerItem(DrawerItem.MERCHANTS)
        assertShowing(ShellRoute.Merchants::class, DrawerItem.MERCHANTS)
        navigate { popBackStack() }

        assertDashboardAt(position)
    }
}
