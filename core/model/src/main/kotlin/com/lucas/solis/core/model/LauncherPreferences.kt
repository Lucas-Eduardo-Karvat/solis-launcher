package com.lucas.solis.core.model

/**
 * User preferences persisted locally for the Solis Launcher experience.
 */
data class LauncherPreferences(
    val favoritePackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val stylePreset: LauncherStylePreset = LauncherStylePreset.CLASSIC_SYSTEM,
    val wallpaperStyle: WallpaperStyle = WallpaperStyle.SYSTEM_WALLPAPER,
    val fontStyle: LauncherFont = LauncherFont.JAKARTA_SANS,
    val iconStyle: IconVisualStyle = IconVisualStyle.ORIGINAL,
    val alphabetSide: AlphabetSide = AlphabetSide.RIGHT,
    val alphabetAlwaysVisible: Boolean = false,
    val showSearchIcon: Boolean = true,
    val showClock: Boolean = true,
    val use24HourFormat: Boolean = true,
    val listDensity: ListDensity = ListDensity.NORMAL,
    val listAlignment: ListAlignment = ListAlignment.START,
    val textSizeScale: TextSizeScale = TextSizeScale.MEDIUM,
    val iconSizeScale: IconSizeScale = IconSizeScale.MEDIUM,
)
