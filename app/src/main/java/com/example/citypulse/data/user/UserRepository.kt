package com.example.citypulse.data.users

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class UserRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val col = db.collection("users")

    /**
     * Upsert user data.
     * - createdAt hanya di-set jika dokumen baru (pakai FieldValue.serverTimestamp() + merge)
     * - onboardingDone opsional (kalau null -> tidak mengubah nilai yang sudah ada)
     */
    suspend fun upsertUser(
        uid: String,
        email: String,
        fullName: String,
        role: String = "citizen",
        onboardingDone: Boolean? = null
    ) {
        if (uid.isBlank()) return
        val doc = col.document(uid)

        val data = hashMapOf<String, Any>(
            "uid" to uid,
            "email" to email,
            "fullName" to fullName,
            "role" to role,

            // ✅ createdAt hanya dibuat saat belum ada
            // Jika field createdAt sudah ada, merge tidak menghapusnya.
            // (Tapi bisa saja tetap ke-update jika kita set ulang. Jadi kita pakai "createdAt" hanya saat belum ada)
        )

        // Kalau mau createdAt aman tidak berubah:
        // - cek dokumen dulu, kalau belum ada baru set createdAt
        val existing = doc.get().await()
        if (!existing.exists()) {
            data["createdAt"] = FieldValue.serverTimestamp()
            // optional: default onboarding untuk user baru
            data["onboardingDone"] = false
        }

        // kalau caller mengirim onboardingDone, override nilai (misalnya register mau paksa false)
        if (onboardingDone != null) {
            data["onboardingDone"] = onboardingDone
        }

        doc.set(data, SetOptions.merge()).await()
    }

    suspend fun getFullName(uid: String): String? {
        if (uid.isBlank()) return null
        val doc = col.document(uid).get().await()
        if (!doc.exists()) return null
        return doc.getString("fullName")
    }

    suspend fun getEmail(uid: String): String? {
        if (uid.isBlank()) return null
        val doc = col.document(uid).get().await()
        if (!doc.exists()) return null
        return doc.getString("email")
    }

    // ✅ onboarding
    suspend fun isOnboardingDone(uid: String): Boolean {
        if (uid.isBlank()) return false
        val doc = col.document(uid).get().await()
        if (!doc.exists()) return false
        return doc.getBoolean("onboardingDone") ?: false
    }

    suspend fun setOnboardingDone(uid: String) {
        if (uid.isBlank()) return
        col.document(uid).set(
            mapOf("onboardingDone" to true),
            SetOptions.merge()
        ).await()
    }
}
