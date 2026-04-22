package com.androidapp.noteapp.ui.note

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.androidapp.noteapp.navigation.NavDestinations
import com.androidapp.noteapp.utils.dialogs.PasswordDialog

@Composable
fun NoteScreen(
    navController: NavController,
    noteViewModel: NoteViewModel = hiltViewModel()
) {
    val note by noteViewModel.note.collectAsStateWithLifecycle()
    val uiState by noteViewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isPasswordDialogVisible) {
        PasswordDialog(
            onDismiss = noteViewModel::onDismissPasswordDialog,
            onConfirm = noteViewModel::confirmDelete
        )
    }

    val snackBarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        noteViewModel.uiEvent.collect { event ->
            when (event) {
                is NoteUiEvent.ShowSnackBar -> {
                    snackBarHostState.showSnackbar(event.message)
                }
                is NoteUiEvent.NavigateToHome -> {
                    navController.navigate(NavDestinations.Home.route) {
                        popUpTo(NavDestinations.Home.route) { inclusive = true }
                    }
                }
            }
        }
    }

    NoteBody(
        note = note,
        uiState = uiState,
        snackBarHostState = snackBarHostState,
        navController = navController,
        onDeleteNote = {
            noteViewModel.deleteNote()
        },
        onCloseNote = {
            if (note != null) {
                noteViewModel.saveChanges()
            }
            navController.popBackStack()
        },
        onToggleFavorite = { noteViewModel.toggleFavorite() },
        addNoteProtection = { _, password -> noteViewModel.addProtection(password) },
        removeNoteProtection = { noteViewModel.removeProtection() },
        onUpdateTitle = noteViewModel::updateTitle,
        onUpdateContent = noteViewModel::updateContent,
        navigateToHistory = { 
            note?.remoteId?.let { remoteId ->
                navController.navigate("history/$remoteId") 
            }
        },
        onRequestUnlock = noteViewModel::requestPasswordToDelete
    )
}
