package com.androidapp.noteapp.ui.note.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.androidapp.noteapp.R
import com.androidapp.noteapp.data.models.Note
import com.androidapp.noteapp.utils.reusables.AppAlertDialog

@Composable
fun NoteAlertDialogs(
    note: Note,
    showDeleteDialog: Boolean,
    isLockAlertDisplay: Boolean,
    isUnlockAlertDisplay: Boolean,
    isRevisionBtnClicked: Boolean,
    notePassword: String,
    onDeleteNote: (note: Note) -> Unit,
    onCloseNote: () -> Unit,
    addNoteProtection: (Note, String) -> Unit,
    removeNoteProtection: (Note) -> Unit,
    updateShowDeleteDialog: (Boolean) -> Unit,
    updateIsPasswordTextFieldVisible: (Boolean) -> Unit,
    updateIsLockAlertDisplay: (Boolean) -> Unit,
    updateIsUnlockAlertDisplay: (Boolean) -> Unit,
    updateIsRevisionBtnClicked: (Boolean) -> Unit,
    navigateToRevision: () -> Unit,
    ) {
    AppAlertDialog(
        show = showDeleteDialog,
        title = stringResource(R.string.delete_note_alert_title),
        message = stringResource(R.string.note_alert_content),
        confirmText = stringResource(R.string.delete),
        dismissText = stringResource(R.string.cancel),
        onConfirm = {
            updateShowDeleteDialog(false)
            onDeleteNote(note)
            onCloseNote()
        },
        onDismiss = {
            updateShowDeleteDialog(false)
        },
        mergeNoteTitle = "",
        onUpdateMergedNoteTitle = {},
        isItMerge = false,
        isItDeleteAll = false,
        onDeleteAllButLocked = {},
        isItDeleteAllConfirmation = false
    )

    AppAlertDialog(
        show = isRevisionBtnClicked,
        title = stringResource(R.string.revision_alert_title),
        message = stringResource(R.string.revision_alert_content),
        confirmText = stringResource(R.string.confirm),
        dismissText = stringResource(R.string.cancel),
        onConfirm = navigateToRevision,
        onDismiss = {
            updateIsRevisionBtnClicked(false)
        },
        mergeNoteTitle = "",
        onUpdateMergedNoteTitle = {},
        isItMerge = false,
        isItDeleteAll = false,
        onDeleteAllButLocked = {},
        isItDeleteAllConfirmation = false
    )

    AppAlertDialog(
        show = isLockAlertDisplay,
        title = stringResource(R.string.add_password_alert_title),
        message = stringResource(R.string.add_password_alert_content),
        confirmText = stringResource(R.string.add),
        dismissText = stringResource(R.string.cancel),
        onConfirm = {
            updateIsLockAlertDisplay(false)
            updateIsPasswordTextFieldVisible(false)
            addNoteProtection(note, notePassword)
        },
        onDismiss = {
            updateIsLockAlertDisplay(false)
        },
        mergeNoteTitle = "",
        onUpdateMergedNoteTitle = {},
        isItMerge = false,
        isItDeleteAll = false,
        onDeleteAllButLocked = {},
        isItDeleteAllConfirmation = false
    )

    AppAlertDialog(
        show = isUnlockAlertDisplay,
        title = stringResource(R.string.unlock_alert_title),
        message = stringResource(R.string.unlock_alert_content),
        confirmText = stringResource(R.string.take_off),
        dismissText = stringResource(R.string.cancel),
        onConfirm = {
            updateIsUnlockAlertDisplay(false)
            removeNoteProtection(note)
        },
        onDismiss = {
            updateIsUnlockAlertDisplay(false)
        },
        mergeNoteTitle = "",
        onUpdateMergedNoteTitle = {},
        isItMerge = false,
        isItDeleteAll = false,
        onDeleteAllButLocked = {},
        isItDeleteAllConfirmation = false
    )
}