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
 * Lightweight snapshot of the next scheduled system alarm.
 */
data class NextAlarmInfo(
    val formattedTime: String,
    val triggerTimeMillis: Long,
)

/**
 * Lightweight cached weather snapshot.
 */
data class WeatherInfo(
    val temperatureCelsius: Int,
    val conditionLabel: String,
    val conditionType: WeatherConditionType,
)

/**
 * Combined state for minimal home widgets (quietly omitted when data is unavailable).
 */
data class HomeWidgetSnapshot(
    val nextAlarm: NextAlarmInfo? = null,
    val weather: WeatherInfo? = null,
    val hasLocationPermission: Boolean = false,
)
