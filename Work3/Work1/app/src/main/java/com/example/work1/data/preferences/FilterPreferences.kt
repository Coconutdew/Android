package com.example.work1.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "filter_preferences")

class FilterPreferences(private val context: Context) {

    companion object {
        private val CATEGORY_KEY = stringPreferencesKey("filter_category")
        private val LIMIT_KEY = intPreferencesKey("filter_limit")
        private val SEARCH_QUERY_KEY = stringPreferencesKey("filter_search_query")
    }

    val filterFlow: Flow<FilterSettings> = context.dataStore.data.map { preferences ->
        FilterSettings(
            category = preferences[CATEGORY_KEY] ?: "all",
            limit = preferences[LIMIT_KEY] ?: 12,
            searchQuery = preferences[SEARCH_QUERY_KEY] ?: ""
        )
    }

    suspend fun saveFilterSettings(settings: FilterSettings) {
        context.dataStore.edit { preferences ->
            preferences[CATEGORY_KEY] = settings.category
            preferences[LIMIT_KEY] = settings.limit
            preferences[SEARCH_QUERY_KEY] = settings.searchQuery
        }
    }

    suspend fun resetFilters() {
        context.dataStore.edit { preferences ->
            preferences.remove(CATEGORY_KEY)
            preferences.remove(LIMIT_KEY)
            preferences.remove(SEARCH_QUERY_KEY)
        }
    }
}

data class FilterSettings(
    val category: String = "all",
    val limit: Int = 12,
    val searchQuery: String = ""
)