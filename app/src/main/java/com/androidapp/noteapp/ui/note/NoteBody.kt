package com.androidapp.noteapp.ui.note

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.androidapp.noteapp.data.models.Note
import com.androidapp.noteapp.ui.form.components.effects.BubblesEffect
import com.androidapp.noteapp.ui.form.components.effects.FirefliesEffect
import com.androidapp.noteapp.ui.form.components.effects.LeavesEffect
import com.androidapp.noteapp.ui.form.components.effects.NoteEffect
import com.androidapp.noteapp.ui.form.components.effects.RainEffect
import com.androidapp.noteapp.ui.form.components.effects.SnowEffect
import com.androidapp.noteapp.ui.form.components.effects.StarsEffect
import com.androidapp.noteapp.ui.form.components.effects.ThunderEffect
import com.androidapp.noteapp.ui.note.components.LectureMode
import com.androidapp.noteapp.ui.note.components.MemoPager
import com.androidapp.noteapp.ui.note.components.NoteAlertDialogs
import com.androidapp.noteapp.ui.note.components.NoteContent
import com.androidapp.noteapp.ui.note.components.NoteFooter
import com.androidapp.noteapp.ui.note.components.NoteFooterActions
import com.androidapp.noteapp.ui.note.components.NoteHeader
import com.androidapp.noteapp.ui.note.components.PhotosGrid
import com.androidapp.noteapp.ui.theme.toFontFamily
import com.androidapp.noteapp.utils.audio.AndroidAudioPlayer
import com.androidapp.noteapp.utils.reusables.LoadingScreen
import com.androidapp.noteapp.utils.toBrush

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun NoteBody(
    note: Note?,
    uiState: NoteUiState,
    snackBarHostState: SnackbarHostState,
    navController: NavController,
    onRequestUnlock: (Note) -> Unit,
    onDeleteNote: (note: Note) -> Unit,
    onCloseNote: () -> Unit,
    onToggleFavorite: (Note) -> Unit,
    addNoteProtection: (Note, String) -> Unit,
    removeNoteProtection: (Note) -> Unit,
    onUpdateTitle: (String) -> Unit,
    onUpdateContent: (String) -> Unit,
    navigateToHistory: () -> Unit
) {
    if (uiState.isLoading) {
        LoadingScreen()
        return
    }

    Log.d("noteHistory", "note id is: ${note?.id}")

    val context = LocalContext.current
    val player = remember { AndroidAudioPlayer(context) }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var isPasswordTextFieldVisible by remember { mutableStateOf(false) }
    var isLockAlertDisplay by remember { mutableStateOf(false) }
    var isUnlockAlertDisplay by remember { mutableStateOf(false) }
    var notePassword by remember { mutableStateOf("") }
    var isRevisionBtnClicked by remember { mutableStateOf(false) }
    var isAutoScrollVisible by remember { mutableStateOf(false) }
    var isMemoPagerVisible by remember { mutableStateOf(false) }
    var isPhotosGridVisible by remember { mutableStateOf(false) }

    val pagerState = rememberPagerState(pageCount = { note?.voiceMemos?.size ?: 0 })

    val noteFont = remember(note?.font) { note?.font?.toFontFamily() }
    val backgroundBrush = remember(note?.theme) { note?.theme?.toBrush() }

    DisposableEffect(Unit) {
        onDispose { player.stop() }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackBarHostState) },
    ) { _ ->
        if (note != null) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.surface
            ) {
                AnimatedContent(
                    targetState = isAutoScrollVisible,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "LectureModeTransition"
                ) { targetIsAutoScroll ->
                    if (targetIsAutoScroll) {
                        LectureMode(
                            background = backgroundBrush ?: SolidColor(Color.Transparent),
                            updateIsAutoScrollVisibility = { isAutoScrollVisible = it },
                            content = uiState.noteContent
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(
                                    if (backgroundBrush != null) Modifier.background(
                                        backgroundBrush
                                    ) else Modifier
                                )
                        ) {
                            if (note.effect != NoteEffect.NONE) {
                                when (note.effect) {
                                    NoteEffect.SNOW -> SnowEffect()
                                    NoteEffect.RAIN -> RainEffect()
                                    NoteEffect.FIREFLIES -> FirefliesEffect()
                                    NoteEffect.BUBBLES -> BubblesEffect()
                                    NoteEffect.STARS -> StarsEffect()
                                    NoteEffect.THUNDER -> ThunderEffect()
                                    NoteEffect.LEAVES -> LeavesEffect()
                                }
                            }

                            Column(modifier = Modifier.fillMaxSize()) {
                                NoteHeader(
                                    note = note,
                                    uiState = uiState,
                                    noteFont = noteFont,
                                    onCloseNote = onCloseNote,
                                    onUpdateTitle = onUpdateTitle,
                                    onToggleFavorite = onToggleFavorite,
                                    updateIsUnlockAlertDisplay = { isUnlockAlertDisplay = it },
                                    isPasswordTextFieldVisible = isPasswordTextFieldVisible,
                                    updateIsPasswordTextFieldVisible = {
                                        isPasswordTextFieldVisible = it
                                    }
                                )

                                NoteContent(
                                    uiState = uiState,
                                    noteFont = noteFont,
                                    isPasswordTextFieldVisible = isPasswordTextFieldVisible,
                                    modifier = Modifier.weight(1f),
                                    notePassword = notePassword,
                                    updateNotePassword = { notePassword = it },
                                    updateIsLockAlertDisplay = { isLockAlertDisplay = it },
                                    onUpdateContent = onUpdateContent
                                )

                                AnimatedVisibility(
                                    visible = isMemoPagerVisible,
                                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                                ) {
                                    MemoPager(
                                        memos = note.voiceMemos,
                                        pagerState = pagerState,
                                        player = player
                                    )
                                }

                                AnimatedVisibility(
                                    visible = isPhotosGridVisible,
                                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                                ) {
                                    PhotosGrid(
                                        photos = note.photos
                                    )
                                }

                                val footerActions = remember(note) {
                                    NoteFooterActions(
                                        onDeleteClick = { showDeleteDialog = true },
                                        onHistoryClick = { navigateToHistory() },
                                        onEditClick = {
                                            if (note.isLocked) onRequestUnlock(note)
                                            else navController.navigate("form/${note.remoteId}")
                                        },
                                        onRevisionClick = { isRevisionBtnClicked = true },
                                        onAutoScrollToggle = { isAutoScrollVisible = !isAutoScrollVisible },
                                        onMemosToggle = { isMemoPagerVisible = !isMemoPagerVisible },
                                        onPhotosToggle = { isPhotosGridVisible = !isPhotosGridVisible }
                                    )
                                }

                                NoteFooter(
                                    note = note,
                                    actions = footerActions,
                                    isMemoPagerVisible = isMemoPagerVisible,
                                    isPhotosGridVisible = isPhotosGridVisible
                                )
                            }

                            NoteAlertDialogs(
                                note = note,
                                showDeleteDialog = showDeleteDialog,
                                isLockAlertDisplay = isLockAlertDisplay,
                                isUnlockAlertDisplay = isUnlockAlertDisplay,
                                isRevisionBtnClicked = isRevisionBtnClicked,
                                notePassword = notePassword,
                                onDeleteNote = onDeleteNote,
                                onCloseNote = onCloseNote,
                                addNoteProtection = addNoteProtection,
                                removeNoteProtection = removeNoteProtection,
                                navigateToRevision = { navController.navigate("revision/${note.id}") },
                                updateShowDeleteDialog = { showDeleteDialog = it },
                                updateIsPasswordTextFieldVisible = {
                                    isPasswordTextFieldVisible = it
                                },
                                updateIsLockAlertDisplay = { isLockAlertDisplay = it },
                                updateIsUnlockAlertDisplay = { isUnlockAlertDisplay = it },
                                updateIsRevisionBtnClicked = { isRevisionBtnClicked = it }
                            )
                        }
                    }
                }
            }
        }
    }
}
