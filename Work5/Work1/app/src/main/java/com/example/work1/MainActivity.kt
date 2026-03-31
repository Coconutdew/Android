package com.example.work1

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.work1.data.ProfileRepository
import com.example.work1.data.preferences.FilterPreferences
import com.example.work1.di.FilterBadgeCache
import com.example.work1.domain.repository.FavoritesRepositoryImpl
import com.example.work1.domain.repository.JokesRepositoryImpl
import com.example.work1.domain.usecase.GetFilteredJokesUseCase
import com.example.work1.presentation.viewmodel.JokeViewModel
import com.example.work1.presentation.viewmodel.JokeViewModelFactory
import com.example.work1.ui.theme.Work1Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Запрос разрешения на уведомления для Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
            }
        }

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

    // Зависимости
    val repository = JokesRepositoryImpl()
    val getFilteredJokesUseCase = GetFilteredJokesUseCase(repository)
    val favoritesRepository = FavoritesRepositoryImpl(context)
    val filterPreferences = FilterPreferences(context)
    val filterBadgeCache = FilterBadgeCache()

    val factory = JokeViewModelFactory(
        context = context,
        getFilteredJokesUseCase = getFilteredJokesUseCase,
        favoritesRepository = favoritesRepository,
        filterPreferences = filterPreferences,
        filterBadgeCache = filterBadgeCache
    )

    val jokeViewModel: JokeViewModel = viewModel(factory = factory)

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