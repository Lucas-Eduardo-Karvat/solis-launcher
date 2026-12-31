package com.lucas.solis.core.model

/**
 * User preferences persisted locally for the Solis Launcher experience.
 */
data class LauncherPreferences(
    val favoritePackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val stylePreset: LauncherStylePreset = LauncherStylePreset.NATURE,
    val wallpaperStyle: WallpaperStyle = WallpaperStyle.NATURE_FOREST,
    val fontStyle: LauncherFont = LauncherFont.QUICKSAND,
    val iconStyle: IconVisualStyle = IconVisualStyle.LAWN_LINE,
    val alphabetSide: AlphabetSide = AlphabetSide.RIGHT,
    val alphabetAlwaysVisible: Boolean = false,
    val alphabetFontSize: AlphabetFontSize = AlphabetFontSize.MEDIUM,
    val alphabetWaveIntensity: AlphabetWaveIntensity = AlphabetWaveIntensity.NORMAL,
    val showAlphabetBubble: Boolean = true,
    val alphabetHapticsEnabled: Boolean = true,
    val showSearchIcon: Boolean = false,
    val showClock: Boolean = true,
    val showWidgets: Boolean = true,
    val showCalendarWidget: Boolean = true,
    val showMindfulUsageCard: Boolean = true,
    val mindfulCardPlacement: MindfulCardPlacement = MindfulCardPlacement.BELOW_FAVORITES,
    val mindfulPausePackages: Set<String> = emptySet(),
    val use24HourFormat: Boolean = true,
    val listDensity: ListDensity = ListDensity.NORMAL,
    val listAlignment: ListAlignment = ListAlignment.START,
    val textSizeScale: TextSizeScale = TextSizeScale.MEDIUM,
    val iconSizeScale: IconSizeScale = IconSizeScale.MEDIUM,
    val weatherUseFixedLocation: Boolean = true,
    val weatherCityName: String = "",
    val weatherLatitude: Double? = null,
    val weatherLongitude: Double? = null,
    val customWallpaperVersion: Int = 0,
    val customAppLabels: Map<String, String> = emptyMap(),
    val favoriteFolders: List<FavoriteFolder> = emptyList(),
    val appLaunchCounts: Map<String, Int> = emptyMap(),
)
