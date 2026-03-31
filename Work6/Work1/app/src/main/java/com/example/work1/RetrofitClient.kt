package com.example.work1.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // Используем оригинальный API
    private const val BASE_URL = "https://official-joke-api.appspot.com/"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(OkHttpClientProvider.client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val jokesApiService: JokesApiService by lazy {
        retrofit.create(JokesApiService::class.java)
    }
}