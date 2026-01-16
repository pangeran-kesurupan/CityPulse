package com.example.citypulse.data.stats

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlin.math.roundToInt

class StatsRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val surveys = db.collection("surveys")
    private val complaints = db.collection("complaints")

    suspend fun load(uid: String): UserStats {
        if (uid.isBlank()) return UserStats()

        val surveysSnap = surveys.whereEqualTo("uid", uid).get().await()
        val complaintsSnap = complaints.whereEqualTo("uid", uid).get().await()

        val surveysCount = surveysSnap.size()
        val complaintsCount = complaintsSnap.size()

        val resolvedCount = complaintsSnap.documents.count { d ->
            (d.getString("status") ?: "") == "Resolved"
        }

        val resolvedPercent = if (complaintsCount == 0) 0
        else ((resolvedCount.toFloat() / complaintsCount.toFloat()) * 100f).roundToInt()

        return UserStats(
            surveysCount = surveysCount,
            complaintsCount = complaintsCount,
            resolvedPercent = resolvedPercent
        )
    }
}
