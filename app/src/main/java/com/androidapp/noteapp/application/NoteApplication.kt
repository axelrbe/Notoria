package com.androidapp.noteapp.application

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.androidapp.noteapp.data.repositories.noteRepositories.NoteRepository
import com.androidapp.noteapp.worker.ExpiredNotesWorker
import com.androidapp.noteapp.worker.SyncWorker
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class NoteApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var noteRepository: NoteRepository

    @Inject
    @IoDispatcher
    lateinit var ioDispatcher: CoroutineDispatcher

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        scheduleExpiredNotesWorker()
        scheduleSyncWorker()
        checkExpiredNotes()
    }

    private fun checkExpiredNotes() {
        val applicationScope = CoroutineScope(SupervisorJob() + ioDispatcher)
        applicationScope.launch {
            val now = System.currentTimeMillis()
            noteRepository.moveExpiredNotesToTrash(now)
            val thirtyDaysMillis = 30L * 24 * 60 * 60 * 1000
            noteRepository.deletePermanentlyExpiredNotes(now - thirtyDaysMillis)
        }
    }

    private fun scheduleExpiredNotesWorker() {
        val workRequest =
            PeriodicWorkRequestBuilder<ExpiredNotesWorker>(
                1, TimeUnit.DAYS
            ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "expire_notes",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    private fun scheduleSyncWorker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val workRequest =
            PeriodicWorkRequestBuilder<SyncWorker>(
                1, TimeUnit.HOURS
            )
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "sync_notes",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}
