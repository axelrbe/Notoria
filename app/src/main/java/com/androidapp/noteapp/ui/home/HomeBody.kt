package com.androidapp.noteapp.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import com.androidapp.noteapp.data.models.Note
import com.androidapp.noteapp.navigation.AuthState
import com.androidapp.noteapp.navigation.NavDestinations
import com.androidapp.noteapp.ui.home.components.dock.HomeDock
import com.androidapp.noteapp.ui.home.components.dock.filters.Filter
import com.androidapp.noteapp.ui.home.components.notes.CategorizedListOfNotes
import com.androidapp.noteapp.ui.home.components.notes.EmptyListScreen
import com.androidapp.noteapp.ui.theme.AppTheme
import com.androidapp.noteapp.utils.reusables.AppBottomBar
import com.androidapp.noteapp.utils.reusables.AppTopBar
import com.androidapp.noteapp.utils.reusables.LoadingScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeBody(
    uiState: HomeUiState,
    authState: AuthState,
    onNoteClick: (Note, String) -> Unit,
    onToggleNoteSize: (Int) -> Unit,
    navController: NavController,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (Filter?) -> Unit,
    onRequestUnlock: (Note) -> Unit,
    onDeleteAllNotes: () -> Unit,
    onThemeSelected: (AppTheme) -> Unit,
    toggleMergeNotes: (Int) -> Unit,
    onMergeNote: (List<Note>) -> Unit,
    updateMergeDialogVisibility: (Boolean) -> Unit,
    onUpdateMergedNoteTitle: (String) -> Unit,
    snackBarHostState: SnackbarHostState,
    onClearMergeSelection: () -> Unit,
    onDeleteAllButLocked: () -> Unit,
    onClearSearch: () -> Unit,
) {
    if (uiState.isLoading) {
        LoadingScreen()
        return
    }

    val categorizedNoteList = uiState.filteredCategories

    Scaffold(
        snackbarHost = { SnackbarHost(snackBarHostState) },
        topBar = {
            AppTopBar(
                navigateBack = { navController.navigateUp() },
                isItMain = true,
                title = "Notes",
                onDeleteAllNotes = onDeleteAllNotes,
                onThemeSelected = onThemeSelected,
                isNoteListEmpty = categorizedNoteList.isEmpty() && uiState.searchQuery.isEmpty(),
                navigateToUserScreen = {
                    if (authState is AuthState.Authenticated) navController.navigate(
                        NavDestinations.Profile.route
                    ) else navController.navigate(NavDestinations.Login.route)
                },
                navigateToSettingsScreen = { navController.navigate(NavDestinations.Home.route) },
                navigateToTrashScreen = { navController.navigate(NavDestinations.Trash.route) },
                onMergeNotes = { updateMergeDialogVisibility(!uiState.isMergeDialogVisible) },
                onDeleteAllButLocked = onDeleteAllButLocked
            )
        },
        bottomBar = {
            AppBottomBar(
                navigateToUserScreen = {
                    if (authState is AuthState.Authenticated) navController.navigate(
                        NavDestinations.Profile.route
                    ) else navController.navigate(NavDestinations.Login.route)
                },
                navigateToMainScreen = { navController.navigate(NavDestinations.Home.route) },
                navigateToGameScreen = { navController.navigate(NavDestinations.Games.route) },
                navigateToFormScreen = { navController.navigate(NavDestinations.Form.route) }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (categorizedNoteList.isEmpty() && uiState.searchQuery.isEmpty()) {
                    EmptyListScreen(
                        navigateToForm = { navController.navigate(NavDestinations.Form.route) }
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp)
                            .zIndex(5f)
                    ) {
                        CategorizedListOfNotes(
                            uiState,
                            categorizedNoteList,
                            onToggleNoteSize = onToggleNoteSize,
                            onNoteClick = onNoteClick,
                            onRequestUnlock = onRequestUnlock,
                            isMergeNoteClicked = uiState.isMergeDialogVisible,
                            onToggleNoteSelection = toggleMergeNotes,
                            onClearSearch = onClearSearch
                        )
                    }
                }
            }

            HomeDock(
                modifier = Modifier.align(Alignment.BottomCenter),
                uiState = uiState,
                onMergeNote = onMergeNote,
                updateMergeDialogVisibility = updateMergeDialogVisibility,
                onUpdateMergedNoteTitle = onUpdateMergedNoteTitle,
                onClearMergeSelection = onClearMergeSelection,
                onSearchQueryChange = onSearchQueryChange,
                onSelectFilter = onSelectFilter,
                onClearSearch = onClearSearch,
                categorizedNoteList = categorizedNoteList
            )
        }
    }
}
