package com.androidapp.noteapp.ui.games.quickMath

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

data class QuickMathUiState(
    val currentGame: Game? = null,
    val score: Int = 0,
    val timeLeft: Int = 60,
    val currentQuestion: String = "",
    val userAnswer: String = "",
    val isGameActive: Boolean = false,
    val isGameOver: Boolean = false,
    val isGamePaused: Boolean = false,
)

@HiltViewModel
class QuickMathViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    private val authRepository: AuthRepository,
    private val firebaseAuth: FirebaseAuth,
    savedStateHandle: SavedStateHandle,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuickMathUiState())
    val uiState: StateFlow<QuickMathUiState> = _uiState

    private val gameId: String = checkNotNull(savedStateHandle["gameId"])
    private var currentCorrectAnswer: Int = 0
    private var timerJob: Job? = null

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
        _uiState.update {
            it.copy(
                score = 0,
                timeLeft = 60,
                isGameActive = true,
                isGameOver = false,
                isGamePaused = false,
                userAnswer = ""
            )
        }
        generateQuestion()
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch{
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

    private fun generateQuestion() {
        val isAddition = Random.nextBoolean()
        val num1 = Random.nextInt(1, 51) // 1 à 50
        val num2 = Random.nextInt(1, 51)

        if (isAddition) {
            currentCorrectAnswer = num1 + num2
            _uiState.update { it.copy(currentQuestion = "$num1 + $num2 = ?") }
        } else {
            // Pour la soustraction, on s'assure que le résultat n'est pas négatif pour simplifier
            val big = maxOf(num1, num2)
            val small = minOf(num1, num2)
            currentCorrectAnswer = big - small
            _uiState.update { it.copy(currentQuestion = "$big - $small = ?") }
        }
        _uiState.update { it.copy(userAnswer = "") }
    }

    fun onUserAnswerChanged(input: String) {
        // On accepte uniquement les chiffres et le signe moins (au début)
        if (input.all { it.isDigit() || it == '-' }) {
            _uiState.update { it.copy(userAnswer = input) }
        }
    }

    fun submitAnswer() {
        val userInput = _uiState.value.userAnswer.toIntOrNull()
        if (userInput == currentCorrectAnswer) {
            _uiState.update { it.copy(score = it.score + 1) }
            generateQuestion()
        } else {
            _uiState.update { it.copy(userAnswer = "") }
        }
    }

    fun skipQuestion() {
        generateQuestion()
    }

    private fun endGame() {
        timerJob?.cancel()
        _uiState.update { it.copy(isGameActive = false, isGameOver = true, isGamePaused = false) }
        saveScoreToDatabase()
    }

    private fun saveScoreToDatabase() {
        val currentUserId = firebaseAuth.currentUser?.uid ?: "guest"
        val score = _uiState.value.score

        viewModelScope.launch(ioDispatcher) {
            gameRepository.saveGameResult(currentUserId, gameId, score)
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
