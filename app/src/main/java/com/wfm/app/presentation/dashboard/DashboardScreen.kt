package com.wfm.app.presentation.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.wfm.app.presentation.navigation.Routes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("WFM Dashboard") },
                actions = {
                    IconButton(onClick = { /* sync */ }) {
                        Icon(Icons.Default.Sync, "Sync")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Quick Actions", style = MaterialTheme.typography.titleMedium)
            }
            item {
                DashboardCard(
                    title = "My Tasks",
                    subtitle = "View assigned tasks",
                    icon = Icons.Default.Assignment,
                    onClick = { navController.navigate(Routes.TASK_LIST) }
                )
            }
            item {
                DashboardCard(
                    title = "Validation Queue",
                    subtitle = "Approve/reject submissions",
                    icon = Icons.Default.CheckCircle,
                    onClick = { navController.navigate(Routes.VALIDATION) }
                )
            }
            item {
                DashboardCard(
                    title = "Reports",
                    subtitle = "Daily & timeframe reports",
                    icon = Icons.Default.Assessment,
                    onClick = { navController.navigate(Routes.REPORTS) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
