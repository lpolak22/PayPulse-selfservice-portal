package com.example.paypulse.ui.shell

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.reflect.KClass

@RunWith(AndroidJUnit4::class)
class ShellNavigationTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var navController: NavHostController

    @Before
    fun showShellDestinations() {
        composeRule.setContent {
            navController = rememberNavController()
            NavHost(navController = navController, startDestination = ShellRoute.Home) {
                composable<ShellRoute.Home> {}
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
}
