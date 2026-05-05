package com.wfm.app.presentation.validation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ValidationScreen(navController: NavController) {
    // TODO: Implement with ViewModel
    Scaffold(
        topBar = { TopAppBar(title = { Text("Validation Queue") }) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("Pending validations will appear here", style = MaterialTheme.typography.bodyLarge)
        }
    }
}
