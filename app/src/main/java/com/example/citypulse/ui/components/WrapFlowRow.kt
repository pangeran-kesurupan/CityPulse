package com.example.citypulse.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Wrap sederhana tanpa dependency:
 * - items dibagi per baris (maxItemsPerRow)
 * - cocok untuk chips/tags
 */
@Composable
fun WrapFlowRow(
    itemsCount: Int,
    maxItemsPerRow: Int = 3,
    horizontalGapDp: Int = 8,
    verticalGapDp: Int = 8,
    item: @Composable (index: Int) -> Unit
) {
    if (itemsCount <= 0) return

    val rows = (itemsCount + maxItemsPerRow - 1) / maxItemsPerRow

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(verticalGapDp.dp)
    ) {
        var idx = 0
        repeat(rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(horizontalGapDp.dp)
            ) {
                repeat(maxItemsPerRow) {
                    if (idx < itemsCount) {
                        item(idx)
                        idx++
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }
                }
            }
        }
    }
}
