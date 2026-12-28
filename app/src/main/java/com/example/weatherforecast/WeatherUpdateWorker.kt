package com.example.weatherforecast

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.weatherforecast.data.CityResult
import com.example.weatherforecast.data.WeatherApiProvider
import com.example.weatherforecast.data.WeatherResponse
import com.example.weatherforecast.data.jmaOffice
import com.example.weatherforecast.data.jmaReport
import com.example.weatherforecast.util.weatherDescription
import com.google.gson.Gson
import kotlin.math.roundToInt

class WeatherUpdateWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val preferences = applicationContext.getSharedPreferences("weather", Context.MODE_PRIVATE)
        val json = preferences.getString("last_city", null) ?: return Result.success()
        val city = runCatching {
            Gson().fromJson(json, CityResult::class.java)
        }.getOrNull() ?: return Result.success()

        val weather = runCatching {
            WeatherApiProvider.api.getForecast(city.latitude, city.longitude)
        }.getOrNull() ?: return Result.retry()

        // The official warnings, when the city is in Japan, in front of the words.
        val warnings = runCatching {
            val office = jmaOffice(city.admin1) ?: return@runCatching null
            val response = WeatherApiProvider.jmaApi.getWarnings(office)
            jmaReport(response, area = city.admin1 ?: "気象庁")?.names?.joinToString("・")
        }.getOrNull()
        val narration = weatherNarration(weather, preferences.getBoolean("fahrenheit", false))
        WeatherNotifications.notify(
            context = applicationContext,
            title = city.name,
            body = if (warnings != null) "【$warnings】$narration" else narration,
        )
        return Result.success()
    }

    private fun weatherNarration(weather: WeatherResponse, fahrenheit: Boolean): String {
        val current = weather.current
        val todayMax = weather.daily.maxTemperatures.firstOrNull()
        val todayMin = weather.daily.minTemperatures.firstOrNull()
        val hourly = weather.hourly
        val start = hourly.time.indexOfFirst {
            it.startsWith(current.time.take(13))
        }.coerceAtLeast(0)
        val laterPrecipitation = (start until minOf(start + 12, hourly.time.size))
            .maxOfOrNull { hourly.precipitationProbability.getOrNull(it) ?: 0 } ?: 0

        val tail = when {
            laterPrecipitation >= 50 -> "午後は雨の可能性が上がります。傘があると安心です。"
            current.temperature >= 25 -> "暑くなりそうです。こまめな水分補給を。"
            current.temperature <= 5 -> "冷え込みます。暖かくしてお出かけください。"
            else -> "穏やかな一日になりそうです。"
        }

        return "今日は${weatherDescription(current.weatherCode)}、" +
            "最高${degrees(todayMax, fahrenheit)}°、" +
            "最低${degrees(todayMin, fahrenheit)}°。$tail"
    }

    private fun degrees(celsius: Double?, fahrenheit: Boolean): String {
        if (celsius == null) return "--"
        val value = if (fahrenheit) celsius * 9 / 5 + 32 else celsius
        val degrees = value.roundToInt()
        // Below zero a proper minus, as the app writes it.
        return if (degrees < 0) "−${-degrees}" else degrees.toString()
    }
}
