package com.androidapp.noteapp.ui.user.auth

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import com.androidapp.noteapp.application.NoteApplication
import com.androidapp.noteapp.data.repositories.authRepositories.AuthRepository
import com.androidapp.noteapp.data.repositories.gameRepositories.GameRepository
import com.androidapp.noteapp.data.repositories.noteRepositories.NoteRepository
import com.androidapp.noteapp.utils.OneTimeEvent
import com.androidapp.noteapp.worker.SyncWorker
import dagger.hilt.android.internal.Contexts.getApplication
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val loginError: OneTimeEvent<String>? = null,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val noteRepository: NoteRepository,
    private val gameRepository: GameRepository,
    private val application: Application
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun onEmailChanged(email: String) {
        _state.update { it.copy(email = email, emailError = null) }
    }

    fun onPasswordChanged(password: String) {
        _state.update { it.copy(password = password, passwordError = null) }
    }

    fun onTogglePasswordVisibility() {
        _state.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onLogin() {
        val current = _state.value

        if (current.email.isBlank()) {
            _state.update { it.copy(emailError = "Email cannot be empty") }
            return
        }

        if (current.password.length < 6) {
            _state.update { it.copy(passwordError = "Password must be at least 6 characters") }
            return
        }

        loginWithEmail()
    }

    private fun loginWithEmail() = viewModelScope.launch {
        _state.update { it.copy(isLoading = true) }

        when (val result =
            authRepository.loginWithEmailAndPassword(_state.value.email, _state.value.password)) {
            is AuthRepository.AuthResult.Error -> {
                _state.update {
                    it.copy(
                        isLoading = false,
                        loginError = OneTimeEvent(result.message)
                    )
                }
            }

            is AuthRepository.AuthResult.Success -> {
                val uid = authRepository.getCurrentUser()?.uid
                if (uid != null) {
                    noteRepository.migrateGuestNotes(uid)
                    gameRepository.migrateGuestGames(uid)

                    val syncRequest = OneTimeWorkRequest.Builder(SyncWorker::class.java).build()
                    WorkManager.getInstance(application).enqueue(syncRequest)
                }
                _state.update { it.copy(isLoading = false) }
            }
        }
    }
}