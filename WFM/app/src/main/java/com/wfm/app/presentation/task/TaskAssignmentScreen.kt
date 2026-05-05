package com.wfm.app.presentation.task

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskAssignmentScreen(
    onBack: () -> Unit,
    viewModel: TaskAssignmentViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Task Assignment") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            var selectedTask by remember { mutableStateOf("") }
            var selectedUser by remember { mutableStateOf("") }

            OutlinedTextField(
                value = selectedTask,
                onValueChange = { selectedTask = it },
                label = { Text("Task ID") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = selectedUser,
                onValueChange = { selectedUser = it },
                label = { Text("Assign to User ID") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = { viewModel.assignTask(selectedTask, selectedUser) },
                enabled = selectedTask.isNotBlank() && selectedUser.isNotBlank() && !state.isLoading,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Assign Task")
            }

            if (state.message != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = state.message!!,
                    color = if (state.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
