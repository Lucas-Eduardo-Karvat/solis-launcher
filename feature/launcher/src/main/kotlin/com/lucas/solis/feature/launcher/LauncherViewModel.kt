package com.lucas.solis.feature.launcher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.lucas.solis.core.data.AppRepository
import com.lucas.solis.core.model.AlphabetFontSize
import com.lucas.solis.core.model.AlphabetSide
import com.lucas.solis.core.model.AlphabetWaveIntensity
import com.lucas.solis.core.model.AppInfo
import com.lucas.solis.core.model.HomeWidgetSnapshot
import com.lucas.solis.core.model.IconSizeScale
import com.lucas.solis.core.model.IconVisualStyle
import com.lucas.solis.core.model.LauncherFont
import com.lucas.solis.core.model.LauncherPreferences
import com.lucas.solis.core.model.LauncherStylePreset
import com.lucas.solis.core.model.ListAlignment
import com.lucas.solis.core.model.ListDensity
import com.lucas.solis.core.model.NextAlarmInfo
import com.lucas.solis.core.model.TextSizeScale
import com.lucas.solis.core.model.WallpaperStyle
import com.lucas.solis.core.model.WeatherInfo
import com.lucas.solis.core.ui.AppIconCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Coordinates installed apps, favorites-first home mode, ★ + A-Z rail browsing,
 * pull-down search filtering, and full visual customization preferences.
 */
class LauncherViewModel(
    private val repository: AppRepository,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val isSearching = MutableStateFlow(false)
    private val isBrowsingAllApps = MutableStateFlow(false)
    private val selectedAppForMenu = MutableStateFlow<AppInfo?>(null)
    private val isSettingsOpen = MutableStateFlow(false)
    private val weatherState = MutableStateFlow<WeatherInfo?>(null)
    private val locationPermissionState = MutableStateFlow(repository.hasWeatherLocationPermission())

    init {
        refreshWeather(force = false)
    }

    private val widgetsFlow = combine(
        repository.nextAlarm(),
        weatherState,
        locationPermissionState,
    ) { alarm, weather, hasPermission ->
        HomeWidgetSnapshot(
            nextAlarm = alarm,
            weather = weather,
            hasLocationPermission = hasPermission,
        )
    }

    val uiState: StateFlow<LauncherUiState> = combine(
        repository.installedApps(onPackageChanged = AppIconCache::invalidate),
        repository.preferences,
        widgetsFlow,
        searchQuery,
        isSearching,
        isBrowsingAllApps,
        selectedAppForMenu,
        isSettingsOpen,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val allApps = values[0] as List<AppInfo>
        val prefs = values[1] as LauncherPreferences
        val widgets = values[2] as HomeWidgetSnapshot
        val query = values[3] as String
        val searching = values[4] as Boolean
        val browsingAll = values[5] as Boolean
        val selectedApp = values[6] as AppInfo?
        val settingsOpen = values[7] as Boolean

        val appByPackage = allApps.associateBy { it.packageName }
        val favorites = prefs.favoritePackages.mapNotNull { appByPackage[it] }
        val hiddenApps = allApps.filter { it.packageName in prefs.hiddenPackages }
        val visibleApps = allApps.filter { it.packageName !in prefs.hiddenPackages }

        val trimmedQuery = query.trim()
        val filtered = if (trimmedQuery.isEmpty()) {
            visibleApps
        } else {
            allApps.filter { it.label.contains(trimmedQuery, ignoreCase = true) }
        }

        val matchesSolisEntry = trimmedQuery.isEmpty() || (
            "solis launcher".contains(trimmedQuery, ignoreCase = true) ||
                "configurações".contains(trimmedQuery, ignoreCase = true) ||
                "configuracoes".contains(trimmedQuery, ignoreCase = true) ||
                "temas".contains(trimmedQuery, ignoreCase = true) ||
                "estilos".contains(trimmedQuery, ignoreCase = true)
            )

        val (letters, letterToIndex) = buildAlphabetIndex(
            visibleApps = visibleApps,
            favoritesCount = favorites.size,
            showClock = prefs.showClock,
        )
        val homeEntries = buildHomeEntries(
            favorites = favorites,
            visibleApps = visibleApps,
            showClock = prefs.showClock,
            isBrowsingAllApps = browsingAll,
        )

        LauncherUiState(
            favorites = favorites,
            visibleApps = visibleApps,
            hiddenApps = hiddenApps,
            filteredApps = filtered,
            homeEntries = homeEntries,
            showSolisSettingsInSearch = matchesSolisEntry,
            availableLetters = letters,
            letterToListIndex = letterToIndex,
            searchQuery = query,
            isSearching = searching,
            isBrowsingAllApps = browsingAll,
            preferences = prefs,
            widgets = widgets,
            selectedAppForMenu = selectedApp,
            isSettingsOpen = settingsOpen,
            isLoading = false,
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LauncherUiState(),
        )

    fun onAppClick(app: AppInfo) {
        repository.launchApp(app)
        if (isSearching.value) {
            searchQuery.value = ""
            isSearching.value = false
        }
        isBrowsingAllApps.value = false
    }

    fun onOpenSolisSettings() {
        if (isSearching.value) {
            searchQuery.value = ""
            isSearching.value = false
        }
        isSettingsOpen.value = true
    }

    fun setBrowsingAllApps(browsing: Boolean) {
        isBrowsingAllApps.value = browsing
    }

    fun onAppLongClick(app: AppInfo) {
        selectedAppForMenu.value = app
    }

    fun dismissAppMenu() {
        selectedAppForMenu.value = null
    }

    fun toggleFavorite(app: AppInfo) {
        viewModelScope.launch {
            repository.toggleFavorite(app.packageName)
            selectedAppForMenu.value = null
        }
    }

    fun moveFavorite(app: AppInfo, moveUp: Boolean) {
        viewModelScope.launch {
            repository.moveFavorite(app.packageName, moveUp)
        }
    }

    fun toggleHidden(app: AppInfo) {
        viewModelScope.launch {
            repository.toggleHidden(app.packageName)
            selectedAppForMenu.value = null
        }
    }

    fun openAppInfo(app: AppInfo) {
        selectedAppForMenu.value = null
        repository.openAppInfo(app.packageName)
    }

    fun uninstallApp(app: AppInfo) {
        selectedAppForMenu.value = null
        repository.requestUninstall(app.packageName)
    }

    fun onSearchToggle(active: Boolean) {
        isSearching.value = active
        if (!active) {
            searchQuery.value = ""
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onSearchSubmit() {
        val current = uiState.value
        val trimmed = current.searchQuery.trim()
        if (trimmed.isEmpty()) return
        when {
            current.filteredApps.size == 1 && !current.showSolisSettingsInSearch -> {
                onAppClick(current.filteredApps.first())
            }
            current.filteredApps.isEmpty() && current.showSolisSettingsInSearch -> {
                onOpenSolisSettings()
            }
        }
    }

    fun setSettingsOpen(open: Boolean) {
        isSettingsOpen.value = open
    }

    fun applyStylePreset(preset: LauncherStylePreset) {
        viewModelScope.launch { repository.applyStylePreset(preset) }
    }

    fun setWallpaperStyle(style: WallpaperStyle) {
        viewModelScope.launch { repository.setWallpaperStyle(style) }
    }

    fun setFontStyle(font: LauncherFont) {
        viewModelScope.launch { repository.setFontStyle(font) }
    }

    fun setIconStyle(style: IconVisualStyle) {
        viewModelScope.launch { repository.setIconStyle(style) }
    }

    fun setAlphabetSide(side: AlphabetSide) {
        viewModelScope.launch { repository.setAlphabetSide(side) }
    }

    fun setAlphabetAlwaysVisible(alwaysVisible: Boolean) {
        viewModelScope.launch { repository.setAlphabetAlwaysVisible(alwaysVisible) }
    }

    fun setAlphabetFontSize(size: AlphabetFontSize) {
        viewModelScope.launch { repository.setAlphabetFontSize(size) }
    }

    fun setAlphabetWaveIntensity(intensity: AlphabetWaveIntensity) {
        viewModelScope.launch { repository.setAlphabetWaveIntensity(intensity) }
    }

    fun setShowAlphabetBubble(show: Boolean) {
        viewModelScope.launch { repository.setShowAlphabetBubble(show) }
    }

    fun setAlphabetHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setAlphabetHapticsEnabled(enabled) }
    }

    fun setShowSearchIcon(show: Boolean) {
        viewModelScope.launch { repository.setShowSearchIcon(show) }
    }

    fun setShowClock(show: Boolean) {
        viewModelScope.launch { repository.setShowClock(show) }
    }

    fun setShowWidgets(show: Boolean) {
        viewModelScope.launch { repository.setShowWidgets(show) }
        if (show) refreshWeather(force = false)
    }

    fun onAlarmWidgetClick() {
        repository.openSystemAlarms()
    }

    fun refreshWeather(force: Boolean = true) {
        locationPermissionState.value = repository.hasWeatherLocationPermission()
        if (!locationPermissionState.value) {
            weatherState.value = null
            return
        }
        viewModelScope.launch {
            weatherState.value = repository.fetchCurrentWeather(forceRefresh = force)
        }
    }

    fun setUse24HourFormat(use24Hour: Boolean) {
        viewModelScope.launch { repository.setUse24HourFormat(use24Hour) }
    }

    fun setListDensity(density: ListDensity) {
        viewModelScope.launch { repository.setListDensity(density) }
    }

    fun setListAlignment(alignment: ListAlignment) {
        viewModelScope.launch { repository.setListAlignment(alignment) }
    }

    fun setTextSizeScale(scale: TextSizeScale) {
        viewModelScope.launch { repository.setTextSizeScale(scale) }
    }

    fun setIconSizeScale(scale: IconSizeScale) {
        viewModelScope.launch { repository.setIconSizeScale(scale) }
    }

    fun resetCustomizationToDefaults() {
        viewModelScope.launch { repository.resetCustomizationToDefaults() }
    }

    companion object {
        /**
         * Builds the ★ + A-Z symbol list and computes the exact LazyColumn item indices
         * inside the unified continuous list (Clock + ★ FAVORITOS section + A-Z sections).
         */
        internal fun buildAlphabetIndex(
            visibleApps: List<AppInfo>,
            favoritesCount: Int = 0,
            showClock: Boolean = true,
        ): Pair<List<Char>, Map<Char, Int>> {
            val letters = mutableListOf(FAVORITES_STAR)
            val indexMap = linkedMapOf<Char, Int>()
            indexMap[FAVORITES_STAR] = 0

            val clockItems = if (showClock) 1 else 0
            val favoritesHeaderItems = 1 // "★ FAVORITOS" section header
            val favoritesBodyItems = if (favoritesCount > 0) favoritesCount else 1 // inline empty hint
            var offset = clockItems + favoritesHeaderItems + favoritesBodyItems
            var lastLetter: Char? = null

            for (app in visibleApps) {
                if (app.indexLetter != lastLetter) {
                    lastLetter = app.indexLetter
                    letters.add(app.indexLetter)
                    indexMap[app.indexLetter] = offset
                    offset += 1 // section letter header
                }
                offset += 1 // app row item
            }

            // Trailing ☀ symbol jumps straight to the Solis apps section at the end of the list
            letters.add(SOLIS_SUN)
            indexMap[SOLIS_SUN] = offset

            return letters to indexMap
        }

        /**
         * Builds the flat precomputed [HomeListEntry] list matching [buildAlphabetIndex] 1:1.
         */
        internal fun buildHomeEntries(
            favorites: List<AppInfo>,
            visibleApps: List<AppInfo>,
            showClock: Boolean,
            isBrowsingAllApps: Boolean,
        ): List<HomeListEntry> {
            val capacity = if (isBrowsingAllApps) visibleApps.size + favorites.size + 32 else favorites.size + 3
            val entries = ArrayList<HomeListEntry>(capacity)

            if (showClock) {
                entries.add(HomeListEntry.Clock)
            }
            if (isBrowsingAllApps) {
                entries.add(HomeListEntry.FavoritesHeader)
            }
            if (favorites.isNotEmpty()) {
                for (app in favorites) {
                    entries.add(HomeListEntry.AppRow(app = app, key = "fav_${app.componentKey}"))
                }
            } else if (!isBrowsingAllApps) {
                entries.add(HomeListEntry.EmptyFavoritesCard)
            } else {
                entries.add(HomeListEntry.EmptyFavoritesInline)
            }

            if (isBrowsingAllApps) {
                var currentLetter: Char? = null
                for (app in visibleApps) {
                    if (app.indexLetter != currentLetter) {
                        currentLetter = app.indexLetter
                        entries.add(
                            HomeListEntry.SectionTitle(
                                title = currentLetter.toString(),
                                key = "header_$currentLetter",
                                topPaddingDp = 14,
                            ),
                        )
                    }
                    entries.add(HomeListEntry.AppRow(app = app, key = "app_${app.componentKey}"))
                }
                entries.add(HomeListEntry.SolisHeader)
                entries.add(HomeListEntry.SolisEntry)
            } else {
                entries.add(HomeListEntry.BottomSpacer)
            }

            return entries
        }

        fun factory(repository: AppRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LauncherViewModel(repository) as T
                }
            }
    }
}
