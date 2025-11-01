package com.dharma.weatherpandaappapi.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {

    private object PreferencesKeys {
        val LAST_CITY = stringPreferencesKey("last_city")
    }
    val lastCity: Flow<String> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.LAST_CITY] ?: "Cepu"
        }
    suspend fun saveLastCity(city: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.LAST_CITY] = city
        }
    }
}