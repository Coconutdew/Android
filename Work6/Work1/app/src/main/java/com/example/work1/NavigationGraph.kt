package com.example.work1

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.example.profile.ProfileActivityProvider
import com.example.profile.editProfileScreen
import com.example.profile.profileScreen
import com.example.work1.presentation.screen.*
import com.example.work1.presentation.viewmodel.JokeViewModel

@Composable
fun NavigationGraph(
    navController: NavHostController,
    onBottomBarVisibilityChanged: (Boolean) -> Unit,
    jokeViewModel: JokeViewModel,
    profileActivityProvider: ProfileActivityProvider
) {
    NavHost(navController, startDestination = Routes.Welcome.route) {
        composable(Routes.Welcome.route) {
            onBottomBarVisibilityChanged(false)
            Welcome(navController)
        }

        composable(Routes.Screen1.route) {
            onBottomBarVisibilityChanged(true)
            Screen1(navController = navController, viewModel = jokeViewModel)
        }

        composable(Routes.Screen2.route) {
            onBottomBarVisibilityChanged(true)
            Screen2(navController = navController, viewModel = jokeViewModel)
        }

        // Экран профиля из модуля profile
        profileScreen(
            activityProvider = profileActivityProvider,
            onNavigateToEditProfile = {
                navController.navigate("edit_profile_screen")
            }
        )

        // Экран редактирования профиля из модуля profile
        editProfileScreen(
            activityProvider = profileActivityProvider,
            onProfileSaved = {
                navController.popBackStack()
            }
        )

        composable(Routes.Filter.route) {
            onBottomBarVisibilityChanged(false)
            FilterScreen(navController = navController, viewModel = jokeViewModel)
        }

        composable(Routes.Favorites.route) {
            onBottomBarVisibilityChanged(false)
            FavoritesScreen(navController = navController, viewModel = jokeViewModel)
        }

        composable(
            Routes.JokeDetail.route,
            arguments = listOf(navArgument("jokeIndex") { type = NavType.IntType })
        ) { backStackEntry ->
            onBottomBarVisibilityChanged(false)
            val jokeIndex = backStackEntry.arguments?.getInt("jokeIndex") ?: 0
            JokeDetailScreen(
                jokeIndex = jokeIndex,
                viewModel = jokeViewModel,
                navController = navController
            )
        }
    }
}