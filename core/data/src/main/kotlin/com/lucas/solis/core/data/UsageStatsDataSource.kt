package com.lucas.solis.core.data

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings
import com.lucas.solis.core.model.AppUsageEntry
import com.lucas.solis.core.model.DailyUsageSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId

/**
 * Opt-in Digital Wellbeing usage stats provider computing today's total screen time and Top 3 apps.
 * Silently returns `null` when Usage Access is not granted.
 */
class UsageStatsDataSource(private val context: Context) {

    fun hasUsageAccessPermission(): Boolean = runCatching {
        val appOps = context.getSystemService(AppOpsManager::class.java) ?: return@runCatching false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        }
        mode == AppOpsManager.MODE_ALLOWED
    }.getOrDefault(false)

    fun openUsageAccessSettings(): Boolean {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    suspend fun loadTodayUsage(appLabels: Map<String, String>): DailyUsageSnapshot? {
        if (!hasUsageAccessPermission()) return null
        return withContext(Dispatchers.IO) {
            runCatching {
                val usm = context.getSystemService(UsageStatsManager::class.java)
                    ?: return@runCatching null
                val zone = ZoneId.systemDefault()
                val startOfToday = LocalDate.now(zone)
                    .atStartOfDay(zone)
                    .toInstant()
                    .toEpochMilli()
                val now = System.currentTimeMillis()
                if (now <= startOfToday) return@runCatching null

                val totals = HashMap<String, Long>()
                val resumedAt = HashMap<String, Long>()
                val usageEvents = usm.queryEvents(startOfToday, now)
                if (usageEvents != null) {
                    val event = UsageEvents.Event()
                    while (usageEvents.hasNextEvent()) {
                        usageEvents.getNextEvent(event)
                        val pkg = event.packageName ?: continue
                        when (event.eventType) {
                            UsageEvents.Event.ACTIVITY_RESUMED -> {
                                resumedAt[pkg] = event.timeStamp
                            }
                            UsageEvents.Event.ACTIVITY_PAUSED,
                            UsageEvents.Event.ACTIVITY_STOPPED,
                            -> {
                                val startTs = resumedAt.remove(pkg)
                                if (startTs != null && event.timeStamp > startTs) {
                                    totals[pkg] = (totals[pkg] ?: 0L) + (event.timeStamp - startTs)
                                }
                            }
                        }
                    }
                }

                val effectiveTotals = if (totals.isNotEmpty()) {
                    totals
                } else {
                    usm.queryAndAggregateUsageStats(startOfToday, now)
                        .orEmpty()
                        .mapValues { (_, stat) -> stat.totalTimeInForeground }
                }

                computeDailyUsageSnapshot(
                    rawTotalsMs = effectiveTotals,
                    appLabels = appLabels,
                    selfPackage = context.packageName,
                )
            }.getOrNull()
        }
    }

    companion object {
        private const val MIN_VISIBLE_USAGE_MS = 10_000L

        internal fun formatDuration(millis: Long): String {
            val totalMinutes = (millis / 60_000L).coerceAtLeast(0L)
            val hours = totalMinutes / 60L
            val minutes = totalMinutes % 60L
            return when {
                hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
                hours > 0 -> "${hours}h"
                totalMinutes > 0 -> "${totalMinutes}m"
                millis > 0 -> "<1m"
                else -> "0m"
            }
        }

        internal fun computeDailyUsageSnapshot(
            rawTotalsMs: Map<String, Long>,
            appLabels: Map<String, String>,
            selfPackage: String,
        ): DailyUsageSnapshot? {
            val filtered = rawTotalsMs.entries
                .asSequence()
                .filter { (pkg, ms) ->
                    pkg != selfPackage &&
                        ms >= MIN_VISIBLE_USAGE_MS &&
                        appLabels.containsKey(pkg)
                }
                .sortedByDescending { it.value }
                .toList()

            if (filtered.isEmpty()) return null

            val totalMs = filtered.sumOf { it.value }
            val top3Raw = filtered.take(3)
            val maxEntryMs = top3Raw.first().value.coerceAtLeast(1L)

            val topApps = top3Raw.map { (pkg, ms) ->
                AppUsageEntry(
                    packageName = pkg,
                    label = appLabels[pkg] ?: pkg,
                    usageMillis = ms,
                    formattedDuration = formatDuration(ms),
                    fillFraction = (ms.toFloat() / maxEntryMs.toFloat()).coerceIn(0.08f, 1f),
                )
            }

            return DailyUsageSnapshot(
                totalMillis = totalMs,
                formattedTotal = formatDuration(totalMs),
                topApps = topApps,
            )
        }
    }
}
