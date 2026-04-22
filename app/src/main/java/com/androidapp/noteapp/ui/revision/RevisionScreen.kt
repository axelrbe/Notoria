package com.androidapp.noteapp.ui.revision

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController

@Composable
fun RevisionScreen(
    navController: NavController,
    revisionViewModel: RevisionViewModel = hiltViewModel()
) {
    val note by revisionViewModel.note.collectAsState()
    val revisionUiState by revisionViewModel.uiState.collectAsStateWithLifecycle()

    note?.let {
        RevisionBody(
            uiState = revisionUiState,
            navController = navController,
            note = it,
            onToggleWords = revisionViewModel::toggleWord,
            onSaveHiddenWords = revisionViewModel::saveHiddenWords,
            onRevisionStarted = revisionViewModel::updateRevisionState
        )
    }
}