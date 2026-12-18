package com.lucas.solis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lucas.solis.core.ui.SolisTheme
import com.lucas.solis.feature.launcher.LauncherScreen
import com.lucas.solis.feature.launcher.LauncherViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = (application as SolisApplication).container.appRepository

        setContent {
            SolisTheme {
                val launcherViewModel: LauncherViewModel = viewModel(
                    factory = LauncherViewModel.factory(repository),
                )
                val uiState by launcherViewModel.uiState.collectAsStateWithLifecycle()

                // Intercept Back so pressing Back on the home screen closes overlays or stays home.
                BackHandler {
                    when {
                        uiState.selectedAppForMenu != null -> launcherViewModel.dismissAppMenu()
                        uiState.isSettingsOpen -> launcherViewModel.setSettingsOpen(false)
                        uiState.isSearching -> launcherViewModel.onSearchToggle(false)
                    }
                }

                LauncherScreen(viewModel = launcherViewModel)
            }
        }
    }
}
