package com.example.paypulse.ui.shell

import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.paypulse.ui.reports.ReportsRoute
import com.example.paypulse.ui.reports.ReportsViewModel
import com.example.paypulse.ui.reports.preview.ReportPreviewRoute

internal fun NavGraphBuilder.reportsDestinations(navController: NavHostController, onMenuClick: () -> Unit) {
    composable<ShellRoute.Reports> { entry ->
        ReportsRoute(
            onMenuClick = onMenuClick,
            onReportClick = { id -> navController.navigateFrom(entry, ShellRoute.ReportPreview(id)) }
        )
    }
    composable<ShellRoute.ReportPreview> { entry ->
        val reportsEntry = remember(entry) { navController.getBackStackEntry<ShellRoute.Reports>() }
        ReportPreviewRoute(
            reportId = entry.toRoute<ShellRoute.ReportPreview>().id,
            reportsViewModel = viewModel(viewModelStoreOwner = reportsEntry, factory = ReportsViewModel.Factory),
            onBackClick = { navController.popFrom(entry) }
        )
    }
}
