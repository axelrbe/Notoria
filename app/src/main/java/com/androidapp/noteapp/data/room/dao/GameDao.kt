package com.androidapp.noteapp.data.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.androidapp.noteapp.data.models.Game
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM game WHERE userId = :userId")
    fun getAllGames(userId: String): Flow<List<Game>>

    @Query("SELECT * FROM game WHERE userId = :userId")
    suspend fun getAllGamesSync(userId: String): List<Game>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(game: Game)

    @Query("SELECT * FROM game WHERE gameId = :id AND userId = :userId LIMIT 1")
    fun getGame(id: String, userId: String): Game?

    @Query("UPDATE game SET userId = :userId WHERE userId IS NULL")
    suspend fun migrateGuestGames(userId: String)
}
