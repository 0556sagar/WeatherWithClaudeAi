package com.weatherapp.domain.usecase

import com.weatherapp.data.model.HourlyForecast
import com.weatherapp.data.repository.WeatherRepository
import com.weatherapp.data.repository.Result
import javax.inject.Inject

class GetHourlyForecastUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(lat: Double, lon: Double): Result<List<HourlyForecast>> {
        return repository.getHourlyForecast(lat, lon)
    }
}