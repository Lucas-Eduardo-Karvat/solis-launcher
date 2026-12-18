package com.lucas.solis.core.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Minimalist Niagara-style clock and date header for the home screen.
 */
@Composable
fun SolisClockHeader(
    use24HourFormat: Boolean = true,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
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
        dateTime.format(DateTimeFormatter.ofPattern("EEE, d 'de' MMM", Locale.getDefault()))
            .replaceFirstChar { it.uppercase() }
    }

    val palette = LocalSolisPalette.current
    val textShadow = when {
        palette.isCartoon && palette.useDarkText -> Shadow(
            color = Color(0xFFFACC15),
            offset = Offset(3f, 3f),
            blurRadius = 0f,
        )
        palette.useTextShadow -> Shadow(
            color = Color.Black.copy(alpha = 0.55f),
            offset = Offset(0f, 2f),
            blurRadius = 8f,
        )
        else -> null
    }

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
                shadow = if (palette.useTextShadow) textShadow else null,
            ),
        )
    }
}
