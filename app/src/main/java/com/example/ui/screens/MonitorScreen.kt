package com.example.ui.screens

import android.os.PowerManager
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.GlowCard
import com.example.ui.components.LinearGlowBar
import com.example.ui.components.NeonBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.TelemetryLineChart
import com.example.ui.strings.appStrings
import com.example.ui.theme.LocalTurboColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.TurboUiState

@Composable
fun MonitorScreen(
    uiState: TurboUiState,
    modifier: Modifier = Modifier
) {
    val s = appStrings()
    val turbo = LocalTurboColors.current
    val snap = uiState.snapshot

    val ramSeries = uiState.liveHistory.map { it.ramPercent }
    val tempSeries = uiState.liveHistory.map { it.batteryTempC }.filter { it > 0f }

    val thermalText = when (snap.status.thermalStatusCode) {
        PowerManager.THERMAL_STATUS_NONE -> s.thermalNominal
        PowerManager.THERMAL_STATUS_LIGHT -> s.thermalLight
        PowerManager.THERMAL_STATUS_MODERATE -> s.thermalModerate
        else -> s.thermalSevere
    }
    val thermalColor = when (snap.status.thermalStatusCode) {
        PowerManager.THERMAL_STATUS_NONE -> turbo.optimal
        PowerManager.THERMAL_STATUS_LIGHT -> turbo.warning
        else -> MaterialTheme.colorScheme.primary
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = s.monitorTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = s.monitorSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Live RAM History Chart
            item {
                GlowCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s.ramHistoryTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        NeonBadge(
                            text = "${snap.ram.usedMb}/${snap.ram.totalMb} MB",
                            color = turbo.cyan
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    TelemetryLineChart(
                        values = ramSeries,
                        lineColor = turbo.cyan,
                        minValue = 0f,
                        maxValue = 100f,
                        unitSuffix = "%",
                        emptyText = s.awaitingSamples
                    )
                }
            }

            // Live Battery Temperature Chart
            item {
                GlowCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s.tempHistoryTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        NeonBadge(
                            text = "${"%.1f".format(snap.battery.temperatureCelsius)}°C",
                            color = thermalColor
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    TelemetryLineChart(
                        values = tempSeries,
                        lineColor = MaterialTheme.colorScheme.primary,
                        minValue = 20f,
                        maxValue = 50f,
                        unitSuffix = "°C",
                        emptyText = s.awaitingSamples
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    InfoRow(label = s.thermalStatusLabel, value = thermalText, valueColor = thermalColor)
                }
            }

            // Storage Breakdown Card
            item {
                GlowCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s.storageTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${"%.1f".format(snap.storage.usedGb)} / ${"%.1f".format(snap.storage.totalGb)} GB",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = turbo.warning
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearGlowBar(
                        progress = snap.storage.usagePercent / 100f,
                        color = if (snap.storage.availableGb < 5f) MaterialTheme.colorScheme.primary else turbo.warning,
                        height = 10.dp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${snap.storage.usagePercent.toInt()}% ${s.usedLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${"%.1f".format(snap.storage.availableGb)} GB ${s.freeLabel}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = turbo.optimal
                        )
                    }
                }
            }

            // Battery Health Card
            item {
                SectionHeader(title = s.batteryHealthTitle)
                Spacer(modifier = Modifier.height(10.dp))
                GlowCard {
                    InfoRow(label = s.batteryTitle, value = "${snap.battery.percentage}% (${snap.battery.chargeSource})")
                    InfoDivider()
                    InfoRow(label = s.healthLabel, value = snap.battery.healthStatus, valueColor = turbo.optimal)
                    InfoDivider()
                    InfoRow(label = s.voltageLabel, value = "${snap.battery.voltageMv} mV")
                    InfoDivider()
                    InfoRow(label = s.techLabel, value = snap.battery.technology)
                    InfoDivider()
                    InfoRow(
                        label = s.powerSaveLabel,
                        value = if (snap.battery.isPowerSaveMode) s.onLabel else s.offLabel,
                        valueColor = if (snap.battery.isPowerSaveMode) turbo.warning else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // CPU Details Card
            item {
                SectionHeader(title = s.cpuDetailsTitle)
                Spacer(modifier = Modifier.height(10.dp))
                GlowCard {
                    InfoRow(label = s.boardLabel, value = snap.cpu.hardwareName)
                    InfoDivider()
                    InfoRow(label = s.architectureLabel, value = "${snap.cpu.abi} · ${snap.cpu.coreCount} ${s.coresLabel}")
                    InfoDivider()
                    InfoRow(
                        label = s.maxFreqLabel,
                        value = snap.cpu.ratedMaxMhz?.let { "$it MHz" } ?: s.osRestrictedLabel
                    )
                    InfoDivider()
                    InfoRow(
                        label = s.currentFreqLabel,
                        value = snap.cpu.currentMaxMhz?.let { "$it MHz" } ?: s.osRestrictedLabel
                    )
                    InfoDivider()
                    InfoRow(
                        label = "CPU Load",
                        value = snap.cpu.usagePercent?.let { "${it.toInt()}%" } ?: s.osRestrictedLabel
                    )
                }
            }

            // Full Device Specifications Panel
            item {
                SectionHeader(title = s.deviceInfoTitle)
                Spacer(modifier = Modifier.height(10.dp))
                GlowCard {
                    InfoRow(label = s.modelLabel, value = "${snap.identity.manufacturer} ${snap.identity.model}")
                    InfoDivider()
                    InfoRow(label = "Device Code", value = snap.identity.deviceCode)
                    InfoDivider()
                    InfoRow(label = s.androidLabel, value = "Android ${snap.identity.androidVersion}")
                    InfoDivider()
                    InfoRow(label = s.apiLabel, value = "API ${snap.identity.apiLevel}")
                    InfoDivider()
                    InfoRow(label = s.securityPatchLabel, value = snap.identity.securityPatch)
                    InfoDivider()
                    InfoRow(label = s.refreshRateLabel, value = "${"%.0f".format(snap.identity.screenRefreshRateHz)} Hz")
                    InfoDivider()
                    InfoRow(label = s.buildLabel, value = snap.identity.buildFingerprint)
                }
            }
        }
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.45f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Medium
            ),
            color = valueColor,
            modifier = Modifier.weight(0.55f),
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
    }
}

@Composable
private fun InfoDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant,
        thickness = 0.8.dp
    )
}
