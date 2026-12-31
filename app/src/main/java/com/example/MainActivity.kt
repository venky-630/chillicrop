package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.configureAppCheck
import com.example.ui.AppTab
import com.example.ui.ChilliGuardViewModel
import com.example.ui.components.BotanicalAmbientBackground
import com.example.ui.components.FloatingGlassBottomBar
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.ScanScreen
import com.example.ui.screens.WeatherScreen
import com.example.ui.theme.ChilliGuardTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before Compose UI or ViewModels.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            ChilliGuardTheme {
                ChilliGuardApp()
            }
        }
    }
}

@Composable
fun ChilliGuardApp(
    viewModel: ChilliGuardViewModel = viewModel()
) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val scanState by viewModel.scanState.collectAsStateWithLifecycle()
    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val selectedLocation by viewModel.selectedLocation.collectAsStateWithLifecycle()
    val scanHistory by viewModel.scanHistory.collectAsStateWithLifecycle()

    if (selectedTab != AppTab.SCAN) {
        BackHandler { viewModel.selectTab(AppTab.SCAN) }
    }

    BotanicalAmbientBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith
                        fadeOut(animationSpec = tween(160))
                },
                label = "tab_content_transition"
            ) { tab ->
                when (tab) {
                    AppTab.SCAN -> ScanScreen(
                        scanState = scanState,
                        weatherState = weatherState,
                        onImageSelected = viewModel::analyzePlantFromUri,
                        onRetry = viewModel::retryLastScan,
                        onReset = viewModel::resetScan,
                        onWeatherPillClick = { viewModel.selectTab(AppTab.WEATHER) }
                    )

                    AppTab.WEATHER -> WeatherScreen(
                        weatherState = weatherState,
                        selectedLocation = selectedLocation,
                        onSelectLocation = viewModel::selectLocationAndFetchWeather,
                        onRefresh = { viewModel.refreshWeather() }
                    )

                    AppTab.HISTORY -> HistoryScreen(
                        scans = scanHistory,
                        onDeleteScan = viewModel::deleteScanRecord,
                        onStartScanClick = { viewModel.selectTab(AppTab.SCAN) }
                    )
                }
            }

            FloatingGlassBottomBar(
                selectedTab = selectedTab,
                historyCount = scanHistory.size,
                onSelectTab = viewModel::selectTab,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
