package com.weatherapp.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatherapp.data.model.AirQuality
import com.weatherapp.data.model.CurrentWeather
import com.weatherapp.data.model.DailyForecast
import com.weatherapp.data.model.HourlyForecast
import com.weatherapp.data.model.SavedLocation
import com.weatherapp.data.repository.Result
import com.weatherapp.domain.usecase.GetAirQualityUseCase
import com.weatherapp.domain.usecase.GetCurrentWeatherUseCase
import com.weatherapp.domain.usecase.GetDailyForecastUseCase
import com.weatherapp.domain.usecase.GetHourlyForecastUseCase
import com.weatherapp.domain.usecase.ReverseGeocodeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val getCurrentWeather: GetCurrentWeatherUseCase,
    private val getHourlyForecast: GetHourlyForecastUseCase,
    private val getDailyForecast: GetDailyForecastUseCase,
    private val getAirQuality: GetAirQualityUseCase,
    private val reverseGeocode: ReverseGeocodeUseCase
) : ViewModel() {

    private val _currentWeather = mutableStateOf<CurrentWeather?>(null)
    val currentWeather: StateFlow<CurrentWeather?> = _currentWeather.asStateFlow()

    private val _hourlyForecast = mutableStateOf<List<HourlyForecast>>(emptyList())
    val hourlyForecast: StateFlow<List<HourlyForecast>> = _hourlyForecast.asStateFlow()

    private val _dailyForecast = mutableStateOf<List<DailyForecast>>(emptyList())
    val dailyForecast: StateFlow<List<DailyForecast>> = _dailyForecast.asStateFlow()

    private val _airQuality = mutableStateOf<AirQuality?>(null)
    val airQuality: StateFlow<AirQuality?> = _airQuality.asStateFlow()

    private val _isLoading = mutableStateOf(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = mutableStateOf<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _currentLocation = mutableStateOf<SavedLocation?>(null)
    val currentLocation: StateFlow<SavedLocation?> = _currentLocation.asStateFlow()

    fun loadWeather(lat: Double, lon: Double) {
        _isLoading.value = true
        _error.value = null

        viewModelScope.launch {
            val weatherResult = getCurrentWeather(lat, lon)
            when (weatherResult) {
                is Result.Success -> {
                    _currentWeather.value = weatherResult.data
                    loadAdditionalData(lat, lon)
                }
                is Result.Failure -> {
                    _error.value = weatherResult.exception.message
                    _isLoading.value = false
                }
            }
        }
    }

    private fun loadAdditionalData(lat: Double, lon: Double) {
        viewModelScope.launch {
            val hourlyResult = getHourlyForecast(lat, lon)
            if (hourlyResult is Result.Success) {
                _hourlyForecast.value = hourlyResult.data
            }

            val dailyResult = getDailyForecast(lat, lon)
            if (dailyResult is Result.Success) {
                _dailyForecast.value = dailyResult.data
            }

            val airResult = getAirQuality(lat, lon)
            if (airResult is Result.Success) {
                _airQuality.value = airResult.data
            }

            val locationResult = reverseGeocode(lat, lon)
            if (locationResult is Result.Success) {
                locationResult.data?.let { _currentLocation.value = it }
            }

            _isLoading.value = false
        }
    }

    fun refreshWeather() {
        _currentLocation.value?.let { location ->
            loadWeather(location.latitude, location.longitude)
        }
    }

    fun setLocation(location: SavedLocation) {
        _currentLocation.value = location
        loadWeather(location.latitude, location.longitude)
    }
}
