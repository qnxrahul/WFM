package com.wfm.app.presentation.mi

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import com.wfm.app.presentation.components.GpsButton
import com.wfm.app.presentation.components.LoadingOverlay
import com.wfm.app.presentation.components.PhotoCaptureButton
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeterInstallationScreen(
    taskId: String,
    onSubmitSuccess: () -> Unit,
    onBack: () -> Unit,
    viewModel: MeterInstallationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.isSubmitted) {
        if (state.isSubmitted) onSubmitSuccess()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meter Installation") },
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
                // Barcode Scanner
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Barcode Scan", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { viewModel.scanBarcode() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.QrCodeScanner, null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (state.barcodeScanResult.isNullOrBlank()) "Scan Meter Barcode" else "Scanned: ${state.barcodeScanResult}")
                        }
                    }
                }

                OutlinedTextField(
                    value = state.newMeterSerial,
                    onValueChange = { viewModel.onNewMeterSerialChange(it) },
                    label = { Text("New Meter Serial *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = state.oldMeterSerial,
                    onValueChange = { viewModel.onOldMeterSerialChange(it) },
                    label = { Text("Old Meter Serial") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = state.oldMeterReading,
                    onValueChange = { viewModel.onOldMeterReadingChange(it) },
                    label = { Text("Old Meter Reading") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // GPS
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("GPS Location *", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        if (state.latitude != 0.0 || state.longitude != 0.0) {
                            Text("Lat: ${state.latitude}", style = MaterialTheme.typography.bodySmall)
                            Text("Lng: ${state.longitude}", style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.height(8.dp))
                        GpsButton(
                            isCapturing = state.isCapturingGps,
                            hasLocation = state.latitude != 0.0,
                            onClick = { viewModel.captureGps() }
                        )
                    }
                }

                // Photo Before
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Photo Before Installation *", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        if (state.photoBeforePath.isNotBlank()) {
                            Image(
                                painter = rememberAsyncImagePainter(File(state.photoBeforePath)),
                                contentDescription = null,
                                modifier = Modifier.fillMaxWidth().height(150.dp),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                        PhotoCaptureButton(
                            hasPhoto = state.photoBeforePath.isNotBlank(),
                            onClick = { viewModel.capturePhotoBefore() }
                        )
                    }
                }

                // Photo After
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Photo After Installation *", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        if (state.photoAfterPath.isNotBlank()) {
                            Image(
                                painter = rememberAsyncImagePainter(File(state.photoAfterPath)),
                                contentDescription = null,
                                modifier = Modifier.fillMaxWidth().height(150.dp),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                        PhotoCaptureButton(
                            hasPhoto = state.photoAfterPath.isNotBlank(),
                            onClick = { viewModel.capturePhotoAfter() }
                        )
                    }
                }

                if (state.error != null) {
                    Text(state.error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    onClick = { viewModel.submit(taskId) },
                    enabled = !state.isLoading,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Submit Installation")
                }

                Spacer(Modifier.height(32.dp))
            }

            if (state.isLoading) {
                LoadingOverlay(message = "Submitting MI data...")
            }
        }
    }
}
