package com.example.weatherforecast.data

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object WeatherApiProvider {
    private const val BASE_URL = "https://api.open-meteo.com/"
    private const val GEOCODING_URL = "https://geocoding-api.open-meteo.com/"
    private const val AIR_QUALITY_URL = "https://air-quality-api.open-meteo.com/"
    private const val RADAR_URL = "https://api.rainviewer.com/"

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private fun create(baseUrl: String): WeatherApi = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(WeatherApi::class.java)

    val api: WeatherApi by lazy { create(BASE_URL) }
    val geocodingApi: WeatherApi by lazy { create(GEOCODING_URL) }
    val airQualityApi: WeatherApi by lazy { create(AIR_QUALITY_URL) }
    val radarApi: WeatherApi by lazy { create(RADAR_URL) }
}
