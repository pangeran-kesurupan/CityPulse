package com.example.citypulse.data.dashboard

data class WeekBar(val dayLabel: String, val value: Int) // 0..100
data class ServiceScore(val service: String, val score: Int, val delta: Int) // delta bisa +/-
data class DashboardData(
    val overall: Int = 0,
    val overallDelta: Int = 0,
    val weekBars: List<WeekBar> = emptyList(),
    val serviceScores: List<ServiceScore> = emptyList()
)
