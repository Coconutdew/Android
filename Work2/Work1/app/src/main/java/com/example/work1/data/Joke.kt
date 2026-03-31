package com.example.work1.data

import com.google.gson.annotations.SerializedName

// Модель шутки
data class Joke(
    @SerializedName("type") val type: String,
    @SerializedName("setup") val setup: String,
    @SerializedName("punchline") val punchline: String,
    @SerializedName("id") val id: Int
)

