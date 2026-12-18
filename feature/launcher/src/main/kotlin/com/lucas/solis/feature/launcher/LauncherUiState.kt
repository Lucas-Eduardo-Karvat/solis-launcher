package com.lucas.solis.feature.launcher

import com.lucas.solis.core.model.AppInfo
import com.lucas.solis.core.model.LauncherPreferences

/**
 * Immutable UI state for the Solis Launcher home screen.
 */
data class LauncherUiState(
    val favorites: List<AppInfo> = emptyList(),
    val visibleApps: List<AppInfo> = emptyList(),
    val hiddenApps: List<AppInfo> = emptyList(),
    val filteredApps: List<AppInfo> = emptyList(),
    val showSolisSettingsInSearch: Boolean = false,
    val availableLetters: List<Char> = listOf(FAVORITES_STAR),
    val letterToListIndex: Map<Char, Int> = mapOf(FAVORITES_STAR to 0),
    val searchQuery: String = "",
    val isSearching: Boolean = false,
    val isBrowsingAllApps: Boolean = false,
    val preferences: LauncherPreferences = LauncherPreferences(),
    val selectedAppForMenu: AppInfo? = null,
    val isSettingsOpen: Boolean = false,
    val isLoading: Boolean = true,
)
