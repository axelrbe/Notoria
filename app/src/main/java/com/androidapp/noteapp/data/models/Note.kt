package com.androidapp.noteapp.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.androidapp.noteapp.ui.theme.NoteFont
import com.androidapp.noteapp.ui.form.components.effects.NoteEffect
import java.util.UUID

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val remoteId: String = UUID.randomUUID().toString(), // Identifiant unique et stable
    val userId: String? = null,
    val title: String = "",
    val content: String = "",
    val voiceMemos: List<VoiceMemo> = emptyList(),
    val saveDate: Long = 0L,
    val lastUpdateDate: Long = 0L,
    val theme: Theme = Theme.DEFAULT,
    val isFavorite: Boolean = false,
    val isLocked: Boolean = false,
    val password: String = "",
    val expireDate: Long? = null,
    val font: NoteFont = NoteFont.SYSTEM,
    val effect: NoteEffect = NoteEffect.NONE,
    val revisionWords: List<String> = emptyList(),
    val isTrashed: Boolean = false,
    val deletedAt: Long? = null,
    val hasHistory: Boolean = false,
    val photos: List<String> = emptyList()
)
