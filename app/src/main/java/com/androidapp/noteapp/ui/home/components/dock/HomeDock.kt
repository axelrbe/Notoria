package com.androidapp.noteapp.ui.home.components.dock

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardDoubleArrowRight
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.androidapp.noteapp.R
import com.androidapp.noteapp.data.models.Note
import com.androidapp.noteapp.ui.home.HomeUiState
import com.androidapp.noteapp.ui.home.components.dock.filters.Filter
import com.androidapp.noteapp.ui.home.components.dock.filters.FirstFilterChipGroup
import com.androidapp.noteapp.ui.home.components.dock.filters.SecondFilterChipGroup
import com.androidapp.noteapp.ui.home.components.dock.filters.getAllFilters
import com.androidapp.noteapp.ui.home.components.dock.searchBar.SearchBar
import com.androidapp.noteapp.ui.home.components.notes.Category
import com.androidapp.noteapp.utils.reusables.AppAlertDialog

@Composable
fun HomeDock(
    modifier: Modifier,
    uiState: HomeUiState,
    onMergeNote: (List<Note>) -> Unit,
    updateMergeDialogVisibility: (Boolean) -> Unit,
    onUpdateMergedNoteTitle: (String) -> Unit,
    onClearMergeSelection: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (Filter?) -> Unit,
    onClearSearch: () -> Unit,
    categorizedNoteList: List<Category>
) {
    var isSearchBarDisplay by rememberSaveable { mutableStateOf(false) }
    var isFirstListOfFilterDisplay by rememberSaveable { mutableStateOf(false) }
    var isSecondListOfFilterDisplay by rememberSaveable { mutableStateOf(false) }
    var firstSelectedFilter by rememberSaveable { mutableStateOf<Filter?>(null) }
    var secondSelectedFilter by rememberSaveable { mutableStateOf<String?>(null) }

    val resetAllFilters = {
        onClearSearch()
        onSelectFilter(null)
        firstSelectedFilter = null
        secondSelectedFilter = null
        isFirstListOfFilterDisplay = false
        isSecondListOfFilterDisplay = false
        isSearchBarDisplay = false
    }

    val selectedNotes by remember(uiState.selectedNoteIds, categorizedNoteList) {
        mutableStateOf(
            categorizedNoteList
                .flatMap { it.noteItems }
                .filter { uiState.selectedNoteIds.contains(it.id) }
        )
    }
    Column(
        modifier = modifier
            .padding(bottom = 16.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Bouton de Fusion
        AnimatedVisibility(
            visible = selectedNotes.size >= 2 && uiState.isMergeDialogVisible,
            enter = scaleIn(spring(Spring.DampingRatioMediumBouncy)) + fadeIn(),
            exit = scaleOut() + fadeOut()
        ) {
            var isMergeBtnClicked by remember { mutableStateOf(false) }

            ExtendedFloatingActionButton(
                onClick = { isMergeBtnClicked = true },
                icon = { Icon(Icons.Filled.KeyboardDoubleArrowRight, null) },
                text = { Text(stringResource(R.string.merge)) },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.tertiary,
                shape = RoundedCornerShape(16.dp)
            )

            AppAlertDialog(
                show = isMergeBtnClicked,
                title = stringResource(R.string.merge_title),
                message = stringResource(R.string.merge_content),
                confirmText = stringResource(R.string.merge),
                dismissText = stringResource(R.string.cancel),
                onConfirm = {
                    onMergeNote(selectedNotes)
                    isMergeBtnClicked = false
                    updateMergeDialogVisibility(false)
                },
                onDismiss = {
                    isMergeBtnClicked = false
                    onUpdateMergedNoteTitle("")
                    onClearMergeSelection()
                    updateMergeDialogVisibility(false)
                },
                mergeNoteTitle = uiState.mergedNoteTitle,
                onUpdateMergedNoteTitle = onUpdateMergedNoteTitle,
                isItMerge = true,
                isItDeleteAll = false,
                onDeleteAllButLocked = {},
                isItDeleteAllConfirmation = false
            )
        }

        Surface(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .heightIn(min = 60.dp)
                .fillMaxWidth(0.95f),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f),
            tonalElevation = 8.dp,
            shadowElevation = 12.dp
        ) {
            AnimatedContent(
                targetState = when {
                    isSearchBarDisplay -> "SEARCH"
                    isFirstListOfFilterDisplay || isSecondListOfFilterDisplay -> "FILTERS"
                    else -> "DEFAULT"
                },
                transitionSpec = {
                    if (targetState == "DEFAULT") {
                        (slideInHorizontally { -it } + fadeIn()).togetherWith(slideOutHorizontally { it } + fadeOut())
                    } else {
                        (slideInHorizontally { it } + fadeIn()).togetherWith(slideOutHorizontally { -it } + fadeOut())
                    }
                },
                label = "DockModeTransition"
            ) { mode ->
                when (mode) {
                    "SEARCH" -> {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SearchBar(
                                modifier = Modifier.weight(1f),
                                query = uiState.searchQuery,
                                onSearchQueryChange = onSearchQueryChange
                            )
                            IconButton(onClick = { isSearchBarDisplay = false; onClearSearch() }) {
                                Icon(Icons.Rounded.Close, "Close search")
                            }
                        }
                    }
                    "FILTERS" -> {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    if (isSecondListOfFilterDisplay) {
                                        isSecondListOfFilterDisplay = false
                                        isFirstListOfFilterDisplay = true
                                        secondSelectedFilter = null
                                    } else {
                                        isFirstListOfFilterDisplay = false
                                    }
                                }
                            ) {
                                Icon(
                                    if (isSecondListOfFilterDisplay) Icons.AutoMirrored.Filled.ArrowBack else Icons.Rounded.Close,
                                    "Back"
                                )
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                if (isFirstListOfFilterDisplay) {
                                    FirstFilterChipGroup(
                                        filters = getAllFilters(),
                                        selectedFilter = firstSelectedFilter,
                                        onSelectedChanged = {
                                            firstSelectedFilter = it
                                            onSelectFilter(it)
                                            if (it != Filter.IsFavorite && it != Filter.IsLocked) {
                                                isFirstListOfFilterDisplay = false
                                                isSecondListOfFilterDisplay = true
                                            } else {
                                                isFirstListOfFilterDisplay = false
                                            }
                                        }
                                    )
                                } else if (isSecondListOfFilterDisplay) {
                                    SecondFilterChipGroup(
                                        values = uiState.selectedFilterValues,
                                        selectedValue = secondSelectedFilter,
                                        onSelectedChanged = {
                                            secondSelectedFilter = it
                                            onSearchQueryChange(it)
                                            isSecondListOfFilterDisplay = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    else -> { // DEFAULT
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val hasFilters = firstSelectedFilter != null || uiState.searchQuery.isNotEmpty()

                            IconButton(
                                onClick = {
                                    if (hasFilters) resetAllFilters()
                                    else isFirstListOfFilterDisplay = true
                                },
                                modifier = Modifier.background(
                                    if (hasFilters) MaterialTheme.colorScheme.primary.copy(0.15f) else Color.Transparent,
                                    CircleShape
                                )
                            ) {
                                Icon(
                                    if (hasFilters) Icons.Filled.RestartAlt else Icons.Rounded.FilterList,
                                    "Filters",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }

                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                if (uiState.searchQuery.isNotEmpty()) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.clickable { isSearchBarDisplay = true }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                uiState.searchQuery,
                                                style = MaterialTheme.typography.bodyLarge,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            IconButton(
                                onClick = { isSearchBarDisplay = true },
                                modifier = Modifier.background(MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp))
                            ) {
                                Icon(Icons.Rounded.Search, "Search", tint = MaterialTheme.colorScheme.onPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}