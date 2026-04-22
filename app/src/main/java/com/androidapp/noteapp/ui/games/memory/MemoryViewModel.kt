package com.androidapp.noteapp.ui.games.memory

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.androidapp.noteapp.application.IoDispatcher
import com.androidapp.noteapp.data.models.Game
import com.androidapp.noteapp.data.repositories.authRepositories.AuthRepository
import com.androidapp.noteapp.data.repositories.gameRepositories.GameRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

data class MemoryUiState(
    val currentGame: Game? = null,
    val score: Int = 0,
    val timeLeft: Int = 60,
    val isGameActive: Boolean = false,
    val isGameOver: Boolean = false,
    val isGamePaused: Boolean = false,
    val isShowingSequence: Boolean = false,
    val highlightedBoxIndex: Int? = null,
    val feedbackColorIsError: Boolean = false
)

@HiltViewModel
class MemoryViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    private val authRepository: AuthRepository,
    private val firebaseAuth: FirebaseAuth,
    savedStateHandle: SavedStateHandle,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {

    private val _uiState = MutableStateFlow(MemoryUiState())
    val uiState: StateFlow<MemoryUiState> = _uiState

    private val gameId: String = checkNotNull(savedStateHandle["gameId"])
    private var timerJob: Job? = null
    private var sequenceJob: Job? = null

    private val fullSequence = mutableListOf<Int>()
    private var userIndex = 0

    init {
        observeGame()
        syncStats()
    }

    private fun syncStats() {
        viewModelScope.launch(ioDispatcher) {
            gameRepository.syncGamesFromFirestore()
        }
    }

    private fun observeGame() {
        val userId = authRepository.getCurrentUser()?.uid ?: "guest"
        viewModelScope.launch(ioDispatcher) {
            gameRepository.getAllGames(userId).collect { games ->
                val game = games.find { it.gameId == gameId }
                _uiState.update { it.copy(currentGame = game) }
            }
        }
    }

    fun startGame() {
        fullSequence.clear()
        _uiState.update {
            it.copy(
                score = 0,
                timeLeft = 60,
                isGameActive = true,
                isGameOver = false,
                isGamePaused = false,
                isShowingSequence = false,
                highlightedBoxIndex = null,
                feedbackColorIsError = false
            )
        }
        startTimer()
        nextRound()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.timeLeft > 0 && _uiState.value.isGameActive) {
                delay(1000L)
                _uiState.update { it.copy(timeLeft = it.timeLeft - 1) }
            }
            if (_uiState.value.isGameActive && !_uiState.value.isGamePaused) {
                endGame()
            }
        }
    }

    fun pauseTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(isGamePaused = true) }
    }

    fun unPauseTimer() {
        _uiState.update { it.copy(isGamePaused = false) }
        startTimer()
    }

    private fun nextRound() {
        fullSequence.add(Random.nextInt(6))
        userIndex = 0
        showSequence()
    }

    private fun showSequence() {
        sequenceJob?.cancel()
        sequenceJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isShowingSequence = true,
                    highlightedBoxIndex = null,
                    feedbackColorIsError = false
                )
            }
            delay(500)

            for (boxIndex in fullSequence) {
                if (!_uiState.value.isGameActive) break
                _uiState.update { it.copy(highlightedBoxIndex = boxIndex) }
                delay(600)
                _uiState.update { it.copy(highlightedBoxIndex = null) }
                delay(200)
            }

            _uiState.update { it.copy(isShowingSequence = false) }
        }
    }

    fun onBoxClick(index: Int) {
        val state = _uiState.value
        if (!state.isGameActive || state.isGameOver || state.isShowingSequence) return

        viewModelScope.launch {
            _uiState.update { it.copy(highlightedBoxIndex = index) }
            delay(150)
            _uiState.update { it.copy(highlightedBoxIndex = null) }
        }

        if (index == fullSequence[userIndex]) {
            userIndex++
            if (userIndex >= fullSequence.size) {
                _uiState.update { it.copy(score = it.score + 1) }
                viewModelScope.launch {
                    delay(500)
                    nextRound()
                }
            }
        } else {
            handleError()
        }
    }

    private fun handleError() {
        viewModelScope.launch {
            _uiState.update { it.copy(feedbackColorIsError = true, highlightedBoxIndex = null) }
            delay(500)
            _uiState.update { it.copy(feedbackColorIsError = false) }
            fullSequence.clear()
            delay(500)
            nextRound()
        }
    }

    private fun endGame() {
        timerJob?.cancel()
        sequenceJob?.cancel()
        _uiState.update {
            it.copy(
                isGameActive = false,
                isGameOver = true,
                isGamePaused = false,
                isShowingSequence = false,
                highlightedBoxIndex = null
            )
        }
        saveScoreToDatabase()
    }

    private fun saveScoreToDatabase() {
        val currentUserId = firebaseAuth.currentUser?.uid ?: "guest"
        val score = _uiState.value.score

        viewModelScope.launch(ioDispatcher) {
            gameRepository.saveGameResult(currentUserId, gameId, score)
        }
    }
}
