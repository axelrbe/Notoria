package com.androidapp.noteapp.ui.note

import androidx.lifecycle.SavedStateHandle
import com.androidapp.noteapp.data.models.Note
import com.androidapp.noteapp.data.models.Theme
import com.androidapp.noteapp.fakes.FakeNoteRepository
import com.androidapp.noteapp.utils.MainDispatcherRule
import com.androidapp.noteapp.utils.hashPassword
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NoteViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: NoteViewModel
    private lateinit var fakeRepository: FakeNoteRepository
    private val noteId = 1

    private val dummyNote = Note(
        id = noteId,
        title = "Initial Title",
        content = "Initial Content",
        saveDate = 1000L,
        lastUpdateDate = 1000L,
        theme = Theme(emptyList(), "Work"),
        isFavorite = false,
        isLocked = false,
        password = "",
        expireDate = null
    )

    @Before
    fun setup() = runTest {
        fakeRepository = FakeNoteRepository()
        fakeRepository.insertNote(dummyNote)

        viewModel = NoteViewModel(
            noteRepository = fakeRepository,
            savedStateHandle = SavedStateHandle(mapOf("noteId" to noteId)),
            ioDispatcher = UnconfinedTestDispatcher()
        )
    }

    @Test
    fun `viewModel should load note initially`() = runTest {
        // Collect from the StateFlow to trigger its collection (WhileSubscribed)
        // and allow onEach to update the uiState.
        val job = backgroundScope.launch {
            viewModel.note.collect()
        }
        runCurrent()

        val state = viewModel.uiState.value
        Assert.assertEquals("Initial Title", state.noteTitle)
        Assert.assertEquals("Initial Content", state.noteContent)

        job.cancel()
    }

    @Test
    fun `updateTitle should update state`() = runTest {
        viewModel.updateTitle("New Title")
        Assert.assertEquals("New Title", viewModel.uiState.value.noteTitle)
    }

    @Test
    fun `addProtection should hash password and lock note`() = runTest {
        val job = backgroundScope.launch {
            viewModel.note.collect()
        }
        runCurrent()

        val pass = "1234"
        viewModel.addProtection(pass)
        runCurrent()

        val currentNote = viewModel.note.value
        Assert.assertTrue("La note devrait être verrouillée", currentNote?.isLocked == true)
        Assert.assertEquals(hashPassword(pass), currentNote?.password)

        job.cancel()
    }

    @Test
    fun `removeProtection should clear password and unlock note`() = runTest {
        val job = backgroundScope.launch {
            viewModel.note.collect()
        }
        runCurrent()

        viewModel.addProtection("1234")
        runCurrent()
        viewModel.removeProtection()
        runCurrent()

        val currentNote = viewModel.note.value
        Assert.assertFalse("La note devrait être déverrouillée", currentNote?.isLocked == true)
        Assert.assertEquals("", currentNote?.password)

        job.cancel()
    }
}