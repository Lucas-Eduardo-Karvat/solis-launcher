package com.lucas.solis.core.data

import android.content.Context
import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import android.os.Handler
import android.os.Looper
import android.os.UserHandle
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Emits the affected package name whenever an app is installed, updated, removed, or
 * suspended/unsuspended on any profile (Personal or Work) via [LauncherApps.Callback].
 */
class PackageChangeMonitor(private val context: Context) {

    fun packageChanges(): Flow<String?> = callbackFlow {
        val launcherApps = context.getSystemService(LauncherApps::class.java)
        if (launcherApps == null) {
            awaitClose {}
            return@callbackFlow
        }

        val callback = object : LauncherApps.Callback() {
            override fun onPackageRemoved(packageName: String, user: UserHandle) {
                trySend(packageName)
            }

            override fun onPackageAdded(packageName: String, user: UserHandle) {
                trySend(packageName)
            }

            override fun onPackageChanged(packageName: String, user: UserHandle) {
                trySend(packageName)
            }

            override fun onPackagesAvailable(
                packageNames: Array<out String>,
                user: UserHandle,
                replacing: Boolean,
            ) {
                packageNames.firstOrNull()?.let { trySend(it) } ?: trySend(null)
            }

            override fun onPackagesUnavailable(
                packageNames: Array<out String>,
                user: UserHandle,
                replacing: Boolean,
            ) {
                packageNames.firstOrNull()?.let { trySend(it) } ?: trySend(null)
            }

            override fun onPackagesSuspended(packageNames: Array<out String>?, user: UserHandle) {
                packageNames?.firstOrNull()?.let { trySend(it) } ?: trySend(null)
            }

            override fun onPackagesUnsuspended(packageNames: Array<out String>?, user: UserHandle) {
                packageNames?.firstOrNull()?.let { trySend(it) } ?: trySend(null)
            }

            override fun onShortcutsChanged(
                packageName: String,
                shortcuts: MutableList<ShortcutInfo>,
                user: UserHandle,
            ) {
                // Shortcuts are loaded lazily on long-press; no full app-list reload needed.
            }
        }

        runCatching {
            launcherApps.registerCallback(callback, Handler(Looper.getMainLooper()))
        }

        awaitClose {
            runCatching { launcherApps.unregisterCallback(callback) }
        }
    }
}
