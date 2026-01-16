package com.example.citypulse.data.profile

data class UserProfile(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val role: String = "citizen",
    val createdAtMillis: Long = 0L
)