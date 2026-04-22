package com.androidapp.noteapp.ui.home

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.androidapp.noteapp.navigation.AuthState
import com.androidapp.noteapp.navigation.NavDestinations
import com.androidapp.noteapp.utils.dialogs.PasswordDialog
import com.androidapp.noteapp.ui.theme.ThemeViewModel

@Composable
fun HomeScreen(
    navController: NavController,
    homeViewModel: HomeViewModel = hiltViewModel(),
    themeViewModel: ThemeViewModel = hiltViewModel(),
    authState: AuthState
) {
    val homeUiState by homeViewModel.uiState.collectAsStateWithLifecycle()

    if (homeUiState.isPasswordDialogVisible) {
        PasswordDialog(
            onDismiss = homeViewModel::onDismissPasswordDialog,
            onConfirm = homeViewModel::confirmUnlock
        )
    }

    val snackBarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        homeViewModel.uiEvent.collect { event ->
            when (event) {
                is HomeUiEvent.ShowSnackBar -> {
                    snackBarHostState.showSnackbar(event.message)
                }
                is HomeUiEvent.NavigateToNote -> {
                    navController.navigate(NavDestinations.Note.route.replace("{noteId}",
                        event.noteId
                    ))
                }
            }
        }
    }

    HomeBody(
        uiState = homeUiState,
        authState = authState,
        navController = navController,
        onNoteClick = { note, _ -> homeViewModel.openNote(note) },
        onToggleNoteSize = homeViewModel::toggleNoteSize,
        onSearchQueryChange = homeViewModel::onSearchQueryChange,
        onSelectFilter = homeViewModel::onSelectFilter,
        onDeleteAllNotes = homeViewModel::deleteAllNotes,
        onThemeSelected = themeViewModel::setTheme,
        toggleMergeNotes = homeViewModel::toggleMergeSelection,
        onMergeNote = homeViewModel::mergeSelectedNotes,
        updateMergeDialogVisibility = homeViewModel::updateMergeDialogVisibility,
        onUpdateMergedNoteTitle = homeViewModel::updateMergedNoteTitle,
        snackBarHostState = snackBarHostState,
        onClearMergeSelection = homeViewModel::clearMergeSelection,
        onDeleteAllButLocked = homeViewModel::deleteAllNotesButLocked,
        onClearSearch = homeViewModel::onClearSearch,
        onRequestUnlock = homeViewModel::requestUnlock
    )
}
