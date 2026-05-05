package com.wfm.app.presentation.meterreturn

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import com.wfm.app.presentation.components.LoadingOverlay
import com.wfm.app.presentation.components.PhotoCaptureButton
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeterReturnScreen(
    taskId: String,
    onSubmitSuccess: () -> Unit,
    onBack: () -> Unit,
    viewModel: MeterReturnViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val conditions = listOf("Good", "Damaged", "Tampered")

    LaunchedEffect(state.isSubmitted) {
        if (state.isSubmitted) onSubmitSuccess()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meter Return") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = state.oldMeterSerial,
                    onValueChange = { viewModel.onOldMeterSerialChange(it) },
                    label = { Text("Old Meter Serial *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = state.oldMeterReading,
                    onValueChange = { viewModel.onOldMeterReadingChange(it) },
                    label = { Text("Old Meter Reading *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Condition Dropdown
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = state.condition,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Condition *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        conditions.forEach { condition ->
                            DropdownMenuItem(
                                text = { Text(condition) },
                                onClick = {
                                    viewModel.onConditionChange(condition)
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                // Photo
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Meter Photo *", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        if (state.photoPath.isNotBlank()) {
                            Image(
                                painter = rememberAsyncImagePainter(File(state.photoPath)),
                                contentDescription = null,
                                modifier = Modifier.fillMaxWidth().height(150.dp),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                        PhotoCaptureButton(
                            hasPhoto = state.photoPath.isNotBlank(),
                            onClick = { viewModel.capturePhoto() }
                        )
                    }
                }

                OutlinedTextField(
                    value = state.returnedTo,
                    onValueChange = { viewModel.onReturnedToChange(it) },
                    label = { Text("Returned To *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (state.error != null) {
                    Text(state.error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    onClick = { viewModel.submit(taskId) },
                    enabled = !state.isLoading,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Submit Meter Return")
                }

                Spacer(Modifier.height(32.dp))
            }

            if (state.isLoading) {
                LoadingOverlay(message = "Submitting...")
            }
        }
    }
}
