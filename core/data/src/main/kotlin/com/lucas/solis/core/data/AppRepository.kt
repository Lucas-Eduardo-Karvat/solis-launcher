package com.lucas.solis.core.data

import android.graphics.drawable.Drawable
import com.lucas.solis.core.model.AlphabetSide
import com.lucas.solis.core.model.AppInfo
import com.lucas.solis.core.model.LauncherPreferences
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
) {
    val preferences: Flow<LauncherPreferences> = preferencesDataSource.preferences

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

    suspend fun setAlphabetSide(side: AlphabetSide) = preferencesDataSource.setAlphabetSide(side)

    suspend fun setShowAppIcons(show: Boolean) = preferencesDataSource.setShowAppIcons(show)
}
