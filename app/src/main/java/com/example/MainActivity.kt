package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.TurboBottomBar
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FreeFireScreen
import com.example.ui.screens.MonitorScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.strings.LocalAppStrings
import com.example.ui.strings.stringsFor
import com.example.ui.theme.FFTurboBoosterTheme
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.TurboViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FFTurboBoosterApp()
        }
    }
}

@Composable
fun FFTurboBoosterApp(
    viewModel: TurboViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = stringsFor(uiState.preferences.language)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusMessage()
    }

    CompositionLocalProvider(LocalAppStrings provides strings) {
        FFTurboBoosterTheme(themeMode = uiState.preferences.themeMode) {
            Crossfade(targetState = uiState.showSplash, label = "splash_to_main") { showSplash ->
                if (showSplash) {
                    SplashScreen(onFinished = viewModel::dismissSplash)
                } else {
                    BackHandler(enabled = uiState.currentTab != AppTab.DASHBOARD) {
                        viewModel.selectTab(AppTab.DASHBOARD)
                    }

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        contentWindowInsets = WindowInsets.statusBars,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        bottomBar = {
                            TurboBottomBar(
                                currentTab = uiState.currentTab,
                                onSelectTab = viewModel::selectTab
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            AnimatedContent(
                                targetState = uiState.currentTab,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "tab_content"
                            ) { tab ->
                                when (tab) {
                                    AppTab.DASHBOARD -> DashboardScreen(
                                        uiState = uiState,
                                        onBoostClick = viewModel::triggerBoost,
                                        onViewLastReport = viewModel::showLastBoostReport,
                                        onDismissBoostSheet = viewModel::dismissBoostSheet,
                                        onStartTimer = { viewModel.startOrResumeSession() },
                                        onPauseTimer = viewModel::pauseSession,
                                        onSaveTimer = viewModel::saveAndStopSession,
                                        onResetTimer = viewModel::resetSession,
                                        onNavigateToMonitor = { viewModel.selectTab(AppTab.MONITOR) },
                                        onNavigateToFreeFire = { viewModel.selectTab(AppTab.FREE_FIRE) },
                                        onRefreshSnapshot = viewModel::refreshSnapshotNow
                                    )

                                    AppTab.FREE_FIRE -> FreeFireScreen(
                                        uiState = uiState,
                                        onSelectVariant = viewModel::selectFreeFireVariant,
                                        onLaunchGame = viewModel::launchSelectedGame,
                                        onRunPingTest = viewModel::runPingTest,
                                        onDeleteSession = viewModel::deleteSession,
                                        onClearSessions = viewModel::clearAllSessions
                                    )

                                    AppTab.MONITOR -> MonitorScreen(
                                        uiState = uiState
                                    )

                                    AppTab.SETTINGS -> SettingsScreen(
                                        uiState = uiState,
                                        onSelectLanguage = viewModel::setLanguage,
                                        onSelectTheme = viewModel::setThemeMode,
                                        onUpdateDashboardConfig = viewModel::updateDashboardConfig,
                                        onSetNotificationsEnabled = viewModel::setNotificationsEnabled,
                                        onSetAutoStartTimer = viewModel::setAutoStartTimer
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
