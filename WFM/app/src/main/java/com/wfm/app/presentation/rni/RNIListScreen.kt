package com.wfm.app.presentation.rni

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
import com.wfm.app.domain.model.RNI
import com.wfm.app.domain.model.RNIStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RNIListScreen(
    onBack: () -> Unit,
    viewModel: RNIListViewModel = hiltViewModel()
) {
    val rniList by viewModel.rniList.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("RNI Management") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }) }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(rniList) { rni ->
                RNICard(rni = rni, onScheduleRevisit = { viewModel.scheduleRevisit(rni.id) }, onEscalate = { viewModel.escalate(rni.id) })
            }
        }
    }
}

@Composable
fun RNICard(rni: RNI, onScheduleRevisit: () -> Unit, onEscalate: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(rni.consumerName, style = MaterialTheme.typography.titleSmall)
                AssistChip(onClick = {}, label = { Text(rni.status.name) })
            }
            Text("Reason: ${rni.rniCode.description}", style = MaterialTheme.typography.bodyMedium)
            Text("Attempt: ${rni.attemptNumber}/${rni.maxAttempts}", style = MaterialTheme.typography.bodySmall)
            Text("${rni.zone} > ${rni.division} > ${rni.feeder}", style = MaterialTheme.typography.labelSmall)
            if (rni.status == RNIStatus.OPEN || rni.status == RNIStatus.REVISIT_SCHEDULED) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onScheduleRevisit) { Text("Schedule Revisit") }
                    if (rni.attemptNumber >= rni.maxAttempts) {
                        Button(onClick = onEscalate) { Text("Escalate") }
                    }
                }
            }
        }
    }
}
