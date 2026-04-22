package com.androidapp.noteapp.data.models

import androidx.room.Entity

@Entity(tableName = "game", primaryKeys = ["gameId", "userId"])
data class Game(
    val gameId: String = "",
    val userId: String = "",
    val gameName: String = "",
    val lastScore: Int = 0,
    val bestScore: Int = 0,
    val playCount: Int = 0,
    val lastPlayed: Long = 0L
)
