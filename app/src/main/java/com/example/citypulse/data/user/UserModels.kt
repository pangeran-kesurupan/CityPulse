package com.example.citypulse.data.user

data class UserProfile(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val role: String = "citizen"
)
