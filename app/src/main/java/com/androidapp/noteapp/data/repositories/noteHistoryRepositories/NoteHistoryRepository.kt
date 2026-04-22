package com.androidapp.noteapp.data.repositories.noteHistoryRepositories

import com.androidapp.noteapp.data.models.NoteHistory
import kotlinx.coroutines.flow.Flow

interface NoteHistoryRepository {
    suspend fun insertHistory(history: NoteHistory)
    fun getHistoryForNote(noteRemoteId: String): Flow<List<NoteHistory>>
    suspend fun deleteHistoryForNote(noteRemoteId: String)
    suspend fun deleteHistoryById(historyId: Int)
    suspend fun deleteHistoryByTimestamp(noteRemoteId: String, timestamp: Long)
}
