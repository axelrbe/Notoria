package com.androidapp.noteapp.utils

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import com.androidapp.noteapp.data.models.Theme

fun Theme.toBrush(): Brush {
    // Préparation des couleurs du thème
    val gradientColors = if (colors.size >= 2) {
        colors.map { Color(it) }
    } else if (colors.isNotEmpty()) {
        val color = Color(colors[0])
        listOf(color, color)
    } else {
        listOf(Color.Gray, Color.DarkGray)
    }

    // Création d'un ShaderBrush personnalisé
    // Ce brush recalcule le dégradé en fonction de la taille réelle du composant (Size)
    // Cela garantit un dégradé parfait (Top-Left -> Bottom-Right) quel que soit la taille de la note.
    return object : ShaderBrush() {
        override fun createShader(size: Size): Shader {
            return LinearGradientShader(
                from = Offset.Zero, // Coin haut-gauche
                to = Offset(size.width, size.height), // Coin bas-droite
                colors = gradientColors,
                tileMode = TileMode.Clamp
            )
        }
    }
}
