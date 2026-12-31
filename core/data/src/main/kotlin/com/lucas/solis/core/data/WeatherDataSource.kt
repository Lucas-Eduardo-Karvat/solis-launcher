package com.lucas.solis.core.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import com.lucas.solis.core.model.GeocodedCity
import com.lucas.solis.core.model.WeatherConditionType
import com.lucas.solis.core.model.WeatherInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Ultra-lightweight, battery-friendly weather provider powered by Open-Meteo (official public API,
 * no API key required).
 *
 * Supports:
 * - Fixed-city weather using saved coordinates (0% GPS, 0% location permissions, 0% extra battery).
 * - Optional automatic passive/coarse cached location fallback.
 * - City lookup via the official Open-Meteo Geocoding API.
 *
 * Resilience policy:
 * - Never prompts for permission automatically.
 * - Caches responses in memory for 45 minutes per coordinate key to minimize battery & traffic.
 * - Silently returns `null` if unavailable or offline — never crashing or blocking the UI.
 */
class WeatherDataSource(private val context: Context) {

    @Volatile
    private var cachedWeather: WeatherInfo? = null

    @Volatile
    private var cachedCoordKey: String? = null

    @Volatile
    private var cachedAtMillis: Long = 0L

    fun hasLocationPermission(): Boolean = runCatching {
        context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    suspend fun fetchCurrentWeather(
        forceRefresh: Boolean = false,
        useFixedLocation: Boolean = true,
        fixedCityName: String? = null,
        fixedLatitude: Double? = null,
        fixedLongitude: Double? = null,
    ): WeatherInfo? {
        val lat: Double
        val lon: Double
        val resolvedCity: String?

        if (useFixedLocation && fixedLatitude != null && fixedLongitude != null) {
            lat = fixedLatitude
            lon = fixedLongitude
            resolvedCity = fixedCityName?.trim()?.takeIf { it.isNotEmpty() }
        } else if (hasLocationPermission()) {
            val location = readBestLastKnownLocation() ?: return null
            lat = location.latitude
            lon = location.longitude
            resolvedCity = null
        } else {
            return null
        }

        val coordKey = String.format(Locale.US, "%.3f,%.3f,%s", lat, lon, resolvedCity.orEmpty())
        val now = System.currentTimeMillis()
        val existing = if (coordKey == cachedCoordKey) cachedWeather else null

        if (!forceRefresh && existing != null && (now - cachedAtMillis) < CACHE_TTL_MS) {
            return existing
        }

        return withContext(Dispatchers.IO) {
            runCatching {
                val endpoint = "https://api.open-meteo.com/v1/forecast" +
                    "?latitude=${String.format(Locale.US, "%.4f", lat)}" +
                    "&longitude=${String.format(Locale.US, "%.4f", lon)}" +
                    "&current=temperature_2m,weather_code&timezone=auto"

                val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = TIMEOUT_MS
                    readTimeout = TIMEOUT_MS
                    setRequestProperty("User-Agent", "SolisLauncher/0.9")
                }

                try {
                    if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                        return@runCatching existing
                    }
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    val parsed = parseOpenMeteoResponse(body, resolvedCity) ?: return@runCatching existing
                    cachedWeather = parsed
                    cachedCoordKey = coordKey
                    cachedAtMillis = System.currentTimeMillis()
                    parsed
                } finally {
                    connection.disconnect()
                }
            }.getOrDefault(existing)
        }
    }

    /**
     * Queries the official free Open-Meteo Geocoding API for matching cities.
     */
    suspend fun searchCities(query: String): List<GeocodedCity> {
        val trimmed = query.trim()
        if (trimmed.length < 2) return emptyList()

        return withContext(Dispatchers.IO) {
            runCatching {
                val encoded = URLEncoder.encode(trimmed, "UTF-8")
                val endpoint = "https://geocoding-api.open-meteo.com/v1/search" +
                    "?name=$encoded&count=6&language=pt&format=json"

                val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = GEOCODING_TIMEOUT_MS
                    readTimeout = GEOCODING_TIMEOUT_MS
                    setRequestProperty("User-Agent", "SolisLauncher/0.9")
                }

                try {
                    if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                        return@runCatching emptyList()
                    }
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    parseGeocodingResponse(body)
                } finally {
                    connection.disconnect()
                }
            }.getOrDefault(emptyList())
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
        private const val GEOCODING_TIMEOUT_MS = 4_500

        internal fun parseOpenMeteoResponse(
            jsonBody: String,
            cityName: String? = null,
        ): WeatherInfo? = runCatching {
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
                cityName = cityName?.takeIf { it.isNotBlank() },
            )
        }.getOrNull()

        internal fun parseGeocodingResponse(jsonBody: String): List<GeocodedCity> = runCatching {
            val root = JSONObject(jsonBody)
            val results = root.optJSONArray("results") ?: return@runCatching emptyList()
            val cities = ArrayList<GeocodedCity>(results.length())
            for (i in 0 until results.length()) {
                val obj = results.optJSONObject(i) ?: continue
                val name = obj.optString("name", "").trim()
                if (name.isEmpty()) continue
                if (!obj.has("latitude") || !obj.has("longitude")) continue
                val lat = obj.getDouble("latitude")
                val lon = obj.getDouble("longitude")
                val admin1 = obj.optString("admin1", "").trim()
                val country = obj.optString("country", "").trim()
                val adminRegion = listOf(admin1, country)
                    .filter { it.isNotEmpty() && !it.equals(name, ignoreCase = true) }
                    .joinToString(", ")
                cities.add(
                    GeocodedCity(
                        name = name,
                        adminRegion = adminRegion,
                        latitude = lat,
                        longitude = lon,
                    ),
                )
            }
            cities
        }.getOrDefault(emptyList())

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
