package com.weatherapp.ui.util

import com.weatherapp.R
import kotlin.math.roundToInt

fun Double.formatTemperature(): String {
    return "${this.roundToInt()}°"
}

fun Long.formatTime(): String {
    val format = java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault())
    return format.format(this)
}

fun Long.formatDate(): String {
    val calendar = java.util.Calendar.getInstance()
    calendar.timeInMillis = this

    val today = java.util.Calendar.getInstance()
    val tomorrow = java.util.Calendar.getInstance()
    tomorrow.add(java.util.Calendar.DAY_OF_MONTH, 1)

    return if (calendar.get(java.util.Calendar.DAY_OF_YEAR) == today.get(java.util.Calendar.DAY_OF_YEAR) &&
        calendar.get(java.util.Calendar.YEAR) == today.get(java.util.Calendar.YEAR)) {
        "Today"
    } else if (calendar.get(java.util.Calendar.DAY_OF_YEAR) == tomorrow.get(java.util.Calendar.DAY_OF_YEAR) &&
        calendar.get(java.util.Calendar.YEAR) == tomorrow.get(java.util.Calendar.YEAR)) {
        "Tomorrow"
    } else {
        val format = java.text.SimpleDateFormat("EEE, MMM d", java.util.Locale.getDefault())
        format.format(this)
    }
}

/**
 * iconKey अब wmoToWeather() से आता है (जैसे "clear_day","partly_cloudy_night","rain" वगैरह)।
 * isLarge parameter सिर्फ पुराने call-sites के साथ compatibility के लिए रखा है — इस प्रोजेक्ट में
 * कोई अलग "_large" drawable resources हैं ही नहीं, इसलिए हर size पर वही icon दिखेगा।
 */
fun getWeatherIcon(iconKey: String, isLarge: Boolean = false): Int {
    return when (iconKey) {
        "clear_day" -> R.drawable.ic_clear_day
        "clear_night" -> R.drawable.ic_clear_night
        "partly_cloudy_day" -> R.drawable.ic_partly_cloudy_day
        "partly_cloudy_night" -> R.drawable.ic_partly_cloudy_night
        "cloudy", "cloud" -> R.drawable.ic_cloudy
        "rain" -> R.drawable.ic_rain
        "thunderstorm" -> R.drawable.ic_thunderstorm
        "snow" -> R.drawable.ic_snow
        "mist", "fog", "haze" -> R.drawable.ic_mist
        else -> R.drawable.ic_clear_day
    }
}

fun getWeatherBackground(condition: String, timestamp: Long, timezoneOffset: Int): androidx.compose.ui.graphics.Color {
    val calendar = java.util.Calendar.getInstance()
    calendar.timeInMillis = timestamp * 1000
    calendar.add(java.util.Calendar.SECOND, timezoneOffset)
    val hour = calendar.get(java.util.Calendar.HOUR_OF_DAY)
    val isNight = hour < 6 || hour > 19

    return when (condition.lowercase()) {
        "clear" -> if (isNight)
            androidx.compose.ui.graphics.Color(0xFF0A0E2A)
        else
            androidx.compose.ui.graphics.Color(0xFF0A2A4A)
        "clouds" -> if (isNight)
            androidx.compose.ui.graphics.Color(0xFF1A1A2E)
        else
            androidx.compose.ui.graphics.Color(0xFF1E3A5F)
        "rain", "drizzle" -> if (isNight)
            androidx.compose.ui.graphics.Color(0xFF0A1A2E)
        else
            androidx.compose.ui.graphics.Color(0xFF1A2E4A)
        "thunderstorm" -> if (isNight)
            androidx.compose.ui.graphics.Color(0xFF1A0A2E)
        else
            androidx.compose.ui.graphics.Color(0xFF2E1A4A)
        "snow" -> if (isNight)
            androidx.compose.ui.graphics.Color(0xFF1A1A2E)
        else
            androidx.compose.ui.graphics.Color(0xFFE8F0FE)
        "mist", "fog", "haze" -> if (isNight)
            androidx.compose.ui.graphics.Color(0xFF1A1A2E)
        else
            androidx.compose.ui.graphics.Color(0xFFE0E0E0)
        else -> if (isNight)
            androidx.compose.ui.graphics.Color(0xFF0A0E17)
        else
            androidx.compose.ui.graphics.Color(0xFF0A1E3A)
    }
}

/**
 * Open-Meteo Air Quality API "us_aqi" (US EPA scale, 0-500) देता है — यह पुराने OWM scale
 * (1-5) से अलग है, इसलिए labels/colors EPA की official breakpoints के हिसाब से हैं।
 */
fun getAQIDescription(aqi: Int): String = when {
    aqi <= 50 -> "Good"
    aqi <= 100 -> "Moderate"
    aqi <= 150 -> "Unhealthy for Sensitive Groups"
    aqi <= 200 -> "Unhealthy"
    aqi <= 300 -> "Very Unhealthy"
    else -> "Hazardous"
}

fun getAQIColor(aqi: Int): androidx.compose.ui.graphics.Color = when {
    aqi <= 50 -> androidx.compose.ui.graphics.Color(0xFF00E676)   // Green
    aqi <= 100 -> androidx.compose.ui.graphics.Color(0xFFFFD600)  // Yellow
    aqi <= 150 -> androidx.compose.ui.graphics.Color(0xFFFF6D00)  // Orange
    aqi <= 200 -> androidx.compose.ui.graphics.Color(0xFFDD2C00)  // Red
    aqi <= 300 -> androidx.compose.ui.graphics.Color(0xFF8E24AA)  // Purple
    else -> androidx.compose.ui.graphics.Color(0xFF6D1B1B)        // Maroon
}
