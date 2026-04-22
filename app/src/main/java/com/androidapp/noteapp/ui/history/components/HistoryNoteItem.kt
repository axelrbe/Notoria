package com.androidapp.noteapp.ui.history.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.androidapp.noteapp.R
import com.androidapp.noteapp.data.models.NoteHistory
import com.androidapp.noteapp.ui.form.components.effects.BubblesEffect
import com.androidapp.noteapp.ui.form.components.effects.FirefliesEffect
import com.androidapp.noteapp.ui.form.components.effects.LeavesEffect
import com.androidapp.noteapp.ui.form.components.effects.NoteEffect
import com.androidapp.noteapp.ui.form.components.effects.RainEffect
import com.androidapp.noteapp.ui.form.components.effects.SnowEffect
import com.androidapp.noteapp.ui.form.components.effects.StarsEffect
import com.androidapp.noteapp.ui.form.components.effects.ThunderEffect
import com.androidapp.noteapp.ui.theme.toFontFamily
import com.androidapp.noteapp.utils.getDateFormatted
import com.androidapp.noteapp.utils.reusables.AppAlertDialog
import com.androidapp.noteapp.utils.toBrush

@Composable
fun HistoryNoteItem(
    noteHistory: NoteHistory,
    previousHistory: NoteHistory?,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onRestoreNote: (NoteHistory) -> Unit,
    navigateBack: () -> Unit
) {
    val scrollState = rememberScrollState()
    val noteFont = noteHistory.font.toFontFamily()
    val backgroundBrush = remember(noteHistory.theme) { noteHistory.theme.toBrush() }
    var isRestoreBtnClicked by remember { mutableStateOf(false) }

    val rotationState by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "RotationAnimation"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onToggleExpand() }
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ),
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 2.dp,
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .background(backgroundBrush)
        ) {
            // Background Effects Layer
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .blur(1.5.dp)
            ) {
                when (noteHistory.effect) {
                    NoteEffect.SNOW -> SnowEffect()
                    NoteEffect.RAIN -> RainEffect()
                    NoteEffect.FIREFLIES -> FirefliesEffect()
                    NoteEffect.BUBBLES -> BubblesEffect()
                    NoteEffect.STARS -> StarsEffect()
                    NoteEffect.THUNDER -> ThunderEffect()
                    NoteEffect.LEAVES -> LeavesEffect()
                    else -> {}
                }
            }

            // Dark Overlay for readability
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surface.copy(0.1f),
                                MaterialTheme.colorScheme.surface.copy(0.3f)
                            )
                        )
                    )
            )

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = noteHistory.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = noteFont,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 20.sp,
                                letterSpacing = 0.5.sp
                            ),
                            maxLines = if (isExpanded) 3 else 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = noteHistory.content,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = noteFont,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 22.sp
                            ),
                            maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = if (isExpanded) Modifier
                                .heightIn(max = 250.dp)
                                .verticalScroll(scrollState)
                                .graphicsLayer(alpha = 0.9f)
                            else Modifier.graphicsLayer(alpha = 0.9f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                ChangesIndicator(
                    currentVersion = noteHistory,
                    previousVersion = previousHistory,
                    isExpanded = isExpanded,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = getDateFormatted(noteHistory.timestamp),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            isRestoreBtnClicked = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.onSurface,
                            contentColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(
                            Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            stringResource(R.string.restore),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    IconButton(
                        onClick = onToggleExpand,
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.onSurface.copy(0.2f), CircleShape)
                    ) {
                        Icon(
                            Icons.Rounded.KeyboardArrowDown,
                            contentDescription = if (isExpanded) "Collapse" else "Expand",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .size(24.dp)
                                .rotate(rotationState)
                        )
                    }
                }

                AppAlertDialog(
                    show = isRestoreBtnClicked,
                    title = "Restorer: ${previousHistory?.title}",
                    message = stringResource(R.string.restore_note_alert_content),
                    confirmText = stringResource(R.string.restore),
                    dismissText = stringResource(R.string.cancel),
                    onConfirm = {
                        onRestoreNote(noteHistory)
                        navigateBack()
                    },
                    onDismiss = { isRestoreBtnClicked = false },
                    mergeNoteTitle = "",
                    onUpdateMergedNoteTitle = {},
                    isItMerge = false,
                    isItDeleteAll = false,
                    onDeleteAllButLocked = {},
                    isItDeleteAllConfirmation = false
                )
            }
        }
    }
}
