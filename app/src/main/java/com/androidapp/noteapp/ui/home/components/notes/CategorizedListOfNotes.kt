package com.androidapp.noteapp.ui.home.components.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.androidapp.noteapp.data.models.Note
import com.androidapp.noteapp.ui.home.HomeUiState
import com.androidapp.noteapp.ui.home.components.dock.searchBar.EmptySearchState
import com.androidapp.noteapp.utils.toBrush

@Composable
fun CategorizedListOfNotes(
    uiState: HomeUiState,
    categorizedNotes: List<Category>,
    onNoteClick: (Note, String) -> Unit,
    onToggleNoteSize: (Int) -> Unit,
    onRequestUnlock: (Note) -> Unit,
    isMergeNoteClicked: Boolean,
    onToggleNoteSelection: (Int) -> Unit,
    onClearSearch: () -> Unit
) {
    if (categorizedNotes.isEmpty() && uiState.searchQuery.isNotEmpty()) {
        EmptySearchState(
            query = uiState.searchQuery,
            onClearSearch = onClearSearch
        )
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 110.dp),
        ) {
            categorizedNotes.forEachIndexed { index, category ->
                // 1. En-tête de la catégorie (Haut de la carte)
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
                        shape = if (isLastNote) RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp)
                        else RoundedCornerShape(0.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = Color.Transparent)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(category.theme.toBrush())
                        ) {
                            NoteItem(
                                note = note,
                                isItLastNote = isLastNote,
                                isExpanded = uiState.expandedNoteId == note.id,
                                onToggleExpand = { onToggleNoteSize(note.id) },
                                onOpenNote = onNoteClick,
                                onRequestUnlock = onRequestUnlock,
                                isMergeNoteClicked = isMergeNoteClicked,
                                isChecked = uiState.selectedNoteIds.contains(note.id),
                                onCheckedChange = { onToggleNoteSelection(note.id) },
                                searchQuery = uiState.searchQuery
                            )
                        }
                    }
                }

                // 3. Séparateur et espace entre catégories
                item {
                    if (index < categorizedNotes.lastIndex) {
                        CategoryDivider()
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
