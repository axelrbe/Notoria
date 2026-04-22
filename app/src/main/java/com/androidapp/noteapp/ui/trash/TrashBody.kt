package com.androidapp.noteapp.ui.trash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.androidapp.noteapp.R
import com.androidapp.noteapp.data.models.Note
import com.androidapp.noteapp.ui.home.components.notes.CategoryDivider
import com.androidapp.noteapp.ui.home.components.notes.CategoryHeader
import com.androidapp.noteapp.ui.home.components.notes.NoteItem
import com.androidapp.noteapp.ui.trash.components.TrashedNoteItem
import com.androidapp.noteapp.utils.reusables.AppAlertDialog
import com.androidapp.noteapp.utils.reusables.AppTopBar
import com.androidapp.noteapp.utils.reusables.LoadingScreen
import com.androidapp.noteapp.utils.toBrush

@Composable
fun TrashBody(
    navController: NavController,
    trashUiState: TrashUiState,
    onToggleTrashNoteSize: (Int) -> Unit,
    onRestoreNote: (Note) -> Unit,
    onDeletePermanently: (Note) -> Unit,
    onEmptyTrash: () -> Unit
) {
    if (trashUiState.isLoading) {
        LoadingScreen()
        return
    }

    val allTrashedNotes = trashUiState.trashNotes
    var isEmptyTrashClicked by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppTopBar(
                navigateBack = { navController.navigateUp() },
                isItMain = false,
                title = "Corbeille",
                onDeleteAllNotes = {},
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
        if (allTrashedNotes.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stringResource(R.string.no_trash_notes),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(48.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                            .padding(10.dp)
                    )

                    Text(
                        text = stringResource(R.string.trash_desc),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = stringResource(R.string.trash_desc_second_part),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = stringResource(R.string.swipe_trashed_notes_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 110.dp),
                ) {
                    allTrashedNotes.forEachIndexed { index, category ->
                        item(key = "header_${category.theme.topic}") {
                            ElevatedCard(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
                                colors = CardDefaults.elevatedCardColors(containerColor = Color.Transparent)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(category.theme.toBrush())
                                ) {
                                    CategoryHeader(
                                        text = category.theme.topic,
                                        brush = remember(category.theme) { category.theme.toBrush() }
                                    )
                                }
                            }
                        }

                        itemsIndexed(
                            items = category.noteItems,
                            key = { _, note -> note.id }
                        ) { noteIndex, note ->
                            val isLastNote = noteIndex == category.noteItems.size - 1

                            ElevatedCard(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                                shape = if (isLastNote) RoundedCornerShape(
                                    bottomStart = 12.dp,
                                    bottomEnd = 12.dp
                                )
                                else RoundedCornerShape(0.dp),
                                colors = CardDefaults.elevatedCardColors(containerColor = Color.Transparent)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(category.theme.toBrush())
                                ) {
                                    TrashedNoteItem(
                                        note,
                                        isItFirstNote = index == 0,
                                        isExpanded = trashUiState.expandedNoteId == note.id,
                                        onToggleExpand = { onToggleTrashNoteSize(note.id) },
                                        onRestoreNote = onRestoreNote,
                                        onDeletePermanently = onDeletePermanently
                                    )
                                }
                            }
                        }

                        // 3. Séparateur et espace entre catégories
                        item {
                            if (index < allTrashedNotes.lastIndex) {
                                CategoryDivider()
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }

                ElevatedButton(
                    enabled = allTrashedNotes.isNotEmpty(),
                    onClick = { isEmptyTrashClicked = true },
                    content = {
                        Text(
                            stringResource(R.string.empty_trash),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    elevation = ButtonDefaults.elevatedButtonElevation(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.tertiary,
                        disabledContentColor = MaterialTheme.colorScheme.primary,
                        disabledContainerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                AppAlertDialog(
                    show = isEmptyTrashClicked,
                    onConfirm = onEmptyTrash,
                    onDismiss = { isEmptyTrashClicked = false },
                    title = stringResource(R.string.empty_trash_alert_title),
                    message = stringResource(R.string.empty_trash_alert_content),
                    confirmText = stringResource(R.string.delete),
                    dismissText = stringResource(R.string.cancel),
                    mergeNoteTitle = "",
                    onUpdateMergedNoteTitle = {},
                    isItMerge = false,
                    isItDeleteAll = false,
                    onDeleteAllButLocked = {},
                    isItDeleteAllConfirmation = false
                )
            }
        }
    }
}
