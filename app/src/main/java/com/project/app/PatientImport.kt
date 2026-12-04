package com.project.app

import android.content.Context
import android.net.Uri
import com.project.data.repository.DataSyncManager

suspend fun importPatientProfile(
    context: Context,
    fileUri: Uri,
    userId: String,
    onProgress: (String) -> Unit = {}
): Boolean {
    if (userId.isBlank()) return false
    return DataSyncManager(context).importPatientData(fileUri, userId, onProgress)
}
