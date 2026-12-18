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
    fun `default preferences hide alphabet rail and ship eight Niagara-inspired suites`() {
        val defaults = LauncherPreferences()
        assertFalse(defaults.alphabetAlwaysVisible)
        assertFalse(defaults.showSearchIcon)
        assertFalse(defaults.homeFavoritesOnly)

        assertEquals(8, LauncherStylePreset.entries.size)
        assertEquals(8, WallpaperStyle.entries.size)
        assertEquals(7, IconVisualStyle.entries.size)

        assertEquals(IconVisualStyle.LAWN_LINE, LauncherStylePreset.NATURE.defaultIconStyle)
        assertEquals(IconVisualStyle.NIAGARA_DOTS, LauncherStylePreset.MINIMAL_BW.defaultIconStyle)
        assertEquals(IconVisualStyle.SOFT_STICKER, LauncherStylePreset.CARTOON.defaultIconStyle)
        assertEquals(IconVisualStyle.PASTEL_TONAL, LauncherStylePreset.COLORFUL.defaultIconStyle)
        assertEquals(IconVisualStyle.FROSTED_GLASS, LauncherStylePreset.SOLIS_HORIZON.defaultIconStyle)
        assertEquals(IconVisualStyle.LAWN_LINE, LauncherStylePreset.SOPHISTICATED.defaultIconStyle)
        assertTrue(LauncherFont.entries.size >= 5)
    }
}
