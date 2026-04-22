package com.androidapp.noteapp.ui.form

import androidx.compose.ui.text.input.TextFieldValue
import com.androidapp.noteapp.fakes.FakeNoteHistoryRepository
import com.androidapp.noteapp.fakes.FakeNoteRepository
import com.androidapp.noteapp.utils.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FormViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: FormViewModel
    private lateinit var fakeNoteRepository: FakeNoteRepository
    private lateinit var fakeHistoryRepository: FakeNoteHistoryRepository

    @Before
    fun setup() {
        fakeNoteRepository = FakeNoteRepository()
        fakeHistoryRepository = FakeNoteHistoryRepository()
        viewModel = FormViewModel(
            noteRepository = fakeNoteRepository,
            noteHistoryRepository = fakeHistoryRepository
        )
    }

    @Test
    fun `canSave should be false initially`() = runTest {
        Assert.assertFalse(viewModel.canSave.value)
    }

    @Test
    fun `canSave should be true if title and content are long enough`() = runTest {
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.canSave.collect()
        }

        viewModel.updateTitle("Valid Title")
        viewModel.updateContent(TextFieldValue("Valid Content"))

        Assert.assertTrue(
            "Le bouton devrait être actif avec un titre et contenu valides",
            viewModel.canSave.value
        )

        collectJob.cancel()
    }

    @Test
    fun `canSave should be false if title is too short`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.canSave.collect()
        }

        viewModel.updateTitle("Ab")
        viewModel.updateContent(TextFieldValue("Valid content"))

        Assert.assertFalse(viewModel.canSave.value)
    }

    @Test
    fun `canSave should be false if content is too short`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.canSave.collect()
        }

        viewModel.updateTitle("Valid title")
        viewModel.updateContent(TextFieldValue("abc"))

        Assert.assertFalse(viewModel.canSave.value)
    }
}