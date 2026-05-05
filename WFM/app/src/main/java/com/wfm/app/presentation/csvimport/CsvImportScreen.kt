package com.wfm.app.presentation.csvimport

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CsvImportScreen(
    onBack: () -> Unit,
    viewModel: CsvImportViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.onFileSelected(context, it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Import Meters (CSV)") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            OutlinedButton(
                onClick = { filePickerLauncher.launch("text/*") },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.Default.Upload, null)
                Spacer(Modifier.width(8.dp))
                Text("Select CSV File")
            }

            if (state.fileName != null) {
                Spacer(Modifier.height(12.dp))
                Text("File: ${state.fileName}", style = MaterialTheme.typography.bodyMedium)
                Text("${state.previewRows.size} meters found", style = MaterialTheme.typography.bodySmall)
            }

            if (state.previewRows.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text("Preview", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(state.previewRows.take(20)) { row ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                            Row(modifier = Modifier.padding(8.dp)) {
                                Text(row.serialNumber, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                Text(row.make, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                Text(row.type, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.confirmImport() },
                    enabled = !state.isImporting,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    if (state.isImporting) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Text("Confirm Import (${state.previewRows.size} meters)")
                    }
                }
            }

            if (state.message != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    state.message!!,
                    color = if (state.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
