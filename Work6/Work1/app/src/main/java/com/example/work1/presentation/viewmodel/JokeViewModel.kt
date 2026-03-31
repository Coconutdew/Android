package com.example.work1.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.work1.data.Joke
import com.example.work1.data.database.FavoriteJokeEntity
import com.example.work1.data.preferences.FilterPreferences
import com.example.work1.data.preferences.FilterSettings
import com.example.work1.di.FilterBadgeCache
import com.example.work1.domain.repository.FavoritesRepository
import com.example.work1.domain.usecase.GetFilteredJokesUseCase
import com.example.work1.util.NetworkResult
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class JokeViewModel(
    private val context: Context,
    private val getFilteredJokesUseCase: GetFilteredJokesUseCase,
    private val favoritesRepository: FavoritesRepository,
    private val filterPreferences: FilterPreferences,
    val filterBadgeCache: FilterBadgeCache
) : ViewModel() {

    private val _jokes = MutableStateFlow<List<Joke>>(emptyList())
    val jokes: StateFlow<List<Joke>> = _jokes.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _currentFilters = MutableStateFlow(FilterSettings())
    val currentFilters: StateFlow<FilterSettings> = _currentFilters.asStateFlow()

    val favorites: Flow<List<FavoriteJokeEntity>> = favoritesRepository.getAllFavorites()

    init {
        loadFilters()
    }

    private fun loadFilters() {
        viewModelScope.launch {
            filterPreferences.filterFlow.collect { settings ->
                _currentFilters.value = settings
                val hasActiveFilters = settings.category != "all" ||
                        settings.searchQuery.isNotEmpty() ||
                        settings.limit != 12
                filterBadgeCache.updateBadgeVisibility(hasActiveFilters)
                fetchJokesWithFilters(settings)
            }
        }
    }

    fun fetchJokesWithFilters(settings: FilterSettings) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            when (val result = getFilteredJokesUseCase(
                settings.category,
                settings.limit,
                settings.searchQuery
            )) {
                is NetworkResult.Success -> {
                    _jokes.value = result.data
                    _error.value = null
                }
                is NetworkResult.Error -> {
                    _error.value = result.message
                    _jokes.value = emptyList()
                }
                is NetworkResult.Loading -> {
                    // Loading state is already handled
                }
            }
            _isLoading.value = false
        }
    }

    fun updateFilters(category: String, limit: Int, searchQuery: String) {
        viewModelScope.launch {
            val newSettings = FilterSettings(category, limit, searchQuery)
            filterPreferences.saveFilterSettings(newSettings)
        }
    }

    fun resetFilters() {
        viewModelScope.launch {
            filterPreferences.resetFilters()
            filterBadgeCache.resetBadge()
        }
    }

    fun addToFavorites(joke: Joke) {
        viewModelScope.launch {
            favoritesRepository.addToFavorites(
                FavoriteJokeEntity(
                    id = joke.id,
                    type = joke.type,
                    setup = joke.setup,
                    punchline = joke.punchline
                )
            )
        }
    }

    fun removeFromFavorites(jokeId: Int) {
        viewModelScope.launch {
            favoritesRepository.removeFromFavorites(jokeId)
        }
    }

    suspend fun isFavorite(jokeId: Int): Boolean {
        return favoritesRepository.isFavorite(jokeId)
    }
}