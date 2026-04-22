package com.androidapp.noteapp.fakes

import com.androidapp.noteapp.data.repositories.authRepositories.AuthRepository
import com.google.firebase.auth.FirebaseUser
import org.mockito.Mockito.mock

class FakeAuthRepository : AuthRepository {
    private var currentUser: FirebaseUser? = null

    override suspend fun loginWithEmailAndPassword(email: String, password: String): AuthRepository.AuthResult {
        return AuthRepository.AuthResult.Error("Not implemented")
    }

    override fun getCurrentUser(): FirebaseUser? = currentUser

    fun setCurrentUser(user: FirebaseUser?) {
        currentUser = user
    }
}
