package com.weatherapp.data.api

import com.weatherapp.data.model.BigDataCloudReverseResponse
import com.weatherapp.data.model.OpenMeteoAirQualityResponse
import com.weatherapp.data.model.OpenMeteoForecastResponse
import com.weatherapp.data.model.OpenMeteoGeocodingResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.QueryMap
import retrofit2.http.Url

/**
 * सभी endpoints FREE हैं, कोई API key नहीं चाहिए:
 *  - Open-Meteo forecast + air quality + geocoding (https://open-meteo.com) — non-commercial, unlimited
 *  - BigDataCloud reverse-geocode-client — reverse geocoding के लिए free, key-less endpoint
 * @Url इस्तेमाल किया है ताकि एक ही Retrofit instance तीनों अलग-अलग host को कॉल कर सके।
 */
interface WeatherApiService {
    @GET
    fun getWeatherBundle(@Url url: String, @QueryMap params: Map<String, String>): Call<OpenMeteoForecastResponse>

    @GET
    fun getAirQuality(@Url url: String, @QueryMap params: Map<String, String>): Call<OpenMeteoAirQualityResponse>

    @GET
    fun searchCities(@Url url: String, @QueryMap params: Map<String, String>): Call<OpenMeteoGeocodingResponse>

    @GET
    fun reverseGeocode(@Url url: String, @QueryMap params: Map<String, String>): Call<BigDataCloudReverseResponse>
}

object FreeWeatherApi {
    const val FORECAST_URL = "https://api.open-meteo.com/v1/forecast"
    const val AIR_QUALITY_URL = "https://air-quality-api.open-meteo.com/v1/air-quality"
    const val GEOCODING_URL = "https://geocoding-api.open-meteo.com/v1/search"
    const val REVERSE_GEOCODE_URL = "https://api.bigdatacloud.net/data/reverse-geocode-client"
}
