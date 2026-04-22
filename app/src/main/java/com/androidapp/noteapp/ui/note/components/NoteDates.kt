package com.androidapp.noteapp.ui.note.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.androidapp.noteapp.utils.getDateFormatted

@Composable
fun NoteDates(
    lastUpdateDate: Long,
    saveDate: Long,
    expireDate: Long?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (lastUpdateDate != saveDate) "Modifié le ${
                getDateFormatted(lastUpdateDate)
            }" else "Créé le ${getDateFormatted(saveDate)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )

        if (expireDate != null) {
            Text(
                text = ", expire le ${getDateFormatted(expireDate)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}