package com.lucas.solis.core.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.net.Uri
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import android.provider.Settings
import com.lucas.solis.core.model.AppInfo
import com.lucas.solis.core.model.AppShortcutInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.Collator
import java.util.Locale

/**
 * Official LauncherApps + UserManager app loader supporting Personal and Work Profiles /
 * Dual Apps, native profile launching, and long-press App Shortcuts.
 */
class InstalledAppsDataSource(private val context: Context) {

    private val launcherApps: LauncherApps?
        get() = context.getSystemService(LauncherApps::class.java)

    private val userManager: UserManager?
        get() = context.getSystemService(UserManager::class.java)

    suspend fun loadLaunchableApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val la = launcherApps ?: return@withContext emptyList()
        val um = userManager
        val myUser = Process.myUserHandle()
        val profiles = runCatching { um?.userProfiles }.getOrNull()
            ?.takeIf { it.isNotEmpty() }
            ?: listOf(myUser)

        val collator = Collator.getInstance(Locale.getDefault()).apply {
            strength = Collator.PRIMARY
        }

        val seen = HashSet<String>()
        val results = ArrayList<AppInfo>(128)

        for (profile in profiles) {
            val serial = runCatching { um?.getSerialNumberForUser(profile) ?: 0L }.getOrDefault(0L)
            val isWork = profile != myUser
            val activities = runCatching { la.getActivityList(null, profile) }.getOrDefault(emptyList())

            for (info in activities) {
                val component = info.componentName
                val pkg = component.packageName
                val cls = component.className
                if (pkg == context.packageName && !isWork) continue

                val key = "$pkg/$cls#$serial"
                if (!seen.add(key)) continue

                val label = info.label?.toString()?.trim().orEmpty().ifEmpty { pkg }
                results.add(
                    AppInfo(
                        packageName = pkg,
                        activityName = cls,
                        label = label,
                        userSerialNumber = serial,
                        isWorkProfile = isWork,
                    ),
                )
            }
        }

        results.sortWith { a, b -> collator.compare(a.label, b.label) }
        results
    }

    fun resolveUserHandle(userSerialNumber: Long): UserHandle {
        val um = userManager
        if (um != null && userSerialNumber >= 0L) {
            val handle = runCatching { um.getUserForSerialNumber(userSerialNumber) }.getOrNull()
            if (handle != null) return handle
        }
        return Process.myUserHandle()
    }

    fun launchApp(app: AppInfo): Boolean {
        val component = ComponentName(app.packageName, app.activityName)
        val user = resolveUserHandle(app.userSerialNumber)
        val launchedViaLauncherApps = runCatching {
            launcherApps?.startMainActivity(component, user, null, null)
            launcherApps != null
        }.getOrDefault(false)

        if (launchedViaLauncherApps) return true

        val explicitIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            this.component = component
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        }
        val launched = runCatching {
            context.startActivity(explicitIntent)
            true
        }.getOrDefault(false)
        if (launched) return true

        val fallback = context.packageManager.getLaunchIntentForPackage(app.packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } ?: return false
        return runCatching {
            context.startActivity(fallback)
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(app: AppInfo) {
        val component = ComponentName(app.packageName, app.activityName)
        val user = resolveUserHandle(app.userSerialNumber)
        val opened = runCatching {
            launcherApps?.startAppDetailsActivity(component, user, null, null)
            launcherApps != null
        }.getOrDefault(false)
        if (opened) return

        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", app.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun requestUninstall(app: AppInfo) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", app.packageName, null)
            putExtra(Intent.EXTRA_USER, resolveUserHandle(app.userSerialNumber))
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    /**
     * Loads up to [maxCount] dynamic/static/pinned Android App Shortcuts for [app].
     * Silently returns emptyList if Solis is not the default launcher yet.
     */
    suspend fun loadAppShortcuts(
        app: AppInfo,
        maxCount: Int = 4,
    ): List<AppShortcutInfo> = withContext(Dispatchers.IO) {
        val la = launcherApps ?: return@withContext emptyList()
        if (!runCatching { la.hasShortcutHostPermission() }.getOrDefault(false)) {
            return@withContext emptyList()
        }

        val query = LauncherApps.ShortcutQuery().apply {
            setPackage(app.packageName)
            setQueryFlags(
                LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                    LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                    LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED,
            )
        }
        val user = resolveUserHandle(app.userSerialNumber)
        runCatching {
            la.getShortcuts(query, user)
                .orEmpty()
                .filter { it.isEnabled }
                .sortedBy { it.rank }
                .take(maxCount)
                .mapNotNull { info ->
                    val label = (info.shortLabel ?: info.longLabel)?.toString()?.trim().orEmpty()
                    if (label.isEmpty()) return@mapNotNull null
                    AppShortcutInfo(
                        id = info.id,
                        packageName = info.`package`,
                        label = label,
                        userSerialNumber = app.userSerialNumber,
                    )
                }
        }.getOrDefault(emptyList())
    }

    fun launchShortcut(shortcut: AppShortcutInfo): Boolean {
        val la = launcherApps ?: return false
        val user = resolveUserHandle(shortcut.userSerialNumber)
        return runCatching {
            la.startShortcut(shortcut.packageName, shortcut.id, null, null, user)
            true
        }.getOrDefault(false)
    }
}
