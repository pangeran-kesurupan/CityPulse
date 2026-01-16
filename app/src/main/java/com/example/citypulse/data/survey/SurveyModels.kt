package com.example.citypulse.data.survey

data class Survey(
    val id: String = "",
    val uid: String = "",
    val service: String = "",
    val region: String = "",
    val rating: Int = 0,
    val tags: List<String> = emptyList(),
    val comment: String = "",
    val createdAtMillis: Long = 0L
)
