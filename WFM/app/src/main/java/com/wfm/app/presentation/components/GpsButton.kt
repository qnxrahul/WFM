package com.wfm.app.presentation.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun GpsButton(
    isCapturing: Boolean,
    hasLocation: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(onClick = onClick, enabled = !isCapturing, modifier = modifier.fillMaxWidth()) {
        if (isCapturing) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        } else {
            Icon(
                if (hasLocation) Icons.Default.CheckCircle else Icons.Default.MyLocation,
                contentDescription = null
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            when {
                isCapturing -> "Capturing GPS..."
                hasLocation -> "GPS Captured ✓"
                else -> "Capture GPS Location"
            }
        )
    }
}
