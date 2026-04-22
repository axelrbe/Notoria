package com.androidapp.noteapp.ui.note.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun LectureMode(
    background: Brush,
    updateIsAutoScrollVisibility: (Boolean) -> Unit,
    content: String
) {
    val scrollState = rememberScrollState()
    var isPlaying by remember { mutableStateOf(false) }
    var speedPx by remember { mutableFloatStateOf(1.0f) }
    var showIndicator by remember { mutableStateOf(false) }

    LaunchedEffect(isPlaying, speedPx) {
        if (isPlaying) {
            while (isActive && scrollState.value < scrollState.maxValue) {
                scrollState.scrollBy(speedPx)
                delay(16L)
            }
            if (scrollState.value >= scrollState.maxValue) {
                isPlaying = false
            }
        }
    }

    LaunchedEffect(isPlaying) {
        showIndicator = true
        delay(600)
        showIndicator = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
    ) {
        // Content Area
        Column(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { isPlaying = !isPlaying })
                }
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp)
                .padding(top = 100.dp, bottom = 200.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = content,
                style = MaterialTheme.typography.headlineSmall.copy(
                    lineHeight = 42.sp,
                    letterSpacing = 0.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Play/Pause Center Indicator
        AnimatedVisibility(
            visible = showIndicator,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.3f),
                shape = CircleShape,
                modifier = Modifier.size(80.dp)
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(16.dp).fillMaxSize()
                )
            }
        }

        // Floating Control Panel (Glassmorphism)
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(24.dp)
                .navigationBarsPadding()
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { updateIsAutoScrollVisibility(false) },
                    modifier = Modifier.background(MaterialTheme.colorScheme.surface.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Fermer", tint = MaterialTheme.colorScheme.onSurface)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 8.dp)
                ) {
                    IconButton(onClick = { speedPx = (speedPx - 0.5f).coerceAtLeast(0.5f) }) {
                        Icon(Icons.Rounded.Remove, null, tint = MaterialTheme.colorScheme.onSurface)
                    }
                    Text(
                        text = "${"%.1f".format(speedPx)}x",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(40.dp),
                        textAlign = TextAlign.Center
                    )
                    IconButton(onClick = { speedPx = (speedPx + 0.5f).coerceAtMost(5.0f) }) {
                        Icon(Icons.Rounded.Add, null, tint = MaterialTheme.colorScheme.onSurface)
                    }
                }

                FloatingActionButton(
                    onClick = { isPlaying = !isPlaying },
                    containerColor = MaterialTheme.colorScheme.onSurface,
                    contentColor = MaterialTheme.colorScheme.surface,
                    shape = CircleShape,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null)
                }
            }
        }
    }
}
