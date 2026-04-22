package com.androidapp.noteapp.ui.form.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.androidapp.noteapp.R
import com.androidapp.noteapp.data.models.VoiceMemo
import com.androidapp.noteapp.ui.form.FormUiState
import com.androidapp.noteapp.ui.theme.toFontFamily
import com.androidapp.noteapp.utils.audio.AndroidAudioRecorder
import com.androidapp.noteapp.utils.reusables.AppAlertDialog
import java.io.File

@Composable
fun FormTextFields(
    uiState: FormUiState,
    updateTitle: (String) -> Unit,
    updateContent: (TextFieldValue) -> Unit,
    onRemoveVoiceMemo: (VoiceMemo) -> Unit,
    onAddVoiceMemo: (VoiceMemo) -> Unit
) {
    val context = LocalContext.current
    val recorder = remember { AndroidAudioRecorder(context) }
    var isRecording by remember { mutableStateOf(false) }
    var isDeleteMemoClicked by remember { mutableStateOf(false) }
    var memoToDelete by remember { mutableStateOf<VoiceMemo?>(null) }
    var showMemoNameDialog by remember { mutableStateOf(false) }
    var tempMemoName by remember { mutableStateOf("") }
    var currentAudioFile by remember { mutableStateOf<File?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            isRecording = true
            val file = File(context.filesDir, "memo_${System.currentTimeMillis()}.mp3")
            currentAudioFile = file
            recorder.start(file)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BasicTextField(
                value = uiState.noteTitle,
                onValueChange = { if (it.length <= 40) updateTitle(it) },
                cursorBrush = SolidColor(MaterialTheme.colorScheme.onSurface),
                textStyle = TextStyle(
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = uiState.noteFont.toFontFamily()
                ),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { innerTextField ->
                    if (uiState.noteTitle.isEmpty()) {
                        Text(
                            "Titre",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = uiState.noteFont.toFontFamily(),
                            modifier = Modifier.graphicsLayer(alpha = 0.5f)
                        )
                    }
                    innerTextField()
                }
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(
                color = MaterialTheme.colorScheme.onSurface,
                thickness = 1.dp,
                modifier = Modifier.graphicsLayer(alpha = 0.3f)
            )
            Spacer(modifier = Modifier.height(12.dp))

            BasicTextField(
                value = uiState.noteContent,
                onValueChange = updateContent,
                cursorBrush = SolidColor(MaterialTheme.colorScheme.onSurface),
                textStyle = TextStyle(
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = uiState.noteFont.toFontFamily(),
                    lineHeight = 28.sp
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(bottom = 60.dp),
                decorationBox = { innerTextField ->
                    if (uiState.noteContent.text.isEmpty()) {
                        Text(
                            "Commencez à rédiger...",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 18.sp,
                            fontFamily = uiState.noteFont.toFontFamily(),
                            modifier = Modifier.graphicsLayer(alpha = 0.5f)
                        )
                    }
                    innerTextField()
                }
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Indicateur Bas Gauche (LazyRow des enregistrements)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isRecording) {
                        item {
                            Surface(
                                color = Color.Red,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.graphicsLayer(alpha = 0.8f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = 10.dp,
                                        vertical = 6.dp
                                    ),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.GraphicEq,
                                        null,
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        "Recording...",
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    items(uiState.voiceMemos) { memo ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.graphicsLayer(alpha = 0.4f)
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = 10.dp,
                                    vertical = 6.dp
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Mic,
                                    null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    memo.name,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Icon(
                                    Icons.Rounded.Close,
                                    null,
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable {
                                            isDeleteMemoClicked = true
                                            memoToDelete = memo
                                        }
                                )
                            }
                        }
                    }
                }
            }

            AppAlertDialog(
                show = isDeleteMemoClicked,
                title = "Supprimer: ${memoToDelete?.name}",
                message = stringResource(R.string.delete_memo_content),
                confirmText = stringResource(R.string.confirm),
                dismissText = stringResource(R.string.cancel),
                onConfirm = {
                    memoToDelete?.let { onRemoveVoiceMemo(it) }
                    isDeleteMemoClicked = false
                },
                onDismiss = { isDeleteMemoClicked = false },
                mergeNoteTitle = "",
                onUpdateMergedNoteTitle = {},
                isItMerge = false,
                isItDeleteAll = false,
                onDeleteAllButLocked = {},
                isItDeleteAllConfirmation = false
            )

            // Bouton Micro Bas Droite
            IconButton(
                onClick = {
                    if (isRecording) {
                        recorder.stop()
                        isRecording = false
                        tempMemoName = "Mémo ${uiState.voiceMemos.size + 1}"
                        showMemoNameDialog = true
                    } else {
                        val permissionCheckResult =
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            )
                        if (permissionCheckResult == PackageManager.PERMISSION_GRANTED) {
                            isRecording = true
                            val file = File(
                                context.filesDir,
                                "memo_${System.currentTimeMillis()}.mp3"
                            )
                            currentAudioFile = file
                            recorder.start(file)
                        } else {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                },
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        if (isRecording) Color.Red else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                        CircleShape
                    )
            ) {
                Icon(
                    if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }

    if (showMemoNameDialog) {
        AlertDialog(
            onDismissRequest = { showMemoNameDialog = false },
            title = { Text("Nommer le mémo", color = MaterialTheme.colorScheme.tertiary) },
            text = {
                OutlinedTextField(
                    value = tempMemoName,
                    onValueChange = { tempMemoName = it },
                    label = { Text("Nom du mémo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.tertiary,
                        unfocusedTextColor = MaterialTheme.colorScheme.tertiary,
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    currentAudioFile?.let {
                        onAddVoiceMemo(
                            VoiceMemo(
                                tempMemoName,
                                it.absolutePath
                            )
                        )
                    }
                    showMemoNameDialog = false
                }) { Text("Ajouter") }
            },
            dismissButton = {
                TextButton(onClick = { showMemoNameDialog = false }) { Text("Annuler") }
            }
        )
    }
}