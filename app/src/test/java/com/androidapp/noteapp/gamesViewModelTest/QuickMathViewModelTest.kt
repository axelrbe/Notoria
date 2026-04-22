package com.androidapp.noteapp.gamesViewModelTest

import androidx.lifecycle.SavedStateHandle
import com.androidapp.noteapp.data.models.Game
import com.androidapp.noteapp.fakes.FakeAuthRepository
import com.androidapp.noteapp.fakes.FakeGameRepository
import com.androidapp.noteapp.ui.games.quickMath.QuickMathViewModel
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

@OptIn(ExperimentalCoroutinesApi::class)
class QuickMathViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: QuickMathViewModel
    private lateinit var fakeGameRepository: FakeGameRepository
    private lateinit var fakeAuthRepository: FakeAuthRepository
    private val gameId = "quick_math"

    @Before
    fun setup() = runTest {
        fakeGameRepository = FakeGameRepository()
        fakeAuthRepository = FakeAuthRepository()
        
        val initialGame = Game(
            gameId = gameId,
            userId = "guest",
            gameName = "Quick Math",
            bestScore = 0,
            playCount = 0,
            lastScore = 0,
            lastPlayed = 0L
        )
        fakeGameRepository.upsert(initialGame)

        viewModel = QuickMathViewModel(
            gameRepository = fakeGameRepository,
            authRepository = fakeAuthRepository,
            savedStateHandle = SavedStateHandle(mapOf("gameId" to gameId)),
            ioDispatcher = mainDispatcherRule.testDispatcher
        )
        advanceUntilIdle()
    }

    @Test
    fun `startGame should initialize game state correctly`() = runTest {
        viewModel.startGame()

        val state = viewModel.uiState.value
        Assert.assertEquals(0, state.score)
        Assert.assertEquals(60, state.timeLeft)
        Assert.assertTrue(state.isGameActive)
        Assert.assertFalse(state.isGameOver)
        Assert.assertFalse(state.isGamePaused)
        Assert.assertTrue(state.currentQuestion.isNotEmpty())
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
    fun `only correct answer should increment score and generate new question`() = runTest {
        viewModel.startGame()
        val initialQuestion = viewModel.uiState.value.currentQuestion

        viewModel.onUserAnswerChanged("1000")
        viewModel.submitAnswer()

        Assert.assertEquals(0, viewModel.uiState.value.score)
        Assert.assertFalse(viewModel.uiState.value.currentQuestion != initialQuestion)
        Assert.assertEquals("", viewModel.uiState.value.userAnswer)

        val parts = initialQuestion.split(" ")
        val val1 = parts[0].toInt()
        val operator = parts[1]
        val val2 = parts[2].toInt()
        val result = if (operator == "+") val1 + val2 else val1 - val2

        viewModel.onUserAnswerChanged(result.toString())
        viewModel.submitAnswer()

        Assert.assertEquals(1, viewModel.uiState.value.score)
        Assert.assertTrue(viewModel.uiState.value.currentQuestion != initialQuestion)
        Assert.assertEquals("", viewModel.uiState.value.userAnswer)
    }

    @Test
    fun `game over should save best score to repository`() = runTest {
        advanceUntilIdle()

        viewModel.startGame()

        repeat(2) {
            val question = viewModel.uiState.value.currentQuestion
            val parts = question.split(" ")
            val val1 = parts[0].toInt()
            val val2 = parts[2].toInt()
            val result = if (parts[1] == "+") val1 + val2 else val1 - val2

            viewModel.onUserAnswerChanged(result.toString())
            viewModel.submitAnswer()
        }

        advanceTimeBy(61000)
        advanceUntilIdle()

        val game = fakeGameRepository.getGame(gameId, "guest")
        Assert.assertEquals("Le score devrait être 2", 2, game?.bestScore)
        Assert.assertEquals("PlayCount devrait être 1", 1, game?.playCount)
    }
}
