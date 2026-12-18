package com.lucas.solis.feature.launcher

import com.lucas.solis.core.model.AppInfo
import org.junit.Assert.assertEquals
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
    fun `buildAlphabetIndex computes exact LazyColumn offsets with favorites`() {
        val apps = listOf(
            AppInfo("pkg.a1", "Act", "Alpha"),
            AppInfo("pkg.a2", "Act", "Amazon"),
            AppInfo("pkg.c1", "Act", "Calendar"),
        )

        // Clock(0), FavHeader(1), Fav1(2), Fav2(3) -> 'A' header at 4, Alpha at 5, Amazon at 6, 'C' header at 7
        val (letters, indexMap) = LauncherViewModel.buildAlphabetIndex(
            favoritesCount = 2,
            visibleApps = apps,
        )

        assertEquals(listOf('A', 'C'), letters)
        assertEquals(4, indexMap['A'])
        assertEquals(7, indexMap['C'])
    }

    @Test
    fun `buildAlphabetIndex computes exact LazyColumn offsets without favorites`() {
        val apps = listOf(
            AppInfo("pkg.b1", "Act", "Browser"),
        )

        // Clock(0) -> 'B' header at 1
        val (letters, indexMap) = LauncherViewModel.buildAlphabetIndex(
            favoritesCount = 0,
            visibleApps = apps,
        )

        assertEquals(listOf('B'), letters)
        assertEquals(1, indexMap['B'])
    }
}
