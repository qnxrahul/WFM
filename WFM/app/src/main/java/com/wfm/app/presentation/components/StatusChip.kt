package com.wfm.app.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wfm.app.domain.model.TaskStatus

@Composable
fun StatusChip(status: TaskStatus) {
    val (color, label) = when (status) {
        TaskStatus.PENDING -> Color(0xFFFFA000) to "Pending"
        TaskStatus.IN_PROGRESS -> Color(0xFF1976D2) to "In Progress"
        TaskStatus.CI_COMPLETED -> Color(0xFF7B1FA2) to "CI Done"
        TaskStatus.MI_COMPLETED -> Color(0xFF388E3C) to "MI Done"
        TaskStatus.SUBMITTED -> Color(0xFF0097A7) to "Submitted"
        TaskStatus.APPROVED -> Color(0xFF2E7D32) to "Approved"
        TaskStatus.REJECTED -> Color(0xFFD32F2F) to "Rejected"
    }

    SuggestionChip(
        onClick = {},
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        colors = SuggestionChipDefaults.suggestionChipColors(
            containerColor = color.copy(alpha = 0.15f),
            labelColor = color
        ),
        border = SuggestionChipDefaults.suggestionChipBorder(borderColor = color.copy(alpha = 0.3f), enabled = true)
    )
}
