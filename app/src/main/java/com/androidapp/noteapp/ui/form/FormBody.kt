package com.androidapp.noteapp.ui.form

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.androidapp.noteapp.R
import com.androidapp.noteapp.data.models.Theme
import com.androidapp.noteapp.data.models.VoiceMemo
import com.androidapp.noteapp.navigation.NavDestinations
import com.androidapp.noteapp.ui.form.components.PersonalizationSection
import com.androidapp.noteapp.ui.form.components.FormTextFields
import com.androidapp.noteapp.ui.form.components.effects.*
import com.androidapp.noteapp.ui.form.components.expiredDate.ExpireDateAddition
import com.androidapp.noteapp.ui.form.components.photos.PhotosSection
import com.androidapp.noteapp.ui.theme.NoteFont
import com.androidapp.noteapp.utils.reusables.AppAlertDialog
import com.androidapp.noteapp.utils.reusables.AppTopBar
import com.androidapp.noteapp.utils.toBrush
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormBody(
    uiState: FormUiState,
    updateTitle: (String) -> Unit,
    updateContent: (TextFieldValue) -> Unit,
    updateTheme: (Theme) -> Unit,
    onSaveNote: () -> Unit,
    navController: NavController,
    canSave: Boolean,
    updateExpireDate: (LocalDate?) -> Unit,
    snackBarHostState: SnackbarHostState,
    onFontSelected: (NoteFont) -> Unit,
    onUpdateNoteEffect: (NoteEffect) -> Unit,
    onAddVoiceMemo: (VoiceMemo) -> Unit,
    onRemoveVoiceMemo: (VoiceMemo) -> Unit,
    onAddPhoto: (String) -> Unit,
    onRemovePhoto: (String) -> Unit
) {
    var showSaveDialog by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackBarHostState) },
        topBar = {
            AppTopBar(
                navigateBack = { navController.navigateUp() },
                isItMain = false,
                title = if (uiState.mode == FormMode.CREATE) stringResource(R.string.new_note_title) else "Modifier",
                onDeleteAllNotes = {},
                onThemeSelected = {},
                navigateToSettingsScreen = {},
                navigateToUserScreen = {},
                navigateToTrashScreen = {},
                isNoteListEmpty = false,
                onMergeNotes = {},
                onDeleteAllButLocked = {},
            )
        },
        floatingActionButton = {
            if (canSave) {
                ExtendedFloatingActionButton(
                    onClick = {
                        if (uiState.mode == FormMode.EDIT) showSaveDialog = true
                        else {
                            onSaveNote()
                            navController.navigate(NavDestinations.Home.route)
                        }
                    },
                    icon = { Icon(Icons.AutoMirrored.Filled.Send, "Save note to database") },
                    text = {
                        if (uiState.mode == FormMode.EDIT) Text(stringResource(R.string.save))
                        else Text(stringResource(R.string.add))
                    },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(450.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.elevatedCardElevation(8.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(uiState.noteTheme.toBrush())
                    )

                    when (uiState.noteEffect) {
                        NoteEffect.SNOW -> SnowEffect()
                        NoteEffect.RAIN -> RainEffect()
                        NoteEffect.FIREFLIES -> FirefliesEffect()
                        NoteEffect.BUBBLES -> BubblesEffect()
                        NoteEffect.STARS -> StarsEffect()
                        NoteEffect.THUNDER -> ThunderEffect()
                        NoteEffect.LEAVES -> LeavesEffect()
                        else -> {}
                    }

                    FormTextFields(
                        uiState = uiState,
                        updateTitle = updateTitle,
                        updateContent = updateContent,
                        onRemoveVoiceMemo = onRemoveVoiceMemo,
                        onAddVoiceMemo = onAddVoiceMemo
                    )
                }
            }

            PersonalizationSection(
                uiState = uiState,
                updateTheme = updateTheme,
                onFontSelected = onFontSelected,
                onUpdateNoteEffect = onUpdateNoteEffect
            )

            Spacer(modifier = Modifier.height(16.dp))

            PhotosSection(
                uiState = uiState,
                onAddPhoto = onAddPhoto,
                onRemovePhoto = onRemovePhoto
            )

            Spacer(modifier = Modifier.height(16.dp))


            ExpireDateAddition(
                title = uiState.noteTitle,
                content = uiState.noteContent.text,
                expireDate = uiState.noteExpireDate,
                onExpireDateChange = updateExpireDate
            )

            Spacer(modifier = Modifier.height(150.dp))
        }
    }


    AppAlertDialog(
        show = showSaveDialog,
        title = stringResource(R.string.save_updated_note_alert_title),
        message = stringResource(R.string.save_updated_note_alert_content),
        confirmText = stringResource(R.string.confirm),
        dismissText = stringResource(R.string.cancel),
        onConfirm = {
            onSaveNote()
            navController.navigate(NavDestinations.Home.route)
            showSaveDialog = false
        },
        onDismiss = { showSaveDialog = false },
        mergeNoteTitle = "",
        onUpdateMergedNoteTitle = {},
        isItMerge = false,
        isItDeleteAll = false,
        onDeleteAllButLocked = {},
        isItDeleteAllConfirmation = false
    )
}
