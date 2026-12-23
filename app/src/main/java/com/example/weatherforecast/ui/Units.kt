package com.example.weatherforecast.ui

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.roundToInt

object Units {
    private var state by mutableStateOf(false)
    private var preferences: SharedPreferences? = null

    val fahrenheit: Boolean
        get() = state

    fun attach(values: SharedPreferences) {
        preferences = values
        state = values.getBoolean("fahrenheit", false)
    }

    fun toggle() {
        state = !state
        preferences?.edit()?.putBoolean("fahrenheit", state)?.apply()
    }

    fun degrees(celsius: Double): Int =
        if (state) (celsius * 9 / 5 + 32).roundToInt() else celsius.roundToInt()

    fun degrees(celsius: Int): Int = degrees(celsius.toDouble())

    fun delta(celsius: Double): Int =
        if (state) (celsius * 9 / 5).roundToInt() else celsius.roundToInt()

    // The figure as it is written in the app: below zero a proper minus
    // (U+2212) instead of a hyphen, so a cold value reads as a number.
    fun label(celsius: Double): String = label(degrees(celsius))

    fun label(degrees: Int): String = if (degrees < 0) "−${-degrees}" else degrees.toString()
}
