package com.example.work1.domain.repository

import com.example.work1.api.RetrofitClient
import com.example.work1.data.Joke
import com.example.work1.util.NetworkResult

class JokesRepositoryImpl : JokesRepository {

    override suspend fun getJokes(
        category: String?,
        limit: Int?,
        contains: String?
    ): NetworkResult<List<Joke>> {
        return try {
            val jokes: List<Joke> = if (!category.isNullOrEmpty()) {
                RetrofitClient.jokesApiService.getJokesByCategory(category)
            } else {
                RetrofitClient.jokesApiService.getJokes()
            }

            val filtered = if (!contains.isNullOrEmpty()) {
                jokes.filter { it.setup.contains(contains, ignoreCase = true) || it.punchline.contains(contains, ignoreCase = true) }
            } else {
                jokes
            }

            val limited = if (limit != null) filtered.take(limit) else filtered

            NetworkResult.Success(limited)

        } catch (e: Exception) {
            NetworkResult.Error(e.localizedMessage ?: "Ошибка сети")
        }
    }
}