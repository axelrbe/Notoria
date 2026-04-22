package com.androidapp.noteapp.ui.form

import android.content.Context
import android.net.Uri
import androidx.compose.ui.text.input.TextFieldValue
import androidx.core.net.toUri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.androidapp.noteapp.data.models.Note
import com.androidapp.noteapp.data.models.NoteHistory
import com.androidapp.noteapp.data.models.Theme
import com.androidapp.noteapp.data.models.VoiceMemo
import com.androidapp.noteapp.data.repositories.noteHistoryRepositories.NoteHistoryRepository
import com.androidapp.noteapp.data.repositories.noteRepositories.NoteRepository
import com.androidapp.noteapp.ui.form.components.effects.NoteEffect
import com.androidapp.noteapp.ui.form.components.themes.noteThemes
import com.androidapp.noteapp.ui.theme.NoteFont
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class FormUiState(
    val mode: FormMode = FormMode.CREATE,
    val noteTitle: String = "",
    val noteContent: TextFieldValue = TextFieldValue(""),
    val noteTheme: Theme = noteThemes[0],
    val noteExpireDate: LocalDate? = null,
    val canSave: Boolean = false,
    val noteFont: NoteFont = NoteFont.SYSTEM,
    val noteEffect: NoteEffect = NoteEffect.NONE,
    val voiceMemos: List<VoiceMemo> = emptyList(),
    val photos: List<String> = emptyList()
)

enum class FormMode { CREATE, EDIT }

sealed interface FormUiEvent {
    data class ShowSnackBar(val message: String) : FormUiEvent
    data class NoteSaved(val remoteId: String) : FormUiEvent
}

@HiltViewModel
class FormViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val noteRepository: NoteRepository,
    private val noteHistoryRepository: NoteHistoryRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _uiState = MutableStateFlow(FormUiState())
    val uiState: StateFlow<FormUiState> = _uiState

    private val _uiEvent = MutableSharedFlow<FormUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private var originalNote: Note? = null
    private val remoteIdFromNav: String? = savedStateHandle["noteId"]

    init {
        remoteIdFromNav?.let { id ->
            viewModelScope.launch {
                noteRepository.getNoteByRemoteId(id).first()?.let { note ->
                    originalNote = note
                    _uiState.update {
                        it.copy(
                            mode = FormMode.EDIT,
                            noteTitle = note.title,
                            noteContent = TextFieldValue(note.content),
                            noteTheme = note.theme,
                            noteFont = note.font,
                            noteEffect = note.effect,
                            voiceMemos = note.voiceMemos,
                            photos = note.photos,
                            noteExpireDate = note.expireDate?.let {
                                Instant.ofEpochMilli(note.expireDate).atZone(ZoneId.systemDefault())
                                    .toLocalDate()
                            }
                        )
                    }
                }
            }
        }
    }

    val canSave: StateFlow<Boolean> =
        uiState
            .map {
                it.noteTitle.length > 2 && (it.noteContent.text.length > 3 || it.voiceMemos.isNotEmpty())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = false
            )

    fun saveNote() {
        viewModelScope.launch {
            val state = _uiState.value
            val now = System.currentTimeMillis()

            if (state.mode == FormMode.CREATE) {
                val newNote = Note(
                    title = state.noteTitle,
                    content = state.noteContent.text,
                    theme = state.noteTheme,
                    saveDate = now,
                    lastUpdateDate = now,
                    font = state.noteFont,
                    effect = state.noteEffect,
                    voiceMemos = state.voiceMemos,
                    photos = state.photos
                )
                noteRepository.insertNote(newNote)
                _uiEvent.emit(FormUiEvent.NoteSaved(newNote.remoteId))
            } else {
                originalNote?.let { oldNote ->
                    noteHistoryRepository.insertHistory(
                        NoteHistory(
                            noteRemoteId = oldNote.remoteId,
                            title = oldNote.title,
                            content = oldNote.content,
                            theme = oldNote.theme,
                            font = oldNote.font,
                            effect = oldNote.effect,
                            voiceMemos = oldNote.voiceMemos,
                            photos = oldNote.photos,
                            timestamp = oldNote.lastUpdateDate
                        )
                    )

                    val updatedNote = oldNote.copy(
                        title = state.noteTitle,
                        content = state.noteContent.text,
                        theme = state.noteTheme,
                        lastUpdateDate = now,
                        font = state.noteFont,
                        effect = state.noteEffect,
                        voiceMemos = state.voiceMemos,
                        photos = state.photos,
                        hasHistory = true
                    )
                    noteRepository.updateNote(updatedNote)
                    _uiEvent.emit(FormUiEvent.NoteSaved(updatedNote.remoteId))
                }
            }
        }
    }

    fun updateTitle(title: String) {
        _uiState.update { it.copy(noteTitle = title) }
    }

    fun updateContent(content: TextFieldValue) {
        _uiState.update { it.copy(noteContent = content) }
    }

    fun updateTheme(theme: Theme) {
        _uiState.update { it.copy(noteTheme = theme) }
    }

    fun updateFont(font: NoteFont) {
        _uiState.update { it.copy(noteFont = font) }
    }

    fun updateExpireDate(date: LocalDate?) {
        viewModelScope.launch {
            date?.let {
                _uiState.update { it.copy(noteExpireDate = date) }
            }
        }
    }

    fun updateNoteEffect(effect: NoteEffect) {
        _uiState.update { it.copy(noteEffect = effect) }
    }

    fun addVoiceMemo(voiceMemo: VoiceMemo) {
        _uiState.update { it.copy(voiceMemos = it.voiceMemos + voiceMemo) }
    }

    fun removeVoiceMemo(voiceMemo: VoiceMemo) {
        _uiState.update { it.copy(voiceMemos = it.voiceMemos - voiceMemo) }
    }

    fun addPhoto(uriString: String) {
        viewModelScope.launch {
            val uri = uriString.toUri()
            val internalPath = saveImageToInternalStorage(uri)
            if (internalPath != null) {
                _uiState.update { it.copy(photos = it.photos + internalPath) }
            }
        }
    }

    fun removePhoto(photo: String) {
        _uiState.update { it.copy(photos = it.photos - photo) }
    }

    private fun saveImageToInternalStorage(uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val fileName = "photo_${System.currentTimeMillis()}.jpg"
            val file = File(context.filesDir, "note_photos").apply { if (!exists()) mkdirs() }
            val targetFile = File(file, fileName)
            FileOutputStream(targetFile).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
            targetFile.absolutePath
        } catch (e: Exception) {
            null
        }
    }
}
