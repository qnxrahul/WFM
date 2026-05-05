package com.wfm.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.wfm.app.presentation.admin.AdminDashboardScreen
import com.wfm.app.presentation.auth.LoginScreen
import com.wfm.app.presentation.ci.ConsumerIndexingScreen
import com.wfm.app.presentation.csvimport.CsvImportScreen
import com.wfm.app.presentation.dashboard.DashboardScreen
import com.wfm.app.presentation.meterreturn.MeterReturnScreen
import com.wfm.app.presentation.mi.MeterInstallationScreen
import com.wfm.app.presentation.reports.ReportsScreen
import com.wfm.app.presentation.task.TaskAssignmentScreen
import com.wfm.app.presentation.task.TaskDetailScreen
import com.wfm.app.presentation.task.TaskListScreen
import com.wfm.app.presentation.validation.ValidationScreen

object Routes {
    const val LOGIN = "login"
    const val DASHBOARD = "dashboard"
    const val TASK_LIST = "task_list"
    const val TASK_DETAIL = "task_detail/{taskId}"
    const val TASK_ASSIGNMENT = "task_assignment"
    const val CONSUMER_INDEXING = "consumer_indexing/{taskId}"
    const val METER_INSTALLATION = "meter_installation/{taskId}"
    const val METER_RETURN = "meter_return/{taskId}"
    const val VALIDATION = "validation"
    const val REPORTS = "reports"
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val CSV_IMPORT = "csv_import"
    const val SETTINGS = "settings"
}

@Composable
fun WFMNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(onLoginSuccess = {
                navController.navigate(Routes.DASHBOARD) {
                    popUpTo(Routes.LOGIN) { inclusive = true }
                }
            })
        }

        composable(Routes.DASHBOARD) {
            DashboardScreen(
                onNavigateToTasks = { navController.navigate(Routes.TASK_LIST) },
                onNavigateToValidation = { navController.navigate(Routes.VALIDATION) },
                onNavigateToReports = { navController.navigate(Routes.REPORTS) },
                onNavigateToAdmin = { navController.navigate(Routes.ADMIN_DASHBOARD) },
                onNavigateToCsvImport = { navController.navigate(Routes.CSV_IMPORT) },
                onNavigateToAssignment = { navController.navigate(Routes.TASK_ASSIGNMENT) }
            )
        }

        composable(Routes.TASK_LIST) {
            TaskListScreen(
                onTaskClick = { taskId -> navController.navigate("task_detail/$taskId") },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            Routes.TASK_DETAIL,
            arguments = listOf(navArgument("taskId") { type = NavType.StringType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId") ?: ""
            TaskDetailScreen(
                taskId = taskId,
                onNavigateToCI = { navController.navigate("consumer_indexing/$taskId") },
                onNavigateToMI = { navController.navigate("meter_installation/$taskId") },
                onNavigateToMeterReturn = { navController.navigate("meter_return/$taskId") },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.TASK_ASSIGNMENT) {
            TaskAssignmentScreen(onBack = { navController.popBackStack() })
        }

        composable(
            Routes.CONSUMER_INDEXING,
            arguments = listOf(navArgument("taskId") { type = NavType.StringType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId") ?: ""
            ConsumerIndexingScreen(
                taskId = taskId,
                onSubmitSuccess = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            Routes.METER_INSTALLATION,
            arguments = listOf(navArgument("taskId") { type = NavType.StringType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId") ?: ""
            MeterInstallationScreen(
                taskId = taskId,
                onSubmitSuccess = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            Routes.METER_RETURN,
            arguments = listOf(navArgument("taskId") { type = NavType.StringType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId") ?: ""
            MeterReturnScreen(
                taskId = taskId,
                onSubmitSuccess = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.VALIDATION) {
            ValidationScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.REPORTS) {
            ReportsScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.ADMIN_DASHBOARD) {
            AdminDashboardScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.CSV_IMPORT) {
            CsvImportScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.SETTINGS) {
            // Settings placeholder
        }
    }
}
