package com.weatherapp.domain.usecase

import com.weatherapp.data.model.SavedLocation
import com.weatherapp.data.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSavedLocationsUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    operator fun invoke(): Flow<List<SavedLocation>> {
        return repository.getSavedLocations()
    }
}