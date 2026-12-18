package com.lucas.solis.core.model

/**
 * User preferences persisted locally for the Solis Launcher experience.
 */
data class LauncherPreferences(
    val favoritePackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val alphabetSide: AlphabetSide = AlphabetSide.RIGHT,
    val showAppIcons: Boolean = true,
)
