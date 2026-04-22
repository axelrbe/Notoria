package com.androidapp.noteapp.ui.games.memory.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.androidapp.noteapp.R
import com.androidapp.noteapp.ui.games.memory.MemoryUiState

@Composable
fun MemoryGameStartedScreen(
    uiState: MemoryUiState,
    onBoxClick: (Int) -> Unit,
    onPauseTimer: () -> Unit,
    onUnPauseTimer: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }

    // Focus automatique au chargement d'un nouveau calcul
    LaunchedEffect(uiState.highlightedBoxIndex) {
        if (!uiState.isGamePaused) {
            focusRequester.requestFocus()
        }
    }

    // Focus automatique quand on reprend la partie après une pause
    LaunchedEffect(uiState.isGamePaused) {
        if (!uiState.isGamePaused) {
            focusRequester.requestFocus()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // En-tête : Timer et Score
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Timer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.size(4.dp))
                Text(
                    text = "${uiState.timeLeft}s",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "Score: ${uiState.score}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (!uiState.isGamePaused) {
            Text(
                text = if (uiState.isShowingSequence) "Observez..." else "À vous !",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = if (uiState.isShowingSequence) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.weight(1f)
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(6) { index ->
                        MemoryBox(
                            index = index,
                            isHighlighted = uiState.highlightedBoxIndex == index,
                            isError = uiState.feedbackColorIsError && uiState.highlightedBoxIndex == null,
                            onClick = { onBoxClick(index) }
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.memory_game_indication),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        TextButton(onClick = if (uiState.isGamePaused) onUnPauseTimer else onPauseTimer) {
            Text(
                if (uiState.isGamePaused) "Reprendre" else "Pause",
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}