package com.androidapp.noteapp.data.di

import android.app.Application
import androidx.room.Room
import com.androidapp.noteapp.data.repositories.gameRepositories.GameRepository
import com.androidapp.noteapp.data.repositories.gameRepositories.GameRepositoryImpl
import com.androidapp.noteapp.data.repositories.noteHistoryRepositories.NoteHistoryRepository
import com.androidapp.noteapp.data.repositories.noteHistoryRepositories.NoteHistoryRepositoryImpl
import com.androidapp.noteapp.data.repositories.noteRepositories.NoteRepository
import com.androidapp.noteapp.data.repositories.noteRepositories.NoteRepositoryImpl
import com.androidapp.noteapp.data.room.database.NoteDatabase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object AppModule {

    @Provides
    @Singleton
    fun provideNotesDatabase(app: Application): NoteDatabase {
        return Room.databaseBuilder(
            app,
            NoteDatabase::class.java,
            "note_database"
        )
            .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    @Singleton
    fun provideNoteDao(noteDb: NoteDatabase) = noteDb.noteDao()

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideNoteRepository(
        noteDb: NoteDatabase,
        firebaseAuth: FirebaseAuth,
        firestore: FirebaseFirestore
    ): NoteRepository {
        return NoteRepositoryImpl(
            noteDb.noteDao(), firebaseAuth, firestore
        )
    }

    @Provides
    @Singleton
    fun provideGameRepository(
        noteDb: NoteDatabase,
        firebaseAuth: FirebaseAuth,
        firestore: FirebaseFirestore
    ): GameRepository {
        return GameRepositoryImpl(noteDb.gameDao(), firebaseAuth, firestore)
    }

    @Provides
    @Singleton
    fun provideNoteHistoryRepository(
        noteDb: NoteDatabase,
        firebaseAuth: FirebaseAuth,
        firestore: FirebaseFirestore
    ): NoteHistoryRepository {
        return NoteHistoryRepositoryImpl(
            noteDb.noteHistoryDao(),
            firebaseAuth,
            firestore
        )
    }
}
