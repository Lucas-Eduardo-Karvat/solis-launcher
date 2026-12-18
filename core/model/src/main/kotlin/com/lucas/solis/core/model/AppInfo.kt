package com.lucas.solis.core.model

import java.text.Normalizer

/**
 * Domain model representing a launchable application installed on the device.
 */
data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val indexLetter: Char = computeIndexLetter(label),
) {
    val componentKey: String
        get() = "$packageName/$activityName"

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
