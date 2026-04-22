package com.androidapp.noteapp.ui.note.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.androidapp.noteapp.data.models.Note
import com.androidapp.noteapp.ui.note.NoteUiState

@Composable
fun NoteHeader(
    note: Note,
    uiState: NoteUiState,
    onCloseNote: () -> Unit,
    onUpdateTitle: (String) -> Unit,
    onToggleFavorite: (Note) -> Unit,
    updateIsUnlockAlertDisplay: (Boolean) -> Unit,
    isPasswordTextFieldVisible: Boolean,
    updateIsPasswordTextFieldVisible: (Boolean) -> Unit,
    noteFont: FontFamily?
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (uiState.noteTitle.length <= 20) 190.dp else 220.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val colorScheme = MaterialTheme.colorScheme
            val iconBackground = remember {
                Modifier.background(
                    colorScheme.surface.copy(alpha = 0.3f),
                    CircleShape
                )
            }

            IconButton(
                onClick = { onCloseNote() },
                modifier = iconBackground
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = { onToggleFavorite(note) },
                    modifier = iconBackground
                ) {
                    Icon(
                        if (note.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (note.isFavorite) Color.Red else MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = {
                        if (note.isLocked) updateIsUnlockAlertDisplay(true)
                        else updateIsPasswordTextFieldVisible(!isPasswordTextFieldVisible)
                    },
                    modifier = iconBackground
                ) {
                    Icon(
                        if (note.isLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                        contentDescription = "Security",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        BasicTextField(
            value = uiState.noteTitle,
            onValueChange = { if (it.length <= 40) onUpdateTitle(it) },
            cursorBrush = SolidColor(MaterialTheme.colorScheme.onSurface),
            textStyle = TextStyle(
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = noteFont
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(24.dp)
                .fillMaxWidth(),
            decorationBox = { innerTextField ->
                if (uiState.noteTitle.isEmpty()) {
                    Text(
                        "Titre",
                        style = TextStyle(
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            fontFamily = noteFont
                        )
                    )
                }
                innerTextField()
            }
        )
    }
}