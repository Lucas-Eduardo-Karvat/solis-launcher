package com.lucas.solis.core.data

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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart

/**
 * Single source of truth for installed applications, system widgets, and launcher preferences.
 */
class AppRepository(
    private val appsDataSource: InstalledAppsDataSource,
    private val preferencesDataSource: PreferencesDataSource,
    private val packageChangeMonitor: PackageChangeMonitor,
    private val nextAlarmDataSource: NextAlarmDataSource,
    private val weatherDataSource: WeatherDataSource,
    private val calendarDataSource: CalendarDataSource,
    private val usageStatsDataSource: UsageStatsDataSource,
) {
    val preferences: Flow<LauncherPreferences> = preferencesDataSource.preferences

    val notificationBadges: Flow<Map<String, AppNotificationBadge>> = NotificationRepositoryBus.badges

    val activeMedia: Flow<ActiveMediaSessionInfo?> = NotificationRepositoryBus.activeMedia

    fun toggleMediaPlayPause(): Boolean = NotificationRepositoryBus.toggleMediaPlayPause()

    fun skipMediaNext(): Boolean = NotificationRepositoryBus.skipMediaNext()

    fun hasNotificationAccess(context: android.content.Context): Boolean =
        NotificationRepositoryBus.hasNotificationAccess(context)

    fun openNotificationAccessSettings(context: android.content.Context): Boolean =
        NotificationRepositoryBus.openNotificationAccessSettings(context)

    fun nextAlarm(): Flow<NextAlarmInfo?> = nextAlarmDataSource.observeNextAlarm()

    fun openSystemAlarms(): Boolean = nextAlarmDataSource.openSystemAlarms()

    fun hasCalendarPermission(): Boolean = calendarDataSource.hasCalendarPermission()

    suspend fun loadNextCalendarEvent(use24HourFormat: Boolean): CalendarEventInfo? =
        calendarDataSource.loadNextEventToday(use24HourFormat)

    fun openCalendarAt(timeMillis: Long): Boolean = calendarDataSource.openCalendarAt(timeMillis)

    fun hasUsageAccessPermission(): Boolean = usageStatsDataSource.hasUsageAccessPermission()

    fun openUsageAccessSettings(): Boolean = usageStatsDataSource.openUsageAccessSettings()

    suspend fun loadTodayUsage(appLabels: Map<String, String>): DailyUsageSnapshot? =
        usageStatsDataSource.loadTodayUsage(appLabels)

    fun hasWeatherLocationPermission(): Boolean = weatherDataSource.hasLocationPermission()

    suspend fun searchWeatherCities(query: String): List<GeocodedCity> =
        weatherDataSource.searchCities(query)

    suspend fun fetchCurrentWeather(
        forceRefresh: Boolean = false,
        useFixedLocation: Boolean = true,
        fixedCityName: String? = null,
        fixedLatitude: Double? = null,
        fixedLongitude: Double? = null,
    ): WeatherInfo? = weatherDataSource.fetchCurrentWeather(
        forceRefresh = forceRefresh,
        useFixedLocation = useFixedLocation,
        fixedCityName = fixedCityName,
        fixedLatitude = fixedLatitude,
        fixedLongitude = fixedLongitude,
    )

    fun installedApps(onPackageChanged: (String) -> Unit = {}): Flow<List<AppInfo>> = packageChangeMonitor
        .packageChanges()
        .onStart { emit(null) }
        .onEach { changedPkg ->
            if (changedPkg != null) {
                onPackageChanged(changedPkg)
            }
        }
        .map { appsDataSource.loadLaunchableApps() }

    fun launchApp(app: AppInfo): Boolean = appsDataSource.launchApp(app)

    fun openAppInfo(app: AppInfo) = appsDataSource.openAppInfo(app)

    fun requestUninstall(app: AppInfo) = appsDataSource.requestUninstall(app)

    suspend fun loadAppShortcuts(app: AppInfo, maxCount: Int = 4): List<AppShortcutInfo> =
        appsDataSource.loadAppShortcuts(app, maxCount)

    fun launchShortcut(shortcut: AppShortcutInfo): Boolean = appsDataSource.launchShortcut(shortcut)

    suspend fun toggleFavorite(packageName: String) = preferencesDataSource.toggleFavorite(packageName)

    suspend fun moveFavorite(packageName: String, moveUp: Boolean) =
        preferencesDataSource.moveFavorite(packageName, moveUp)

    suspend fun toggleHidden(packageName: String) = preferencesDataSource.toggleHidden(packageName)

    suspend fun applyStylePreset(preset: LauncherStylePreset) = preferencesDataSource.applyStylePreset(preset)

    suspend fun setWallpaperStyle(style: WallpaperStyle) = preferencesDataSource.setWallpaperStyle(style)

    suspend fun bumpCustomWallpaperVersion() = preferencesDataSource.bumpCustomWallpaperVersion()

    suspend fun setFontStyle(font: LauncherFont) = preferencesDataSource.setFontStyle(font)

    suspend fun setIconStyle(style: IconVisualStyle) = preferencesDataSource.setIconStyle(style)

    suspend fun setExternalIconPackPackage(packageName: String) =
        preferencesDataSource.setExternalIconPackPackage(packageName)

    suspend fun setShowNotificationBadges(show: Boolean) =
        preferencesDataSource.setShowNotificationBadges(show)

    suspend fun setShowMediaMiniPlayer(show: Boolean) =
        preferencesDataSource.setShowMediaMiniPlayer(show)

    suspend fun setAlphabetSide(side: AlphabetSide) = preferencesDataSource.setAlphabetSide(side)

    suspend fun setAlphabetAlwaysVisible(alwaysVisible: Boolean) =
        preferencesDataSource.setAlphabetAlwaysVisible(alwaysVisible)

    suspend fun setAlphabetFontSize(size: AlphabetFontSize) =
        preferencesDataSource.setAlphabetFontSize(size)

    suspend fun setAlphabetWaveIntensity(intensity: AlphabetWaveIntensity) =
        preferencesDataSource.setAlphabetWaveIntensity(intensity)

    suspend fun setShowAlphabetBubble(show: Boolean) =
        preferencesDataSource.setShowAlphabetBubble(show)

    suspend fun setAlphabetHapticsEnabled(enabled: Boolean) =
        preferencesDataSource.setAlphabetHapticsEnabled(enabled)

    suspend fun setShowSearchIcon(show: Boolean) = preferencesDataSource.setShowSearchIcon(show)

    suspend fun setShowClock(show: Boolean) = preferencesDataSource.setShowClock(show)

    suspend fun setShowWidgets(show: Boolean) = preferencesDataSource.setShowWidgets(show)

    suspend fun setShowCalendarWidget(show: Boolean) = preferencesDataSource.setShowCalendarWidget(show)

    suspend fun setShowMindfulUsageCard(show: Boolean) = preferencesDataSource.setShowMindfulUsageCard(show)

    suspend fun setMindfulCardPlacement(placement: MindfulCardPlacement) =
        preferencesDataSource.setMindfulCardPlacement(placement)

    suspend fun toggleMindfulPause(packageKey: String) = preferencesDataSource.toggleMindfulPause(packageKey)

    suspend fun setUse24HourFormat(use24Hour: Boolean) = preferencesDataSource.setUse24HourFormat(use24Hour)

    suspend fun setListDensity(density: ListDensity) = preferencesDataSource.setListDensity(density)

    suspend fun setListAlignment(alignment: ListAlignment) = preferencesDataSource.setListAlignment(alignment)

    suspend fun setTextSizeScale(scale: TextSizeScale) = preferencesDataSource.setTextSizeScale(scale)

    suspend fun setIconSizeScale(scale: IconSizeScale) = preferencesDataSource.setIconSizeScale(scale)

    suspend fun setWeatherUseFixedLocation(useFixed: Boolean) =
        preferencesDataSource.setWeatherUseFixedLocation(useFixed)

    suspend fun setWeatherFixedCity(city: GeocodedCity) =
        preferencesDataSource.setWeatherFixedCity(city)

    suspend fun clearWeatherFixedCity() = preferencesDataSource.clearWeatherFixedCity()

    suspend fun incrementAppLaunchCount(packageName: String) =
        preferencesDataSource.incrementAppLaunchCount(packageName)

    suspend fun setCustomAppLabel(preferenceKey: String, customLabel: String?) =
        preferencesDataSource.setCustomAppLabel(preferenceKey, customLabel)

    suspend fun saveFavoriteFolder(folder: FavoriteFolder) =
        preferencesDataSource.saveFavoriteFolder(folder)

    suspend fun deleteFavoriteFolder(folderId: String) =
        preferencesDataSource.deleteFavoriteFolder(folderId)

    fun exportBackupJson(prefs: LauncherPreferences): String = BackupManager.exportToJson(prefs)

    suspend fun importBackupJson(rawJson: String): Boolean {
        val parsed = BackupManager.importFromJson(rawJson) ?: return false
        preferencesDataSource.restoreFromBackup(parsed)
        return true
    }

    suspend fun resetCustomizationToDefaults() = preferencesDataSource.resetCustomizationToDefaults()
}
