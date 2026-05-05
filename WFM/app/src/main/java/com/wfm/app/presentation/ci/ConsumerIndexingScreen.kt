package com.wfm.app.presentation.ci

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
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
fun ConsumerIndexingScreen(
    taskId: String,
    onSubmitSuccess: () -> Unit,
    onBack: () -> Unit,
    viewModel: ConsumerIndexingViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.isSubmitted) {
        if (state.isSubmitted) onSubmitSuccess()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Consumer Indexing") },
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
                    value = state.consumerId,
                    onValueChange = { viewModel.onConsumerIdChange(it) },
                    label = { Text("Consumer ID *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = state.consumerName,
                    onValueChange = { viewModel.onConsumerNameChange(it) },
                    label = { Text("Consumer Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = state.address,
                    onValueChange = { viewModel.onAddressChange(it) },
                    label = { Text("Address *") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                // GPS Section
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

                // Photo Section
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Site Photo *", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        if (state.photoPath.isNotBlank()) {
                            Image(
                                painter = rememberAsyncImagePainter(File(state.photoPath)),
                                contentDescription = "Captured photo",
                                modifier = Modifier.fillMaxWidth().height(200.dp),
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

                if (state.error != null) {
                    Text(state.error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = { viewModel.skipCI() },
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Text("Skip CI")
                    }
                    Button(
                        onClick = { viewModel.submit(taskId) },
                        enabled = !state.isLoading,
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Text("Submit")
                    }
                }

                Spacer(Modifier.height(32.dp))
            }

            if (state.isLoading) {
                LoadingOverlay(message = "Submitting CI data...")
            }
        }
    }
}
