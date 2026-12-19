package com.example.weatherforecast.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val JA = Locale.JAPANESE

val WEEKDAY_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE", JA)
val DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("M/d", JA)
val TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("H:mm", JA)
val HOUR_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("H時", JA)
private val WEEKDAY_SHORT_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("E", JA)

fun hourLabel(time: String): String {
    val parsed = runCatching { LocalDateTime.parse(time) }.getOrNull()
        ?: return time.takeIf { it.length >= 16 }?.substring(11, 16) ?: time

    return parsed.format(HOUR_FORMATTER)
}

fun dayLabel(date: String): String {
    val parsed = runCatching { LocalDate.parse(date) }.getOrNull() ?: return date
    return "${parsed.format(DATE_FORMATTER)} (${parsed.format(WEEKDAY_FORMATTER)})"
}

fun weekdayLabel(date: String): String {
    val parsed = runCatching { LocalDate.parse(date) }.getOrNull() ?: return date
    return parsed.format(WEEKDAY_SHORT_FORMATTER)
}

fun shortDateLabel(date: String): String {
    val parsed = runCatching { LocalDate.parse(date) }.getOrNull() ?: return date
    return parsed.format(DATE_FORMATTER)
}

fun localizedTime(time: String): String {
    val parsed = runCatching { LocalDateTime.parse(time) }.getOrNull() ?: return time
    return parsed.format(TIME_FORMATTER)
}

fun weatherDescription(code: Int): String = when (code) {
    0 -> "晴れ"
    1 -> "ほぼ晴れ"
    2 -> "晴れ時々曇り"
    3 -> "曇り"
    45, 48 -> "霧"
    51, 53, 55 -> "小雨"
    56, 57 -> "着氷性の小雨"
    61, 63, 65 -> "雨"
    66, 67 -> "着氷性の雨"
    71, 73, 75 -> "雪"
    77 -> "雪の結晶"
    80, 81, 82 -> "にわか雨"
    85, 86 -> "にわか雪"
    95 -> "雷雨"
    96, 99 -> "雷雨とひょう"
    else -> "不明"
}

enum class WeatherKind {
    SUNNY, PARTLY_CLOUDY, CLOUDY, FOG, RAIN, SNOW, THUNDER, UNKNOWN,
}

fun weatherKind(code: Int): WeatherKind = when (code) {
    0 -> WeatherKind.SUNNY
    1, 2 -> WeatherKind.PARTLY_CLOUDY
    3 -> WeatherKind.CLOUDY
    45, 48 -> WeatherKind.FOG
    51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> WeatherKind.RAIN
    71, 73, 75, 77, 85, 86 -> WeatherKind.SNOW
    95, 96, 99 -> WeatherKind.THUNDER
    else -> WeatherKind.UNKNOWN
}
