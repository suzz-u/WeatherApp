package com.example.weatherforecast.data

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = DEFAULT_CURRENT,
        @Query("hourly") hourly: String = DEFAULT_HOURLY,
        @Query("daily") daily: String = DEFAULT_DAILY,
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 7,
        @Query("past_days") pastDays: Int = 0,
        @Query("minutely_15") minutely15: String = DEFAULT_MINUTELY_15,
    ): WeatherResponse

    @GET("v1/search")
    suspend fun searchCity(
        @Query("name") name: String,
        @Query("count") count: Int = 8,
        @Query("language") language: String = "ja",
        @Query("format") format: String = "json",
    ): CitySearchResponse

    @GET("v1/air-quality")
    suspend fun getAirQuality(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "european_aqi,pm2_5,pm10",
        @Query("timezone") timezone: String = "auto",
    ): AirQualityResponse

    @GET("public/weather-maps.json")
    suspend fun getRadar(): RadarResponse

    companion object {
        private const val DEFAULT_CURRENT =
            "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation,weather_code," +
                "wind_speed_10m,wind_direction_10m,wind_gusts_10m,pressure_msl,cloud_cover"
        private const val DEFAULT_HOURLY =
            "temperature_2m,precipitation_probability,weather_code,wind_speed_10m," +
                "relative_humidity_2m,uv_index,pressure_msl"
        private const val DEFAULT_DAILY =
            "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max," +
                "precipitation_sum,wind_speed_10m_max,wind_gusts_10m_max,uv_index_max,sunrise,sunset"
        private const val DEFAULT_MINUTELY_15 = "precipitation"
    }
}

data class WeatherResponse(
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val current: CurrentWeather,
    val hourly: HourlyForecast,
    val daily: DailyForecast,
    @SerializedName("minutely_15") val minutely15: MinutelyForecast? = null,
)

data class MinutelyForecast(
    val time: List<String>? = null,
    val precipitation: List<Double>? = null,
)

data class CurrentWeather(
    @SerializedName("time") val time: String,
    @SerializedName("temperature_2m") val temperature: Double,
    @SerializedName("relative_humidity_2m") val humidity: Int,
    @SerializedName("apparent_temperature") val apparentTemperature: Double,
    @SerializedName("is_day") val isDay: Int,
    @SerializedName("precipitation") val precipitation: Double,
    @SerializedName("weather_code") val weatherCode: Int,
    @SerializedName("wind_speed_10m") val windSpeed: Double,
    @SerializedName("wind_direction_10m") val windDirection: Double,
    @SerializedName("wind_gusts_10m") val windGusts: Double,
    @SerializedName("pressure_msl") val pressureMsl: Double,
    @SerializedName("cloud_cover") val cloudCover: Int,
)

data class HourlyForecast(
    val time: List<String>,
    @SerializedName("temperature_2m") val temperatures: List<Double>,
    @SerializedName("precipitation_probability") val precipitationProbability: List<Int?>,
    @SerializedName("weather_code") val weatherCodes: List<Int>,
    @SerializedName("wind_speed_10m") val windSpeeds: List<Double>? = null,
    @SerializedName("relative_humidity_2m") val humidities: List<Int>? = null,
    @SerializedName("uv_index") val uvIndexes: List<Double>? = null,
    @SerializedName("pressure_msl") val pressures: List<Double>? = null,
)

data class DailyForecast(
    val time: List<String>,
    @SerializedName("weather_code") val weatherCodes: List<Int>,
    @SerializedName("temperature_2m_max") val maxTemperatures: List<Double>,
    @SerializedName("temperature_2m_min") val minTemperatures: List<Double>,
    @SerializedName("precipitation_probability_max") val precipitationProbabilityMax: List<Int?>,
    @SerializedName("precipitation_sum") val precipitationSum: List<Double>? = null,
    @SerializedName("wind_speed_10m_max") val windSpeedMax: List<Double>? = null,
    @SerializedName("wind_gusts_10m_max") val windGustsMax: List<Double>? = null,
    @SerializedName("uv_index_max") val uvIndexMax: List<Double>? = null,
    val sunrise: List<String>,
    val sunset: List<String>,
)

data class CityResult(
    val id: Int,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String?,
    val admin1: String?,
    val population: Int?,
    @SerializedName("country_code") val countryCode: String? = null,
)


data class CitySearchResponse(
    val results: List<CityResult>? = null,
)

data class AirQualityResponse(
    val current: AirQualityCurrent? = null,
)

data class AirQualityCurrent(
    @SerializedName("european_aqi") val europeanAqi: Double? = null,
    @SerializedName("pm2_5") val pm25: Double? = null,
    @SerializedName("pm10") val pm10: Double? = null,
)

data class RadarResponse(
    val host: String? = null,
    val radar: RadarData? = null,
)

data class RadarData(
    val past: List<RadarFrame>? = null,
    val nowcast: List<RadarFrame>? = null,
)

data class RadarFrame(
    val time: Long? = null,
    val path: String? = null,
)
