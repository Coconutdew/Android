package com.example.work1.domain.usecase

import com.example.work1.data.Joke
import com.example.work1.domain.repository.JokesRepository
import com.example.work1.util.NetworkResult
import javax.inject.Inject

class GetJokesUseCase @Inject constructor(
    private val repository: JokesRepository
) {
    suspend operator fun invoke(
        category: String? = null,
        limit: Int? = null,
        contains: String? = null
    ): NetworkResult<List<Joke>> {
        return repository.getJokes(category, limit, contains)
    }
}
