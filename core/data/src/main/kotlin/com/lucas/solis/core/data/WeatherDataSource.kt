package com.lucas.solis.core.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import com.lucas.solis.core.model.WeatherConditionType
import com.lucas.solis.core.model.WeatherInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

/**
 * Ultra-lightweight, battery-friendly weather provider powered by Open-Meteo (no API key)
 * and passive/coarse cached location only (zero active GPS wakeups).
 *
 * Resilience policy:
 * - Never prompts for permission automatically.
 * - Caches responses in memory for 45 minutes to minimize battery & network traffic.
 * - Silently returns `null` if permission is missing, device is offline, location is unavailable,
 *   or network/API fails — never crashing or blocking the UI.
 */
class WeatherDataSource(private val context: Context) {

    @Volatile
    private var cachedWeather: WeatherInfo? = null

    @Volatile
    private var cachedAtMillis: Long = 0L

    fun hasLocationPermission(): Boolean = runCatching {
        context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    suspend fun fetchCurrentWeather(forceRefresh: Boolean = false): WeatherInfo? {
        if (!hasLocationPermission()) return null

        val now = System.currentTimeMillis()
        val existing = cachedWeather
        if (!forceRefresh && existing != null && (now - cachedAtMillis) < CACHE_TTL_MS) {
            return existing
        }

        return withContext(Dispatchers.IO) {
            runCatching {
                val location = readBestLastKnownLocation() ?: return@runCatching existing
                val endpoint = "https://api.open-meteo.com/v1/forecast" +
                    "?latitude=${location.latitude}" +
                    "&longitude=${location.longitude}" +
                    "&current=temperature_2m,weather_code&timezone=auto"

                val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = TIMEOUT_MS
                    readTimeout = TIMEOUT_MS
                    setRequestProperty("User-Agent", "SolisLauncher/0.7")
                }

                try {
                    if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                        return@runCatching existing
                    }
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    val parsed = parseOpenMeteoResponse(body) ?: return@runCatching existing
                    cachedWeather = parsed
                    cachedAtMillis = System.currentTimeMillis()
                    parsed
                } finally {
                    connection.disconnect()
                }
            }.getOrDefault(existing)
        }
    }

    @SuppressLint("MissingPermission")
    private fun readBestLastKnownLocation(): Location? {
        if (!hasLocationPermission()) return null
        val lm = context.getSystemService(LocationManager::class.java) ?: return null
        val providers = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
            LocationManager.GPS_PROVIDER,
        )
        var best: Location? = null
        for (provider in providers) {
            val candidate = runCatching { lm.getLastKnownLocation(provider) }.getOrNull() ?: continue
            if (best == null || candidate.time > best.time) {
                best = candidate
            }
        }
        return best
    }

    companion object {
        private const val CACHE_TTL_MS = 45L * 60L * 1000L // 45 minutes
        private const val TIMEOUT_MS = 4_000

        internal fun parseOpenMeteoResponse(jsonBody: String): WeatherInfo? = runCatching {
            val root = JSONObject(jsonBody)
            val current = root.optJSONObject("current") ?: return@runCatching null
            if (!current.has("temperature_2m")) return@runCatching null
            val tempC = current.getDouble("temperature_2m").roundToInt()
            val wmoCode = current.optInt("weather_code", 0)
            val (type, label) = mapWmoCode(wmoCode)
            WeatherInfo(
                temperatureCelsius = tempC,
                conditionLabel = label,
                conditionType = type,
            )
        }.getOrNull()

        internal fun mapWmoCode(code: Int): Pair<WeatherConditionType, String> = when (code) {
            0 -> WeatherConditionType.CLEAR to "Limpo"
            1, 2 -> WeatherConditionType.PARTLY_CLOUDY to "Parc. nublado"
            3 -> WeatherConditionType.CLOUDY to "Nublado"
            45, 48 -> WeatherConditionType.FOG to "Neblina"
            51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> WeatherConditionType.RAIN to "Chuva"
            71, 73, 75, 77, 85, 86 -> WeatherConditionType.SNOW to "Neve"
            95, 96, 99 -> WeatherConditionType.STORM to "Tempestade"
            else -> WeatherConditionType.PARTLY_CLOUDY to "Tempo estável"
        }
    }
}
