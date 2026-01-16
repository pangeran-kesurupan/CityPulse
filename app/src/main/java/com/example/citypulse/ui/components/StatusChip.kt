package com.example.citypulse.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.HourglassBottom
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

private data class ChipVisual(
    val bg: Color,
    val fg: Color,
    val icon: ImageVector,
    val label: String
)

@Composable
private fun chipVisuals(status: String): ChipVisual {
    val s = status.ifBlank { "Open" }.trim()

    // Warna lembut (mirip referensi) tapi tetap clean untuk tema hitam/putih/abu
    return when (s.lowercase()) {
        "resolved" -> ChipVisual(
            bg = Color(0xFFE3F7EA),     // mint soft
            fg = Color(0xFF111111),
            icon = Icons.Outlined.CheckCircle,
            label = "Resolved"
        )
        "in progress" -> ChipVisual(
            bg = Color(0xFFECE6FF),     // lavender soft
            fg = Color(0xFF111111),
            icon = Icons.Outlined.HourglassBottom,
            label = "In Progress"
        )
        "open" -> ChipVisual(
            bg = Color(0xFFEDEDED),     // gray soft
            fg = Color(0xFF111111),
            icon = Icons.Outlined.Info,
            label = "Open"
        )
        else -> ChipVisual(
            bg = MaterialTheme.colorScheme.surfaceVariant,
            fg = MaterialTheme.colorScheme.onSurfaceVariant,
            icon = Icons.Outlined.Info,
            label = s
        )
    }
}

@Composable
fun StatusChip(status: String) {
    val v = chipVisuals(status)

    AssistChip(
        onClick = { /* read-only */ },
        label = { Text(v.label) },
        leadingIcon = {
            Icon(
                imageVector = v.icon,
                contentDescription = null,
                tint = v.fg
            )
        },
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.10f)),
        colors = AssistChipDefaults.assistChipColors(
            containerColor = v.bg,
            labelColor = v.fg,
            leadingIconContentColor = v.fg
        )
    )
}
