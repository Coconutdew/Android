package com.example.work1.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.work1.data.preferences.FilterPreferences
import com.example.work1.di.FilterBadgeCache
import com.example.work1.domain.repository.FavoritesRepository
import com.example.work1.domain.usecase.GetFilteredJokesUseCase
import com.example.work1.domain.usecase.GetJokesUseCase

class JokeViewModelFactory(
    private val context: Context,
    private val getFilteredJokesUseCase: GetFilteredJokesUseCase,
    private val favoritesRepository: FavoritesRepository,
    private val filterPreferences: FilterPreferences,
    private val filterBadgeCache: FilterBadgeCache
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(JokeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return JokeViewModel(
                context = context,
                getFilteredJokesUseCase = getFilteredJokesUseCase,
                favoritesRepository = favoritesRepository,
                filterPreferences = filterPreferences,
                filterBadgeCache = filterBadgeCache
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}