package com.example.citypulse.data.complaints

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ComplaintRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val col = db.collection("complaints")

    suspend fun create(uid: String, title: String, category: String, description: String) {
        val data = hashMapOf(
            "uid" to uid,
            "title" to title,
            "category" to category,
            "description" to description,
            "status" to "Open",
            "createdAt" to Timestamp.now()
        )
        col.add(data).await()
    }

    suspend fun updateStatus(id: String, newStatus: String) {
        if (id.isBlank()) return
        col.document(id).update("status", newStatus).await()
    }

    // ✅ Konsisten: selalu orderBy createdAt desc (All maupun filter)
    suspend fun load(uid: String, status: String?): List<Complaint> {
        if (uid.isBlank()) return emptyList()

        var q = col.whereEqualTo("uid", uid)

        val isFiltered = !status.isNullOrBlank() && status != "All"
        if (isFiltered) q = q.whereEqualTo("status", status)

        val snap = q
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()

        return snap.documents.map { d ->
            Complaint(
                id = d.id,
                uid = d.getString("uid") ?: "",
                title = d.getString("title") ?: "",
                category = d.getString("category") ?: "",
                description = d.getString("description") ?: "",
                status = d.getString("status") ?: "Open",
                createdAtMillis = d.getTimestamp("createdAt")?.toDate()?.time ?: 0L
            )
        }
    }

    // ✅ Realtime observe (konsisten juga selalu orderBy)
    fun observe(uid: String, status: String?): Flow<List<Complaint>> = callbackFlow {
        if (uid.isBlank()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        var q = col.whereEqualTo("uid", uid)

        val isFiltered = !status.isNullOrBlank() && status != "All"
        if (isFiltered) q = q.whereEqualTo("status", status)

        val reg: ListenerRegistration = q
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener

                val items = snap?.documents?.map { d ->
                    Complaint(
                        id = d.id,
                        uid = d.getString("uid") ?: "",
                        title = d.getString("title") ?: "",
                        category = d.getString("category") ?: "",
                        description = d.getString("description") ?: "",
                        status = d.getString("status") ?: "Open",
                        createdAtMillis = d.getTimestamp("createdAt")?.toDate()?.time ?: 0L
                    )
                } ?: emptyList()

                trySend(items)
            }

        awaitClose { reg.remove() }
    }
}
