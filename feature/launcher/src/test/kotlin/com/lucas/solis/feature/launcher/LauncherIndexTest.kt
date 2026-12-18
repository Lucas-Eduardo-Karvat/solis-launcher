package com.lucas.solis.feature.launcher

import com.lucas.solis.core.model.AppInfo
import com.lucas.solis.core.model.IconVisualStyle
import com.lucas.solis.core.model.LauncherFont
import com.lucas.solis.core.model.LauncherPreferences
import com.lucas.solis.core.model.LauncherStylePreset
import com.lucas.solis.core.model.WallpaperStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    fun `buildAlphabetIndex computes exact LazyColumn offsets with clock and favorites`() {
        val apps = listOf(
            AppInfo("pkg.a1", "Act", "Alpha"),
            AppInfo("pkg.a2", "Act", "Amazon"),
            AppInfo("pkg.c1", "Act", "Calendar"),
        )

        // Clock(0), FavHeader(1), Fav1(2), Fav2(3) -> 'A' header at 4, Alpha at 5, Amazon at 6, 'C' header at 7
        val (letters, indexMap) = LauncherViewModel.buildAlphabetIndex(
            showClock = true,
            favoritesCount = 2,
            visibleApps = apps,
        )

        assertEquals(listOf('A', 'C'), letters)
        assertEquals(4, indexMap['A'])
        assertEquals(7, indexMap['C'])
    }

    @Test
    fun `buildAlphabetIndex computes exact LazyColumn offsets without clock and favorites`() {
        val apps = listOf(
            AppInfo("pkg.b1", "Act", "Browser"),
            AppInfo("pkg.d1", "Act", "Drive"),
        )

        // No clock, no favorites -> 'B' header at 0, Browser at 1, 'D' header at 2
        val (letters, indexMap) = LauncherViewModel.buildAlphabetIndex(
            showClock = false,
            favoritesCount = 0,
            visibleApps = apps,
        )

        assertEquals(listOf('B', 'D'), letters)
        assertEquals(0, indexMap['B'])
        assertEquals(2, indexMap['D'])
    }

    @Test
    fun `default preferences hide alphabet rail by default and ship six style presets`() {
        val defaults = LauncherPreferences()
        assertFalse(defaults.alphabetAlwaysVisible)
        assertTrue(LauncherStylePreset.entries.size >= 6)

        assertEquals(WallpaperStyle.CARTOON_SKY, LauncherStylePreset.CARTOON.defaultWallpaper)
        assertEquals(LauncherFont.FREDOKA, LauncherStylePreset.CARTOON.defaultFont)
        assertEquals(IconVisualStyle.CARTOON_STICKER, LauncherStylePreset.CARTOON.defaultIconStyle)

        assertEquals(WallpaperStyle.SOPHISTICATED_NOIR, LauncherStylePreset.SOPHISTICATED.defaultWallpaper)
        assertEquals(LauncherFont.PLAYFAIR_SERIF, LauncherStylePreset.SOPHISTICATED.defaultFont)
    }
}
