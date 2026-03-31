package com.example.work1.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.work1.data.Joke
import com.example.work1.domain.usecase.GetJokesUseCase
import com.example.work1.util.NetworkResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class JokeViewModel(
    private val getJokesUseCase: GetJokesUseCase
) : ViewModel() {

    private val _jokes = MutableStateFlow<List<Joke>>(emptyList())
    val jokes: StateFlow<List<Joke>> = _jokes.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val fallbackJokes = listOf(
        Joke("general", "What did the fish say when it hit the wall?", "Dam.", 1),
        Joke("general", "How do you make a tissue dance?", "You put a little boogie on it.", 2),
        Joke("general", "What's Forrest Gump's password?", "1Forrest1", 3),
        Joke("general", "What do you call a belt made out of watches?", "A waist of time.", 4),
        Joke("general", "Why can't bicycles stand on their own?", "They are two tired", 5),
        Joke("general", "How does a train eat?", "It goes chew, chew", 6),
        Joke("general", "What do you call a singing Laptop?", "A Dell", 7),
        Joke("general", "How many lips does a flower have?", "Tulips", 8),
        Joke("general", "What kind of shoes does a thief wear?", "Sneakers", 9),
        Joke("general", "What's the best time to go to the dentist?", "Tooth hurty.", 10),
        Joke("knock-knock", "Knock knock. \\n Who's there? \\n A broken pencil. \\n A broken pencil who?", "Never mind. It's pointless.", 11),
        Joke("knock-knock", "Knock knock. \\n Who's there? \\n Cows go. \\n Cows go who?", "No, cows go moo.", 12)

    )

    init {
        _jokes.value = fallbackJokes
        fetchJokes()
    }

    fun fetchJokes(category: String? = null, limit: Int? = 12, contains: String? = null) {
        _isLoading.value = true
        _error.value = null

        viewModelScope.launch {
            when (val result = getJokesUseCase(category, limit, contains)) {
                is NetworkResult.Success -> {
                    val data = result.data
                    _jokes.value = if (data.isNullOrEmpty()) fallbackJokes else data
                    _error.value = null
                }
                is NetworkResult.Error -> {
                    _jokes.value = fallbackJokes
                    _error.value = result.message
                }
                is NetworkResult.Loading -> {
                    _isLoading.value = true
                }
            }
            _isLoading.value = false
        }
    }
}