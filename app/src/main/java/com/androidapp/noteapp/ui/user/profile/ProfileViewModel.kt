package com.androidapp.noteapp.ui.user.profile

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

data class ProfileUiState(
    val userEmail: String = "",
    val isLogoutDialogVisible: Boolean = false,
    val isPasswordDialogVisible: Boolean = false
)

sealed interface ProfileUiEvent {
    data class ShowSnackBar(val message: String) : ProfileUiEvent
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {
    private val _uiState: MutableStateFlow<ProfileUiState> = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _passwordUpdateResult = MutableStateFlow<Result<Unit>?>(null)
    val passwordUpdateResult: StateFlow<Result<Unit>?> = _passwordUpdateResult

    private val _uiEvent = MutableSharedFlow<ProfileUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()
    
    init {
        val user = firebaseAuth.currentUser
        _uiState.update { it.copy(userEmail = user?.email ?: "") }
    }

    fun updateEmail(newEmail: String) {
        val user = firebaseAuth.currentUser
        if (user != null) {
            viewModelScope.launch {
                try {
                    user.verifyBeforeUpdateEmail(newEmail).await()
                    Log.d("updateProfile", "email update with success")
                    _uiState.update { it.copy(userEmail = newEmail) }
                } catch (e: Exception) {
                    Log.d("updateProfile", "Error while updating the email: ${e.message}")
                }
            }
        } else {
            viewModelScope.launch {
                Log.d("updateProfile", "Utilisateur non connecté")
            }
        }
    }

    fun updatePassword(
        currentPassword: String,
        newPassword: String
    ) {
        val user = firebaseAuth.currentUser
        val email = user?.email

        if (user == null || email == null) {
            _passwordUpdateResult.value =
                Result.failure(Exception("Utilisateur non connecté"))
            return
        }

        viewModelScope.launch {
            try {
                val credential = EmailAuthProvider
                    .getCredential(email, currentPassword)
                user.reauthenticate(credential).await()
                user.updatePassword(newPassword).await()
                _passwordUpdateResult.value = Result.success(Unit)

                _uiEvent.emit(
                    ProfileUiEvent.ShowSnackBar("Mot de passe modifié avec succès !")
                )
            } catch (e: Exception) {
                _passwordUpdateResult.value = Result.failure(e)

                _uiEvent.emit(
                    ProfileUiEvent.ShowSnackBar(
                        e.message ?: "Erreur lors de la mise à jour !"
                    )
                )
            }
        }
    }

    fun onLogoutRequested() {
        _uiState.update { it.copy(isLogoutDialogVisible = true) }
    }

    fun dismissLogoutDialog() {
        _uiState.update { it.copy(isLogoutDialogVisible = false) }
    }

    fun onLogout() = viewModelScope.launch {
        _uiState.update { it.copy(isLogoutDialogVisible = false) }
        firebaseAuth.signOut()
    }

    fun onShowPasswordDialog() {
        _uiState.update { it.copy(isPasswordDialogVisible = true) }
    }

    fun onDismissPasswordDialog() {
        _uiState.update { it.copy(isPasswordDialogVisible = false) }
    }

    fun clearPasswordUpdateResult() {
        _passwordUpdateResult.value = null
    }
}
