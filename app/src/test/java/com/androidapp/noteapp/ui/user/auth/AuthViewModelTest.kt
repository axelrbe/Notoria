package com.androidapp.noteapp.ui.user.auth

import android.app.Application
import com.androidapp.noteapp.fakes.FakeAuthRepository
import com.androidapp.noteapp.fakes.FakeNoteRepository
import com.androidapp.noteapp.utils.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: AuthViewModel
    private lateinit var fakeAuthRepository: FakeAuthRepository
    private lateinit var fakeNoteRepository: FakeNoteRepository
    private lateinit var mockApplication: Application

    @Before
    fun setup() {
        fakeAuthRepository = FakeAuthRepository()
        fakeNoteRepository = FakeNoteRepository()
        mockApplication = mock(Application::class.java)

        viewModel = AuthViewModel(
            authRepository = fakeAuthRepository,
            noteRepository = fakeNoteRepository,
            application = mockApplication
        )
    }

    @Test
    fun `onEmailChanged should update state`() {
        viewModel.onEmailChanged("test@example.com")
        Assert.assertEquals("test@example.com", viewModel.state.value.email)
        Assert.assertNull(viewModel.state.value.emailError)
    }

    @Test
    fun `onPasswordChanged should update state`() {
        viewModel.onPasswordChanged("password123")
        Assert.assertEquals("password123", viewModel.state.value.password)
        Assert.assertNull(viewModel.state.value.passwordError)
    }

    @Test
    fun `onLogin with empty email should show error`() {
        viewModel.onEmailChanged("")
        viewModel.onLogin()
        Assert.assertEquals("Email cannot be empty", viewModel.state.value.emailError)
    }

    @Test
    fun `onLogin with short password should show error`() {
        viewModel.onEmailChanged("test@example.com")
        viewModel.onPasswordChanged("123")
        viewModel.onLogin()
        Assert.assertEquals("Password must be at least 6 characters", viewModel.state.value.passwordError)
    }
}
