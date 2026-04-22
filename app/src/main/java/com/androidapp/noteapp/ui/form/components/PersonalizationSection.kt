package com.androidapp.noteapp.ui.form.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.androidapp.noteapp.data.models.Theme
import com.androidapp.noteapp.ui.form.FormUiState
import com.androidapp.noteapp.ui.form.components.effects.EffectSelector
import com.androidapp.noteapp.ui.form.components.effects.NoteEffect
import com.androidapp.noteapp.ui.form.components.effects.getAllEffects
import com.androidapp.noteapp.ui.form.components.fonts.FontSelector
import com.androidapp.noteapp.ui.form.components.themes.ThemeSelector
import com.androidapp.noteapp.ui.form.components.themes.noteThemes
import com.androidapp.noteapp.ui.theme.NoteFont
import com.androidapp.noteapp.utils.toBrush

@Composable
fun PersonalizationSection(
    uiState: FormUiState,
    updateTheme: (Theme) -> Unit,
    onFontSelected: (NoteFont) -> Unit,
    onUpdateNoteEffect: (NoteEffect) -> Unit
) {
    var isFontSelectorVisible by remember { mutableStateOf(false) }
    var isEffectSelectorVisible by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ThemeSelector(
            themes = noteThemes,
            selectedTheme = uiState.noteTheme,
            onThemeSelected = updateTheme
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    isFontSelectorVisible = !isFontSelectorVisible
                    isEffectSelectorVisible = false
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    Icons.Default.TextFields,
                    null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Police")
            }
            OutlinedButton(
                onClick = {
                    isEffectSelectorVisible = !isEffectSelectorVisible
                    isFontSelectorVisible = false
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    Icons.Default.AutoAwesome,
                    null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Effets")
            }
        }
        AnimatedVisibility(
            visible = isFontSelectorVisible,
            enter = fadeIn() + expandVertically()
        ) {
            Box(modifier = Modifier.padding(8.dp)) {
                FontSelector(
                    onFontSelected = onFontSelected,
                    themeColor = uiState.noteTheme.toBrush(),
                    selectedFont = uiState.noteFont
                )
            }
        }
        AnimatedVisibility(
            visible = isEffectSelectorVisible,
            enter = fadeIn() + expandVertically()
        ) {
            Box(modifier = Modifier.padding(8.dp)) {
                EffectSelector(
                    effects = getAllEffects(),
                    selectedEffect = uiState.noteEffect,
                    onSelectedChanged = onUpdateNoteEffect,
                    color = uiState.noteTheme.toBrush()
                )
            }
        }
    }
}