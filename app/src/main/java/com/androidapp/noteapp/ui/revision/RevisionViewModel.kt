package com.androidapp.noteapp.ui.revision

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.androidapp.noteapp.data.models.Note
import com.androidapp.noteapp.data.repositories.noteRepositories.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RevisionUiState(
    val selectedWords: List<String> = emptyList(),
    val isRevisionStarted: Boolean = false
)

@HiltViewModel
class RevisionViewModel @Inject constructor(
    private val noteRepository: NoteRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(RevisionUiState())
    val uiState: StateFlow<RevisionUiState> = _uiState

    private val noteId: String = checkNotNull(savedStateHandle["noteId"])

    val note: StateFlow<Note?> =
        noteRepository.getNoteByRemoteId(noteId)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                null
            )

    fun toggleWord(word: String) {
        _uiState.update {
            it.copy(
                selectedWords = if (word in uiState.value.selectedWords) {
                    uiState.value.selectedWords - word
                } else {
                    uiState.value.selectedWords + word
                }

            )
        }
    }

    fun saveHiddenWords() {
        viewModelScope.launch(IO) {
            noteRepository.updateNote(
                note.value!!.copy(
                    revisionWords = uiState.value.selectedWords
                )
            )
        }
    }

    fun updateRevisionState() {
        _uiState.update {
            it.copy(
                isRevisionStarted = !uiState.value.isRevisionStarted
            )
        }
    }
}



