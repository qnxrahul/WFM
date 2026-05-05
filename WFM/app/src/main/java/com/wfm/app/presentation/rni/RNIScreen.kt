package com.wfm.app.presentation.rni

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.wfm.app.domain.model.RNICode
import com.wfm.app.presentation.components.GpsButton
import com.wfm.app.presentation.components.PhotoCaptureButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RNIScreen(
    taskId: String,
    onSubmitSuccess: () -> Unit,
    onBack: () -> Unit,
    viewModel: RNIViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.isSubmitted) { if (state.isSubmitted) onSubmitSuccess() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Report RNI") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Why can't this meter be installed?", style = MaterialTheme.typography.titleMedium)

            // RNI Code Selection
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                OutlinedTextField(
                    value = state.selectedCode?.description ?: "Select Reason",
                    onValueChange = {}, readOnly = true, modifier = Modifier.fillMaxWidth().menuAnchor(),
                    label = { Text("RNI Reason *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) }
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    RNICode.entries.forEach { code ->
                        DropdownMenuItem(
                            text = { Text("${code.name}: ${code.description}") },
                            onClick = { viewModel.onCodeSelect(code); expanded = false }
                        )
                    }
                }
            }

            if (state.selectedCode == RNICode.RNI_OTHER) {
                OutlinedTextField(value = state.customReason, onValueChange = { viewModel.onCustomReasonChange(it) }, label = { Text("Specify Reason *") }, modifier = Modifier.fillMaxWidth())
            }

            OutlinedTextField(value = state.consumerName, onValueChange = { viewModel.onConsumerNameChange(it) }, label = { Text("Consumer Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = state.consumerAddress, onValueChange = { viewModel.onAddressChange(it) }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())

            // Attempt Info
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Visit Attempt: ${state.attemptNumber} of ${state.maxAttempts}", style = MaterialTheme.typography.bodyMedium)
                    if (state.attemptNumber >= state.maxAttempts) {
                        Text("⚠️ Max attempts reached - will be escalated", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // GPS
            GpsButton(isCapturing = state.isCapturingGps, hasLocation = state.latitude != 0.0, onClick = { viewModel.captureGps() })
            if (state.latitude != 0.0) Text("📍 ${state.latitude}, ${state.longitude}", style = MaterialTheme.typography.bodySmall)

            // Photo Evidence
            Text("Photo Evidence *", style = MaterialTheme.typography.titleSmall)
            PhotoCaptureButton(hasPhoto = state.photoPath.isNotBlank(), onClick = { viewModel.capturePhoto() })

            OutlinedTextField(value = state.remarks, onValueChange = { viewModel.onRemarksChange(it) }, label = { Text("Remarks") }, modifier = Modifier.fillMaxWidth())

            if (state.error != null) Text(state.error!!, color = MaterialTheme.colorScheme.error)

            Button(onClick = { viewModel.submit(taskId) }, modifier = Modifier.fillMaxWidth().height(50.dp), enabled = !state.isLoading) { Text("Report RNI") }
            Spacer(Modifier.height(32.dp))
        }
    }
}
