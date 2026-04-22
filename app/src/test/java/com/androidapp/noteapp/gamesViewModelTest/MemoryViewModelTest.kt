package com.androidapp.noteapp.gamesViewModelTest

import androidx.lifecycle.SavedStateHandle
import com.androidapp.noteapp.data.models.Game
import com.androidapp.noteapp.fakes.FakeAuthRepository
import com.androidapp.noteapp.fakes.FakeGameRepository
import com.androidapp.noteapp.ui.games.memory.MemoryViewModel
import com.androidapp.noteapp.utils.MainDispatcherRule
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import java.lang.reflect.Field

@OptIn(ExperimentalCoroutinesApi::class)
class MemoryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: MemoryViewModel
    private lateinit var fakeGameRepository: FakeGameRepository
    private lateinit var fakeAuthRepository: FakeAuthRepository
    private val gameId = "memory_flash"
    private val userId = "test_user"

    @Before
    fun setup() = runTest {
        fakeGameRepository = FakeGameRepository()
        fakeAuthRepository = FakeAuthRepository()
        
        // Mock FirebaseUser to return our test userId
        val mockUser = mock(FirebaseUser::class.java)
        `when`(mockUser.uid).thenReturn(userId)
        fakeAuthRepository.setCurrentUser(mockUser)

        val initialGame = Game(
            gameId = gameId,
            userId = userId,
            gameName = "Memory Flash",
            bestScore = 0,
            playCount = 0,
            lastScore = 0,
            lastPlayed = 0L
        )
        fakeGameRepository.upsert(initialGame)

        viewModel = MemoryViewModel(
            gameRepository = fakeGameRepository,
            authRepository = fakeAuthRepository,
            savedStateHandle = SavedStateHandle(mapOf("gameId" to gameId)),
            ioDispatcher = mainDispatcherRule.testDispatcher
        )
        advanceUntilIdle()
    }

    private fun getFullSequence(): List<Int> {
        val field: Field = MemoryViewModel::class.java.getDeclaredField("fullSequence")
        field.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val internalList = field.get(viewModel) as List<Int>
        return internalList.toList()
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
        Assert.assertFalse(state.isShowingSequence)
    }

    @Test
    fun `correct answer should increment score and generate new sequence`() = runTest {
        viewModel.startGame()

        // On avance de 2s (assez pour montrer 1 élément (500ms + 600ms + 200ms))
        advanceTimeBy(2000)

        val sequence = getFullSequence()
        val correctIndex = sequence[0]

        viewModel.onBoxClick(correctIndex)

        // Attendre le feedback du clic (150ms) + le petit délai avant le round suivant (500ms)
        advanceTimeBy(1000)

        Assert.assertEquals("Le score devrait être de 1", 1, viewModel.uiState.value.score)
        Assert.assertEquals("La séquence devrait avoir 2 éléments", 2, getFullSequence().size)
    }

    @Test
    fun `game over should save best score to repository`() = runTest {
        viewModel.startGame()

        // Jouer 2 rounds
        repeat(2) {
            advanceTimeBy(2000) // Attendre affichage séquence
            val currentSeq = getFullSequence()

            currentSeq.forEach { boxIndex ->
                viewModel.onBoxClick(boxIndex)
                advanceTimeBy(200) // Feedback clic
            }
            advanceTimeBy(1000) // Passage au round suivant
        }

        Assert.assertEquals("Le score devrait être 2", 2, viewModel.uiState.value.score)

        // Maintenant on veut provoquer la fin du jeu, donc on avance de 60s
        advanceTimeBy(61000)
        advanceUntilIdle() // Ici c'est utile pour finir la sauvegarde IO

        val game = fakeGameRepository.getGame(gameId, userId)
        Assert.assertEquals("Le score dans le repo devrait être 2", 2, game?.bestScore)
    }
}
