package com.lucas.solis

import android.content.Context
import com.lucas.solis.core.data.AppRepository
import com.lucas.solis.core.data.InstalledAppsDataSource
import com.lucas.solis.core.data.PackageChangeMonitor
import com.lucas.solis.core.data.PreferencesDataSource

/**
 * Manual dependency container keeping module wiring explicit and easy to extend
 * when future features (e.g. :feature:tasks, :feature:alarm) are added.
 */
class SolisAppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val appsDataSource = InstalledAppsDataSource(appContext)
    private val preferencesDataSource = PreferencesDataSource(appContext)
    private val packageChangeMonitor = PackageChangeMonitor(appContext)

    val appRepository: AppRepository = AppRepository(
        appsDataSource = appsDataSource,
        preferencesDataSource = preferencesDataSource,
        packageChangeMonitor = packageChangeMonitor,
    )
}
