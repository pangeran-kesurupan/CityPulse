package com.example.citypulse.data.complaint

import com.example.citypulse.ui.components.ComplaintStatus

data class Complaint(
    val id: String = "",
    val uid: String = "",
    val title: String = "",
    val category: String = "",
    val description: String = "",
    val locationText: String = "",
    val photoUrl: String? = null,
    val status: String = "OPEN", // OPEN / IN_PROGRESS / RESOLVED
    val createdAtMillis: Long = 0L
)

fun ComplaintStatus.toDb(): String = when (this) {
    ComplaintStatus.OPEN -> "OPEN"
    ComplaintStatus.IN_PROGRESS -> "IN_PROGRESS"
    ComplaintStatus.RESOLVED -> "RESOLVED"
}

fun String.toUiStatus(): ComplaintStatus = when (this) {
    "IN_PROGRESS" -> ComplaintStatus.IN_PROGRESS
    "RESOLVED" -> ComplaintStatus.RESOLVED
    else -> ComplaintStatus.OPEN
}
