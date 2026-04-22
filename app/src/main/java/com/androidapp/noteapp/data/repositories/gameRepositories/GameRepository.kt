package com.androidapp.noteapp.data.repositories.gameRepositories

import com.androidapp.noteapp.data.models.Game
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    fun getAllGames(userId: String): Flow<List<Game>>
    suspend fun upsert(game: Game)
    fun getGame(id: String, userId: String): Game?
    suspend fun migrateGuestGames(userId: String)
    suspend fun syncGamesFromFirestore()
    suspend fun saveGameResult(userId: String, gameId: String, score: Int)
}
