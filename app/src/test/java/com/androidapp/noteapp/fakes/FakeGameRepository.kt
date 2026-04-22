package com.androidapp.noteapp.fakes

import com.androidapp.noteapp.data.models.Game
import com.androidapp.noteapp.data.repositories.gameRepositories.GameRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.util.concurrent.ConcurrentHashMap

class FakeGameRepository : GameRepository {
    private val games = ConcurrentHashMap<String, Game>()
    private val _gamesFlow = MutableStateFlow<Map<String, Game>>(emptyMap())

    override fun getAllGames(userId: String): Flow<List<Game>> = _gamesFlow.map { it.values.filter { g -> g.userId == userId } }

    override suspend fun upsert(game: Game) {
        games[game.gameId + "_" + game.userId] = game
        _gamesFlow.value = games.toMap()
    }

    override fun getGame(id: String, userId: String): Game? = games[id + "_" + userId]
}
