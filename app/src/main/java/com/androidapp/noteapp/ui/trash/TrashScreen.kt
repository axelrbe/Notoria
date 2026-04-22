package com.androidapp.noteapp.ui.trash

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController

@Composable
fun TrashScreen(
    navController: NavController,
    trashViewModel: TrashViewModel = hiltViewModel()
) {
    val uiState by trashViewModel.uiState.collectAsStateWithLifecycle()

    TrashBody(
        navController = navController,
        trashUiState = uiState,
        onToggleTrashNoteSize = trashViewModel::toggleTrashNoteSize,
        onRestoreNote = trashViewModel::restoreNote,
        onDeletePermanently = trashViewModel::deletePermanently,
        onEmptyTrash = trashViewModel::emptyTrash
    )
}