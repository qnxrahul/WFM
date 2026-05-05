package com.wfm.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.wfm.app.presentation.auth.LoginScreen
import com.wfm.app.presentation.dashboard.DashboardScreen
import com.wfm.app.presentation.task.TaskListScreen
import com.wfm.app.presentation.ci.ConsumerIndexingScreen
import com.wfm.app.presentation.mi.MeterInstallationScreen
import com.wfm.app.presentation.validation.ValidationScreen

object Routes {
    const val LOGIN = "login"
    const val DASHBOARD = "dashboard"
    const val TASK_LIST = "task_list"
    const val CONSUMER_INDEXING = "consumer_indexing/{taskId}"
    const val METER_INSTALLATION = "meter_installation/{taskId}"
    const val VALIDATION = "validation"
    const val METER_RETURN = "meter_return"
    const val REPORTS = "reports"
}

@Composable
fun WFMNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(onLoginSuccess = { navController.navigate(Routes.DASHBOARD) })
        }
        composable(Routes.DASHBOARD) {
            DashboardScreen(navController = navController)
        }
        composable(Routes.TASK_LIST) {
            TaskListScreen(navController = navController)
        }
        composable(Routes.CONSUMER_INDEXING) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId") ?: ""
            ConsumerIndexingScreen(taskId = taskId, navController = navController)
        }
        composable(Routes.METER_INSTALLATION) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId") ?: ""
            MeterInstallationScreen(taskId = taskId, navController = navController)
        }
        composable(Routes.VALIDATION) {
            ValidationScreen(navController = navController)
        }
    }
}
