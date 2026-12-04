package com.project.data.repository

import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf


class UserRepository {

    private val db = FirebaseFirestore.getInstance(FirebaseApp.getInstance())

    private val usersCollection = db.collection("users")



    fun getUserName(id: String): Flow<String> = if (id.isBlank()) {
        flowOf("")
    } else {
        callbackFlow {
            val listener = usersCollection.document(id).addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(FirebaseAuth.getInstance().currentUser?.displayName.orEmpty())
                    return@addSnapshotListener
                }

                val userName = snapshot?.getString("name")
                    ?: snapshot?.getString("nome")
                    ?: snapshot?.getString("displayName")
                    ?: snapshot?.getString("fullName")
                    ?: FirebaseAuth.getInstance().currentUser?.displayName
                    ?: ""

                trySend(userName)
            }

            awaitClose { listener.remove() }
        }
    }
}
