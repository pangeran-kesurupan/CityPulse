package com.example.citypulse.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun WeeklyTrendCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(Modifier.padding(18.dp)) {
            Text("Weekly Trend", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))

            // Bar sederhana (dummy) mirip mockup
            val values = listOf(70, 65, 72, 80, 85, 90, 82)
            val max = 100f

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                values.forEachIndexed { idx, v ->
                    val h = (v / max)
                    Column(
                        modifier = Modifier.fillMaxHeight(),
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        LinearProgressIndicator(
                            progress = h,
                            modifier = Modifier
                                .width(18.dp)
                                .fillMaxHeight(h),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = listOf("Mon","Tue","Wed","Thu","Fri","Sat","Sun")[idx],
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}
