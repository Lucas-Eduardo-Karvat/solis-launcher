package com.lucas.solis.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lucas.solis.core.model.AlphabetFontSize
import com.lucas.solis.core.model.AlphabetSide
import com.lucas.solis.core.model.AlphabetWaveIntensity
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
import com.lucas.solis.core.model.TextSizeScale
import com.lucas.solis.core.model.WallpaperStyle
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
        val STYLE_PRESET = stringPreferencesKey("style_preset")
        val WALLPAPER_STYLE = stringPreferencesKey("wallpaper_style")
        val FONT_STYLE = stringPreferencesKey("font_style")
        val ICON_STYLE = stringPreferencesKey("icon_style")
        val ALPHABET_SIDE = stringPreferencesKey("alphabet_side")
        val ALPHABET_ALWAYS_VISIBLE = booleanPreferencesKey("alphabet_always_visible")
        val ALPHABET_FONT_SIZE = stringPreferencesKey("alphabet_font_size")
        val ALPHABET_WAVE_INTENSITY = stringPreferencesKey("alphabet_wave_intensity")
        val SHOW_ALPHABET_BUBBLE = booleanPreferencesKey("show_alphabet_bubble")
        val ALPHABET_HAPTICS_ENABLED = booleanPreferencesKey("alphabet_haptics_enabled")
        val SHOW_SEARCH_ICON = booleanPreferencesKey("show_search_icon")
        val SHOW_CLOCK = booleanPreferencesKey("show_clock")
        val SHOW_WIDGETS = booleanPreferencesKey("show_widgets")
        val SHOW_CALENDAR_WIDGET = booleanPreferencesKey("show_calendar_widget")
        val SHOW_MINDFUL_USAGE_CARD = booleanPreferencesKey("show_mindful_usage_card")
        val MINDFUL_CARD_PLACEMENT = stringPreferencesKey("mindful_card_placement")
        val MINDFUL_PAUSE_PACKAGES = stringSetPreferencesKey("mindful_pause_packages")
        val SHOW_NOTIFICATION_BADGES = booleanPreferencesKey("show_notification_badges")
        val SHOW_MEDIA_MINI_PLAYER = booleanPreferencesKey("show_media_mini_player")
        val EXTERNAL_ICON_PACK_PACKAGE = stringPreferencesKey("external_icon_pack_package")
        val USE_24H_FORMAT = booleanPreferencesKey("use_24h_format")
        val LIST_DENSITY = stringPreferencesKey("list_density")
        val LIST_ALIGNMENT = stringPreferencesKey("list_alignment")
        val TEXT_SIZE_SCALE = stringPreferencesKey("text_size_scale")
        val ICON_SIZE_SCALE = stringPreferencesKey("icon_size_scale")
        val WEATHER_USE_FIXED_LOCATION = booleanPreferencesKey("weather_use_fixed_location")
        val WEATHER_CITY_NAME = stringPreferencesKey("weather_city_name")
        val WEATHER_LATITUDE = doublePreferencesKey("weather_latitude")
        val WEATHER_LONGITUDE = doublePreferencesKey("weather_longitude")
        val CUSTOM_WALLPAPER_VERSION = intPreferencesKey("custom_wallpaper_version")
        val CUSTOM_APP_LABELS = stringPreferencesKey("custom_app_labels")
        val FAVORITE_FOLDERS_JSON = stringPreferencesKey("favorite_folders_json")
        val APP_LAUNCH_COUNTS = stringPreferencesKey("app_launch_counts")

        // Legacy v0.1 key kept for seamless migration
        val LEGACY_SHOW_APP_ICONS = booleanPreferencesKey("show_app_icons")
    }

    val preferences: Flow<LauncherPreferences> = context.solisDataStore.data.map { prefs ->
        val rawFavorites = prefs[Keys.FAVORITES_ORDERED].orEmpty()
        val favorites = if (rawFavorites.isBlank()) {
            emptyList()
        } else {
            rawFavorites.split("\n").filter { it.isNotBlank() }
        }

        val hidden = prefs[Keys.HIDDEN_PACKAGES] ?: emptySet()
        val stylePreset = parseEnum(prefs[Keys.STYLE_PRESET], LauncherStylePreset.NATURE)
        val wallpaperStyle = parseEnum(prefs[Keys.WALLPAPER_STYLE], stylePreset.defaultWallpaper)
        val fontStyle = parseEnum(prefs[Keys.FONT_STYLE], stylePreset.defaultFont)

        val iconStyle = parseIconStyle(
            raw = prefs[Keys.ICON_STYLE],
            legacyShowIcons = prefs[Keys.LEGACY_SHOW_APP_ICONS],
            fallback = stylePreset.defaultIconStyle,
        )

        val side = parseEnum(prefs[Keys.ALPHABET_SIDE], AlphabetSide.RIGHT)
        val alphabetAlwaysVisible = prefs[Keys.ALPHABET_ALWAYS_VISIBLE] ?: false
        val alphabetFontSize = parseEnum(prefs[Keys.ALPHABET_FONT_SIZE], AlphabetFontSize.MEDIUM)
        val alphabetWaveIntensity = parseEnum(prefs[Keys.ALPHABET_WAVE_INTENSITY], AlphabetWaveIntensity.NORMAL)
        val showAlphabetBubble = prefs[Keys.SHOW_ALPHABET_BUBBLE] ?: true
        val alphabetHapticsEnabled = prefs[Keys.ALPHABET_HAPTICS_ENABLED] ?: true
        val showSearchIcon = prefs[Keys.SHOW_SEARCH_ICON] ?: false
        val showClock = prefs[Keys.SHOW_CLOCK] ?: true
        val showWidgets = prefs[Keys.SHOW_WIDGETS] ?: true
        val showCalendarWidget = prefs[Keys.SHOW_CALENDAR_WIDGET] ?: true
        val showMindfulUsageCard = prefs[Keys.SHOW_MINDFUL_USAGE_CARD] ?: true
        val mindfulCardPlacement = parseEnum(
            prefs[Keys.MINDFUL_CARD_PLACEMENT],
            MindfulCardPlacement.BELOW_FAVORITES,
        )
        val mindfulPausePackages = prefs[Keys.MINDFUL_PAUSE_PACKAGES] ?: emptySet()
        val showNotificationBadges = prefs[Keys.SHOW_NOTIFICATION_BADGES] ?: true
        val showMediaMiniPlayer = prefs[Keys.SHOW_MEDIA_MINI_PLAYER] ?: true
        val externalIconPackPackage = prefs[Keys.EXTERNAL_ICON_PACK_PACKAGE].orEmpty()
        val use24HourFormat = prefs[Keys.USE_24H_FORMAT] ?: true
        val listDensity = parseEnum(prefs[Keys.LIST_DENSITY], ListDensity.NORMAL)
        val listAlignment = parseEnum(prefs[Keys.LIST_ALIGNMENT], ListAlignment.START)
        val textSizeScale = parseEnum(prefs[Keys.TEXT_SIZE_SCALE], TextSizeScale.MEDIUM)
        val iconSizeScale = parseEnum(prefs[Keys.ICON_SIZE_SCALE], IconSizeScale.MEDIUM)
        val weatherUseFixedLocation = prefs[Keys.WEATHER_USE_FIXED_LOCATION] ?: true
        val weatherCityName = prefs[Keys.WEATHER_CITY_NAME].orEmpty()
        val weatherLatitude = prefs[Keys.WEATHER_LATITUDE]
        val weatherLongitude = prefs[Keys.WEATHER_LONGITUDE]
        val customWallpaperVersion = prefs[Keys.CUSTOM_WALLPAPER_VERSION] ?: 0
        val customAppLabels = parseStringMap(prefs[Keys.CUSTOM_APP_LABELS])
        val favoriteFolders = BackupManager.parseFolders(prefs[Keys.FAVORITE_FOLDERS_JSON])
        val appLaunchCounts = parseLaunchCounts(prefs[Keys.APP_LAUNCH_COUNTS])

        LauncherPreferences(
            favoritePackages = favorites,
            hiddenPackages = hidden,
            stylePreset = stylePreset,
            wallpaperStyle = wallpaperStyle,
            fontStyle = fontStyle,
            iconStyle = iconStyle,
            alphabetSide = side,
            alphabetAlwaysVisible = alphabetAlwaysVisible,
            alphabetFontSize = alphabetFontSize,
            alphabetWaveIntensity = alphabetWaveIntensity,
            showAlphabetBubble = showAlphabetBubble,
            alphabetHapticsEnabled = alphabetHapticsEnabled,
            showSearchIcon = showSearchIcon,
            showClock = showClock,
            showWidgets = showWidgets,
            showCalendarWidget = showCalendarWidget,
            showMindfulUsageCard = showMindfulUsageCard,
            mindfulCardPlacement = mindfulCardPlacement,
            mindfulPausePackages = mindfulPausePackages,
            showNotificationBadges = showNotificationBadges,
            showMediaMiniPlayer = showMediaMiniPlayer,
            externalIconPackPackage = externalIconPackPackage,
            use24HourFormat = use24HourFormat,
            listDensity = listDensity,
            listAlignment = listAlignment,
            textSizeScale = textSizeScale,
            iconSizeScale = iconSizeScale,
            weatherUseFixedLocation = weatherUseFixedLocation,
            weatherCityName = weatherCityName,
            weatherLatitude = weatherLatitude,
            weatherLongitude = weatherLongitude,
            customWallpaperVersion = customWallpaperVersion,
            customAppLabels = customAppLabels,
            favoriteFolders = favoriteFolders,
            appLaunchCounts = appLaunchCounts,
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

    suspend fun moveFavorite(packageName: String, moveUp: Boolean) {
        context.solisDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES_ORDERED]
                ?.split("\n")
                ?.filter { it.isNotBlank() }
                ?.toMutableList()
                ?: return@edit

            val idx = current.indexOf(packageName)
            if (idx < 0) return@edit
            val targetIdx = if (moveUp) idx - 1 else idx + 1
            if (targetIdx !in current.indices) return@edit
            val item = current.removeAt(idx)
            current.add(targetIdx, item)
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

    suspend fun applyStylePreset(preset: LauncherStylePreset) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.STYLE_PRESET] = preset.name
            prefs[Keys.WALLPAPER_STYLE] = preset.defaultWallpaper.name
            prefs[Keys.FONT_STYLE] = preset.defaultFont.name
            prefs[Keys.ICON_STYLE] = preset.defaultIconStyle.name
            prefs.remove(Keys.EXTERNAL_ICON_PACK_PACKAGE)
        }
    }

    suspend fun setWallpaperStyle(style: WallpaperStyle) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.WALLPAPER_STYLE] = style.name
        }
    }

    suspend fun bumpCustomWallpaperVersion() {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.WALLPAPER_STYLE] = WallpaperStyle.CUSTOM_GALLERY.name
            prefs[Keys.CUSTOM_WALLPAPER_VERSION] = (prefs[Keys.CUSTOM_WALLPAPER_VERSION] ?: 0) + 1
        }
    }

    suspend fun setFontStyle(font: LauncherFont) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.FONT_STYLE] = font.name
        }
    }

    suspend fun setIconStyle(style: IconVisualStyle) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.ICON_STYLE] = style.name
            prefs.remove(Keys.EXTERNAL_ICON_PACK_PACKAGE)
        }
    }

    suspend fun setExternalIconPackPackage(packageName: String) {
        context.solisDataStore.edit { prefs ->
            val clean = packageName.trim()
            if (clean.isEmpty()) {
                prefs.remove(Keys.EXTERNAL_ICON_PACK_PACKAGE)
            } else {
                prefs[Keys.EXTERNAL_ICON_PACK_PACKAGE] = clean
            }
        }
    }

    suspend fun setShowNotificationBadges(show: Boolean) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.SHOW_NOTIFICATION_BADGES] = show
        }
    }

    suspend fun setShowMediaMiniPlayer(show: Boolean) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.SHOW_MEDIA_MINI_PLAYER] = show
        }
    }

    suspend fun setAlphabetSide(side: AlphabetSide) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.ALPHABET_SIDE] = side.name
        }
    }

    suspend fun setAlphabetAlwaysVisible(alwaysVisible: Boolean) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.ALPHABET_ALWAYS_VISIBLE] = alwaysVisible
        }
    }

    suspend fun setAlphabetFontSize(size: AlphabetFontSize) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.ALPHABET_FONT_SIZE] = size.name
        }
    }

    suspend fun setAlphabetWaveIntensity(intensity: AlphabetWaveIntensity) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.ALPHABET_WAVE_INTENSITY] = intensity.name
        }
    }

    suspend fun setShowAlphabetBubble(show: Boolean) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.SHOW_ALPHABET_BUBBLE] = show
        }
    }

    suspend fun setAlphabetHapticsEnabled(enabled: Boolean) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.ALPHABET_HAPTICS_ENABLED] = enabled
        }
    }

    suspend fun setShowSearchIcon(show: Boolean) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.SHOW_SEARCH_ICON] = show
        }
    }

    suspend fun setShowClock(show: Boolean) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.SHOW_CLOCK] = show
        }
    }

    suspend fun setShowWidgets(show: Boolean) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.SHOW_WIDGETS] = show
        }
    }

    suspend fun setShowCalendarWidget(show: Boolean) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.SHOW_CALENDAR_WIDGET] = show
        }
    }

    suspend fun setShowMindfulUsageCard(show: Boolean) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.SHOW_MINDFUL_USAGE_CARD] = show
        }
    }

    suspend fun setMindfulCardPlacement(placement: MindfulCardPlacement) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.MINDFUL_CARD_PLACEMENT] = placement.name
        }
    }

    suspend fun toggleMindfulPause(packageKey: String) {
        context.solisDataStore.edit { prefs ->
            val current = prefs[Keys.MINDFUL_PAUSE_PACKAGES]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(packageKey)) {
                current.remove(packageKey)
            } else {
                current.add(packageKey)
            }
            prefs[Keys.MINDFUL_PAUSE_PACKAGES] = current
        }
    }

    suspend fun setUse24HourFormat(use24Hour: Boolean) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.USE_24H_FORMAT] = use24Hour
        }
    }

    suspend fun setListDensity(density: ListDensity) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.LIST_DENSITY] = density.name
        }
    }

    suspend fun setListAlignment(alignment: ListAlignment) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.LIST_ALIGNMENT] = alignment.name
        }
    }

    suspend fun setTextSizeScale(scale: TextSizeScale) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.TEXT_SIZE_SCALE] = scale.name
        }
    }

    suspend fun setIconSizeScale(scale: IconSizeScale) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.ICON_SIZE_SCALE] = scale.name
        }
    }

    suspend fun setWeatherUseFixedLocation(useFixed: Boolean) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.WEATHER_USE_FIXED_LOCATION] = useFixed
        }
    }

    suspend fun setWeatherFixedCity(city: GeocodedCity) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.WEATHER_USE_FIXED_LOCATION] = true
            prefs[Keys.WEATHER_CITY_NAME] = city.name
            prefs[Keys.WEATHER_LATITUDE] = city.latitude
            prefs[Keys.WEATHER_LONGITUDE] = city.longitude
        }
    }

    suspend fun clearWeatherFixedCity() {
        context.solisDataStore.edit { prefs ->
            prefs.remove(Keys.WEATHER_CITY_NAME)
            prefs.remove(Keys.WEATHER_LATITUDE)
            prefs.remove(Keys.WEATHER_LONGITUDE)
        }
    }

    suspend fun setCustomAppLabel(preferenceKey: String, customLabel: String?) {
        if (preferenceKey.isBlank()) return
        context.solisDataStore.edit { prefs ->
            val current = parseStringMap(prefs[Keys.CUSTOM_APP_LABELS]).toMutableMap()
            val clean = customLabel?.trim().orEmpty().replace("\n", " ")
            if (clean.isEmpty()) {
                current.remove(preferenceKey)
            } else {
                current[preferenceKey] = clean
            }
            prefs[Keys.CUSTOM_APP_LABELS] = current.entries.joinToString("\n") { "${it.key}=${it.value}" }
        }
    }

    suspend fun saveFavoriteFolder(folder: FavoriteFolder) {
        context.solisDataStore.edit { prefs ->
            val current = BackupManager.parseFolders(prefs[Keys.FAVORITE_FOLDERS_JSON]).toMutableList()
            val idx = current.indexOfFirst { it.id == folder.id }
            if (idx >= 0) {
                current[idx] = folder
            } else {
                current.add(folder)
            }
            prefs[Keys.FAVORITE_FOLDERS_JSON] = BackupManager.serializeFolders(current)
        }
    }

    suspend fun deleteFavoriteFolder(folderId: String) {
        context.solisDataStore.edit { prefs ->
            val current = BackupManager.parseFolders(prefs[Keys.FAVORITE_FOLDERS_JSON])
                .filterNot { it.id == folderId }
            prefs[Keys.FAVORITE_FOLDERS_JSON] = BackupManager.serializeFolders(current)
        }
    }

    suspend fun restoreFromBackup(restored: LauncherPreferences) {
        context.solisDataStore.edit { prefs ->
            prefs[Keys.FAVORITES_ORDERED] = restored.favoritePackages.joinToString("\n")
            prefs[Keys.HIDDEN_PACKAGES] = restored.hiddenPackages
            prefs[Keys.STYLE_PRESET] = restored.stylePreset.name
            prefs[Keys.WALLPAPER_STYLE] = restored.wallpaperStyle.name
            prefs[Keys.FONT_STYLE] = restored.fontStyle.name
            prefs[Keys.ICON_STYLE] = restored.iconStyle.name
            prefs[Keys.ALPHABET_SIDE] = restored.alphabetSide.name
            prefs[Keys.ALPHABET_ALWAYS_VISIBLE] = restored.alphabetAlwaysVisible
            prefs[Keys.ALPHABET_FONT_SIZE] = restored.alphabetFontSize.name
            prefs[Keys.ALPHABET_WAVE_INTENSITY] = restored.alphabetWaveIntensity.name
            prefs[Keys.SHOW_ALPHABET_BUBBLE] = restored.showAlphabetBubble
            prefs[Keys.ALPHABET_HAPTICS_ENABLED] = restored.alphabetHapticsEnabled
            prefs[Keys.SHOW_SEARCH_ICON] = restored.showSearchIcon
            prefs[Keys.SHOW_CLOCK] = restored.showClock
            prefs[Keys.SHOW_WIDGETS] = restored.showWidgets
            prefs[Keys.SHOW_CALENDAR_WIDGET] = restored.showCalendarWidget
            prefs[Keys.SHOW_MINDFUL_USAGE_CARD] = restored.showMindfulUsageCard
            prefs[Keys.MINDFUL_CARD_PLACEMENT] = restored.mindfulCardPlacement.name
            prefs[Keys.MINDFUL_PAUSE_PACKAGES] = restored.mindfulPausePackages
            prefs[Keys.SHOW_NOTIFICATION_BADGES] = restored.showNotificationBadges
            prefs[Keys.SHOW_MEDIA_MINI_PLAYER] = restored.showMediaMiniPlayer
            if (restored.externalIconPackPackage.isNotBlank()) {
                prefs[Keys.EXTERNAL_ICON_PACK_PACKAGE] = restored.externalIconPackPackage
            } else {
                prefs.remove(Keys.EXTERNAL_ICON_PACK_PACKAGE)
            }
            prefs[Keys.USE_24H_FORMAT] = restored.use24HourFormat
            prefs[Keys.LIST_DENSITY] = restored.listDensity.name
            prefs[Keys.LIST_ALIGNMENT] = restored.listAlignment.name
            prefs[Keys.TEXT_SIZE_SCALE] = restored.textSizeScale.name
            prefs[Keys.ICON_SIZE_SCALE] = restored.iconSizeScale.name
            prefs[Keys.WEATHER_USE_FIXED_LOCATION] = restored.weatherUseFixedLocation
            prefs[Keys.WEATHER_CITY_NAME] = restored.weatherCityName
            val lat = restored.weatherLatitude
            val lon = restored.weatherLongitude
            if (lat != null && lon != null) {
                prefs[Keys.WEATHER_LATITUDE] = lat
                prefs[Keys.WEATHER_LONGITUDE] = lon
            } else {
                prefs.remove(Keys.WEATHER_LATITUDE)
                prefs.remove(Keys.WEATHER_LONGITUDE)
            }
            prefs[Keys.CUSTOM_APP_LABELS] = restored.customAppLabels.entries
                .joinToString("\n") { "${it.key}=${it.value}" }
            prefs[Keys.FAVORITE_FOLDERS_JSON] = BackupManager.serializeFolders(restored.favoriteFolders)
        }
    }

    suspend fun incrementAppLaunchCount(packageName: String) {
        if (packageName.isBlank()) return
        context.solisDataStore.edit { prefs ->
            val counts = parseLaunchCounts(prefs[Keys.APP_LAUNCH_COUNTS]).toMutableMap()
            counts[packageName] = (counts[packageName] ?: 0) + 1
            val trimmed = if (counts.size > MAX_TRACKED_LAUNCH_PACKAGES) {
                counts.entries
                    .sortedByDescending { it.value }
                    .take(MAX_TRACKED_LAUNCH_PACKAGES)
                    .associate { it.key to it.value }
            } else {
                counts
            }
            prefs[Keys.APP_LAUNCH_COUNTS] = trimmed.entries.joinToString("\n") { "${it.key}=${it.value}" }
        }
    }

    suspend fun resetCustomizationToDefaults() {
        context.solisDataStore.edit { prefs ->
            prefs.remove(Keys.STYLE_PRESET)
            prefs.remove(Keys.WALLPAPER_STYLE)
            prefs.remove(Keys.FONT_STYLE)
            prefs.remove(Keys.ICON_STYLE)
            prefs.remove(Keys.EXTERNAL_ICON_PACK_PACKAGE)
            prefs.remove(Keys.LEGACY_SHOW_APP_ICONS)
            prefs.remove(Keys.ALPHABET_SIDE)
            prefs.remove(Keys.ALPHABET_ALWAYS_VISIBLE)
            prefs.remove(Keys.ALPHABET_FONT_SIZE)
            prefs.remove(Keys.ALPHABET_WAVE_INTENSITY)
            prefs.remove(Keys.SHOW_ALPHABET_BUBBLE)
            prefs.remove(Keys.ALPHABET_HAPTICS_ENABLED)
            prefs.remove(Keys.SHOW_SEARCH_ICON)
            prefs.remove(Keys.SHOW_CLOCK)
            prefs.remove(Keys.SHOW_WIDGETS)
            prefs.remove(Keys.USE_24H_FORMAT)
            prefs.remove(Keys.LIST_DENSITY)
            prefs.remove(Keys.LIST_ALIGNMENT)
            prefs.remove(Keys.TEXT_SIZE_SCALE)
            prefs.remove(Keys.ICON_SIZE_SCALE)
            prefs.remove(Keys.WEATHER_USE_FIXED_LOCATION)
            prefs.remove(Keys.WEATHER_CITY_NAME)
            prefs.remove(Keys.WEATHER_LATITUDE)
            prefs.remove(Keys.WEATHER_LONGITUDE)
        }
    }

    private fun parseStringMap(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        val result = LinkedHashMap<String, String>()
        for (line in raw.split("\n")) {
            val sep = line.indexOf('=')
            if (sep <= 0 || sep >= line.lastIndex) continue
            val k = line.substring(0, sep).trim()
            val v = line.substring(sep + 1).trim()
            if (k.isNotEmpty() && v.isNotEmpty()) {
                result[k] = v
            }
        }
        return result
    }

    private fun parseLaunchCounts(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        val result = LinkedHashMap<String, Int>()
        for (line in raw.split("\n")) {
            val sep = line.lastIndexOf('=')
            if (sep <= 0 || sep >= line.lastIndex) continue
            val pkg = line.substring(0, sep).trim()
            val count = line.substring(sep + 1).trim().toIntOrNull() ?: continue
            if (pkg.isNotEmpty() && count > 0) {
                result[pkg] = count
            }
        }
        return result
    }

    companion object {
        private const val MAX_TRACKED_LAUNCH_PACKAGES = 300
    }

    private fun parseIconStyle(
        raw: String?,
        legacyShowIcons: Boolean?,
        fallback: IconVisualStyle,
    ): IconVisualStyle {
        if (raw.isNullOrBlank()) {
            return if (legacyShowIcons == false) IconVisualStyle.HIDDEN else fallback
        }
        return when (raw) {
            "NIAGARA_DOTS" -> IconVisualStyle.SOLIS_DOTS
            "SOFT_NATURE", "MONOCHROME_BW", "INK_OUTLINE", "CHAMPAGNE_LUXE" -> IconVisualStyle.LAWN_LINE
            "VIBRANT_POP" -> IconVisualStyle.PASTEL_TONAL
            "CARTOON_STICKER" -> IconVisualStyle.SOFT_STICKER
            else -> runCatching { IconVisualStyle.valueOf(raw) }.getOrDefault(fallback)
        }
    }

    private inline fun <reified T : Enum<T>> parseEnum(raw: String?, fallback: T): T {
        if (raw.isNullOrBlank()) return fallback
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
    }
}
