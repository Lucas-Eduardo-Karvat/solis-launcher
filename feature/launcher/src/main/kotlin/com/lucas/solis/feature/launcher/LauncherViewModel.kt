package com.lucas.solis.feature.launcher

import android.graphics.drawable.Drawable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.lucas.solis.core.data.AppRepository
import com.lucas.solis.core.model.AlphabetSide
import com.lucas.solis.core.model.AppInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Coordinates installed apps, favorites, search filtering, and alphabet rail indexing.
 */
class LauncherViewModel(
    private val repository: AppRepository,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val isSearching = MutableStateFlow(false)
    private val selectedAppForMenu = MutableStateFlow<AppInfo?>(null)
    private val isSettingsOpen = MutableStateFlow(false)

    val uiState: StateFlow<LauncherUiState> = combine(
        repository.installedApps(),
        repository.preferences,
        searchQuery,
        isSearching,
        selectedAppForMenu,
        isSettingsOpen,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val allApps = values[0] as List<AppInfo>
        val prefs = values[1] as com.lucas.solis.core.model.LauncherPreferences
        val query = values[2] as String
        val searching = values[3] as Boolean
        val selectedApp = values[4] as AppInfo?
        val settingsOpen = values[5] as Boolean

        val appByPackage = allApps.associateBy { it.packageName }
        val favorites = prefs.favoritePackages.mapNotNull { appByPackage[it] }
        val hiddenApps = allApps.filter { it.packageName in prefs.hiddenPackages }
        val visibleApps = allApps.filter { it.packageName !in prefs.hiddenPackages }

        val filtered = if (query.isBlank()) {
            visibleApps
        } else {
            val q = query.trim()
            allApps.filter { it.label.contains(q, ignoreCase = true) }
        }

        val (letters, letterToIndex) = buildAlphabetIndex(
            favoritesCount = favorites.size,
            visibleApps = visibleApps,
        )

        LauncherUiState(
            favorites = favorites,
            visibleApps = visibleApps,
            hiddenApps = hiddenApps,
            filteredApps = filtered,
            availableLetters = letters,
            letterToListIndex = letterToIndex,
            searchQuery = query,
            isSearching = searching,
            preferences = prefs,
            selectedAppForMenu = selectedApp,
            isSettingsOpen = settingsOpen,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState(),
    )

    fun getAppIcon(packageName: String): Drawable? = repository.getAppIcon(packageName)

    fun onAppClick(app: AppInfo) {
        repository.launchApp(app)
        if (isSearching.value) {
            searchQuery.value = ""
            isSearching.value = false
        }
    }

    fun onAppLongClick(app: AppInfo) {
        selectedAppForMenu.value = app
    }

    fun dismissAppMenu() {
        selectedAppForMenu.value = null
    }

    fun toggleFavorite(app: AppInfo) {
        viewModelScope.launch {
            repository.toggleFavorite(app.packageName)
            selectedAppForMenu.value = null
        }
    }

    fun toggleHidden(app: AppInfo) {
        viewModelScope.launch {
            repository.toggleHidden(app.packageName)
            selectedAppForMenu.value = null
        }
    }

    fun openAppInfo(app: AppInfo) {
        selectedAppForMenu.value = null
        repository.openAppInfo(app.packageName)
    }

    fun uninstallApp(app: AppInfo) {
        selectedAppForMenu.value = null
        repository.requestUninstall(app.packageName)
    }

    fun onSearchToggle(active: Boolean) {
        isSearching.value = active
        if (!active) {
            searchQuery.value = ""
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onSearchSubmit() {
        val results = uiState.value.filteredApps
        if (results.size == 1) {
            onAppClick(results.first())
        }
    }

    fun setSettingsOpen(open: Boolean) {
        isSettingsOpen.value = open
    }

    fun setAlphabetSide(side: AlphabetSide) {
        viewModelScope.launch {
            repository.setAlphabetSide(side)
        }
    }

    fun setShowAppIcons(show: Boolean) {
        viewModelScope.launch {
            repository.setShowAppIcons(show)
        }
    }

    companion object {
        /**
         * Computes the LazyColumn item index for each section letter, accounting for the
         * clock header and favorites section that precede the alphabetical list.
         */
        internal fun buildAlphabetIndex(
            favoritesCount: Int,
            visibleApps: List<AppInfo>,
        ): Pair<List<Char>, Map<Char, Int>> {
            // Item 0: ClockHeader
            // If favorites > 0: Favorites header (1) + favoritesCount items
            var offset = 1 + if (favoritesCount > 0) (1 + favoritesCount) else 0

            val letters = mutableListOf<Char>()
            val indexMap = linkedMapOf<Char, Int>()
            var lastLetter: Char? = null

            for (app in visibleApps) {
                if (app.indexLetter != lastLetter) {
                    lastLetter = app.indexLetter
                    letters.add(app.indexLetter)
                    indexMap[app.indexLetter] = offset
                    offset += 1 // section header item
                }
                offset += 1 // app row item
            }

            return letters to indexMap
        }

        fun factory(repository: AppRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LauncherViewModel(repository) as T
                }
            }
    }
}
