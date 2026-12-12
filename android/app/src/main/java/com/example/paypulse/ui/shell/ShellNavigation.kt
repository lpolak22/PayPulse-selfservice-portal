package com.example.paypulse.ui.shell

import androidx.compose.foundation.ScrollState
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController

internal fun NavHostController.navigateToTopLevel(route: ShellRoute) {
    popBackStack<ShellRoute.OutletTransactions>(inclusive = true)
    navigate(route) {
        popUpTo<ShellRoute.Home> { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

internal suspend fun NavHostController.openDrawerItem(item: DrawerItem, dashboardScrollState: ScrollState) {
    navigateToTopLevel(item.route)
    if (item == DrawerItem.HOME) dashboardScrollState.animateScrollTo(0)
}

internal fun NavHostController.navigateFrom(entry: NavBackStackEntry, route: ShellRoute) {
    if (entry.isResumed()) navigate(route) { launchSingleTop = true }
}

internal fun NavHostController.popFrom(entry: NavBackStackEntry) {
    if (entry.isResumed()) popBackStack()
}

private fun NavBackStackEntry.isResumed(): Boolean = lifecycle.currentState == Lifecycle.State.RESUMED
