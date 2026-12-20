package com.weatherapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

// ===================== Open-Meteo raw response DTOs =====================
// नोट: Gson reflection से इन्हें parse करता है, field names JSON keys से हूबहू match होने चाहिए,
// इसलिए snake_case property names जानबूझकर रखे गए हैं (Kotlin convention तोड़ता है, पर यही भरोसेमंद तरीका है)।

data class OpenMeteoForecastResponse(
    val latitude: Double,
    val longitude: Double,
    val timezone: String? = null,
    val utc_offset_seconds: Int = 0,
    val current: OMCurrent? = null,
    val hourly: OMHourly? = null,
    val daily: OMDaily? = null
)

data class OMCurrent(
    val time: String,
    val temperature_2m: Double,
    val relative_humidity_2m: Int,
    val apparent_temperature: Double,
    val is_day: Int,
    val precipitation: Double,
    val weather_code: Int,
    val cloud_cover: Int,
    val pressure_msl: Double,
    val surface_pressure: Double,
    val wind_speed_10m: Double,
    val wind_direction_10m: Int,
    val wind_gusts_10m: Double? = null,
    val uv_index: Double? = null
)

data class OMHourly(
    val time: List<String> = emptyList(),
    val temperature_2m: List<Double> = emptyList(),
    val weather_code: List<Int> = emptyList(),
    val precipitation_probability: List<Int>? = null,
    val wind_speed_10m: List<Double> = emptyList(),
    val is_day: List<Int>? = null,
    val relative_humidity_2m: List<Int>? = null
)

data class OMDaily(
    val time: List<String> = emptyList(),
    val weather_code: List<Int> = emptyList(),
    val temperature_2m_max: List<Double> = emptyList(),
    val temperature_2m_min: List<Double> = emptyList(),
    val precipitation_probability_max: List<Int>? = null,
    val wind_speed_10m_max: List<Double> = emptyList(),
    val uv_index_max: List<Double>? = null,
    val sunrise: List<String> = emptyList(),
    val sunset: List<String> = emptyList()
)

data class OpenMeteoAirQualityResponse(val current: OMAirCurrent? = null)

data class OMAirCurrent(
    val time: String,
    val pm10: Double? = null,
    val pm2_5: Double? = null,
    val carbon_monoxide: Double? = null,
    val nitrogen_dioxide: Double? = null,
    val sulphur_dioxide: Double? = null,
    val ozone: Double? = null,
    val us_aqi: Int? = null
)

data class OpenMeteoGeocodingResponse(val results: List<OMGeoResult>? = null)

data class OMGeoResult(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String? = null,
    val admin1: String? = null
)

data class BigDataCloudReverseResponse(
    val city: String? = null,
    val locality: String? = null,
    val principalSubdivision: String? = null,
    val countryName: String? = null
)

// ===================== Domain models (UI इन्हीं को इस्तेमाल करता है) =====================

data class CurrentWeather(
    val temperature: Double,
    val feelsLike: Double,
    val tempMin: Double,
    val tempMax: Double,
    val humidity: Int,
    val pressure: Int,
    val windSpeed: Double,
    val windDeg: Int,
    val windGust: Double?,
    val condition: String,
    val description: String,
    val icon: String,
    val visibility: Int,
    val cloudiness: Int,
    val sunrise: Long,
    val sunset: Long,
    val cityName: String,
    val country: String,
    val timestamp: Long,
    val timezoneOffset: Int,
    val uvIndex: Double
)

data class HourlyForecast(
    val time: Long,
    val temperature: Double,
    val condition: String,
    val icon: String,
    val pop: Double,
    val windSpeed: Double
)

data class DailyForecast(
    val date: Long,
    val tempMin: Double,
    val tempMax: Double,
    val condition: String,
    val icon: String,
    val pop: Double,
    val humidity: Int,
    val windSpeed: Double
)

data class AirQuality(
    val aqi: Int, // अब US AQI scale (0-500) है, पुराने OWM 1-5 scale से अलग — getAQIDescription/getAQIColor भी इसी हिसाब से अपडेट हैं
    val pm25: Double,
    val pm10: Double,
    val o3: Double,
    val no2: Double,
    val so2: Double,
    val co: Double
)

@Entity(tableName = "saved_locations")
data class SavedLocation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cityName: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val isCurrentLocation: Boolean = false,
    val addedTimestamp: Long = System.currentTimeMillis()
)

// ===================== WMO weather_code -> (condition, description, icon key) =====================
// Open-Meteo "current"/"hourly"/"daily" weather_code हमेशा WMO code होता है (0,1,2,3,45,48,51...99)

private val WMO_DESCRIPTIONS = mapOf(
    0 to "Clear sky", 1 to "Mainly clear", 2 to "Partly cloudy", 3 to "Overcast",
    45 to "Fog", 48 to "Depositing rime fog",
    51 to "Light drizzle", 53 to "Moderate drizzle", 55 to "Dense drizzle",
    56 to "Light freezing drizzle", 57 to "Dense freezing drizzle",
    61 to "Slight rain", 63 to "Moderate rain", 65 to "Heavy rain",
    66 to "Light freezing rain", 67 to "Heavy freezing rain",
    71 to "Slight snow fall", 73 to "Moderate snow fall", 75 to "Heavy snow fall",
    77 to "Snow grains",
    80 to "Slight rain showers", 81 to "Moderate rain showers", 82 to "Violent rain showers",
    85 to "Slight snow showers", 86 to "Heavy snow showers",
    95 to "Thunderstorm", 96 to "Thunderstorm with slight hail", 99 to "Thunderstorm with heavy hail"
)

/** Returns (condition category for background colour, human description, drawable icon key) */
fun wmoToWeather(code: Int, isDay: Boolean): Triple<String, String, String> {
    val description = WMO_DESCRIPTIONS[code] ?: "Unknown"
    val condition: String
    val icon: String
    when (code) {
        0, 1 -> { condition = "Clear"; icon = if (isDay) "clear_day" else "clear_night" }
        2 -> { condition = "Clouds"; icon = if (isDay) "partly_cloudy_day" else "partly_cloudy_night" }
        3 -> { condition = "Clouds"; icon = "cloudy" }
        45, 48 -> { condition = "Mist"; icon = "mist" }
        51, 53, 55, 56, 57 -> { condition = "Drizzle"; icon = "rain" }
        61, 63, 65, 66, 67, 80, 81, 82 -> { condition = "Rain"; icon = "rain" }
        71, 73, 75, 77, 85, 86 -> { condition = "Snow"; icon = "snow" }
        95, 96, 99 -> { condition = "Thunderstorm"; icon = "thunderstorm" }
        else -> { condition = "Clear"; icon = if (isDay) "clear_day" else "clear_night" }
    }
    return Triple(condition, description, icon)
}

/** UV index की severity label (WHO standard bands) */
fun getUVDescription(uvIndex: Double): String = when {
    uvIndex < 3 -> "Low"
    uvIndex < 6 -> "Moderate"
    uvIndex < 8 -> "High"
    uvIndex < 11 -> "Very High"
    else -> "Extreme"
}

// Open-Meteo "timezone=auto" की वजह से सारी date/time strings पहले से location की अपनी local time
// में होती हैं (जैसे "2026-12-20T15:30")। हम इन्हें device के default timezone में parse करते हैं ताकि
// बाद में Calendar.getInstance() (default tz) से पढ़ते वक्त वही घड़ी वाला समय दिखे, कोई दोहरी shifting न हो।
private val isoDateTimeFormat = ThreadLocal.withInitial {
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
}
private val isoDateFormat = ThreadLocal.withInitial {
    SimpleDateFormat("yyyy-MM-dd", Locale.US)
}

fun parseOpenMeteoDateTime(iso: String?): Long {
    if (iso.isNullOrBlank()) return System.currentTimeMillis()
    return try { isoDateTimeFormat.get()!!.parse(iso)?.time ?: System.currentTimeMillis() }
    catch (e: Exception) { System.currentTimeMillis() }
}

fun parseOpenMeteoDate(iso: String?): Long {
    if (iso.isNullOrBlank()) return System.currentTimeMillis()
    return try { isoDateFormat.get()!!.parse(iso)?.time ?: System.currentTimeMillis() }
    catch (e: Exception) { System.currentTimeMillis() }
}

// ===================== Mapping: Open-Meteo DTO -> Domain models =====================

fun OpenMeteoForecastResponse.toCurrentWeather(cityName: String, country: String): CurrentWeather {
    val cur = current ?: throw IllegalStateException("Open-Meteo response me 'current' data missing hai")
    val isDay = cur.is_day == 1
    val (condition, description, iconKey) = wmoToWeather(cur.weather_code, isDay)
    return CurrentWeather(
        temperature = cur.temperature_2m,
        feelsLike = cur.apparent_temperature,
        tempMin = daily?.temperature_2m_min?.firstOrNull() ?: cur.temperature_2m,
        tempMax = daily?.temperature_2m_max?.firstOrNull() ?: cur.temperature_2m,
        humidity = cur.relative_humidity_2m,
        pressure = cur.pressure_msl.toInt(),
        windSpeed = cur.wind_speed_10m,
        windDeg = cur.wind_direction_10m,
        windGust = cur.wind_gusts_10m,
        condition = condition,
        description = description,
        icon = iconKey,
        visibility = 10000, // Open-Meteo free tier visibility नहीं देता; 10km (clear day default) मान लिया
        cloudiness = cur.cloud_cover,
        sunrise = parseOpenMeteoDateTime(daily?.sunrise?.firstOrNull()),
        sunset = parseOpenMeteoDateTime(daily?.sunset?.firstOrNull()),
        cityName = cityName,
        country = country,
        timestamp = parseOpenMeteoDateTime(cur.time) / 1000,
        timezoneOffset = 0, // समय पहले से local है, दोबारा offset जोड़ने की ज़रूरत नहीं
        uvIndex = cur.uv_index ?: daily?.uv_index_max?.firstOrNull() ?: 0.0
    )
}

fun OpenMeteoForecastResponse.toHourlyForecasts(): List<HourlyForecast> {
    val h = hourly ?: return emptyList()
    val nowMs = System.currentTimeMillis()
    val startIndex = h.time.indexOfFirst { parseOpenMeteoDateTime(it) >= nowMs }.let { if (it < 0) 0 else it }
    return (startIndex until h.time.size).take(24).map { i ->
        val code = h.weather_code.getOrElse(i) { 0 }
        val isDay = (h.is_day?.getOrNull(i) ?: 1) == 1
        val (condition, _, iconKey) = wmoToWeather(code, isDay)
        HourlyForecast(
            time = parseOpenMeteoDateTime(h.time[i]),
            temperature = h.temperature_2m.getOrElse(i) { 0.0 },
            condition = condition,
            icon = iconKey,
            pop = (h.precipitation_probability?.getOrNull(i) ?: 0) / 100.0,
            windSpeed = h.wind_speed_10m.getOrElse(i) { 0.0 }
        )
    }
}

fun OpenMeteoForecastResponse.toDailyForecasts(): List<DailyForecast> {
    val d = daily ?: return emptyList()
    val h = hourly
    return d.time.indices.take(7).map { i ->
        val code = d.weather_code.getOrElse(i) { 0 }
        val (condition, _, iconKey) = wmoToWeather(code, true)
        val dayPrefix = d.time[i] // "yyyy-MM-dd"
        val humidityForDay = h?.time?.withIndex()
            ?.filter { (_, t) -> t.startsWith(dayPrefix) }
            ?.mapNotNull { (idx, _) -> h.relative_humidity_2m?.getOrNull(idx) }
            ?.takeIf { it.isNotEmpty() }
            ?.let { list -> list.map { it.toDouble() }.average().toInt() } ?: 0
        DailyForecast(
            date = parseOpenMeteoDate(dayPrefix),
            tempMin = d.temperature_2m_min.getOrElse(i) { 0.0 },
            tempMax = d.temperature_2m_max.getOrElse(i) { 0.0 },
            condition = condition,
            icon = iconKey,
            pop = (d.precipitation_probability_max?.getOrNull(i) ?: 0) / 100.0,
            humidity = humidityForDay,
            windSpeed = d.wind_speed_10m_max.getOrElse(i) { 0.0 }
        )
    }
}

fun OpenMeteoAirQualityResponse.toAirQuality(): AirQuality {
    val c = current
    return AirQuality(
        aqi = c?.us_aqi ?: 0,
        pm25 = c?.pm2_5 ?: 0.0,
        pm10 = c?.pm10 ?: 0.0,
        o3 = c?.ozone ?: 0.0,
        no2 = c?.nitrogen_dioxide ?: 0.0,
        so2 = c?.sulphur_dioxide ?: 0.0,
        co = c?.carbon_monoxide ?: 0.0
    )
}

fun OpenMeteoGeocodingResponse.toSavedLocations(): List<SavedLocation> =
    (results ?: emptyList()).map {
        SavedLocation(
            cityName = it.name,
            country = it.admin1?.let { admin1 -> "$admin1, ${it.country ?: ""}" } ?: (it.country ?: ""),
            latitude = it.latitude,
            longitude = it.longitude
        )
    }

fun BigDataCloudReverseResponse.toSavedLocation(lat: Double, lon: Double): SavedLocation {
    val name = city?.takeIf { it.isNotBlank() }
        ?: locality?.takeIf { it.isNotBlank() }
        ?: principalSubdivision?.takeIf { it.isNotBlank() }
        ?: "Current Location"
    return SavedLocation(
        cityName = name,
        country = countryName ?: "",
        latitude = lat,
        longitude = lon
    )
}
