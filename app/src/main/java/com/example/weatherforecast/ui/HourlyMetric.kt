package com.example.weatherforecast.ui

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// What the length of each hour's step in 時間ごと shows: the temperature
// (the default) or the chance of rain.
enum class HourlySize {
    TEMPERATURE,
    RAIN,
}

object HourlyMetric {
    private var state by mutableStateOf(HourlySize.TEMPERATURE)
    private var preferences: SharedPreferences? = null

    val size: HourlySize
        get() = state

    fun attach(values: SharedPreferences) {
        preferences = values
        state = runCatching {
            HourlySize.valueOf(values.getString("hourly_size", null) ?: HourlySize.TEMPERATURE.name)
        }.getOrDefault(HourlySize.TEMPERATURE)
    }

    fun select(value: HourlySize) {
        state = value
        preferences?.edit()?.putString("hourly_size", value.name)?.apply()
    }
}
