package com.example.citypulse.data.profile

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ProfileRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val users = db.collection("users")

    suspend fun upsertProfile(uid: String, fullName: String, email: String) {
        if (uid.isBlank()) return

        val data = hashMapOf(
            "uid" to uid,
            "fullName" to fullName,
            "email" to email,
            "createdAt" to Timestamp.now()
        )

        // set(..., merge=true) -> kalau doc sudah ada, update field nya tanpa hapus field lain
        users.document(uid)
            .set(data, com.google.firebase.firestore.SetOptions.merge())
            .await()
    }

    suspend fun load(uid: String): UserProfile? {
        if (uid.isBlank()) return null
        val doc = users.document(uid).get().await()
        if (!doc.exists()) return null

        return UserProfile(
            uid = doc.getString("uid") ?: uid,
            fullName = doc.getString("fullName") ?: "",
            email = doc.getString("email") ?: "",
            createdAtMillis = doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L
        )
    }
}
