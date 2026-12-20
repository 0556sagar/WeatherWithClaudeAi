# WeatherApp - Modern Android Weather Application

A modern Android weather application built with **Kotlin** and **Jetpack Compose**, featuring **Liquid Glass effects**, **Moscot-inspired design**, smooth animations, and real-time weather and air quality data powered by free, no-key APIs.

## Features

### Weather Data
- **Current Weather**: Temperature, feels like, humidity, pressure, wind, visibility, and UV index
- **Hourly Forecast**: Detailed hourly weather breakdown
- **Daily Forecast**: Multi-day weather outlook
- **Air Quality Index (AQI)**: Real-time air quality and pollutant metrics via Open-Meteo Air Quality API
- **Sun & Moon**: Sunrise/sunset times and moon phase information

### UI & Experience
- **Liquid Glass Effects**: Translucent glassmorphism UI components
- **Moscot-Inspired Design**: Clean, modern typography and layout
- **Dynamic Weather Themes**: Adaptive colors and visuals based on weather conditions
- **Smooth Animations**: Built with Jetpack Compose Animation APIs
- **Multi-City Support**: Search, save, and manage multiple locations with local Room database persistence
- **Background Updates**: Scheduled updates powered by WorkManager

## Tech Stack

- **Language**: Kotlin `1.9.23`
- **UI**: Jetpack Compose (Material 3, Navigation Compose, Compose Animation)
- **Architecture**: MVVM + Clean Architecture (`data`, `di`, `domain/usecase`, `ui`)
- **Dependency Injection**: Dagger Hilt `2.48.1` with KSP `1.9.23-1.0.20`
- **Networking**: Retrofit 2 & OkHttp 3
- **Local Storage**: Room Database `2.6.1`
- **Async & Background**: Kotlin Coroutines, Flow, WorkManager
- **Image Loading & Serialization**: Coil Compose, Kotlinx Serialization
- **Build & SDK**: Android Gradle Plugin `8.4.0` (`compileSdk = 34`, `targetSdk = 34`, `minSdk = 26`)

## APIs Used

All weather, air quality, and location endpoints are **completely free and require no API key**:
- **Open-Meteo Forecast API**: `api.open-meteo.com/v1/forecast`
- **Open-Meteo Air Quality API**: `air-quality-api.open-meteo.com/v1/air-quality`
- **Open-Meteo Geocoding API**: `geocoding-api.open-meteo.com/v1/search`
- **BigDataCloud Reverse Geocoding API**: `api.bigdatacloud.net/data/reverse-geocode-client`

## Project Structure

```text
Weather-/
├── .github/workflows/
│   └── main.yml                   # Auto Build APK & GitHub Release workflow
├── app/
│   ├── build.gradle.kts           # App dependencies & SDK configuration
│   └── src/main/Java/com/Weatherapp/
│       ├── data/
│       │   ├── api/               # WeatherApiService (Open-Meteo & BigDataCloud)
│       │   ├── db/                # Room database & DAOs
│       │   ├── model/             # Data models
│       │   └── repository/        # Weather repository
│       ├── di/                    # Hilt dependency injection modules
│       ├── domain/usecase/        # Domain use cases
│       ├── ui/
│       │   ├── components/        # Reusable Compose UI components
│       │   ├── screen/            # WeatherScreen
│       │   ├── theme/             # App theme & styling
│       │   ├── util/              # UI utilities
│       │   └── viewmodel/         # ViewModels
│       ├── MainActivity.kt
│       └── WeatherApplication.kt
├── build.gradle.kts               # Root Gradle build configuration
├── gradle.properties
├── gradlew
└── settings.gradle.kts            # rootProject.name = "WeatherApp"
```

## Getting Started

1. **Clone the repository**
   ```bash
   git clone https://github.com/0556sagar/Weather-
   cd Weather-
   ```
2. **Open in Android Studio** (JDK 17 recommended).
3. **Sync Gradle and Run** on an Android device or emulator (`minSdk 26` / Android 8.0+).
   - No API key setup is required.

## CI/CD & Releases

- **GitHub Actions (`.github/workflows/main.yml`)**: Runs the **Auto Build APK** workflow on pushes to `main`/`master` or manual `workflow_dispatch` using JDK 17 (Temurin) and Gradle 8.7.
- Automatically builds Debug and Release APKs (`gradle assembleDebug assembleRelease`) and publishes a GitHub Release (`v1.0.<run_number>`) with the APK artifacts attached.
- Download pre-built APKs from the [Releases](https://github.com/0556sagar/Weather-/releases) page (latest: `v1.0.29`).

## Author

- **Sunil Patel** ([@0556sagar](https://github.com/0556sagar))
