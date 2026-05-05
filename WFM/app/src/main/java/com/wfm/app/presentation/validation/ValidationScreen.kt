package com.wfm.app.presentation.validation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.wfm.app.domain.model.Validation
import com.wfm.app.presentation.components.RejectionDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ValidationScreen(
    onBack: () -> Unit,
    viewModel: ValidationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showRejectDialog by remember { mutableStateOf(false) }
    var selectedValidation by remember { mutableStateOf<Validation?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Validation Queue") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { padding ->
        if (state.validations.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No pending validations", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(state.validations) { validation ->
                    ValidationCard(
                        validation = validation,
                        onApprove = { viewModel.approve(validation) },
                        onReject = {
                            selectedValidation = validation
                            showRejectDialog = true
                        }
                    )
                }
            }
        }

        if (showRejectDialog && selectedValidation != null) {
            RejectionDialog(
                onDismiss = { showRejectDialog = false },
                onConfirm = { reason ->
                    viewModel.reject(selectedValidation!!, reason)
                    showRejectDialog = false
                }
            )
        }
    }
}

@Composable
fun ValidationCard(validation: Validation, onApprove: () -> Unit, onReject: () -> Unit) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Task: ${validation.taskId.take(8)}...", style = MaterialTheme.typography.titleSmall)
                AssistChip(onClick = {}, label = { Text(validation.type) })
            }
            Spacer(Modifier.height(8.dp))
            Text("Submitted: ${java.text.SimpleDateFormat("dd MMM yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date(validation.submittedAt))}", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(onClick = onReject, colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                    Icon(Icons.Default.Close, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Reject")
                }
                Spacer(Modifier.width(12.dp))
                Button(onClick = onApprove) {
                    Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Approve")
                }
            }
        }
    }
}
