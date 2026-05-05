package com.wfm.app.presentation.ci

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConsumerIndexingScreen(taskId: String, navController: NavController) {
    // TODO: Implement with ViewModel
    Scaffold(
        topBar = { TopAppBar(title = { Text("Consumer Indexing") }) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("Task: $taskId", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = "", onValueChange = {}, label = { Text("Consumer ID") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = "", onValueChange = {}, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { /* capture GPS */ }, modifier = Modifier.fillMaxWidth()) { Text("Capture GPS Location") }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { /* capture photo */ }, modifier = Modifier.fillMaxWidth()) { Text("Take Photo") }
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { navController.navigate("meter_installation/$taskId") }, modifier = Modifier.weight(1f)) { Text("Skip CI") }
                Button(onClick = { /* submit CI */ }, modifier = Modifier.weight(1f)) { Text("Submit") }
            }
        }
    }
}
