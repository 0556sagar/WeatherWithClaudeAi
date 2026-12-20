package com.weatherapp.domain.usecase

import com.weatherapp.data.model.CurrentWeather
import com.weatherapp.data.repository.WeatherRepository
import com.weatherapp.data.repository.Result
import javax.inject.Inject

class GetCurrentWeatherUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(lat: Double, lon: Double): Result<CurrentWeather> {
        return repository.getCurrentWeather(lat, lon)
    }
}
