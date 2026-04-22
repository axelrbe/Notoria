package com.androidapp.noteapp.ui.user.profile

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.androidapp.noteapp.R
import com.androidapp.noteapp.navigation.NavDestinations
import com.androidapp.noteapp.ui.user.profile.components.ChangePasswordDialog

@Composable
fun ProfileScreen(
    profileViewModel: ProfileViewModel = hiltViewModel(),
    navController: NavController
) {
    val profileUiState by profileViewModel.uiState.collectAsStateWithLifecycle()
    val result by profileViewModel.passwordUpdateResult.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }

    val onDismissPasswordDialog = profileViewModel::onDismissPasswordDialog

    if (profileUiState.isPasswordDialogVisible) {
        ChangePasswordDialog(
            onDismiss = { onDismissPasswordDialog() },
            onConfirm = { current, new ->
                profileViewModel.updatePassword(current, new)
            }
        )
    }

    LaunchedEffect(Unit) {
        profileViewModel.uiEvent.collect { event ->
            when (event) {
                is ProfileUiEvent.ShowSnackBar -> {
                    snackBarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    LaunchedEffect(result) {
        result?.let {
            if (it.isSuccess) {
                onDismissPasswordDialog()
            }
            profileViewModel.clearPasswordUpdateResult()
        }
    }

    if (profileUiState.isLogoutDialogVisible) {
        AlertDialog(
            onDismissRequest = profileViewModel::dismissLogoutDialog,
            title = { Text(stringResource(R.string.logout), textAlign = TextAlign.Center) },
            text = { Text(stringResource(R.string.logout_alert_msg)) },
            confirmButton = {
                TextButton(onClick = {
                    profileViewModel.onLogout()
                    navController.navigate(NavDestinations.Login.route)
                }) {
                    Text(
                        "Confirmer", color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = profileViewModel::dismissLogoutDialog) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    ProfileBody(
        uiState = profileUiState,
        navigateBack = { navController.navigateUp() },
        onLogout = profileViewModel::onLogoutRequested,
        onUpdateEmail = profileViewModel::updateEmail,
        updatePasswordBtnStatus = profileViewModel::onShowPasswordDialog,
        snackBarHostState = snackBarHostState
    )
}
