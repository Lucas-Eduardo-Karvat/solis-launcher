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
    fun `buildAlphabetIndex prepends favorites star and computes exact AllApps LazyColumn offsets`() {
        val apps = listOf(
            AppInfo("pkg.a1", "Act", "Alpha"),
            AppInfo("pkg.a2", "Act", "Amazon"),
            AppInfo("pkg.c1", "Act", "Calendar"),
        )

        // AllApps LazyColumn: BackPill(0), 'A' header(1), Alpha(2), Amazon(3), 'C' header(4), Calendar(5)
        val (letters, indexMap) = LauncherViewModel.buildAlphabetIndex(visibleApps = apps)

        assertEquals(listOf(FAVORITES_STAR, 'A', 'C'), letters)
        assertEquals(0, indexMap[FAVORITES_STAR])
        assertEquals(1, indexMap['A'])
        assertEquals(4, indexMap['C'])
    }

    @Test
    fun `buildAlphabetIndex returns star even when visible apps list is empty`() {
        val (letters, indexMap) = LauncherViewModel.buildAlphabetIndex(visibleApps = emptyList())
        assertEquals(listOf(FAVORITES_STAR), letters)
        assertEquals(0, indexMap[FAVORITES_STAR])
    }

    @Test
    fun `default preferences hide alphabet rail and search icon and ship eight suites`() {
        val defaults = LauncherPreferences()
        assertFalse(defaults.alphabetAlwaysVisible)
        assertFalse(defaults.showSearchIcon)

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
