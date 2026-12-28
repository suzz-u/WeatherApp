package com.example.weatherforecast.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherforecast.WeatherWidgetProvider
import com.example.weatherforecast.WeatherWideWidgetProvider
import com.example.weatherforecast.WidgetSnapshot
import com.example.weatherforecast.data.AirQualityCurrent
import com.example.weatherforecast.data.CityResult
import com.example.weatherforecast.data.DailyForecast
import com.example.weatherforecast.data.DeviceLocation
import com.example.weatherforecast.data.JmaReport
import com.example.weatherforecast.data.RadarResponse
import com.example.weatherforecast.data.WeatherApi
import com.example.weatherforecast.data.WeatherApiProvider
import com.example.weatherforecast.data.WeatherResponse
import com.example.weatherforecast.data.jmaOffice
import com.example.weatherforecast.data.jmaReport
import com.example.weatherforecast.util.WeatherKind
import com.example.weatherforecast.util.hourLabel
import com.example.weatherforecast.util.weatherDescription
import com.example.weatherforecast.util.weatherKind
import com.example.weatherforecast.util.weekdayLabel
import com.google.gson.Gson
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val RETRY_DELAY_MS = 1500L

data class WeatherUiState(
    val city: CityResult? = null,
    val weather: WeatherResponse? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)

class WeatherViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = application.getSharedPreferences("weather", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val geocodingApi: WeatherApi = WeatherApiProvider.geocodingApi
    private val romajiMap = mapOf(
        "東京" to "Tokyo",
        "大阪" to "Osaka",
        "京都" to "Kyoto",
        "札幌" to "Sapporo",
        "福岡" to "Fukuoka",
        "名古屋" to "Nagoya",
        "横浜" to "Yokohama",
        "広島" to "Hiroshima",
        "仙台" to "Sendai",
        "神戸" to "Kobe",
        "那覇" to "Naha",
    )
    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _searchResults = MutableStateFlow<List<CityResult>>(emptyList())
    val searchResults: StateFlow<List<CityResult>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _airQuality = MutableStateFlow<AirQualityCurrent?>(null)
    val airQuality: StateFlow<AirQualityCurrent?> = _airQuality.asStateFlow()

    private val _past = MutableStateFlow<DailyForecast?>(null)
    val past: StateFlow<DailyForecast?> = _past.asStateFlow()

    private val _radar = MutableStateFlow<RadarResponse?>(null)
    val radar: StateFlow<RadarResponse?> = _radar.asStateFlow()

    private val _jma = MutableStateFlow<JmaReport?>(null)
    val jma: StateFlow<JmaReport?> = _jma.asStateFlow()

    private val _favorites = MutableStateFlow(loadFavorites())
    val favorites: StateFlow<List<CityResult>> = _favorites.asStateFlow()

    private val _recent = MutableStateFlow(loadRecent())
    val recent: StateFlow<List<CityResult>> = _recent.asStateFlow()

    init {
        Units.attach(preferences)
        HourlyMetric.attach(preferences)
        ThemeSetting.attach(preferences)
        loadWeather(restoreCity() ?: CITY_TOKYO)
    }

    fun loadWeather(city: CityResult) {
        preferences.edit().putString("last_city", gson.toJson(city)).apply()
        recordRecent(city)
        _uiState.value = WeatherUiState(city = city, isLoading = true)
        _airQuality.value = null
        _past.value = null
        _radar.value = null
        _jma.value = null
        viewModelScope.launch {
            var result = runCatching { WeatherApiProvider.api.getForecast(city.latitude, city.longitude) }
            if (result.isFailure) {
                delay(RETRY_DELAY_MS)
                result = runCatching { WeatherApiProvider.api.getForecast(city.latitude, city.longitude) }
            }
            result
                .onSuccess { response ->
                    _uiState.value = WeatherUiState(city = city, weather = response)
                    saveWidget(city, response)
                }
                .onFailure { throwable ->
                    _uiState.value = WeatherUiState(
                        city = city,
                        error = throwable.message ?: "天気予報を取得できませんでした",
                    )
                }
        }
        viewModelScope.launch {
            runCatching { WeatherApiProvider.airQualityApi.getAirQuality(city.latitude, city.longitude) }
                .onSuccess { response ->
                    if (_uiState.value.city?.id == city.id) {
                        _airQuality.value = response.current
                    }
                }
        }
        viewModelScope.launch {
            runCatching {
                WeatherApiProvider.api.getForecast(
                    latitude = city.latitude,
                    longitude = city.longitude,
                    forecastDays = 1,
                    pastDays = 7,
                )
            }.onSuccess { response ->
                if (_uiState.value.city?.id == city.id) {
                    _past.value = response.daily
                }
            }
        }
        viewModelScope.launch {
            runCatching { WeatherApiProvider.radarApi.getRadar() }
                .onSuccess { response ->
                    if (_uiState.value.city?.id == city.id) {
                        _radar.value = response
                    }
                }
        }
        val office = jmaOffice(city.admin1)
        if (office != null) {
            viewModelScope.launch {
                runCatching { WeatherApiProvider.jmaApi.getWarnings(office) }
                    .onSuccess { response ->
                        if (_uiState.value.city?.id == city.id) {
                            _jma.value = jmaReport(response, area = city.admin1 ?: "気象庁")
                        }
                    }
            }
        }
    }

    fun refreshWidget() {
        val state = _uiState.value
        val city = state.city ?: return
        val weather = state.weather ?: return
        saveWidget(city, weather)
    }

    fun lastTheme(): Pair<WeatherKind, Boolean>? {
        val kind = preferences.getString("theme_kind", null)
            ?.let { runCatching { WeatherKind.valueOf(it) }.getOrNull() }
            ?: return null
        return kind to preferences.getBoolean("theme_is_day", true)
    }

    private fun saveWidget(city: CityResult, weather: WeatherResponse) {
        val current = weather.current
        val hourly = weather.hourly
        val hourStart = hourly.time.indexOfFirst { it.startsWith(current.time.take(13)) }
            .coerceAtLeast(0)
        val hours = (hourStart until hourStart + 4).mapNotNull { index ->
            val time = hourly.time.getOrNull(index) ?: return@mapNotNull null
            val temp = hourly.temperatures.getOrNull(index) ?: return@mapNotNull null
            "${hourLabel(time)}  ${Units.label(temp)}°"
        }
        val daily = weather.daily
        val days = (0 until 3).mapNotNull { index ->
            val date = daily.time.getOrNull(index) ?: return@mapNotNull null
            val max = daily.maxTemperatures.getOrNull(index) ?: return@mapNotNull null
            val min = daily.minTemperatures.getOrNull(index) ?: return@mapNotNull null
            "${weekdayLabel(date)}  ${Units.label(max)}° / ${Units.label(min)}°"
        }
        val snapshot = WidgetSnapshot(
            city = city.name,
            temperature = Units.label(current.temperature),
            description = weatherDescription(current.weatherCode),
            kind = weatherKind(current.weatherCode).name,
            isDay = current.isDay == 1,
            hours = hours,
            days = days,
        )
        preferences.edit()
            .putString("widget", gson.toJson(snapshot))
            // The theme is kept too, so a fresh start does not flash the light
            // one while the weather is still on its way.
            .putString("theme_kind", snapshot.kind)
            .putBoolean("theme_is_day", snapshot.isDay)
            .apply()
        WeatherWidgetProvider.updateAll(getApplication())
        WeatherWideWidgetProvider.updateAll(getApplication())
    }

    fun loadCurrentLocation() {
        val app = getApplication<Application>()
        if (!DeviceLocation.hasPermission(app)) return
        viewModelScope.launch {
            val location = DeviceLocation.current(app)
            if (location == null) {
                _uiState.value = _uiState.value.copy(error = "現在地を取得できませんでした")
                return@launch
            }
            val name = DeviceLocation.cityName(app, location) ?: "現在地"
            loadWeather(
                CityResult(
                    id = -1,
                    name = name,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    country = null,
                    admin1 = null,
                    population = null,
                ),
            )
        }
    }

    fun toggleFavorite(city: CityResult) {
        val current = _favorites.value
        val updated = if (current.any { it.id == city.id }) {
            current.filterNot { it.id == city.id }
        } else {
            current + city
        }
        _favorites.value = updated
        preferences.edit().putString("favorites", gson.toJson(updated)).apply()
    }

    private fun loadFavorites(): List<CityResult> {
        val json = preferences.getString("favorites", null) ?: return emptyList()
        return runCatching { gson.fromJson(json, Array<CityResult>::class.java)?.toList() }
            .getOrNull()
            .orEmpty()
    }

    // The cities looked at lately, the newest first, a few at most.
    private fun recordRecent(city: CityResult) {
        if (city.id <= 0) return
        val updated = (listOf(city) + _recent.value.filterNot { it.id == city.id }).take(5)
        _recent.value = updated
        preferences.edit().putString("recent", gson.toJson(updated)).apply()
    }

    private fun loadRecent(): List<CityResult> {
        val json = preferences.getString("recent", null) ?: return emptyList()
        return runCatching { gson.fromJson(json, Array<CityResult>::class.java)?.toList() }
            .getOrNull()
            .orEmpty()
    }

    fun retry() {
        _uiState.value.city?.let(::loadWeather)
    }

    fun search(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }
        val searchTerm = romajiMap[trimmed] ?: trimmed
        _isSearching.value = true
        viewModelScope.launch {
            runCatching { geocodingApi.searchCity(searchTerm) }
                .onSuccess { response -> _searchResults.value = response.results.orEmpty() }
                .onFailure { _searchResults.value = emptyList() }
            _isSearching.value = false
        }
    }

    private fun restoreCity(): CityResult? {
        val json = preferences.getString("last_city", null) ?: return null
        return runCatching { gson.fromJson(json, CityResult::class.java) }.getOrNull()
    }

    companion object {
        val CITY_TOKYO = CityResult(
            id = 1850147,
            name = "東京",
            latitude = 35.6895,
            longitude = 139.6917,
            country = "日本",
            admin1 = "東京都",
            population = 8336599,
            countryCode = "JP",
        )

        val popularCities: List<CityResult> = listOf(
            CITY_TOKYO,
            CityResult(id = 1853909, name = "大阪", latitude = 34.6937, longitude = 135.5023, country = "日本", admin1 = "大阪府", population = 2592413, countryCode = "JP"),
            CityResult(id = 1857910, name = "京都", latitude = 35.0116, longitude = 135.7681, country = "日本", admin1 = "京都府", population = 1459640, countryCode = "JP"),
            CityResult(id = 2128295, name = "札幌", latitude = 43.0618, longitude = 141.3545, country = "日本", admin1 = "北海道", population = 1883027, countryCode = "JP"),
            CityResult(id = 1863967, name = "福岡", latitude = 33.5904, longitude = 130.4017, country = "日本", admin1 = "福岡県", population = 1533237, countryCode = "JP"),
            CityResult(id = 1859171, name = "那覇", latitude = 26.2124, longitude = 127.6809, country = "日本", admin1 = "沖縄県", population = 317625, countryCode = "JP"),
            CityResult(id = 2643743, name = "ロンドン", latitude = 51.5074, longitude = -0.1278, country = "イギリス", admin1 = "イングランド", population = 7556900, countryCode = "GB"),
            CityResult(id = 5128581, name = "ニューヨーク", latitude = 40.7128, longitude = -74.0060, country = "アメリカ合衆国", admin1 = "ニューヨーク州", population = 8175133, countryCode = "US"),
        )
    }
}
