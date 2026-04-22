package com.androidapp.noteapp.data.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.androidapp.noteapp.data.models.NoteHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: NoteHistory)

    @Query("SELECT * FROM note_history WHERE noteRemoteId = :noteRemoteId ORDER BY timestamp DESC")
    fun getHistoryForNote(noteRemoteId: String): Flow<List<NoteHistory>>

    @Query("DELETE FROM note_history WHERE noteRemoteId = :noteRemoteId")
    suspend fun deleteHistoryForNote(noteRemoteId: String)

    @Query("DELETE FROM note_history WHERE historyId = :historyId")
    suspend fun deleteHistoryById(historyId: Int)

    @Query("DELETE FROM note_history WHERE noteRemoteId = :noteRemoteId AND timestamp = :timestamp")
    suspend fun deleteHistoryByTimestamp(noteRemoteId: String, timestamp: Long)
}
