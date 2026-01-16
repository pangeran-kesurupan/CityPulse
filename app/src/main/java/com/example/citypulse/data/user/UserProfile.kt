package com.example.citypulse.data.users

import com.google.firebase.Timestamp

data class UserProfile(
    val uid: String = "",
    val email: String = "",
    val fullName: String = "",
    val role: String = "citizen",
    val createdAt: Timestamp? = null
)
