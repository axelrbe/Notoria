package com.androidapp.noteapp.gamesViewModelTest

import androidx.lifecycle.SavedStateHandle
import com.androidapp.noteapp.data.models.Game
import com.androidapp.noteapp.fakes.FakeAuthRepository
import com.androidapp.noteapp.fakes.FakeGameRepository
import com.androidapp.noteapp.ui.games.wordScramble.WordScrambleViewModel
import com.androidapp.noteapp.utils.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.lang.reflect.Field

@OptIn(ExperimentalCoroutinesApi::class)
class WordScrambleViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: WordScrambleViewModel
    private lateinit var fakeGameRepository: FakeGameRepository
    private lateinit var fakeAuthRepository: FakeAuthRepository
    private val gameId = "word_scramble"

    @Before
    fun setup() = runTest {
        fakeGameRepository = FakeGameRepository()
        fakeAuthRepository = FakeAuthRepository()

        val initialGame = Game(
            gameId = gameId,
            userId = "guest",
            gameName = "Word Scramble",
            bestScore = 0,
            playCount = 0,
            lastScore = 0,
            lastPlayed = 0L
        )
        fakeGameRepository.upsert(initialGame)

        viewModel = WordScrambleViewModel(
            gameRepository = fakeGameRepository,
            authRepository = fakeAuthRepository,
            savedStateHandle = SavedStateHandle(mapOf("gameId" to gameId)),
            ioDispatcher = mainDispatcherRule.testDispatcher
        )
        advanceUntilIdle()
    }

    private fun getCorrectAnswer(): String {
        val field: Field = WordScrambleViewModel::class.java.getDeclaredField("currentCorrectAnswer")
        field.isAccessible = true
        return field.get(viewModel) as String
    }

    @Test
    fun `startGame should initialize game state correctly`() = runTest {
        viewModel.startGame()
        runCurrent()

        val state = viewModel.uiState.value
        Assert.assertEquals(0, state.score)
        Assert.assertTrue(state.isGameActive)
        Assert.assertFalse(state.isGameOver)
        Assert.assertFalse(state.isGamePaused)
    }

    @Test
    fun `timer should decrement timeLeft over time expect when time is paused`() = runTest {
        viewModel.startGame()
        advanceTimeBy(5001)
        Assert.assertEquals("Le timer devrait être à 55", 55, viewModel.uiState.value.timeLeft)

        viewModel.pauseTimer()
        advanceTimeBy(5001)
        Assert.assertEquals("Le timer devrait toujours être à 55", 55, viewModel.uiState.value.timeLeft)

        viewModel.unPauseTimer()
        advanceTimeBy(5001)
        Assert.assertEquals("Le timer devrait être à 50", 50, viewModel.uiState.value.timeLeft)
    }

    @Test
    fun `game should end when timer reaches zero`() = runTest {
        viewModel.startGame()

        // Advance time by 60 seconds
        advanceTimeBy(61000)

        val state = viewModel.uiState.value
        Assert.assertEquals(0, state.timeLeft)
        Assert.assertFalse(state.isGameActive)
        Assert.assertTrue(state.isGameOver)
        Assert.assertFalse(state.isGamePaused)
    }

    @Test
    fun `only correct answer should increment score and generate new word`() = runTest {
        viewModel.startGame()
        runCurrent()

        val initialScrambleWord = viewModel.uiState.value.currentScrambleWord
        val correctAnswer = getCorrectAnswer()

        viewModel.onUserAnswerChanged("MAUVAISE")
        viewModel.submitAnswer()

        Assert.assertEquals("Le score devrait être de 0", 0, viewModel.uiState.value.score)
        Assert.assertEquals("Le mot à deviner ne devrait pas avoir changé", initialScrambleWord, viewModel.uiState.value.currentScrambleWord)

        viewModel.onUserAnswerChanged(correctAnswer)
        viewModel.submitAnswer()

        Assert.assertEquals("Le score devrait être de 1", 1, viewModel.uiState.value.score)
        Assert.assertNotEquals("Un nouveau mot devrait être généré", initialScrambleWord, viewModel.uiState.value.currentScrambleWord)
        Assert.assertEquals("Le mot trouvé doit être affiché dans lastWordToFind", correctAnswer, viewModel.uiState.value.lastWordToFind)
    }

    @Test
    fun `game over should save best score to repository`() = runTest {
        viewModel.startGame()

        repeat(2) {
            val answer = getCorrectAnswer()
            viewModel.onUserAnswerChanged(answer)
            viewModel.submitAnswer()
        }

        advanceTimeBy(61000)
        advanceUntilIdle()

        val game = fakeGameRepository.getGame(gameId, "guest")
        Assert.assertEquals("Le score devrait être 2", 2, game?.bestScore)
        Assert.assertEquals("PlayCount devrait être 1", 1, game?.playCount)
    }
}
