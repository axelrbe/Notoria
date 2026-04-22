package com.androidapp.noteapp.ui.home.components.notes

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.androidapp.noteapp.R
import com.androidapp.noteapp.data.models.Note
import com.androidapp.noteapp.ui.form.components.effects.BubblesEffect
import com.androidapp.noteapp.ui.form.components.effects.FirefliesEffect
import com.androidapp.noteapp.ui.form.components.effects.LeavesEffect
import com.androidapp.noteapp.ui.form.components.effects.NoteEffect
import com.androidapp.noteapp.ui.form.components.effects.RainEffect
import com.androidapp.noteapp.ui.form.components.effects.SnowEffect
import com.androidapp.noteapp.ui.form.components.effects.StarsEffect
import com.androidapp.noteapp.ui.form.components.effects.ThunderEffect
import com.androidapp.noteapp.ui.home.components.dock.searchBar.highlightQuery
import com.androidapp.noteapp.ui.theme.toFontFamily
import com.androidapp.noteapp.utils.getDateFormatted
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun NoteItem(
    note: Note,
    isItLastNote: Boolean,
    onOpenNote: (Note, String) -> Unit,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onRequestUnlock: (Note) -> Unit,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    isMergeNoteClicked: Boolean,
    searchQuery: String
) {
    val scrollState = rememberScrollState()
    val noteFont = note.font.toFontFamily()
    val colorScheme = MaterialTheme.colorScheme

    val rotationState by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "ArrowRotation"
    )

    val formattedLastUpdateDate = remember(note.lastUpdateDate) {
        getDateFormatted(note.lastUpdateDate)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                if (note.isLocked) onRequestUnlock(note)
                else onOpenNote(note, "")
            }
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .alpha(0.6f)
        ) {
            when (note.effect) {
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

        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = highlightQuery(text = note.title, query = searchQuery),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = noteFont,
                            color = colorScheme.onSurface,
                            fontSize = 18.sp
                        ),
                        maxLines = if (isExpanded) 3 else 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (note.isLocked) AnnotatedString(stringResource(R.string.protected_note_content)) else highlightQuery(
                            text = note.content,
                            query = searchQuery
                        ),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = noteFont,
                            color = colorScheme.onSurface,
                            lineHeight = 18.sp
                        ),
                        maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = if (isExpanded) Modifier
                            .heightIn(max = 150.dp)
                            .verticalScroll(scrollState)
                            .graphicsLayer(alpha = 0.85f)
                        else Modifier.graphicsLayer(alpha = 0.85f)
                    )
                }

                if (isMergeNoteClicked) {
                    Checkbox(
                        checked = isChecked,
                        onCheckedChange = onCheckedChange,
                        colors = CheckboxDefaults.colors(
                            checkedColor = colorScheme.onSurface,
                            checkmarkColor = colorScheme.surface,
                            uncheckedColor = colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = formattedLastUpdateDate,
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurface.copy(alpha = 0.9f),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    if (note.expireDate != null) {
                        val expireDate = Instant.ofEpochMilli(note.expireDate)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                        val today = LocalDate.now()

                        val isToday = expireDate == today || expireDate == today.plusDays(1)

                        Surface(
                            color = if (isToday) Color.Red.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface.copy(
                                alpha = 0.2f
                            ),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (isToday)
                                    stringResource(R.string.expire_today) else "Expire le ${
                                    getDateFormatted(note.expireDate)
                                }",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurface.copy(alpha = 0.9f),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = if (note.isLocked) Arrangement.spacedBy(8.dp) else Arrangement.spacedBy(
                        12.dp
                    )
                ) {
                    if (note.isFavorite) Icon(
                        Icons.Rounded.Favorite,
                        null,
                        tint = Color.Red,
                        modifier = Modifier.size(18.dp)
                    )

                    if (note.isLocked) {
                        Icon(
                            Icons.Rounded.Lock,
                            null,
                            tint = colorScheme.onSurface.copy(0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        IconButton(
                            onClick = onToggleExpand,
                            modifier = Modifier
                                .size(32.dp)
                                .background(colorScheme.onSurface.copy(0.15f), CircleShape)
                        ) {
                            Icon(
                                Icons.Rounded.KeyboardArrowDown,
                                null,
                                tint = colorScheme.onSurface,
                                modifier = Modifier
                                    .size(20.dp)
                                    .rotate(rotationState)
                            )
                        }
                    }
                }
            }
        }

        if (!isItLastNote) {
            HorizontalDivider(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 22.dp),
                thickness = 1.dp,
                color = colorScheme.onSurface.copy(alpha = 0.2f)
            )
        }
    }
}
