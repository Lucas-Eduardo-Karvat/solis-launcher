package com.lucas.solis.core.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.FilterDrama
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.lucas.solis.core.model.HomeWidgetSnapshot
import com.lucas.solis.core.model.WeatherConditionType
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun WeatherConditionType.toIcon(): ImageVector = when (this) {
    WeatherConditionType.CLEAR -> Icons.Rounded.WbSunny
    WeatherConditionType.PARTLY_CLOUDY -> Icons.Rounded.WbCloudy
    WeatherConditionType.CLOUDY -> Icons.Rounded.Cloud
    WeatherConditionType.FOG -> Icons.Rounded.FilterDrama
    WeatherConditionType.RAIN -> Icons.Rounded.WaterDrop
    WeatherConditionType.STORM -> Icons.Rounded.Thunderstorm
    WeatherConditionType.SNOW -> Icons.Rounded.AcUnit
}

/**
 * Refined Solis clock, date, and quiet integrated metadata strip (weather + next alarm).
 *
 * Uses Android's native [Intent.ACTION_TIME_TICK] broadcast instead of coroutine `delay()` so
 * the clock stays 100% accurate after deep Doze sleep with zero background polling.
 *
 * Resilience: when [showWidgets] is false or neither weather nor next alarm data is available,
 * the widget row is silently omitted with zero visual clutter.
 */
@Composable
fun SolisClockHeader(
    use24HourFormat: Boolean = true,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    showWidgets: Boolean = true,
    showCalendarWidget: Boolean = true,
    showMediaMiniPlayer: Boolean = true,
    widgets: HomeWidgetSnapshot = HomeWidgetSnapshot(),
    onAlarmClick: () -> Unit = {},
    onWeatherClick: () -> Unit = {},
    onCalendarClick: (Long) -> Unit = {},
    onMediaPlayPause: () -> Unit = {},
    onMediaSkipNext: () -> Unit = {},
    onMediaAppClick: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    DisposableEffect(context) {
        nowMillis = System.currentTimeMillis()
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                nowMillis = System.currentTimeMillis()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        val registered = runCatching {
            ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
            true
        }.getOrDefault(false)

        onDispose {
            if (registered) {
                runCatching { context.unregisterReceiver(receiver) }
            }
        }
    }

    val locale = Locale.getDefault()
    val dateTime = remember(nowMillis) {
        Instant.ofEpochMilli(nowMillis).atZone(ZoneId.systemDefault())
    }
    val timeText = remember(dateTime, use24HourFormat, locale) {
        val pattern = if (use24HourFormat) "HH:mm" else "hh:mm a"
        dateTime.format(DateTimeFormatter.ofPattern(pattern, locale))
    }
    val dateText = remember(dateTime, locale) {
        val pattern = if (locale.language.equals("pt", ignoreCase = true)) {
            "EEE, d 'de' MMMM"
        } else {
            "EEE, MMM d"
        }
        dateTime.format(DateTimeFormatter.ofPattern(pattern, locale))
            .replaceFirstChar { it.uppercase(locale) }
    }

    val palette = LocalSolisPalette.current
    val textShadow = remember(palette.useTextShadow) {
        if (palette.useTextShadow) {
            Shadow(
                color = Color.Black.copy(alpha = 0.45f),
                offset = Offset(0f, 2f),
                blurRadius = 10f,
            )
        } else {
            null
        }
    }

    val weather = if (showWidgets) widgets.weather else null
    val nextAlarm = if (showWidgets) widgets.nextAlarm else null
    val nextEvent = if (showWidgets && showCalendarWidget) widgets.nextCalendarEvent else null
    val activeMedia = if (showWidgets && showMediaMiniPlayer) widgets.activeMedia else null
    val formattedAlarmTime = remember(nextAlarm, use24HourFormat, nowMillis, locale) {
        nextAlarm?.let { alarm ->
            val alarmZone = Instant.ofEpochMilli(alarm.triggerTimeMillis).atZone(ZoneId.systemDefault())
            val within24h = (alarm.triggerTimeMillis - nowMillis) in 0L..(24L * 60L * 60L * 1000L)
            val timePart = if (use24HourFormat) "HH:mm" else "hh:mm a"
            val pattern = if (within24h) timePart else "EEE, $timePart"
            alarmZone.format(DateTimeFormatter.ofPattern(pattern, locale))
                .replaceFirstChar { it.uppercase(locale) }
        }
    }
    val hasPrimaryWidgetRow = weather != null || formattedAlarmTime != null

    Column(
        modifier = modifier,
        horizontalAlignment = horizontalAlignment,
    ) {
        Text(
            text = timeText,
            style = MaterialTheme.typography.displayLarge.copy(
                color = palette.textPrimary,
                shadow = textShadow,
            ),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = dateText,
            style = MaterialTheme.typography.titleMedium.copy(
                color = palette.textSecondary,
                shadow = textShadow,
            ),
        )

        if (hasPrimaryWidgetRow) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (weather != null) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onWeatherClick)
                            .padding(vertical = 2.dp, horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = weather.conditionType.toIcon(),
                            contentDescription = weather.conditionLabel,
                            tint = palette.accent.copy(alpha = 0.92f),
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = if (weather.cityName.isNullOrBlank()) {
                                "${weather.temperatureCelsius}° ${weather.conditionLabel}"
                            } else {
                                "${weather.temperatureCelsius}° ${weather.conditionLabel} · ${weather.cityName}"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.textSecondary,
                                shadow = textShadow,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (weather != null && formattedAlarmTime != null) {
                    Text(
                        text = "·",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textSecondary.copy(alpha = 0.55f),
                        ),
                    )
                }

                if (formattedAlarmTime != null) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onAlarmClick)
                            .padding(vertical = 2.dp, horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Alarm,
                            contentDescription = "Próximo alarme",
                            tint = palette.accent.copy(alpha = 0.90f),
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = formattedAlarmTime,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.textSecondary,
                                shadow = textShadow,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        if (nextEvent != null) {
            Spacer(modifier = Modifier.height(if (hasPrimaryWidgetRow) 5.dp else 8.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onCalendarClick(nextEvent.startMillis) }
                    .padding(vertical = 2.dp, horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Event,
                    contentDescription = "Próximo compromisso",
                    tint = palette.accent.copy(alpha = 0.88f),
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = "${nextEvent.timeLabel} · ${nextEvent.title}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.textSecondary,
                        shadow = textShadow,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (activeMedia != null) {
            Spacer(modifier = Modifier.height(10.dp))
            val mediaShape = RoundedCornerShape(14.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(mediaShape)
                    .background(palette.surface.copy(alpha = 0.58f))
                    .border(0.75.dp, palette.borderColor.copy(alpha = 0.42f), mediaShape)
                    .clickable {
                        if (activeMedia.packageName.isNotBlank()) {
                            onMediaAppClick(activeMedia.packageName)
                        }
                    }
                    .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeMedia.title,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (activeMedia.artist.isNotBlank()) {
                        Text(
                            text = activeMedia.artist,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(
                    onClick = onMediaPlayPause,
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        imageVector = if (activeMedia.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (activeMedia.isPlaying) "Pausar" else "Tocar",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(19.dp),
                    )
                }
                IconButton(
                    onClick = onMediaSkipNext,
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Próxima",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
    }
}
