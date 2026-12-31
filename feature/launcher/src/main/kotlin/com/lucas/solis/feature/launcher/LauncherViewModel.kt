package com.lucas.solis.feature.launcher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.lucas.solis.core.data.AppRepository
import com.lucas.solis.core.model.ActiveMediaSessionInfo
import com.lucas.solis.core.model.AlphabetFontSize
import com.lucas.solis.core.model.AlphabetSide
import com.lucas.solis.core.model.AlphabetWaveIntensity
import com.lucas.solis.core.model.AppInfo
import com.lucas.solis.core.model.AppNotificationBadge
import com.lucas.solis.core.model.AppShortcutInfo
import com.lucas.solis.core.model.CalendarEventInfo
import com.lucas.solis.core.model.DailyUsageSnapshot
import com.lucas.solis.core.model.FavoriteFolder
import com.lucas.solis.core.model.GeocodedCity
import com.lucas.solis.core.model.HomeWidgetSnapshot
import com.lucas.solis.core.model.IconSizeScale
import com.lucas.solis.core.model.IconVisualStyle
import com.lucas.solis.core.model.LauncherFont
import com.lucas.solis.core.model.LauncherPreferences
import com.lucas.solis.core.model.LauncherStylePreset
import com.lucas.solis.core.model.ListAlignment
import com.lucas.solis.core.model.ListDensity
import com.lucas.solis.core.model.MindfulCardPlacement
import com.lucas.solis.core.model.NextAlarmInfo
import com.lucas.solis.core.model.TextSizeScale
import com.lucas.solis.core.model.WallpaperStyle
import com.lucas.solis.core.model.WeatherInfo
import com.lucas.solis.core.ui.AppIconCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.Collator
import java.text.Normalizer
import java.util.Locale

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
    private val homeResetTick = MutableStateFlow(0)
    private val selectedAppForMenu = MutableStateFlow<AppInfo?>(null)
    private val selectedAppShortcuts = MutableStateFlow<List<AppShortcutInfo>>(emptyList())
    private val openFolderId = MutableStateFlow<String?>(null)
    private val pendingMindfulPauseApp = MutableStateFlow<AppInfo?>(null)
    private val isSettingsOpen = MutableStateFlow(false)
    private val weatherState = MutableStateFlow<WeatherInfo?>(null)
    private val calendarEventState = MutableStateFlow<CalendarEventInfo?>(null)
    private val dailyUsageState = MutableStateFlow<DailyUsageSnapshot?>(null)
    private val locationPermissionState = MutableStateFlow(repository.hasWeatherLocationPermission())
    private val calendarPermissionState = MutableStateFlow(repository.hasCalendarPermission())
    private val usagePermissionState = MutableStateFlow(repository.hasUsageAccessPermission())
    private val notificationPermissionState = MutableStateFlow(false)
    @Volatile
    private var latestInstalledLabels: Map<String, String> = emptyMap()

    private data class WeatherConfigKey(
        val showWidgets: Boolean,
        val useFixed: Boolean,
        val cityName: String,
        val lat: Double?,
        val lon: Double?,
    )

    init {
        viewModelScope.launch {
            repository.preferences
                .map { prefs ->
                    WeatherConfigKey(
                        showWidgets = prefs.showWidgets,
                        useFixed = prefs.weatherUseFixedLocation,
                        cityName = prefs.weatherCityName,
                        lat = prefs.weatherLatitude,
                        lon = prefs.weatherLongitude,
                    )
                }
                .distinctUntilChanged()
                .collectLatest { cfg ->
                    locationPermissionState.value = repository.hasWeatherLocationPermission()
                    if (!cfg.showWidgets) {
                        weatherState.value = null
                    } else {
                        weatherState.value = repository.fetchCurrentWeather(
                            forceRefresh = false,
                            useFixedLocation = cfg.useFixed,
                            fixedCityName = cfg.cityName,
                            fixedLatitude = cfg.lat,
                            fixedLongitude = cfg.lon,
                        )
                    }
                }
        }
    }

    private val widgetsFlow = combine(
        repository.nextAlarm(),
        weatherState,
        calendarEventState,
        dailyUsageState,
        repository.notificationBadges,
        repository.activeMedia,
        locationPermissionState,
        calendarPermissionState,
        usagePermissionState,
        notificationPermissionState,
    ) { vals ->
        @Suppress("UNCHECKED_CAST")
        HomeWidgetSnapshot(
            nextAlarm = vals[0] as NextAlarmInfo?,
            weather = vals[1] as WeatherInfo?,
            nextCalendarEvent = vals[2] as CalendarEventInfo?,
            dailyUsage = vals[3] as DailyUsageSnapshot?,
            notificationBadges = vals[4] as Map<String, AppNotificationBadge>,
            activeMedia = vals[5] as ActiveMediaSessionInfo?,
            hasLocationPermission = vals[6] as Boolean,
            hasCalendarPermission = vals[7] as Boolean,
            hasUsagePermission = vals[8] as Boolean,
            hasNotificationPermission = vals[9] as Boolean,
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
        selectedAppShortcuts,
        openFolderId,
        pendingMindfulPauseApp,
        isSettingsOpen,
        homeResetTick,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val rawAllApps = values[0] as List<AppInfo>
        val prefs = values[1] as LauncherPreferences
        val widgets = values[2] as HomeWidgetSnapshot
        val query = values[3] as String
        val searching = values[4] as Boolean
        val browsingAll = values[5] as Boolean
        val selectedApp = values[6] as AppInfo?
        @Suppress("UNCHECKED_CAST")
        val shortcuts = values[7] as List<AppShortcutInfo>
        val activeFolderId = values[8] as String?
        val pauseApp = values[9] as AppInfo?
        val settingsOpen = values[10] as Boolean
        val resetTick = values[11] as Int

        val allApps = if (prefs.customAppLabels.isEmpty()) {
            rawAllApps
        } else {
            val collator = Collator.getInstance(Locale.getDefault()).apply {
                strength = Collator.PRIMARY
            }
            rawAllApps
                .map { app ->
                    val custom = prefs.customAppLabels[app.preferenceKey]
                    if (custom != null) {
                        app.copy(
                            label = custom,
                            indexLetter = AppInfo.computeIndexLetter(custom),
                        )
                    } else {
                        app
                    }
                }
                .sortedWith { a, b -> collator.compare(a.label, b.label) }
        }

        latestInstalledLabels = allApps.associate { it.packageName to it.label }

        val appByKey = allApps.associateBy { it.preferenceKey }
        val favorites = prefs.favoritePackages.mapNotNull { appByKey[it] }
        val resolvedFolders = prefs.favoriteFolders.mapNotNull { folder ->
            val members = folder.memberKeys.mapNotNull { appByKey[it] }
            if (members.isNotEmpty()) folder to members else null
        }
        val openFolderPair = activeFolderId?.let { id ->
            resolvedFolders.firstOrNull { it.first.id == id }
        }
        val hiddenApps = allApps.filter { it.preferenceKey in prefs.hiddenPackages }
        val visibleApps = allApps.filter { it.preferenceKey !in prefs.hiddenPackages }

        val trimmedQuery = query.trim()
        val filtered = if (trimmedQuery.isEmpty()) {
            visibleApps
        } else {
            rankSearchResults(
                apps = allApps,
                query = trimmedQuery,
                launchCounts = prefs.appLaunchCounts,
            )
        }
        val calculatorResult = if (searching && trimmedQuery.isNotEmpty()) {
            CalculatorEvaluator.evaluate(trimmedQuery)
        } else {
            null
        }

        val matchesSolisEntry = trimmedQuery.isEmpty() || (
            "solis launcher".contains(trimmedQuery, ignoreCase = true) ||
                "configurações".contains(trimmedQuery, ignoreCase = true) ||
                "configuracoes".contains(trimmedQuery, ignoreCase = true) ||
                "temas".contains(trimmedQuery, ignoreCase = true) ||
                "estilos".contains(trimmedQuery, ignoreCase = true)
            )

        val activeUsageCard = if (prefs.showMindfulUsageCard) widgets.dailyUsage else null
        val usageBelowFavorites = activeUsageCard != null &&
            prefs.mindfulCardPlacement == MindfulCardPlacement.BELOW_FAVORITES

        val (letters, letterToIndex) = buildAlphabetIndex(
            visibleApps = visibleApps,
            favoritesCount = resolvedFolders.size + favorites.size,
            showClock = prefs.showClock,
            hasUsageCardBelowFavorites = usageBelowFavorites,
        )
        val homeEntries = buildHomeEntries(
            favorites = favorites,
            folders = resolvedFolders,
            visibleApps = visibleApps,
            showClock = prefs.showClock,
            isBrowsingAllApps = browsingAll,
            dailyUsage = activeUsageCard,
            mindfulPlacement = prefs.mindfulCardPlacement,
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
            calculatorResult = calculatorResult,
            isSearching = searching,
            isBrowsingAllApps = browsingAll,
            homeResetTick = resetTick,
            preferences = prefs,
            widgets = widgets,
            selectedAppForMenu = selectedApp,
            selectedAppShortcuts = shortcuts,
            openFolder = openFolderPair,
            pendingMindfulPauseApp = pauseApp,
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
        if (app.preferenceKey in uiState.value.preferences.mindfulPausePackages) {
            pendingMindfulPauseApp.value = app
            return
        }
        launchAppImmediate(app)
    }

    fun confirmMindfulPauseLaunch() {
        val app = pendingMindfulPauseApp.value ?: return
        pendingMindfulPauseApp.value = null
        launchAppImmediate(app)
    }

    fun dismissMindfulPause() {
        pendingMindfulPauseApp.value = null
    }

    private fun launchAppImmediate(app: AppInfo) {
        val launched = repository.launchApp(app)
        if (launched) {
            viewModelScope.launch { repository.incrementAppLaunchCount(app.preferenceKey) }
        }
        if (isSearching.value) {
            searchQuery.value = ""
            isSearching.value = false
        }
        isBrowsingAllApps.value = false
        homeResetTick.value += 1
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
        if (!browsing) {
            homeResetTick.value += 1
        }
    }

    fun returnToHomeTop() {
        selectedAppForMenu.value = null
        selectedAppShortcuts.value = emptyList()
        openFolderId.value = null
        pendingMindfulPauseApp.value = null
        isSettingsOpen.value = false
        if (isSearching.value) {
            searchQuery.value = ""
            isSearching.value = false
        }
        isBrowsingAllApps.value = false
        homeResetTick.value += 1
    }

    fun openFolder(folderId: String) {
        openFolderId.value = folderId
    }

    fun dismissFolder() {
        openFolderId.value = null
    }

    fun setCustomAppLabel(app: AppInfo, customLabel: String?) {
        viewModelScope.launch {
            repository.setCustomAppLabel(app.preferenceKey, customLabel)
            selectedAppForMenu.value = null
            selectedAppShortcuts.value = emptyList()
        }
    }

    fun saveFavoriteFolder(folder: FavoriteFolder) {
        viewModelScope.launch { repository.saveFavoriteFolder(folder) }
    }

    fun deleteFavoriteFolder(folderId: String) {
        viewModelScope.launch {
            if (openFolderId.value == folderId) openFolderId.value = null
            repository.deleteFavoriteFolder(folderId)
        }
    }

    fun exportBackupJson(): String = repository.exportBackupJson(uiState.value.preferences)

    suspend fun importBackupJson(rawJson: String): Boolean = repository.importBackupJson(rawJson)

    fun onAppLongClick(app: AppInfo) {
        selectedAppForMenu.value = app
        selectedAppShortcuts.value = emptyList()
        viewModelScope.launch {
            val loaded = repository.loadAppShortcuts(app)
            if (selectedAppForMenu.value == app) {
                selectedAppShortcuts.value = loaded
            }
        }
    }

    fun dismissAppMenu() {
        selectedAppForMenu.value = null
        selectedAppShortcuts.value = emptyList()
    }

    fun launchShortcut(shortcut: AppShortcutInfo) {
        selectedAppForMenu.value = null
        selectedAppShortcuts.value = emptyList()
        repository.launchShortcut(shortcut)
    }

    fun toggleFavorite(app: AppInfo) {
        viewModelScope.launch {
            repository.toggleFavorite(app.preferenceKey)
            selectedAppForMenu.value = null
            selectedAppShortcuts.value = emptyList()
        }
    }

    fun moveFavorite(app: AppInfo, moveUp: Boolean) {
        viewModelScope.launch {
            repository.moveFavorite(app.preferenceKey, moveUp)
        }
    }

    fun toggleHidden(app: AppInfo) {
        viewModelScope.launch {
            repository.toggleHidden(app.preferenceKey)
            selectedAppForMenu.value = null
            selectedAppShortcuts.value = emptyList()
        }
    }

    fun toggleMindfulPause(app: AppInfo) {
        viewModelScope.launch {
            repository.toggleMindfulPause(app.preferenceKey)
            selectedAppForMenu.value = null
            selectedAppShortcuts.value = emptyList()
        }
    }

    fun openAppInfo(app: AppInfo) {
        selectedAppForMenu.value = null
        selectedAppShortcuts.value = emptyList()
        repository.openAppInfo(app)
    }

    fun uninstallApp(app: AppInfo) {
        selectedAppForMenu.value = null
        selectedAppShortcuts.value = emptyList()
        repository.requestUninstall(app)
    }

    fun onSearchToggle(active: Boolean) {
        isSearching.value = active
        if (!active) {
            searchQuery.value = ""
            homeResetTick.value += 1
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    /**
     * Submits the active search query, launching the top-ranked app or Solis Settings.
     * Returns `true` if handled locally, or `false` so the caller can copy a calculator
     * result or fall back to web search.
     */
    fun onSearchSubmit(): Boolean {
        val current = uiState.value
        val trimmed = current.searchQuery.trim()
        if (trimmed.isEmpty()) return true
        return when {
            current.filteredApps.isNotEmpty() -> {
                onAppClick(current.filteredApps.first())
                true
            }
            current.showSolisSettingsInSearch -> {
                onOpenSolisSettings()
                true
            }
            else -> false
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

    fun onCustomWallpaperImported() {
        viewModelScope.launch { repository.bumpCustomWallpaperVersion() }
    }

    fun setFontStyle(font: LauncherFont) {
        viewModelScope.launch { repository.setFontStyle(font) }
    }

    fun setIconStyle(style: IconVisualStyle) {
        viewModelScope.launch { repository.setIconStyle(style) }
    }

    fun setExternalIconPackPackage(packageName: String) {
        viewModelScope.launch { repository.setExternalIconPackPackage(packageName) }
    }

    fun setShowNotificationBadges(show: Boolean) {
        viewModelScope.launch { repository.setShowNotificationBadges(show) }
    }

    fun setShowMediaMiniPlayer(show: Boolean) {
        viewModelScope.launch { repository.setShowMediaMiniPlayer(show) }
    }

    fun updateNotificationPermission(granted: Boolean) {
        notificationPermissionState.value = granted
    }

    fun onMediaPlayPause() {
        repository.toggleMediaPlayPause()
    }

    fun onMediaSkipNext() {
        repository.skipMediaNext()
    }

    fun onMediaAppClick(packageName: String) {
        val match = uiState.value.visibleApps.firstOrNull { it.packageName == packageName }
            ?: uiState.value.hiddenApps.firstOrNull { it.packageName == packageName }
        if (match != null) {
            onAppClick(match)
        }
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
        if (show) refreshHomeWidgets(forceWeather = false)
    }

    fun setShowCalendarWidget(show: Boolean) {
        viewModelScope.launch { repository.setShowCalendarWidget(show) }
        if (show) refreshCalendarEvent()
    }

    fun setShowMindfulUsageCard(show: Boolean) {
        viewModelScope.launch { repository.setShowMindfulUsageCard(show) }
        if (show) refreshDailyUsage()
    }

    fun setMindfulCardPlacement(placement: MindfulCardPlacement) {
        viewModelScope.launch { repository.setMindfulCardPlacement(placement) }
    }

    fun onAlarmWidgetClick() {
        repository.openSystemAlarms()
    }

    fun onCalendarWidgetClick(startMillis: Long) {
        repository.openCalendarAt(startMillis)
    }

    fun openUsageAccessSettings() {
        repository.openUsageAccessSettings()
    }

    fun refreshHomeWidgets(forceWeather: Boolean = false) {
        refreshWeather(force = forceWeather)
        refreshCalendarEvent()
        refreshDailyUsage()
    }

    fun refreshCalendarEvent() {
        calendarPermissionState.value = repository.hasCalendarPermission()
        viewModelScope.launch {
            val prefs = repository.preferences.first()
            if (!prefs.showWidgets || !prefs.showCalendarWidget || !calendarPermissionState.value) {
                calendarEventState.value = null
                return@launch
            }
            calendarEventState.value = repository.loadNextCalendarEvent(prefs.use24HourFormat)
        }
    }

    fun refreshDailyUsage() {
        usagePermissionState.value = repository.hasUsageAccessPermission()
        viewModelScope.launch {
            val prefs = repository.preferences.first()
            if (!prefs.showMindfulUsageCard || !usagePermissionState.value) {
                dailyUsageState.value = null
                return@launch
            }
            val labels = latestInstalledLabels.ifEmpty {
                uiState.value.visibleApps.associate { it.packageName to it.label }
            }
            if (labels.isNotEmpty()) {
                dailyUsageState.value = repository.loadTodayUsage(labels)
            }
        }
    }

    fun refreshWeather(force: Boolean = true) {
        locationPermissionState.value = repository.hasWeatherLocationPermission()
        viewModelScope.launch {
            val prefs = repository.preferences.first()
            if (!prefs.showWidgets) {
                weatherState.value = null
                return@launch
            }
            weatherState.value = repository.fetchCurrentWeather(
                forceRefresh = force,
                useFixedLocation = prefs.weatherUseFixedLocation,
                fixedCityName = prefs.weatherCityName,
                fixedLatitude = prefs.weatherLatitude,
                fixedLongitude = prefs.weatherLongitude,
            )
        }
    }

    suspend fun searchWeatherCities(query: String): List<GeocodedCity> =
        repository.searchWeatherCities(query)

    fun setWeatherUseFixedLocation(useFixed: Boolean) {
        viewModelScope.launch { repository.setWeatherUseFixedLocation(useFixed) }
    }

    fun setWeatherFixedCity(city: GeocodedCity) {
        viewModelScope.launch { repository.setWeatherFixedCity(city) }
    }

    fun clearWeatherFixedCity() {
        viewModelScope.launch { repository.clearWeatherFixedCity() }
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
        private val DIACRITICS_REGEX = Regex("\\p{Mn}+")

        private fun normalizeForSearch(text: String): String {
            val decomposed = Normalizer.normalize(text.trim(), Normalizer.Form.NFD)
            return DIACRITICS_REGEX.replace(decomposed, "").lowercase(Locale.ROOT)
        }

        /**
         * Filters and ranks apps for Universal Search using accent-insensitive matching,
         * prioritizing exact/prefix/word-start matches and frequently launched apps.
         */
        internal fun rankSearchResults(
            apps: List<AppInfo>,
            query: String,
            launchCounts: Map<String, Int>,
        ): List<AppInfo> {
            val normalizedQuery = normalizeForSearch(query)
            if (normalizedQuery.isEmpty()) return apps

            data class ScoredApp(
                val app: AppInfo,
                val matchTier: Int,
                val launchCount: Int,
                val originalIndex: Int,
            )

            val matches = ArrayList<ScoredApp>()
            apps.forEachIndexed { idx, app ->
                val normalizedLabel = normalizeForSearch(app.label)
                if (!normalizedLabel.contains(normalizedQuery)) return@forEachIndexed

                val tier = when {
                    normalizedLabel == normalizedQuery -> 0
                    normalizedLabel.startsWith(normalizedQuery) -> 1
                    normalizedLabel.split(' ', '-', '_', '.').any { it.startsWith(normalizedQuery) } -> 2
                    else -> 3
                }
                matches.add(
                    ScoredApp(
                        app = app,
                        matchTier = tier,
                        launchCount = launchCounts[app.packageName] ?: 0,
                        originalIndex = idx,
                    ),
                )
            }

            return matches
                .sortedWith(
                    compareBy<ScoredApp>(
                        { it.matchTier },
                        { -it.launchCount },
                        { it.originalIndex },
                    ),
                )
                .map { it.app }
        }

        /**
         * Builds the ★ + A-Z symbol list and computes the exact LazyColumn item indices
         * inside the unified continuous list (Clock + ★ FAVORITOS section + A-Z sections).
         */
        internal fun buildAlphabetIndex(
            visibleApps: List<AppInfo>,
            favoritesCount: Int = 0,
            showClock: Boolean = true,
            hasUsageCardBelowFavorites: Boolean = false,
        ): Pair<List<Char>, Map<Char, Int>> {
            val letters = mutableListOf(FAVORITES_STAR)
            val indexMap = linkedMapOf<Char, Int>()
            indexMap[FAVORITES_STAR] = 0

            val clockItems = if (showClock) 1 else 0
            val favoritesHeaderItems = 1 // "★ FAVORITOS" section header
            val favoritesBodyItems = if (favoritesCount > 0) favoritesCount else 1 // inline empty hint
            val mindfulCardItems = if (hasUsageCardBelowFavorites) 1 else 0
            var offset = clockItems + favoritesHeaderItems + favoritesBodyItems + mindfulCardItems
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
            folders: List<Pair<FavoriteFolder, List<AppInfo>>> = emptyList(),
            dailyUsage: DailyUsageSnapshot? = null,
            mindfulPlacement: MindfulCardPlacement = MindfulCardPlacement.BELOW_FAVORITES,
        ): List<HomeListEntry> {
            val capacity = if (isBrowsingAllApps) {
                visibleApps.size + favorites.size + folders.size + 36
            } else {
                favorites.size + folders.size + 4
            }
            val entries = ArrayList<HomeListEntry>(capacity)

            if (showClock) {
                entries.add(HomeListEntry.Clock)
            }
            if (isBrowsingAllApps) {
                entries.add(HomeListEntry.FavoritesHeader)
            }
            if (folders.isNotEmpty() || favorites.isNotEmpty()) {
                for ((folder, members) in folders) {
                    entries.add(HomeListEntry.FolderRow(folder = folder, memberApps = members))
                }
                for (app in favorites) {
                    entries.add(HomeListEntry.AppRow(app = app, key = "fav_${app.componentKey}"))
                }
            } else if (!isBrowsingAllApps) {
                entries.add(HomeListEntry.EmptyFavoritesCard)
            } else {
                entries.add(HomeListEntry.EmptyFavoritesInline)
            }

            if (dailyUsage != null && mindfulPlacement == MindfulCardPlacement.BELOW_FAVORITES) {
                entries.add(HomeListEntry.MindfulUsage(dailyUsage))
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
                if (dailyUsage != null && mindfulPlacement == MindfulCardPlacement.SOLIS_SECTION) {
                    entries.add(HomeListEntry.MindfulUsage(dailyUsage))
                }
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
