package com.androidapp.noteapp.ui.games.memory.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun MemoryBox(
    index: Int,
    isHighlighted: Boolean,
    isError: Boolean,
    onClick: () -> Unit
) {
    // Couleurs distinctes pour chaque boîte pour que ce soit plus joli
    val baseColor = when(index) {
        0 -> Color(0xFFE57373) // Rouge clair
        1 -> Color(0xFF64B5F6) // Bleu clair
        2 -> Color(0xFF81C784) // Vert clair
        3 -> Color(0xFFFFF176) // Jaune clair
        4 -> Color(0xFFBA68C8) // Violet clair
        5 -> Color(0xFFFFB74D) // Orange clair
        else -> Color.Gray
    }

    val targetColor = if (isHighlighted) {
        // Version très lumineuse de la couleur
        when(index) {
            0 -> Color.Red
            1 -> Color.Blue
            2 -> Color.Green
            3 -> Color.Yellow
            4 -> Color.Magenta
            5 -> Color(0xFFFF9800)
            else -> MaterialTheme.colorScheme.onSurface
        }
    } else if (isError) {
        Color.Red // Feedback d'erreur (si implémenté globalement)
    } else {
        baseColor.copy(alpha = 0.3f) // État éteint (sombre)
    }

    val animatedColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(150),
        label = "ColorAnimation"
    )

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(animatedColor)
            .clickable { onClick() }
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        // Optionnel : icône ou numéro
    }
}