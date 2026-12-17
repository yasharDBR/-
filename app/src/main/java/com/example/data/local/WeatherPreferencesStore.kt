package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.IranCities
import com.example.data.model.CityWeatherForecast
import com.squareup.moshi.Moshi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.weatherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "iran_weather_preferences"
)

class WeatherPreferencesStore(
    private val context: Context,
    moshi: Moshi
) {
    private val forecastAdapter = moshi.adapter(CityWeatherForecast::class.java)

    private val selectedCityKey = stringPreferencesKey("selected_city_id")
    private val favoriteCitiesKey = stringSetPreferencesKey("favorite_city_ids")

    private fun cacheKeyForCity(cityId: String) = stringPreferencesKey("weather_cache_$cityId")

    val selectedCityId: Flow<String> = context.weatherDataStore.data.map { prefs ->
        prefs[selectedCityKey] ?: IranCities.defaultCity.id
    }

    val favoriteCityIds: Flow<Set<String>> = context.weatherDataStore.data.map { prefs ->
        prefs[favoriteCitiesKey] ?: DEFAULT_FAVORITES
    }

    suspend fun saveSelectedCityId(cityId: String) {
        context.weatherDataStore.edit { prefs ->
            prefs[selectedCityKey] = cityId
        }
    }

    suspend fun toggleFavoriteCity(cityId: String) {
        context.weatherDataStore.edit { prefs ->
            val current = prefs[favoriteCitiesKey]?.toMutableSet() ?: DEFAULT_FAVORITES.toMutableSet()
            if (current.contains(cityId)) {
                current.remove(cityId)
            } else {
                current.add(cityId)
            }
            prefs[favoriteCitiesKey] = current
        }
    }

    suspend fun saveCachedWeather(cityId: String, forecast: CityWeatherForecast) {
        val json = forecastAdapter.toJson(forecast)
        context.weatherDataStore.edit { prefs ->
            prefs[cacheKeyForCity(cityId)] = json
        }
    }

    suspend fun getCachedWeather(cityId: String): CityWeatherForecast? {
        val prefs = context.weatherDataStore.data.first()
        val json = prefs[cacheKeyForCity(cityId)] ?: return null
        return runCatching { forecastAdapter.fromJson(json) }.getOrNull()
    }

    companion object {
        val DEFAULT_FAVORITES = setOf("tehran", "mashhad", "isfahan", "shiraz")
    }
}
