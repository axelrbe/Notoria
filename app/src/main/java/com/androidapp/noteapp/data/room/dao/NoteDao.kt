package com.androidapp.noteapp.data.room.dao

import androidx.room.*
import com.androidapp.noteapp.data.models.Note
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: Note): Long

    @Update
    suspend fun update(note: Note)

    @Delete
    suspend fun deleteNote(note: Note)

    @Query("SELECT * from notes WHERE remoteId = :remoteId AND (userId = :userId OR userId IS NULL) LIMIT 1")
    fun getNoteByRemoteId(remoteId: String, userId: String?): Flow<Note?>

    @Query("SELECT * from notes WHERE remoteId = :remoteId AND (userId = :userId OR userId IS NULL) LIMIT 1")
    suspend fun getNoteByRemoteIdSync(remoteId: String, userId: String?): Note?

    @Query("SELECT * from notes WHERE isTrashed = 0 AND (userId = :userId OR userId IS NULL) ORDER BY lastUpdateDate DESC")
    fun getAllNotes(userId: String?): Flow<List<Note>>

    @Query("SELECT * from notes WHERE isTrashed = 0 AND (userId = :userId OR userId IS NULL)")
    suspend fun getAllNotesSync(userId: String?): List<Note>

    @Query("SELECT * from notes WHERE isTrashed = 1 AND (userId = :userId OR userId IS NULL) ORDER BY deletedAt DESC")
    fun getTrashedNotes(userId: String?): Flow<List<Note>>

    @Query("SELECT * from notes WHERE isTrashed = 1 AND (userId = :userId OR userId IS NULL)")
    suspend fun getTrashedNotesSync(userId: String?): List<Note>

    @Query("SELECT COUNT(*) FROM notes WHERE isTrashed = 0 AND (userId = :userId OR userId IS NULL)")
    suspend fun getNotesCount(userId: String?): Int

    @Query("UPDATE notes SET isTrashed = 1, deletedAt = :now WHERE expireDate IS NOT NULL AND expireDate < :now AND isTrashed = 0 AND (userId = :userId OR userId IS NULL)")
    suspend fun moveExpiredNotesToTrash(now: Long, userId: String?)

    @Query("SELECT * FROM notes WHERE isTrashed = 1 AND deletedAt IS NOT NULL AND deletedAt < :cleanupThreshold AND (userId = :userId OR userId IS NULL)")
    suspend fun getPermanentlyExpiredNotes(cleanupThreshold: Long, userId: String?): List<Note>

    @Query("DELETE FROM notes WHERE isTrashed = 1 AND deletedAt IS NOT NULL AND deletedAt < :cleanupThreshold AND (userId = :userId OR userId IS NULL)")
    suspend fun deletePermanentlyExpiredNotes(cleanupThreshold: Long, userId: String?)

    @Query("DELETE FROM notes WHERE isTrashed = 1 AND (userId = :userId OR userId IS NULL)")
    suspend fun emptyTrash(userId: String?)

    @Query("DELETE FROM notes WHERE userId = :userId OR userId IS NULL")
    suspend fun deleteAllNotes(userId: String?)

    @Query("DELETE FROM notes WHERE isLocked = 0 AND (userId = :userId OR userId IS NULL)")
    suspend fun deleteAllNotesButLocked(userId: String?)

    @Query("SELECT * FROM notes WHERE expireDate IS NOT NULL AND expireDate < :now AND isTrashed = 0 AND (userId = :userId OR userId IS NULL)")
    suspend fun getExpiredNotes(now: Long, userId: String?): List<Note>

    @Transaction
    suspend fun mergeNotes(notesToDelete: List<Note>, mergedNote: Note) {
        notesToDelete.forEach { deleteNote(it) }
       insert(mergedNote)
    }

    @Query("SELECT * FROM notes WHERE (title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%') AND isTrashed = 0 AND (userId = :userId OR userId IS NULL)")
    fun searchNotes(query: String, userId: String?): Flow<List<Note>>

    @Query("UPDATE notes SET userId = :userId WHERE userId IS NULL")
    suspend fun migrateGuestNotes(userId: String)
}
