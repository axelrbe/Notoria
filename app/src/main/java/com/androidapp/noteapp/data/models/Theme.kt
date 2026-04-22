package com.androidapp.noteapp.data.models

data class Theme(
    val colors: List<Long> = emptyList(),
    val topic: String = ""
) {
    companion object {
        val DEFAULT = Theme(listOf(0xFF6200EE, 0xFF3700B3), "Default")
    }
}
