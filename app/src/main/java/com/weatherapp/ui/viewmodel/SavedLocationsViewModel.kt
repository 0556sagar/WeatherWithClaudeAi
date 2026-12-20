package com.weatherapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatherapp.data.model.SavedLocation
import com.weatherapp.data.repository.Result
import com.weatherapp.domain.usecase.DeleteLocationUseCase
import com.weatherapp.domain.usecase.GetSavedLocationsUseCase
import com.weatherapp.domain.usecase.SaveLocationUseCase
import com.weatherapp.domain.usecase.SearchCitiesUseCase
import com.weatherapp.domain.usecase.SetCurrentLocationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SavedLocationsViewModel @Inject constructor(
    private val getSavedLocations: GetSavedLocationsUseCase,
    private val saveLocation: SaveLocationUseCase,
    private val deleteLocation: DeleteLocationUseCase,
    private val setCurrentLocation: SetCurrentLocationUseCase,
    private val searchCitiesUseCase: SearchCitiesUseCase
) : ViewModel() {

    private val _savedLocations = MutableStateFlow<List<SavedLocation>>(emptyList())
    val savedLocations: StateFlow<List<SavedLocation>> = _savedLocations.asStateFlow()

    private val _searchResults = MutableStateFlow<List<SavedLocation>>(emptyList())
    val searchResults: StateFlow<List<SavedLocation>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _searchError = MutableStateFlow<String?>(null)
    val searchError: StateFlow<String?> = _searchError.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadSavedLocations()
    }

    private fun loadSavedLocations() {
        viewModelScope.launch {
            getSavedLocations().collect { locations ->
                _savedLocations.value = locations
            }
        }
    }

    fun searchCities(query: String) {
        searchJob?.cancel()
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }

        _isSearching.value = true
        _searchError.value = null
        searchJob = viewModelScope.launch {
            // Open-Meteo की geocoding API par bhot jaldi type karne se extra calls na jaayein,
            // isliye 400ms ka debounce.
            kotlinx.coroutines.delay(400)
            when (val result = searchCitiesUseCase(query)) {
                is Result.Success -> _searchResults.value = result.data
                is Result.Failure -> {
                    _searchResults.value = emptyList()
                    _searchError.value = result.exception.message
                }
            }
            _isSearching.value = false
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        _searchResults.value = emptyList()
        _isSearching.value = false
        _searchError.value = null
    }

    fun addLocation(location: SavedLocation) {
        viewModelScope.launch {
            saveLocation(location)
        }
    }

    fun removeLocation(location: SavedLocation) {
        viewModelScope.launch {
            deleteLocation(location)
        }
    }

    fun setAsCurrent(location: SavedLocation) {
        viewModelScope.launch {
            setCurrentLocation(location)
        }
    }
}
