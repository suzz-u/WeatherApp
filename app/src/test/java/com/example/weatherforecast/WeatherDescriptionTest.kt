package com.example.weatherforecast

import org.junit.Assert.assertEquals
import org.junit.Test
import com.example.weatherforecast.util.weatherDescription

class WeatherDescriptionTest {
    @Test
    fun basicCodes() {
        assertEquals("晴れ", weatherDescription(0))
        assertEquals("曇り", weatherDescription(3))
        assertEquals("雨", weatherDescription(61))
        assertEquals("雪", weatherDescription(71))
        assertEquals("雷雨", weatherDescription(95))
    }
}
