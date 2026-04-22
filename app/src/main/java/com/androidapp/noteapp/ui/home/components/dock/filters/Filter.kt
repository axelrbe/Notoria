package com.androidapp.noteapp.ui.home.components.dock.filters

enum class Filter(val value: String) {
    Theme("Theme"),
    IsFavorite("Favoris"),
    IsLocked("Protégé"),
    CreateDate("Date de création"),
    UpdateDate("Date de mise à jour"),
}

fun getAllFilters(): List<Filter> = Filter.entries