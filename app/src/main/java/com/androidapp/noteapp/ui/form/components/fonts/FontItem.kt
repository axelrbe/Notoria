package com.androidapp.noteapp.ui.form.components.fonts

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.androidapp.noteapp.ui.theme.NoteFont
import com.androidapp.noteapp.ui.theme.toFontFamily

@Composable
fun FontItem(
    font: NoteFont,
    isSelected: Boolean,
    themeBrush: Brush,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(if (isSelected) 1.1f else 1.0f, label = "scale")
    val animatedBgColor by animateColorAsState(
        if (isSelected) Color.Transparent else MaterialTheme.colorScheme.surfaceVariant,
        label = "bgColor"
    )

    Box(
        modifier = Modifier
            .scale(scale)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) themeBrush else Brush.linearGradient(listOf(animatedBgColor, animatedBgColor)))
            .then(
                if (isSelected) Modifier.padding(2.dp)
                else Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            )
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .graphicsLayer(alpha = 0.5f),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = font.name.lowercase().replaceFirstChar { it.uppercase() },
                fontFamily = font.toFontFamily(),
                fontSize = 18.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .size(4.dp)
                        .background(MaterialTheme.colorScheme.onSurface, CircleShape)
                )
            }
        }
    }
}
