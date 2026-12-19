package com.example.weatherforecast

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

private const val RELEASE_URL =
    "https://api.github.com/repos/suzz-u/WeatherApp/releases/latest"

sealed interface UpdateCheck {
    data object Latest : UpdateCheck
    data class Available(val version: String, val url: String) : UpdateCheck
    data object NeedsToken : UpdateCheck
    data class Failed(val message: String) : UpdateCheck
}

// Checks the newest release, which the build workflow makes once per version,
// fetches its APK, and hands it to the system installer: Android always asks
// before it replaces one app with another.
object AppUpdater {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    // A public repository needs none; a private one needs a token that may read
    // its contents.
    fun token(context: Context): String? = context
        .getSharedPreferences("weather", Context.MODE_PRIVATE)
        .getString("github_token", null)
        ?.takeIf { it.isNotBlank() }

    fun saveToken(context: Context, value: String) {
        context.getSharedPreferences("weather", Context.MODE_PRIVATE)
            .edit()
            ?.putString("github_token", value.trim())
            ?.apply()
    }

    suspend fun check(context: Context): UpdateCheck =
        withContext(Dispatchers.IO) {
            val key = token(context)
            val request = Request.Builder()
                .url(RELEASE_URL)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "WeatherApp/1.0 (Android)")
                .apply { if (key != null) header("Authorization", "Bearer $key") }
                .build()
            runCatching {
                client.newCall(request).execute().use { response ->
                    when {
                        (response.code == 404 || response.code == 401) && key == null ->
                            UpdateCheck.NeedsToken
                        !response.isSuccessful ->
                            UpdateCheck.Failed("GitHub が ${response.code} を返しました")
                        else -> readRelease(response.body?.string().orEmpty())
                    }
                }
            }.getOrElse { UpdateCheck.Failed(it.message ?: "通信できませんでした") }
        }

    private fun readRelease(body: String): UpdateCheck {
        val root = runCatching { JsonParser.parseString(body) }.getOrNull()
            ?: return UpdateCheck.Failed("応答を読めませんでした")
        val release = root.asJsonObject
        val asset = release["assets"]?.asJsonArray?.firstOrNull()?.asJsonObject
            ?: return UpdateCheck.Failed("APK が見つかりませんでした")
        val name = asset["name"]?.asString
            ?: return UpdateCheck.Failed("APK が見つかりませんでした")
        val url = asset["browser_download_url"]?.asString
            ?: return UpdateCheck.Failed("APK の場所が分かりませんでした")
        // The release tag is the version, v1.0, and the asset name backs it up.
        val version = release["tag_name"]?.asString?.removePrefix("v")?.takeIf { it.isNotBlank() }
            ?: name.removePrefix("weather-forecast-").removeSuffix(".apk").takeIf { it.isNotBlank() }
            ?: return UpdateCheck.Failed("版が分かりませんでした")
        return if (newer(version, BuildConfig.VERSION_NAME)) {
            UpdateCheck.Available(version = version, url = url)
        } else {
            UpdateCheck.Latest
        }
    }

    // 1.10 is newer than 1.9: each number is compared in turn.
    private fun newer(latest: String, current: String): Boolean {
        val left = latest.split(".").map { it.toIntOrNull() ?: 0 }
        val right = current.split(".").map { it.toIntOrNull() ?: 0 }
        for (index in 0 until maxOf(left.size, right.size)) {
            val a = left.getOrElse(index) { 0 }
            val b = right.getOrElse(index) { 0 }
            if (a != b) return a > b
        }
        return false
    }

    suspend fun download(
        context: Context,
        url: String,
        onProgress: (Int) -> Unit,
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val key = token(context)
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "WeatherApp/1.0 (Android)")
                .apply { if (key != null) header("Authorization", "Bearer $key") }
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) error("ダウンロードに失敗しました（${response.code}）")
                val body = response.body ?: error("応答がありません")
                val total = body.contentLength()
                val directory = File(context.filesDir, "update").apply { mkdirs() }
                val file = File(directory, "weather-forecast.apk")
                body.byteStream().use { input ->
                    file.outputStream().use { output ->
                        val buffer = ByteArray(64 * 1024)
                        var copied = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            output.write(buffer, 0, read)
                            copied += read
                            if (total > 0) onProgress(((copied * 100) / total).toInt())
                        }
                    }
                }
                file
            }
        }
    }

    fun canInstall(context: Context): Boolean =
        context.packageManager.canRequestPackageInstalls()

    fun openInstallPermission(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun install(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.updates",
            file,
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
