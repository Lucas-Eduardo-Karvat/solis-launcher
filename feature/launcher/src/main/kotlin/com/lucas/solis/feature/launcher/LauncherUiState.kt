package com.lucas.solis.feature.launcher

import androidx.compose.runtime.Immutable
import com.lucas.solis.core.model.AppInfo
import com.lucas.solis.core.model.AppShortcutInfo
import com.lucas.solis.core.model.DailyUsageSnapshot
import com.lucas.solis.core.model.FavoriteFolder
import com.lucas.solis.core.model.HomeWidgetSnapshot
import com.lucas.solis.core.model.LauncherPreferences

/**
 * Precomputed, typed entries for the unified Home LazyColumn so Compose can recycle
 * subcompositions by [contentType] without rebuilding 200+ item lambdas on the UI thread.
 */
@Immutable
sealed interface HomeListEntry {
    val key: String
    val contentType: Int

    @Immutable
    data object Clock : HomeListEntry {
        override val key: String = "clock_header"
        override val contentType: Int = TYPE_CLOCK
    }

    @Immutable
    data object FavoritesHeader : HomeListEntry {
        override val key: String = "header_favorites_star"
        override val contentType: Int = TYPE_FAVORITES_HEADER
    }

    @Immutable
    data class AppRow(
        val app: AppInfo,
        override val key: String,
    ) : HomeListEntry {
        override val contentType: Int = TYPE_APP_ROW
    }

    @Immutable
    data class SectionTitle(
        val title: String,
        override val key: String,
        val topPaddingDp: Int = 14,
    ) : HomeListEntry {
        override val contentType: Int = TYPE_SECTION_HEADER
    }

    @Immutable
    data object EmptyFavoritesCard : HomeListEntry {
        override val key: String = "empty_favorites_hint"
        override val contentType: Int = TYPE_EMPTY_CARD
    }

    @Immutable
    data object EmptyFavoritesInline : HomeListEntry {
        override val key: String = "empty_favorites_inline"
        override val contentType: Int = TYPE_EMPTY_INLINE
    }

    @Immutable
    data object SolisHeader : HomeListEntry {
        override val key: String = "solis_section_header"
        override val contentType: Int = TYPE_SOLIS_HEADER
    }

    @Immutable
    data object SolisEntry : HomeListEntry {
        override val key: String = "solis_launcher_entry"
        override val contentType: Int = TYPE_SOLIS_ENTRY
    }

    @Immutable
    data class FolderRow(
        val folder: FavoriteFolder,
        val memberApps: List<AppInfo>,
    ) : HomeListEntry {
        override val key: String = "folder_${folder.id}"
        override val contentType: Int = TYPE_FOLDER_ROW
    }

    @Immutable
    data class MindfulUsage(
        val snapshot: DailyUsageSnapshot,
    ) : HomeListEntry {
        override val key: String = "mindful_usage_card"
        override val contentType: Int = TYPE_MINDFUL_USAGE
    }

    @Immutable
    data object BottomSpacer : HomeListEntry {
        override val key: String = "home_empty_longpress_area"
        override val contentType: Int = TYPE_SPACER
    }

    companion object {
        const val TYPE_CLOCK = 1
        const val TYPE_FAVORITES_HEADER = 2
        const val TYPE_APP_ROW = 3
        const val TYPE_SECTION_HEADER = 4
        const val TYPE_EMPTY_CARD = 5
        const val TYPE_EMPTY_INLINE = 6
        const val TYPE_SOLIS_ENTRY = 7
        const val TYPE_SPACER = 8
        const val TYPE_SOLIS_HEADER = 9
        const val TYPE_MINDFUL_USAGE = 12
        const val TYPE_FOLDER_ROW = 13
    }
}

/**
 * Immutable UI state for the Solis Launcher home screen.
 */
@Immutable
data class LauncherUiState(
    val favorites: List<AppInfo> = emptyList(),
    val visibleApps: List<AppInfo> = emptyList(),
    val hiddenApps: List<AppInfo> = emptyList(),
    val filteredApps: List<AppInfo> = emptyList(),
    val homeEntries: List<HomeListEntry> = emptyList(),
    val showSolisSettingsInSearch: Boolean = false,
    val availableLetters: List<Char> = listOf(FAVORITES_STAR, SOLIS_SUN),
    val letterToListIndex: Map<Char, Int> = mapOf(FAVORITES_STAR to 0, SOLIS_SUN to 1),
    val searchQuery: String = "",
    val calculatorResult: CalculatorResult? = null,
    val isSearching: Boolean = false,
    val isBrowsingAllApps: Boolean = false,
    val homeResetTick: Int = 0,
    val preferences: LauncherPreferences = LauncherPreferences(),
    val widgets: HomeWidgetSnapshot = HomeWidgetSnapshot(),
    val selectedAppForMenu: AppInfo? = null,
    val selectedAppShortcuts: List<AppShortcutInfo> = emptyList(),
    val openFolder: Pair<FavoriteFolder, List<AppInfo>>? = null,
    val pendingMindfulPauseApp: AppInfo? = null,
    val isSettingsOpen: Boolean = false,
    val isLoading: Boolean = true,
)
