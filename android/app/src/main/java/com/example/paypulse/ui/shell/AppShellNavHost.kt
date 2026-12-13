package com.example.paypulse.ui.shell

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.paypulse.domain.transaction.OutletFilter
import com.example.paypulse.domain.user.User
import com.example.paypulse.ui.dashboard.DashboardRoute
import com.example.paypulse.ui.terminals.TerminalsRoute
import com.example.paypulse.ui.transactions.TransactionsRoute
import com.example.paypulse.ui.transactions.details.TransactionDetailsRoute
import com.example.paypulse.ui.users.UserManagementNavHost

@Composable
fun AppShellNavHost(
    navController: NavHostController,
    user: User,
    dashboardScrollState: ScrollState,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(navController = navController, startDestination = ShellRoute.Home, modifier = modifier) {
        composable<ShellRoute.Home> { entry ->
            DashboardRoute(
                firstName = user.firstName,
                onMenuClick = onMenuClick,
                onShowAllTransactions = { navController.navigateToTopLevel(ShellRoute.Transactions) },
                onTransactionClick = { id -> navController.navigateFrom(entry, ShellRoute.TransactionDetails(id)) },
                scrollState = dashboardScrollState
            )
        }
        merchantsDestinations(navController = navController, onMenuClick = onMenuClick)
        outletDetailsDestination(navController = navController)
        composable<ShellRoute.Terminals> {
            TerminalsRoute(onMenuClick = onMenuClick, onTerminalClick = rememberTerminalDetailsNotice())
        }
        transactionDestinations(navController, onMenuClick)
        outletTransactionsDestination(navController, onMenuClick)
        reportsDestinations(navController = navController, onMenuClick = onMenuClick)
        composable<ShellRoute.Users> {
            UserManagementNavHost(currentUserRole = user.role, onMenuClick = onMenuClick)
        }
        comingSoon<ShellRoute.Info>(DrawerItem.INFO, onMenuClick)
        comingSoon<ShellRoute.Support>(DrawerItem.SUPPORT, onMenuClick)
        comingSoon<ShellRoute.Settings>(DrawerItem.SETTINGS, onMenuClick)
    }
}

private fun NavGraphBuilder.transactionDestinations(navController: NavHostController, onMenuClick: () -> Unit) {
    composable<ShellRoute.Transactions> { entry ->
        TransactionsRoute(
            onMenuClick = onMenuClick,
            onTransactionClick = { id -> navController.navigateFrom(entry, ShellRoute.TransactionDetails(id)) }
        )
    }
    composable<ShellRoute.TransactionDetails> { entry ->
        TransactionDetailsRoute(
            transactionId = entry.toRoute<ShellRoute.TransactionDetails>().id,
            onBackClick = { navController.popFrom(entry) },
            onTerminalClick = rememberTerminalDetailsNotice(),
            onOutletClick = { id -> navController.navigateFrom(entry, ShellRoute.OutletDetails(id)) }
        )
    }
}

private fun NavGraphBuilder.outletTransactionsDestination(navController: NavHostController, onMenuClick: () -> Unit) {
    composable<ShellRoute.OutletTransactions> { entry ->
        val route = entry.toRoute<ShellRoute.OutletTransactions>()
        TransactionsRoute(
            onMenuClick = onMenuClick,
            onTransactionClick = { id -> navController.navigateFrom(entry, ShellRoute.TransactionDetails(id)) },
            initialOutlet = OutletFilter(id = route.outletId, name = route.outletName)
        )
    }
}

private inline fun <reified T : Any> NavGraphBuilder.comingSoon(item: DrawerItem, noinline onMenuClick: () -> Unit) {
    composable<T> { ComingSoonScreen(title = stringResource(item.label), onMenuClick = onMenuClick) }
}