package com.wfm.app.presentation.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.wfm.app.domain.model.UserRole
import com.wfm.app.presentation.components.KpiCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToTasks: () -> Unit,
    onNavigateToValidation: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToAdmin: () -> Unit,
    onNavigateToCsvImport: () -> Unit,
    onNavigateToAssignment: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("WFM Dashboard") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Welcome, ${state.userName}",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Role: ${state.userRole?.name ?: ""}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // KPI Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiCard(label = "Total Tasks", value = "${state.totalTasks}", modifier = Modifier.weight(1f))
                    KpiCard(label = "Completed", value = "${state.completedTasks}", modifier = Modifier.weight(1f))
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiCard(label = "Pending", value = "${state.pendingTasks}", modifier = Modifier.weight(1f))
                    KpiCard(label = "Rejected", value = "${state.rejectedTasks}", modifier = Modifier.weight(1f))
                }
            }

            // Quick Actions
            item {
                Text("Quick Actions", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            }

            item {
                ElevatedCard(onClick = onNavigateToTasks, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Assignment, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("My Tasks", style = MaterialTheme.typography.titleSmall)
                            Text("View assigned tasks", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            if (state.userRole == UserRole.SUPERVISOR || state.userRole == UserRole.ADMIN) {
                item {
                    ElevatedCard(onClick = onNavigateToValidation, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Validation Queue", style = MaterialTheme.typography.titleSmall)
                                Text("${state.pendingValidations} pending", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            if (state.userRole == UserRole.ADMIN || state.userRole == UserRole.CONTRACTOR) {
                item {
                    ElevatedCard(onClick = onNavigateToAssignment, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Task Assignment", style = MaterialTheme.typography.titleSmall)
                                Text("Assign tasks to team", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            item {
                ElevatedCard(onClick = onNavigateToReports, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.BarChart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Reports", style = MaterialTheme.typography.titleSmall)
                            Text("View analytics & export", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            if (state.userRole == UserRole.ADMIN) {
                item {
                    ElevatedCard(onClick = onNavigateToAdmin, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Admin Dashboard", style = MaterialTheme.typography.titleSmall)
                                Text("System overview", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                item {
                    ElevatedCard(onClick = onNavigateToCsvImport, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Upload, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Import Meters (CSV)", style = MaterialTheme.typography.titleSmall)
                                Text("Bulk meter allocation", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
