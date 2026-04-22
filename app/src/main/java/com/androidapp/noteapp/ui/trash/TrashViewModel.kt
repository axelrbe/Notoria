package com.androidapp.noteapp.ui.trash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.androidapp.noteapp.data.models.Note
import com.androidapp.noteapp.data.repositories.noteRepositories.NoteRepository
import com.androidapp.noteapp.ui.home.components.notes.Category
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TrashUiState(
    val trashNotes: List<Category> = emptyList(),
    val expandedNoteId: Int? = null,
    val isLoading: Boolean = true
)

@HiltViewModel
class TrashViewModel @Inject constructor(
    private val noteRepository: NoteRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TrashUiState())
    val uiState: StateFlow<TrashUiState> = _uiState

    init {
        getTrashedNotes()
    }

    private fun getTrashedNotes() {
        noteRepository.getTrashedNotes().map { notes ->
            notes
                .groupBy { it.theme }
                .toSortedMap(compareBy { it.topic })
                .map { (theme, notesByTheme) ->
                    Category(theme, notesByTheme)
                }
        }.onEach { sortedNotes ->
            _uiState.update {
                it.copy(
                    trashNotes = sortedNotes,
                    isLoading = false
                )
            }
        }.launchIn(viewModelScope)
    }

    fun toggleTrashNoteSize(noteId: Int) {
        _uiState.update {
            it.copy(
                expandedNoteId =
                    if (it.expandedNoteId == noteId) null
                    else noteId
            )
        }
    }

    fun restoreNote(note: Note) {
        viewModelScope.launch {
            noteRepository.updateNote(note.copy(isTrashed = false))
        }
    }

    fun deletePermanently(note: Note) {
        viewModelScope.launch {
            noteRepository.deleteNote(note)
        }
    }

    fun emptyTrash() {
        viewModelScope.launch {
            noteRepository.emptyTrash()
        }
    }
}
