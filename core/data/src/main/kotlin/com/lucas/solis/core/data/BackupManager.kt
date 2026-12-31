package com.lucas.solis.core.data

import com.lucas.solis.core.model.AlphabetFontSize
import com.lucas.solis.core.model.AlphabetSide
import com.lucas.solis.core.model.AlphabetWaveIntensity
import com.lucas.solis.core.model.FavoriteFolder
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
import org.json.JSONArray
import org.json.JSONObject

/**
 * Pure JSON backup serializer/deserializer for portable 1-file Solis Launcher backups.
 */
object BackupManager {

    private const val SCHEMA_VERSION = 1

    fun exportToJson(prefs: LauncherPreferences): String {
        val root = JSONObject()
        root.put("app", "SolisLauncher")
        root.put("schemaVersion", SCHEMA_VERSION)

        val p = JSONObject()
        p.put("stylePreset", prefs.stylePreset.name)
        p.put("wallpaperStyle", prefs.wallpaperStyle.name)
        p.put("fontStyle", prefs.fontStyle.name)
        p.put("iconStyle", prefs.iconStyle.name)
        p.put("alphabetSide", prefs.alphabetSide.name)
        p.put("alphabetAlwaysVisible", prefs.alphabetAlwaysVisible)
        p.put("alphabetFontSize", prefs.alphabetFontSize.name)
        p.put("alphabetWaveIntensity", prefs.alphabetWaveIntensity.name)
        p.put("showAlphabetBubble", prefs.showAlphabetBubble)
        p.put("alphabetHapticsEnabled", prefs.alphabetHapticsEnabled)
        p.put("showSearchIcon", prefs.showSearchIcon)
        p.put("showClock", prefs.showClock)
        p.put("showWidgets", prefs.showWidgets)
        p.put("showCalendarWidget", prefs.showCalendarWidget)
        p.put("showMindfulUsageCard", prefs.showMindfulUsageCard)
        p.put("mindfulCardPlacement", prefs.mindfulCardPlacement.name)
        p.put("showNotificationBadges", prefs.showNotificationBadges)
        p.put("showMediaMiniPlayer", prefs.showMediaMiniPlayer)
        p.put("externalIconPackPackage", prefs.externalIconPackPackage)
        p.put("use24HourFormat", prefs.use24HourFormat)
        p.put("listDensity", prefs.listDensity.name)
        p.put("listAlignment", prefs.listAlignment.name)
        p.put("textSizeScale", prefs.textSizeScale.name)
        p.put("iconSizeScale", prefs.iconSizeScale.name)
        p.put("weatherUseFixedLocation", prefs.weatherUseFixedLocation)
        p.put("weatherCityName", prefs.weatherCityName)
        prefs.weatherLatitude?.let { p.put("weatherLatitude", it) }
        prefs.weatherLongitude?.let { p.put("weatherLongitude", it) }

        p.put("favoritePackages", JSONArray(prefs.favoritePackages))
        p.put("hiddenPackages", JSONArray(prefs.hiddenPackages.toList()))
        p.put("mindfulPausePackages", JSONArray(prefs.mindfulPausePackages.toList()))

        val labelsObj = JSONObject()
        prefs.customAppLabels.forEach { (k, v) -> labelsObj.put(k, v) }
        p.put("customAppLabels", labelsObj)

        val foldersArr = JSONArray()
        prefs.favoriteFolders.forEach { folder ->
            foldersArr.put(
                JSONObject().apply {
                    put("id", folder.id)
                    put("name", folder.name)
                    put("memberKeys", JSONArray(folder.memberKeys))
                },
            )
        }
        p.put("favoriteFolders", foldersArr)

        root.put("preferences", p)
        return root.toString(2)
    }

    fun importFromJson(rawJson: String): LauncherPreferences? = runCatching {
        val root = JSONObject(rawJson)
        val p = root.optJSONObject("preferences") ?: return@runCatching null
        val defaults = LauncherPreferences()

        val stylePreset = parseEnum(p.optString("stylePreset"), defaults.stylePreset)
        val wallpaperStyle = parseEnum(p.optString("wallpaperStyle"), stylePreset.defaultWallpaper)
        val fontStyle = parseEnum(p.optString("fontStyle"), stylePreset.defaultFont)
        val iconRaw = p.optString("iconStyle")
        val iconStyle = if (iconRaw == "NIAGARA_DOTS") {
            IconVisualStyle.SOLIS_DOTS
        } else {
            parseEnum(iconRaw, stylePreset.defaultIconStyle)
        }

        val favorites = readStringList(p.optJSONArray("favoritePackages"))
        val hidden = readStringList(p.optJSONArray("hiddenPackages")).toSet()
        val pausePkgs = readStringList(p.optJSONArray("mindfulPausePackages")).toSet()

        val customLabels = LinkedHashMap<String, String>()
        p.optJSONObject("customAppLabels")?.let { obj ->
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = obj.optString(k, "").trim()
                if (k.isNotBlank() && v.isNotEmpty()) {
                    customLabels[k] = v
                }
            }
        }

        val folders = parseFoldersJsonArray(p.optJSONArray("favoriteFolders"))

        LauncherPreferences(
            favoritePackages = favorites,
            hiddenPackages = hidden,
            stylePreset = stylePreset,
            wallpaperStyle = wallpaperStyle,
            fontStyle = fontStyle,
            iconStyle = iconStyle,
            alphabetSide = parseEnum(p.optString("alphabetSide"), defaults.alphabetSide),
            alphabetAlwaysVisible = p.optBoolean("alphabetAlwaysVisible", defaults.alphabetAlwaysVisible),
            alphabetFontSize = parseEnum(p.optString("alphabetFontSize"), defaults.alphabetFontSize),
            alphabetWaveIntensity = parseEnum(p.optString("alphabetWaveIntensity"), defaults.alphabetWaveIntensity),
            showAlphabetBubble = p.optBoolean("showAlphabetBubble", defaults.showAlphabetBubble),
            alphabetHapticsEnabled = p.optBoolean("alphabetHapticsEnabled", defaults.alphabetHapticsEnabled),
            showSearchIcon = p.optBoolean("showSearchIcon", defaults.showSearchIcon),
            showClock = p.optBoolean("showClock", defaults.showClock),
            showWidgets = p.optBoolean("showWidgets", defaults.showWidgets),
            showCalendarWidget = p.optBoolean("showCalendarWidget", defaults.showCalendarWidget),
            showMindfulUsageCard = p.optBoolean("showMindfulUsageCard", defaults.showMindfulUsageCard),
            mindfulCardPlacement = parseEnum(p.optString("mindfulCardPlacement"), defaults.mindfulCardPlacement),
            mindfulPausePackages = pausePkgs,
            showNotificationBadges = p.optBoolean("showNotificationBadges", defaults.showNotificationBadges),
            showMediaMiniPlayer = p.optBoolean("showMediaMiniPlayer", defaults.showMediaMiniPlayer),
            externalIconPackPackage = p.optString("externalIconPackPackage", ""),
            use24HourFormat = p.optBoolean("use24HourFormat", defaults.use24HourFormat),
            listDensity = parseEnum(p.optString("listDensity"), defaults.listDensity),
            listAlignment = parseEnum(p.optString("listAlignment"), defaults.listAlignment),
            textSizeScale = parseEnum(p.optString("textSizeScale"), defaults.textSizeScale),
            iconSizeScale = parseEnum(p.optString("iconSizeScale"), defaults.iconSizeScale),
            weatherUseFixedLocation = p.optBoolean("weatherUseFixedLocation", defaults.weatherUseFixedLocation),
            weatherCityName = p.optString("weatherCityName", ""),
            weatherLatitude = if (p.has("weatherLatitude")) p.optDouble("weatherLatitude") else null,
            weatherLongitude = if (p.has("weatherLongitude")) p.optDouble("weatherLongitude") else null,
            customAppLabels = customLabels,
            favoriteFolders = folders,
        )
    }.getOrNull()

    internal fun serializeFolders(folders: List<FavoriteFolder>): String {
        val arr = JSONArray()
        for (folder in folders) {
            arr.put(
                JSONObject().apply {
                    put("id", folder.id)
                    put("name", folder.name)
                    put("memberKeys", JSONArray(folder.memberKeys))
                },
            )
        }
        return arr.toString()
    }

    internal fun parseFolders(raw: String?): List<FavoriteFolder> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching { parseFoldersJsonArray(JSONArray(raw)) }.getOrDefault(emptyList())
    }

    private fun parseFoldersJsonArray(arr: JSONArray?): List<FavoriteFolder> {
        if (arr == null) return emptyList()
        val result = ArrayList<FavoriteFolder>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("id", "").trim()
            val name = obj.optString("name", "").trim()
            if (id.isEmpty() || name.isEmpty()) continue
            val members = readStringList(obj.optJSONArray("memberKeys"))
            result.add(FavoriteFolder(id = id, name = name, memberKeys = members))
        }
        return result
    }

    private fun readStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val list = ArrayList<String>(arr.length())
        for (i in 0 until arr.length()) {
            val s = arr.optString(i, "").trim()
            if (s.isNotEmpty()) list.add(s)
        }
        return list
    }

    private inline fun <reified T : Enum<T>> parseEnum(raw: String?, fallback: T): T {
        if (raw.isNullOrBlank()) return fallback
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
    }
}
