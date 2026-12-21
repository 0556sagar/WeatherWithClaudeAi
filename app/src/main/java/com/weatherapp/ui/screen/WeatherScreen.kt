package com.weatherapp.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.weatherapp.R
import com.weatherapp.ui.components.LiquidGlassButton
import com.weatherapp.ui.components.LiquidGlassCard
import com.weatherapp.ui.components.LiquidGlassProgressIndicator
import com.weatherapp.ui.util.fetchDeviceLocation
import com.weatherapp.ui.util.formatDate
import com.weatherapp.ui.util.formatTemperature
import com.weatherapp.ui.util.formatTime
import com.weatherapp.ui.util.getAQIColor
import com.weatherapp.ui.util.getAQIDescription
import com.weatherapp.ui.util.getWeatherBackground
import com.weatherapp.ui.util.getWeatherIcon
import com.weatherapp.ui.viewmodel.SavedLocationsViewModel
import com.weatherapp.ui.viewmodel.WeatherViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel = hiltViewModel(),
    savedLocationsViewModel: SavedLocationsViewModel = hiltViewModel()
) {
    val currentWeather by viewModel.currentWeather.collectAsStateWithLifecycle()
    val hourlyForecast by viewModel.hourlyForecast.collectAsStateWithLifecycle()
    val dailyForecast by viewModel.dailyForecast.collectAsStateWithLifecycle()
    val airQuality by viewModel.airQuality.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val currentLocation by viewModel.currentLocation.collectAsStateWithLifecycle()
    val savedLocations by savedLocationsViewModel.savedLocations.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showSearchDialog by remember { mutableStateOf(false) }
    var locationUnavailable by remember { mutableStateOf(false) }
    var hasPersistedCurrentLocation by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            coroutineScope.launch {
                val loc = fetchDeviceLocation(context)
                if (loc != null) viewModel.loadWeather(loc.first, loc.second) else locationUnavailable = true
            }
        } else {
            locationUnavailable = true
        }
    }

    // App खुलते ही: पहले Room में saved "current location" देखें (तुरंत दिखता है), वरना device
    // location माँगें। पहले यह कहीं भी नहीं होता था, इसलिए app हमेशा खाली/loading ही रहता था।
    LaunchedEffect(savedLocations) {
        if (currentWeather == null && !isLoading) {
            val existing = savedLocations.firstOrNull { it.isCurrentLocation }
            if (existing != null) {
                hasPersistedCurrentLocation = true
                viewModel.setLocation(existing)
            } else {
                val hasPermission = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                if (hasPermission) {
                    val loc = fetchDeviceLocation(context)
                    if (loc != null) viewModel.loadWeather(loc.first, loc.second) else locationUnavailable = true
                } else {
                    locationPermissionLauncher.launch(
                        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                    )
                }
            }
        }
    }

    // पहली बार device location से weather मिलने पर उसे "current location" के तौर पर save कर दें,
    // ताकि अगली बार app turant खुले (permission dobara नहीं माँगनी पड़ेगी)।
    LaunchedEffect(currentLocation) {
        val loc = currentLocation
        if (loc != null && !hasPersistedCurrentLocation) {
            hasPersistedCurrentLocation = true
            savedLocationsViewModel.addLocation(loc)
            savedLocationsViewModel.setAsCurrent(loc)
        }
    }

    val backgroundColor by animateColorAsState(
        targetValue = currentWeather?.let { getWeatherBackground(it.condition, it.timestamp, it.timezoneOffset) }
            ?: Color(0xFF0A0E17),
        animationSpec = tween(1000),
        label = "bgColor"
    )

    val parallaxOffset = remember { mutableStateOf(0f) }

    Box(modifier = Modifier.fillMaxSize().background(backgroundColor)) {
        // Animated background particles
        WeatherBackgroundParticles(condition = currentWeather?.condition ?: "Clear")

        if (isLoading && currentWeather == null) {
            LoadingWeatherScreen()
        } else if (error != null) {
            // "error" ek "by ... collectAsStateWithLifecycle()" delegated property hai — Kotlin
            // aise property ko custom-getter maanta hai, isliye "error != null" check karne ke
            // baad bhi seedha smart-cast nahi hota. Ek local val me copy karke smart-cast milta hai.
            val currentError = error
            if (currentError != null) {
                ErrorScreen(error = currentError, onRetry = { viewModel.refreshWeather() })
            }
        } else if (locationUnavailable && currentWeather == null) {
            ErrorScreen(
                error = "Location permission na milne ya GPS off hone ki wajah se weather load nahi ho paya. " +
                    "Upar-right me location icon se koi city search karke chuno, ya Settings se location ON karo.",
                onRetry = { locationUnavailable = false; showSearchDialog = true }
            )
        } else {
            currentWeather?.let { weather ->
                WeatherContent(
                    weather = weather,
                    hourlyForecast = hourlyForecast,
                    dailyForecast = dailyForecast,
                    airQuality = airQuality,
                    currentLocation = currentLocation,
                    parallaxOffset = parallaxOffset
                )
            }
        }

        // Location button
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.TopEnd
        ) {
            LiquidGlassButton(
                modifier = Modifier.size(48.dp),
                onClick = { showSearchDialog = true }
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_location),
                        contentDescription = "Change location",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        if (showSearchDialog) {
            LocationSearchDialog(
                savedLocationsViewModel = savedLocationsViewModel,
                onLocationSelected = { location ->
                    locationUnavailable = false
                    hasPersistedCurrentLocation = true
                    savedLocationsViewModel.addLocation(location)
                    savedLocationsViewModel.setAsCurrent(location)
                    viewModel.setLocation(location)
                    showSearchDialog = false
                },
                onDismiss = { showSearchDialog = false }
            )
        }
    }
}

@Composable
fun LocationSearchDialog(
    savedLocationsViewModel: SavedLocationsViewModel,
    onLocationSelected: (com.weatherapp.data.model.SavedLocation) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val results by savedLocationsViewModel.searchResults.collectAsStateWithLifecycle()
    val isSearching by savedLocationsViewModel.isSearching.collectAsStateWithLifecycle()
    val searchError by savedLocationsViewModel.searchError.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        onDispose { savedLocationsViewModel.clearSearch() }
    }

    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Search city",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                BasicTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        savedLocationsViewModel.searchCities(it)
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 16.sp
                    ),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Search
                    ),
                    cursorBrush = SolidColor(Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                        .padding(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                when {
                    isSearching -> {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }
                    searchError != null -> {
                        Text(
                            text = "Search nahi ho paya: internet check karein.",
                            color = Color(0xFFFF6B6B),
                            fontSize = 13.sp
                        )
                    }
                    query.isNotBlank() && results.isEmpty() -> {
                        Text(text = "Koi city nahi mili.", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                    }
                    else -> {
                        LazyColumn(modifier = Modifier.height(260.dp)) {
                            items(results) { place ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onLocationSelected(place) }
                                        .padding(vertical = 10.dp)
                                ) {
                                    Column {
                                        Text(text = place.cityName, color = Color.White, fontSize = 15.sp)
                                        Text(
                                            text = place.country,
                                            color = Color.White.copy(alpha = 0.6f),
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherContent(
    weather: com.weatherapp.data.model.CurrentWeather,
    hourlyForecast: List<com.weatherapp.data.model.HourlyForecast>,
    dailyForecast: List<com.weatherapp.data.model.DailyForecast>,
    airQuality: com.weatherapp.data.model.AirQuality?,
    currentLocation: com.weatherapp.data.model.SavedLocation?,
    parallaxOffset: MutableState<Float>
) {
    val scrollState = rememberScrollState()
    val animatedScroll = remember { mutableStateOf(0f) }

    LaunchedEffect(scrollState.value) {
        animatedScroll.value = scrollState.value.toFloat()
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 100.dp)
        ) {
            // Current Weather Card
            CurrentWeatherCard(
                weather = weather,
                parallaxOffset = parallaxOffset,
                animatedScroll = animatedScroll
            )

            // Hourly Forecast
            if (hourlyForecast.isNotEmpty()) {
                HourlyForecastSection(hourlyForecast = hourlyForecast)
            }

            // Daily Forecast
            if (dailyForecast.isNotEmpty()) {
                DailyForecastSection(dailyForecast = dailyForecast)
            }

            // Air Quality
            airQuality?.let { aqi ->
                AirQualitySection(airQuality = aqi)
            }

            // Weather Details
            WeatherDetailsGrid(weather = weather)
        }
    }
}

@Composable
fun CurrentWeatherCard(
    weather: com.weatherapp.data.model.CurrentWeather,
    parallaxOffset: MutableState<Float>,
    animatedScroll: MutableState<Float>
) {
    val iconAnimation = remember { mutableStateOf(0f) }
    val textAnimation = remember { mutableStateOf(0f) }
    val density = LocalDensity.current

    LaunchedEffect(Unit) {
        while (true) {
            iconAnimation.value = (iconAnimation.value + 0.02f) % 360f
            textAnimation.value = (textAnimation.value + 0.01f) % 360f
            delay(16)
        }
    }

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp)
            .height(320.dp),
        elevation = with(density) { 16.dp.toPx() },
        cornerRadius = with(density) { 32.dp.toPx() }
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Location
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_location_filled),
                        contentDescription = "",
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${weather.cityName}, ${weather.country}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.W500,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Weather Icon with animation
                Box(
                    modifier = Modifier.size(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Glow effect
                    Canvas(modifier = Modifier.size(160.dp)) {
                        val centerX = size.width / 2f
                        val centerY = size.height / 2f
                        val radius = 70f + 10f * sin(iconAnimation.value * 0.05f)

                        drawCircle(
                            color = getWeatherIconColor(weather.condition).copy(alpha = 0.15f),
                            center = Offset(centerX, centerY),
                            radius = radius
                        )
                    }

                    // Main icon
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .graphicsLayer {
                                rotationZ = 5f * sin(iconAnimation.value * 0.03f)
                                scaleX = 1f + 0.05f * sin(iconAnimation.value * 0.04f)
                                scaleY = 1f + 0.05f * sin(iconAnimation.value * 0.04f)
                            }
                    ) {
                        Image(
                            painter = painterResource(
                                id = getWeatherIcon(weather.icon, true)
                            ),
                            contentDescription = weather.description,
                            contentScale = ContentScale.Fit
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Temperature
                Text(
                    text = weather.temperature.formatTemperature(),
                    fontSize = 80.sp,
                    fontWeight = FontWeight.W900,
                    color = Color.White,
                    letterSpacing = (-4).sp
                )

                // Description
                Text(
                    text = weather.description.replaceFirstChar {
                        if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
                    },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.W400,
                    color = Color.White.copy(alpha = 0.85f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Feels like & H/L
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Feels like ${weather.feelsLike.formatTemperature()}",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.width(24.dp))
                    Text(
                        text = "H:${weather.tempMax.formatTemperature()} L:${weather.tempMin.formatTemperature()}",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@Composable
fun HourlyForecastSection(hourlyForecast: List<com.weatherapp.data.model.HourlyForecast>) {
    val density = LocalDensity.current

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = with(density) { 12.dp.toPx() },
        cornerRadius = with(density) { 24.dp.toPx() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Hourly Forecast",
                fontSize = 18.sp,
                fontWeight = FontWeight.W700,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Pehle ye ek plain (non-scrolling) Row tha, 12 items fillMaxWidth() me force kiye
            // jaate the — screen se bahar wale items na dikhte the na scroll hote the.
            androidx.compose.foundation.lazy.LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(hourlyForecast.take(12)) { index, hour ->
                    val isFirst = index == 0
                    val timeText = if (isFirst) "Now" else (hour.time.toLong() * 1000L).formatTime()

                    HourlyForecastItem(
                        time = timeText,
                        temperature = hour.temperature.formatTemperature(),
                        icon = hour.icon,
                        condition = hour.condition,
                        pop = hour.pop,
                        isFirst = isFirst
                    )
                }
            }
        }
    }
}

@Composable
fun HourlyForecastItem(
    time: String,
    temperature: String,
    icon: String,
    condition: String,
    pop: Double,
    isFirst: Boolean
) {
    Column(
        modifier = Modifier
            .width(56.dp)
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = time,
            fontSize = 12.sp,
            fontWeight = if (isFirst) FontWeight.W700 else FontWeight.W500,
            color = if (isFirst) Color.White else Color.White.copy(alpha = 0.7f)
        )

        Box(
            modifier = Modifier.size(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(
                    id = getWeatherIcon(icon, false)
                ),
                contentDescription = condition,
                contentScale = ContentScale.Fit
            )
        }

        if (pop > 0.3) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_rain),
                    contentDescription = "",
                    tint = Color(0xFF00D4FF),
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "${(pop * 100).toInt()}%",
                    fontSize = 10.sp,
                    color = Color(0xFF00D4FF)
                )
            }
        }

        Text(
            text = temperature,
            fontSize = 14.sp,
            fontWeight = FontWeight.W700,
            color = Color.White
        )
    }
}

@Composable
fun DailyForecastSection(dailyForecast: List<com.weatherapp.data.model.DailyForecast>) {
    val density = LocalDensity.current

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = with(density) { 12.dp.toPx() },
        cornerRadius = with(density) { 24.dp.toPx() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "7-Day Forecast",
                fontSize = 18.sp,
                fontWeight = FontWeight.W700,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                dailyForecast.forEach { day ->
                    DailyForecastItem(day = day)
                }
            }
        }
    }
}

@Composable
fun DailyForecastItem(day: com.weatherapp.data.model.DailyForecast) {
    val dateText = day.date.formatDate()
    val isToday = dateText == "Today"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Day & Icon
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = dateText,
                fontSize = 16.sp,
                fontWeight = if (isToday) FontWeight.W700 else FontWeight.W500,
                color = if (isToday) Color.White else Color.White.copy(alpha = 0.8f),
                modifier = Modifier.width(80.dp)
            )

            Image(
                painter = painterResource(
                    id = getWeatherIcon(day.icon, false)
                ),
                contentDescription = day.condition,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(36.dp)
            )
        }

        // Condition
        Text(
            text = day.condition,
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.width(100.dp)
        )

        // Rain chance
        if (day.pop > 0.2) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_rain),
                    contentDescription = "",
                    tint = Color(0xFF00D4FF),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${(day.pop * 100).toInt()}%",
                    fontSize = 13.sp,
                    color = Color(0xFF00D4FF)
                )
            }
        }

        // Temperatures
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = day.tempMax.formatTemperature(),
                fontSize = 16.sp,
                fontWeight = FontWeight.W700,
                color = Color.White
            )
            Text(
                text = day.tempMin.formatTemperature(),
                fontSize = 16.sp,
                fontWeight = FontWeight.W400,
                color = Color.White.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
fun AirQualitySection(airQuality: com.weatherapp.data.model.AirQuality) {
    val aqiColor = getAQIColor(airQuality.aqi)
    val aqiDescription = getAQIDescription(airQuality.aqi)
    val density = LocalDensity.current

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = with(density) { 12.dp.toPx() },
        cornerRadius = with(density) { 24.dp.toPx() },
        borderColor = aqiColor.copy(alpha = 0.3f)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Air Quality",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.W700,
                    color = Color.White
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(aqiColor.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${airQuality.aqi}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.W900,
                        color = aqiColor
                    )
                }
            }

            Text(
                text = aqiDescription,
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Pollutants grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PollutantItem(
                    label = "PM2.5",
                    value = "${String.format(Locale.getDefault(), "%.1f", airQuality.pm25)} μg/m³",
                    color = aqiColor,
                    modifier = Modifier.weight(1f)
                )
                PollutantItem(
                    label = "PM10",
                    value = "${String.format(Locale.getDefault(), "%.1f", airQuality.pm10)} μg/m³",
                    color = aqiColor,
                    modifier = Modifier.weight(1f)
                )
                PollutantItem(
                    label = "O₃",
                    value = "${String.format(Locale.getDefault(), "%.1f", airQuality.o3)} μg/m³",
                    color = aqiColor,
                    modifier = Modifier.weight(1f)
                )
                PollutantItem(
                    label = "NO₂",
                    value = "${String.format(Locale.getDefault(), "%.1f", airQuality.no2)} μg/m³",
                    color = aqiColor,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun PollutantItem(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(12.dp)
            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.W600,
            color = Color.White.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.W700,
            color = Color.White
        )
    }
}

@Composable
fun WeatherDetailsGrid(weather: com.weatherapp.data.model.CurrentWeather) {
    val density = LocalDensity.current

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = with(density) { 12.dp.toPx() },
        cornerRadius = with(density) { 24.dp.toPx() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Details",
                fontSize = 18.sp,
                fontWeight = FontWeight.W700,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DetailItem(
                    icon = R.drawable.ic_humidity,
                    label = "Humidity",
                    value = "${weather.humidity}%",
                    color = Color(0xFF00D4FF),
                    modifier = Modifier.weight(1f)
                )
                DetailItem(
                    icon = R.drawable.ic_wind,
                    label = "Wind",
                    value = "${String.format(Locale.getDefault(), "%.1f", weather.windSpeed)} m/s",
                    color = Color(0xFF00FFB3),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DetailItem(
                    icon = R.drawable.ic_pressure,
                    label = "Pressure",
                    value = "${weather.pressure} hPa",
                    color = Color(0xFFFFD600),
                    modifier = Modifier.weight(1f)
                )
                DetailItem(
                    icon = R.drawable.ic_visibility,
                    label = "Visibility",
                    value = "${String.format(Locale.getDefault(), "%.1f", weather.visibility / 1000.0)} km",
                    color = Color(0xFFFF6B6B),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DetailItem(
                    icon = R.drawable.ic_sunrise,
                    label = "Sunrise",
                    value = (weather.sunrise.toLong() * 1000L).formatTime(),
                    color = Color(0xFFFF9F43),
                    modifier = Modifier.weight(1f)
                )
                DetailItem(
                    icon = R.drawable.ic_sunset,
                    label = "Sunset",
                    value = (weather.sunset.toLong() * 1000L).formatTime(),
                    color = Color(0xFFEE5A24),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DetailItem(
                    icon = R.drawable.ic_cloud,
                    label = "Cloudiness",
                    value = "${weather.cloudiness}%",
                    color = Color(0xFF74B9FF),
                    modifier = Modifier.weight(1f)
                )
                DetailItem(
                    icon = R.drawable.ic_uv,
                    label = "UV Index",
                    value = "${weather.uvIndex.roundToInt()} (${com.weatherapp.data.model.getUVDescription(weather.uvIndex)})",
                    color = Color(0xFFFDCB6E),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun DetailItem(
    icon: Int,
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(12.dp)
            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(color.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = "",
                tint = color,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.W500,
            color = Color.White.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.W700,
            color = Color.White
        )
    }
}

@Composable
fun LoadingWeatherScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            LiquidGlassProgressIndicator(
                modifier = Modifier.size(80.dp),
                progress = 0.5f
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Loading weather...",
                fontSize = 18.sp,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun ErrorScreen(error: String, onRetry: () -> Unit) {
    val density = LocalDensity.current

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassCard(
            modifier = Modifier
                .padding(32.dp)
                .fillMaxWidth(),
            elevation = with(density) { 16.dp.toPx() },
            cornerRadius = with(density) { 24.dp.toPx() }
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_error),
                    contentDescription = "",
                    tint = Color(0xFFFF6B6B),
                    modifier = Modifier.size(64.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Unable to load weather",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.W700,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = error,
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                LiquidGlassButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onRetry
                ) {
                    Text(
                        text = "Try Again",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.W600,
                        color = Color.White
                    )
                }
            }
        }
    }
}

private data class ParticleSeed(
    val xFraction: Float,
    val startYFraction: Float,
    val speed: Float,
    val size: Float,
    val swayPhase: Float,
    val alpha: Float
)

/**
 * Pehle ye function khali tha (sirf ek comment "particles would be rendered here", koi draw call
 * nahi) — ab condition ke hisaab se asli animated particles (baarish/barf/fog) banata hai.
 */
@Composable
fun WeatherBackgroundParticles(condition: String) {
    val particleCount = when (condition.lowercase()) {
        "rain", "drizzle" -> 60
        "snow" -> 45
        "thunderstorm" -> 40
        "clouds" -> 10
        "mist", "fog", "haze" -> 6
        else -> 14
    }

    val seeds = remember(condition, particleCount) {
        val rnd = kotlin.random.Random(condition.hashCode())
        List(particleCount) {
            ParticleSeed(
                xFraction = rnd.nextFloat(),
                startYFraction = rnd.nextFloat(),
                speed = 0.6f + rnd.nextFloat() * 0.8f,
                size = 1f + rnd.nextFloat() * 2.5f,
                swayPhase = rnd.nextFloat() * 6.28f,
                alpha = 0.25f + rnd.nextFloat() * 0.45f
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "particles")
    val cycle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing)
        ),
        label = "particle_cycle"
    )
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 20000, easing = LinearEasing)
        ),
        label = "fog_drift"
    )

    val lower = condition.lowercase()
    if (lower == "clouds" || lower == "mist" || lower == "fog" || lower == "haze") {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            seeds.forEach { p ->
                val x = ((p.xFraction + drift * p.speed * 0.3f) % 1.2f - 0.1f) * w
                val y = p.startYFraction * h * 0.6f
                drawOval(
                    color = Color.White.copy(alpha = p.alpha * 0.3f),
                    topLeft = Offset(x, y),
                    size = androidx.compose.ui.geometry.Size(140f + p.size * 40f, 36f + p.size * 10f)
                )
            }
        }
    } else {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when (lower) {
                "rain", "drizzle", "thunderstorm" -> seeds.forEach { p ->
                    val progress = (p.startYFraction + cycle * p.speed) % 1f
                    val x = p.xFraction * w
                    val y = progress * (h + 60f) - 30f
                    val length = 14f + p.size * 6f
                    drawLine(
                        color = Color(0xFF9ED8FF).copy(alpha = p.alpha),
                        start = Offset(x, y),
                        end = Offset(x - 2f, y + length),
                        strokeWidth = p.size
                    )
                }
                "snow" -> seeds.forEach { p ->
                    val progress = (p.startYFraction + cycle * p.speed * 0.35f) % 1f
                    val sway = sin(cycle * 6.28f * 2 + p.swayPhase) * 18f
                    val x = p.xFraction * w + sway
                    val y = progress * (h + 20f) - 10f
                    drawCircle(
                        color = Color.White.copy(alpha = p.alpha),
                        radius = p.size * 2.2f,
                        center = Offset(x, y)
                    )
                }
                else -> seeds.forEach { p ->
                    val sway = sin(cycle * 6.28f + p.swayPhase) * 10f
                    val x = p.xFraction * w + sway
                    val y = p.startYFraction * h
                    drawCircle(
                        color = Color.White.copy(alpha = p.alpha * 0.5f),
                        radius = p.size,
                        center = Offset(x, y)
                    )
                }
            }

            if (lower == "thunderstorm") {
                val flashT = cycle % 1f
                if (flashT < 0.04f) {
                    drawRect(color = Color.White.copy(alpha = (0.04f - flashT) * 6f))
                }
            }
        }
    }
}

fun getWeatherIconColor(condition: String): Color {
    return when (condition.lowercase()) {
        "clear" -> Color(0xFFFFD600)
        "clouds" -> Color(0xFF74B9FF)
        "rain", "drizzle" -> Color(0xFF00D4FF)
        "thunderstorm" -> Color(0xFFFFD600)
        "snow" -> Color(0xFFE0E0E0)
        "mist", "fog", "haze" -> Color(0xFFB0BEC5)
        else -> Color(0xFF00D4FF)
    }
}
