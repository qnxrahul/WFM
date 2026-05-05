package com.wfm.app.presentation.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.io.File
import java.io.FileOutputStream

@Composable
fun SignatureCanvas(
    onSignatureCaptured: (String) -> Unit, // returns file path
    modifier: Modifier = Modifier
) {
    val lines = remember { mutableStateListOf<List<Offset>>() }
    var currentLine by remember { mutableStateOf(listOf<Offset>()) }
    val context = LocalContext.current

    Column(modifier = modifier) {
        Text("Consumer Signature", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))

        androidx.compose.foundation.Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.small)
                .background(Color.White)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset -> currentLine = listOf(offset) },
                        onDrag = { change, _ ->
                            currentLine = currentLine + change.position
                        },
                        onDragEnd = {
                            lines.add(currentLine)
                            currentLine = emptyList()
                        }
                    )
                }
        ) {
            lines.forEach { line ->
                for (i in 0 until line.size - 1) {
                    drawLine(Color.Black, line[i], line[i + 1], strokeWidth = 3f)
                }
            }
            for (i in 0 until currentLine.size - 1) {
                drawLine(Color.Black, currentLine[i], currentLine[i + 1], strokeWidth = 3f)
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { lines.clear() }) { Text("Clear") }
            Button(onClick = {
                // Save signature as image
                val bitmap = Bitmap.createBitmap(800, 300, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                canvas.drawColor(android.graphics.Color.WHITE)
                val paint = Paint().apply { color = android.graphics.Color.BLACK; strokeWidth = 5f; style = Paint.Style.STROKE; isAntiAlias = true }
                lines.forEach { line ->
                    if (line.size > 1) {
                        val path = Path()
                        path.moveTo(line[0].x * 2, line[0].y * 2) // scale
                        for (i in 1 until line.size) { path.lineTo(line[i].x * 2, line[i].y * 2) }
                        canvas.drawPath(path, paint)
                    }
                }
                val file = File(context.cacheDir, "signature_${System.currentTimeMillis()}.png")
                FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 90, it) }
                onSignatureCaptured(file.absolutePath)
            }) { Text("Save Signature") }
        }
    }
}
