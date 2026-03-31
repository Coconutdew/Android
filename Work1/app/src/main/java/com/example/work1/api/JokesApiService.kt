package com.example.work1.api

import com.example.work1.data.Joke
import retrofit2.Response
import retrofit2.http.GET

interface JokesApiService {
    @GET("joke")
    suspend fun getJokes(): Response<List<Joke>>
}

