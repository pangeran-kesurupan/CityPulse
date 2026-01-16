package com.example.citypulse.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class ComplaintStatus { OPEN, IN_PROGRESS, RESOLVED }

@Composable
fun ComplaintCard(
    title: String,
    desc: String,
    category: String,
    date: String,
    status: ComplaintStatus
) {
    val (label, icon) = when (status) {
        ComplaintStatus.OPEN -> "Open" to Icons.Outlined.Schedule
        ComplaintStatus.IN_PROGRESS -> "In Progress" to Icons.Outlined.HourglassTop
        ComplaintStatus.RESOLVED -> "Resolved" to Icons.Outlined.CheckCircle
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))

            Spacer(Modifier.height(12.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(category, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
                AssistChip(
                    onClick = { },
                    label = { Text(label) },
                    leadingIcon = { Icon(icon, contentDescription = null) },
                    shape = RoundedCornerShape(999.dp)
                )
            }

            Spacer(Modifier.height(10.dp))
            Text(date, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
        }
    }
}
