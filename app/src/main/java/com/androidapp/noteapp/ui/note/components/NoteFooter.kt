package com.androidapp.noteapp.ui.note.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhotoAlbum
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.androidapp.noteapp.data.models.Note

data class NoteFooterActions(
    val onDeleteClick: () -> Unit,
    val onHistoryClick: () -> Unit,
    val onEditClick: () -> Unit,
    val onRevisionClick: () -> Unit,
    val onAutoScrollToggle: () -> Unit,
    val onMemosToggle: () -> Unit,
    val onPhotosToggle: () -> Unit
)

@Composable
fun NoteFooter(
    note: Note,
    actions: NoteFooterActions,
    isMemoPagerVisible: Boolean,
    isPhotosGridVisible: Boolean,
    modifier: Modifier = Modifier
) {
    // Fond légèrement flouté ou semi-transparent plus marqué pour l'effet "Dock"
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.2f),
        tonalElevation = 8.dp,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = 12.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Actions secondaires (gauche)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FooterIconButton(
                        icon = Icons.Rounded.Delete,
                        contentDescription = "Supprimer",
                        onClick = actions.onDeleteClick,
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                    )
                    if (note.hasHistory) {
                        FooterIconButton(
                            icon = Icons.Rounded.History,
                            contentDescription = "Historique",
                            onClick = actions.onHistoryClick
                        )
                    }
                }

                // Action principale (centre - un peu plus grande)
                FooterIconButton(
                    icon = Icons.Rounded.EditNote,
                    contentDescription = "Modifier",
                    onClick = actions.onEditClick,
                    isSelected = true,
                    modifier = Modifier.scale(1.1f)
                )

                // Actions de contenu (droite)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FooterIconButton(
                        icon = Icons.Rounded.School,
                        contentDescription = "Révision",
                        onClick = actions.onRevisionClick
                    )

                    // Indicateurs d'état pour les mémos et photos
                    if (note.voiceMemos.isNotEmpty()) {
                        FooterIconButton(
                            icon = Icons.Rounded.Mic,
                            contentDescription = "Mémos",
                            onClick = actions.onMemosToggle,
                            isSelected = isMemoPagerVisible
                        )
                    }
                    if (note.photos.isNotEmpty()) {
                        FooterIconButton(
                            icon = Icons.Rounded.PhotoAlbum,
                            contentDescription = "Photos",
                            onClick = actions.onPhotosToggle,
                            isSelected = isPhotosGridVisible
                        )
                    }
                }
            }

            NoteDates(
                lastUpdateDate = note.lastUpdateDate,
                saveDate = note.saveDate,
                expireDate = note.expireDate
            )
        }
    }
}

@Composable
private fun FooterIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    tint: Color? = null
) {
    val haptic = LocalHapticFeedback.current

    // Animation de couleur fluide
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected)
            MaterialTheme.colorScheme.primaryContainer
        else
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        label = "bgColor"
    )

    val contentColor by animateColorAsState(
        targetValue = when {
            tint != null -> tint
            isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "contentColor"
    )

    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1f,
        label = "scale"
    )

    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onClick()
        },
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor,
        modifier = modifier
            .scale(scale)
            .padding(4.dp),
        tonalElevation = if (isSelected) 2.dp else 0.dp
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = contentColor,
            modifier = Modifier
                .padding(8.dp)
                .size(24.dp)
        )
    }
}