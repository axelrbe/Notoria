package com.androidapp.noteapp.data.repositories.authRepositories

import com.google.firebase.auth.FirebaseUser

interface AuthRepository {
    suspend fun loginWithEmailAndPassword(email: String, password: String): AuthResult
    fun getCurrentUser(): FirebaseUser?

    sealed class AuthResult {
        data class Success (val user: FirebaseUser) : AuthResult()
        data class Error(val message: String) : AuthResult()
    }
}
