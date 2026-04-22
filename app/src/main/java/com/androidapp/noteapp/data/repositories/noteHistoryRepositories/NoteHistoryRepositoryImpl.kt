package com.androidapp.noteapp.data.repositories.noteHistoryRepositories

import android.util.Log
import com.androidapp.noteapp.data.models.NoteHistory
import com.androidapp.noteapp.data.models.Theme
import com.androidapp.noteapp.data.models.VoiceMemo
import com.androidapp.noteapp.data.room.dao.NoteHistoryDao
import com.androidapp.noteapp.ui.form.components.effects.NoteEffect
import com.androidapp.noteapp.ui.theme.NoteFont
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

class NoteHistoryRepositoryImpl @Inject constructor(
    private val noteHistoryDao: NoteHistoryDao,
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : NoteHistoryRepository {

    private val tag = "HistorySync"

    private val currentUserId: String?
        get() = firebaseAuth.currentUser?.uid

    private fun getHistoryCollection(noteRemoteId: String) = currentUserId?.let { userId ->
        firestore.collection("users")
            .document(userId)
            .collection("notes")
            .document(noteRemoteId)
            .collection("history")
    }

    override suspend fun insertHistory(history: NoteHistory) {
        withContext(IO) {
            noteHistoryDao.insertHistory(history)
            val collection = getHistoryCollection(history.noteRemoteId) ?: return@withContext
            try {
                val docId = history.timestamp.toString()
                collection.document(docId)
                    .set(history.toFirestoreMap(), SetOptions.merge())
                    .await()
            } catch (e: Exception) {
                Log.e(tag, "Error syncing history: ${e.message}")
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getHistoryForNote(noteRemoteId: String): Flow<List<NoteHistory>> = flow {
        // 1. On commence par écouter les changements Firestore pour mettre à jour Room
        val collection = getHistoryCollection(noteRemoteId)
        collection?.addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            snapshot?.let {
                val histories = it.documents.mapNotNull { doc -> doc.toNoteHistory(noteRemoteId) }
                CoroutineScope(IO).launch {
                    histories.forEach { h -> noteHistoryDao.insertHistory(h) }
                }
            }
        }
        
        // 2. On émet le Flow provenant directement de Room (Source de vérité)
        emitAll(noteHistoryDao.getHistoryForNote(noteRemoteId))
    }

    override suspend fun deleteHistoryForNote(noteRemoteId: String) {
        withContext(IO) {
            noteHistoryDao.deleteHistoryForNote(noteRemoteId)
            val collection = getHistoryCollection(noteRemoteId) ?: return@withContext
            try {
                val snapshot = collection.get().await()
                val batch = firestore.batch()
                snapshot.documents.forEach { batch.delete(it.reference) }
                batch.commit().await()
            } catch (e: Exception) {
                Log.e(tag, "Error deleting history: ${e.message}")
            }
        }
    }

    override suspend fun deleteHistoryById(historyId: Int) {
        withContext(IO) {
            noteHistoryDao.deleteHistoryById(historyId)
        }
    }

    override suspend fun deleteHistoryByTimestamp(noteRemoteId: String, timestamp: Long) {
        withContext(IO) {
            noteHistoryDao.deleteHistoryByTimestamp(noteRemoteId, timestamp)
            try {
                getHistoryCollection(noteRemoteId)?.document(timestamp.toString())?.delete()?.await()
            } catch (e: Exception) {
                Log.e(tag, "Error deleting history entry: ${e.message}")
            }
        }
    }

    private fun NoteHistory.toFirestoreMap(): Map<String, Any?> {
        return hashMapOf(
            "noteRemoteId" to noteRemoteId,
            "title" to title,
            "content" to content,
            "timestamp" to timestamp,
            "font" to font.name,
            "effect" to effect.name,
            "theme" to mapOf("colors" to theme.colors, "topic" to theme.topic),
            "voiceMemos" to voiceMemos.map { mapOf("name" to it.name, "path" to it.path) },
            "photos" to photos
        )
    }

    @Suppress("UNCHECKED_CAST")
    private fun com.google.firebase.firestore.DocumentSnapshot.toNoteHistory(noteRemoteId: String): NoteHistory? {
        return try {
            val themeMap = get("theme") as? Map<String, Any>
            val theme = Theme(
                colors = (themeMap?.get("colors") as? List<Long>) ?: emptyList(),
                topic = (themeMap?.get("topic") as? String) ?: ""
            )

            val voiceMemosList = get("voiceMemos") as? List<Map<String, String>>
            val voiceMemos = voiceMemosList?.map {
                VoiceMemo(it["name"] ?: "", it["path"] ?: "")
            } ?: emptyList()

            NoteHistory(
                noteRemoteId = noteRemoteId,
                title = getString("title") ?: "",
                content = getString("content") ?: "",
                theme = theme,
                font = NoteFont.valueOf(getString("font") ?: "SYSTEM"),
                effect = NoteEffect.valueOf(getString("effect") ?: "NONE"),
                voiceMemos = voiceMemos,
                photos = (get("photos") as? List<String>) ?: emptyList(),
                timestamp = getLong("timestamp") ?: 0L
            )
        } catch (e: Exception) {
            null
        }
    }
}
