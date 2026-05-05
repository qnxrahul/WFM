package com.wfm.app.presentation.reports

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.wfm.app.presentation.components.KpiCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    onBack: () -> Unit,
    viewModel: ReportsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reports") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Filters
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Filters", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = state.zone,
                                onValueChange = { viewModel.onZoneChange(it) },
                                label = { Text("Zone") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = state.division,
                                onValueChange = { viewModel.onDivisionChange(it) },
                                label = { Text("Division") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.generateReport() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Generate Report")
                        }
                    }
                }
            }

            // KPIs
            if (state.reportData != null) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        KpiCard(label = "Allocated", value = "${state.reportData!!.totalAllocated}", modifier = Modifier.weight(1f))
                        KpiCard(label = "Installed", value = "${state.reportData!!.totalInstalled}", modifier = Modifier.weight(1f))
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        KpiCard(label = "Pending", value = "${state.reportData!!.totalPending}", modifier = Modifier.weight(1f))
                        KpiCard(label = "Rejected", value = "${state.reportData!!.totalRejected}", modifier = Modifier.weight(1f))
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        KpiCard(label = "Completion", value = "${"%.1f".format(state.reportData!!.completionPercentage)}%", modifier = Modifier.weight(1f))
                        KpiCard(label = "Rejection Rate", value = "${"%.1f".format(state.reportData!!.rejectionRate)}%", modifier = Modifier.weight(1f))
                    }
                }

                // Team Performance Table
                item {
                    Text("Team Performance", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
                }
                items(state.reportData!!.teamPerformance) { perf ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(perf.userName, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Text("${perf.completed}/${perf.assigned}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                // Export Button
                item {
                    OutlinedButton(
                        onClick = { viewModel.exportToExcel() },
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Icon(Icons.Default.FileDownload, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Export to Excel")
                    }
                }
            }

            if (state.exportPath != null) {
                item {
                    Text("Exported to: ${state.exportPath}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
