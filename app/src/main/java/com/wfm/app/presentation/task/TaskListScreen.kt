package com.wfm.app.presentation.task

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    navController: NavController,
    viewModel: TaskListViewModel = hiltViewModel()
) {
    val tasks by viewModel.tasks.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("My Tasks") }) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tasks) { task ->
                TaskCard(task = task, onClick = {
                    val route = if (task.requiresCI && !task.ciCompleted) {
                        "consumer_indexing/${task.id}"
                    } else {
                        "meter_installation/${task.id}"
                    }
                    navController.navigate(route)
                })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskCard(task: TaskUiModel, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(task.consumerName, style = MaterialTheme.typography.titleSmall)
            Text("Meter: ${task.meterSerial}", style = MaterialTheme.typography.bodySmall)
            Text("Status: ${task.status}", style = MaterialTheme.typography.bodySmall)
            Text("${task.zone} > ${task.division} > ${task.feeder}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

data class TaskUiModel(
    val id: String,
    val consumerName: String,
    val meterSerial: String,
    val status: String,
    val zone: String,
    val division: String,
    val feeder: String,
    val requiresCI: Boolean,
    val ciCompleted: Boolean
)
