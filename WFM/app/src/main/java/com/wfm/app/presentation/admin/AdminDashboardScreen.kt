package com.wfm.app.presentation.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.wfm.app.presentation.components.KpiCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    onBack: () -> Unit,
    viewModel: AdminDashboardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Dashboard") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("System Overview", style = MaterialTheme.typography.headlineSmall)
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiCard(label = "Total Tasks", value = "${state.totalTasks}", modifier = Modifier.weight(1f))
                    KpiCard(label = "Installed", value = "${state.installedCount}", modifier = Modifier.weight(1f))
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiCard(label = "Pending", value = "${state.pendingCount}", modifier = Modifier.weight(1f))
                    KpiCard(label = "Rejected", value = "${state.rejectedCount}", modifier = Modifier.weight(1f))
                }
            }

            item {
                Text("Team Performance", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            }

            items(state.teamStats) { stat ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(stat.first, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { if (stat.third > 0) stat.second.toFloat() / stat.third else 0f },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(4.dp))
                        Text("${stat.second} / ${stat.third} completed", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
