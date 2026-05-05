package com.wfm.app.presentation.survey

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
import com.wfm.app.presentation.components.GpsButton
import com.wfm.app.presentation.components.PhotoCaptureButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiteSurveyScreen(
    taskId: String,
    onSubmitSuccess: () -> Unit,
    onBack: () -> Unit,
    viewModel: SiteSurveyViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.isSubmitted) { if (state.isSubmitted) onSubmitSuccess() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Site Survey") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(value = state.consumerId, onValueChange = { viewModel.onFieldChange("consumerId", it) }, label = { Text("Consumer ID *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = state.consumerName, onValueChange = { viewModel.onFieldChange("consumerName", it) }, label = { Text("Consumer Name *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = state.consumerMobile, onValueChange = { viewModel.onFieldChange("consumerMobile", it) }, label = { Text("Consumer Mobile *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = state.dtName, onValueChange = { viewModel.onFieldChange("dtName", it) }, label = { Text("DT Name") }, modifier = Modifier.fillMaxWidth())

            // Site Readiness
            Text("Site Readiness *", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("READY", "NOT_READY", "PARTIALLY_READY").forEach { option ->
                    FilterChip(selected = state.siteReadiness == option, onClick = { viewModel.onFieldChange("siteReadiness", option) }, label = { Text(option.replace("_", " ")) })
                }
            }

            // Accessibility
            Text("Accessibility *", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("EASY", "DIFFICULT", "INACCESSIBLE").forEach { option ->
                    FilterChip(selected = state.accessibility == option, onClick = { viewModel.onFieldChange("accessibility", option) }, label = { Text(option) })
                }
            }

            // Checklist
            Text("Site Conditions", style = MaterialTheme.typography.titleSmall)
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) { Checkbox(checked = state.mcbSpaceAvailable, onCheckedChange = { viewModel.onCheckChange("mcb", it) }); Text("MCB Space Available") }
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) { Checkbox(checked = state.meterBoxAvailable, onCheckedChange = { viewModel.onCheckChange("meterBox", it) }); Text("Meter Box Available") }
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) { Checkbox(checked = state.earthingAvailable, onCheckedChange = { viewModel.onCheckChange("earthing", it) }); Text("Earthing Available") }

            // Wiring Condition
            Text("Wiring Condition *", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("GOOD", "POOR", "UNSAFE", "NO_WIRING").forEach { option ->
                    FilterChip(selected = state.wiringCondition == option, onClick = { viewModel.onFieldChange("wiringCondition", option) }, label = { Text(option) })
                }
            }

            // Consumer Consent
            Text("Consumer Consent *", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("GIVEN", "REFUSED", "ABSENT").forEach { option ->
                    FilterChip(selected = state.consentStatus == option, onClick = { viewModel.onFieldChange("consentStatus", option) }, label = { Text(option) })
                }
            }

            // GPS
            GpsButton(isCapturing = state.isCapturingGps, hasLocation = state.latitude != 0.0, onClick = { viewModel.captureGps() })
            if (state.latitude != 0.0) Text("📍 ${state.latitude}, ${state.longitude}", style = MaterialTheme.typography.bodySmall)

            // Photos
            Text("Photos *", style = MaterialTheme.typography.titleSmall)
            PhotoCaptureButton(hasPhoto = state.premisesPhotoPath.isNotBlank(), onClick = { viewModel.capturePhoto("premises") })
            Text("Premises Photo ${if (state.premisesPhotoPath.isNotBlank()) "✅" else ""}", style = MaterialTheme.typography.bodySmall)
            PhotoCaptureButton(hasPhoto = state.meterLocationPhotoPath.isNotBlank(), onClick = { viewModel.capturePhoto("meterLocation") })
            Text("Meter Location Photo ${if (state.meterLocationPhotoPath.isNotBlank()) "✅" else ""}", style = MaterialTheme.typography.bodySmall)

            OutlinedTextField(value = state.remarks, onValueChange = { viewModel.onFieldChange("remarks", it) }, label = { Text("Remarks") }, modifier = Modifier.fillMaxWidth())

            if (state.error != null) Text(state.error!!, color = MaterialTheme.colorScheme.error)

            Button(onClick = { viewModel.submit(taskId) }, modifier = Modifier.fillMaxWidth().height(50.dp), enabled = !state.isLoading) { Text("Submit Survey") }
            Spacer(Modifier.height(32.dp))
        }
    }
}
