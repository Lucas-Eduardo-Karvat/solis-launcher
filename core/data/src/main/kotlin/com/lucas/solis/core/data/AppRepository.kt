package com.lucas.solis.core.data

import android.graphics.drawable.Drawable
import com.lucas.solis.core.model.AlphabetSide
import com.lucas.solis.core.model.AppInfo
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

/**
 * Single source of truth for installed applications and launcher preferences.
 */
class AppRepository(
    private val appsDataSource: InstalledAppsDataSource,
    private val preferencesDataSource: PreferencesDataSource,
    private val packageChangeMonitor: PackageChangeMonitor,
    private val nextAlarmDataSource: NextAlarmDataSource,
    private val weatherDataSource: WeatherDataSource,
) {
    val preferences: Flow<LauncherPreferences> = preferencesDataSource.preferences

    fun nextAlarm(): Flow<NextAlarmInfo?> = nextAlarmDataSource.observeNextAlarm()

    fun openSystemAlarms(): Boolean = nextAlarmDataSource.openSystemAlarms()

    fun hasWeatherLocationPermission(): Boolean = weatherDataSource.hasLocationPermission()

    suspend fun fetchCurrentWeather(forceRefresh: Boolean = false): WeatherInfo? =
        weatherDataSource.fetchCurrentWeather(forceRefresh = forceRefresh)

    fun installedApps(): Flow<List<AppInfo>> = packageChangeMonitor
        .packageChanges()
        .onStart { emit(null) }
        .map { changedPkg ->
            if (changedPkg != null) {
                appsDataSource.invalidateIcon(changedPkg)
            }
            appsDataSource.loadLaunchableApps()
        }

    fun getAppIcon(packageName: String): Drawable? = appsDataSource.getIcon(packageName)

    fun launchApp(app: AppInfo): Boolean = appsDataSource.launchApp(app)

    fun openAppInfo(packageName: String) = appsDataSource.openAppInfo(packageName)

    fun requestUninstall(packageName: String) = appsDataSource.requestUninstall(packageName)

    suspend fun toggleFavorite(packageName: String) = preferencesDataSource.toggleFavorite(packageName)

    suspend fun toggleHidden(packageName: String) = preferencesDataSource.toggleHidden(packageName)

    suspend fun applyStylePreset(preset: LauncherStylePreset) = preferencesDataSource.applyStylePreset(preset)

    suspend fun setWallpaperStyle(style: WallpaperStyle) = preferencesDataSource.setWallpaperStyle(style)

    suspend fun setFontStyle(font: LauncherFont) = preferencesDataSource.setFontStyle(font)

    suspend fun setIconStyle(style: IconVisualStyle) = preferencesDataSource.setIconStyle(style)

    suspend fun setAlphabetSide(side: AlphabetSide) = preferencesDataSource.setAlphabetSide(side)

    suspend fun setAlphabetAlwaysVisible(alwaysVisible: Boolean) =
        preferencesDataSource.setAlphabetAlwaysVisible(alwaysVisible)

    suspend fun setShowSearchIcon(show: Boolean) = preferencesDataSource.setShowSearchIcon(show)

    suspend fun setHomeFavoritesOnly(favoritesOnly: Boolean) =
        preferencesDataSource.setHomeFavoritesOnly(favoritesOnly)

    suspend fun setShowClock(show: Boolean) = preferencesDataSource.setShowClock(show)

    suspend fun setShowWidgets(show: Boolean) = preferencesDataSource.setShowWidgets(show)

    suspend fun setUse24HourFormat(use24Hour: Boolean) = preferencesDataSource.setUse24HourFormat(use24Hour)

    suspend fun setListDensity(density: ListDensity) = preferencesDataSource.setListDensity(density)

    suspend fun setListAlignment(alignment: ListAlignment) = preferencesDataSource.setListAlignment(alignment)

    suspend fun setTextSizeScale(scale: TextSizeScale) = preferencesDataSource.setTextSizeScale(scale)

    suspend fun setIconSizeScale(scale: IconSizeScale) = preferencesDataSource.setIconSizeScale(scale)

    suspend fun resetCustomizationToDefaults() = preferencesDataSource.resetCustomizationToDefaults()
}
