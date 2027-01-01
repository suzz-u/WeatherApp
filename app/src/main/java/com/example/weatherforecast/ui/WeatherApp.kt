package com.example.weatherforecast.ui

import android.Manifest
import android.app.Activity as AndroidActivity
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.times
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.example.weatherforecast.AppUpdater
import com.example.weatherforecast.UpdateCheck
import com.example.weatherforecast.BuildConfig
import com.example.weatherforecast.WeatherNotifications
import com.example.weatherforecast.data.AirQualityCurrent
import com.example.weatherforecast.data.CityResult
import com.example.weatherforecast.data.DailyForecast
import com.example.weatherforecast.data.DeviceLocation
import com.example.weatherforecast.data.HourlyForecast
import com.example.weatherforecast.data.JmaReport
import com.example.weatherforecast.data.RadarFrame
import com.example.weatherforecast.data.RadarResponse
import com.example.weatherforecast.data.WeatherResponse
import com.example.weatherforecast.util.TIME_FORMATTER
import com.example.weatherforecast.util.hourLabel
import com.example.weatherforecast.util.localizedTime
import com.example.weatherforecast.util.shortDateLabel
import com.example.weatherforecast.util.weatherDescription
import com.example.weatherforecast.util.weatherKind
import com.example.weatherforecast.util.weekdayLabel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

private val PagePadding = 24.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherApp(weatherViewModel: WeatherViewModel) {
    val uiState by weatherViewModel.uiState.collectAsState()
    val searchResults by weatherViewModel.searchResults.collectAsState()
    val isSearching by weatherViewModel.isSearching.collectAsState()
    val airQuality by weatherViewModel.airQuality.collectAsState()
    val past by weatherViewModel.past.collectAsState()
    val radar by weatherViewModel.radar.collectAsState()
    val favorites by weatherViewModel.favorites.collectAsState()
    val recent by weatherViewModel.recent.collectAsState()
    val jma by weatherViewModel.jma.collectAsState()
    val focusManager = LocalFocusManager.current

    var query by rememberSaveable { mutableStateOf("") }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var settingsOpen by rememberSaveable { mutableStateOf(false) }
    var radarOpen by rememberSaveable { mutableStateOf(false) }

    fun closeSearch() {
        searchOpen = false
        query = ""
        focusManager.clearFocus()
    }

    LaunchedEffect(query) {
        if (query.isBlank()) {
            weatherViewModel.search("")
            return@LaunchedEffect
        }
        delay(350)
        weatherViewModel.search(query)
    }

    BackHandler(enabled = searchOpen) { closeSearch() }
    BackHandler(enabled = settingsOpen) { settingsOpen = false }
    BackHandler(enabled = radarOpen) { radarOpen = false }

    // The widget keeps the unit too, so it reads the same as the app.
    LaunchedEffect(Units.fahrenheit) {
        weatherViewModel.refreshWidget()
    }

    val themeMode = ThemeSetting.mode
    fun dayOf(natural: Boolean): Boolean = when (themeMode) {
        ThemeMode.DAY -> true
        ThemeMode.NIGHT -> false
        ThemeMode.AUTO -> natural
    }

    val current = uiState.weather?.current
    val lastTheme = remember { weatherViewModel.lastTheme() }
    val palette = when {
        current != null -> weatherPalette(
            kind = weatherKind(current.weatherCode),
            isDay = dayOf(current.isDay != 0),
        )
        // After an update the weather has not arrived yet: open in the theme
        // the app was last in, or the phone's own dark screen if there is none.
        lastTheme != null -> weatherPalette(kind = lastTheme.first, isDay = dayOf(lastTheme.second))
        else -> weatherPalette(kind = weatherKind(0), isDay = dayOf(!isSystemInDarkTheme()))
    }
    val background by animateColorAsState(
        targetValue = palette.background,
        animationSpec = tween(durationMillis = THEME_FADE_MS, easing = EaseOut),
        label = "background",
    )
    val context = LocalContext.current
    val view = LocalView.current

    SideEffect {
        val window = (context as? AndroidActivity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !palette.isDark
            isAppearanceLightNavigationBars = !palette.isDark
        }
    }

    val shareForecast = {
        val weather = uiState.weather
        if (weather != null) {
            val text = buildString {
                append(listOfNotNull(uiState.city?.admin1, uiState.city?.name).joinToString(" "))
                append(": ")
                append(weatherNarration(weather, past))
            }
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(sendIntent, "天気を共有"))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            PageHeader(
                city = uiState.city,
                palette = palette,
                searchOpen = searchOpen,
                settingsOpen = settingsOpen,
                refreshing = uiState.isLoading,
                onSearchClick = {
                    if (searchOpen) {
                        closeSearch()
                    } else {
                        settingsOpen = false
                        searchOpen = true
                    }
                },
                onSettingsClick = {
                    if (settingsOpen) {
                        settingsOpen = false
                    } else {
                        closeSearch()
                        settingsOpen = true
                    }
                },
                onShare = shareForecast,
                onRefresh = weatherViewModel::retry,
            )

            PullToRefreshBox(
                isRefreshing = !searchOpen && !settingsOpen && uiState.isLoading,
                onRefresh = { if (!searchOpen && !settingsOpen) weatherViewModel.retry() },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                Crossfade(
                    targetState = when {
                        settingsOpen -> 2
                        searchOpen -> 1
                        else -> 0
                    },
                    animationSpec = tween(durationMillis = SCREEN_FADE_MS, easing = EaseOut),
                    modifier = Modifier
                        .fillMaxSize()
                        .fillMaxWidth(),
                ) { panel ->
                    when (panel) {
                        2 -> SettingsScreen(
                            palette = palette,
                            onClose = { settingsOpen = false },
                        )
                        1 -> SearchScreen(
                            query = query,
                            onQueryChange = { query = it },
                            isSearching = isSearching,
                            results = searchResults,
                            popularCities = WeatherViewModel.popularCities,
                            favorites = favorites,
                            recent = recent,
                            palette = palette,
                            onSelect = { city ->
                                weatherViewModel.loadWeather(city)
                                closeSearch()
                            },
                            onToggleFavorite = weatherViewModel::toggleFavorite,
                            onUseLocation = {
                                weatherViewModel.loadCurrentLocation()
                                closeSearch()
                            },
                        )
                        else -> WeatherBody(
                            uiState = uiState,
                            airQuality = airQuality,
                            past = past,
                            jma = jma,
                            palette = palette,
                            onRetry = weatherViewModel::retry,
                            onOpenRadar = { radarOpen = true },
                        )
                    }
                }
            }
        }

        if (radarOpen) {
            RadarOverlay(
                radar = radar,
                city = uiState.city,
                timezone = uiState.weather?.timezone,
                palette = palette,
                onClose = { radarOpen = false },
                onRetry = weatherViewModel::retry,
            )
        }
    }
}

@Composable
private fun Hairline(palette: WeatherPalette, strong: Boolean = false) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(if (strong) palette.hairline else palette.softHairline),
    )
}

@Composable
private fun SoftHairline(palette: WeatherPalette) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(palette.softHairline),
    )
}

@Composable
private fun PageHeader(
    city: CityResult?,
    palette: WeatherPalette,
    searchOpen: Boolean,
    settingsOpen: Boolean,
    refreshing: Boolean,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onShare: () -> Unit,
    onRefresh: () -> Unit,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding)
                .padding(top = 10.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = listOfNotNull("WEATHER", city?.admin1).joinToString(" · "),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp,
                    color = palette.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = city?.name ?: "都市を選択",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp,
                    color = palette.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                PageIcon(
                    imageVector = if (searchOpen) Icons.Default.Close else Icons.Default.Search,
                    contentDescription = if (searchOpen) "検索を閉じる" else "都市を検索",
                    palette = palette,
                    onClick = onSearchClick,
                )
                Spacer(Modifier.width(8.dp))
                PageIcon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "共有",
                    palette = palette,
                    onClick = onShare,
                )
                Spacer(Modifier.width(8.dp))
                PageIcon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "更新",
                    palette = palette,
                    onClick = onRefresh,
                    spin = refreshing,
                )
                Spacer(Modifier.width(8.dp))
                PageIcon(
                    imageVector = if (settingsOpen) Icons.Default.Close else Icons.Default.Settings,
                    contentDescription = if (settingsOpen) "設定を閉じる" else "設定",
                    palette = palette,
                    onClick = onSettingsClick,
                )
            }
        }
        Hairline(palette, strong = true)
    }
}

@Composable
private fun PageIcon(
    imageVector: ImageVector,
    contentDescription: String,
    palette: WeatherPalette,
    onClick: () -> Unit,
    spin: Boolean = false,
) {
    // The spin only exists while a refresh is running; an idle icon costs nothing.
    val angle = if (spin) {
        val transition = rememberInfiniteTransition(label = "refresh")
        val rotation = transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = SPIN_MS, easing = LinearEasing),
            ),
            label = "angle",
        )
        rotation.value
    } else {
        0f
    }
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .size(44.dp)
            .pressScale(interactionSource, pressedScale = 0.9f)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = palette.text,
            modifier = Modifier
                .size(21.dp)
                .rotate(angle),
        )
    }
}

@Composable
private fun WeatherBody(
    uiState: WeatherUiState,
    airQuality: AirQualityCurrent?,
    past: DailyForecast?,
    jma: JmaReport?,
    palette: WeatherPalette,
    onRetry: () -> Unit,
    onOpenRadar: () -> Unit,
) {
    Crossfade(
        targetState = uiState,
        animationSpec = tween(durationMillis = SCREEN_FADE_MS, easing = EaseOut),
        modifier = Modifier.fillMaxSize(),
    ) { state ->
        val weather = state.weather
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                state.isLoading -> LoadingSkeleton(palette)
                state.error != null -> ErrorState(palette = palette, onRetry = onRetry)
                weather != null -> WeatherContent(
                    weather = weather,
                    airQuality = airQuality,
                    past = past,
                    jma = jma,
                    palette = palette,
                    onOpenRadar = onOpenRadar,
                )
            }
        }
    }
}

@Composable
private fun WeatherContent(
    weather: WeatherResponse,
    airQuality: AirQualityCurrent?,
    past: DailyForecast?,
    jma: JmaReport?,
    palette: WeatherPalette,
    onOpenRadar: () -> Unit,
) {
    val listState = rememberLazyListState()

    LaunchedEffect(weather.latitude, weather.longitude) {
        listState.scrollToItem(0)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item {
            AlertBanner(weather = weather, palette = palette)
        }
        item {
            JmaBanner(jma = jma, palette = palette)
        }
        item {
            TodayHero(weather = weather, past = past, palette = palette)
        }
        item {
            RainNextHour(weather = weather, palette = palette)
        }
        item {
            MetricList(weather = weather, palette = palette)
        }
        item {
            AirQualityCard(airQuality = airQuality, palette = palette)
        }
        item {
            InsightSection(weather = weather, palette = palette)
        }
        item {
            Staircase(weather = weather, palette = palette)
        }
        item {
            TemperatureChart(weather = weather, palette = palette)
        }
        item {
            SunCard(weather = weather, palette = palette)
        }
        item {
            WindCard(weather = weather, palette = palette)
        }
        item {
            RadarCard(palette = palette, onOpen = onOpenRadar)
        }
        item {
            WeekSection(weather = weather, palette = palette)
        }
        item {
            PastSection(past = past, weather = weather, palette = palette)
        }
        item {
            Footer(weather = weather, palette = palette)
        }
    }
}

@Composable
private fun AlertBanner(weather: WeatherResponse, palette: WeatherPalette) {
    val alert = weatherAlert(weather) ?: return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.accent.copy(alpha = 0.16f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding)
                .padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = alert.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = palette.accent,
            )
        }
        Text(
            text = alert.detail,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = palette.text,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding)
                .padding(top = 4.dp, bottom = 12.dp),
        )
    }
}

private data class WeatherAlert(val title: String, val detail: String)

// The official warnings from the Japan Meteorological Agency, for the city's
// prefecture, with the time they were published.
@Composable
private fun JmaBanner(jma: JmaReport?, palette: WeatherPalette) {
    if (jma == null) return
    val reported = jma.reportedAt?.take(16)?.let { localizedTime(it) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.accent.copy(alpha = 0.16f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding)
                .padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (reported != null) "気象庁の警報・注意報 ・ $reported 発表" else "気象庁の警報・注意報",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = palette.accent,
            )
        }
        Text(
            text = jma.names.joinToString("・"),
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.text,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding)
                .padding(top = 4.dp),
        )
        Text(
            text = "${jma.area}に発表されています（気象庁）",
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = palette.muted,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding)
                .padding(top = 2.dp, bottom = 12.dp),
        )
    }
}

// The next hour in four quarter-hour steps, from Open-Meteo's 15-minute
// precipitation, with a word on when the rain starts or stops.
@Composable
private fun RainNextHour(weather: WeatherResponse, palette: WeatherPalette) {
    val minutely = weather.minutely15 ?: return
    val times = minutely.time ?: return
    val values = minutely.precipitation ?: return
    val now = weather.current.time.take(16)
    val start = times.indexOfFirst { it >= now }
    if (start < 0 || start >= times.size) return
    val slots = (start until minOf(start + 4, minOf(times.size, values.size)))
        .map { values[it].coerceAtLeast(0.0) }
    if (slots.isEmpty()) return

    val scale = slots.max().coerceAtLeast(0.2)
    val total = slots.sum()
    val totalText = if (total < 1.0) {
        ((total * 10).roundToInt() / 10.0).toString()
    } else {
        total.roundToInt().toString()
    }
    val firstWet = slots.indexOfFirst { it >= 0.05 }
    val summary = when {
        firstWet < 0 -> "この先1時間は降りません"
        firstWet == 0 -> "いま降っています（1時間で約${totalText}mm）"
        else -> "あと${firstWet * 15}分ほどで降り出しそうです"
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "これから1時間の雨",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                color = palette.muted,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = summary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = palette.muted,
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding)
                .height(50.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            slots.forEachIndexed { index, value ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    val wet = value >= 0.05
                    val barHeight = (28.dp * (value / scale).toFloat())
                        .coerceAtLeast(if (wet) 4.dp else 0.dp)
                    Box(
                        modifier = Modifier
                            .width(20.dp)
                            .height(barHeight)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (wet) palette.accent else Color.Transparent),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (index == 0) "いま" else "${index * 15}分",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.muted,
                    )
                }
            }
        }
    }
}

private fun weatherAlert(weather: WeatherResponse): WeatherAlert? {
    val hourly = weather.hourly
    val start = hourly.time.indexOfFirst {
        it.startsWith(weather.current.time.take(13))
    }.coerceAtLeast(0)
    val end = minOf(start + 12, hourly.time.size)
    val maxPrecipitation = (start until end)
        .maxOfOrNull { hourly.precipitationProbability.getOrNull(it) ?: 0 } ?: 0
    val maxWind = (start until end)
        .maxOfOrNull { hourly.windSpeeds?.getOrNull(it) ?: 0.0 } ?: 0.0
    val maxTemperature = weather.daily.maxTemperatures.firstOrNull() ?: 0.0
    val minTemperature = weather.daily.minTemperatures.firstOrNull() ?: 0.0
    val maxUv = weather.daily.uvIndexMax?.firstOrNull() ?: 0.0

    return when {
        maxPrecipitation >= 80 -> WeatherAlert(
            title = "大雨のおそれ",
            detail = "今後12時間の降水確率が${maxPrecipitation}%まで上がります。外出時は雨具を。",
        )
        maxWind >= 50 -> WeatherAlert(
            title = "強風注意",
            detail = "風速が最大${maxWind.roundToInt()} km/hに達します。飛ばされやすい物に注意。",
        )
        maxUv >= 8 -> WeatherAlert(
            title = "UV対策を",
            detail = "UV指数が最大${maxUv.roundToInt()}まで上がります。日焼け対策を。",
        )
        maxTemperature >= 35 -> WeatherAlert(
            title = "熱中症警戒",
            detail = "最高${Units.label(maxTemperature)}°の猛暑です。水分補給と日陰の利用を。",
        )
        minTemperature <= -5 -> WeatherAlert(
            title = "路面凍結に注意",
            detail = "最低${Units.label(minTemperature)}°まで冷え込みます。滑りやすい路面に注意。",
        )
        else -> null
    }
}

private fun pressureTrend(weather: WeatherResponse): String {
    val hourly = weather.hourly
    val start = hourly.time.indexOfFirst {
        it.startsWith(weather.current.time.take(13))
    }.coerceAtLeast(0)
    val now = hourly.pressures?.getOrNull(start) ?: return ""
    val before = hourly.pressures?.getOrNull(start - 3)
        ?: hourly.pressures?.getOrNull(0)
        ?: return ""

    return when {
        now > before + 0.5 -> " ↑"
        now < before - 0.5 -> " ↓"
        else -> ""
    }
}

private fun sunsetValue(weather: WeatherResponse): String {
    val sunsetText = weather.daily.sunset.firstOrNull() ?: return "--"
    val sunset = parseIsoTime(sunsetText) ?: return localizedTime(sunsetText)
    val now = parseIsoTime(weather.current.time) ?: return localizedTime(sunsetText)
    val minutes = Duration.between(now, sunset).toMinutes()
    if (minutes <= 0) return localizedTime(sunsetText)

    val hours = minutes / 60
    val remainder = minutes % 60
    val countdown = if (hours > 0) "${hours}時間${remainder}分" else "${remainder}分"
    return "${localizedTime(sunsetText)}（あと$countdown）"
}

@Composable
private fun TodayHero(
    weather: WeatherResponse,
    past: DailyForecast?,
    palette: WeatherPalette,
) {
    val current = weather.current
    val haptics = LocalHapticFeedback.current
    val unitInteraction = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(30.dp))
        WeatherIcon(
            kind = weatherKind(current.weatherCode),
            isDay = current.isDay == 1,
            modifier = Modifier.size(108.dp),
            cloudColor = palette.cloud,
            accentColor = palette.accent,
            precipitationColor = palette.accent,
            animated = true,
        )
        Spacer(Modifier.height(24.dp))
        Hairline(palette, strong = true)
        Spacer(Modifier.height(18.dp))
        Text(
            text = weatherNarration(weather, past),
            fontSize = 23.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.3).sp,
            color = palette.text,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding),
        )
        Spacer(Modifier.height(22.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = temperatureText(current.temperature, palette),
                fontSize = 104.sp,
                lineHeight = 104.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-7).sp,
                color = palette.text,
            )
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(14.dp)
                            .height(1.dp)
                            .background(palette.softHairline),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = localizedTime(current.time),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.muted,
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .width(14.dp)
                            .height(1.dp)
                            .background(palette.softHairline),
                    )
                }
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .sizeIn(minWidth = 44.dp, minHeight = 36.dp)
                        .pressScale(unitInteraction, pressedScale = 0.95f)
                        .clip(CircleShape)
                        .border(1.dp, palette.accent.copy(alpha = 0.45f), CircleShape)
                        .clickable(
                            interactionSource = unitInteraction,
                            indication = LocalIndication.current,
                            onClickLabel = "温度の単位を切り替える",
                            role = Role.Button,
                        ) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            Units.toggle()
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (Units.fahrenheit) "°F" else "°C",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = palette.accent,
                    )
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

private fun temperatureText(temperature: Double, palette: WeatherPalette): AnnotatedString =
    buildAnnotatedString {
        val degrees = Units.degrees(temperature)
        // Below zero the figure turns to the theme's blue and takes a proper
        // minus, so the cold reads before the number is read.
        withStyle(
            SpanStyle(color = if (degrees < 0) palette.accent else palette.text),
        ) {
            append(Units.label(degrees))
        }
        // The degree rides at the top of the figure, as a superscript, instead
        // of hanging on the baseline like a full stop. The shift counts from
        // the paragraph's 104sp, not the degree's own 40sp, so 0.44 puts its
        // top just under the top of the figure.
        withStyle(SpanStyle(fontSize = 40.sp, color = palette.muted, baselineShift = BaselineShift(0.44f))) {
            append("°")
        }
    }

private fun weatherNarration(weather: WeatherResponse, past: DailyForecast?): String {
    val current = weather.current
    val hourly = weather.hourly
    val start = hourly.time.indexOfFirst { it.startsWith(current.time.take(13)) }
        .coerceAtLeast(0)
    val laterPrecipitation = (start until minOf(start + 12, hourly.time.size))
        .maxOfOrNull { hourly.precipitationProbability.getOrNull(it) ?: 0 } ?: 0
    val todayMax = weather.daily.maxTemperatures.firstOrNull()
    val todayMin = weather.daily.minTemperatures.firstOrNull()
    val highText = todayMax?.let { "${Units.label(it)}°" } ?: "--"
    val lowText = todayMin?.let { "${Units.label(it)}°" } ?: "--"

    val todayKey = weather.current.time.take(10)
    val todayIndex = past?.time?.indexOfFirst { it == todayKey } ?: -1
    val yesterdayMax = past?.maxTemperatures?.getOrNull(todayIndex - 1)
    val differenceText = if (todayMax != null && yesterdayMax != null) {
        val difference = Units.delta(todayMax - yesterdayMax)
        when {
            difference > 0 -> "（昨日より+${difference}°）"
            difference < 0 -> "（昨日より${Units.label(difference)}°）"
            else -> "（昨日と同じ）"
        }
    } else {
        ""
    }

    val head = "今日は${weatherDescription(current.weatherCode)}、最高${highText}${differenceText}、最低${lowText}。"
    val tail = when {
        laterPrecipitation >= 50 -> "午後は雨の可能性が上がります。傘があると安心です。"
        current.temperature >= 25 -> "暑くなりそうです。こまめな水分補給を。"
        current.temperature <= 5 -> "冷え込みます。暖かくしてお出かけください。"
        else -> "穏やかな一日になりそうです。"
    }
    return head + tail
}

private data class Metric(
    val glyph: MetricGlyph,
    val value: String,
    val label: String,
)

@Composable
private fun MetricList(weather: WeatherResponse, palette: WeatherPalette) {
    val current = weather.current
    val todayMax = weather.daily.maxTemperatures.firstOrNull()
    val todayMin = weather.daily.minTemperatures.firstOrNull()
    val todayUv = weather.daily.uvIndexMax?.firstOrNull()

    val highText = todayMax?.let { "${Units.label(it)}°" } ?: "--"
    val lowText = todayMin?.let { "${Units.label(it)}°" } ?: "--"

    val metrics = listOf(
        Metric(
            glyph = MetricGlyph.SUN,
            value = "$highText / $lowText",
            label = "最高 / 最低",
        ),
        Metric(
            glyph = MetricGlyph.THERMOMETER,
            value = "${Units.label(current.apparentTemperature)}°",
            label = "体感温度",
        ),
        Metric(
            glyph = MetricGlyph.HUMIDITY,
            value = "${current.humidity}%",
            label = "湿度",
        ),
        Metric(
            glyph = MetricGlyph.RAIN,
            value = "${current.precipitation} mm",
            label = "降水",
        ),
        Metric(
            glyph = MetricGlyph.WIND,
            value = "${current.windSpeed.roundToInt()} km/h",
            label = "風速",
        ),
        Metric(
            glyph = MetricGlyph.GAUGE,
            value = "${current.pressureMsl.roundToInt()} hPa${pressureTrend(weather)}",
            label = "気圧",
        ),
        Metric(
            glyph = MetricGlyph.CLOUD,
            value = "${current.cloudCover}%",
            label = "雲量",
        ),
        Metric(
            glyph = MetricGlyph.SUN,
            value = todayUv?.let { "${it.roundToInt()}" } ?: "--",
            label = "UV指数",
        ),
        Metric(
            glyph = MetricGlyph.CLOCK,
            value = weather.daily.sunrise.firstOrNull()?.let(::localizedTime) ?: "--",
            label = "日の出",
        ),
        Metric(
            glyph = MetricGlyph.CLOCK,
            value = sunsetValue(weather),
            label = "日の入り",
        ),
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        metrics.forEach { metric ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PagePadding, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MetricIcon(
                    glyph = metric.glyph,
                    color = palette.text,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(16.dp))
                Text(
                    text = metric.value,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = metric.label,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = palette.muted,
                    maxLines = 1,
                )
            }
            SoftHairline(palette)
        }
    }
}

@Composable
private fun AirQualityCard(airQuality: AirQualityCurrent?, palette: WeatherPalette) {
    val aqi = airQuality?.europeanAqi ?: return
    val fraction = (aqi / 100.0).toFloat().coerceIn(0f, 1f)

    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(26.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "空気",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                color = palette.muted,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "AQI",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.0.sp,
                color = palette.muted,
            )
        }
        Spacer(Modifier.height(10.dp))
        Hairline(palette, strong = true)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding, vertical = 16.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = "${aqi.roundToInt()}",
                fontSize = 84.sp,
                lineHeight = 84.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-5).sp,
                color = palette.text,
            )
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = aqiLevel(aqi),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.accent,
                )
                Text(
                    text = "PM2.5 ${airQuality.pm25?.roundToInt() ?: "--"} µg/m³",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.muted,
                )
                Text(
                    text = "PM10 ${airQuality.pm10?.roundToInt() ?: "--"} µg/m³",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.muted,
                )
            }
        }
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding)
                .height(10.dp)
                .clip(CircleShape),
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                aqiBands(palette).forEach { band ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(band),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .offset(x = (maxWidth * fraction - 6.dp).coerceIn(0.dp, maxWidth - 12.dp))
                    .size(12.dp)
                    .background(palette.background, CircleShape)
                    .border(2.dp, palette.accent, CircleShape),
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

private fun aqiBands(palette: WeatherPalette): List<Color> = listOf(
    palette.steps[0],
    palette.steps[1],
    palette.steps[2],
    palette.steps[3],
    palette.accent,
)

private fun aqiLevel(aqi: Double): String = when {
    aqi <= 20 -> "良い"
    aqi <= 40 -> "普通"
    aqi <= 60 -> "やや悪い"
    aqi <= 80 -> "悪い"
    aqi <= 100 -> "非常に悪い"
    else -> "危険"
}

@Composable
private fun InsightSection(weather: WeatherResponse, palette: WeatherPalette) {
    var selectedName by rememberSaveable { mutableStateOf(Activity.DOG_WALK.name) }
    val selected = Activity.entries.firstOrNull { it.name == selectedName } ?: Activity.DOG_WALK
    val haptics = LocalHapticFeedback.current
    val hourly = weather.hourly
    val startIndex = hourly.time.indexOfFirst {
        it.startsWith(weather.current.time.take(13))
    }.coerceAtLeast(0)
    val advice = adviseActivity(
        activity = selected,
        hourly = hourly,
        startIndex = startIndex,
        sunrise = parseIsoTime(weather.daily.sunrise.firstOrNull()),
        sunset = parseIsoTime(weather.daily.sunset.firstOrNull()),
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(26.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "シーン別アドバイス",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                color = palette.muted,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "今日",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.0.sp,
                color = palette.muted,
            )
        }
        Spacer(Modifier.height(6.dp))
        Hairline(palette, strong = true)

        // 12dp between the six names lets ハイキング fit instead of being cut
        // off at the screen edge on a 411dp wide phone.
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = PagePadding),
            modifier = Modifier.padding(vertical = 14.dp),
        ) {
            items(items = Activity.entries) { activity ->
                val isSelected = activity == selected
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .width(IntrinsicSize.Max)
                        .sizeIn(minHeight = 44.dp)
                        .clickable(role = Role.Tab) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedName = activity.name
                        },
                ) {
                    Text(
                        text = activity.label,
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) palette.accent else palette.muted,
                    )
                    Spacer(Modifier.height(5.dp))
                    // As wide as the label, so the mark underlines the word
                    // it belongs to instead of sitting off to one side.
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(if (isSelected) palette.accent else Color.Transparent),
                    )
                }
            }
        }

        if (advice != null) {
            Box(
                modifier = Modifier
                    .padding(horizontal = PagePadding)
                    .size(76.dp)
                    .background(palette.accent, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                ClockIcon(
                    color = palette.background,
                    modifier = Modifier.size(32.dp),
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = "${advice.startHour}時〜${advice.endHour}時 · ${advice.activity.label}に最適",
                fontSize = 22.sp,
                lineHeight = 29.sp,
                fontWeight = FontWeight.Bold,
                color = palette.text,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PagePadding),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "気温 ${Units.label(advice.temperature)}° ・ 降水 ${advice.precipitation}% ・ 風 ${advice.windSpeed} km/h ・ ${advice.score}点",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = palette.muted,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PagePadding),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = advice.tip,
                fontSize = 12.sp,
                color = palette.muted,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PagePadding),
            )
            Spacer(Modifier.height(18.dp))
            Hairline(palette)
        }
    }
}

@Composable
private fun Staircase(weather: WeatherResponse, palette: WeatherPalette) {
    val hourly = weather.hourly
    val start = hourly.time.indexOfFirst {
        it.startsWith(weather.current.time.take(13))
    }.coerceAtLeast(0)
    val metric = HourlyMetric.size

    // The hours on show and how cold and warm they are: the steps are spread
    // over the day's own range, so even a mild day draws a readable stair.
    val temperatures = (start until start + 24).mapNotNull { hourly.temperatures.getOrNull(it) }
    val coldest = temperatures.minOrNull() ?: 0.0
    val warmest = temperatures.maxOrNull() ?: 1.0
    val span = (warmest - coldest).coerceAtLeast(1.0)
    // Where the zero sits on the scale: zero degrees by temperature (when it
    // falls inside the day's range), the halfway mark by chance of rain.
    val markerFraction = when (metric) {
        HourlySize.TEMPERATURE ->
            if (coldest <= 0.0 && warmest >= 0.0) {
                0.24f + 0.72f * ((0.0 - coldest) / span).toFloat()
            } else {
                null
            }
        HourlySize.RAIN -> 0.5f
    }
    val markerLabel = when (metric) {
        HourlySize.TEMPERATURE -> "0°"
        HourlySize.RAIN -> "50%"
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(24.dp))
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PagePadding),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "時間ごと",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                    color = palette.muted,
                )
                Spacer(Modifier.weight(1f))
                HourlySizeToggle(palette)
            }
            if (markerFraction != null) {
                Text(
                    text = markerLabel,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = palette.muted,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = maxWidth * markerFraction + 4.dp, y = (-10).dp),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Hairline(palette, strong = true)

        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // 24 hours, as the heading says, not the 8 the list used to draw.
                repeat(24) { offset ->
                    val index = start + offset
                    val time = hourly.time.getOrNull(index)
                    if (time != null) {
                        val temperature = hourly.temperatures.getOrNull(index) ?: 0.0
                        val probability = hourly.precipitationProbability.getOrNull(index) ?: 0
                        val temperatureFraction = (
                            0.24f + 0.72f * ((temperature - coldest) / span).toFloat()
                            ).coerceIn(0f, 1f)
                        val rainFraction = (probability / 100f).coerceIn(0f, 1f)
                        StaircaseRow(
                            offset = offset,
                            time = time,
                            temperature = temperature,
                            probability = probability,
                            temperatureFraction = temperatureFraction,
                            rainFraction = rainFraction,
                            mode = metric,
                            code = hourly.weatherCodes.getOrNull(index) ?: 0,
                            isNow = offset == 0,
                            isDay = if (offset == 0) weather.current.isDay == 1 else isDayHour(time),
                            palette = palette,
                        )
                        SoftHairline(palette)
                    }
                }
            }
            val marker = markerFraction
            if (marker != null) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val x = size.width * marker
                    drawLine(
                        color = palette.muted.copy(alpha = 0.45f),
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            intervals = floatArrayOf(5.dp.toPx(), 5.dp.toPx()),
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun HourlySizeToggle(palette: WeatherPalette, modifier: Modifier = Modifier) {
    val haptics = LocalHapticFeedback.current
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        HourlySizeOption(
            label = "気温",
            selected = HourlyMetric.size == HourlySize.TEMPERATURE,
            palette = palette,
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                HourlyMetric.select(HourlySize.TEMPERATURE)
            },
        )
        Spacer(Modifier.width(14.dp))
        HourlySizeOption(
            label = "降水確率",
            selected = HourlyMetric.size == HourlySize.RAIN,
            palette = palette,
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                HourlyMetric.select(HourlySize.RAIN)
            },
        )
    }
}

@Composable
private fun HourlySizeOption(
    label: String,
    selected: Boolean,
    palette: WeatherPalette,
    onClickLabel: String = "時間ごとの大きさを${label}にする",
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .width(IntrinsicSize.Max)
            .sizeIn(minHeight = 36.dp)
            .clickable(role = Role.Tab, onClickLabel = onClickLabel) { onClick() },
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) palette.accent else palette.muted,
        )
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(if (selected) palette.accent else Color.Transparent),
        )
    }
}

@Composable
private fun StaircaseRow(
    offset: Int,
    time: String,
    temperature: Double,
    probability: Int,
    temperatureFraction: Float,
    rainFraction: Float,
    mode: HourlySize,
    code: Int,
    isNow: Boolean,
    isDay: Boolean,
    palette: WeatherPalette,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
    ) {
        val sizeFraction = if (mode == HourlySize.RAIN) rainFraction else temperatureFraction
        // The bar deepens toward its end: a warm hour runs into a deeper step
        // colour, a wet hour into a stronger blue.
        val bandColor = if (mode == HourlySize.RAIN) {
            palette.accent
        } else {
            val band = (temperatureFraction * palette.steps.size)
                .toInt()
                .coerceIn(0, palette.steps.size - 1)
            palette.steps[band]
        }
        val barBrush = Brush.horizontalGradient(
            colors = listOf(
                bandColor.copy(alpha = 0.30f),
                bandColor.copy(alpha = 0.85f),
            ),
        )
        // A pill that grows from the left edge: as long as the hour's value,
        // with a fully rounded end so the chart reads soft instead of blocky.
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = (-16).dp)
                .width(maxWidth * sizeFraction)
                .height(36.dp)
                .clip(RoundedCornerShape(topEnd = 18.dp, bottomEnd = 18.dp))
                .background(barBrush),
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = PagePadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // A fixed time slot keeps the icon in the same column for 今, 9時 and 10時.
            Text(
                text = if (isNow) "今" else hourLabel(time),
                fontSize = 12.sp,
                fontWeight = if (isNow) FontWeight.Bold else FontWeight.Medium,
                color = if (isNow) palette.accent else palette.muted,
                modifier = Modifier.width(38.dp),
            )
            Spacer(Modifier.width(14.dp))
            WeatherIcon(
                kind = weatherKind(code),
                isDay = isDay,
                modifier = Modifier.size(24.dp),
                cloudColor = palette.cloud,
                accentColor = palette.accent,
                precipitationColor = palette.accent,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "${probability}%",
                fontSize = 11.sp,
                color = palette.muted,
                textAlign = TextAlign.End,
                modifier = Modifier.width(34.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${Units.label(temperature)}°",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = if (temperature < 0) palette.accent else palette.text,
                textAlign = TextAlign.End,
                modifier = Modifier.width(50.dp),
            )
        }
    }
}

@Composable
private fun TemperatureChart(weather: WeatherResponse, palette: WeatherPalette) {
    val hourly = weather.hourly
    val start = hourly.time.indexOfFirst {
        it.startsWith(weather.current.time.take(13))
    }.coerceAtLeast(0)
    // The hours are kept beside their temperatures, so the rain bars stay under
    // the hour they belong to even when one temperature is missing.
    val hours = (start until minOf(start + 24, hourly.time.size))
        .filter { hourly.temperatures.getOrNull(it) != null }
    val values = hours.mapNotNull { hourly.temperatures.getOrNull(it) }

    if (values.size < 2) return

    val lowest = values.minOrNull() ?: 0.0
    val highest = values.maxOrNull() ?: 1.0

    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(26.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "気温の推移",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                color = palette.muted,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "24時間",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.0.sp,
                color = palette.muted,
            )
        }
        Spacer(Modifier.height(10.dp))
        Hairline(palette, strong = true)

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding)
                .padding(top = 16.dp, bottom = 6.dp)
                .height(92.dp),
        ) {
            // The first and last dot's edge, not its centre, sits on the text
            // margin, so the line starts where the labels below it start.
            val insetX = 3.4.dp.toPx()
            val insetY = 6.dp.toPx()
            val span = (highest - lowest).coerceAtLeast(1.0)
            val stepX = (size.width - insetX * 2) / (values.size - 1)

            fun pointAt(index: Int): Offset {
                val fraction = ((values[index] - lowest) / span).toFloat()
                return Offset(
                    x = insetX + stepX * index,
                    y = size.height - insetY - fraction * (size.height - insetY * 2),
                )
            }

            val area = Path().apply {
                moveTo(pointAt(0).x, size.height)
                values.indices.forEach { index ->
                    val point = pointAt(index)
                    lineTo(point.x, point.y)
                }
                lineTo(pointAt(values.lastIndex).x, size.height)
                close()
            }
            drawPath(
                path = area,
                brush = Brush.verticalGradient(
                    colors = listOf(palette.accent.copy(alpha = 0.18f), Color.Transparent),
                ),
            )

            values.indices.forEach { index ->
                val probability = hourly.precipitationProbability.getOrNull(hours[index]) ?: 0
                if (probability > 0) {
                    val barHeight = size.height * 0.16f * (probability / 100f)
                    drawRect(
                        color = palette.accent.copy(alpha = 0.22f),
                        topLeft = Offset(
                            pointAt(index).x - 1.dp.toPx(),
                            size.height - barHeight,
                        ),
                        size = Size(2.dp.toPx(), barHeight),
                    )
                }
            }

            val line = Path()
            values.indices.forEach { index ->
                val point = pointAt(index)
                if (index == 0) line.moveTo(point.x, point.y) else line.lineTo(point.x, point.y)
            }
            drawPath(
                path = line,
                color = palette.accent,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )

            values.indices.filter { it % 3 == 0 }.forEach { index ->
                drawCircle(
                    color = palette.background,
                    radius = 3.4.dp.toPx(),
                    center = pointAt(index),
                )
                drawCircle(
                    color = palette.accent,
                    radius = 2.4.dp.toPx(),
                    center = pointAt(index),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding),
        ) {
            Text(
                text = "今 ${Units.label(values.first())}°",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = palette.muted,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "最高 ${Units.label(highest)}°",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = palette.muted,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "最低 ${Units.label(lowest)}°",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = palette.muted,
            )
        }
    }
}

@Composable
private fun SunCard(weather: WeatherResponse, palette: WeatherPalette) {
    val sunriseText = weather.daily.sunrise.firstOrNull() ?: return
    val sunsetText = weather.daily.sunset.firstOrNull() ?: return
    val sunrise = parseIsoTime(sunriseText) ?: return
    val sunset = parseIsoTime(sunsetText) ?: return
    val now = parseIsoTime(weather.current.time) ?: sunrise

    val totalMinutes = Duration.between(sunrise, sunset).toMinutes().coerceAtLeast(1L)
    val elapsedMinutes = Duration.between(sunrise, now).toMinutes().coerceIn(0L, totalMinutes)
    val progress = elapsedMinutes.toFloat() / totalMinutes.toFloat()

    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(26.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "太陽",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                color = palette.muted,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "日の出 / 日の入り",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.0.sp,
                color = palette.muted,
            )
        }
        Spacer(Modifier.height(10.dp))
        Hairline(palette, strong = true)

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding)
                .padding(top = 18.dp)
                .height(96.dp),
        ) {
            // The arc is as wide as the row's text, so its ends and the
            // horizon line up with the 日の出 and 日の入り labels above.
            val track = 2.dp.toPx()
            val radiusX = size.width / 2f - track / 2f
            val radiusY = size.height - 16.dp.toPx()
            val centerX = size.width / 2f
            val horizonY = size.height - 2.dp.toPx()
            val topLeft = Offset(centerX - radiusX, horizonY - radiusY)
            val arcSize = Size(radiusX * 2f, radiusY * 2f)

            drawArc(
                color = palette.hairline,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )
            if (progress > 0f) {
                drawArc(
                    color = palette.accent,
                    startAngle = 180f,
                    sweepAngle = 180f * progress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                )
            }
            drawLine(
                color = palette.hairline,
                start = Offset(centerX - radiusX, horizonY),
                end = Offset(centerX + radiusX, horizonY),
                strokeWidth = 1.dp.toPx(),
            )

            val angle = (180f + 180f * progress) * PI.toFloat() / 180f
            val sunX = centerX + radiusX * cos(angle)
            val sunY = horizonY + radiusY * sin(angle)
            drawCircle(
                color = palette.accent,
                radius = 5.dp.toPx(),
                center = Offset(sunX, sunY),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding)
                .padding(top = 12.dp, bottom = 24.dp),
        ) {
            SunLabel(
                label = "日の出",
                value = localizedTime(sunriseText),
                alignment = Alignment.Start,
                palette = palette,
                modifier = Modifier.weight(1f),
            )
            SunLabel(
                label = "昼の長さ",
                value = formatDayLength(totalMinutes),
                alignment = Alignment.CenterHorizontally,
                palette = palette,
                modifier = Modifier.weight(1f),
            )
            SunLabel(
                label = "日の入り",
                value = localizedTime(sunsetText),
                alignment = Alignment.End,
                palette = palette,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SunLabel(
    label: String,
    value: String,
    alignment: Alignment.Horizontal,
    palette: WeatherPalette,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = alignment) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = palette.muted,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.text,
        )
    }
}

private fun formatDayLength(minutes: Long): String {
    val hours = minutes / 60
    val remainder = minutes % 60
    return "${hours}時間${remainder}分"
}

@Composable
private fun WindCard(weather: WeatherResponse, palette: WeatherPalette) {
    val current = weather.current

    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(26.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "風",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                color = palette.muted,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "現在",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.0.sp,
                color = palette.muted,
            )
        }
        Spacer(Modifier.height(10.dp))
        Hairline(palette, strong = true)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding)
                .padding(top = 16.dp, bottom = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(96.dp),
                contentAlignment = Alignment.Center,
            ) {
                WindCompass(
                    direction = current.windDirection,
                    palette = palette,
                    modifier = Modifier.fillMaxSize(),
                )
                CompassLetter(
                    text = "N",
                    palette = palette,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 3.dp),
                )
                CompassLetter(
                    text = "E",
                    palette = palette,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 3.dp),
                )
                CompassLetter(
                    text = "S",
                    palette = palette,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 3.dp),
                )
                CompassLetter(
                    text = "W",
                    palette = palette,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 3.dp),
                )
            }
            Spacer(Modifier.width(20.dp))
            Column {
                Text(
                    text = "${windDirectionLabel(current.windDirection)}の風",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.text,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "風速 ${current.windSpeed.roundToInt()} km/h",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.muted,
                )
                Text(
                    text = "突風 ${current.windGusts.roundToInt()} km/h",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.muted,
                )
            }
        }
    }
}

@Composable
private fun WindCompass(direction: Double, palette: WeatherPalette, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        drawCircle(
            color = palette.softHairline,
            radius = radius * 0.98f,
            center = center,
            style = Stroke(width = 1.dp.toPx()),
        )

        for (index in 0 until 8) {
            val angle = index * PI / 4.0
            val cardinal = index % 2 == 0
            val start = radius * (if (cardinal) 0.78f else 0.86f)
            val end = radius * 0.94f
            drawLine(
                color = if (cardinal) palette.hairline else palette.softHairline,
                start = Offset(
                    center.x + cos(angle).toFloat() * start,
                    center.y + sin(angle).toFloat() * start,
                ),
                end = Offset(
                    center.x + cos(angle).toFloat() * end,
                    center.y + sin(angle).toFloat() * end,
                ),
                strokeWidth = (if (cardinal) 1.4f else 1f).dp.toPx(),
                cap = StrokeCap.Round,
            )
        }

        val rad = direction * PI / 180.0
        val dx = sin(rad).toFloat()
        val dy = -cos(rad).toFloat()
        // The needle stops short of the rim so its head clears the letter.
        val tip = Offset(center.x + dx * radius * 0.52f, center.y + dy * radius * 0.52f)
        drawLine(
            color = palette.accent,
            start = center,
            end = tip,
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round,
        )

        val perpendicular = Offset(-dy, dx)
        val head = 8.dp.toPx()
        val base = Offset(tip.x - dx * head, tip.y - dy * head)
        val arrow = Path().apply {
            moveTo(tip.x, tip.y)
            lineTo(
                base.x + perpendicular.x * head * 0.55f,
                base.y + perpendicular.y * head * 0.55f,
            )
            lineTo(
                base.x - perpendicular.x * head * 0.55f,
                base.y - perpendicular.y * head * 0.55f,
            )
            close()
        }
        drawPath(path = arrow, color = palette.accent)
        drawCircle(color = palette.accent, radius = 3.dp.toPx(), center = center)
    }
}

// Every letter sits in the same square, so N, E, S and W are the same
// distance from the centre even though the glyphs are not the same width.
@Composable
private fun CompassLetter(text: String, palette: WeatherPalette, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = palette.muted.copy(alpha = 0.75f),
        )
    }
}

private fun windDirectionLabel(degrees: Double): String {
    val labels = listOf("北", "北東", "東", "南東", "南", "南西", "西", "北西")
    val normalized = ((degrees % 360.0) + 360.0) % 360.0
    return labels[(((normalized + 22.5) / 45.0).toInt()) % 8]
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PastSection(
    past: DailyForecast?,
    weather: WeatherResponse,
    palette: WeatherPalette,
) {
    if (past == null) return
    val todayKey = weather.current.time.take(10)
    val indices = past.time.indices
        .filter { past.time[it] < todayKey }
        .takeLast(7)
        .reversed()
    if (indices.isEmpty()) return

    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(26.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "過去7日間",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                color = palette.muted,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "最高 / 最低",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.0.sp,
                color = palette.muted,
            )
        }
        Spacer(Modifier.height(10.dp))
        Hairline(palette, strong = true)

        indices.forEach { index ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PagePadding, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.width(54.dp)) {
                    Text(
                        text = weekdayLabel(past.time[index]),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.text,
                    )
                    Text(
                        text = shortDateLabel(past.time[index]),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.muted,
                    )
                }
                WeatherIcon(
                    kind = weatherKind(past.weatherCodes.getOrNull(index) ?: 0),
                    isDay = true,
                    modifier = Modifier.size(22.dp),
                    cloudColor = palette.cloud,
                    accentColor = palette.accent,
                    precipitationColor = palette.accent,
                )
                Spacer(Modifier.width(14.dp))
                Text(
                    text = weatherDescription(past.weatherCodes.getOrNull(index) ?: 0),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.muted,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${Units.label(past.maxTemperatures.getOrNull(index) ?: 0.0)}° / ${Units.label(past.minTemperatures.getOrNull(index) ?: 0.0)}°",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.text,
                )
            }
            SoftHairline(palette)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RadarCard(palette: WeatherPalette, onOpen: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(26.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "雨雲レーダー",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                color = palette.muted,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "2時間",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.0.sp,
                color = palette.muted,
            )
        }
        Spacer(Modifier.height(10.dp))
        Hairline(palette, strong = true)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpen)
                .padding(horizontal = PagePadding, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "雨雲の動きを見る",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.text,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "開く",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                color = palette.accent,
            )
        }
    }
}

@Composable
private fun RadarOverlay(
    radar: RadarResponse?,
    city: CityResult?,
    timezone: String?,
    palette: WeatherPalette,
    onClose: () -> Unit,
    onRetry: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PagePadding)
                    .padding(top = 10.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "雨雲レーダー",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp,
                        color = palette.muted,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = city?.name ?: "現在地",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.2).sp,
                        color = palette.text,
                    )
                }
                PageIcon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "レーダーを閉じる",
                    palette = palette,
                    onClick = onClose,
                )
            }
            Hairline(palette, strong = true)

            Spacer(Modifier.height(16.dp))
            if (radar != null && city != null) {
                RadarView(
                    radar = radar,
                    city = city,
                    timezone = timezone,
                    palette = palette,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                )
            } else {
                Text(
                    text = "レーダーを取得できませんでした",
                    fontSize = 13.sp,
                    color = palette.muted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = PagePadding),
                )
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .padding(horizontal = PagePadding)
                        .sizeIn(minHeight = 44.dp)
                        .clip(CircleShape)
                        .border(1.dp, palette.accent.copy(alpha = 0.6f), CircleShape)
                        .clickable(
                            role = Role.Button,
                            onClickLabel = "レーダーを取得し直す",
                            onClick = onRetry,
                        )
                        .padding(horizontal = 26.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "再試行",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accent,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

private const val RADAR_MIN_ZOOM = 5
private const val RADAR_MAX_ZOOM = 13

// RainViewer's radar tiles stop at zoom 7.
private const val RADAR_TILE_MAX_ZOOM = 7

// Universal Blue, the radar's own colours, at the steps the legend shows.
private val RADAR_LEGEND = listOf(
    Color(0xFF88DDEE),
    Color(0xFF0091CA),
    Color(0xFFFFE000),
    Color(0xFFFF9500),
    Color(0xFFC10000),
)

@Composable
private fun RadarView(
    radar: RadarResponse,
    city: CityResult,
    timezone: String?,
    palette: WeatherPalette,
    modifier: Modifier = Modifier,
) {
    val frames: List<RadarFrame> = (radar.radar?.past.orEmpty() + radar.radar?.nowcast.orEmpty())
        .filter { it.path != null }
    if (frames.isEmpty()) return

    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var zoom by rememberSaveable { mutableStateOf(7) }
    var index by remember(frames) { mutableStateOf(frames.lastIndex) }
    var playing by remember(frames) { mutableStateOf(true) }

    // RainViewer draws no radar past zoom 7, so the radar stays there while
    // the map zooms on and the radar tiles are drawn larger over it.
    val radarZoom = minOf(zoom, RADAR_TILE_MAX_ZOOM)
    val tileScale = 1 shl (zoom - radarZoom)
    var loaded by remember(index, zoom) { mutableStateOf(0) }

    val nowSeconds = remember(frames) { Instant.now().epochSecond }
    val nowIndex = remember(frames) {
        frames.indexOfLast { (it.time ?: 0L) <= nowSeconds }.coerceAtLeast(frames.lastIndex)
    }

    val frame = frames[index]
    val path = frame.path ?: return
    val host = radar.host ?: "https://tilecache.rainviewer.com"
    val zone = runCatching { ZoneId.of(timezone ?: "") }.getOrElse { ZoneId.systemDefault() }
    val frameTime = frame.time?.let {
        Instant.ofEpochSecond(it).atZone(zone).format(TIME_FORMATTER)
    }
    // The map is washed out so the rain reads on top of it: a pale wash by day,
    // and an inverted dark map at night so streets and labels stay readable.
    val mapFilter = ColorFilter.colorMatrix(
        ColorMatrix(
            if (palette.isDark) {
                floatArrayOf(
                    -0.29f, -0.24f, -0.02f, 0f, 140f,
                    -0.07f, -0.46f, -0.02f, 0f, 140f,
                    -0.07f, -0.24f, -0.24f, 0f, 140f,
                    0f, 0f, 0f, 1f, 0f,
                )
            } else {
                floatArrayOf(
                    0.62f, 0.26f, 0.03f, 0f, 24f,
                    0.08f, 0.80f, 0.03f, 0f, 24f,
                    0.08f, 0.26f, 0.57f, 0f, 24f,
                    0f, 0f, 0f, 1f, 0f,
                )
            },
        ),
    )
    val span = "${relativeTime(frames.first().time, nowSeconds)}〜" +
        relativeTime(frames.last().time, nowSeconds)

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding)
                // The map takes every pixel the screen has left, not a square,
                // so the radar screen is the whole screen.
                .weight(1f)
                .background(palette.softHairline)
                .clip(RectangleShape)
                .border(1.dp, palette.hairline)
                .pointerInput(Unit) {
                    // Pinch with two fingers to zoom: one step each time their
                    // spread changes by 40%, so the map follows the fingers.
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        var spread = 1f
                        do {
                            val event = awaitPointerEvent()
                            if (event.changes.size > 1) {
                                spread *= event.calculateZoom()
                                if (spread >= 1.4f) {
                                    zoom = (zoom + 1).coerceAtMost(RADAR_MAX_ZOOM)
                                    spread = 1f
                                } else if (spread <= 0.7f) {
                                    zoom = (zoom - 1).coerceAtLeast(RADAR_MIN_ZOOM)
                                    spread = 1f
                                }
                            }
                        } while (event.changes.any { it.pressed })
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = {
                            zoom = (zoom + 1).coerceAtMost(RADAR_MAX_ZOOM)
                        },
                    )
                },
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val tileSize = maxWidth / 3f
                // As many rows of tiles, and of radar at its own zoom, as the
                // map is tall now.
                val rows = ceil(maxHeight / tileSize).toInt().coerceAtLeast(3)

                // The city sits at the middle of the map both ways, so the map
                // turns around the city.
                val centerX = tileX(city.longitude, zoom) + tileFractionX(city.longitude, zoom)
                val centerY = tileY(city.latitude, zoom) + tileFractionY(city.latitude, zoom)
                val left = centerX - 1.5f
                val top = centerY - rows / 2f

                val firstColumn = floor(left).toInt()
                val firstRow = floor(top).toInt()
                val lastColumn = ceil(left + 3f).toInt()
                val lastRow = ceil(top + rows).toInt()
                for (row in firstRow until lastRow) {
                    for (column in firstColumn until lastColumn) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data("https://tile.openstreetmap.org/$zoom/$column/$row.png")
                                .addHeader("User-Agent", "WeatherForecast/1.0 (Android)")
                                .build(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            colorFilter = mapFilter,
                            modifier = Modifier
                                .size(tileSize)
                                .offset(
                                    x = tileSize * (column - left),
                                    y = tileSize * (row - top),
                                ),
                        )
                    }
                }

                val radarLeft = left / tileScale
                val radarTop = top / tileScale
                val radarTileSize = tileSize * tileScale
                // 512 pixel tiles keep the rain sharper once it is drawn larger.
                val radarPixels = if (tileScale > 1) 512 else 256
                val radarFirstColumn = floor(radarLeft).toInt()
                val radarFirstRow = floor(radarTop).toInt()
                val radarLastColumn = ceil(radarLeft + 3f / tileScale).toInt()
                val radarLastRow = ceil(radarTop + rows / tileScale).toInt()
                val radarCount = (radarLastColumn - radarFirstColumn) *
                    (radarLastRow - radarFirstRow)

                // Wait for the tiles of the frame on screen before moving on. A
                // slow connection then runs the loop slower instead of flashing
                // empty tiles.
                LaunchedEffect(index, zoom, loaded, playing) {
                    if (!playing || frames.size < 2 || loaded < radarCount) return@LaunchedEffect
                    delay(RADAR_FRAME_MS)
                    index = (index + 1) % frames.size
                }
                for (row in radarFirstRow until radarLastRow) {
                    for (column in radarFirstColumn until radarLastColumn) {
                        AsyncImage(
                            model = "$host$path/$radarPixels/$radarZoom/$column/$row/2/1_1.png",
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            onSuccess = { loaded = (loaded + 1).coerceAtMost(radarCount) },
                            onError = { loaded = (loaded + 1).coerceAtMost(radarCount) },
                            modifier = Modifier
                                .size(radarTileSize)
                                .offset(
                                    x = (column - radarLeft) * radarTileSize,
                                    y = (row - radarTop) * radarTileSize,
                                ),
                        )
                    }
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    drawCircle(color = palette.background, radius = 5.dp.toPx(), center = center)
                    drawCircle(color = palette.accent, radius = 3.dp.toPx(), center = center)
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                RadarZoomButton(plus = true, description = "拡大", enabled = zoom < RADAR_MAX_ZOOM, palette = palette) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    zoom += 1
                }
                Spacer(Modifier.height(8.dp))
                RadarZoomButton(plus = false, description = "縮小", enabled = zoom > RADAR_MIN_ZOOM, palette = palette) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    zoom -= 1
                }
            }

            if (frameTime != null) {
                Text(
                    text = if (index == nowIndex) "$frameTime  今" else frameTime,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = palette.text,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                        .background(palette.background.copy(alpha = 0.82f), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(
            text = "© OpenStreetMap contributors",
            fontSize = 10.sp,
            color = palette.muted,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding),
        )

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadarPlayButton(playing = playing, palette = palette) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                playing = !playing
            }
            Spacer(Modifier.width(12.dp))
            RadarScrubber(
                count = frames.size,
                index = index,
                nowIndex = nowIndex,
                palette = palette,
                modifier = Modifier.weight(1f),
            ) { selected ->
                index = selected
                playing = false
            }
        }

        Spacer(Modifier.height(12.dp))
        RadarLegend(palette)
        Spacer(Modifier.height(8.dp))
        Text(
            text = span,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.2.sp,
            color = palette.muted,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding),
        )
    }
}

@Composable
private fun RadarPlayButton(playing: Boolean, palette: WeatherPalette, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val label = if (playing) "一時停止" else "再生"
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .border(1.dp, palette.hairline, CircleShape)
            .pressScale(interaction)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClickLabel = label,
                onClick = onClick,
            )
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(16.dp)) {
            if (playing) {
                val bar = size.width * 0.28f
                val corner = CornerRadius(bar * 0.4f, bar * 0.4f)
                drawRoundRect(
                    color = palette.text,
                    topLeft = Offset(size.width * 0.12f, 0f),
                    size = Size(bar, size.height),
                    cornerRadius = corner,
                )
                drawRoundRect(
                    color = palette.text,
                    topLeft = Offset(size.width * 0.60f, 0f),
                    size = Size(bar, size.height),
                    cornerRadius = corner,
                )
            } else {
                val triangle = Path().apply {
                    moveTo(size.width * 0.16f, 0f)
                    lineTo(size.width * 0.92f, size.height / 2f)
                    lineTo(size.width * 0.16f, size.height)
                    close()
                }
                drawPath(triangle, palette.text)
            }
        }
    }
}

@Composable
private fun RadarScrubber(
    count: Int,
    index: Int,
    nowIndex: Int,
    palette: WeatherPalette,
    modifier: Modifier = Modifier,
    onSelect: (Int) -> Unit,
) {
    val inset = 10.dp
    Box(
        modifier = modifier
            .height(48.dp)
            .pointerInput(count) {
                detectTapGestures { offset ->
                    onSelect(scrubFrame(offset.x, size.width, count, inset.toPx()))
                }
            }
            .pointerInput(count) {
                detectHorizontalDragGestures(onDragStart = { offset ->
                    onSelect(scrubFrame(offset.x, size.width, count, inset.toPx()))
                }) { change, _ ->
                    change.consume()
                    onSelect(scrubFrame(change.position.x, size.width, count, inset.toPx()))
                }
            }
            .semantics {
                contentDescription = "雨雲の時刻"
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = index.toFloat(),
                    range = 0f..(count - 1).coerceAtLeast(1).toFloat(),
                )
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val trackInset = inset.toPx()
            val trackY = size.height / 2f
            val track = size.width - trackInset * 2
            val step = if (count > 1) track / (count - 1) else 0f
            drawLine(
                color = palette.hairline,
                start = Offset(trackInset, trackY),
                end = Offset(size.width - trackInset, trackY),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
            )
            for (tick in 0 until count) {
                val x = trackInset + step * tick
                val isNow = tick == nowIndex
                val half = (if (isNow) 12.dp else 7.dp).toPx()
                drawLine(
                    color = if (isNow) palette.accent else palette.muted.copy(alpha = 0.55f),
                    start = Offset(x, trackY - half),
                    end = Offset(x, trackY + half),
                    strokeWidth = (if (isNow) 2.dp else 1.5.dp).toPx(),
                    cap = StrokeCap.Round,
                )
            }
            val knob = Offset(trackInset + step * index, trackY)
            drawCircle(color = palette.background, radius = 12.dp.toPx(), center = knob)
            drawCircle(color = palette.accent, radius = 9.dp.toPx(), center = knob)
        }
    }
}

// The knob sits inset from either end of the track, so a touch is read against
// the same stretch: the knob then follows the finger instead of running ahead.
private fun scrubFrame(x: Float, width: Int, count: Int, inset: Float): Int {
    if (width <= 0 || count <= 1) return 0
    val track = (width - inset * 2).coerceAtLeast(1f)
    val step = track / (count - 1)
    return ((x - inset) / step).roundToInt().coerceIn(0, count - 1)
}

@Composable
private fun RadarZoomButton(
    plus: Boolean,
    description: String,
    enabled: Boolean,
    palette: WeatherPalette,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(palette.background.copy(alpha = 0.88f))
            .border(1.dp, palette.hairline, CircleShape)
            .pressScale(interaction)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClickLabel = description,
                onClick = onClick,
            )
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        // Drawn, not typed: a full-width ＋ has different side bearings than −,
        // so the two glyphs never sat in the middle of their circles.
        Canvas(modifier = Modifier.size(16.dp)) {
            val color = if (enabled) palette.text else palette.muted.copy(alpha = 0.5f)
            val stroke = 1.8.dp.toPx()
            val middleX = size.width / 2f
            val middleY = size.height / 2f
            drawLine(
                color = color,
                start = Offset(0f, middleY),
                end = Offset(size.width, middleY),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            if (plus) {
                drawLine(
                    color = color,
                    start = Offset(middleX, 0f),
                    end = Offset(middleX, size.height),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

@Composable
private fun RadarLegend(palette: WeatherPalette) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PagePadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("弱", fontSize = 10.sp, color = palette.muted)
        Spacer(Modifier.width(8.dp))
        Row(
            modifier = Modifier
                .weight(1f)
                .height(8.dp),
        ) {
            RADAR_LEGEND.forEach { color ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(color),
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Text("強", fontSize = 10.sp, color = palette.muted)
    }
}

private fun relativeTime(epochSeconds: Long?, nowSeconds: Long): String {
    if (epochSeconds == null) return "--"
    val minutes = ((nowSeconds - epochSeconds) / 60.0).roundToInt()
    return when {
        minutes < 0 -> "まもなく"
        minutes < 1 -> "今"
        minutes < 60 -> "${minutes}分前"
        minutes % 60 == 0 -> "${minutes / 60}時間前"
        else -> "${minutes / 60}時間${minutes % 60}分前"
    }
}

private fun tileX(longitude: Double, zoom: Int): Int {
    val count = 1 shl zoom
    return (((longitude + 180.0) / 360.0) * count).toInt()
}

private fun tileY(latitude: Double, zoom: Int): Int {
    val count = 1 shl zoom
    val radians = latitude * PI / 180.0
    return ((1.0 - ln(tan(radians) + 1.0 / cos(radians)) / PI) / 2.0 * count).toInt()
}

private fun tileFractionX(longitude: Double, zoom: Int): Float {
    val count = 1 shl zoom
    val value = ((longitude + 180.0) / 360.0) * count
    return (value - value.toInt()).toFloat()
}

private fun tileFractionY(latitude: Double, zoom: Int): Float {
    val count = 1 shl zoom
    val radians = latitude * PI / 180.0
    val value = ((1.0 - ln(tan(radians) + 1.0 / cos(radians)) / PI) / 2.0) * count
    return (value - value.toInt()).toFloat()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WeekSection(weather: WeatherResponse, palette: WeatherPalette) {
    val daily = weather.daily
    val weekMin = daily.minTemperatures.minOrNull() ?: 0.0
    val weekMax = daily.maxTemperatures.maxOrNull() ?: 1.0
    var selectedIndex by rememberSaveable { mutableStateOf(-1) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(26.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "7日間",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                color = palette.muted,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "最高 / 最低",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.0.sp,
                color = palette.muted,
            )
        }
        Spacer(Modifier.height(10.dp))
        Hairline(palette, strong = true)

        daily.time.forEachIndexed { index, date ->
            WeekRow(
                index = index,
                date = date,
                code = daily.weatherCodes.getOrNull(index) ?: 0,
                min = daily.minTemperatures.getOrNull(index) ?: 0.0,
                max = daily.maxTemperatures.getOrNull(index) ?: 0.0,
                probability = daily.precipitationProbabilityMax.getOrNull(index) ?: 0,
                marker = if (index == 0) weather.current.temperature else null,
                weekMin = weekMin,
                weekMax = weekMax,
                onClick = { selectedIndex = index },
                palette = palette,
            )
            SoftHairline(palette)
        }
    }

    if (selectedIndex >= 0 && selectedIndex < daily.time.size) {
        ModalBottomSheet(
            onDismissRequest = { selectedIndex = -1 },
            // Opened all the way up, so the 3-hourly row shows without a drag.
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.background,
            contentColor = palette.text,
            scrimColor = Color.Black.copy(alpha = 0.4f),
        ) {
            DayDetail(
                date = daily.time[selectedIndex],
                index = selectedIndex,
                daily = daily,
                hourly = weather.hourly,
                palette = palette,
            )
        }
    }
}

@Composable
private fun DayDetail(
    date: String,
    index: Int,
    daily: DailyForecast,
    hourly: HourlyForecast,
    palette: WeatherPalette,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = PagePadding)
            .padding(bottom = 28.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (index == 0) "今日" else "${weekdayLabel(date)} ${shortDateLabel(date)}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.3).sp,
                    color = palette.text,
                )
                Text(
                    text = "${weatherDescription(daily.weatherCodes.getOrNull(index) ?: 0)} ・ 降水 ${daily.precipitationProbabilityMax.getOrNull(index) ?: 0}%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.muted,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            WeatherIcon(
                kind = weatherKind(daily.weatherCodes.getOrNull(index) ?: 0),
                isDay = true,
                modifier = Modifier.size(56.dp),
                cloudColor = palette.cloud,
                accentColor = palette.accent,
                precipitationColor = palette.accent,
            )
        }
        Spacer(Modifier.height(18.dp))
        Hairline(palette, strong = true)
        DetailRow(
            label = "最高 / 最低",
            value = "${Units.label(daily.maxTemperatures.getOrNull(index) ?: 0.0)}° / ${Units.label(daily.minTemperatures.getOrNull(index) ?: 0.0)}°",
            palette = palette,
        )
        DetailRow(
            label = "降水量",
            value = "${daily.precipitationSum?.getOrNull(index) ?: 0.0} mm",
            palette = palette,
        )
        DetailRow(
            label = "最大風速",
            value = "${(daily.windSpeedMax?.getOrNull(index) ?: 0.0).roundToInt()} km/h",
            palette = palette,
        )
        DetailRow(
            label = "UV指数",
            value = "${(daily.uvIndexMax?.getOrNull(index) ?: 0.0).roundToInt()}",
            palette = palette,
        )
        DetailRow(
            label = "日の出",
            value = daily.sunrise.getOrNull(index)?.let(::localizedTime) ?: "--",
            palette = palette,
        )
        DetailRow(
            label = "日の入り",
            value = daily.sunset.getOrNull(index)?.let(::localizedTime) ?: "--",
            palette = palette,
        )
        val dayStart = hourly.time.indexOfFirst { it.startsWith(date) }
        if (dayStart >= 0) {
            Spacer(Modifier.height(6.dp))
            Hairline(palette, strong = true)
            Text(
                text = "3時間ごと",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                color = palette.muted,
                modifier = Modifier.padding(top = 14.dp),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
            ) {
                for (step in 0 until 8) {
                    val hourIndex = dayStart + step * 3
                    val time = hourly.time.getOrNull(hourIndex)
                    val temperature = hourly.temperatures.getOrNull(hourIndex)
                    if (time != null && temperature != null) {
                        val rain = hourly.precipitationProbability.getOrNull(hourIndex) ?: 0
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = hourLabel(time),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.muted,
                                maxLines = 1,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${Units.label(temperature)}°",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (temperature < 0) palette.accent else palette.text,
                                maxLines = 1,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${rain}%",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.muted,
                                maxLines = 1,
                            )
                        }
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String, palette: WeatherPalette) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = palette.muted,
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.text,
        )
    }
    SoftHairline(palette)
}

@Composable
private fun WeekRow(
    index: Int,
    date: String,
    code: Int,
    min: Double,
    max: Double,
    probability: Int,
    marker: Double?,
    weekMin: Double,
    weekMax: Double,
    onClick: () -> Unit,
    palette: WeatherPalette,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = PagePadding, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.width(54.dp)) {
            Text(
                text = if (index == 0) "今日" else weekdayLabel(date),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (index == 0) palette.accent else palette.text,
            )
            Text(
                text = shortDateLabel(date),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = palette.muted,
            )
        }
        WeatherIcon(
            kind = weatherKind(code),
            isDay = true,
            modifier = Modifier.size(24.dp),
            cloudColor = palette.cloud,
            accentColor = palette.accent,
            precipitationColor = palette.accent,
        )
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${weatherDescription(code)} ・ 降水 ${probability}%",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = if (probability >= 50) palette.accent else palette.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(8.dp))
            RangeBar(
                min = min,
                max = max,
                weekMin = weekMin,
                weekMax = weekMax,
                marker = marker,
                palette = palette,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.width(64.dp),
        ) {
            Text(
                text = "${Units.label(max)}°",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = if (max < 0) palette.accent else palette.text,
            )
            Text(
                text = "${Units.label(min)}°",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (min < 0) palette.accent else palette.muted,
            )
        }
    }
}

@Composable
private fun RangeBar(
    min: Double,
    max: Double,
    weekMin: Double,
    weekMax: Double,
    marker: Double?,
    palette: WeatherPalette,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier.background(palette.softHairline),
    ) {
        val range = (weekMax - weekMin).coerceAtLeast(1.0)
        val startFraction = ((min - weekMin) / range).toFloat().coerceIn(0f, 1f)
        val endFraction = ((max - weekMin) / range).toFloat().coerceIn(0f, 1f)
        val span = (endFraction - startFraction).coerceAtLeast(0.06f)
        val start = startFraction.coerceAtMost(1f - span)

        Box(
            modifier = Modifier
                .offset(x = maxWidth * start)
                .width(maxWidth * span)
                .fillMaxHeight()
                .background(palette.steps[2]),
        )

        if (marker != null) {
            val markerFraction = ((marker - weekMin) / range).toFloat().coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .offset(
                        x = (maxWidth * markerFraction - 3.dp).coerceIn(0.dp, maxWidth - 6.dp),
                        y = 0.dp,
                    )
                    .size(6.dp)
                    .background(palette.accent, CircleShape),
            )
        }
    }
}

@Composable
private fun Footer(weather: WeatherResponse, palette: WeatherPalette) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(24.dp))
        Hairline(palette, strong = true)
        Text(
            text = "Open-Meteo · 更新 ${localizedTime(weather.current.time)}",
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.2.sp,
            color = palette.muted,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding, vertical = 14.dp),
        )
        UpdateRow(palette = palette)
    }
}

private sealed interface UpdateUi {
    data object Idle : UpdateUi
    data object Checking : UpdateUi
    data object Latest : UpdateUi
    data object NeedsToken : UpdateUi
    data class Available(val version: String, val url: String) : UpdateUi
    data class Downloading(val percent: Int) : UpdateUi
    data class Ready(val file: File) : UpdateUi
    data class Failed(val message: String) : UpdateUi
}

// Checks the newest APK in the GitHub release, fetches it, and hands it to the
// system installer, so the app can be updated from inside itself.
@Composable
private fun UpdateRow(palette: WeatherPalette) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf<UpdateUi>(UpdateUi.Idle) }
    var tokenOpen by remember { mutableStateOf(false) }

    fun check() {
        state = UpdateUi.Checking
        scope.launch {
            state = when (val result = AppUpdater.check(context)) {
                UpdateCheck.Latest -> UpdateUi.Latest
                UpdateCheck.NeedsToken -> UpdateUi.NeedsToken
                is UpdateCheck.Failed -> UpdateUi.Failed(result.message)
                is UpdateCheck.Available -> UpdateUi.Available(result.version, result.url)
            }
        }
    }

    fun install(file: File) {
        if (AppUpdater.canInstall(context)) {
            AppUpdater.install(context, file)
        } else {
            AppUpdater.openInstallPermission(context)
        }
    }

    fun download(url: String) {
        state = UpdateUi.Downloading(0)
        scope.launch {
            val file = AppUpdater.download(context, url) { percent ->
                state = UpdateUi.Downloading(percent)
            }.getOrNull()
            if (file == null) {
                state = UpdateUi.Failed("ダウンロードできませんでした")
            } else {
                state = UpdateUi.Ready(file)
                install(file)
            }
        }
    }

    val detail = when (val current = state) {
        is UpdateUi.Available -> "新しい版 v${current.version}"
        is UpdateUi.Failed -> current.message
        UpdateUi.NeedsToken -> "GitHub のトークンを入れてください"
        else -> "アプリを更新"
    }
    val action = when (val current = state) {
        UpdateUi.Idle -> "確認"
        UpdateUi.Checking -> "確認中…"
        UpdateUi.Latest -> "最新です"
        UpdateUi.NeedsToken -> "トークン"
        is UpdateUi.Available -> "インストール"
        is UpdateUi.Downloading -> "${current.percent}%"
        is UpdateUi.Ready -> "インストール"
        is UpdateUi.Failed -> "再試行"
    }
    val busy = state == UpdateUi.Checking || state is UpdateUi.Downloading

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PagePadding)
            .padding(top = 2.dp, bottom = 22.dp)
            .clickable(enabled = !busy, role = Role.Button, onClickLabel = action) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                when (val current = state) {
                    is UpdateUi.Available -> download(current.url)
                    is UpdateUi.Ready -> install(current.file)
                    UpdateUi.NeedsToken -> tokenOpen = true
                    UpdateUi.Latest -> Unit
                    else -> check()
                }
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = detail,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = if (state is UpdateUi.Failed) palette.accent else palette.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = action,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = if (busy) palette.muted else palette.accent,
            maxLines = 1,
        )
    }

    if (tokenOpen) {
        var token by remember { mutableStateOf(AppUpdater.token(context).orEmpty()) }
        Dialog(onDismissRequest = { tokenOpen = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.background)
                    .border(1.dp, palette.hairline)
                    .padding(20.dp),
            ) {
                Text(
                    text = "GitHub のトークン",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.text,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "リポジトリが非公開のときだけ要ります（Contents: Read）",
                    fontSize = 11.sp,
                    color = palette.muted,
                )
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, palette.hairline)
                        .padding(10.dp),
                ) {
                    BasicTextField(
                        value = token,
                        onValueChange = { token = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = palette.text,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        cursorBrush = SolidColor(palette.accent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .clickable(role = Role.Button) { tokenOpen = false }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Text("閉じる", fontSize = 13.sp, color = palette.muted)
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clickable(role = Role.Button, onClickLabel = "トークンを保存") {
                                AppUpdater.saveToken(context, token)
                                tokenOpen = false
                                check()
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = "保存",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accent,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingSkeleton(palette: WeatherPalette) {
    val transition = rememberInfiniteTransition(label = "loading")
    val alpha by transition.animateFloat(
        initialValue = 0.06f,
        targetValue = 0.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = LOADING_PULSE_MS, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "alpha",
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(30.dp))
        Box(
            modifier = Modifier
                .size(104.dp)
                .background(palette.text.copy(alpha = alpha), CircleShape),
        )
        Spacer(Modifier.height(28.dp))
        Hairline(palette, strong = true)
        Spacer(Modifier.height(20.dp))
        repeat(3) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PagePadding)
                    .height(18.dp)
                    .background(palette.text.copy(alpha = alpha)),
            )
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(18.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding)
                .height(84.dp)
                .background(palette.text.copy(alpha = alpha)),
        )
    }
}

@Composable
private fun ErrorState(palette: WeatherPalette, onRetry: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(PagePadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "天気を取得できませんでした",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = palette.text,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "ネットワークに接続できませんでした。電波状況を確認してください。",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = palette.muted,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .sizeIn(minHeight = 44.dp)
                .pressScale(interactionSource, pressedScale = 0.96f)
                .clip(CircleShape)
                .border(1.dp, palette.accent.copy(alpha = 0.6f), CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    onClickLabel = "天気を取得し直す",
                    role = Role.Button,
                    onClick = onRetry,
                )
                .padding(horizontal = 26.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "再試行",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = palette.accent,
            )
        }
    }
}

@Composable
private fun SettingsRow(
    title: String,
    palette: WeatherPalette,
    trailing: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding)
                .padding(top = 8.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.text,
                modifier = Modifier.weight(1f),
            )
            Row(verticalAlignment = Alignment.CenterVertically) { trailing() }
        }
        SoftHairline(palette)
    }
}

// Everything that can be set, in one place: the unit, how the hours are drawn,
// the day or night face, and the morning notification with its time.
@Composable
private fun SettingsScreen(
    palette: WeatherPalette,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    var notifyOn by remember { mutableStateOf(WeatherNotifications.isEnabled(context)) }
    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            WeatherNotifications.enable(context)
            notifyOn = true
        }
    }
    var notifyMinutes by remember { mutableStateOf(WeatherNotifications.notifyTime(context)) }
    val timeText = "${notifyMinutes / 60}:${(notifyMinutes % 60).toString().padStart(2, '0')}"

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding)
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "設定",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.text,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clickable(role = Role.Button, onClickLabel = "設定を閉じる", onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "設定を閉じる",
                    tint = palette.text,
                    modifier = Modifier.size(21.dp),
                )
            }
        }
        Hairline(palette, strong = true)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            SettingsRow(title = "単位", palette = palette) {
                HourlySizeOption(
                    label = "°C",
                    selected = !Units.fahrenheit,
                    palette = palette,
                    onClickLabel = "摂氏にする",
                ) { if (Units.fahrenheit) Units.toggle() }
                Spacer(Modifier.width(14.dp))
                HourlySizeOption(
                    label = "°F",
                    selected = Units.fahrenheit,
                    palette = palette,
                    onClickLabel = "華氏にする",
                ) { if (!Units.fahrenheit) Units.toggle() }
            }
            SettingsRow(title = "時間ごとの見方", palette = palette) {
                HourlySizeToggle(palette)
            }
            SettingsRow(title = "テーマ", palette = palette) {
                HourlySizeOption(
                    label = "自動",
                    selected = ThemeSetting.mode == ThemeMode.AUTO,
                    palette = palette,
                    onClickLabel = "テーマを自動にする",
                ) { ThemeSetting.select(ThemeMode.AUTO) }
                Spacer(Modifier.width(14.dp))
                HourlySizeOption(
                    label = "昼",
                    selected = ThemeSetting.mode == ThemeMode.DAY,
                    palette = palette,
                    onClickLabel = "昼のテーマにする",
                ) { ThemeSetting.select(ThemeMode.DAY) }
                Spacer(Modifier.width(14.dp))
                HourlySizeOption(
                    label = "夜",
                    selected = ThemeSetting.mode == ThemeMode.NIGHT,
                    palette = palette,
                    onClickLabel = "夜のテーマにする",
                ) { ThemeSetting.select(ThemeMode.NIGHT) }
            }
            SettingsRow(title = "毎朝の天気通知", palette = palette) {
                val turnOn = {
                    val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS,
                        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        WeatherNotifications.enable(context)
                        notifyOn = true
                    } else {
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
                HourlySizeOption(
                    label = "オン",
                    selected = notifyOn,
                    palette = palette,
                    onClickLabel = "毎朝の天気通知をオンにする",
                ) { turnOn() }
                Spacer(Modifier.width(14.dp))
                HourlySizeOption(
                    label = "オフ",
                    selected = !notifyOn,
                    palette = palette,
                    onClickLabel = "毎朝の天気通知をオフにする",
                ) {
                    WeatherNotifications.disable(context)
                    notifyOn = false
                }
            }
            SettingsRow(title = "通知の時刻", palette = palette) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clickable(role = Role.Button, onClickLabel = "通知の時刻を30分早める") {
                            notifyMinutes = (notifyMinutes - 30 + 24 * 60) % (24 * 60)
                            WeatherNotifications.setNotifyTime(context, notifyMinutes)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = "−", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                }
                Text(
                    text = timeText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.text,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(52.dp),
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clickable(role = Role.Button, onClickLabel = "通知の時刻を30分遅らせる") {
                            notifyMinutes = (notifyMinutes + 30) % (24 * 60)
                            WeatherNotifications.setNotifyTime(context, notifyMinutes)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = "＋", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                }
            }
            SettingsRow(title = "このアプリ", palette = palette) {
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.muted,
                )
            }
            Text(
                text = "天気・大気質: Open-Meteo ／ 雨雲: RainViewer ／ 地図: OpenStreetMap ／ 警報・注意報: 気象庁",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = palette.muted,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PagePadding, vertical = 12.dp),
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SearchScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    isSearching: Boolean,
    results: List<CityResult>,
    popularCities: List<CityResult>,
    favorites: List<CityResult>,
    recent: List<CityResult>,
    palette: WeatherPalette,
    onSelect: (CityResult) -> Unit,
    onToggleFavorite: (CityResult) -> Unit,
    onUseLocation: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    val fieldFocusManager = LocalFocusManager.current
    val context = LocalContext.current
    val clearInteraction = remember { MutableInteractionSource() }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        if (result.values.any { it }) onUseLocation()
    }

    LaunchedEffect(Unit) {
        delay(180)
        focusRequester.requestFocus()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PagePadding)
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = palette.text,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(12.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester),
                singleLine = true,
                textStyle = TextStyle(
                    color = palette.text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                ),
                cursorBrush = SolidColor(palette.accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { fieldFocusManager.clearFocus() }),
                decorationBox = { innerTextField ->
                    Box {
                        if (query.isBlank()) {
                            Text(
                                text = "都市名で検索（例：大阪、London）",
                                fontSize = 16.sp,
                                color = palette.muted,
                            )
                        }
                        innerTextField()
                    }
                },
            )
            if (isSearching) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = palette.accent,
                    strokeWidth = 2.dp,
                )
            } else if (query.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .pressScale(clearInteraction, pressedScale = 0.9f)
                        .clickable(
                            interactionSource = clearInteraction,
                            indication = LocalIndication.current,
                            onClickLabel = "入力をクリア",
                            role = Role.Button,
                        ) { onQueryChange("") },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "入力をクリア",
                        tint = palette.muted,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
        Hairline(palette, strong = true)

        val rows = if (query.isBlank()) popularCities else results.take(10)

        if (!isSearching && query.isNotBlank() && rows.isEmpty()) {
            Text(
                text = "「$query」に一致する都市が見つかりませんでした",
                fontSize = 12.sp,
                color = palette.muted,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PagePadding, vertical = 20.dp),
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            if (query.isBlank()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (DeviceLocation.hasPermission(context)) {
                                    onUseLocation()
                                } else {
                                    permissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION,
                                        ),
                                    )
                                }
                            }
                            .padding(horizontal = PagePadding, vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "現在地の天気",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.text,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = "位置情報を使用",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = palette.muted,
                        )
                    }
                    SoftHairline(palette)
                }
                if (recent.isNotEmpty()) {
                    item {
                        SearchSectionHeader(text = "最近見た都市", palette = palette)
                    }
                    items(items = recent) { city ->
                        SearchRow(
                            city = city,
                            palette = palette,
                            isFavorite = favorites.any { it.id == city.id },
                            onSelect = onSelect,
                            onToggleFavorite = onToggleFavorite,
                        )
                        SoftHairline(palette)
                    }
                }
            }

            if (query.isBlank() && favorites.isNotEmpty()) {
                item {
                    SearchSectionHeader(text = "お気に入り", palette = palette)
                }
                items(items = favorites) { city ->
                    SearchRow(
                        city = city,
                        palette = palette,
                        isFavorite = true,
                        onSelect = onSelect,
                        onToggleFavorite = onToggleFavorite,
                    )
                    SoftHairline(palette)
                }
                item {
                    SearchSectionHeader(text = "人気の都市", palette = palette)
                }
            } else if (query.isBlank()) {
                item {
                    SearchSectionHeader(text = "人気の都市", palette = palette)
                }
            }
            items(items = rows) { city ->
                SearchRow(
                    city = city,
                    palette = palette,
                    isFavorite = favorites.any { it.id == city.id },
                    onSelect = onSelect,
                    onToggleFavorite = onToggleFavorite,
                )
                SoftHairline(palette)
            }
        }
    }
}

@Composable
private fun SearchSectionHeader(text: String, palette: WeatherPalette) {
    Text(
        text = text,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.4.sp,
        color = palette.muted,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PagePadding)
            .padding(top = 16.dp, bottom = 8.dp),
    )
}

@Composable
private fun SearchRow(
    city: CityResult,
    palette: WeatherPalette,
    isFavorite: Boolean,
    onSelect: (CityResult) -> Unit,
    onToggleFavorite: (CityResult) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val starInteraction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clickable { onSelect(city) }
                .padding(start = PagePadding)
                .padding(top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Name over region so every row lines up, whatever the name's width.
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = city.name,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = listOfNotNull(city.admin1, city.country).joinToString(" · "),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .pressScale(starInteraction, pressedScale = 0.86f)
                .clickable(
                    interactionSource = starInteraction,
                    indication = LocalIndication.current,
                    role = Role.Button,
                ) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleFavorite(city)
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = if (isFavorite) "お気に入りから削除" else "お気に入りに追加",
                tint = if (isFavorite) palette.accent else palette.muted.copy(alpha = 0.35f),
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(8.dp))
    }
}

private fun parseIsoTime(value: String?): LocalDateTime? {
    if (value == null) return null
    return runCatching { LocalDateTime.parse(value) }.getOrNull()
}

private fun isDayHour(isoTime: String): Boolean {
    val hour = isoTime
        .takeIf { it.length >= 13 }
        ?.substring(11, 13)
        ?.toIntOrNull()
        ?: 12
    return hour in 6..17
}
