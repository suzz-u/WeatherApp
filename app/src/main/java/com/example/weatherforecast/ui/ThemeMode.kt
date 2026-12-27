package com.example.weatherforecast.ui

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// Which face the app wears: the weather's own day and night (the default), or
// day or night kept on whatever the hour is.
enum class ThemeMode {
    AUTO,
    DAY,
    NIGHT,
}

object ThemeSetting {
    private var state by mutableStateOf(ThemeMode.AUTO)
    private var preferences: SharedPreferences? = null

    val mode: ThemeMode
        get() = state

    fun attach(values: SharedPreferences) {
        preferences = values
        state = runCatching {
            ThemeMode.valueOf(values.getString("theme_mode", null) ?: ThemeMode.AUTO.name)
        }.getOrDefault(ThemeMode.AUTO)
    }

    fun select(value: ThemeMode) {
        state = value
        preferences?.edit()?.putString("theme_mode", value.name)?.apply()
    }
}
