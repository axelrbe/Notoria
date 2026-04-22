package com.androidapp.noteapp.ui.history

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController

@Composable
fun HistoryScreen(
    navController: NavController,
    historyViewModel: HistoryViewModel = hiltViewModel()
) {
    val note by historyViewModel.note.collectAsState()
    val historyUiState by historyViewModel.uiState.collectAsStateWithLifecycle()

    note?.let {
        HistoryBody(
            historyUiState = historyUiState,
            navController = navController,
            onToggleExpand = historyViewModel::onExpandNote,
            onRestoreNote = historyViewModel::restoreVersion
        )
    }
}