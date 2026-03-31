package com.example.work1.domain.repository

import com.example.work1.data.Joke
import com.example.work1.util.NetworkResult

interface JokesRepository {
    suspend fun getJokes(
        category: String? = null,
        limit: Int? = null,
        contains: String? = null
    ): NetworkResult<List<Joke>>
}