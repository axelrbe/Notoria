package com.androidapp.noteapp.data.repositories.noteRepositories

import android.util.Log
import com.androidapp.noteapp.data.models.Note
import com.androidapp.noteapp.data.models.Theme
import com.androidapp.noteapp.data.models.VoiceMemo
import com.androidapp.noteapp.data.room.dao.NoteDao
import com.androidapp.noteapp.ui.form.components.effects.NoteEffect
import com.androidapp.noteapp.ui.theme.NoteFont
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

class NoteRepositoryImpl @Inject constructor(
    private val noteDao: NoteDao,
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : NoteRepository {

    private val firestoreTag = "FirestoreSync"

    private val currentUserId: String?
        get() = firebaseAuth.currentUser?.uid

    private fun getNotesCollection() = currentUserId?.let {
        firestore.collection("users").document(it).collection("notes")
    }

    private fun getHistoryCollection() = currentUserId?.let {
        firestore.collection("users").document(it).collection("history")
    }

    override suspend fun insertNote(note: Note): Long {
        return withContext(IO) {
            val userId = currentUserId
            val noteWithUser = note.copy(userId = userId)
            val id = noteDao.insert(noteWithUser)
            val finalNote = noteWithUser.copy(id = id.toInt())
            syncNoteToFirestore(finalNote)
            id
        }
    }

    override suspend fun updateNote(note: Note) {
        withContext(IO) {
            val noteWithUser = note.copy(userId = currentUserId)
            noteDao.update(noteWithUser)
            syncNoteToFirestore(noteWithUser)
        }
    }

    override suspend fun deleteNote(note: Note) {
        withContext(IO) {
            noteDao.deleteNote(note)
            try {
                coroutineScope {
                    val d1 = async { getNotesCollection()?.document(note.remoteId)?.delete()?.await() }
                    val d2 = async { getHistoryCollection()?.document(note.remoteId)?.delete()?.await() }
                    awaitAll(d1, d2)
                }
            } catch (e: Exception) {
                Log.e(firestoreTag, "Error deleting remote note: ${e.message}")
            }
        }
    }

    override suspend fun deleteAllNotes() {
        withContext(IO) {
            noteDao.deleteAllNotes(currentUserId)
            try {
                coroutineScope {
                    val notesTask = getNotesCollection()?.get()
                    val historyTask = getHistoryCollection()?.get()

                    val snapshots = awaitAll(
                        async { notesTask?.await() },
                        async { historyTask?.await() }
                    )

                    val deleteTasks = snapshots.flatMap { snapshot ->
                        snapshot?.documents?.map { doc ->
                            async { doc.reference.delete().await() }
                        } ?: emptyList()
                    }
                    deleteTasks.awaitAll()
                }
            } catch (e: Exception) {
                Log.e(firestoreTag, "Error deleting all remote notes: ${e.message}")
            }
        }
    }

    override suspend fun deleteAllNotesButLocked() {
        withContext(IO) {
            noteDao.deleteAllNotesButLocked(currentUserId)
            try {
                coroutineScope {
                    val notesTask = getNotesCollection()?.whereEqualTo("isLocked", false)?.get()
                    val historyTask = getHistoryCollection()?.whereEqualTo("isLocked", false)?.get()

                    val snapshots = awaitAll(
                        async { notesTask?.await() },
                        async { historyTask?.await() }
                    )

                    val deleteTasks = snapshots.flatMap { snapshot ->
                        snapshot?.documents?.map { doc ->
                            async { doc.reference.delete().await() }
                        } ?: emptyList()
                    }
                    deleteTasks.awaitAll()
                }
            } catch (e: Exception) {
                Log.e(firestoreTag, "Error deleting remote notes: ${e.message}")
            }
        }
    }

    override suspend fun deletePermanentlyExpiredNotes(cleanupThreshold: Long) {
        withContext(IO) {
            noteDao.deletePermanentlyExpiredNotes(cleanupThreshold, currentUserId)
            try {
                coroutineScope {
                    val notesTask = getNotesCollection()
                        ?.whereEqualTo("isTrashed", true)
                        ?.whereLessThanOrEqualTo("deletedAt", cleanupThreshold)
                        ?.get()

                    val historyTask = getHistoryCollection()
                        ?.whereEqualTo("isTrashed", true)
                        ?.whereLessThanOrEqualTo("deletedAt", cleanupThreshold)
                        ?.get()

                    val snapshots = awaitAll(
                        async { notesTask?.await() },
                        async { historyTask?.await() }
                    )

                    snapshots.flatMap { it?.documents ?: emptyList() }
                        .map { async { it.reference.delete().await() } }
                        .awaitAll()
                }
            } catch (e: Exception) {
                Log.e(firestoreTag, "Error deleting expired notes: ${e.message}")
            }
        }
    }

    override suspend fun emptyTrash() {
        withContext(IO) {
            val userId = currentUserId ?: return@withContext
            noteDao.emptyTrash(userId)

            try {
                val notesColl = firestore.collection("users").document(userId).collection("notes")
                val historyColl = firestore.collection("users").document(userId).collection("history")

                val trashedNotes = notesColl.whereEqualTo("isTrashed", true).get().await()

                if (trashedNotes.isEmpty) {
                    Log.d(firestoreTag, "No trashed notes found on Firestore")
                    return@withContext
                }

                for (doc in trashedNotes.documents) {
                    val remoteId = doc.id
                    doc.reference.delete().await()
                    historyColl.document(remoteId).delete().await()
                    Log.d(firestoreTag, "Deleted from trash: $remoteId")
                }
            } catch (e: Exception) {
                Log.e(firestoreTag, "Error emptying remote trash: ${e.message}")
            }
        }
    }

    override suspend fun mergeNotes(notes: List<Note>, mergedNote: Note) {
        withContext(IO) {
            noteDao.mergeNotes(notes, mergedNote)
            try {
                coroutineScope {
                    // Supprimer les anciennes notes
                    val deleteTasks = notes.flatMap { note ->
                        listOf(
                            async { getNotesCollection()?.document(note.remoteId)?.delete()?.await() },
                            async { getHistoryCollection()?.document(note.remoteId)?.delete()?.await() }
                        )
                    }

                    // Insérer la nouvelle note
                    val insertTask = async {
                        getNotesCollection()?.document(mergedNote.remoteId)
                            ?.set(mergedNote.toFirestoreMap(), SetOptions.merge())?.await()
                    }

                    (deleteTasks + insertTask).awaitAll()
                }
            } catch (e: Exception) {
                Log.e(firestoreTag, "Error merging notes: ${e.message}")
            }
        }
    }

    override suspend fun moveExpiredNotesToTrash(now: Long) {
        withContext(IO) {
            noteDao.moveExpiredNotesToTrash(now, currentUserId)
            try {
                val snapshot = getNotesCollection()
                    ?.whereLessThanOrEqualTo("expireDate", now)
                    ?.whereEqualTo("isTrashed", false)
                    ?.get()
                    ?.await()

                snapshot?.documents?.map { doc ->
                    async { doc.reference.update("isTrashed", true).await() }
                }?.awaitAll()
            } catch (e: Exception) {
                Log.e(firestoreTag, "Error moving expired notes to trash: ${e.message}")
            }
        }
    }

    private fun Note.toFirestoreMap(): Map<String, Any?> {
        return hashMapOf(
            "remoteId" to remoteId,
            "userId" to userId,
            "title" to title,
            "content" to content,
            "saveDate" to saveDate,
            "lastUpdateDate" to lastUpdateDate,
            "isFavorite" to isFavorite,
            "isLocked" to isLocked,
            "password" to password,
            "expireDate" to expireDate,
            "isTrashed" to isTrashed,
            "deletedAt" to deletedAt,
            "hasHistory" to hasHistory,
            "font" to font.name,
            "effect" to effect.name,
            "theme" to mapOf(
                "colors" to theme.colors,
                "topic" to theme.topic
            ),
            "voiceMemos" to voiceMemos.map {
                mapOf("name" to it.name, "path" to it.path)
            },
            "revisionWords" to revisionWords,
            "photos" to photos
        )
    }

    private suspend fun syncNoteToFirestore(note: Note) {
        val collection = getNotesCollection() ?: return
        try {
            collection.document(note.remoteId)
                .set(note.toFirestoreMap(), SetOptions.merge())
                .await()
            Log.d(firestoreTag, "Note synced: ${note.remoteId}")
        } catch (e: Exception) {
            Log.e(firestoreTag, "Sync failed for ${note.remoteId}: ${e.message}")
        }
    }

    override suspend fun syncFromFirestore() {
        val userId = currentUserId ?: return
        withContext(IO) {
            try {
                val snapshot = getNotesCollection()?.get()?.await() ?: return@withContext
                val remoteNotes = snapshot.documents.mapNotNull { it.toNote() }
                val localNotes = noteDao.getAllNotesSync(userId) + noteDao.getTrashedNotesSync(userId)

                remoteNotes.forEach { remoteNote ->
                    val localNote = localNotes.find { it.remoteId == remoteNote.remoteId }
                    when {
                        localNote == null -> {
                            noteDao.insert(remoteNote.copy(id = 0))
                        }
                        remoteNote.lastUpdateDate > localNote.lastUpdateDate -> {
                            noteDao.update(remoteNote.copy(id = localNote.id))
                        }
                        localNote.lastUpdateDate > remoteNote.lastUpdateDate -> {
                            syncNoteToFirestore(localNote)
                        }
                    }
                }

                val remoteIds = remoteNotes.map { it.remoteId }.toSet()
                localNotes.filter { it.remoteId !in remoteIds }.forEach { localNote ->
                    syncNoteToFirestore(localNote)
                }
            } catch (e: Exception) {
                Log.e(firestoreTag, "Sync error: ${e.message}")
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun com.google.firebase.firestore.DocumentSnapshot.toNote(): Note? {
        return try {
            val remoteId = getString("remoteId") ?: return null
            val themeMap = get("theme") as? Map<String, Any>
            val theme = Theme(
                colors = (themeMap?.get("colors") as? List<Long>) ?: emptyList(),
                topic = (themeMap?.get("topic") as? String) ?: ""
            )

            val voiceMemosList = get("voiceMemos") as? List<Map<String, String>>
            val voiceMemos = voiceMemosList?.map {
                VoiceMemo(it["name"] ?: "", it["path"] ?: "")
            } ?: emptyList()

            Note(
                remoteId = remoteId,
                userId = getString("userId"),
                title = getString("title") ?: "",
                content = getString("content") ?: "",
                saveDate = getLong("saveDate") ?: 0L,
                lastUpdateDate = getLong("lastUpdateDate") ?: 0L,
                theme = theme,
                isFavorite = getBoolean("isFavorite") ?: false,
                isLocked = getBoolean("isLocked") ?: false,
                password = getString("password") ?: "",
                expireDate = getLong("expireDate"),
                font = NoteFont.valueOf(getString("font") ?: "SYSTEM"),
                effect = NoteEffect.valueOf(getString("effect") ?: "NONE"),
                voiceMemos = voiceMemos,
                revisionWords = (get("revisionWords") as? List<String>) ?: emptyList(),
                isTrashed = getBoolean("isTrashed") ?: false,
                deletedAt = getLong("deletedAt"),
                hasHistory = getBoolean("hasHistory") ?: false,
                photos = (get("photos") as? List<String>) ?: emptyList()
            )
        } catch (e: Exception) {
            Log.e(firestoreTag, "Mapping error: ${e.message}")
            null
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getAllNotes(): Flow<List<Note>> = getUserIdFlow().flatMapLatest { userId ->
        noteDao.getAllNotes(userId)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getTrashedNotes(): Flow<List<Note>> = getUserIdFlow().flatMapLatest { userId ->
        noteDao.getTrashedNotes(userId)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getNoteByRemoteId(remoteId: String): Flow<Note?> =
        getUserIdFlow().flatMapLatest { userId ->
            noteDao.getNoteByRemoteId(remoteId, userId)
        }

    override fun getUserIdFlow(): Flow<String?> = callbackFlow {
        val authStateListener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser?.uid)
        }
        firebaseAuth.addAuthStateListener(authStateListener)
        trySend(firebaseAuth.currentUser?.uid)
        awaitClose {
            firebaseAuth.removeAuthStateListener(authStateListener)
        }
    }

    override suspend fun isDatabaseEmpty() = noteDao.getNotesCount(currentUserId) == 0
    override fun searchNotes(query: String) = noteDao.searchNotes(query, currentUserId)
    override suspend fun migrateGuestNotes(userId: String) = noteDao.migrateGuestNotes(userId)
}