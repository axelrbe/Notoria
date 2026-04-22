package com.androidapp.noteapp.ui.games.memory

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController

@Composable
fun MemoryScreen(
    navController: NavController,
    memoryViewModel: MemoryViewModel = hiltViewModel()
) {
    val uiState by memoryViewModel.uiState.collectAsStateWithLifecycle()

    MemoryBody(
        navController = navController,
        uiState = uiState,
        onStartGame = memoryViewModel::startGame,
        onBoxClick = memoryViewModel::onBoxClick,
        onPauseTimer = memoryViewModel::pauseTimer,
        onUnPauseTimer = memoryViewModel::unPauseTimer
    )
}
