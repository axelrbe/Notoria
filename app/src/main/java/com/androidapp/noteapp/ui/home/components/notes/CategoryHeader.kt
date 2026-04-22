package com.androidapp.noteapp.ui.home.components.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.androidapp.noteapp.data.models.Note
import com.androidapp.noteapp.data.models.Theme

data class Category(
    val theme: Theme,
    val noteItems: List<Note>
)

@Composable
fun CategoryHeader(
    text: String,
    brush: Brush
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Surface(
            modifier = Modifier.background(brush).graphicsLayer(alpha = 0.5f),
            shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
            color = MaterialTheme.colorScheme.onSurface,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.onSurface,
                    thickness = 2.dp,
                    modifier = Modifier
                        .weight(1f)
                        .background(brush)
                        .graphicsLayer(alpha = 0.2f)
                )

                Text(
                    text = text,
                    modifier = Modifier.padding(horizontal = 8.dp),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic,
                    style = MaterialTheme.typography.titleMedium.copy(brush)
                )

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.onSurface,
                    thickness = 2.dp,
                    modifier = Modifier
                        .weight(8f)
                        .background(brush)
                        .graphicsLayer(alpha = 0.2f)
                )
            }
        }
    }
}