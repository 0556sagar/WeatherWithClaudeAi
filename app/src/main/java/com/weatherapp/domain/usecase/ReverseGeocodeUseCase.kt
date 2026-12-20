package com.weatherapp.domain.usecase

import com.weatherapp.data.model.SavedLocation
import com.weatherapp.data.repository.WeatherRepository
import com.weatherapp.data.repository.Result
import javax.inject.Inject

class ReverseGeocodeUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(lat: Double, lon: Double): Result<SavedLocation?> {
        return repository.reverseGeocode(lat, lon)
    }
}