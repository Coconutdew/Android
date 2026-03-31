package com.example.work1.domain.repository

import android.content.Context
import com.example.work1.data.database.AppDatabase
import com.example.work1.data.database.FavoriteJokeEntity
import kotlinx.coroutines.flow.Flow

class FavoritesRepositoryImpl(context: Context) : FavoritesRepository {
    private val dao = AppDatabase.getInstance(context).favoriteJokeDao()

    override fun getAllFavorites(): Flow<List<FavoriteJokeEntity>> = dao.getAllFavorites()

    override suspend fun addToFavorites(joke: FavoriteJokeEntity) {
        dao.insert(joke)
    }

    override suspend fun removeFromFavorites(jokeId: Int) {
        dao.deleteById(jokeId)
    }

    override suspend fun isFavorite(jokeId: Int): Boolean {
        return dao.isFavorite(jokeId) > 0
    }
}