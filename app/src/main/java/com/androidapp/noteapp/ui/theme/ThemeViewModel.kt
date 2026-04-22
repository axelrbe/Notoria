package com.androidapp.noteapp.ui.theme

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class ThemeViewModel @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : ViewModel() {

    private val _theme = MutableStateFlow(AppTheme.SYSTEM)
    val theme = _theme.asStateFlow()

    init {
        viewModelScope.launch {
            dataStore.data.collect { prefs ->
                val saved = prefs[stringPreferencesKey("app_theme")]
                _theme.value = saved?.let { AppTheme.valueOf(it) } ?: AppTheme.SYSTEM
            }
        }
    }

    fun setTheme(theme: AppTheme) {
        _theme.value = theme
        saveTheme(theme)
    }

    private fun saveTheme(theme: AppTheme) {
        viewModelScope.launch {
            dataStore.edit {
                it[stringPreferencesKey("app_theme")] = theme.name
            }
        }
    }
}