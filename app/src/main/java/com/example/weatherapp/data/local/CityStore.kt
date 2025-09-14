package com.example.weatherapp.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.cityDataStore by preferencesDataStore(name = "city_store")


@Singleton
class CityStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val KEY = stringSetPreferencesKey("cities")
    private val defaults = setOf("Casablanca", "Rabat", "Marrakech", "Tangier", "Fes")

    val citiesFlow: Flow<List<String>> =
        context.cityDataStore.data.map { prefs ->
            (prefs[KEY] ?: defaults).sorted()
        }

    suspend fun addCity(name: String) {
        context.cityDataStore.edit { prefs ->
            val set = (prefs[KEY] ?: defaults).toMutableSet()
            set.add(name.trim())
            prefs[KEY] = set
        }
    }

    suspend fun removeCity(name: String) {
        context.cityDataStore.edit { prefs ->
            val set = (prefs[KEY] ?: defaults).toMutableSet()
            set.remove(name.trim())
            prefs[KEY] = set
        }
    }
}