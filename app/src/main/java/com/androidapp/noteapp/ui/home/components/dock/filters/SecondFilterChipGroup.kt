package com.androidapp.noteapp.ui.home.components.dock.filters

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun SecondFilterChipGroup(
    modifier: Modifier = Modifier,
    values: List<String>,
    selectedValue: String?,
    onSelectedChanged: (String) -> Unit
) {
    LazyRow(modifier = modifier) {
        items(values) { value ->
            ElevatedCard(
                modifier = Modifier
                    .padding(horizontal = 4.dp, vertical = 10.dp)
                    .toggleable(
                        value = value == selectedValue,
                        onValueChange = { onSelectedChanged(value) }
                    ),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (value == selectedValue)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.primary,
                    contentColor = if (value == selectedValue)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.primaryContainer
                ),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Text(
                    text = value,
                    modifier = Modifier.padding(8.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}