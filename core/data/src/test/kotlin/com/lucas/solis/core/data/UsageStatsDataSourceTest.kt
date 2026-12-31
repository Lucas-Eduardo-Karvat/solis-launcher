package com.lucas.solis.core.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class UsageStatsDataSourceTest {

    @Test
    fun `computeDailyUsageSnapshot sums installed apps, excludes self, and normalizes top 3 bars`() {
        val raw = mapOf(
            "com.lucas.solis" to 900_000L, // excluded launcher
            "com.android.systemui" to 600_000L, // excluded non-launchable
            "com.whatsapp" to 7_200_000L, // 2h
            "com.instagram.android" to 3_600_000L, // 1h
            "com.android.chrome" to 1_800_000L, // 30m
            "com.spotify.music" to 900_000L, // 15m (4th -> contributes to total, not top 3)
        )
        val labels = mapOf(
            "com.whatsapp" to "WhatsApp",
            "com.instagram.android" to "Instagram",
            "com.android.chrome" to "Chrome",
            "com.spotify.music" to "Spotify",
        )

        val snap = UsageStatsDataSource.computeDailyUsageSnapshot(raw, labels, "com.lucas.solis")
        assertNotNull(snap)
        assertEquals("3h 45m", snap!!.formattedTotal)
        assertEquals(3, snap.topApps.size)
        assertEquals("WhatsApp", snap.topApps[0].label)
        assertEquals("2h", snap.topApps[0].formattedDuration)
        assertEquals(1.0f, snap.topApps[0].fillFraction, 0.001f)

        assertEquals("Instagram", snap.topApps[1].label)
        assertEquals("1h", snap.topApps[1].formattedDuration)
        assertEquals(0.5f, snap.topApps[1].fillFraction, 0.001f)

        assertEquals("Chrome", snap.topApps[2].label)
        assertEquals("30m", snap.topApps[2].formattedDuration)
        assertEquals(0.25f, snap.topApps[2].fillFraction, 0.001f)
    }

    @Test
    fun `computeDailyUsageSnapshot returns null when no launchable app has usage`() {
        assertNull(
            UsageStatsDataSource.computeDailyUsageSnapshot(
                rawTotalsMs = mapOf("com.lucas.solis" to 500_000L),
                appLabels = mapOf("com.whatsapp" to "WhatsApp"),
                selfPackage = "com.lucas.solis",
            ),
        )
    }
}
