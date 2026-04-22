package com.androidapp.noteapp.ui.games

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.androidapp.noteapp.data.models.Game
import com.androidapp.noteapp.data.repositories.authRepositories.AuthRepository
import com.androidapp.noteapp.data.repositories.gameRepositories.GameRepository
import com.androidapp.noteapp.ui.games.listOfGames.ListOfGames
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class GameUiState(
    val games: List<Game> = emptyList()
)

@HiltViewModel
class GameViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState

    init {
        // On utilise une approche réactive pour l'ID utilisateur
        observeUserAndGames()
    }

    private fun observeUserAndGames() {
        viewModelScope.launch {
            // On récupère l'ID utilisateur de manière réactive
            // Si authRepository n'a pas de Flow, on peut en simuler un ou utiliser l'ID actuel
            val currentUserId = authRepository.getCurrentUser()?.uid ?: "guest"

            // 1. Lancer la synchronisation Firestore IMMEDIATEMENT
            // C'est ce qui va remplir Room avec les données du device physique
            if (currentUserId != "guest") {
                launch {
                    gameRepository.syncGamesFromFirestore()
                }
            }

            // 2. S'assurer que les jeux existent en local (si Room est vide)
            // On le fait en parallèle
            launch(IO) {
                ensureLocalEntriesExist(currentUserId)
            }

            // 3. Observer les jeux de CET utilisateur
            // Dès que syncGamesFromFirestore() finit d'écrire dans Room,
            // ce Flow émettra les nouvelles valeurs vers l'UI (GameBody)
            gameRepository.getAllGames(currentUserId)
                .map { games ->
                    games.sortedBy { game ->
                        ListOfGames.entries.indexOfFirst { it.id == game.gameId }
                    }
                }
                .collect { sortedGames ->
                    _uiState.update { it.copy(games = sortedGames) }
                }
        }
    }

    private suspend fun ensureLocalEntriesExist(userId: String) {
        try {
            ListOfGames.entries.forEach { gameEnum ->
                val game = gameRepository.getGame(gameEnum.id, userId)
                if (game == null) {
                    gameRepository.upsert(
                        Game(
                            gameId = gameEnum.id,
                            userId = userId,
                            gameName = gameEnum.gameName,
                            lastScore = 0,
                            bestScore = 0,
                            playCount = 0,
                            lastPlayed = 0L
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
