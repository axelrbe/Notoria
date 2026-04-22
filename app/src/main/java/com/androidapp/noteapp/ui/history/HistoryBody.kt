package com.androidapp.noteapp.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.androidapp.noteapp.R
import com.androidapp.noteapp.data.models.NoteHistory
import com.androidapp.noteapp.ui.history.components.HistoryNoteItem
import com.androidapp.noteapp.utils.reusables.AppTopBar

@Composable
fun HistoryBody(
    navController: NavController,
    historyUiState: HistoryUiState,
    onToggleExpand: (Long) -> Unit,
    onRestoreNote: (NoteHistory) -> Unit
) {
    Scaffold(
        topBar = {
            AppTopBar(
                navigateBack = { navController.navigateUp() },
                isItMain = false,
                title = stringResource(R.string.history),
                onDeleteAllNotes = { },
                onThemeSelected = {},
                isNoteListEmpty = false,
                navigateToUserScreen = {},
                navigateToSettingsScreen = {},
                navigateToTrashScreen = {},
                onMergeNotes = {},
                onDeleteAllButLocked = { }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Restore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                        .padding(10.dp)
                )

                Text(
                    text = stringResource(R.string.history_screen_title),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = stringResource(R.string.history_screen_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                itemsIndexed(
                    items = historyUiState.noteHistory,
                    key = { _, item -> item.historyId }
                ) { index, noteHistory ->
                    val versionToCompareWith = if (index == 0) {
                        historyUiState.currentNote?.let { current ->
                            NoteHistory(
                                noteRemoteId = current.remoteId,
                                title = current.title,
                                content = current.content,
                                theme = current.theme,
                                font = current.font,
                                effect = current.effect,
                                voiceMemos = current.voiceMemos,
                                photos = current.photos,
                                timestamp = current.lastUpdateDate
                            )
                        }
                    } else {
                        historyUiState.noteHistory.getOrNull(index - 1)
                    }

                    HistoryNoteItem(
                        noteHistory = noteHistory,
                        previousHistory = versionToCompareWith,
                        isExpanded = historyUiState.expandedNoteTimestamp == noteHistory.timestamp,
                        onToggleExpand = { onToggleExpand(noteHistory.timestamp) },
                        onRestoreNote = onRestoreNote,
                        navigateBack = { navController.navigateUp() }
                    )
                }
            }
        }
    }
}
