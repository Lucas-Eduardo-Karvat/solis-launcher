package com.lucas.solis.core.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.FilterDrama
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lucas.solis.core.model.HomeWidgetSnapshot
import com.lucas.solis.core.model.WeatherConditionType
import kotlinx.coroutines.delay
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
 * Refined Niagara-style clock, date, and quiet integrated metadata strip (weather + next alarm).
 *
 * Resilience: when [showWidgets] is false or neither weather nor next alarm data is available,
 * the widget row is silently omitted with zero visual clutter.
 */
@Composable
fun SolisClockHeader(
    use24HourFormat: Boolean = true,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    showWidgets: Boolean = true,
    widgets: HomeWidgetSnapshot = HomeWidgetSnapshot(),
    onAlarmClick: () -> Unit = {},
    onWeatherClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            val millisUntilNextMinute = 60_000L - (nowMillis % 60_000L)
            delay(millisUntilNextMinute.coerceAtLeast(1_000L))
        }
    }

    val dateTime = remember(nowMillis) {
        Instant.ofEpochMilli(nowMillis).atZone(ZoneId.systemDefault())
    }
    val timeText = remember(dateTime, use24HourFormat) {
        val pattern = if (use24HourFormat) "HH:mm" else "hh:mm a"
        dateTime.format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
    }
    val dateText = remember(dateTime) {
        dateTime.format(DateTimeFormatter.ofPattern("EEE, d 'de' MMMM", Locale.getDefault()))
            .replaceFirstChar { it.uppercase() }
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
    val hasAnyWidget = weather != null || nextAlarm != null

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

        if (hasAnyWidget) {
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
                            text = "${weather.temperatureCelsius}° ${weather.conditionLabel}",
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

                if (weather != null && nextAlarm != null) {
                    Text(
                        text = "·",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textSecondary.copy(alpha = 0.55f),
                        ),
                    )
                }

                if (nextAlarm != null) {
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
                            text = nextAlarm.formattedTime,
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
    }
}
