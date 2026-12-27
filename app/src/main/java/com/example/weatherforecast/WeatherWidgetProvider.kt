package com.example.weatherforecast

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.weatherforecast.ui.weatherPalette
import com.example.weatherforecast.util.WeatherKind
import com.google.gson.Gson
import androidx.compose.ui.graphics.toArgb

data class WidgetSnapshot(
    val city: String? = null,
    val temperature: String? = null,
    val description: String? = null,
    val kind: String? = null,
    val isDay: Boolean = true,
    val hours: List<String>? = null,
    val days: List<String>? = null,
)

private fun widgetBackground(snapshot: WidgetSnapshot?): Int = when {
    snapshot?.isDay == false -> R.drawable.widget_background_night
    else -> when (snapshot?.kind) {
        WeatherKind.CLOUDY.name, WeatherKind.FOG.name -> R.drawable.widget_background_cloudy
        WeatherKind.RAIN.name -> R.drawable.widget_background_rain
        WeatherKind.THUNDER.name -> R.drawable.widget_background_thunder
        WeatherKind.SNOW.name -> R.drawable.widget_background_snow
        else -> R.drawable.widget_background
    }
}

private fun readSnapshot(context: Context): WidgetSnapshot? {
    val json = context.getSharedPreferences("weather", Context.MODE_PRIVATE)
        .getString("widget", null) ?: return null
    return runCatching { Gson().fromJson(json, WidgetSnapshot::class.java) }.getOrNull()
}

private fun paletteOf(snapshot: WidgetSnapshot?) = weatherPalette(
    kind = runCatching { WeatherKind.valueOf(snapshot?.kind.orEmpty()) }
        .getOrDefault(WeatherKind.UNKNOWN),
    isDay = snapshot?.isDay ?: true,
)

private fun tapIntent(context: Context): PendingIntent {
    val intent = Intent(context, MainActivity::class.java)
    return PendingIntent.getActivity(
        context,
        0,
        intent,
        PendingIntent.FLAG_IMMUTABLE,
    )
}

class WeatherWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        appWidgetIds.forEach { appWidgetId ->
            appWidgetManager.updateAppWidget(appWidgetId, buildViews(context))
        }
    }

    companion object {
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val component = ComponentName(context, WeatherWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            ids.forEach { id -> manager.updateAppWidget(id, buildViews(context)) }
        }

        fun buildViews(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_weather)
            val snapshot = readSnapshot(context)
            val palette = paletteOf(snapshot)
            views.setInt(R.id.widget_root, "setBackgroundResource", widgetBackground(snapshot))
            views.setTextColor(R.id.widget_city, palette.muted.toArgb())
            views.setTextColor(R.id.widget_temperature, palette.text.toArgb())
            views.setTextColor(R.id.widget_description, palette.accent.toArgb())

            views.setTextViewText(R.id.widget_city, snapshot?.city ?: "天気予報")
            views.setTextViewText(
                R.id.widget_temperature,
                snapshot?.temperature?.let { "${it}°" } ?: "--°",
            )
            views.setTextViewText(
                R.id.widget_description,
                snapshot?.description ?: "アプリを開いて更新",
            )
            views.setOnClickPendingIntent(R.id.widget_root, tapIntent(context))
            return views
        }
    }
}

// The wide widget: the same weather with the next hours and the next days.
class WeatherWideWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        appWidgetIds.forEach { appWidgetId ->
            appWidgetManager.updateAppWidget(appWidgetId, buildViews(context))
        }
    }

    companion object {
        private val HOUR_IDS = listOf(
            R.id.widget_wide_hour1,
            R.id.widget_wide_hour2,
            R.id.widget_wide_hour3,
            R.id.widget_wide_hour4,
        )
        private val DAY_IDS = listOf(
            R.id.widget_wide_day1,
            R.id.widget_wide_day2,
            R.id.widget_wide_day3,
        )

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val component = ComponentName(context, WeatherWideWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            ids.forEach { id -> manager.updateAppWidget(id, buildViews(context)) }
        }

        fun buildViews(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_weather_wide)
            val snapshot = readSnapshot(context)
            val palette = paletteOf(snapshot)
            val textColor = palette.text.toArgb()
            val mutedColor = palette.muted.toArgb()

            views.setInt(R.id.widget_wide_root, "setBackgroundResource", widgetBackground(snapshot))
            views.setTextColor(R.id.widget_wide_city, mutedColor)
            views.setTextColor(R.id.widget_wide_temperature, textColor)
            views.setTextColor(R.id.widget_wide_description, palette.accent.toArgb())
            views.setTextColor(R.id.widget_wide_hours_title, mutedColor)
            views.setTextColor(R.id.widget_wide_days_title, mutedColor)

            views.setTextViewText(R.id.widget_wide_city, snapshot?.city ?: "天気予報")
            views.setTextViewText(
                R.id.widget_wide_temperature,
                snapshot?.temperature?.let { "${it}°" } ?: "--°",
            )
            views.setTextViewText(
                R.id.widget_wide_description,
                snapshot?.description ?: "アプリを開いて更新",
            )
            HOUR_IDS.forEachIndexed { index, id ->
                views.setTextColor(id, textColor)
                views.setTextViewText(id, snapshot?.hours?.getOrNull(index) ?: "--")
            }
            DAY_IDS.forEachIndexed { index, id ->
                views.setTextColor(id, textColor)
                views.setTextViewText(id, snapshot?.days?.getOrNull(index) ?: "--")
            }
            views.setOnClickPendingIntent(R.id.widget_wide_root, tapIntent(context))
            return views
        }
    }
}
