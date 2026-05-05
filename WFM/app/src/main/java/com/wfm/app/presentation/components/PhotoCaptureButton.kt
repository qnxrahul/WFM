package com.wfm.app.presentation.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PhotoCaptureButton(
    hasPhoto: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Icon(
            if (hasPhoto) Icons.Default.CheckCircle else Icons.Default.CameraAlt,
            contentDescription = null
        )
        Spacer(Modifier.width(8.dp))
        Text(if (hasPhoto) "Retake Photo" else "Capture Photo")
    }
}
