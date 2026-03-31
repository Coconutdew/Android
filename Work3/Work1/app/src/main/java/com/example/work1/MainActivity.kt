package com.example.work1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.work1.data.preferences.FilterPreferences
import com.example.work1.di.FilterBadgeCache
import com.example.work1.domain.repository.FavoritesRepositoryImpl
import com.example.work1.domain.repository.JokesRepositoryImpl
import com.example.work1.domain.usecase.GetFilteredJokesUseCase
import com.example.work1.ui.theme.Work1Theme
import com.example.work1.presentation.viewmodel.JokeViewModel
import com.example.work1.presentation.viewmodel.JokeViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Work1Theme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    var buttonsVisible by remember { mutableStateOf(true) }

    val context = LocalContext.current

    // Создаем зависимости
    val filterPreferences = remember { FilterPreferences(context) }
    val filterBadgeCache = remember { FilterBadgeCache() }
    val favoritesRepository = remember { FavoritesRepositoryImpl(context) }
    val getFilteredJokesUseCase = remember { GetFilteredJokesUseCase(JokesRepositoryImpl()) }

    val jokeViewModel: JokeViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return JokeViewModel(
                    context = context,
                    getFilteredJokesUseCase = getFilteredJokesUseCase,
                    favoritesRepository = favoritesRepository,
                    filterPreferences = filterPreferences,
                    filterBadgeCache = filterBadgeCache
                ) as T
            }
        }
    )

    Scaffold(
        bottomBar = {
            if (buttonsVisible) {
                BottomBar(
                    navController = navController,
                    state = buttonsVisible,
                    modifier = Modifier
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            NavigationGraph(
                navController = navController,
                onBottomBarVisibilityChanged = { buttonsVisible = it },
                jokeViewModel = jokeViewModel
            )
        }
    }
}