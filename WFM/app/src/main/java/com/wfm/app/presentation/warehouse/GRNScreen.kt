package com.wfm.app.presentation.warehouse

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GRNScreen(
    onBack: () -> Unit,
    viewModel: GRNViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create GRN") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(value = state.grnNumber, onValueChange = { viewModel.onGrnNumberChange(it) }, label = { Text("GRN Number *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = state.supplierName, onValueChange = { viewModel.onSupplierChange(it) }, label = { Text("Supplier Name *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = state.invoiceNumber, onValueChange = { viewModel.onInvoiceChange(it) }, label = { Text("Invoice Number *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = state.batchNumber, onValueChange = { viewModel.onBatchChange(it) }, label = { Text("Batch Number *") }, modifier = Modifier.fillMaxWidth())

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = state.quantity, onValueChange = { viewModel.onQuantityChange(it) }, label = { Text("Quantity *") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = state.qcSampleSize, onValueChange = { viewModel.onQcSampleChange(it) }, label = { Text("QC Sample") }, modifier = Modifier.weight(1f))
            }

            // Meter Type dropdown
            var meterTypeExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded = meterTypeExpanded, onExpandedChange = { meterTypeExpanded = it }) {
                OutlinedTextField(
                    value = state.meterType, onValueChange = {}, readOnly = true,
                    label = { Text("Meter Type *") }, modifier = Modifier.fillMaxWidth().menuAnchor(),
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = meterTypeExpanded) }
                )
                ExposedDropdownMenu(expanded = meterTypeExpanded, onDismissRequest = { meterTypeExpanded = false }) {
                    listOf("1-Phase", "3-Phase", "CT-Operated", "HT").forEach { type ->
                        DropdownMenuItem(text = { Text(type) }, onClick = { viewModel.onMeterTypeChange(type); meterTypeExpanded = false })
                    }
                }
            }

            OutlinedTextField(value = state.meterMake, onValueChange = { viewModel.onMeterMakeChange(it) }, label = { Text("Meter Make *") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = state.serialNumbers, onValueChange = { viewModel.onSerialsChange(it) }, label = { Text("Serial Numbers (comma-separated or paste)") }, modifier = Modifier.fillMaxWidth(), minLines = 4)
            OutlinedTextField(value = state.remarks, onValueChange = { viewModel.onRemarksChange(it) }, label = { Text("Remarks") }, modifier = Modifier.fillMaxWidth())

            if (state.error != null) {
                Text(state.error!!, color = MaterialTheme.colorScheme.error)
            }

            Button(onClick = { viewModel.submitGRN() }, modifier = Modifier.fillMaxWidth().height(50.dp), enabled = !state.isLoading) {
                Text("Create GRN")
            }

            if (state.isSuccess) {
                Text("✅ GRN created successfully!", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
