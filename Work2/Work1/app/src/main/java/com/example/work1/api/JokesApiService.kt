package com.example.work1.api

import com.example.work1.data.Joke
import retrofit2.http.GET
import retrofit2.http.Path

interface JokesApiService {

    @GET("jokes/ten")
    suspend fun getJokes(): List<Joke>

    // Получение шуток по типу: general, programming, knock-knock
    @GET("jokes/{type}/ten")
    suspend fun getJokesByCategory(@Path("type") type: String): List<Joke>
}

