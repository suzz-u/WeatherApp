package com.example.weatherforecast.ui

import androidx.compose.ui.graphics.Color
import com.example.weatherforecast.util.WeatherKind

data class WeatherPalette(
    val background: Color,
    val steps: List<Color>,
    val accent: Color,
    val text: Color,
    val muted: Color,
    val cloud: Color,
    val hairline: Color,
    val softHairline: Color,
    val isDark: Boolean,
)

// Blue is the theme colour, so every kind draws its accent from it and only
// the paper and the steps keep the weather's own tint.
private val Blue = Color(0xFF0B74D6)
private val BlueAtNight = Color(0xFF4DA3FF)
private val BlueMuted = Color(0xFF4E7188)
private val BlueHidden = Color(0xFF9FB0C8)

fun weatherPalette(kind: WeatherKind, isDay: Boolean): WeatherPalette {
    if (!isDay) {
        return when (kind) {
            WeatherKind.RAIN, WeatherKind.SNOW -> WeatherPalette(
                background = Color(0xFF000000),
                steps = listOf(
                    Color(0xFF001C1C),
                    Color(0xFF003A36),
                    Color(0xFF00605A),
                    Color(0xFF00998A),
                ),
                accent = BlueAtNight,
                text = Color(0xFFFFFFFF),
                muted = BlueHidden,
                cloud = Color(0xFFE8E8E8),
                hairline = Color(0x40FFFFFF),
                softHairline = Color(0x14FFFFFF),
                isDark = true,
            )
            WeatherKind.THUNDER -> WeatherPalette(
                background = Color(0xFF000000),
                steps = listOf(
                    Color(0xFF2C0A24),
                    Color(0xFF48103A),
                    Color(0xFF5E1448),
                    Color(0xFF7A1A58),
                ),
                accent = BlueAtNight,
                text = Color(0xFFFFFFFF),
                muted = BlueHidden,
                cloud = Color(0xFFE8E8E8),
                hairline = Color(0x40FFFFFF),
                softHairline = Color(0x14FFFFFF),
                isDark = true,
            )
            else -> WeatherPalette(
                background = Color(0xFF000000),
                steps = listOf(
                    Color(0xFF1C1C1C),
                    Color(0xFF262626),
                    Color(0xFF323232),
                    Color(0xFF404040),
                ),
                accent = BlueAtNight,
                text = Color(0xFFFFFFFF),
                muted = BlueHidden,
                cloud = Color(0xFFE8E8E8),
                hairline = Color(0x40FFFFFF),
                softHairline = Color(0x14FFFFFF),
                isDark = true,
            )
        }
    }

    return when (kind) {
        WeatherKind.SUNNY, WeatherKind.PARTLY_CLOUDY -> WeatherPalette(
            background = Color(0xFFFFF6D6),
            steps = listOf(
                Color(0xFFFDE79E),
                Color(0xFFFBD465),
                Color(0xFFF8BF2C),
                Color(0xFFF2A70A),
            ),
            accent = Blue,
            text = Color(0xFF17130B),
            muted = BlueMuted,
            cloud = Color(0xFF6FADE0),
            hairline = Color(0x5917130B),
            softHairline = Color(0x1F17130B),
            isDark = false,
        )
        WeatherKind.CLOUDY, WeatherKind.FOG -> WeatherPalette(
            background = Color(0xFFEFF3F6),
            steps = listOf(
                Color(0xFFDEE9F4),
                Color(0xFFC6D7E8),
                Color(0xFFA9BFD8),
                Color(0xFF8BA6C4),
            ),
            accent = Blue,
            text = Color(0xFF17130B),
            muted = BlueMuted,
            cloud = Color(0xFF6288AC),
            hairline = Color(0x5917130B),
            softHairline = Color(0x1F17130B),
            isDark = false,
        )
        WeatherKind.RAIN -> WeatherPalette(
            background = Color(0xFFECF5F9),
            steps = listOf(
                Color(0xFFA2E8F7),
                Color(0xFF62D3EE),
                Color(0xFF18BEE4),
                Color(0xFF009AD0),
            ),
            accent = Blue,
            text = Color(0xFF17130B),
            muted = BlueMuted,
            cloud = Color(0xFF4F97C4),
            hairline = Color(0x5917130B),
            softHairline = Color(0x1F17130B),
            isDark = false,
        )
        WeatherKind.THUNDER -> WeatherPalette(
            background = Color(0xFFFAEEF6),
            steps = listOf(
                Color(0xFFF9C6EC),
                Color(0xFFF18FDA),
                Color(0xFFE754C2),
                Color(0xFFD81FA8),
            ),
            accent = Blue,
            text = Color(0xFF17130B),
            muted = BlueMuted,
            cloud = Color(0xFF9678BE),
            hairline = Color(0x5917130B),
            softHairline = Color(0x1F17130B),
            isDark = false,
        )
        WeatherKind.SNOW -> WeatherPalette(
            background = Color(0xFFEEF4FB),
            steps = listOf(
                Color(0xFFD3ECFF),
                Color(0xFFA7D5FB),
                Color(0xFF70B8F0),
                Color(0xFF3D93DC),
            ),
            accent = Blue,
            text = Color(0xFF17130B),
            muted = BlueMuted,
            cloud = Color(0xFF78A4D2),
            hairline = Color(0x5917130B),
            softHairline = Color(0x1F17130B),
            isDark = false,
        )
        WeatherKind.UNKNOWN -> WeatherPalette(
            background = Color(0xFFEFF3F6),
            steps = listOf(
                Color(0xFFDEE9F4),
                Color(0xFFC6D7E8),
                Color(0xFFA9BFD8),
                Color(0xFF8BA6C4),
            ),
            accent = Blue,
            text = Color(0xFF17130B),
            muted = BlueMuted,
            cloud = Color(0xFF6288AC),
            hairline = Color(0x5917130B),
            softHairline = Color(0x1F17130B),
            isDark = false,
        )
    }
}
