package com.androidapp.noteapp.ui.games.quickMath

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController

@Composable
fun QuickMathScreen(
    navController: NavController,
    quickMathViewModel: QuickMathViewModel = hiltViewModel()
) {
    val quickMathUiState by quickMathViewModel.uiState.collectAsStateWithLifecycle()

    QuickMathBody(
        navController = navController,
        uiState = quickMathUiState,
        onStartGame = quickMathViewModel::startGame,
        onAnswerChanged = quickMathViewModel::onUserAnswerChanged,
        onSubmitAnswer = quickMathViewModel::submitAnswer,
        onSkipQuestion = quickMathViewModel::skipQuestion,
        onPauseTimer = quickMathViewModel::pauseTimer,
        onUnPauseTimer = quickMathViewModel::unPauseTimer
    )
}
