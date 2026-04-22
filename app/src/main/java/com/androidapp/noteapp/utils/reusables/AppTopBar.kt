package com.androidapp.noteapp.utils.reusables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.androidapp.noteapp.R
import com.androidapp.noteapp.ui.home.components.dropDownMenus.MainDropDownMenu
import com.androidapp.noteapp.ui.home.components.dropDownMenus.ThemeDropDownMenu
import com.androidapp.noteapp.ui.theme.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    navigateBack: () -> Unit,
    isItMain: Boolean,
    title: String,
    onDeleteAllNotes: () -> Unit,
    onThemeSelected: (AppTheme) -> Unit,
    navigateToSettingsScreen: () -> Unit,
    navigateToUserScreen: () -> Unit,
    navigateToTrashScreen: () -> Unit,
    isNoteListEmpty: Boolean,
    onMergeNotes: () -> Unit,
    onDeleteAllButLocked: () -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.surface
        ),
        title = {
            Text(
                text = title,
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.SansSerif,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.tertiary
            )
        },
        navigationIcon = {
            if (!isItMain) {
                IconButton(onClick = { navigateBack() }) {
                    Icon(
                        Icons.Filled.ArrowBackIosNew,
                        contentDescription = "Arrow back",
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        },
        actions = {
            if (isItMain) {
                var isMenuItemExpand by remember { mutableStateOf(false) }
                var isThemeMenuExpand by remember { mutableStateOf(false) }
                var isDeleteAllClicked by remember { mutableStateOf(false) }
                var isDeleteAllConfirmationClicked by remember { mutableStateOf(false) }

                Box {
                    IconButton(onClick = { isMenuItemExpand = true }) {
                        Icon(
                            Icons.Filled.MoreVert,
                            contentDescription = "Menu",
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }

                    MainDropDownMenu(
                        expanded = isMenuItemExpand,
                        updateExpandedStatus = { isMenuItemExpand = false },
                        navigateToSettingsScreen = navigateToSettingsScreen,
                        navigateToUserScreen = navigateToUserScreen,
                        navigateToTrashScreen = navigateToTrashScreen,
                        onDeleteAllNotes = {
                            isDeleteAllClicked = true
                            isMenuItemExpand = false
                        },
                        onMergeNotes = { onMergeNotes() },
                        onThemeMenuExpand = {
                            isMenuItemExpand = false
                            isThemeMenuExpand = true
                        },
                        isNoteListEmpty = isNoteListEmpty
                    )

                    AppAlertDialog(
                        show = isDeleteAllClicked,
                        title = stringResource(R.string.delete_notes_alert_title),
                        message = stringResource(R.string.note_alert_content),
                        confirmText = stringResource(R.string.delete),
                        dismissText = stringResource(R.string.cancel),
                        onConfirm = {
                            isDeleteAllConfirmationClicked = true
                        },
                        onDismiss = { isDeleteAllClicked = false },
                        mergeNoteTitle = "",
                        onUpdateMergedNoteTitle = {},
                        isItMerge = false,
                        isItDeleteAll = true,
                        isItDeleteAllConfirmation = false,
                        onDeleteAllButLocked = onDeleteAllButLocked
                    )

                    AppAlertDialog(
                        show = isDeleteAllConfirmationClicked,
                        title = stringResource(R.string.are_you_sure),
                        message = stringResource(R.string.delete_all_final_warn),
                        confirmText = stringResource(R.string.delete),
                        dismissText = stringResource(R.string.cancel),
                        onConfirm = {
                            onDeleteAllNotes()
                        },
                        onDismiss = { isDeleteAllConfirmationClicked = false },
                        mergeNoteTitle = "",
                        onUpdateMergedNoteTitle = {},
                        isItMerge = false,
                        isItDeleteAll = false,
                        isItDeleteAllConfirmation = true,
                        onDeleteAllButLocked = onDeleteAllButLocked
                    )
                }

                Box(
                    modifier = Modifier.background(Color.Transparent, RoundedCornerShape(12.dp))
                ) {
                    ThemeDropDownMenu(
                        expanded = isThemeMenuExpand,
                        updateExpandedStatus = { isThemeMenuExpand = false },
                        onThemeSelected = onThemeSelected
                    )
                }
            }
        },
        scrollBehavior = scrollBehavior
    )
}