package com.androidapp.noteapp.data.models

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.androidapp.noteapp.ui.theme.NoteFont
import com.androidapp.noteapp.ui.form.components.effects.NoteEffect

@Entity(
    tableName = "note_history",
    indices = [
        Index(value = ["noteRemoteId"]),
        Index(value = ["noteRemoteId", "timestamp"], unique = true)
    ]
)
data class NoteHistory(
    @PrimaryKey(autoGenerate = true)
    val historyId: Int = 0,
    val noteRemoteId: String,
    val title: String,
    val content: String,
    val theme: Theme,
    val font: NoteFont,
    val effect: NoteEffect,
    val voiceMemos: List<VoiceMemo>,
    val photos: List<String>,
    val timestamp: Long = System.currentTimeMillis()
) {
    constructor() : this(
        0,
        "",
        "",
        "",
        Theme.DEFAULT,
        NoteFont.SYSTEM,
        NoteEffect.NONE,
        emptyList(),
        emptyList(),
        0L,
    )
}
