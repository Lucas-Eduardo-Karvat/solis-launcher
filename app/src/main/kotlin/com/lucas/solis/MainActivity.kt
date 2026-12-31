package com.lucas.solis

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lucas.solis.core.ui.LocalSolisPalette
import com.lucas.solis.core.ui.SolisTheme
import com.lucas.solis.feature.launcher.LauncherScreen
import com.lucas.solis.feature.launcher.LauncherViewModel
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {

    private val openSettingsTrigger = MutableStateFlow<Boolean?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIntentAction(intent)

        val repository = (application as SolisApplication).container.appRepository

        setContent {
            val launcherViewModel: LauncherViewModel = viewModel(
                factory = LauncherViewModel.factory(repository),
            )
            val uiState by launcherViewModel.uiState.collectAsStateWithLifecycle()
            val pendingSettingsAction by openSettingsTrigger.collectAsStateWithLifecycle()

            // Keep weather (45-min TTL), calendar agenda, daily usage, and notification access fresh
            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                launcherViewModel.refreshHomeWidgets(forceWeather = false)
                launcherViewModel.updateNotificationPermission(
                    repository.hasNotificationAccess(this@MainActivity),
                )
            }

            LaunchedEffect(pendingSettingsAction) {
                when (pendingSettingsAction) {
                    true -> {
                        launcherViewModel.onOpenSolisSettings()
                        openSettingsTrigger.value = null
                    }
                    false -> {
                        launcherViewModel.returnToHomeTop()
                        openSettingsTrigger.value = null
                    }
                    null -> Unit
                }
            }

            SolisTheme(preferences = uiState.preferences) {
                val view = LocalView.current
                // Keep system bar icons crisp white inside dark Solis Studio; adaptive on Home screen.
                val useDarkSystemIcons = if (uiState.isSettingsOpen) {
                    false
                } else {
                    LocalSolisPalette.current.useDarkText
                }
                SideEffect {
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = useDarkSystemIcons
                    controller.isAppearanceLightNavigationBars = useDarkSystemIcons
                }

                // Intercept Back so pressing Back on the home screen closes overlays or returns to true top.
                BackHandler {
                    when {
                        uiState.pendingMindfulPauseApp != null -> launcherViewModel.dismissMindfulPause()
                        uiState.openFolder != null -> launcherViewModel.dismissFolder()
                        uiState.selectedAppForMenu != null -> launcherViewModel.dismissAppMenu()
                        uiState.isSettingsOpen -> launcherViewModel.setSettingsOpen(false)
                        uiState.isSearching -> launcherViewModel.onSearchToggle(false)
                        uiState.isBrowsingAllApps -> launcherViewModel.returnToHomeTop()
                        else -> launcherViewModel.returnToHomeTop()
                    }
                }

                LauncherScreen(viewModel = launcherViewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntentAction(intent)
    }

    private fun handleIntentAction(intent: Intent?) {
        if (intent?.getBooleanExtra(EXTRA_OPEN_SETTINGS, false) == true) {
            openSettingsTrigger.value = true
        } else if (intent != null) {
            openSettingsTrigger.value = false
        }
    }

    companion object {
        const val EXTRA_OPEN_SETTINGS = "open_settings"
    }
}
