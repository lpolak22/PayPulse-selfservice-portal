package com.example.paypulse.ui.shell

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.paypulse.ui.outlets.details.OutletDetailsNavigation
import com.example.paypulse.ui.outlets.details.OutletDetailsRoute

internal fun NavGraphBuilder.outletDetailsDestination(navController: NavHostController) {
    composable<ShellRoute.OutletDetails> { entry ->
        OutletDetailsRoute(
            outletId = entry.toRoute<ShellRoute.OutletDetails>().id,
            navigation = OutletDetailsNavigation(
                onBackClick = { navController.popFrom(entry) },
                onMerchantsClick = { navController.navigateBackToMerchants() },
                onMerchantClick = { id -> navController.navigateBackToMerchant(id) },
                onTerminalClick = rememberTerminalDetailsNotice(),
                onTransactionsClick = { id, name ->
                    navController.navigateFrom(entry, ShellRoute.OutletTransactions(outletId = id, outletName = name))
                }
            )
        )
    }
}

private fun NavHostController.navigateBackToMerchant(id: Long) {
    val route = ShellRoute.MerchantDetails(id)
    if (!popBackStack(route, inclusive = false)) navigate(route) { launchSingleTop = true }
}
