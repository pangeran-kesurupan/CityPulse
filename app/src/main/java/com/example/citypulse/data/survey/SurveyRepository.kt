package com.example.citypulse.data.surveys

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

@Keep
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

class SurveyRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val col = db.collection("surveys")

    suspend fun createSurvey(
        uid: String,
        service: String,
        region: String,
        rating: Int,
        tags: List<String>,
        comment: String
    ) {
        val data = hashMapOf(
            "uid" to uid,
            "service" to service,
            "region" to region,
            "rating" to rating,
            "tags" to tags,
            "comment" to comment,
            "createdAt" to Timestamp.now()
        )
        col.add(data).await()
    }

    suspend fun listSurveysByUid(uid: String): List<Survey> {
        val snap = col
            .whereEqualTo("uid", uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()

        return snap.documents.mapNotNull { d ->
            val service = d.getString("service") ?: return@mapNotNull null
            val rating = (d.getLong("rating") ?: 0L).toInt()
            val region = d.getString("region") ?: ""
            val tags = (d.get("tags") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val comment = d.getString("comment") ?: ""
            val createdAtMillis = d.getTimestamp("createdAt")?.toDate()?.time ?: 0L

            Survey(
                id = d.id,
                uid = uid,
                service = service,
                region = region,
                rating = rating,
                tags = tags,
                comment = comment,
                createdAtMillis = createdAtMillis
            )
        }
    }

    fun observeByUid(uid: String): Flow<List<Survey>> = callbackFlow {
        if (uid.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val reg: ListenerRegistration = col
            .whereEqualTo("uid", uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener

                val items = snap?.documents?.mapNotNull { d ->
                    val service = d.getString("service") ?: return@mapNotNull null
                    val rating = (d.getLong("rating") ?: 0L).toInt()
                    val region = d.getString("region") ?: ""
                    val tags = (d.get("tags") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                    val comment = d.getString("comment") ?: ""
                    val createdAtMillis = d.getTimestamp("createdAt")?.toDate()?.time ?: 0L

                    Survey(
                        id = d.id,
                        uid = uid,
                        service = service,
                        region = region,
                        rating = rating,
                        tags = tags,
                        comment = comment,
                        createdAtMillis = createdAtMillis
                    )
                } ?: emptyList()

                trySend(items)
            }

        awaitClose { reg.remove() }
    }
}
