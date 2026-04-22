package com.androidapp.noteapp.fakes

import com.androidapp.noteapp.data.models.NoteHistory
import com.androidapp.noteapp.data.repositories.noteHistoryRepositories.NoteHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeNoteHistoryRepository : NoteHistoryRepository {
    private val histories = MutableStateFlow<List<NoteHistory>>(emptyList())

    override suspend fun insertHistory(history: NoteHistory) {
        histories.value += history
    }

    override fun getHistoryForNote(noteId: Int): Flow<List<NoteHistory>> {
        return histories.map { list -> list.filter { it.noteId == noteId } }
    }

    override suspend fun deleteHistoryForNote(noteId: Int) {
        histories.value = histories.value.filter { it.noteId != noteId }
    }

    override suspend fun deleteHistoryById(historyId: Int) {
        histories.value = histories.value.filter { it.historyId != historyId }
    }
}
