package com.androidapp.noteapp.ui.trash.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material3.*
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.androidapp.noteapp.R
import com.androidapp.noteapp.data.models.Note
import com.androidapp.noteapp.ui.theme.toFontFamily
import com.androidapp.noteapp.utils.getDateFormatted
import com.androidapp.noteapp.utils.reusables.AppAlertDialog
import com.androidapp.noteapp.utils.toBrush

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrashedNoteItem(
    note: Note,
    isItFirstNote: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onRestoreNote: (Note) -> Unit,
    onDeletePermanently: (Note) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()
    val noteFont = note.font.toFontFamily()
    val backgroundBrush = remember(note.theme) { note.theme.toBrush() }

    var isDeletePermanently by remember { mutableStateOf(false) }
    var isRestoreNote by remember { mutableStateOf(false) }

    val swipeToDismissBoxState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    isRestoreNote = true
                    false
                }

                SwipeToDismissBoxValue.EndToStart -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    isDeletePermanently = true
                    false
                }

                else -> false
            }
        }
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        tonalElevation = 2.dp,
        shadowElevation = 1.dp
    ) {
        SwipeToDismissBox(
            state = swipeToDismissBoxState,
            backgroundContent = {
                val color = when (swipeToDismissBoxState.dismissDirection) {
                    SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.primaryContainer
                    SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.errorContainer
                    else -> Color.Transparent
                }
                val alignment = when (swipeToDismissBoxState.dismissDirection) {
                    SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                    SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                    else -> Alignment.Center
                }
                val icon = when (swipeToDismissBoxState.dismissDirection) {
                    SwipeToDismissBoxValue.StartToEnd -> Icons.Rounded.RestoreFromTrash
                    SwipeToDismissBoxValue.EndToStart -> Icons.Rounded.DeleteForever
                    else -> null
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(color)
                        .padding(horizontal = 24.dp),
                    contentAlignment = alignment
                ) {
                    icon?.let {
                        Icon(
                            imageVector = it,
                            contentDescription = null,
                            tint = if (color == MaterialTheme.colorScheme.errorContainer)
                                MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(backgroundBrush)
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                    .padding(16.dp)
            ) {
                // Header : Titre et Date d'expiration
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = note.title.ifEmpty { "Sans titre" },
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = noteFont,
                            fontSize = 20.sp
                        ),
                        maxLines = if (isExpanded) 3 else 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Suppression le ${getDateFormatted(note.deletedAt ?: 0L)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = noteFont,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Contenu (Aperçu ou complet)
                Box(
                    modifier = if (isExpanded) {
                        Modifier
                            .heightIn(max = 200.dp)
                            .verticalScroll(scrollState)
                    } else {
                        Modifier
                    }
                ) {
                    Text(
                        text = note.content,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = noteFont,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        ),
                        maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (note.photos.isNotEmpty()) {
                            MetaDataItem(icon = Icons.Default.Photo, count = note.photos.size)
                        }
                        if (note.voiceMemos.isNotEmpty()) {
                            MetaDataItem(icon = Icons.Default.Mic, count = note.voiceMemos.size)
                        }
                    }

                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleExpand()
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                AppAlertDialog(
                    show = isDeletePermanently,
                    onConfirm = { onDeletePermanently(note); isDeletePermanently = false },
                    onDismiss = { isDeletePermanently = false },
                    title = stringResource(R.string.delete_note_alert_title),
                    message = stringResource(R.string.delete_permanently_alert),
                    confirmText = stringResource(R.string.delete),
                    dismissText = stringResource(R.string.cancel),
                    isItMerge = false,
                    isItDeleteAll = false,
                    isItDeleteAllConfirmation = false,
                    onUpdateMergedNoteTitle = {},
                    onDeleteAllButLocked = {},
                    mergeNoteTitle = ""
                )

                AppAlertDialog(
                    show = isRestoreNote,
                    onConfirm = { onRestoreNote(note); isRestoreNote = false },
                    onDismiss = { isRestoreNote = false },
                    title = stringResource(R.string.restore_alert_title),
                    message = stringResource(R.string.restore_alert_content),
                    confirmText = stringResource(R.string.restore),
                    dismissText = stringResource(R.string.cancel),
                    isItMerge = false,
                    isItDeleteAll = false,
                    isItDeleteAllConfirmation = false,
                    onUpdateMergedNoteTitle = {},
                    onDeleteAllButLocked = {},
                    mergeNoteTitle = ""
                )
            }
        }
    }
}

@Composable
private fun MetaDataItem(icon: ImageVector, count: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        )
    }
}