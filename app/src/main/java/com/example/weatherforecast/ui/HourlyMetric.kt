package com.example.weatherforecast.ui

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// What the 時間ごと chart shows: the temperature, the chance of rain, or both
// at once as a butterfly around the middle axis.
enum class HourlySize {
    TEMPERATURE,
    RAIN,
    BOTH,
}

object HourlyMetric {
    private var state by mutableStateOf(HourlySize.BOTH)
    private var preferences: SharedPreferences? = null

    val size: HourlySize
        get() = state

    fun attach(values: SharedPreferences) {
        preferences = values
        state = runCatching {
            HourlySize.valueOf(values.getString("hourly_size", null) ?: HourlySize.BOTH.name)
        }.getOrDefault(HourlySize.BOTH)
    }

    fun select(value: HourlySize) {
        state = value
        preferences?.edit()?.putString("hourly_size", value.name)?.apply()
    }
}
