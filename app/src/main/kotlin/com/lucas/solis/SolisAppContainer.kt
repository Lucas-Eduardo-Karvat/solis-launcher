package com.lucas.solis

import android.content.Context
import com.lucas.solis.core.data.AppRepository
import com.lucas.solis.core.data.CalendarDataSource
import com.lucas.solis.core.data.InstalledAppsDataSource
import com.lucas.solis.core.data.NextAlarmDataSource
import com.lucas.solis.core.data.PackageChangeMonitor
import com.lucas.solis.core.data.PreferencesDataSource
import com.lucas.solis.core.data.UsageStatsDataSource
import com.lucas.solis.core.data.WeatherDataSource

/**
 * Manual dependency container keeping module wiring explicit and easy to extend
 * when future features (e.g. :feature:tasks, :feature:alarm) are added.
 */
class SolisAppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val appsDataSource = InstalledAppsDataSource(appContext)
    private val preferencesDataSource = PreferencesDataSource(appContext)
    private val packageChangeMonitor = PackageChangeMonitor(appContext)
    private val nextAlarmDataSource = NextAlarmDataSource(appContext)
    private val weatherDataSource = WeatherDataSource(appContext)
    private val calendarDataSource = CalendarDataSource(appContext)
    private val usageStatsDataSource = UsageStatsDataSource(appContext)

    val appRepository: AppRepository = AppRepository(
        appsDataSource = appsDataSource,
        preferencesDataSource = preferencesDataSource,
        packageChangeMonitor = packageChangeMonitor,
        nextAlarmDataSource = nextAlarmDataSource,
        weatherDataSource = weatherDataSource,
        calendarDataSource = calendarDataSource,
        usageStatsDataSource = usageStatsDataSource,
    )
}
