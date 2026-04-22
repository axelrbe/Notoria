package com.androidapp.noteapp.fakes

import com.androidapp.noteapp.data.models.Note
import com.androidapp.noteapp.data.repositories.noteRepositories.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeNoteRepository : NoteRepository {

    private val notes = MutableStateFlow<List<Note>>(emptyList())
    private val userIdFlow = MutableStateFlow<String?>(null)

    override suspend fun insertNotes(notes: List<Note>) {
        this@FakeNoteRepository.notes.value += notes
    }

    override suspend fun insertNote(note: Note) {
        notes.value += note
    }

    override suspend fun updateNote(note: Note) {
        notes.value = notes.value.map { if (it.id == note.id) note else it }
    }

    override suspend fun deleteNote(note: Note) {
        notes.value = notes.value.filter { it.id != note.id }
    }

    override fun getAllNotes(): Flow<List<Note>> = notes

    override fun getTrashedNotes(): Flow<List<Note>> = notes.map { list -> list.filter { it.isTrashed } }

    override suspend fun deleteExpiredNotes(now: Long) {
        // Simulation simple
    }

    override suspend fun moveExpiredNotesToTrash(now: Long) {
        // Simulation simple
    }

    override suspend fun deletePermanentlyExpiredNotes(cleanupThreshold: Long) {
        // Simulation
    }

    override suspend fun emptyTrash() {
        notes.value = notes.value.filter { !it.isTrashed }
    }

    override suspend fun deleteAllNotes() {
        notes.value = emptyList()
    }

    override suspend fun deleteAllNotesButLocked() {
        notes.value = notes.value.filter { it.isLocked }
    }

    override fun getNote(id: Int): Flow<Note?> = notes.map { list -> list.find { it.id == id } }

    override suspend fun isDatabaseEmpty(): Boolean = notes.value.isEmpty()

    override suspend fun mergeNotes(notes: List<Note>, mergedNote: Note) {
        notes.forEach { deleteNote(it) }
        insertNote(mergedNote)
    }

    override fun searchNotes(query: String): Flow<List<Note>> {
        return notes.map { list ->
            list.filter { it.title.contains(query, ignoreCase = true) || it.content.contains(query, ignoreCase = true) }
        }
    }

    override suspend fun migrate(userId: String) {
        userIdFlow.value = userId
        notes.value = notes.value.map { it.copy(userId = userId) }
    }

    override fun getUserIdFlow(): Flow<String?> = userIdFlow
    
    fun setUserId(userId: String?) {
        userIdFlow.value = userId
    }
}
