package com.weatherapp.data.repository

import com.weatherapp.data.api.FreeWeatherApi
import com.weatherapp.data.api.WeatherApiService
import com.weatherapp.data.db.WeatherDao
import com.weatherapp.data.model.AirQuality
import com.weatherapp.data.model.CurrentWeather
import com.weatherapp.data.model.DailyForecast
import com.weatherapp.data.model.HourlyForecast
import com.weatherapp.data.model.OpenMeteoForecastResponse
import com.weatherapp.data.model.SavedLocation
import com.weatherapp.data.model.toAirQuality
import com.weatherapp.data.model.toCurrentWeather
import com.weatherapp.data.model.toDailyForecasts
import com.weatherapp.data.model.toHourlyForecasts
import com.weatherapp.data.model.toSavedLocation
import com.weatherapp.data.model.toSavedLocations
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepository @Inject constructor(
    private val apiService: WeatherApiService,
    private val weatherDao: WeatherDao
) {
    // current/hourly/daily तीनों एक ही Open-Meteo request से आते हैं; 15 सेकंड का छोटा cache
    // लगाया है ताकि एक ही refresh-cycle में बार-बार network call न हो।
    @Volatile private var cachedBundle: OpenMeteoForecastResponse? = null
    @Volatile private var cachedBundleKey: String = ""
    @Volatile private var cachedBundleAt: Long = 0L

    @Volatile private var cachedLocation: SavedLocation? = null
    @Volatile private var cachedLocationKey: String = ""
    @Volatile private var cachedLocationAt: Long = 0L

    private fun roundKey(lat: Double, lon: Double) = "%.3f,%.3f".format(lat, lon)

    private fun forecastParams(lat: Double, lon: Double) = mapOf(
        "latitude" to lat.toString(),
        "longitude" to lon.toString(),
        "current" to ("temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation," +
                "weather_code,cloud_cover,pressure_msl,surface_pressure,wind_speed_10m,wind_direction_10m," +
                "wind_gusts_10m,uv_index"),
        "hourly" to "temperature_2m,weather_code,precipitation_probability,wind_speed_10m,is_day,relative_humidity_2m",
        "daily" to "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,wind_speed_10m_max,uv_index_max,sunrise,sunset",
        "timezone" to "auto",
        "forecast_days" to "7"
    )

    private fun fetchBundle(lat: Double, lon: Double): OpenMeteoForecastResponse? {
        val key = roundKey(lat, lon)
        val now = System.currentTimeMillis()
        val cached = cachedBundle
        if (cached != null && cachedBundleKey == key && now - cachedBundleAt < 15_000L) return cached
        val response = apiService.getWeatherBundle(FreeWeatherApi.FORECAST_URL, forecastParams(lat, lon)).execute()
        if (!response.isSuccessful) return null
        val body = response.body() ?: return null
        cachedBundle = body; cachedBundleKey = key; cachedBundleAt = now
        return body
    }

    private fun fetchLocationName(lat: Double, lon: Double): SavedLocation? {
        val key = roundKey(lat, lon)
        val now = System.currentTimeMillis()
        val cached = cachedLocation
        if (cached != null && cachedLocationKey == key && now - cachedLocationAt < 60_000L) return cached
        val params = mapOf("latitude" to lat.toString(), "longitude" to lon.toString(), "localityLanguage" to "en")
        val response = apiService.reverseGeocode(FreeWeatherApi.REVERSE_GEOCODE_URL, params).execute()
        val location = if (response.isSuccessful) response.body()?.toSavedLocation(lat, lon) else null
        if (location != null) { cachedLocation = location; cachedLocationKey = key; cachedLocationAt = now }
        return location
    }

    suspend fun getCurrentWeather(lat: Double, lon: Double): Result<CurrentWeather> {
        return withContext(Dispatchers.IO) {
            try {
                val body = fetchBundle(lat, lon) ?: return@withContext Result.Failure(Exception("Open-Meteo से data nahi mila"))
                val location = fetchLocationName(lat, lon)
                Result.Success(body.toCurrentWeather(
                    cityName = location?.cityName ?: "Current Location",
                    country = location?.country ?: ""
                ))
            } catch (e: Exception) {
                Result.Failure(e)
            }
        }
    }

    suspend fun getHourlyForecast(lat: Double, lon: Double): Result<List<HourlyForecast>> {
        return withContext(Dispatchers.IO) {
            try {
                val body = fetchBundle(lat, lon) ?: return@withContext Result.Failure(Exception("Open-Meteo से data nahi mila"))
                Result.Success(body.toHourlyForecasts())
            } catch (e: Exception) {
                Result.Failure(e)
            }
        }
    }

    suspend fun getDailyForecast(lat: Double, lon: Double): Result<List<DailyForecast>> {
        return withContext(Dispatchers.IO) {
            try {
                val body = fetchBundle(lat, lon) ?: return@withContext Result.Failure(Exception("Open-Meteo से data nahi mila"))
                Result.Success(body.toDailyForecasts())
            } catch (e: Exception) {
                Result.Failure(e)
            }
        }
    }

    suspend fun getAirQuality(lat: Double, lon: Double): Result<AirQuality> {
        return withContext(Dispatchers.IO) {
            try {
                val params = mapOf(
                    "latitude" to lat.toString(),
                    "longitude" to lon.toString(),
                    "current" to "pm10,pm2_5,carbon_monoxide,nitrogen_dioxide,sulphur_dioxide,ozone,us_aqi"
                )
                val response = apiService.getAirQuality(FreeWeatherApi.AIR_QUALITY_URL, params).execute()
                if (response.isSuccessful) {
                    response.body()?.toAirQuality()?.let { Result.Success(it) }
                        ?: Result.Failure(Exception("Empty response"))
                } else {
                    Result.Failure(Exception("Air Quality API error: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.Failure(e)
            }
        }
    }

    suspend fun searchCities(query: String): Result<List<SavedLocation>> {
        return withContext(Dispatchers.IO) {
            try {
                val params = mapOf("name" to query, "count" to "8", "language" to "en", "format" to "json")
                val response = apiService.searchCities(FreeWeatherApi.GEOCODING_URL, params).execute()
                if (response.isSuccessful) {
                    Result.Success(response.body()?.toSavedLocations() ?: emptyList())
                } else {
                    Result.Failure(Exception("Geocoding API error: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.Failure(e)
            }
        }
    }

    suspend fun reverseGeocode(lat: Double, lon: Double): Result<SavedLocation?> {
        return withContext(Dispatchers.IO) {
            try {
                Result.Success(fetchLocationName(lat, lon))
            } catch (e: Exception) {
                Result.Failure(e)
            }
        }
    }

    // Local database operations
    fun getSavedLocations(): Flow<List<SavedLocation>> {
        return weatherDao.getAllLocations()
    }

    suspend fun saveLocation(location: SavedLocation) {
        weatherDao.insertLocation(location)
    }

    suspend fun deleteLocation(location: SavedLocation) {
        weatherDao.deleteLocation(location)
    }

    suspend fun setCurrentLocation(location: SavedLocation) {
        weatherDao.clearCurrentLocation()
        weatherDao.insertLocation(location.copy(isCurrentLocation = true))
    }
}

sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Failure(val exception: Exception) : Result<Nothing>()
}
