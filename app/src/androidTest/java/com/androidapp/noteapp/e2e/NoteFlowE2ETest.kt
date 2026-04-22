package com.androidapp.noteapp.e2e

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.Configuration
import androidx.work.testing.WorkManagerTestInitHelper
import com.androidapp.noteapp.ui.main.MainActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
class NoteFlowE2ETest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        hiltRule.inject()
        
        // Initialisation de WorkManager pour les tests
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val config = Configuration.Builder()
            .setMinimumLoggingLevel(android.util.Log.DEBUG)
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)
    }

    @Test
    fun complete_user_flow_login_and_create_note() {
        // --- 1. LOGIN ---
        // On s'assure d'être sur l'écran de login si besoin, ou on interagit directement
        // Si l'app démarre sur Home, on va vers Profile/Login
        composeTestRule.onNodeWithContentDescription("Profile Button", ignoreCase = true).performClick()

        composeTestRule.onNodeWithText("Email").performTextInput("test@example.com")
        composeTestRule.onNodeWithText("Mot de passe").performTextInput("password123")
        composeTestRule.onNodeWithText("Se connecter").performClick()

        // Attente de la redirection vers Home
        composeTestRule.waitUntil(10000) {
            composeTestRule.onAllNodesWithText("Notes").fetchSemanticsNodes().isNotEmpty()
        }

        // --- 2. CREATE NOTE ---
        val createNoteButton = composeTestRule.onNodeWithText("Créer une note")
        if (createNoteButton.isDisplayed()) {
            createNoteButton.performClick()
        } else {
            composeTestRule.onNodeWithContentDescription("Ajouter", ignoreCase = true).performClick()
        }

        // --- 3. FILL NOTE FORM ---
        composeTestRule.onNodeWithText("Titre", substring = true).performTextInput("E2E Test Note")
        // On cherche le champ contenu par son texte par défaut ou un label
        composeTestRule.onNodeWithText("Commencez à rédiger...", substring = true).performTextInput("This is a note created by E2E test.")
        
        // Save (vérifiez le contentDescription dans votre code, ici supposé "Sauvegarder")
        composeTestRule.onNodeWithContentDescription("Save note to database", ignoreCase = true).performClick()

        // --- 4. VERIFY ---
        composeTestRule.waitUntil(5000) {
            composeTestRule.onAllNodesWithText("E2E Test Note").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("E2E Test Note").assertIsDisplayed()
    }
}
