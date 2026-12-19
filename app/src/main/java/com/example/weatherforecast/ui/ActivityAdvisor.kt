package com.example.weatherforecast.ui

import com.example.weatherforecast.data.HourlyForecast
import java.time.LocalDateTime
import kotlin.math.abs
import kotlin.math.roundToInt

enum class Activity(val label: String) {
    DOG_WALK("犬の散歩"),
    RUNNING("ランニング"),
    GOLF("ゴルフ"),
    PHOTO("写真"),
    LAUNDRY("洗濯"),
    HIKING("ハイキング"),
}

data class ActivityAdvice(
    val activity: Activity,
    val startHour: Int,
    val endHour: Int,
    val score: Int,
    val temperature: Int,
    val precipitation: Int,
    val windSpeed: Int,
    val tip: String,
)

private data class ActivityProfile(
    val minTemp: Double,
    val maxTemp: Double,
    val maxWind: Double,
    val maxHumidity: Int,
    val maxUv: Double,
)

private fun Activity.profile(): ActivityProfile = when (this) {
    Activity.DOG_WALK -> ActivityProfile(5.0, 22.0, 20.0, 90, 6.0)
    Activity.RUNNING -> ActivityProfile(8.0, 18.0, 20.0, 95, 8.0)
    Activity.GOLF -> ActivityProfile(10.0, 24.0, 25.0, 95, 12.0)
    Activity.PHOTO -> ActivityProfile(-5.0, 32.0, 30.0, 100, 12.0)
    Activity.LAUNDRY -> ActivityProfile(0.0, 35.0, 40.0, 70, 12.0)
    Activity.HIKING -> ActivityProfile(10.0, 22.0, 25.0, 95, 10.0)
}

fun adviseActivity(
    activity: Activity,
    hourly: HourlyForecast,
    startIndex: Int,
    sunrise: LocalDateTime?,
    sunset: LocalDateTime?,
): ActivityAdvice? {
    val size = hourly.time.size
    val start = startIndex.coerceIn(0, (size - 2).coerceAtLeast(0))
    val end = (start + 12).coerceAtMost(size - 1)
    if (end - start < 2) return null

    val profile = activity.profile()
    var bestScore = -1.0
    var bestIndex = start

    for (index in start..end - 1) {
        val score = hourly.windowScore(activity, profile, index, sunrise, sunset)
        if (score > bestScore) {
            bestScore = score
            bestIndex = index
        }
    }

    val temperature = (
        (hourly.temperatures.getOrNull(bestIndex) ?: 0.0) +
            (hourly.temperatures.getOrNull(bestIndex + 1) ?: 0.0)
        ) / 2.0
    val precipitation = maxOf(
        hourly.precipitationProbability.getOrNull(bestIndex) ?: 0,
        hourly.precipitationProbability.getOrNull(bestIndex + 1) ?: 0,
    )
    val windSpeed = (
        (hourly.windSpeeds?.getOrNull(bestIndex) ?: 0.0) +
            (hourly.windSpeeds?.getOrNull(bestIndex + 1) ?: 0.0)
        ) / 2.0

    val startHour = hourOf(hourly.time.getOrNull(bestIndex)) ?: 0
    val endHour = (hourOf(hourly.time.getOrNull(bestIndex + 1)) ?: (startHour + 1)) + 1

    val laterPrecipitation = (bestIndex + 2 until (start + 24).coerceAtMost(size))
        .maxOfOrNull { hourly.precipitationProbability.getOrNull(it) ?: 0 } ?: 0

    val tip = when {
        precipitation >= 50 -> "雨の可能性が高い時間帯です。雨具があると安心です。"
        laterPrecipitation > precipitation + 20 -> "このあと降水確率が上がります。早めの時間帯がおすすめです。"
        temperature >= 30 -> "気温が高めです。水分補給を忘れずに。"
        temperature <= 3 -> "冷え込むため、暖かい服装で。"
        activity == Activity.LAUNDRY && windSpeed >= 10 -> "風があるため、洗濯物がよく乾きそうです。"
        activity == Activity.PHOTO -> "光が柔らかい時間帯です。写真日和です。"
        else -> "穏やかな条件が続きます。"
    }

    return ActivityAdvice(
        activity = activity,
        startHour = startHour,
        endHour = endHour,
        score = bestScore.roundToInt().coerceIn(0, 100),
        temperature = temperature.roundToInt(),
        precipitation = precipitation,
        windSpeed = windSpeed.roundToInt(),
        tip = tip,
    )
}

private fun HourlyForecast.windowScore(
    activity: Activity,
    profile: ActivityProfile,
    index: Int,
    sunrise: LocalDateTime?,
    sunset: LocalDateTime?,
): Double {
    val temperature = (
        (temperatures.getOrNull(index) ?: 0.0) +
            (temperatures.getOrNull(index + 1) ?: 0.0)
        ) / 2.0
    val precipitation = maxOf(
        precipitationProbability.getOrNull(index) ?: 0,
        precipitationProbability.getOrNull(index + 1) ?: 0,
    )
    val wind = (
        (windSpeeds?.getOrNull(index) ?: 0.0) +
            (windSpeeds?.getOrNull(index + 1) ?: 0.0)
        ) / 2.0
    val humidity = (
        (humidities?.getOrNull(index) ?: 60) +
            (humidities?.getOrNull(index + 1) ?: 60)
        ) / 2.0
    val uv = (
        (uvIndexes?.getOrNull(index) ?: 0.0) +
            (uvIndexes?.getOrNull(index + 1) ?: 0.0)
        ) / 2.0

    var score = 100.0
    score -= when {
        temperature < profile.minTemp -> (profile.minTemp - temperature) * 6
        temperature > profile.maxTemp -> (temperature - profile.maxTemp) * 6
        else -> 0.0
    }
    score -= precipitation * 0.9
    score -= (wind - profile.maxWind).coerceAtLeast(0.0) * 2
    score -= (humidity - profile.maxHumidity).coerceAtLeast(0.0) * 0.6
    score -= (uv - profile.maxUv).coerceAtLeast(0.0) * 5

    if (activity == Activity.LAUNDRY && wind >= 8) {
        score += 8
    }
    if (activity == Activity.PHOTO) {
        val hour = hourOf(time.getOrNull(index)) ?: 12
        val goldenHours = listOfNotNull(sunrise?.hour, sunset?.hour)
        score += if (goldenHours.any { abs(hour - it) <= 1 }) 22 else -6
    }

    return score.coerceIn(0.0, 100.0)
}

private fun hourOf(value: String?): Int? {
    if (value == null || value.length < 13) return null
    return value.substring(11, 13).toIntOrNull()
}
