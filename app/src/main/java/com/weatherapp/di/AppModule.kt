package com.weatherapp.di

import com.weatherapp.data.api.WeatherApiService
import com.weatherapp.data.db.WeatherDatabase
import com.weatherapp.data.db.WeatherDao
import com.weatherapp.data.repository.WeatherRepository
import com.weatherapp.domain.usecase.GetCurrentWeatherUseCase
import com.weatherapp.domain.usecase.GetHourlyForecastUseCase
import com.weatherapp.domain.usecase.GetDailyForecastUseCase
import com.weatherapp.domain.usecase.GetAirQualityUseCase
import com.weatherapp.domain.usecase.SearchCitiesUseCase
import com.weatherapp.domain.usecase.ReverseGeocodeUseCase
import com.weatherapp.domain.usecase.SaveLocationUseCase
import com.weatherapp.domain.usecase.DeleteLocationUseCase
import com.weatherapp.domain.usecase.GetSavedLocationsUseCase
import com.weatherapp.domain.usecase.SetCurrentLocationUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // Har call @Url (absolute URL) use karta hai (Open-Meteo + BigDataCloud, dono free/no-key hain),
    // isliye BASE_URL sirf Retrofit.Builder ki requirement poori karne ke liye hai, kabhi use nahi hota.
    private const val BASE_URL = "https://api.open-meteo.com/"

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): WeatherApiService {
        return retrofit.create(WeatherApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideWeatherDatabase(@dagger.hilt.android.qualifiers.ApplicationContext context: android.content.Context): WeatherDatabase {
        return WeatherDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun provideWeatherDao(database: WeatherDatabase): WeatherDao {
        return database.weatherDao()
    }

    @Provides
    @Singleton
    fun provideWeatherRepository(
        apiService: WeatherApiService,
        weatherDao: WeatherDao
    ): WeatherRepository {
        return WeatherRepository(apiService, weatherDao)
    }

    @Provides
    @Singleton
    fun provideGetCurrentWeatherUseCase(repository: WeatherRepository): GetCurrentWeatherUseCase {
        return GetCurrentWeatherUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetHourlyForecastUseCase(repository: WeatherRepository): GetHourlyForecastUseCase {
        return GetHourlyForecastUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetDailyForecastUseCase(repository: WeatherRepository): GetDailyForecastUseCase {
        return GetDailyForecastUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetAirQualityUseCase(repository: WeatherRepository): GetAirQualityUseCase {
        return GetAirQualityUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideSearchCitiesUseCase(repository: WeatherRepository): SearchCitiesUseCase {
        return SearchCitiesUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideReverseGeocodeUseCase(repository: WeatherRepository): ReverseGeocodeUseCase {
        return ReverseGeocodeUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideSaveLocationUseCase(repository: WeatherRepository): SaveLocationUseCase {
        return SaveLocationUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideDeleteLocationUseCase(repository: WeatherRepository): DeleteLocationUseCase {
        return DeleteLocationUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetSavedLocationsUseCase(repository: WeatherRepository): GetSavedLocationsUseCase {
        return GetSavedLocationsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideSetCurrentLocationUseCase(repository: WeatherRepository): SetCurrentLocationUseCase {
        return SetCurrentLocationUseCase(repository)
    }
}
