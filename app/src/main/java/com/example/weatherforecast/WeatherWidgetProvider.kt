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
            val preferences = context.getSharedPreferences("weather", Context.MODE_PRIVATE)
            val json = preferences.getString("widget", null)
            val snapshot = if (json != null) {
                runCatching {
                    Gson().fromJson(json, WidgetSnapshot::class.java)
                }.getOrNull()
            } else {
                null
            }

            val kind = runCatching { WeatherKind.valueOf(snapshot?.kind.orEmpty()) }
                .getOrDefault(WeatherKind.UNKNOWN)
            val palette = weatherPalette(kind, snapshot?.isDay ?: true)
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

            val intent = Intent(context, MainActivity::class.java)
            val pending = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widget_root, pending)
            return views
        }
    }
}
