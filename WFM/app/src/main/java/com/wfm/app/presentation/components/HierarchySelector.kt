package com.wfm.app.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HierarchySelector(
    zone: String,
    division: String,
    subdivision: String,
    substation: String,
    feeder: String,
    dt: String,
    onZoneChange: (String) -> Unit,
    onDivisionChange: (String) -> Unit,
    onSubdivisionChange: (String) -> Unit,
    onSubstationChange: (String) -> Unit,
    onFeederChange: (String) -> Unit,
    onDtChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("DISCOM Hierarchy", style = MaterialTheme.typography.titleSmall)

        OutlinedTextField(
            value = zone,
            onValueChange = onZoneChange,
            label = { Text("Zone") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = division,
            onValueChange = onDivisionChange,
            label = { Text("Division") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = subdivision,
            onValueChange = onSubdivisionChange,
            label = { Text("Subdivision") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = substation,
            onValueChange = onSubstationChange,
            label = { Text("Substation") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = feeder,
            onValueChange = onFeederChange,
            label = { Text("Feeder") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = dt,
            onValueChange = onDtChange,
            label = { Text("DT Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }
}
