package com.wfm.app.presentation.warehouse

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReconciliationScreen(
    onBack: () -> Unit,
    viewModel: ReconciliationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inventory Reconciliation") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Zone filter
            OutlinedTextField(value = state.selectedZone, onValueChange = { viewModel.onZoneChange(it) }, label = { Text("Filter by Zone (leave blank for all)") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = { viewModel.loadReconciliation() }, modifier = Modifier.fillMaxWidth()) { Text("Generate Reconciliation") }

            Divider()

            // Results
            ReconciliationRow("Total Received", state.reconciliation.totalReceived)
            ReconciliationRow("Total Issued to Contractors", state.reconciliation.totalIssued)
            ReconciliationRow("Total Installed", state.reconciliation.totalInstalled)
            ReconciliationRow("Total Returned (Old Meters)", state.reconciliation.totalReturned)
            ReconciliationRow("Damaged", state.reconciliation.totalDamaged)
            ReconciliationRow("In-Hand (Issued not Installed)", state.reconciliation.inHand)
            Divider()
            ReconciliationRow("⚠️ Unaccounted", state.reconciliation.unaccounted)
        }
    }
}

@Composable
fun ReconciliationRow(label: String, value: Int) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value.toString(), style = MaterialTheme.typography.titleSmall)
    }
}
