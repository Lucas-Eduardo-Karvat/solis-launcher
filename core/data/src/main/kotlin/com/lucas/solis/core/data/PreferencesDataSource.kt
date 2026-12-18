package com.lucas.solis.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lucas.solis.core.model.AlphabetSide
import com.lucas.solis.core.model.LauncherPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.solisDataStore: DataStore<Preferences> by preferencesDataStore(name = "solis_preferences")

/**
 * Persists and streams [LauncherPreferences] using Jetpack Preferences DataStore.
 */
class PreferencesDataSource(private val context: Context) {

    private object Keys {
        val FAVORITES_ORDERED = stringPreferencesKey("favorites_ordered")
        val HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages")
        val ALPHABET_SIDE = stringPreferencesKey("alphabet_side")
        val SHOW_APP_ICONS = booleanPreferencesKey("show_app_icons")
    }

    val preferences: Flow<LauncherPreferences> = context.solisDataStore.data.map { prefs ->
        val rawFavorites = prefs[Keys.FAVORITES_ORDERED].orEmpty()
        val favorites = if (rawFavorites.isBlank()) {
            emptyList()
        } else {
            rawFavorites.split("\n").filter { it.isNotBlank() }
        }

        val hidden = prefs[Keys.HIDDEN_PACKAGES] ?: emptySet()
        val side = prefs[Keys.ALPHABET_SIDE]?.let { name ->
            runCatching { AlphabetSide.valueOf(name) }.getOrNull()
        } ?: AlphabetSide.RIGHT
        val showIcons = prefs[Keys.SHOW_APP_ICONS] ?: true

        LauncherPreferences(
            favoritePackages = favorites,
            hiddenPackages = hidden,
            alphabetSide = side,
            showAppIcons = showIcons,
        )
    }

    suspend fun toggleFavorite(packageName: String) {
        context.solisDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES_ORDERED]
                ?.split("\n")
                ?.filter { it.isNotBlank() }
                ?.toMutableList()
                ?: mutableListOf()

            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                current.add(packageName)
            }
            prefs[Keys.FAVORITES_ORDERED] = current.joinToString("\n")
        }
    }

    suspend fun toggleHidden(packageName: String) {
        context.solisDataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_PACKAGES]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                current.add(packageName)
            }
            prefs[Keys.HIDDEN_PACKAGES] = current
        }
    }

    suspend fun setAlphabetSide(side: AlphabetSide) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.ALPHABET_SIDE] = side.name
        }
    }

    suspend fun setShowAppIcons(show: Boolean) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.SHOW_APP_ICONS] = show
        }
    }
}
