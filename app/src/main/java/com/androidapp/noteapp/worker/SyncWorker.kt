package com.androidapp.noteapp.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.androidapp.noteapp.data.repositories.noteRepositories.NoteRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val noteRepository: NoteRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val firestoreTag = "SyncWorker"
        return try {
            Log.d(firestoreTag, "Starting background sync via repository...")
            noteRepository.syncFromFirestore()
            Result.success()
        } catch (e: Exception) {
            Log.e(firestoreTag, "Sync failed: ${e.message}")
            Result.retry()
        }
    }
}
