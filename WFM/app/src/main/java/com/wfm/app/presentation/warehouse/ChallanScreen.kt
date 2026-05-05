package com.wfm.app.presentation.warehouse

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallanScreen(
    onBack: () -> Unit,
    viewModel: ChallanViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Challans / Dispatch") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Default.Add, "Create Challan")
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { Text("All Challans", style = MaterialTheme.typography.titleMedium) }

            items(state.challans) { challan ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(challan.challanNumber, style = MaterialTheme.typography.titleSmall)
                            AssistChip(onClick = {}, label = { Text(challan.status.name) })
                        }
                        Text("To: ${challan.toContractorName}", style = MaterialTheme.typography.bodyMedium)
                        Text("Meters: ${challan.meterCount} (${challan.meterType})", style = MaterialTheme.typography.bodySmall)
                        if (challan.status.name == "SENT") {
                            Spacer(Modifier.height(8.dp))
                            Button(onClick = { viewModel.acknowledgeChallan(challan.id) }, modifier = Modifier.fillMaxWidth()) {
                                Text("Acknowledge Receipt")
                            }
                        }
                    }
                }
            }
        }
    }
}
