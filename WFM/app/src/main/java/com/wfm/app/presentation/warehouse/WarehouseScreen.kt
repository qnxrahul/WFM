package com.wfm.app.presentation.warehouse

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WarehouseScreen(
    onNavigateToGRN: () -> Unit,
    onNavigateToChallan: () -> Unit,
    onNavigateToReconciliation: () -> Unit,
    onBack: () -> Unit,
    viewModel: WarehouseViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Warehouse Management") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Stock Summary Cards
            item {
                Text("Stock Summary", style = MaterialTheme.typography.titleMedium)
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StockCard("Total Received", state.totalReceived.toString(), Modifier.weight(1f))
                    StockCard("Available", state.availableStock.toString(), Modifier.weight(1f))
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StockCard("Issued", state.issuedStock.toString(), Modifier.weight(1f))
                    StockCard("Installed", state.installedStock.toString(), Modifier.weight(1f))
                }
            }

            item { Spacer(Modifier.height(8.dp)) }

            // Quick Actions
            item {
                Text("Actions", style = MaterialTheme.typography.titleMedium)
            }

            item {
                Card(onClick = onNavigateToGRN, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Inventory, null, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text("Goods Receipt Note (GRN)", style = MaterialTheme.typography.titleSmall)
                            Text("Record incoming meter stock", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            item {
                Card(onClick = onNavigateToChallan, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocalShipping, null, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text("Challan / Dispatch", style = MaterialTheme.typography.titleSmall)
                            Text("Issue meters to contractors", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            item {
                Card(onClick = onNavigateToReconciliation, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FactCheck, null, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text("Inventory Reconciliation", style = MaterialTheme.typography.titleSmall)
                            Text("Received vs Installed vs Returned", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // Recent Challans
            item {
                Spacer(Modifier.height(8.dp))
                Text("Recent Challans", style = MaterialTheme.typography.titleMedium)
            }

            items(state.recentChallans) { challan ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(challan.challanNumber, style = MaterialTheme.typography.titleSmall)
                            AssistChip(
                                onClick = {},
                                label = { Text(challan.status.name, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                        Text("To: ${challan.toContractorName}", style = MaterialTheme.typography.bodySmall)
                        Text("Qty: ${challan.meterCount} meters", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun StockCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineMedium)
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
    }
}
