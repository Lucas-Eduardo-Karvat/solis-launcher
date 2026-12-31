package com.lucas.solis.core.model

import java.text.Normalizer

/**
 * Domain model representing a launchable application installed on any user profile (Personal or Work).
 */
data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val indexLetter: Char = computeIndexLetter(label),
    val userSerialNumber: Long = 0L,
    val isWorkProfile: Boolean = false,
) {
    /**
     * Backward-compatible preference key: primary-profile apps keep their plain [packageName]
     * so existing user favorites/hidden lists remain intact, while Work Profile / cloned apps
     * are isolated with `#<userSerialNumber>`.
     */
    val preferenceKey: String
        get() = if (!isWorkProfile) packageName else "$packageName#$userSerialNumber"

    val componentKey: String
        get() = if (!isWorkProfile) {
            "$packageName/$activityName"
        } else {
            "$packageName/$activityName#$userSerialNumber"
        }

    companion object {
        /**
         * Normalizes accented characters (e.g. 'Á' -> 'A') and maps non-letters to '#'.
         */
        fun computeIndexLetter(label: String): Char {
            val trimmed = label.trim()
            if (trimmed.isEmpty()) return '#'
            val normalized = Normalizer.normalize(trimmed.substring(0, 1), Normalizer.Form.NFD)
                .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            val ch = normalized.firstOrNull()?.uppercaseChar() ?: '#'
            return if (ch in 'A'..'Z') ch else '#'
        }
    }
}

/**
 * Dynamic, static, or pinned Android App Shortcut queried via LauncherApps.
 */
data class AppShortcutInfo(
    val id: String,
    val packageName: String,
    val label: String,
    val userSerialNumber: Long = 0L,
)

/**
 * User-created pop-up folder pinned in the Favorites section of the Home screen.
 */
data class FavoriteFolder(
    val id: String,
    val name: String,
    val memberKeys: List<String>,
)
