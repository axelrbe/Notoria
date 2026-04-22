package com.androidapp.noteapp.data.repositories.noteRepositories

import com.androidapp.noteapp.data.models.Note
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    suspend fun insertNote(note: Note): Long
    suspend fun updateNote(note: Note)
    suspend fun deleteNote(note: Note)
    suspend fun moveExpiredNotesToTrash(now: Long)
    suspend fun deletePermanentlyExpiredNotes(cleanupThreshold: Long)
    suspend fun emptyTrash()
    suspend fun deleteAllNotes()
    suspend fun deleteAllNotesButLocked()
    fun getAllNotes(): Flow<List<Note>>
    fun getTrashedNotes(): Flow<List<Note>>
    fun getNoteByRemoteId(remoteId: String): Flow<Note?>
    suspend fun isDatabaseEmpty(): Boolean
    suspend fun mergeNotes(
        notes: List<Note>,
        mergedNote: Note
    )
    fun searchNotes(query: String): Flow<List<Note>>
    suspend fun migrateGuestNotes(userId: String)
    fun getUserIdFlow(): Flow<String?>
    suspend fun syncFromFirestore()
}
