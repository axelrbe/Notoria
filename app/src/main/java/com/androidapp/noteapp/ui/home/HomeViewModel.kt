package com.androidapp.noteapp.ui.home

import android.util.Log
import androidx.compose.ui.geometry.isEmpty
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.androidapp.noteapp.application.IoDispatcher
import com.androidapp.noteapp.data.models.Note
import com.androidapp.noteapp.data.repositories.gameRepositories.GameRepository
import com.androidapp.noteapp.data.repositories.noteRepositories.NoteRepository
import com.androidapp.noteapp.ui.home.components.notes.Category
import com.androidapp.noteapp.ui.home.components.dock.filters.Filter
import com.androidapp.noteapp.utils.epochMillis
import com.androidapp.noteapp.utils.getDateFormatted
import com.androidapp.noteapp.utils.hashPassword
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.Collator
import javax.inject.Inject

data class HomeUiState(
    val categories: List<Category> = emptyList(),
    val filteredCategories: List<Category> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: Filter? = null,
    val selectedFilterValues: List<String> = emptyList(),
    val expandedNoteId: Int? = null,
    val noteToUnlock: Note? = null,
    val isPasswordDialogVisible: Boolean = false,
    val selectedNoteIds: Set<Int> = emptySet(),
    val isMergeDialogVisible: Boolean = false,
    val mergedNoteTitle: String = "",
    val isLoading: Boolean = true
)

sealed interface HomeUiEvent {
    data class ShowSnackBar(val message: String) : HomeUiEvent
    data class NavigateToNote(val noteId: String) : HomeUiEvent
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val noteRepository: NoteRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    private val _uiEvent = MutableSharedFlow<HomeUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private val collator = Collator.getInstance().apply { strength = Collator.PRIMARY }

    private val isInitialSyncComplete = MutableStateFlow(false)

    init {
        observeNotes()
        syncData()
    }

    private fun syncData() {
        viewModelScope.launch {
            noteRepository.syncFromFirestore()
            isInitialSyncComplete.value = true
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeNotes() {
        // 1. Source unique pour toutes les notes
        val allNotesFlow = noteRepository.getAllNotes().distinctUntilChanged()

        // 2. Paramètres de filtrage extraits de l'UI State
        val queryFlow = uiState.map { it.searchQuery }.distinctUntilChanged()
        val filterFlow = uiState.map { it.selectedFilter }.distinctUntilChanged()

        // 3. Gestion indépendante du chargement lors du changement d'utilisateur
        noteRepository.getUserIdFlow()
            .distinctUntilChanged()
            .onEach { _uiState.update { it.copy(isLoading = true) } }
            .launchIn(viewModelScope)

        // 4. Logique centrale de filtrage et de groupement
        combine(
            allNotesFlow,
            queryFlow,
            filterFlow,
            isInitialSyncComplete
        ) { notes, query, filter, syncComplete ->

            // Calcul des catégories complètes (pour les valeurs de filtres)
            val allCategories = groupNotesIntoCategories(notes)

            // Application du filtrage (en mémoire pour plus de performance)
            val filteredNotes = when {
                filter != null -> notes.filter { applyFilter(it, filter, query) }
                query.isNotBlank() -> notes.filter {
                    it.title.contains(query, ignoreCase = true) ||
                            it.content.contains(query, ignoreCase = true)
                }

                else -> notes
            }

            // Groupement des résultats filtrés
            val filteredCategories = if (filteredNotes === notes) {
                allCategories // Optimisation : évite un re-calcul si aucune modification
            } else {
                groupNotesIntoCategories(filteredNotes)
            }

            // Mise à jour atomique de l'état
            _uiState.update { state ->
                state.copy(
                    categories = allCategories,
                    filteredCategories = filteredCategories,
                    isLoading = filteredCategories.isEmpty() && !syncComplete
                )
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Groupement optimisé des notes par thème
     */
    private fun groupNotesIntoCategories(notes: List<Note>): List<Category> {
        if (notes.isEmpty()) return emptyList()
        return notes
            .groupBy { it.theme }
            .map { (theme, notesByTheme) -> Category(theme, notesByTheme) }
            .sortedBy { it.theme.topic }
    }

    /**
     * Logique de filtrage extraite pour plus de clarté
     */
    private fun applyFilter(note: Note, filter: Filter, query: String): Boolean {
        return when (filter) {
            Filter.IsFavorite -> note.isFavorite
            Filter.IsLocked -> note.isLocked
            Filter.Theme -> query.isBlank() || collator.compare(note.theme.topic, query) == 0
            Filter.CreateDate -> query.isBlank() || collator.compare(
                getDateFormatted(note.saveDate),
                query
            ) == 0

            Filter.UpdateDate -> query.isBlank() || collator.compare(
                getDateFormatted(note.lastUpdateDate),
                query
            ) == 0
        }
    }

    fun onSelectFilter(selectedFilter: Filter?) {
        _uiState.update { state ->
            if (selectedFilter == null) {
                state.copy(
                    selectedFilter = null,
                    selectedFilterValues = emptyList(),
                    searchQuery = ""
                )
            } else {
                val values = extractFilterValues(state.categories, selectedFilter)
                val newQuery =
                    if (selectedFilter == Filter.IsFavorite || selectedFilter == Filter.IsLocked) {
                        selectedFilter.value
                    } else {
                        state.searchQuery
                    }
                state.copy(
                    selectedFilter = selectedFilter,
                    selectedFilterValues = values,
                    searchQuery = newQuery
                )
            }
        }
    }

    private fun extractFilterValues(categories: List<Category>, filter: Filter): List<String> {
        return categories
            .flatMap { it.noteItems }
            .mapNotNull { note ->
                when (filter) {
                    Filter.Theme -> note.theme.topic
                    Filter.CreateDate -> getDateFormatted(note.saveDate)
                    Filter.UpdateDate -> getDateFormatted(note.lastUpdateDate)
                    Filter.IsFavorite -> if (note.isFavorite) "Favoris" else null
                    Filter.IsLocked -> if (note.isLocked) "Protégé" else null
                }
            }
            .distinct()
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onClearSearch() {
        _uiState.update { it.copy(searchQuery = "") }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch(ioDispatcher) {
            noteRepository.deleteNote(note)
        }
        _uiState.update {
            it.copy(
                isPasswordDialogVisible = false,
                noteToUnlock = null
            )
        }
    }

    fun deleteAllNotes() {
        viewModelScope.launch(ioDispatcher) {
            noteRepository.deleteAllNotes()
        }
    }

    fun deleteAllNotesButLocked() {
        viewModelScope.launch(ioDispatcher) {
            noteRepository.deleteAllNotesButLocked()
        }
    }

    fun toggleNoteSize(noteId: Int) {
        _uiState.update {
            it.copy(
                expandedNoteId = if (it.expandedNoteId == noteId) null else noteId
            )
        }
    }

    fun openNote(note: Note) {
        viewModelScope.launch {
            _uiEvent.emit(HomeUiEvent.NavigateToNote(note.remoteId))
        }
    }

    fun confirmUnlock(enteredPassword: String) {
        val note = uiState.value.noteToUnlock ?: return

        if (note.password == hashPassword(enteredPassword)) {

            _uiState.update {
                it.copy(
                    isPasswordDialogVisible = false,
                    noteToUnlock = null
                )
            }
            viewModelScope.launch {
                _uiEvent.emit(HomeUiEvent.NavigateToNote(note.remoteId))
            }
        } else {
            Log.d("notePassword", "Mot de passe incorrect")
        }
    }

    fun onDismissPasswordDialog() {
        _uiState.update { it.copy(isPasswordDialogVisible = false) }
    }

    fun mergeSelectedNotes(notes: List<Note>) {
        if (notes.size < 2) return

        val mergedNote = Note(
            title = uiState.value.mergedNoteTitle,
            content = notes.joinToString("\n────────────────────\n") { it.content },
            saveDate = epochMillis,
            lastUpdateDate = epochMillis,
            theme = notes.first().theme,
            effect = notes.first().effect,
            font = notes.first().font,
            isFavorite = false,
            isLocked = false,
            password = "",
            expireDate = null
        )

        if (uiState.value.mergedNoteTitle.length in 3..50) {
            viewModelScope.launch(ioDispatcher) {
                noteRepository.mergeNotes(notes, mergedNote)
                clearMergeSelection()
                _uiEvent.emit(HomeUiEvent.ShowSnackBar("Note fusionnée avec succès !"))
            }
        } else {
            viewModelScope.launch(ioDispatcher) {
                _uiEvent.emit(HomeUiEvent.ShowSnackBar("Le titre doit faire entre 3 et 50 caractères !"))
            }
        }
    }

    fun toggleMergeSelection(noteId: Int) {
        _uiState.update {
            it.copy(
                selectedNoteIds = if (it.selectedNoteIds.contains(noteId)) {
                    it.selectedNoteIds - noteId
                } else {
                    it.selectedNoteIds + noteId
                }
            )
        }
    }

    fun clearMergeSelection() {
        _uiState.update { it.copy(selectedNoteIds = emptySet()) }
    }

    fun updateMergeDialogVisibility(isItVisible: Boolean) {
        _uiState.update { it.copy(isMergeDialogVisible = isItVisible) }
    }

    fun updateMergedNoteTitle(title: String) {
        _uiState.update { it.copy(mergedNoteTitle = title) }
    }

    fun requestUnlock(note: Note) {
        _uiState.update {
            it.copy(
                noteToUnlock = note,
                isPasswordDialogVisible = true
            )
        }
    }
}
