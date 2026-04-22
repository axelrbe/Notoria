package com.androidapp.noteapp.ui.history

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.androidapp.noteapp.data.models.Note
import com.androidapp.noteapp.data.models.NoteHistory
import com.androidapp.noteapp.data.repositories.noteHistoryRepositories.NoteHistoryRepository
import com.androidapp.noteapp.data.repositories.noteRepositories.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistoryUiState(
    val currentNote: Note? = null,
    val noteHistory: List<NoteHistory> = emptyList(),
    val expandedNoteTimestamp: Long? = null,
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val noteHistoryRepository: NoteHistoryRepository,
    private val noteRepository: NoteRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val remoteId: String = checkNotNull(savedStateHandle["noteId"])
    private val _expandedNoteTimestamp = MutableStateFlow<Long?>(null)

    val note: StateFlow<Note?> = noteRepository.getNoteByRemoteId(remoteId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HistoryUiState> = note
        .filterNotNull()
        .flatMapLatest { currentNote ->
            combine(
                noteHistoryRepository.getHistoryForNote(currentNote.remoteId),
                _expandedNoteTimestamp
            ) { history, expandedTimestamp ->
                HistoryUiState(
                    currentNote = currentNote,
                    noteHistory = history,
                    expandedNoteTimestamp = expandedTimestamp
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun restoreVersion(history: NoteHistory) {
        viewModelScope.launch {
            val currentNote = note.value ?: return@launch

            // Sauvegarde de la version actuelle dans l'historique avant de l'écraser
            noteHistoryRepository.insertHistory(
                NoteHistory(
                    noteRemoteId = currentNote.remoteId,
                    title = currentNote.title,
                    content = currentNote.content,
                    theme = currentNote.theme,
                    font = currentNote.font,
                    effect = currentNote.effect,
                    voiceMemos = currentNote.voiceMemos,
                    photos = currentNote.photos,
                    timestamp = currentNote.lastUpdateDate
                )
            )

            // Restauration de la version choisie
            noteRepository.updateNote(
                currentNote.copy(
                    title = history.title,
                    content = history.content,
                    theme = history.theme,
                    font = history.font,
                    effect = history.effect,
                    voiceMemos = history.voiceMemos,
                    photos = history.photos,
                    lastUpdateDate = System.currentTimeMillis(),
                    hasHistory = true
                )
            )
            // Suppression de la version restaurée par son timestamp (plus stable que historyId)
            noteHistoryRepository.deleteHistoryByTimestamp(history.noteRemoteId, history.timestamp)
        }
    }

    fun onExpandNote(timestamp: Long) {
        _expandedNoteTimestamp.update {
            if (it == timestamp) null else timestamp
        }
    }
}
