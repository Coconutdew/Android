package com.example.work1.data

data class Profile(
    val fullName: String = "",
    val avatarUri: String = "",
    val resumeUrl: String = "",
    val position: String = "",
    val email: String = "",
    val reminderTime: String = ""  // Время в формате HH:MM
)