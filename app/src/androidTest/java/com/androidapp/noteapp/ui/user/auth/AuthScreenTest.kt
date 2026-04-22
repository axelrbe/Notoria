package com.androidapp.noteapp.ui.user.auth

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class AuthScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun authBody_initialState_showsWelcomeText() {
        composeTestRule.setContent {
            AuthBody(
                state = AuthUiState(),
                onEmailChanged = {},
                onPasswordChanged = {},
                onTogglePasswordVisibility = {},
                onLogin = {},
                navigateToHomeScreen = {}
            )
        }

        composeTestRule.onNodeWithText("Bienvenue !").assertIsDisplayed()
        composeTestRule.onNodeWithText("Email").assertIsDisplayed()
        composeTestRule.onNodeWithText("Mot de passe").assertIsDisplayed()
    }

    @Test
    fun authBody_enteringInvalidEmail_showsError() {
        // Ce test simule le comportement du ViewModel à travers l'état
        composeTestRule.setContent {
            AuthBody(
                state = AuthUiState(emailError = "Email cannot be empty"),
                onEmailChanged = {},
                onPasswordChanged = {},
                onTogglePasswordVisibility = {},
                onLogin = {},
                navigateToHomeScreen = {}
            )
        }

        composeTestRule.onNodeWithText("Email cannot be empty").assertIsDisplayed()
    }

    @Test
    fun authBody_clickingLogin_triggersCallback() {
        var loginClicked = false
        composeTestRule.setContent {
            AuthBody(
                state = AuthUiState(email = "test@test.com", password = "password123"),
                onEmailChanged = {},
                onPasswordChanged = {},
                onTogglePasswordVisibility = {},
                onLogin = { loginClicked = true },
                navigateToHomeScreen = {}
            )
        }

        composeTestRule.onNodeWithText("Se connecter").performClick()
        assert(loginClicked)
    }

    @Test
    fun authBody_loadingState_showsCircularProgressIndicator() {
        composeTestRule.setContent {
            AuthBody(
                state = AuthUiState(isLoading = true),
                onEmailChanged = {},
                onPasswordChanged = {},
                onTogglePasswordVisibility = {},
                onLogin = {},
                navigateToHomeScreen = {}
            )
        }

        // On vérifie que le texte "Se connecter" n'est plus visible et qu'on est en chargement
        // Note: Pour tester spécifiquement le CircularProgressIndicator, 
        // on utilise souvent une semanticTag, mais ici on vérifie l'absence du texte.
        composeTestRule.onNodeWithText("Se connecter").assertDoesNotExist()
    }
}
