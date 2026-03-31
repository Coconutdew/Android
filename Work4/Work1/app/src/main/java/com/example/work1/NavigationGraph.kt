package com.example.work1

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import com.example.work1.domain.repository.JokesRepositoryImpl
import com.example.work1.domain.usecase.GetJokesUseCase
import com.example.work1.presentation.screen.EditProfileScreen
import com.example.work1.presentation.screen.FavoritesScreen
import com.example.work1.presentation.screen.FilterScreen
import com.example.work1.presentation.screen.Screen1
import com.example.work1.presentation.screen.JokeDetailScreen
import com.example.work1.presentation.viewmodel.JokeViewModel
import com.example.work1.presentation.viewmodel.JokeViewModelFactory

@Composable
fun NavigationGraph(
    navController: NavHostController,
    onBottomBarVisibilityChanged: (Boolean) -> Unit,
    jokeViewModel: JokeViewModel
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

        composable(Routes.Screen3.route) {
            onBottomBarVisibilityChanged(true)
            Screen3(navController = navController, viewModel = jokeViewModel)
        }

        composable(Routes.EditProfile.route) {
            onBottomBarVisibilityChanged(false)
            EditProfileScreen(navController = navController)
        }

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