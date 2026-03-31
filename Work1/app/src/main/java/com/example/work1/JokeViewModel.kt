package com.example.work1

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.work1.api.RetrofitClient
import com.example.work1.data.Joke
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class JokeViewModel : ViewModel() {
    // Приватный изменяемый поток для списка шуток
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
        _jokes.value = fallbackJokes.take(12)
    }

    fun fetchJokes(count: Int = 12) {
        if (_jokes.value.size >= count && _jokes.value != fallbackJokes.take(count)) {
            android.util.Log.d("JokeViewModel", "Using cached data, skipping network request")
            return
        }

        _isLoading.value = true
        _error.value = null

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val jokeList = _jokes.value.toMutableList()
                var successCount = 0
                var errorCount = 0

                if (jokeList.isEmpty()) {
                    jokeList.addAll(fallbackJokes.take(count))
                    withContext(Dispatchers.Main) {
                        _jokes.value = jokeList.toList()
                    }
                }

                var shouldStop = false
                val maxApiRequests = 5

                for (index in 0 until maxApiRequests) {
                    if (shouldStop) break

                    try {
                        if (index > 0) {
                            delay(2000)
                        }

                        val response = RetrofitClient.jokesApiService.getJokes()
                        if (response.isSuccessful) {
                            response.body()?.firstOrNull()?.let { joke ->

                                if (!jokeList.any { it.id == joke.id }) {
                                    if (index < jokeList.size) {
                                        jokeList[index] = joke
                                    } else if (jokeList.size < count) {
                                        jokeList.add(joke)
                                    }
                                    successCount++
                                    android.util.Log.d("JokeViewModel", "Loaded joke ${index + 1}: ${joke.setup}")
                                    withContext(Dispatchers.Main) {
                                        _jokes.value = jokeList.take(count).toList()
                                    }
                                }
                            }
                        } else {
                            errorCount++
                            android.util.Log.w("JokeViewModel", "Response not successful: ${response.code()}")
                            if (response.code() == 403 || response.code() == 429) {
                                android.util.Log.w("JokeViewModel", "API blocked, using fallback data")
                                shouldStop = true
                            }
                        }
                    } catch (e: Exception) {
                        errorCount++
                        android.util.Log.e("JokeViewModel", "Error loading joke ${index + 1}: ${e.message}")
                    }
                }

                withContext(Dispatchers.Main) {
                    if (jokeList.isNotEmpty()) {
                        android.util.Log.d("JokeViewModel", "Successfully loaded ${jokeList.size} jokes (${successCount} from API)")
                        _jokes.value = jokeList.take(count).toList()
                        _error.value = null
                    } else {
                        _error.value = "Не удалось загрузить шутки"
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("JokeViewModel", "Fatal error: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    _jokes.value = fallbackJokes.take(count)
                    _error.value = null
                }
            } finally {
                _isLoading.value = false
            }
        }
    }
}