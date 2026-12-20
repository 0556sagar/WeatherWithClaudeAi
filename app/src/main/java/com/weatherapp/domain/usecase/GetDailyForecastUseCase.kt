package com.weatherapp.domain.usecase

import com.weatherapp.data.model.DailyForecast
import com.weatherapp.data.repository.WeatherRepository
import com.weatherapp.data.repository.Result
import javax.inject.Inject

class GetDailyForecastUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(lat: Double, lon: Double): Result<List<DailyForecast>> {
        return repository.getDailyForecast(lat, lon)
    }
}