package com.androidapp.noteapp.utils.reusables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.androidapp.noteapp.R

@Composable
fun AppAlertDialog(
    show: Boolean,
    title: String,
    message: String,
    confirmText: String = "Confirmer",
    dismissText: String = stringResource(R.string.cancel),
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    onDismissRequest: () -> Unit = onDismiss,
    mergeNoteTitle: String,
    onUpdateMergedNoteTitle: (String) -> Unit,
    isItMerge: Boolean,
    isItDeleteAll: Boolean,
    onDeleteAllButLocked: () -> Unit,
    isItDeleteAllConfirmation: Boolean
) {
    if (!show) return

    var confirmSuppressionText by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium
                )

                if (isItMerge) {
                    OutlinedTextField(
                        value = mergeNoteTitle,
                        onValueChange = {
                            onUpdateMergedNoteTitle(it)
                        },
                        label = { Text("Titre") },
                        placeholder = { Text(stringResource(R.string.add_title)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.tertiary,
                            unfocusedTextColor = MaterialTheme.colorScheme.tertiary,
                        )
                    )
                }

                if (isItDeleteAllConfirmation) {
                    OutlinedTextField(
                        value = confirmSuppressionText,
                        onValueChange = { confirmSuppressionText = it },
                        label = { Text(stringResource(R.string.enter_delete)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.tertiary,
                            unfocusedTextColor = MaterialTheme.colorScheme.tertiary,
                        )
                    )

                    if (isError) {
                        Text(
                            text = stringResource(
                                R.string.enter_delete_error,
                                stringResource(R.string.delete)
                            ),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (isItDeleteAll) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TextButton(
                        onClick = {
                            onDeleteAllButLocked()
                            onDismiss()
                        }
                    ) {
                        Text(
                            text = stringResource(R.string.keep_locked_notes),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TextButton(
                        onClick = {
                            onConfirm()
                            onDismiss()
                        }
                    ) {
                        Text(
                            text = stringResource(R.string.delete_all),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TextButton(
                        onClick = {
                            onDismiss()
                        }
                    ) {
                        Text(
                            text = stringResource(R.string.cancel),
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                TextButton(
                    onClick = {
                        if (isItDeleteAllConfirmation) {
                            if (confirmSuppressionText == "Supprimer") {
                                onConfirm()
                                onDismiss()
                            } else {
                                isError = true
                            }
                        } else {
                            onConfirm()
                            onDismiss()
                        }
                    }
                ) {
                    Text(
                        text = confirmText,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = {
            if (!isItDeleteAll) {
                TextButton(
                    onClick = onDismiss
                ) {
                    Text(text = dismissText)
                }
            }
        }
    )
}