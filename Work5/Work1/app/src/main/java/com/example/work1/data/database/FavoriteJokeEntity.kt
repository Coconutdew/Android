package com.example.work1.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_jokes")
data class FavoriteJokeEntity(
    @PrimaryKey
    val id: Int,
    val type: String,
    val setup: String,
    val punchline: String,
    val timestamp: Long = System.currentTimeMillis()
)