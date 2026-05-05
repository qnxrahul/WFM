package com.wfm.app.presentation.mi

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeterInstallationScreen(taskId: String, navController: NavController) {
    // TODO: Implement with ViewModel
    Scaffold(
        topBar = { TopAppBar(title = { Text("Meter Installation") }) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("Task: $taskId", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { /* scan barcode */ }, modifier = Modifier.fillMaxWidth()) { Text("Scan Meter Barcode") }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = "", onValueChange = {}, label = { Text("New Meter Serial") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = "", onValueChange = {}, label = { Text("Old Meter Serial") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = "", onValueChange = {}, label = { Text("Old Meter Reading") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { /* capture GPS */ }, modifier = Modifier.fillMaxWidth()) { Text("Capture GPS") }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { /* photo before */ }, modifier = Modifier.fillMaxWidth()) { Text("Photo - Before Installation") }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { /* photo after */ }, modifier = Modifier.fillMaxWidth()) { Text("Photo - After Installation") }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { /* submit MI */ }, modifier = Modifier.fillMaxWidth()) { Text("Submit Installation") }
        }
    }
}
