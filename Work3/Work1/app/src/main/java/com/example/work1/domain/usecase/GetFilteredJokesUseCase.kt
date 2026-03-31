package com.example.work1.domain.usecase

import com.example.work1.data.Joke
import com.example.work1.domain.repository.JokesRepository
import com.example.work1.util.NetworkResult
import javax.inject.Inject

class GetFilteredJokesUseCase @Inject constructor(
    private val repository: JokesRepository
) {
    suspend operator fun invoke(
        category: String,
        limit: Int,
        searchQuery: String
    ): NetworkResult<List<Joke>> {
        return try {

            val jokesResult = when {
                category != "all" -> repository.getJokesByCategory(category)
                else -> repository.getJokes()
            }

            when (jokesResult) {
                is NetworkResult.Success -> {
                    val jokes = jokesResult.data

                    val filtered = jokes.filter { joke ->
                        searchQuery.isEmpty() ||
                                joke.setup.contains(searchQuery, ignoreCase = true) ||
                                joke.punchline.contains(searchQuery, ignoreCase = true)
                    }

                    val limited = filtered.take(limit)

                    NetworkResult.Success(limited)
                }
                is NetworkResult.Error -> {
                    NetworkResult.Error(jokesResult.message)
                }
                is NetworkResult.Loading -> {
                    NetworkResult.Loading
                }
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.localizedMessage ?: "Ошибка загрузки")
        }
    }
}