package com.weatherapp.domain.usecase

import com.weatherapp.data.model.SavedLocation
import com.weatherapp.data.repository.WeatherRepository
import javax.inject.Inject

class SetCurrentLocationUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(location: SavedLocation) = repository.setCurrentLocation(location)
}