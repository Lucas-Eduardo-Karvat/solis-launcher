package com.lucas.solis.core.data

import com.lucas.solis.core.model.AlphabetFontSize
import com.lucas.solis.core.model.AlphabetSide
import com.lucas.solis.core.model.AlphabetWaveIntensity
import com.lucas.solis.core.model.FavoriteFolder
import com.lucas.solis.core.model.IconVisualStyle
import com.lucas.solis.core.model.LauncherPreferences
import com.lucas.solis.core.model.LauncherStylePreset
import com.lucas.solis.core.model.MindfulCardPlacement
import com.lucas.solis.core.model.WallpaperStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class BackupManagerTest {

    @Test
    fun `exportToJson and importFromJson preserve complete user configuration`() {
        val original = LauncherPreferences(
            favoritePackages = listOf("com.whatsapp", "com.android.chrome"),
            hiddenPackages = setOf("com.bloat.app"),
            stylePreset = LauncherStylePreset.WEBB_COSMOS,
            wallpaperStyle = WallpaperStyle.WEBB_COSMOS,
            iconStyle = IconVisualStyle.SOLIS_GOLD,
            alphabetSide = AlphabetSide.LEFT,
            alphabetFontSize = AlphabetFontSize.SMALL,
            alphabetWaveIntensity = AlphabetWaveIntensity.INTENSE,
            weatherUseFixedLocation = true,
            weatherCityName = "Curitiba",
            weatherLatitude = -25.4284,
            weatherLongitude = -49.2733,
            mindfulCardPlacement = MindfulCardPlacement.SOLIS_SECTION,
            mindfulPausePackages = setOf("com.instagram.android"),
            customAppLabels = mapOf("com.whatsapp" to "Zap", "com.android.chrome" to "Web"),
            favoriteFolders = listOf(
                FavoriteFolder("f1", "Bancos", listOf("com.nu.production", "br.com.intermedium")),
            ),
        )

        val json = BackupManager.exportToJson(original)
        val restored = BackupManager.importFromJson(json)
        assertNotNull(restored)
        assertEquals(original.favoritePackages, restored!!.favoritePackages)
        assertEquals(original.hiddenPackages, restored.hiddenPackages)
        assertEquals(original.stylePreset, restored.stylePreset)
        assertEquals(original.iconStyle, restored.iconStyle)
        assertEquals(original.alphabetSide, restored.alphabetSide)
        assertEquals("Curitiba", restored.weatherCityName)
        assertEquals(-25.4284, restored.weatherLatitude!!, 0.0001)
        assertEquals(original.customAppLabels, restored.customAppLabels)
        assertEquals(1, restored.favoriteFolders.size)
        assertEquals("Bancos", restored.favoriteFolders[0].name)
        assertEquals(listOf("com.nu.production", "br.com.intermedium"), restored.favoriteFolders[0].memberKeys)
        assertEquals(original.mindfulPausePackages, restored.mindfulPausePackages)
    }

    @Test
    fun `importFromJson returns null for invalid json`() {
        assertNull(BackupManager.importFromJson("invalid"))
        assertNull(BackupManager.importFromJson("{}"))
    }
}
