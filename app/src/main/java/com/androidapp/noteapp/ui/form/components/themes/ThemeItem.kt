package com.androidapp.noteapp.ui.form.components.themes

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.androidapp.noteapp.data.models.Theme
import com.androidapp.noteapp.utils.toBrush

@Composable
fun ThemeItem(
    theme: Theme,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(if (isSelected) 1.15f else 1.0f, label = "scale")
    val borderSize by animateDpAsState(if (isSelected) 3.dp else 0.dp, label = "borderSize")
    val cornerRadius by animateDpAsState(if (isSelected) 18.dp else 10.dp, label = "cornerRadius")

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .width(64.dp)
            .height(42.dp)
            .scale(scale)
            .clip(RoundedCornerShape(cornerRadius))
            .background(theme.toBrush())
            .border(
                width = borderSize,
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(cornerRadius)
            )
            .clickable { onClick() }
    ) {
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Sélectionné",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(4.dp).graphicsLayer(alpha = 0.8f)
            )
        }
    }
}