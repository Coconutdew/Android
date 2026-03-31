package com.example.work1.domain.repository

import com.example.work1.data.database.FavoriteJokeEntity
import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {
    fun getAllFavorites(): Flow<List<FavoriteJokeEntity>>
    suspend fun addToFavorites(joke: FavoriteJokeEntity)
    suspend fun removeFromFavorites(jokeId: Int)
    suspend fun isFavorite(jokeId: Int): Boolean
}