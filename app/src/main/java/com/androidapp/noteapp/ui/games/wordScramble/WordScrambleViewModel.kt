package com.androidapp.noteapp.ui.games.wordScramble

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.androidapp.noteapp.application.IoDispatcher
import com.androidapp.noteapp.data.models.Game
import com.androidapp.noteapp.data.repositories.authRepositories.AuthRepository
import com.androidapp.noteapp.data.repositories.gameRepositories.GameRepository
import com.androidapp.noteapp.utils.listOfFrenchWords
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

data class WordScrambleUiState(
    val currentGame: Game? = null,
    val isGameActive: Boolean = false,
    val isGameOver: Boolean = false,
    val isGamePaused: Boolean = false,
    val score: Int = 0,
    val timeLeft: Int = 60,
    val currentScrambleWord: String = "",
    val userAnswer: String = "",
    val lastWordToFind: String = ""
)

@HiltViewModel
class WordScrambleViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    private val authRepository: AuthRepository,
    private val firebaseAuth: FirebaseAuth,
    savedStateHandle: SavedStateHandle,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {

    private val _uiState = MutableStateFlow(WordScrambleUiState())
    val uiState: StateFlow<WordScrambleUiState> = _uiState

    private val gameId: String = checkNotNull(savedStateHandle["gameId"])

    private var currentCorrectAnswer: String = ""
    private var lastWordToFind: String = ""
    private var timerJob: Job? = null
    private var listOfWords = mutableSetOf<String>()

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
        listOfWords.clear()
        _uiState.update {
            it.copy(
                score = 0,
                timeLeft = 60,
                isGameActive = true,
                isGameOver = false,
                isGamePaused = false,
                userAnswer = "",
                lastWordToFind = ""
            )
        }
        generateScrambleWord()
        startTimer()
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

    private fun generateScrambleWord() {
        var word = listOfFrenchWords.random()
        var attempts = 0

        while (listOfWords.contains(word) && attempts < 20) {
            word = listOfFrenchWords.random()
            attempts++
        }

        currentCorrectAnswer = word
        lastWordToFind = word
        listOfWords.add(word)

        var scrambled = word.toList().shuffled().joinToString("")

        attempts = 0
        while (scrambled == word && attempts < 10) {
            scrambled = word.toList().shuffled().joinToString("")
            attempts++
        }

        _uiState.update {
            it.copy(
                currentScrambleWord = scrambled,
                userAnswer = ""
            )
        }
    }

    fun onUserAnswerChanged(input: String) {
        if (input.length <= currentCorrectAnswer.length) {
            _uiState.update { it.copy(userAnswer = input.uppercase()) }
        }
    }

    fun submitAnswer() {
        val userInput = _uiState.value.userAnswer
        if (userInput == currentCorrectAnswer) {
            _uiState.update { it.copy(score = it.score + 1, lastWordToFind = lastWordToFind) }
            generateScrambleWord()
        } else {
            _uiState.update { it.copy(userAnswer = "") }
        }
    }

    fun skipQuestion() {
        _uiState.update { it.copy(lastWordToFind = lastWordToFind) }
        generateScrambleWord()
    }

    private fun endGame() {
        timerJob?.cancel()
        listOfWords.clear()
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
