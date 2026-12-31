package com.lucas.solis.core.data

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.CalendarContract
import com.lucas.solis.core.model.CalendarEventInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Resilient optional Calendar agenda reader fetching the next/current event for today.
 * Silently returns `null` when READ_CALENDAR permission is not granted or no events exist.
 */
class CalendarDataSource(private val context: Context) {

    fun hasCalendarPermission(): Boolean = runCatching {
        context.checkSelfPermission(Manifest.permission.READ_CALENDAR) ==
            PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    suspend fun loadNextEventToday(use24HourFormat: Boolean = true): CalendarEventInfo? {
        if (!hasCalendarPermission()) return null
        return withContext(Dispatchers.IO) {
            runCatching {
                val now = System.currentTimeMillis()
                val zone = ZoneId.systemDefault()
                val endOfToday = LocalDate.now(zone)
                    .plusDays(1)
                    .atStartOfDay(zone)
                    .toInstant()
                    .toEpochMilli()

                val projection = arrayOf(
                    CalendarContract.Instances.TITLE,
                    CalendarContract.Instances.BEGIN,
                    CalendarContract.Instances.END,
                    CalendarContract.Instances.ALL_DAY,
                    CalendarContract.Instances.SELF_ATTENDEE_STATUS,
                    CalendarContract.Instances.VISIBLE,
                )

                val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
                ContentUris.appendId(builder, now)
                ContentUris.appendId(builder, endOfToday)

                val cursor = context.contentResolver.query(
                    builder.build(),
                    projection,
                    "${CalendarContract.Instances.VISIBLE} = 1",
                    null,
                    "${CalendarContract.Instances.BEGIN} ASC",
                ) ?: return@runCatching null

                cursor.use { c ->
                    val titleIdx = c.getColumnIndex(CalendarContract.Instances.TITLE)
                    val beginIdx = c.getColumnIndex(CalendarContract.Instances.BEGIN)
                    val endIdx = c.getColumnIndex(CalendarContract.Instances.END)
                    val allDayIdx = c.getColumnIndex(CalendarContract.Instances.ALL_DAY)
                    val statusIdx = c.getColumnIndex(CalendarContract.Instances.SELF_ATTENDEE_STATUS)

                    val locale = Locale.getDefault()
                    val timeFmt = DateTimeFormatter.ofPattern(
                        if (use24HourFormat) "HH:mm" else "hh:mm a",
                        locale,
                    )

                    while (c.moveToNext()) {
                        val title = if (titleIdx >= 0) c.getString(titleIdx)?.trim().orEmpty() else ""
                        if (title.isEmpty()) continue
                        val status = if (statusIdx >= 0) c.getInt(statusIdx) else 0
                        if (status == CalendarContract.Attendees.ATTENDEE_STATUS_DECLINED) continue
                        val endMillis = if (endIdx >= 0) c.getLong(endIdx) else 0L
                        if (endMillis <= now) continue

                        val beginMillis = if (beginIdx >= 0) c.getLong(beginIdx) else now
                        val allDay = allDayIdx >= 0 && c.getInt(allDayIdx) == 1
                        val timeLabel = if (allDay) {
                            "Dia todo"
                        } else {
                            Instant.ofEpochMilli(beginMillis).atZone(zone).format(timeFmt)
                        }
                        return@runCatching CalendarEventInfo(
                            title = title,
                            timeLabel = timeLabel,
                            startMillis = beginMillis,
                        )
                    }
                    null
                }
            }.getOrNull()
        }
    }

    fun openCalendarAt(timeMillis: Long): Boolean {
        val uri = CalendarContract.CONTENT_URI.buildUpon()
            .appendPath("time")
            .appendPath(timeMillis.toString())
            .build()
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
