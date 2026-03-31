package com.example.work1.di

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FilterBadgeCache @Inject constructor() {
    private val _shouldShowBadge = MutableStateFlow(false)
    val shouldShowBadge: StateFlow<Boolean> = _shouldShowBadge

    fun updateBadgeVisibility(hasActiveFilters: Boolean) {
        _shouldShowBadge.value = hasActiveFilters
    }

    fun resetBadge() {
        _shouldShowBadge.value = false
    }
}