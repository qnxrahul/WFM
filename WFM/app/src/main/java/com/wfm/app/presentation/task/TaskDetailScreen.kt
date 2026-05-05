package com.wfm.app.presentation.task

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.wfm.app.domain.model.TaskStatus
import com.wfm.app.presentation.components.StatusChip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    taskId: String,
    onNavigateToCI: () -> Unit,
    onNavigateToMI: () -> Unit,
    onNavigateToMeterReturn: () -> Unit,
    onBack: () -> Unit,
    viewModel: TaskListViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val task = state.allTasks.find { it.id == taskId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Task Details") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { padding ->
        if (task == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Status", style = MaterialTheme.typography.labelMedium)
                            StatusChip(status = task.status)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        DetailRow("Consumer", task.consumerName)
                        DetailRow("Address", task.consumerAddress)
                        DetailRow("Meter Serial", task.meterSerial)
                        task.oldMeterSerial?.let { DetailRow("Old Meter", it) }
                        DetailRow("Zone", task.zone)
                        DetailRow("Division", task.division)
                        DetailRow("Subdivision", task.subdivision)
                        DetailRow("Substation", task.substation)
                        DetailRow("Feeder", task.feeder)
                        DetailRow("DT", task.dtName)
                        task.rejectionReason?.let {
                            DetailRow("Rejection Reason", it)
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                if (task.status == TaskStatus.PENDING || task.status == TaskStatus.IN_PROGRESS) {
                    if (task.requiresCI && !task.ciCompleted) {
                        Button(onClick = onNavigateToCI, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                            Text("Consumer Indexing (CI)")
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                }

                if (task.status == TaskStatus.CI_COMPLETED || (task.status == TaskStatus.PENDING && !task.requiresCI) || task.status == TaskStatus.IN_PROGRESS) {
                    Button(onClick = onNavigateToMI, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                        Text("Meter Installation (MI)")
                    }
                    Spacer(Modifier.height(12.dp))
                }

                if (task.status == TaskStatus.MI_COMPLETED) {
                    OutlinedButton(onClick = onNavigateToMeterReturn, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                        Text("Meter Return")
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
