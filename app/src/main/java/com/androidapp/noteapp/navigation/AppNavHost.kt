package com.androidapp.noteapp.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.androidapp.noteapp.ui.user.auth.AuthScreen
import com.androidapp.noteapp.ui.form.FormScreen
import com.androidapp.noteapp.ui.games.GameScreen
import com.androidapp.noteapp.ui.games.memory.MemoryScreen
import com.androidapp.noteapp.ui.games.quickMath.QuickMathScreen
import com.androidapp.noteapp.ui.games.wordScramble.WordScrambleScreen
import com.androidapp.noteapp.ui.history.HistoryScreen
import com.androidapp.noteapp.ui.home.HomeScreen
import com.androidapp.noteapp.ui.note.NoteScreen
import com.androidapp.noteapp.ui.user.profile.ProfileScreen
import com.androidapp.noteapp.ui.revision.RevisionScreen
import com.androidapp.noteapp.ui.trash.TrashScreen

sealed class AuthState {
    object Loading : AuthState()
    object Authenticated : AuthState()
    object Unauthenticated : AuthState()
}

sealed class NavDestinations(val route: String) {
    object Login : NavDestinations("login")
    object Home : NavDestinations("home")
    object Note : NavDestinations("note/{noteId}")
    object Profile : NavDestinations("profile")
    object Form : NavDestinations("form")
    object FormWithId : NavDestinations("form/{noteId}")
    object Revision : NavDestinations("revision/{noteId}")
    object Games : NavDestinations("games")
    object Trash : NavDestinations("trash")
    object QuickMath : NavDestinations("quickMath/{gameId}")
    object Memory : NavDestinations("memory/{gameId}")
    object WordScramble : NavDestinations("wordScramble/{gameId}")
    object History : NavDestinations("history/{noteId}")
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    authState: AuthState
) {
    NavHost(
        navController = navController,
        startDestination = NavDestinations.Home.route,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(500, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(500)) + scaleIn(initialScale = 0.92f, animationSpec = tween(500))
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(500, easing = FastOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(500)) + scaleOut(targetScale = 1.08f, animationSpec = tween(500))
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(500, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(500)) + scaleIn(initialScale = 1.08f, animationSpec = tween(500))
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(500, easing = FastOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(500)) + scaleOut(targetScale = 0.92f, animationSpec = tween(500))
        }
    ) {
        composable(NavDestinations.Login.route) {
            AuthScreen(navController = navController)
        }

        composable(NavDestinations.Home.route) {
            HomeScreen(
                navController = navController,
                authState = authState
            )
        }

        composable(
            NavDestinations.Note.route,
            arguments = listOf(navArgument("noteId") { type = NavType.StringType })
        ) {
            NoteScreen(navController)
        }

        composable(NavDestinations.Profile.route) {
            ProfileScreen(navController = navController)
        }

        composable(NavDestinations.Form.route) {
            FormScreen(navController, null)
        }

        composable(
            NavDestinations.FormWithId.route,
            arguments = listOf(navArgument("noteId") { type = NavType.StringType })
        ) {
            FormScreen(navController, null) // Le ViewModel gère maintenant le remoteId via savedStateHandle
        }

        composable(
            NavDestinations.Revision.route,
            arguments = listOf(navArgument("noteId") { type = NavType.StringType })
        ) {
            RevisionScreen(navController)
        }

        composable(NavDestinations.Games.route) {
            GameScreen(navController)
        }

        composable(
            NavDestinations.QuickMath.route,
            arguments = listOf(navArgument("gameId") { type = NavType.StringType })
        ) {
            QuickMathScreen(navController)
        }

        composable(
            NavDestinations.Memory.route,
            arguments = listOf(navArgument("gameId") { type = NavType.StringType })
        ) {
            MemoryScreen(navController)
        }

        composable(
            NavDestinations.WordScramble.route,
            arguments = listOf(navArgument("gameId") { type = NavType.StringType })
        ) {
            WordScrambleScreen(navController)
        }

        composable(NavDestinations.Trash.route) {
            TrashScreen(navController)
        }

        composable(
            NavDestinations.History.route,
            arguments = listOf(navArgument("noteId") { type = NavType.StringType })
        ) {
            HistoryScreen(navController)
        }
    }
}
