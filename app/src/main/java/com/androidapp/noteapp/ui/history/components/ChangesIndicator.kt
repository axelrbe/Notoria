package com.androidapp.noteapp.ui.history.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.androidapp.noteapp.R
import com.androidapp.noteapp.data.models.NoteHistory

@Composable
fun ChangesIndicator(
    currentVersion: NoteHistory,
    previousVersion: NoteHistory?,
    isExpanded: Boolean
) {
    if (previousVersion == null) return

    val changes = remember(
        currentVersion.title,
        currentVersion.content,
        currentVersion.theme,
        currentVersion.font,
        currentVersion.effect,
        currentVersion.photos,
        currentVersion.voiceMemos,
        previousVersion.title,
        previousVersion.content,
        previousVersion.theme,
        previousVersion.font,
        previousVersion.effect,
        previousVersion.photos,
        previousVersion.voiceMemos
    ) {
        val list = mutableListOf<String>()

        if (currentVersion.title.trim() != previousVersion.title.trim()) list.add("Titre modifié")
        if (currentVersion.content.trim() != previousVersion.content.trim()) list.add("Contenu modifié")

        if (currentVersion.theme.topic != previousVersion.theme.topic ||
            currentVersion.theme.colors != previousVersion.theme.colors
        ) {
            list.add("Thème modifié")
        }

        if (currentVersion.font != previousVersion.font) list.add("Police modifié")
        if (currentVersion.effect != previousVersion.effect) list.add("Effet modifié")

        if (currentVersion.photos != previousVersion.photos)
            if (currentVersion.photos.size < previousVersion.photos.size) list.add(
                "${previousVersion.photos.size - currentVersion.photos.size} photo(s) ajoutée(s)"
            )
            else if (currentVersion.photos.size > previousVersion.photos.size)
                list.add(
                    "${currentVersion.photos.size - previousVersion.photos.size} photo(s) supprimée(s)"
                )

        if (currentVersion.voiceMemos != previousVersion.voiceMemos)
            if (currentVersion.voiceMemos.size < previousVersion.voiceMemos.size) list.add(
                "${previousVersion.voiceMemos.size - currentVersion.voiceMemos.size} mémo(s) ajouté(s)"
            )
            else if (currentVersion.voiceMemos.size > previousVersion.voiceMemos.size) list.add(
                "${currentVersion.voiceMemos.size - previousVersion.voiceMemos.size} mémo(s) supprimé(s)"
            )

        list
    }

    if (changes.isEmpty()) return

    AnimatedVisibility(
        visible = isExpanded,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            changes.forEach { change ->
                ChangesIndicatorItem(text = change)
            }
        }
    }
}
