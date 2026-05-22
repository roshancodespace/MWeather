package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.LocationEntity
import com.example.data.database.WeatherDatabase
import com.example.data.model.WeatherCondition
import com.example.data.model.WeatherReport
import com.example.data.repository.PresetCity
import com.example.data.repository.WeatherRepository
import com.example.data.repository.WeatherRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface WeatherReportState {
    object Loading : WeatherReportState
    data class Success(val report: WeatherReport) : WeatherReportState
    data class Error(val message: String) : WeatherReportState
}

enum class WeatherScreen {
    SPLASH, ONBOARDING, HOME, SEARCH
}

class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    private val sharedPrefs = application.getSharedPreferences("weather_prefs", Context.MODE_PRIVATE)
    private val database = WeatherDatabase.getDatabase(application)
    private val repository: WeatherRepository = WeatherRepositoryImpl(database.weatherDao())

    // Unit Preference State
    private val _isCelsius = MutableStateFlow(sharedPrefs.getBoolean("is_celsius", true))
    val isCelsius: StateFlow<Boolean> = _isCelsius.asStateFlow()

    // Onboarding Status State
    private val _isOnboarded = MutableStateFlow(sharedPrefs.getBoolean("is_onboarded", false))
    val isOnboarded: StateFlow<Boolean> = _isOnboarded.asStateFlow()

    // Active Screen state
    private val _activeScreen = MutableStateFlow(WeatherScreen.SPLASH)
    val activeScreen: StateFlow<WeatherScreen> = _activeScreen.asStateFlow()

    fun navigateTo(screen: WeatherScreen) {
        _activeScreen.value = screen
    }

    fun finishSplash() {
        if (_isOnboarded.value) {
            _activeScreen.value = WeatherScreen.HOME
        } else {
            _activeScreen.value = WeatherScreen.ONBOARDING
        }
    }

    // Current report state
    private val _weatherState = MutableStateFlow<WeatherReportState>(WeatherReportState.Loading)
    val weatherState: StateFlow<WeatherReportState> = _weatherState.asStateFlow()

    // Search query & results
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _presetCities = MutableStateFlow<List<PresetCity>>(emptyList())
    val presetCities: StateFlow<List<PresetCity>> = _presetCities.asStateFlow()

    // List of saved/favorite locations from the DB
    val savedLocations: StateFlow<List<LocationEntity>> = repository.savedLocations
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _currentLocationLabel = MutableStateFlow(sharedPrefs.getString("current_city", "Tokyo") ?: "Tokyo")
    val currentLocationLabel: StateFlow<String> = _currentLocationLabel.asStateFlow()

    private var currentLatitude = sharedPrefs.getFloat("current_lat", 35.6762f).toDouble()
    private var currentLongitude = sharedPrefs.getFloat("current_lng", 139.6503f).toDouble()

    init {
        // Load initial city weather
        loadWeather(currentLatitude, currentLongitude, _currentLocationLabel.value)
        searchPresets("")
    }

    fun loadWeather(lat: Double, lng: Double, cityName: String) {
        viewModelScope.launch {
            _weatherState.value = WeatherReportState.Loading
            _currentLocationLabel.value = cityName
            currentLatitude = lat
            currentLongitude = lng

            // Save basic states in sharedPrefs
            sharedPrefs.edit()
                .putString("current_city", cityName)
                .putFloat("current_lat", lat.toFloat())
                .putFloat("current_lng", lng.toFloat())
                .apply()

            // Try to load cached weather first
            val cached = repository.getCachedWeather(cityName)
            if (cached != null) {
                _weatherState.value = WeatherReportState.Success(cached)
            }

            try {
                val fresh = repository.fetchWeatherForCoords(lat, lng, cityName)
                _weatherState.value = WeatherReportState.Success(fresh)
            } catch (e: Exception) {
                if (_weatherState.value !is WeatherReportState.Success) {
                    _weatherState.value = WeatherReportState.Error(e.localizedMessage ?: "Failed to retrieve weather reports.")
                }
            }
        }
    }

    fun loadWeatherByCityName(cityName: String) {
        viewModelScope.launch {
            _weatherState.value = WeatherReportState.Loading
            _currentLocationLabel.value = cityName

            // Try to load from cache
            val cached = repository.getCachedWeather(cityName)
            if (cached != null) {
                currentLatitude = cached.latitude
                currentLongitude = cached.longitude
                _weatherState.value = WeatherReportState.Success(cached)
            }

            try {
                val fresh = repository.fetchWeatherForCity(cityName)
                currentLatitude = fresh.latitude
                currentLongitude = fresh.longitude
                _weatherState.value = WeatherReportState.Success(fresh)
                
                sharedPrefs.edit()
                    .putString("current_city", cityName)
                    .putFloat("current_lat", fresh.latitude.toFloat())
                    .putFloat("current_lng", fresh.longitude.toFloat())
                    .apply()
            } catch (e: Exception) {
                if (_weatherState.value !is WeatherReportState.Success) {
                    _weatherState.value = WeatherReportState.Error(e.localizedMessage ?: "Failed to find location data.")
                }
            }
        }
    }

    fun refresh() {
        loadWeather(currentLatitude, currentLongitude, _currentLocationLabel.value)
    }

    fun toggleTempUnit() {
        val newUnit = !_isCelsius.value
        _isCelsius.value = newUnit
        sharedPrefs.edit().putBoolean("is_celsius", newUnit).apply()
    }

    fun setOnboarded(onboarded: Boolean) {
        _isOnboarded.value = onboarded
        sharedPrefs.edit().putBoolean("is_onboarded", onboarded).apply()
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        searchPresets(query)
    }

    private fun searchPresets(query: String) {
        viewModelScope.launch {
            _presetCities.value = repository.searchPresets(query)
        }
    }

    fun saveLocation(name: String, lat: Double, lng: Double) {
        viewModelScope.launch {
            repository.saveLocation(name, lat, lng)
        }
    }

    fun unsaveLocation(id: Int) {
        viewModelScope.launch {
            repository.removeLocationById(id)
        }
    }

    fun saveCurrentLocationToFavorites() {
        viewModelScope.launch {
            // Avoid duplicate coordinates saving if already favorited
            val existing = repository.getSavedLocationsList()
            if (existing.none { it.name.equals(_currentLocationLabel.value, ignoreCase = true) }) {
                repository.saveLocation(_currentLocationLabel.value, currentLatitude, currentLongitude)
            }
        }
    }
}
