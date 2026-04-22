package com.androidapp.noteapp.ui.games

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController

@Composable
fun GameScreen(
    navController: NavController,
    gameViewModel: GameViewModel = hiltViewModel()
) {
    val gameUiState by gameViewModel.uiState.collectAsStateWithLifecycle()
    
    if (gameUiState.games.isNotEmpty()) {
        GameBody(navController, gameUiState.games)
    }
}
