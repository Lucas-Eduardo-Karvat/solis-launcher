package com.lucas.solis.core.model

/**
 * Simplified weather condition buckets mapped from WMO weather codes.
 */
enum class WeatherConditionType {
    CLEAR,
    PARTLY_CLOUDY,
    CLOUDY,
    FOG,
    RAIN,
    STORM,
    SNOW,
}

/**
 * Where the visual Mindful Usage horizontal card should be displayed.
 */
enum class MindfulCardPlacement(val displayName: String) {
    BELOW_FAVORITES("Abaixo dos Favoritos"),
    SOLIS_SECTION("Seção ☀ SOLIS"),
}

/**
 * Lightweight snapshot of the next scheduled system alarm.
 */
data class NextAlarmInfo(
    val formattedTime: String,
    val triggerTimeMillis: Long,
)

/**
 * Geocoded city entry returned by the official Open-Meteo Geocoding API.
 */
data class GeocodedCity(
    val name: String,
    val adminRegion: String = "",
    val latitude: Double,
    val longitude: Double,
) {
    val displayLabel: String
        get() = if (adminRegion.isBlank()) name else "$name, $adminRegion"
}

/**
 * Lightweight cached weather snapshot.
 */
data class WeatherInfo(
    val temperatureCelsius: Int,
    val conditionLabel: String,
    val conditionType: WeatherConditionType,
    val cityName: String? = null,
)

/**
 * Next upcoming calendar event for today.
 */
data class CalendarEventInfo(
    val title: String,
    val timeLabel: String,
    val startMillis: Long,
)

/**
 * Usage entry for one of today's top-used applications.
 */
data class AppUsageEntry(
    val packageName: String,
    val label: String,
    val usageMillis: Long,
    val formattedDuration: String,
    val fillFraction: Float,
)

/**
 * Today's aggregated screen time and top-3 apps for the horizontal Mindful Usage card.
 */
data class DailyUsageSnapshot(
    val totalMillis: Long,
    val formattedTotal: String,
    val topApps: List<AppUsageEntry>,
)

/**
 * Active notification badge and optional 1-line preview for a package.
 */
data class AppNotificationBadge(
    val count: Int,
    val previewText: String? = null,
)

/**
 * Currently active media session metadata for the inline Home mini-player.
 */
data class ActiveMediaSessionInfo(
    val title: String,
    val artist: String,
    val packageName: String,
    val isPlaying: Boolean,
)

/**
 * External third-party icon pack installed from Google Play / F-Droid.
 */
data class ExternalIconPack(
    val packageName: String,
    val label: String,
)

/**
 * Combined state for minimal home widgets (quietly omitted when data is unavailable).
 */
data class HomeWidgetSnapshot(
    val nextAlarm: NextAlarmInfo? = null,
    val weather: WeatherInfo? = null,
    val nextCalendarEvent: CalendarEventInfo? = null,
    val dailyUsage: DailyUsageSnapshot? = null,
    val notificationBadges: Map<String, AppNotificationBadge> = emptyMap(),
    val activeMedia: ActiveMediaSessionInfo? = null,
    val hasLocationPermission: Boolean = false,
    val hasCalendarPermission: Boolean = false,
    val hasUsagePermission: Boolean = false,
    val hasNotificationPermission: Boolean = false,
)
