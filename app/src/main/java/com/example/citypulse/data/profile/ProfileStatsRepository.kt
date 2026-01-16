package com.example.citypulse.data.profile

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

data class ProfileStats(
    val surveysCount: Int = 0,
    val complaintsCount: Int = 0,
    val resolvedPercent: Int = 0
)

class ProfileStatsRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val surveys = db.collection("surveys")
    private val complaints = db.collection("complaints")

    /**
     * Realtime stats:
     * - listen surveys(uid)
     * - listen complaints(uid)
     * - gabungkan jadi ProfileStats
     */
    fun observe(uid: String): Flow<ProfileStats> = callbackFlow {
        if (uid.isBlank()) {
            trySend(ProfileStats())
            close()
            return@callbackFlow
        }

        var surveysCount = 0
        var complaintsCount = 0
        var resolvedCount = 0

        fun emit() {
            val resolvedPercent =
                if (complaintsCount == 0) 0
                else ((resolvedCount.toDouble() / complaintsCount.toDouble()) * 100.0).toInt()
                    .coerceIn(0, 100)

            trySend(
                ProfileStats(
                    surveysCount = surveysCount,
                    complaintsCount = complaintsCount,
                    resolvedPercent = resolvedPercent
                )
            )
        }

        val reg1: ListenerRegistration = surveys
            .whereEqualTo("uid", uid)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    // kalau error, tetap jangan crash; biarkan VM handle
                    return@addSnapshotListener
                }
                surveysCount = snap?.size() ?: 0
                emit()
            }

        val reg2: ListenerRegistration = complaints
            .whereEqualTo("uid", uid)
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                complaintsCount = snap?.size() ?: 0
                resolvedCount = snap?.documents?.count { d ->
                    (d.getString("status") ?: "") == "Resolved"
                } ?: 0
                emit()
            }

        awaitClose {
            reg1.remove()
            reg2.remove()
        }
    }
}
