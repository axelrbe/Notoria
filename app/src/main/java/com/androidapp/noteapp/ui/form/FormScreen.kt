package com.androidapp.noteapp.ui.form

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController

@Composable
fun FormScreen(
    navController: NavController,
    noteId: Int?,
    formViewModel: FormViewModel = hiltViewModel(),
) {
    val uiState by formViewModel.uiState.collectAsStateWithLifecycle()
    val canSave by formViewModel.canSave.collectAsStateWithLifecycle()
    val snackBarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        formViewModel.uiEvent.collect { event ->
            when (event) {
                is FormUiEvent.ShowSnackBar -> {
                    snackBarHostState.showSnackbar(event.message)
                }
                else -> {}
            }
        }
    }

    FormBody(
        uiState = uiState,
        navController = navController,
        updateTitle = formViewModel::updateTitle,
        updateContent = formViewModel::updateContent,
        updateTheme = formViewModel::updateTheme,
        updateExpireDate = formViewModel::updateExpireDate,
        onSaveNote = formViewModel::saveNote,
        canSave = canSave,
        snackBarHostState = snackBarHostState,
        onFontSelected = formViewModel::updateFont,
        onUpdateNoteEffect = formViewModel::updateNoteEffect,
        onAddVoiceMemo = formViewModel::addVoiceMemo,
        onRemoveVoiceMemo = formViewModel::removeVoiceMemo,
        onAddPhoto = formViewModel::addPhoto,
        onRemovePhoto = formViewModel::removePhoto
    )
}