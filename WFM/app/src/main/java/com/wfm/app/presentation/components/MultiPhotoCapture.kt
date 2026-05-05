package com.wfm.app.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import java.io.File

data class LabeledPhoto(
    val label: String,
    val path: String,
    val required: Boolean = true
)

@Composable
fun MultiPhotoCapture(
    photos: List<LabeledPhoto>,
    requiredLabels: List<String>,
    onCapturePhoto: (String) -> Unit, // label
    onRemovePhoto: (String) -> Unit, // label
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text("Photos", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))

        // Captured photos
        if (photos.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(photos) { photo ->
                    Card(modifier = Modifier.size(120.dp)) {
                        Box {
                            Image(
                                painter = rememberAsyncImagePainter(File(photo.path)),
                                contentDescription = photo.label,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            IconButton(
                                onClick = { onRemovePhoto(photo.label) },
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        // Required photo buttons
        requiredLabels.forEach { label ->
            val hasPhoto = photos.any { it.label == label }
            OutlinedButton(
                onClick = { onCapturePhoto(label) },
                modifier = Modifier.fillMaxWidth(),
                colors = if (hasPhoto) ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                else ButtonDefaults.outlinedButtonColors()
            ) {
                Icon(Icons.Default.AddAPhoto, null)
                Spacer(Modifier.width(8.dp))
                Text("$label ${if (hasPhoto) "✅" else "*"}")
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}
