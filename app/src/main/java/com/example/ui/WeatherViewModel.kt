package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.IranCities
import com.example.data.IranianCity
import com.example.data.WeatherRepository
import com.example.data.local.WeatherPreferencesStore
import com.example.data.model.CityWeatherForecast
import com.example.data.remote.OpenMeteoApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WeatherUiState(
    val selectedCity: IranianCity = IranCities.defaultCity,
    val favoriteCityIds: Set<String> = WeatherPreferencesStore.DEFAULT_FAVORITES,
    val forecast: CityWeatherForecast? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isOfflineFallback: Boolean = false,
    val statusMessageFa: String? = null,
    val isCitySheetOpen: Boolean = false,
    val citySearchQuery: String = ""
) {
    val favoriteCities: List<IranianCity>
        get() = IranCities.all.filter { favoriteCityIds.contains(it.id) }

    val filteredCities: List<IranianCity>
        get() {
            val q = citySearchQuery.trim()
            if (q.isEmpty()) return IranCities.all
            return IranCities.all.filter { city ->
                city.nameFa.contains(q) || city.provinceFa.contains(q)
            }
        }
}

class WeatherViewModel(
    private val repository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private var fetchJob: Job? = null

    init {
        observeFavorites()
        loadInitialCity()
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            repository.favoriteCityIds.collect { favorites ->
                _uiState.update { it.copy(favoriteCityIds = favorites) }
            }
        }
    }

    private fun loadInitialCity() {
        viewModelScope.launch {
            val savedId = repository.selectedCityId.first()
            val city = IranCities.findById(savedId)
            loadWeatherForCity(city = city, isManualRefresh = false)
        }
    }

    fun selectCity(city: IranianCity) {
        _uiState.update {
            it.copy(
                selectedCity = city,
                isCitySheetOpen = false,
                citySearchQuery = ""
            )
        }
        viewModelScope.launch {
            repository.selectCity(city.id)
        }
        loadWeatherForCity(city = city, isManualRefresh = false)
    }

    fun refresh() {
        loadWeatherForCity(city = _uiState.value.selectedCity, isManualRefresh = true)
    }

    fun toggleFavorite(cityId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(cityId)
        }
    }

    fun openCitySelector() {
        _uiState.update { it.copy(isCitySheetOpen = true) }
    }

    fun closeCitySelector() {
        _uiState.update { it.copy(isCitySheetOpen = false, citySearchQuery = "") }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(citySearchQuery = query) }
    }

    private fun loadWeatherForCity(city: IranianCity, isManualRefresh: Boolean) {
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            val cached = repository.getCachedWeather(city.id)
            _uiState.update { state ->
                state.copy(
                    selectedCity = city,
                    forecast = cached ?: if (state.forecast?.cityId == city.id) state.forecast else null,
                    isLoading = cached == null && !isManualRefresh,
                    isRefreshing = isManualRefresh || cached != null,
                    isOfflineFallback = cached != null,
                    statusMessageFa = null
                )
            }

            val result = repository.fetchWeather(city)
            _uiState.update { state ->
                state.copy(
                    forecast = result.forecast ?: state.forecast,
                    isLoading = false,
                    isRefreshing = false,
                    isOfflineFallback = result.isOfflineFallback,
                    statusMessageFa = result.statusMessageFa
                )
            }
        }
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val appContext = context.applicationContext
            val moshi = OpenMeteoApi.createMoshi()
            val api = OpenMeteoApi.create(moshi)
            val store = WeatherPreferencesStore(appContext, moshi)
            val repository = WeatherRepository(api, store)
            return WeatherViewModel(repository) as T
        }
    }
}
