package com.lucas.solis.core.data

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.provider.AlarmClock
import com.lucas.solis.core.model.NextAlarmInfo
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Zero-permission, zero-polling observer for the next scheduled system alarm via
 * [AlarmManager.getNextAlarmClock] and [AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED].
 *
 * Gracefully falls back to `null` if the system service is unavailable or no alarm is set.
 */
class NextAlarmDataSource(private val context: Context) {

    fun observeNextAlarm(): Flow<NextAlarmInfo?> = callbackFlow {
        fun readCurrent(): NextAlarmInfo? = runCatching {
            val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return@runCatching null
            val info = alarmManager.nextAlarmClock ?: return@runCatching null
            val triggerMillis = info.triggerTime
            if (triggerMillis <= 0L) return@runCatching null
            NextAlarmInfo(
                formattedTime = formatAlarmTime(triggerMillis),
                triggerTimeMillis = triggerMillis,
            )
        }.getOrNull()

        trySend(readCurrent())

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(readCurrent())
            }
        }

        val filter = IntentFilter(AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED)
        val registered = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                @Suppress("DEPRECATION")
                context.registerReceiver(receiver, filter)
            }
            true
        }.getOrDefault(false)

        awaitClose {
            if (registered) {
                runCatching { context.unregisterReceiver(receiver) }
            }
        }
    }

    fun openSystemAlarms(): Boolean = runCatching {
        val intent = Intent(AlarmClock.ACTION_SHOW_ALARMS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    companion object {
        internal fun formatAlarmTime(
            triggerMillis: Long,
            nowMillis: Long = System.currentTimeMillis(),
            locale: Locale = Locale.getDefault(),
        ): String {
            val zone = ZoneId.systemDefault()
            val alarmDateTime = Instant.ofEpochMilli(triggerMillis).atZone(zone)
            val diffMillis = triggerMillis - nowMillis
            val pattern = if (diffMillis in 0L..(24L * 60L * 60L * 1000L)) {
                "HH:mm"
            } else {
                "EEE, HH:mm"
            }
            return alarmDateTime
                .format(DateTimeFormatter.ofPattern(pattern, locale))
                .replaceFirstChar { it.uppercase() }
        }
    }
}
