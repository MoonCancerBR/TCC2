package com.project.app

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings

fun configureFirebase(context: Context) {
    FirebaseApp.initializeApp(context) ?: FirebaseApp.getInstance()

    val settings = FirebaseFirestoreSettings.Builder()
        .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
        .build()

    FirebaseFirestore.getInstance().firestoreSettings = settings
}
