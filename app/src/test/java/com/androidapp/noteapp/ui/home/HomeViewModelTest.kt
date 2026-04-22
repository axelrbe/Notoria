package com.androidapp.noteapp.ui.home

import com.androidapp.noteapp.data.models.Note
import com.androidapp.noteapp.data.models.Theme
import com.androidapp.noteapp.fakes.FakeNoteRepository
import com.androidapp.noteapp.ui.form.components.effects.NoteEffect
import com.androidapp.noteapp.ui.form.components.themes.noteThemes
import com.androidapp.noteapp.ui.theme.NoteFont
import com.androidapp.noteapp.utils.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: HomeViewModel
    private lateinit var fakeNoteRepository: FakeNoteRepository

    private val dummyTheme = Theme(colors = emptyList(), topic = "Work")
    private val dummyNote = Note(
        id = 1,
        title = "Test Note",
        content = "Content",
        saveDate = 1000L,
        lastUpdateDate = 1000L,
        theme = dummyTheme,
        isFavorite = false,
        isLocked = false,
        password = "",
        expireDate = null
    )

    @Before
    fun setup() {
        fakeNoteRepository = FakeNoteRepository()
        viewModel = HomeViewModel(
            noteRepository = fakeNoteRepository,
            ioDispatcher = mainDispatcherRule.testDispatcher
        )
    }

    @Test
    fun `initial list of notes should be empty`() = runTest {
        val state = viewModel.uiState.value
        assertEquals(0, state.categories.size)
    }

    @Test
    fun `insert note should add a note to the database and reflect in categories`() = runTest {
        fakeNoteRepository.insertNote(dummyNote)

        val state = viewModel.uiState.value
        assertEquals(1, state.categories.size)
        assertEquals("Work", state.categories[0].theme.topic)
        assertEquals("Test Note", state.categories[0].noteItems[0].title)
    }

    @Test
    fun `search query should filter categories`() = runTest {
        fakeNoteRepository.insertNote(dummyNote)
        fakeNoteRepository.insertNote(dummyNote.copy(id = 2, title = "Other Note"))

        viewModel.onSearchQueryChange("Test")

        val state = viewModel.uiState.value
        assertEquals(1, state.filteredCategories.size)
        assertEquals("Test Note", state.filteredCategories[0].noteItems[0].title)
    }

    @Test
    fun `deleteNote should remove note from repository`() = runTest {
        fakeNoteRepository.insertNote(dummyNote)
        viewModel.deleteNote(dummyNote)

        val state = viewModel.uiState.value
        assertEquals(0, state.categories.size)
    }

    @Test
    fun `toggleNoteSize should update expandedNoteId`() = runTest {
        viewModel.toggleNoteSize(1)
        assertEquals(1, viewModel.uiState.value.expandedNoteId)

        viewModel.toggleNoteSize(1)
        assertEquals(null, viewModel.uiState.value.expandedNoteId)
    }

    @Test
    fun `deleteNote should remove it from repository`() = runTest {
        val note = createNote(1, "Title", "Content")
        fakeNoteRepository.insertNote(note)

        viewModel.deleteNote(note)

        val allNotes = fakeNoteRepository.getAllNotes().first()
        Assert.assertTrue(allNotes.isEmpty())
    }

    @Test
    fun `mergeSelectedNotes should create a new note and delete originals`() = runTest {
        // Preparation
        val note1 = createNote(1, "Note 1", "Content 1")
        val note2 = createNote(2, "Note 2", "Content 2")
        fakeNoteRepository.insertNote(note1)
        fakeNoteRepository.insertNote(note2)

        // Simuler la sélection et le titre
        viewModel.toggleMergeSelection(1)
        viewModel.toggleMergeSelection(2)
        viewModel.updateMergedNoteTitle("Merged Note")

        // Action
        viewModel.mergeSelectedNotes(listOf(note1, note2))

        // Verification
        val allNotes = fakeNoteRepository.getAllNotes().first()
        assertEquals(1, allNotes.size)
        assertEquals("Merged Note", allNotes[0].title)
        Assert.assertTrue(allNotes[0].content.contains("Content 1"))
        Assert.assertTrue(allNotes[0].content.contains("Content 2"))
    }

    @Test
    fun `mergeSelectedNotes with short title should fail and show snackBar`() = runTest {
        val note1 = createNote(1, "Note 1", "Content 1")
        val note2 = createNote(2, "Note 2", "Content 2")
        fakeNoteRepository.insertNote(note1)
        fakeNoteRepository.insertNote(note2)

        viewModel.updateMergedNoteTitle("Hi") // Trop court
        viewModel.mergeSelectedNotes(listOf(note1, note2))

        val allNotes = fakeNoteRepository.getAllNotes().first()
        assertEquals(2, allNotes.size) // Rien n'a été fusionné
    }

    @Test
    fun `update note should change the current note in the database`() = runTest {
        val note = createNote(1, "Title", "Content")
        fakeNoteRepository.insertNote(note)

        var allNotes = fakeNoteRepository.getAllNotes().first()

        assertEquals(1, allNotes.size)
        assertEquals("Title", allNotes[0].title)
        assertEquals("Content", allNotes[0].content)

        val updatedNote = note.copy(title = "Updated Title", content = "Updated Content", theme = noteThemes[1], effect = NoteEffect.SNOW, font = NoteFont.LAVISHLYYOURS)
        fakeNoteRepository.updateNote(updatedNote)

        allNotes = fakeNoteRepository.getAllNotes().first()

        assertEquals(1, allNotes.size)
        assertEquals("Updated Title", allNotes[0].title)
        assertEquals("Updated Content", allNotes[0].content)
        assertEquals(noteThemes[1], allNotes[0].theme)
        assertEquals(NoteEffect.SNOW, allNotes[0].effect)
        assertEquals(NoteFont.LAVISHLYYOURS, allNotes[0].font)
    }


    private fun createNote(id: Int, title: String, content: String) = Note(
        id = id,
        title = title,
        content = content,
        saveDate = System.currentTimeMillis(),
        lastUpdateDate = System.currentTimeMillis(),
        theme = Theme(emptyList(), "Topic"),
        isFavorite = false,
        isLocked = false,
        password = "",
        expireDate = null
    )
}
