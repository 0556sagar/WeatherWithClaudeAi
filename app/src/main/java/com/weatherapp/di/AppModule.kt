package com.weatherapp.di

import com.weatherapp.data.api.WeatherApiService
import com.weatherapp.data.db.WeatherDatabase
import com.weatherapp.data.db.WeatherDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

/**
 * Pehle yahan WeatherRepository aur sab 10 usecases ke liye bhi alag se @Provides methods the —
 * lekin wo sab classes khud @Inject constructor use karti hain, isliye Hilt unhe already
 * automatically provide kar sakta hai. Dono ek saath rakhne se Dagger "DuplicateBindings"
 * error deta (har class ke liye do tarike mil jaate: @Inject constructor aur ye @Provides).
 * Isliye yahan sirf un cheezon ke liye @Provides hai jinhe khud @Inject constructor se nahi
 * bana sakte (OkHttpClient, Retrofit, WeatherApiService, WeatherDatabase, WeatherDao — ye sab
 * third-party ya Room-generated classes hain, inke constructor par humara control nahi hai).
 */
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
}
