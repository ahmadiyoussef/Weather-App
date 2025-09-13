package com.example.weatherapp.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.cityDS by preferencesDataStore("city_store")

class CityStore(private val context: Context) {
    private val KEY = stringSetPreferencesKey("cities")
    private val defaults = setOf("Casablanca", "Rabat", "Marrakech", "Tangier", "Fes")

    val citiesFlow: Flow<List<String>> = context.cityDS.data.map { p ->
        (p[KEY] ?: defaults).sorted()
    }

    suspend fun addCity(name: String) {
        context.cityDS.edit { p ->
            val s = (p[KEY] ?: defaults).toMutableSet()
            s.add(name.trim())
            p[KEY] = s
        }
    }

    suspend fun removeCity(name: String) {
        context.cityDS.edit { p ->
            val s = (p[KEY] ?: defaults).toMutableSet()
            s.remove(name.trim())
            p[KEY] = s
        }
    }
}