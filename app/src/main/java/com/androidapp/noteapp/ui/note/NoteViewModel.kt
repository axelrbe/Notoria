package com.androidapp.noteapp.ui.note

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.androidapp.noteapp.application.IoDispatcher
import com.androidapp.noteapp.data.models.Note
import com.androidapp.noteapp.data.repositories.noteRepositories.NoteRepository
import com.androidapp.noteapp.utils.epochMillis
import com.androidapp.noteapp.utils.hashPassword
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NoteUiState(
    val noteTitle: String = "",
    val noteContent: String = "",
    val isLoading: Boolean = true,
    val noteToUnlock: Note? = null,
    val isPasswordDialogVisible: Boolean = false,
)

sealed interface NoteUiEvent {
    data class ShowSnackBar(val message: String) : NoteUiEvent
    object NavigateToHome : NoteUiEvent
}

@HiltViewModel
class NoteViewModel @Inject constructor(
    private val noteRepository: NoteRepository,
    savedStateHandle: SavedStateHandle,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {
    private val _uiState = MutableStateFlow(NoteUiState())
    val uiState: StateFlow<NoteUiState> = _uiState

    private val _uiEvent = MutableSharedFlow<NoteUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    // On utilise remoteId pour une stabilité parfaite durant la synchro
    private val remoteId: String = checkNotNull(savedStateHandle["noteId"])

    val note: StateFlow<Note?> = noteRepository.getNoteByRemoteId(remoteId)
        .onEach { note ->
            _uiState.update { it.copy(isLoading = false) }
            if (note != null && autoSaveJob?.isActive != true) {
                _uiState.update {
                    it.copy(
                        noteTitle = note.title,
                        noteContent = note.content
                    )
                }
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            null
        )

    private var autoSaveJob: Job? = null

    fun updateTitle(title: String) {
        _uiState.update { it.copy(noteTitle = title) }
        triggerAutoSave()
    }

    fun updateContent(content: String) {
        _uiState.update { it.copy(noteContent = content) }
        triggerAutoSave()
    }

    private fun triggerAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch(ioDispatcher) {
            delay(1000L)
            saveChanges()
        }
    }

    fun saveChanges() {
        val currentNote = note.value ?: return
        val state = _uiState.value

        if (state.noteTitle == currentNote.title && state.noteContent == currentNote.content) return

        viewModelScope.launch(ioDispatcher) {
            noteRepository.updateNote(
                currentNote.copy(
                    title = state.noteTitle,
                    content = state.noteContent,
                    lastUpdateDate = epochMillis
                )
            )
        }
    }

    fun toggleFavorite() {
        val currentNote = note.value ?: return
        viewModelScope.launch(ioDispatcher) {
            noteRepository.updateNote(currentNote.copy(isFavorite = !currentNote.isFavorite))
        }
    }

    fun deleteNote() {
        val currentNote = note.value ?: return
        viewModelScope.launch(ioDispatcher) {
            noteRepository.deleteNote(currentNote)
            _uiEvent.emit(NoteUiEvent.NavigateToHome)
        }
    }

    fun addProtection(password: String) {
        val currentNote = note.value ?: return
        viewModelScope.launch(ioDispatcher) {
            noteRepository.updateNote(
                currentNote.copy(
                    isLocked = true,
                    password = hashPassword(password)
                )
            )
        }
    }

    fun removeProtection() {
        val currentNote = note.value ?: return
        viewModelScope.launch(ioDispatcher) {
            noteRepository.updateNote(
                currentNote.copy(
                    isLocked = false,
                    password = ""
                )
            )
        }
    }

    fun requestPasswordToDelete(note: Note) {
        _uiState.update {
            it.copy(
                noteToUnlock = note,
                isPasswordDialogVisible = true
            )
        }
    }

    fun confirmDelete(password: String) {
        val noteToUnlock = _uiState.value.noteToUnlock ?: return
        if (noteToUnlock.password == hashPassword(password)) {
            _uiState.update { it.copy(isPasswordDialogVisible = false) }
            deleteNote()
        } else {
            viewModelScope.launch(ioDispatcher) {
                _uiEvent.emit(NoteUiEvent.ShowSnackBar("Mot de passe incorrect !"))
            }
        }
    }

    fun onDismissPasswordDialog() {
        _uiState.update { it.copy(isPasswordDialogVisible = false) }
    }
}
