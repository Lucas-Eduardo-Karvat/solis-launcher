package com.lucas.solis.feature.launcher

import androidx.compose.ui.unit.dp
import com.lucas.solis.core.model.AlphabetFontSize
import com.lucas.solis.core.model.AlphabetWaveIntensity
import com.lucas.solis.core.model.AppInfo
import com.lucas.solis.core.model.AppUsageEntry
import com.lucas.solis.core.model.DailyUsageSnapshot
import com.lucas.solis.core.model.FavoriteFolder
import com.lucas.solis.core.model.IconVisualStyle
import com.lucas.solis.core.model.LauncherFont
import com.lucas.solis.core.model.LauncherPreferences
import com.lucas.solis.core.model.LauncherStylePreset
import com.lucas.solis.core.model.MindfulCardPlacement
import com.lucas.solis.core.model.WallpaperStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherIndexTest {

    @Test
    fun `computeIndexLetter normalizes accents and maps digits to hash`() {
        assertEquals('A', AppInfo.computeIndexLetter("Água"))
        assertEquals('C', AppInfo.computeIndexLetter("chrome"))
        assertEquals('#', AppInfo.computeIndexLetter("1Password"))
        assertEquals('#', AppInfo.computeIndexLetter("  "))
    }

    @Test
    fun `buildAlphabetIndex prepends star appends sun and computes exact unified LazyColumn offsets`() {
        val apps = listOf(
            AppInfo("pkg.a1", "Act", "Alpha"),
            AppInfo("pkg.a2", "Act", "Amazon"),
            AppInfo("pkg.c1", "Act", "Calendar"),
        )

        // Unified LazyColumn with clock + 2 favorites:
        // Clock(0), ★ FAVORITOS(1), Fav1(2), Fav2(3), 'A'(4), Alpha(5), Amazon(6), 'C'(7), Calendar(8), ☀ SOLIS(9), Solis(10)
        val (letters, indexMap) = LauncherViewModel.buildAlphabetIndex(
            visibleApps = apps,
            favoritesCount = 2,
            showClock = true,
        )

        assertEquals(listOf(FAVORITES_STAR, 'A', 'C', SOLIS_SUN), letters)
        assertEquals(0, indexMap[FAVORITES_STAR])
        assertEquals(4, indexMap['A'])
        assertEquals(7, indexMap['C'])
        assertEquals(9, indexMap[SOLIS_SUN])

        // Unified LazyColumn without clock and 0 favorites:
        // ★ FAVORITOS(0), InlineEmptyHint(1), 'A'(2), Alpha(3), Amazon(4), 'C'(5), Calendar(6), ☀ SOLIS(7)
        val (_, noClockIndexMap) = LauncherViewModel.buildAlphabetIndex(
            visibleApps = apps,
            favoritesCount = 0,
            showClock = false,
        )
        assertEquals(0, noClockIndexMap[FAVORITES_STAR])
        assertEquals(2, noClockIndexMap['A'])
        assertEquals(5, noClockIndexMap['C'])
        assertEquals(7, noClockIndexMap[SOLIS_SUN])

        // Verify precomputed HomeListEntry list aligns 1:1 with indexMap
        val favs = listOf(AppInfo("pkg.f1", "Act", "Fav1"), AppInfo("pkg.f2", "Act", "Fav2"))
        val entries = LauncherViewModel.buildHomeEntries(
            favorites = favs,
            visibleApps = apps,
            showClock = true,
            isBrowsingAllApps = true,
        )
        assertEquals(HomeListEntry.Clock, entries[0])
        assertEquals(HomeListEntry.FavoritesHeader, entries[1])
        assertEquals("header_A", entries[indexMap['A']!!].key)
        assertEquals("header_C", entries[indexMap['C']!!].key)
        assertEquals(HomeListEntry.SolisHeader, entries[indexMap[SOLIS_SUN]!!])
        assertEquals(HomeListEntry.SolisEntry, entries[indexMap[SOLIS_SUN]!! + 1])
    }

    @Test
    fun `buildAlphabetIndex returns star and sun even when visible apps list is empty`() {
        val (letters, indexMap) = LauncherViewModel.buildAlphabetIndex(visibleApps = emptyList())
        assertEquals(listOf(FAVORITES_STAR, SOLIS_SUN), letters)
        assertEquals(0, indexMap[FAVORITES_STAR])
        assertEquals(3, indexMap[SOLIS_SUN])
    }

    @Test
    fun `default preferences hide alphabet rail and search icon and ship eight suites`() {
        val defaults = LauncherPreferences()
        assertFalse(defaults.alphabetAlwaysVisible)
        assertFalse(defaults.showSearchIcon)
        assertEquals(AlphabetFontSize.MEDIUM, defaults.alphabetFontSize)
        assertEquals(AlphabetWaveIntensity.NORMAL, defaults.alphabetWaveIntensity)
        assertTrue(defaults.showAlphabetBubble)
        assertTrue(defaults.alphabetHapticsEnabled)

        assertEquals(12, LauncherStylePreset.entries.size)
        assertEquals(14, WallpaperStyle.entries.size)
        assertEquals(8, IconVisualStyle.entries.size)

        assertEquals(IconVisualStyle.LAWN_LINE, LauncherStylePreset.NATURE.defaultIconStyle)
        assertEquals(IconVisualStyle.SOLIS_DOTS, LauncherStylePreset.MINIMAL_BW.defaultIconStyle)
        assertEquals(IconVisualStyle.SOFT_STICKER, LauncherStylePreset.CARTOON.defaultIconStyle)
        assertEquals(IconVisualStyle.PASTEL_TONAL, LauncherStylePreset.COLORFUL.defaultIconStyle)
        assertEquals(IconVisualStyle.FROSTED_GLASS, LauncherStylePreset.SOLIS_HORIZON.defaultIconStyle)
        assertEquals(IconVisualStyle.SOLIS_GOLD, LauncherStylePreset.SOPHISTICATED.defaultIconStyle)
        assertTrue(LauncherFont.entries.size >= 5)

        // 100% Solis identity: zero third-party launcher branding in presets or styles
        assertTrue(LauncherStylePreset.entries.none { it.displayName.contains("niagara", ignoreCase = true) })
        assertTrue(LauncherStylePreset.entries.none { it.subtitle.contains("niagara", ignoreCase = true) })
        assertTrue(IconVisualStyle.entries.none { it.displayName.contains("niagara", ignoreCase = true) })
    }

    @Test
    fun `mapTouchYToAlphabetSymbol clamps top and bottom edge zones and maps slots accurately`() {
        val letters = listOf(FAVORITES_STAR, 'A', 'M', 'Z')
        // 4 items spanning y = 100..500 (100px per slot)
        assertEquals(FAVORITES_STAR, mapTouchYToAlphabetSymbol(-20f, 100f, 400, letters))
        assertEquals(FAVORITES_STAR, mapTouchYToAlphabetSymbol(140f, 100f, 400, letters))
        assertEquals('A', mapTouchYToAlphabetSymbol(250f, 100f, 400, letters))
        assertEquals('M', mapTouchYToAlphabetSymbol(350f, 100f, 400, letters))
        assertEquals('Z', mapTouchYToAlphabetSymbol(490f, 100f, 400, letters))
        assertEquals('Z', mapTouchYToAlphabetSymbol(850f, 100f, 400, letters))
    }

    @Test
    fun `computeAlphabetWaveFactor forms smooth symmetric bell curve around touch Y`() {
        val sigma = 150f
        assertEquals(0f, computeAlphabetWaveFactor(500f, 500f, sigma, waveStrength = 0f), 0.001f)

        val peak = computeAlphabetWaveFactor(500f, 500f, sigma, waveStrength = 1f)
        val nearUp = computeAlphabetWaveFactor(400f, 500f, sigma, waveStrength = 1f)
        val nearDown = computeAlphabetWaveFactor(600f, 500f, sigma, waveStrength = 1f)
        val far = computeAlphabetWaveFactor(900f, 500f, sigma, waveStrength = 1f)

        assertEquals(1f, peak, 0.001f)
        assertEquals(nearUp, nearDown, 0.001f)
        assertTrue(nearUp in 0.5f..0.95f)
        assertTrue(far < 0.1f && far >= 0f)
    }

    @Test
    fun `computeThumbZoneSpan keeps upper ceiling comfortable while extending further downward`() {
        val (top, slot, total) = computeThumbZoneSpan(
            containerHeightPx = 2200,
            itemCount = 26,
            minSlotPx = 48f,
            maxSlotPx = 88f,
            minSpanPx = 820f,
            maxSpanPx = 1540f,
            topSafeMarginPx = 250f,
            bottomSafeMarginPx = 76f,
        )
        assertTrue(top >= 250f)
        assertTrue(top + total <= 2200f - 76f)
        assertTrue(slot >= 48f)
        // Center sits comfortably in the lower thumb zone (below 50% of screen height)
        val centerY = top + total / 2f
        assertTrue(centerY > 2200f * 0.50f)
    }

    @Test
    fun `computeWaveVerticalSpreadPx fans neighboring letters away from peak`() {
        val sigma = 150f
        val maxSpread = 60f
        val atPeak = computeWaveVerticalSpreadPx(500f, 500f, sigma, maxSpread, 1f)
        val abovePeak = computeWaveVerticalSpreadPx(400f, 500f, sigma, maxSpread, 1f)
        val belowPeak = computeWaveVerticalSpreadPx(600f, 500f, sigma, maxSpread, 1f)

        assertEquals(0f, atPeak, 0.001f)
        assertTrue(abovePeak < -10f)
        assertTrue(belowPeak > 10f)
        assertEquals(-abovePeak, belowPeak, 0.001f)
    }

    @Test
    fun `computeCenteredAnchorOffsetPx anchors letters near vertical center and keeps star at top`() {
        assertEquals(0, computeCenteredAnchorOffsetPx(FAVORITES_STAR, 2000))
        val letterOffset = computeCenteredAnchorOffsetPx('M', 2000)
        assertEquals(-720, letterOffset)
    }

    @Test
    fun `elastic pull physics stretches asymptotically and arms with hysteresis`() {
        val armDist = 300f
        val maxStretch = 280f

        assertEquals(0f, computeElasticPullStretch(0f, armDist, maxStretch), 0.001f)
        val halfStretch = computeElasticPullStretch(armDist * 0.5f, armDist, maxStretch)
        val armedStretch = computeElasticPullStretch(armDist, armDist, maxStretch)
        val overStretch = computeElasticPullStretch(armDist * 3f, armDist, maxStretch)

        assertTrue(halfStretch > 0f && halfStretch < armedStretch)
        assertTrue(armedStretch < overStretch && overStretch < maxStretch)

        // Arming threshold and disarm hysteresis
        assertFalse(updatePullArmedState(currentlyArmed = false, rawDragPx = armDist * 0.95f, armDistancePx = armDist))
        assertTrue(updatePullArmedState(currentlyArmed = false, rawDragPx = armDist, armDistancePx = armDist))
        // Stays armed inside hysteresis band (88% of armDistance)
        assertTrue(updatePullArmedState(currentlyArmed = true, rawDragPx = armDist * 0.88f, armDistancePx = armDist))
        // Disarms cleanly once pulled back below 82%
        assertFalse(updatePullArmedState(currentlyArmed = true, rawDragPx = armDist * 0.80f, armDistancePx = armDist))
    }

    @Test
    fun `alphabet touch width stays slim so edge taps do not hijack app rows`() {
        assertEquals(40.dp, ALPHABET_TOUCH_WIDTH)
    }

    @Test
    fun `calculator evaluator parses arithmetic safely and ignores non-math queries`() {
        assertEquals("207", CalculatorEvaluator.evaluate("180 * 1.15")?.formattedValue)
        assertEquals("25", CalculatorEvaluator.evaluate("12,5 * 2")?.formattedValue)
        assertEquals("50", CalculatorEvaluator.evaluate("(100 + 50) / 3")?.formattedValue)
        assertEquals("30", CalculatorEvaluator.evaluate("200 * 15%")?.formattedValue)
        assertEquals("60", CalculatorEvaluator.evaluate("12 x 5")?.formattedValue)
        assertNotNull(CalculatorEvaluator.evaluate("125*3"))
        assertEquals("375", CalculatorEvaluator.evaluate("125*3")?.formattedValue)

        assertNull(CalculatorEvaluator.evaluate("10 / 0"))
        assertNull(CalculatorEvaluator.evaluate("2048"))
        assertNull(CalculatorEvaluator.evaluate("xbox"))
        assertNull(CalculatorEvaluator.evaluate("chrome"))
    }

    @Test
    fun `rankSearchResults prioritizes prefix, frequency, and accent-insensitive matches`() {
        val apps = listOf(
            AppInfo("pkg.calendar", "Act", "Calendar"),
            AppInfo("pkg.chrome", "Act", "Chrome"),
            AppInfo("pkg.relogio", "Act", "Relógio"),
            AppInfo("pkg.micro", "Act", "Microchat"),
        )
        val counts = mapOf(
            "pkg.calendar" to 1,
            "pkg.chrome" to 12,
        )

        val cRanked = LauncherViewModel.rankSearchResults(apps, "c", counts)
        assertEquals("pkg.chrome", cRanked[0].packageName)
        assertEquals("pkg.calendar", cRanked[1].packageName)
        assertEquals("pkg.micro", cRanked[2].packageName)

        val accentMatched = LauncherViewModel.rankSearchResults(apps, "relogio", counts)
        assertEquals(1, accentMatched.size)
        assertEquals("pkg.relogio", accentMatched[0].packageName)
    }

    @Test
    fun `buildAlphabetIndex stays aligned when MindfulUsage card sits below favorites or in Solis section`() {
        val apps = listOf(
            AppInfo("pkg.a1", "Act", "Alpha"),
            AppInfo("pkg.c1", "Act", "Calendar"),
        )
        val favs = listOf(AppInfo("pkg.f1", "Act", "Fav1"))
        val usage = DailyUsageSnapshot(
            totalMillis = 3_600_000L,
            formattedTotal = "1h",
            topApps = listOf(AppUsageEntry("pkg.a1", "Alpha", 3_600_000L, "1h", 1f)),
        )

        val (_, belowIdx) = LauncherViewModel.buildAlphabetIndex(
            visibleApps = apps,
            favoritesCount = favs.size,
            showClock = true,
            hasUsageCardBelowFavorites = true,
        )
        val belowEntries = LauncherViewModel.buildHomeEntries(
            favorites = favs,
            visibleApps = apps,
            showClock = true,
            isBrowsingAllApps = true,
            dailyUsage = usage,
            mindfulPlacement = MindfulCardPlacement.BELOW_FAVORITES,
        )
        assertEquals("header_A", belowEntries[belowIdx['A']!!].key)
        assertEquals(HomeListEntry.SolisHeader, belowEntries[belowIdx[SOLIS_SUN]!!])

        val (_, solisIdx) = LauncherViewModel.buildAlphabetIndex(
            visibleApps = apps,
            favoritesCount = favs.size,
            showClock = true,
            hasUsageCardBelowFavorites = false,
        )
        val solisEntries = LauncherViewModel.buildHomeEntries(
            favorites = favs,
            visibleApps = apps,
            showClock = true,
            isBrowsingAllApps = true,
            dailyUsage = usage,
            mindfulPlacement = MindfulCardPlacement.SOLIS_SECTION,
        )
        assertEquals("header_A", solisEntries[solisIdx['A']!!].key)
        assertEquals(HomeListEntry.SolisHeader, solisEntries[solisIdx[SOLIS_SUN]!!])
    }

    @Test
    fun `buildAlphabetIndex accounts for favorite folders alongside pinned apps`() {
        val apps = listOf(
            AppInfo("pkg.a1", "Act", "Alpha"),
            AppInfo("pkg.b1", "Act", "Bank"),
        )
        val folder = FavoriteFolder("f1", "Bancos", listOf("pkg.b1"))
        val favs = listOf(AppInfo("pkg.a1", "Act", "Alpha"))
        val (_, indexMap) = LauncherViewModel.buildAlphabetIndex(
            visibleApps = apps,
            favoritesCount = 1 + favs.size,
            showClock = true,
        )
        val entries = LauncherViewModel.buildHomeEntries(
            favorites = favs,
            folders = listOf(folder to listOf(apps[1])),
            visibleApps = apps,
            showClock = true,
            isBrowsingAllApps = true,
        )
        assertEquals("folder_f1", entries[2].key)
        assertEquals("header_A", entries[indexMap['A']!!].key)
        assertEquals(HomeListEntry.SolisHeader, entries[indexMap[SOLIS_SUN]!!])
    }
}
