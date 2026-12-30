package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.launcher.SystemShortcutsHelper
import com.example.data.local.GamingDatabase
import com.example.data.local.GamingRepository
import com.example.data.local.GamingSessionEntity
import com.example.data.local.PerformanceSampleEntity
import com.example.data.local.PreferencesRepository
import com.example.data.model.AppLanguage
import com.example.data.model.AppPreferences
import com.example.data.model.BoostReport
import com.example.data.model.DashboardConfig
import com.example.data.model.FreeFireVariant
import com.example.data.model.PingResult
import com.example.data.model.TelemetrySnapshot
import com.example.data.model.ThemeMode
import com.example.data.telemetry.DeviceTelemetryProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class AppTab {
    DASHBOARD, FREE_FIRE, MONITOR, SETTINGS
}

enum class SessionState {
    IDLE, RUNNING, PAUSED
}

data class SessionTrackerUiState(
    val state: SessionState = SessionState.IDLE,
    val elapsedSeconds: Long = 0L,
    val startedAtMillis: Long = 0L,
    val startTempC: Float = 0f,
    val startBatteryPct: Int = 0,
    val gameName: String = FreeFireVariant.STANDARD.displayName,
    val ramSamples: List<Float> = emptyList()
)

data class TurboUiState(
    val showSplash: Boolean = true,
    val currentTab: AppTab = AppTab.DASHBOARD,
    val snapshot: TelemetrySnapshot = TelemetrySnapshot(),
    val preferences: AppPreferences = AppPreferences(),
    val isBoosting: Boolean = false,
    val lastBoostReport: BoostReport? = null,
    val showBoostSheet: Boolean = false,
    val pingResults: List<PingResult> = emptyList(),
    val isTestingPing: Boolean = false,
    val liveHistory: List<PerformanceSampleEntity> = emptyList(),
    val sessions: List<GamingSessionEntity> = emptyList(),
    val sessionTracker: SessionTrackerUiState = SessionTrackerUiState(),
    val statusMessage: String? = null
)

class TurboViewModel(application: Application) : AndroidViewModel(application) {

    private val telemetryProvider = DeviceTelemetryProvider(application)
    private val preferencesRepo = PreferencesRepository(application)
    private val gamingDb = GamingDatabase.getInstance(application)
    private val gamingRepo = GamingRepository(gamingDb.gamingDao())

    private val _showSplash = MutableStateFlow(true)
    private val _currentTab = MutableStateFlow(AppTab.DASHBOARD)
    private val _snapshot = MutableStateFlow(telemetryProvider.captureSnapshot())
    private val _isBoosting = MutableStateFlow(false)
    private val _lastBoostReport = MutableStateFlow<BoostReport?>(null)
    private val _showBoostSheet = MutableStateFlow(false)
    private val _pingResults = MutableStateFlow<List<PingResult>>(emptyList())
    private val _isTestingPing = MutableStateFlow(false)
    private val _sessionTracker = MutableStateFlow(SessionTrackerUiState())
    private val _statusMessage = MutableStateFlow<String?>(null)

    private var timerJob: Job? = null
    private var sampleCounter = 0

    val preferences: StateFlow<AppPreferences> = preferencesRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AppPreferences()
    )

    private val _uiState = MutableStateFlow(TurboUiState())
    val uiState: StateFlow<TurboUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                combine(_showSplash, _currentTab, _snapshot, preferences, _isBoosting) { splash, tab, snap, prefs, boosting ->
                    PartA(splash, tab, snap, prefs, boosting)
                },
                combine(_lastBoostReport, _showBoostSheet, _pingResults, _isTestingPing, _sessionTracker) { report, sheet, ping, testing, tracker ->
                    PartB(report, sheet, ping, testing, tracker)
                },
                combine(gamingRepo.recentSamples, gamingRepo.sessions, _statusMessage) { samples, sessions, msg ->
                    PartC(samples, sessions, msg)
                }
            ) { a, b, c ->
                TurboUiState(
                    showSplash = a.showSplash,
                    currentTab = a.currentTab,
                    snapshot = a.snapshot,
                    preferences = a.preferences,
                    isBoosting = a.isBoosting,
                    lastBoostReport = b.report,
                    showBoostSheet = b.showSheet,
                    pingResults = b.pingResults,
                    isTestingPing = b.isTestingPing,
                    sessionTracker = b.tracker,
                    liveHistory = c.samples.reversed(),
                    sessions = c.sessions,
                    statusMessage = c.message
                )
            }.collect { combined ->
                _uiState.value = combined
            }
        }

        // Real hardware telemetry polling loop (every 2 seconds)
        viewModelScope.launch {
            while (isActive) {
                val snap = telemetryProvider.captureSnapshot()
                _snapshot.value = snap

                if (_sessionTracker.value.state == SessionState.RUNNING) {
                    _sessionTracker.update { cur ->
                        cur.copy(ramSamples = (cur.ramSamples + snap.ram.usagePercent).takeLast(120))
                    }
                }

                // Persist a sample to Room every ~6 seconds for live performance charts
                if (sampleCounter % 3 == 0) {
                    val bestPing = _pingResults.value
                        .mapNotNull { it.latencyMs }
                        .minOrNull()
                    gamingRepo.recordSample(
                        PerformanceSampleEntity(
                            timestampMillis = snap.timestampMillis,
                            ramPercent = snap.ram.usagePercent,
                            batteryTempC = snap.battery.temperatureCelsius,
                            batteryPercent = snap.battery.percentage,
                            pingMs = bestPing
                        )
                    )
                }
                sampleCounter++
                delay(2000L)
            }
        }
    }

    fun dismissSplash() {
        _showSplash.value = false
    }

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun triggerBoost() {
        if (_isBoosting.value) return
        viewModelScope.launch {
            _isBoosting.value = true
            val startTime = System.currentTimeMillis()
            val report = telemetryProvider.runSafeOptimization()
            // Keep brief visual sweep so animation completes smoothly
            val elapsed = System.currentTimeMillis() - startTime
            if (elapsed < 1100L) delay(1100L - elapsed)
            _snapshot.value = telemetryProvider.captureSnapshot()
            _lastBoostReport.value = report
            _isBoosting.value = false
            _showBoostSheet.value = true
        }
    }

    fun showLastBoostReport() {
        if (_lastBoostReport.value != null) {
            _showBoostSheet.value = true
        }
    }

    fun dismissBoostSheet() {
        _showBoostSheet.value = false
    }

    fun runPingTest() {
        if (_isTestingPing.value) return
        viewModelScope.launch {
            _isTestingPing.value = true
            val results = telemetryProvider.measurePingEndpoints()
            _pingResults.value = results
            _isTestingPing.value = false
        }
    }

    fun selectFreeFireVariant(variant: FreeFireVariant) {
        viewModelScope.launch {
            preferencesRepo.setSelectedVariant(variant)
        }
    }

    fun launchSelectedGame(variant: FreeFireVariant) {
        val context = getApplication<Application>()
        val launched = SystemShortcutsHelper.launchGame(context, variant)
        if (launched) {
            if (preferences.value.autoStartTimerOnLaunch) {
                startOrResumeSession(variant.displayName)
            }
        } else {
            _statusMessage.value = "${variant.displayName} is not installed — opening Play Store."
        }
    }

    fun startOrResumeSession(gameName: String = preferences.value.selectedVariant.displayName) {
        val current = _sessionTracker.value
        val snap = _snapshot.value
        if (current.state == SessionState.RUNNING) return

        val updated = if (current.state == SessionState.IDLE) {
            SessionTrackerUiState(
                state = SessionState.RUNNING,
                elapsedSeconds = 0L,
                startedAtMillis = System.currentTimeMillis(),
                startTempC = snap.battery.temperatureCelsius,
                startBatteryPct = snap.battery.percentage,
                gameName = gameName,
                ramSamples = listOf(snap.ram.usagePercent)
            )
        } else {
            current.copy(state = SessionState.RUNNING)
        }
        _sessionTracker.value = updated
        startTimerTicker()
    }

    fun pauseSession() {
        if (_sessionTracker.value.state != SessionState.RUNNING) return
        timerJob?.cancel()
        _sessionTracker.update { it.copy(state = SessionState.PAUSED) }
        updateSessionNotification()
    }

    fun saveAndStopSession() {
        timerJob?.cancel()
        val cur = _sessionTracker.value
        val snap = _snapshot.value
        if (cur.elapsedSeconds >= 5L) {
            val avgRam = if (cur.ramSamples.isNotEmpty()) {
                cur.ramSamples.average().toFloat()
            } else {
                snap.ram.usagePercent
            }
            viewModelScope.launch {
                gamingRepo.saveSession(
                    GamingSessionEntity(
                        gameName = cur.gameName,
                        startedAtMillis = cur.startedAtMillis,
                        endedAtMillis = System.currentTimeMillis(),
                        durationSeconds = cur.elapsedSeconds,
                        startTempC = cur.startTempC,
                        endTempC = snap.battery.temperatureCelsius,
                        startBatteryPct = cur.startBatteryPct,
                        endBatteryPct = snap.battery.percentage,
                        avgRamPercent = avgRam
                    )
                )
            }
            _statusMessage.value = "Gaming session saved."
        }
        _sessionTracker.value = SessionTrackerUiState()
        SystemShortcutsHelper.cancelSessionNotification(getApplication())
    }

    fun resetSession() {
        timerJob?.cancel()
        _sessionTracker.value = SessionTrackerUiState()
        SystemShortcutsHelper.cancelSessionNotification(getApplication())
    }

    fun deleteSession(id: Int) {
        viewModelScope.launch {
            gamingRepo.deleteSession(id)
        }
    }

    fun clearAllSessions() {
        viewModelScope.launch {
            gamingRepo.clearSessions()
        }
    }

    private fun startTimerTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive && _sessionTracker.value.state == SessionState.RUNNING) {
                delay(1000L)
                _sessionTracker.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1L) }
                if (_sessionTracker.value.elapsedSeconds % 5L == 0L) {
                    updateSessionNotification()
                }
            }
        }
        updateSessionNotification()
    }

    private fun updateSessionNotification() {
        if (!preferences.value.notificationsEnabled) return
        val cur = _sessionTracker.value
        if (cur.state == SessionState.IDLE) return
        val formatted = formatDuration(cur.elapsedSeconds)
        val snap = _snapshot.value
        val stateLabel = if (cur.state == SessionState.RUNNING) "Active" else "Paused"
        SystemShortcutsHelper.showSessionNotification(
            context = getApplication(),
            title = "FF Turbo Booster · ${cur.gameName} ($stateLabel)",
            content = "Time $formatted  ·  ${"%.1f".format(snap.battery.temperatureCelsius)}°C  ·  RAM ${snap.ram.usagePercent.toInt()}%"
        )
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { preferencesRepo.setLanguage(language) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepo.setThemeMode(mode) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepo.setNotificationsEnabled(enabled)
            if (!enabled) {
                SystemShortcutsHelper.cancelSessionNotification(getApplication())
            } else {
                updateSessionNotification()
            }
        }
    }

    fun setAutoStartTimer(enabled: Boolean) {
        viewModelScope.launch { preferencesRepo.setAutoStartTimer(enabled) }
    }

    fun updateDashboardConfig(config: DashboardConfig) {
        viewModelScope.launch { preferencesRepo.updateDashboardConfig(config) }
    }

    fun refreshSnapshotNow() {
        _snapshot.value = telemetryProvider.captureSnapshot()
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    private data class PartA(
        val showSplash: Boolean,
        val currentTab: AppTab,
        val snapshot: TelemetrySnapshot,
        val preferences: AppPreferences,
        val isBoosting: Boolean
    )

    private data class PartB(
        val report: BoostReport?,
        val showSheet: Boolean,
        val pingResults: List<PingResult>,
        val isTestingPing: Boolean,
        val tracker: SessionTrackerUiState
    )

    private data class PartC(
        val samples: List<PerformanceSampleEntity>,
        val sessions: List<GamingSessionEntity>,
        val message: String?
    )

    companion object {
        fun formatDuration(totalSeconds: Long): String {
            val h = totalSeconds / 3600
            val m = (totalSeconds % 3600) / 60
            val s = totalSeconds % 60
            return if (h > 0) {
                "%02d:%02d:%02d".format(h, m, s)
            } else {
                "%02d:%02d".format(m, s)
            }
        }
    }
}
