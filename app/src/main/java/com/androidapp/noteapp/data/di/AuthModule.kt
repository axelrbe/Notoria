package com.androidapp.noteapp.data.di

import com.androidapp.noteapp.data.repositories.authRepositories.AuthRepository
import com.androidapp.noteapp.data.repositories.authRepositories.AuthRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@InstallIn(ViewModelComponent::class)
@Module
abstract class AuthModule {
    @Binds
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository
}