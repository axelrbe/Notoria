package com.androidapp.noteapp.ui.user.auth

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.androidapp.noteapp.navigation.NavDestinations

@Composable
fun AuthScreen(
    authViewModel: AuthViewModel = hiltViewModel(),
    navController: NavController
) {
    val state = authViewModel.state.collectAsStateWithLifecycle()

    AuthBody(
        state = state.value,
        onEmailChanged = authViewModel::onEmailChanged,
        onPasswordChanged = authViewModel::onPasswordChanged,
        onTogglePasswordVisibility = authViewModel::onTogglePasswordVisibility,
        onLogin = authViewModel::onLogin,
        navigateToHomeScreen = { navController.navigate(NavDestinations.Home.route) }
    )
}