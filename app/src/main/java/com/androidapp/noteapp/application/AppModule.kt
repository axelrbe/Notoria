package com.androidapp.noteapp.application

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@InstallIn(SingletonComponent::class)
@Module
object AppModule {
    // Ce module est maintenant vide car les providers ont été déplacés dans data/di/AppModule.kt
    // pour éviter les duplications qui causaient l'erreur [Dagger/DuplicateBindings].
}
