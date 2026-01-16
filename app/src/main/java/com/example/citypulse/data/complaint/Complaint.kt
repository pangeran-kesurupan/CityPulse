package com.example.citypulse.data.complaints

data class Complaint(
    val id: String = "",
    val uid: String = "",
    val title: String = "",
    val category: String = "",
    val description: String = "",
    val status: String = "Open", // Open | In Progress | Resolved
    val createdAtMillis: Long = 0L
)
