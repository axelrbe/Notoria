package com.androidapp.noteapp.ui.games.wordScramble

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController

@Composable
fun WordScrambleScreen(
    navController: NavController,
    wordScrambleViewModel: WordScrambleViewModel = hiltViewModel()
) {
    val wordScrambleUiState by wordScrambleViewModel.uiState.collectAsStateWithLifecycle()

    WordScrambleBody(
        navController,
        wordScrambleUiState,
        onStartGame = wordScrambleViewModel::startGame,
        onAnswerChanged = wordScrambleViewModel::onUserAnswerChanged,
        onSubmitAnswer = wordScrambleViewModel::submitAnswer,
        onSkipQuestion = wordScrambleViewModel::skipQuestion,
        onPauseTimer = wordScrambleViewModel::pauseTimer,
        onUnPauseTimer = wordScrambleViewModel::unPauseTimer
    )
}

