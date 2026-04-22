package com.androidapp.noteapp.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.androidapp.noteapp.data.repositories.noteRepositories.NoteRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class ExpiredNotesWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: NoteRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val now = System.currentTimeMillis()
            repository.moveExpiredNotesToTrash(now)
            val thirtyDaysMillis = 30L * 24 * 60 * 60 * 1000
            repository.deletePermanentlyExpiredNotes(now - thirtyDaysMillis)
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
