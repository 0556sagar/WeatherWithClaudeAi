package com.weatherapp.domain.usecase

import com.weatherapp.data.model.AirQuality
import com.weatherapp.data.repository.WeatherRepository
import com.weatherapp.data.repository.Result
import javax.inject.Inject

class GetAirQualityUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(lat: Double, lon: Double): Result<AirQuality> {
        return repository.getAirQuality(lat, lon)
    }
}
