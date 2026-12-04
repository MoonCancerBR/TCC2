package com.project.data.remote

import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.Source
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await

class UserFirestore(
    private val userId: String,
    val db: FirebaseFirestore = FirebaseFirestore.getInstance(FirebaseApp.getInstance())
) {
    val hasUser: Boolean
        get() = userId.isNotBlank()

    fun patientsCollection(): CollectionReference? =
        if (hasUser) db.collection(USERS).document(userId).collection(PATIENTS) else null

    fun patientSubcollection(patientId: String, collectionName: String): CollectionReference? =
        patientsCollection()?.document(patientId)?.collection(collectionName)

    suspend fun touchPatientUpdate(patientId: String) {
        if (!hasUser || patientId.isBlank()) return

        try {
            patientsCollection()
                ?.document(patientId)
                ?.update(REMOTE_LAST_UPDATE_FIELD, System.currentTimeMillis())
                ?.await()
        } catch (_: Exception) {
            // Firestore offline mode can reject this write locally; the caller's main action is still valid.
        }
    }

    fun enqueuePatientUpdateTouch(patientId: String) {
        if (!hasUser || patientId.isBlank()) return

        try {
            patientsCollection()
                ?.document(patientId)
                ?.update(REMOTE_LAST_UPDATE_FIELD, System.currentTimeMillis())
                ?.addOnFailureListener { }
        } catch (_: Exception) {
            // Keep offline-first writes independent from this best-effort metadata update.
        }
    }

    private companion object {
        const val USERS = "users"
        const val PATIENTS = "patients"
        const val REMOTE_LAST_UPDATE_FIELD = "remoteLastUpdate"
    }
}

suspend fun Query.getCacheFirst(): QuerySnapshot {
    val cached = try {
        get(Source.CACHE).await()
    } catch (_: Exception) {
        null
    }

    if (cached != null && !cached.isEmpty) return cached

    return try {
        get().await()
    } catch (error: Exception) {
        cached ?: throw error
    }
}

fun <T> Query?.observeDocuments(mapper: (DocumentSnapshot) -> T?): Flow<List<T>> {
    val query = this ?: return flowOf(emptyList())

    return callbackFlow {
        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }

            val documents = snapshot?.documents.orEmpty()
            trySend(documents.mapNotNull(mapper))
        }

        awaitClose { listener.remove() }
    }
}
