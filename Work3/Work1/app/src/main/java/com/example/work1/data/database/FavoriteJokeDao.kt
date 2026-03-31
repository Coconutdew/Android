package com.example.work1.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteJokeDao {
    @Query("SELECT * FROM favorite_jokes ORDER BY timestamp DESC")
    fun getAllFavorites(): Flow<List<FavoriteJokeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(joke: FavoriteJokeEntity)

    @Query("DELETE FROM favorite_jokes WHERE id = :jokeId")
    suspend fun deleteById(jokeId: Int)

    @Query("SELECT COUNT(*) FROM favorite_jokes WHERE id = :jokeId")
    suspend fun isFavorite(jokeId: Int): Int
}