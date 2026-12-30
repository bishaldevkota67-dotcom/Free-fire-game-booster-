package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NetworkWifi
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.launcher.SystemShortcutsHelper
import com.example.data.model.AppLanguage
import com.example.data.model.BoostReport
import com.example.data.model.CheckStatus
import com.example.ui.components.GlowCard
import com.example.ui.components.LiveMetricTile
import com.example.ui.components.NeonBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.TurboGaugeButton
import com.example.ui.strings.appStrings
import com.example.ui.theme.LocalTurboColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.SessionState
import com.example.ui.viewmodel.TurboUiState
import com.example.ui.viewmodel.TurboViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    uiState: TurboUiState,
    onBoostClick: () -> Unit,
    onViewLastReport: () -> Unit,
    onDismissBoostSheet: () -> Unit,
    onStartTimer: () -> Unit,
    onPauseTimer: () -> Unit,
    onSaveTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onNavigateToMonitor: () -> Unit,
    onNavigateToFreeFire: () -> Unit,
    onRefreshSnapshot: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = appStrings()
    val context = LocalContext.current
    val turbo = LocalTurboColors.current
    val snap = uiState.snapshot
    val cfg = uiState.preferences.dashboardConfig
    val previewHero = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_gaming)
    } else null

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Brand & Device Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.appTitle,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${snap.identity.manufacturer} ${snap.identity.model} · Android ${snap.identity.androidVersion}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    NeonBadge(
                        text = if (snap.identity.isTargetTecnoSpark8) "KG6K" else "API ${snap.identity.apiLevel}",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Hero Readiness & One-Tap Boost Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, turbo.accentBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        AsyncImage(
                            model = R.drawable.img_hero_gaming,
                            contentDescription = null,
                            placeholder = previewHero,
                            error = previewHero,
                            contentScale = ContentScale.Crop,
                            alpha = if (turbo.isDark) 0.48f else 0.16f,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        if (turbo.isDark) {
                                            listOf(
                                                Color(0x9908090C),
                                                Color(0xCC0D0F16),
                                                Color(0xEE0D0F16)
                                            )
                                        } else {
                                            listOf(
                                                Color(0xDDFFFFFF),
                                                Color(0xEFFFFFFF),
                                                Color(0xF5FFFFFF)
                                            )
                                        }
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NeonBadge(
                                    text = s.dashboardHeroTag,
                                    color = if (snap.readinessScore >= 75) turbo.optimal else turbo.warning
                                )
                                Text(
                                    text = "${"%.0f".format(snap.identity.screenRefreshRateHz)} Hz",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            TurboGaugeButton(
                                score = snap.readinessScore,
                                isBoosting = uiState.isBoosting,
                                label = if (uiState.isBoosting) s.boostingNow else s.boostNow,
                                subLabel = s.readinessLabel,
                                onClick = onBoostClick
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Compact summary strip
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                HeroStatChip(
                                    label = "RAM",
                                    value = "${snap.ram.availableMb} MB"
                                )
                                HeroStatChip(
                                    label = "TEMP",
                                    value = "${"%.1f".format(snap.battery.temperatureCelsius)}°C"
                                )
                                HeroStatChip(
                                    label = "BAT",
                                    value = "${snap.battery.percentage}%"
                                )
                            }

                            AnimatedVisibility(visible = uiState.lastBoostReport != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onViewLastReport,
                                        border = BorderStroke(1.dp, turbo.accentBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("view_boost_report_btn")
                                    ) {
                                        Text(
                                            text = s.viewBoostReport,
                                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Button(
                                        onClick = onNavigateToFreeFire,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("quick_open_ff_hub_btn")
                                    ) {
                                        Text(
                                            text = s.navFreeFire.uppercase(),
                                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Gaming Focus Mode Shortcuts
            item {
                SectionHeader(title = s.focusModeTitle)
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        FocusShortcutChip(
                            icon = Icons.Filled.DoNotDisturbOn,
                            label = s.shortcutDnd,
                            badge = when {
                                snap.status.isDndActive -> s.dndOn
                                snap.status.isDndAccessGranted -> s.dndOff
                                else -> s.dndNeedsAccess
                            },
                            active = snap.status.isDndActive,
                            testTag = "shortcut_dnd",
                            onClick = {
                                SystemShortcutsHelper.toggleDnd(context)
                                onRefreshSnapshot()
                            }
                        )
                    }
                    item {
                        FocusShortcutChip(
                            icon = Icons.Filled.Brightness6,
                            label = s.shortcutBrightness,
                            active = false,
                            testTag = "shortcut_brightness",
                            onClick = { SystemShortcutsHelper.openDisplaySettings(context) }
                        )
                    }
                    item {
                        FocusShortcutChip(
                            icon = Icons.Filled.VolumeUp,
                            label = s.shortcutSound,
                            active = false,
                            testTag = "shortcut_sound",
                            onClick = { SystemShortcutsHelper.openSoundSettings(context) }
                        )
                    }
                    item {
                        FocusShortcutChip(
                            icon = Icons.Filled.BatteryChargingFull,
                            label = s.shortcutBattery,
                            active = snap.battery.isPowerSaveMode,
                            testTag = "shortcut_battery",
                            onClick = { SystemShortcutsHelper.openBatterySettings(context) }
                        )
                    }
                    item {
                        FocusShortcutChip(
                            icon = Icons.Filled.Apps,
                            label = s.shortcutApps,
                            active = false,
                            testTag = "shortcut_apps",
                            onClick = { SystemShortcutsHelper.openRunningAppsOrAppList(context) }
                        )
                    }
                    item {
                        FocusShortcutChip(
                            icon = Icons.Filled.Code,
                            label = s.shortcutDev,
                            active = false,
                            testTag = "shortcut_dev",
                            onClick = { SystemShortcutsHelper.openDeveloperOrSystemSettings(context) }
                        )
                    }
                }
            }

            // Gaming Session Timer Card (Customizable)
            if (cfg.showSessionTimer) {
                item {
                    val tracker = uiState.sessionTracker
                    val badgeColor = when (tracker.state) {
                        SessionState.RUNNING -> turbo.optimal
                        SessionState.PAUSED -> turbo.warning
                        SessionState.IDLE -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    val stateText = when (tracker.state) {
                        SessionState.RUNNING -> s.sessionRunning
                        SessionState.PAUSED -> s.sessionPaused
                        SessionState.IDLE -> s.sessionIdle
                    }
                    GlowCard(highlightBorder = tracker.state == SessionState.RUNNING) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Timer,
                                    contentDescription = s.sessionTimerTitle,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = s.sessionTimerTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            NeonBadge(text = stateText, color = badgeColor)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = TurboViewModel.formatDuration(tracker.elapsedSeconds),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = MonoFontFamily,
                                fontSize = 38.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (tracker.state == SessionState.RUNNING) {
                                Button(
                                    onClick = onPauseTimer,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("timer_pause_btn")
                                ) {
                                    Icon(Icons.Filled.Pause, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(s.pause, maxLines = 1)
                                }
                            } else {
                                Button(
                                    onClick = onStartTimer,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("timer_start_btn")
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(s.start, maxLines = 1)
                                }
                            }

                            if (tracker.state != SessionState.IDLE) {
                                OutlinedButton(
                                    onClick = onSaveTimer,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("timer_save_btn")
                                ) {
                                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(s.saveAndStop, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = onResetTimer,
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("timer_reset_btn")
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = s.reset, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Live Telemetry Section
            item {
                SectionHeader(
                    title = s.liveTelemetryTitle,
                    trailing = {
                        TextButton(
                            onClick = onNavigateToMonitor,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(
                                text = s.navMonitor,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                )
            }

            // Customizable 2-column metric tiles
            item {
                val tiles = buildList<@Composable (Modifier) -> Unit> {
                    if (cfg.showRam) {
                        add { mod ->
                            LiveMetricTile(
                                icon = Icons.Filled.Memory,
                                label = s.ramTitle,
                                value = "${snap.ram.usagePercent.toInt()}%",
                                detail = "${snap.ram.availableMb} MB ${s.freeLabel}",
                                progress = snap.ram.usagePercent / 100f,
                                accentColor = if (snap.ram.usagePercent > 82f) MaterialTheme.colorScheme.primary else turbo.cyan,
                                modifier = mod,
                                onClick = onNavigateToMonitor
                            )
                        }
                    }
                    if (cfg.showBattery) {
                        add { mod ->
                            val tempColor = when {
                                snap.battery.temperatureCelsius >= 40f -> MaterialTheme.colorScheme.primary
                                snap.battery.temperatureCelsius >= 36f -> turbo.warning
                                else -> turbo.optimal
                            }
                            LiveMetricTile(
                                icon = if (snap.battery.isCharging) Icons.Filled.BatteryChargingFull else Icons.Filled.BatteryStd,
                                label = s.batteryTitle,
                                value = "${snap.battery.percentage}%",
                                detail = "${"%.1f".format(snap.battery.temperatureCelsius)}°C · ${if (snap.battery.isCharging) s.chargingText else s.dischargingText}",
                                progress = snap.battery.percentage / 100f,
                                accentColor = tempColor,
                                modifier = mod,
                                onClick = { SystemShortcutsHelper.openBatterySettings(context) }
                            )
                        }
                    }
                    if (cfg.showStorage) {
                        add { mod ->
                            LiveMetricTile(
                                icon = Icons.Filled.Storage,
                                label = s.storageTitle,
                                value = "${"%.1f".format(snap.storage.availableGb)} GB",
                                detail = "${snap.storage.usagePercent.toInt()}% ${s.usedLabel}",
                                progress = snap.storage.usagePercent / 100f,
                                accentColor = if (snap.storage.availableGb < 5f) MaterialTheme.colorScheme.primary else turbo.warning,
                                modifier = mod,
                                onClick = { SystemShortcutsHelper.openStorageSettings(context) }
                            )
                        }
                    }
                    if (cfg.showCpu) {
                        add { mod ->
                            val freqText = snap.cpu.currentMaxMhz?.let { "$it MHz" }
                                ?: "${snap.cpu.coreCount} ${s.coresLabel}"
                            val detailText = snap.cpu.usagePercent?.let { "${it.toInt()}% load" }
                                ?: "${snap.cpu.coreCount} ${s.coresLabel} · ${snap.cpu.abi}"
                            LiveMetricTile(
                                icon = Icons.Filled.Tune,
                                label = s.cpuTitle,
                                value = freqText,
                                detail = detailText,
                                progress = snap.cpu.usagePercent?.let { it / 100f },
                                accentColor = MaterialTheme.colorScheme.primary,
                                modifier = mod,
                                onClick = onNavigateToMonitor
                            )
                        }
                    }
                    if (cfg.showNetwork) {
                        add { mod ->
                            val speedDetail = if (snap.network.isConnected && snap.network.downstreamKbps > 0) {
                                "${snap.network.downstreamKbps / 1000} Mbps est."
                            } else if (snap.network.isConnected) {
                                "Connected"
                            } else {
                                s.offlineLabel
                            }
                            LiveMetricTile(
                                icon = if (snap.network.isConnected) Icons.Filled.NetworkWifi else Icons.Filled.WifiOff,
                                label = s.networkTitle,
                                value = snap.network.networkLabel,
                                detail = speedDetail,
                                accentColor = if (snap.network.isConnected) turbo.optimal else MaterialTheme.colorScheme.error,
                                modifier = mod,
                                onClick = onNavigateToFreeFire
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    tiles.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { renderTile ->
                                renderTile(Modifier.weight(1f))
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.showBoostSheet && uiState.lastBoostReport != null) {
        ModalBottomSheet(
            onDismissRequest = onDismissBoostSheet,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            BoostReportSheetContent(
                report = uiState.lastBoostReport,
                language = uiState.preferences.language,
                onOpenSettings = { SystemShortcutsHelper.openDeveloperOrSystemSettings(context) },
                onClose = onDismissBoostSheet
            )
        }
    }
}

@Composable
private fun HeroStatChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun FocusShortcutChip(
    icon: ImageVector,
    label: String,
    badge: String? = null,
    active: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val turbo = LocalTurboColors.current
    val primary = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(16.dp)
    Surface(
        modifier = Modifier
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = shape,
        color = if (active) primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (active) primary.copy(alpha = 0.6f) else turbo.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = 82.dp)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (active) primary else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (badge != null) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (active) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun BoostReportSheetContent(
    report: BoostReport,
    language: AppLanguage,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit
) {
    val s = appStrings()
    val turbo = LocalTurboColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = s.boostReportTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            NeonBadge(
                text = "${report.readinessAfter}%",
                color = if (report.readinessAfter >= 75) turbo.optimal else turbo.warning
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(s.ramReclaimedLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "${report.ramReclaimedMb} MB",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                        color = turbo.optimal
                    )
                }
            }
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(s.appsTrimmedLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "${report.trimmedPackagesCount} apps",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        report.checks.forEach { check ->
            val icon = when (check.status) {
                CheckStatus.OPTIMAL, CheckStatus.IMPROVED -> Icons.Filled.CheckCircle
                CheckStatus.ACTION_NEEDED -> Icons.Filled.Warning
                CheckStatus.INFO -> Icons.Filled.Info
            }
            val tint = when (check.status) {
                CheckStatus.OPTIMAL, CheckStatus.IMPROVED -> turbo.optimal
                CheckStatus.ACTION_NEEDED -> turbo.warning
                CheckStatus.INFO -> turbo.cyan
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, turbo.cardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (language == AppLanguage.NEPALI) check.titleNe else check.titleEn,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (language == AppLanguage.NEPALI) check.detailNe else check.detailEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Text(
            text = s.safeGuaranteeNote,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(s.systemSettingsShortcut, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Button(
                onClick = onClose,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("close_boost_report_btn")
            ) {
                Text(s.close)
            }
        }
    }
}
