package com.example.work1.domain.repository

import com.example.work1.api.RetrofitClient
import com.example.work1.data.Joke
import com.example.work1.util.NetworkResult

class JokesRepositoryImpl : JokesRepository {

    override suspend fun getJokes(): NetworkResult<List<Joke>> {
        return try {
            val jokes = RetrofitClient.jokesApiService.getJokes()
            NetworkResult.Success(jokes)
        } catch (e: Exception) {
            NetworkResult.Error(e.localizedMessage ?: "Ошибка сети при загрузке шуток")
        }
    }

    override suspend fun getJokesByCategory(category: String): NetworkResult<List<Joke>> {
        return try {
            val jokes = RetrofitClient.jokesApiService.getJokesByCategory(category)
            NetworkResult.Success(jokes)
        } catch (e: Exception) {
            NetworkResult.Error(e.localizedMessage ?: "Ошибка сети при загрузке шуток категории $category")
        }
    }
}