package com.androidapp.noteapp.ui.home.components.dock.filters

import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun FirstFilterChipGroup(
    modifier: Modifier = Modifier,
    filters: List<Filter>,
    selectedFilter: Filter?,
    onSelectedChanged: (Filter) -> Unit
) {
    LazyRow(modifier = modifier) {
        items(filters) { filter ->
            FilterChip(
                filter = filter,
                isSelected = filter == selectedFilter,
                onSelectionChanged = onSelectedChanged
            )
        }
    }
}