package com.example.work1.domain.repository

import com.example.work1.data.Joke
import com.example.work1.util.NetworkResult

interface JokesRepository {
    // Получить все шутки
    suspend fun getJokes(): NetworkResult<List<Joke>>

    // Получить шутки по категории
    suspend fun getJokesByCategory(category: String): NetworkResult<List<Joke>>
}