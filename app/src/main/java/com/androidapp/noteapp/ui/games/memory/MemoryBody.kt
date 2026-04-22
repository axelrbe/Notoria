package com.androidapp.noteapp.ui.games.memory

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.androidapp.noteapp.R
import com.androidapp.noteapp.ui.games.components.GameOverScreen
import com.androidapp.noteapp.ui.games.components.StartScreen
import com.androidapp.noteapp.ui.games.memory.components.MemoryGameStartedScreen
import com.androidapp.noteapp.utils.reusables.AppTopBar

@Composable
fun MemoryBody(
    navController: NavController,
    uiState: MemoryUiState,
    onStartGame: () -> Unit,
    onBoxClick: (Int) -> Unit,
    onPauseTimer: () -> Unit,
    onUnPauseTimer: () -> Unit
) {
    val game = uiState.currentGame ?: return

    Scaffold(
        topBar = {
            AppTopBar(
                navigateBack = { navController.navigateUp() },
                isItMain = false,
                title = game.gameName,
                onDeleteAllNotes = {},
                onThemeSelected = {},
                isNoteListEmpty = false,
                navigateToUserScreen = {},
                navigateToSettingsScreen = {},
                navigateToTrashScreen = {},
                onMergeNotes = {},
                onDeleteAllButLocked = { }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            if (!uiState.isGameActive && !uiState.isGameOver) {
                StartScreen(
                    game.playCount,
                    game.bestScore,
                    game.lastScore,
                    onStartGame,
                    game.gameName,
                    stringResource(R.string.memory_game_desc)
                )
            } else if (uiState.isGameActive) {
                MemoryGameStartedScreen(uiState, onBoxClick, onPauseTimer, onUnPauseTimer)
            } else {
                GameOverScreen(uiState.score, onStartGame, navController)
            }
        }
    }
}
