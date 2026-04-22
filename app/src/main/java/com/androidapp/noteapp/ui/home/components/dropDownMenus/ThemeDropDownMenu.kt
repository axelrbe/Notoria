package com.androidapp.noteapp.ui.home.components.dropDownMenus

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.androidapp.noteapp.ui.theme.AppTheme

@Composable
fun ThemeDropDownMenu(
    expanded: Boolean,
    updateExpandedStatus: (Boolean) -> Unit,
    onThemeSelected: (AppTheme) -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = { updateExpandedStatus(false) },
        modifier = Modifier
            .width(200.dp)
            .background(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        // En-tête du menu
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Palette,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Thèmes",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.tertiary
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(bottom = 8.dp).graphicsLayer(alpha = 0.4f),
            color = MaterialTheme.colorScheme.tertiary
        )

        AppTheme.entries.drop(1).forEach { theme ->
            DropdownMenuItem(
                text = {
                    Text(
                        text = theme.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Bold
                    )
                },
                leadingIcon = {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(theme.color)
                            .border(1.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                            .graphicsLayer(alpha = 0.2f)
                    )
                },
                onClick = {
                    onThemeSelected(theme)
                },
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}
