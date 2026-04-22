package com.androidapp.noteapp.ui.home.components.dropDownMenus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Merge
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.androidapp.noteapp.R

@Composable
fun MainDropDownMenu(
    expanded: Boolean,
    navigateToSettingsScreen: () -> Unit,
    navigateToUserScreen: () -> Unit,
    navigateToTrashScreen: () -> Unit,
    updateExpandedStatus: (Boolean) -> Unit,
    onDeleteAllNotes: () -> Unit,
    onMergeNotes: () -> Unit,
    onThemeMenuExpand: () -> Unit,
    isNoteListEmpty: Boolean
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = { updateExpandedStatus(false) },
        modifier = Modifier.background(
            MaterialTheme.colorScheme.primaryContainer,
            RoundedCornerShape(4.dp)
        )
    ) {
        DropdownMenuItem(
            text = {
                Text(
                    "Profile",
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            },
            leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary) },
            onClick = {
                navigateToUserScreen()
                updateExpandedStatus(false)
            }
        )
        DropdownMenuItem(
            text = {
                Text(
                    "Settings",
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            },
            leadingIcon = { Icon(Icons.Outlined.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary) },
            onClick = {
                navigateToSettingsScreen()
                updateExpandedStatus(false)
            }
        )

        DropdownMenuItem(
            text = {
                Text(
                    stringResource(R.string.update_app_theme),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            },
            leadingIcon = { Icon(Icons.Outlined.ColorLens, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary) },
            onClick = { onThemeMenuExpand() }
        )

        if (!isNoteListEmpty) {
            DropdownMenuItem(
                text = {
                    Text(
                        stringResource(R.string.merge_notes),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                },
                leadingIcon = { Icon(Icons.Outlined.Merge, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary) },
                onClick = {
                    onMergeNotes()
                    updateExpandedStatus(false)
                }
            )

            DropdownMenuItem(
                text = {
                    Text(
                        stringResource(R.string.delete_all_notes),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                },
                leadingIcon = { Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary) },
                onClick = { onDeleteAllNotes() }
            )
        }

        DropdownMenuItem(
            text = {
                Text(
                    stringResource(R.string.trash),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            },
            leadingIcon = { Icon(Icons.Outlined.DeleteSweep, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary) },
            onClick = {
                navigateToTrashScreen()
                updateExpandedStatus(false)
            }
        )
    }
}