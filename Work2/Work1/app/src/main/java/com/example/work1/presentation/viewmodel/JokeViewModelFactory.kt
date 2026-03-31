package com.example.work1.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.work1.domain.usecase.GetJokesUseCase

class JokeViewModelFactory(
    private val getJokesUseCase: GetJokesUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(JokeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return JokeViewModel(getJokesUseCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}