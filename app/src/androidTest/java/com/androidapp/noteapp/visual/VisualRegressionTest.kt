package com.androidapp.noteapp.visual

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.navigation.compose.rememberNavController
import com.androidapp.noteapp.navigation.AuthState
import com.androidapp.noteapp.ui.home.HomeBody
import com.androidapp.noteapp.ui.home.HomeUiState
import com.androidapp.noteapp.ui.user.auth.AuthBody
import com.androidapp.noteapp.ui.user.auth.AuthUiState
import org.junit.Rule
import org.junit.Test

/**
 * Ces tests effectuent des captures d'écran des composants UI principaux.
 * Dans un environnement CI/CD, ces bitmaps seraient comparés à des "Goldens" (références).
 * Ici, ils valident que les composants se rendent sans erreur avec différents états.
 */
class VisualRegressionTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun captureAuthScreen_InitialState() {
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
        
        // Capture l'image (en conditions réelles, on sauvegarderait le bitmap)
        val bitmap = composeTestRule.onRoot().captureToImage().asAndroidBitmap()
        assert(bitmap.width > 0 && bitmap.height > 0)
    }

    @Test
    fun captureAuthScreen_WithError() {
        composeTestRule.setContent {
            AuthBody(
                state = AuthUiState(
                    emailError = "Format d'email invalide",
                    passwordError = "Mot de passe trop court"
                ),
                onEmailChanged = {},
                onPasswordChanged = {},
                onTogglePasswordVisibility = {},
                onLogin = {},
                navigateToHomeScreen = {}
            )
        }
        
        val bitmap = composeTestRule.onRoot().captureToImage().asAndroidBitmap()
        assert(bitmap.width > 0 && bitmap.height > 0)
    }

    @Test
    fun captureHomeScreen_EmptyState() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            val snackBarHostState = remember { SnackbarHostState() }
            
            HomeBody(
                uiState = HomeUiState(isLoading = false, filteredCategories = emptyList()),
                authState = AuthState.Unauthenticated,
                navController = navController,
                onNoteClick = { _, _ -> },
                onToggleNoteSize = {},
                onSearchQueryChange = {},
                onSelectFilter = {},
                onDeleteAllNotes = {},
                onThemeSelected = {},
                toggleMergeNotes = {},
                onMergeNote = {},
                updateMergeDialogVisibility = {},
                onUpdateMergedNoteTitle = {},
                snackBarHostState = snackBarHostState,
                onClearMergeSelection = {},
                onDeleteAllButLocked = {},
                onClearSearch = {},
                onRequestUnlock = {}
            )
        }
        
        val bitmap = composeTestRule.onRoot().captureToImage().asAndroidBitmap()
        assert(bitmap.width > 0 && bitmap.height > 0)
    }
}
