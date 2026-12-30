package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.data.model.FreeFireVariant
import com.example.ui.components.GlowCard
import com.example.ui.components.LinearGlowBar
import com.example.ui.components.NeonBadge
import com.example.ui.components.SectionHeader
import com.example.ui.strings.appStrings
import com.example.ui.theme.LocalTurboColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.TurboUiState
import com.example.ui.viewmodel.TurboViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class GamingTip(
    val titleEn: String,
    val titleNe: String,
    val bodyEn: String,
    val bodyNe: String
)

private val SafeGamingTips = listOf(
    GamingTip(
        titleEn = "Graphics Preset for Tecno Spark 8 (KG6K)",
        titleNe = "टेक्नो स्पार्क ८ (KG6K) का लागि ग्राफिक्स",
        bodyEn = "Use Smooth graphics with High FPS inside Free Fire settings to stabilize frame pacing and lower heat on Helio P22 / 64GB class phones.",
        bodyNe = "फ्रेम स्थिर राख्न र तापक्रम कम गर्न गेमभित्र Smooth ग्राफिक्स र High FPS छान्नुहोस्।"
    ),
    GamingTip(
        titleEn = "Keep Battery Below 39°C",
        titleNe = "ब्याट्री ३९°C भन्दा कम राख्नुहोस्",
        bodyEn = "Avoid playing while charging and remove thick cases during long ranked matches to reduce thermal throttling.",
        bodyNe = "चार्ज गर्दै नखेल्नुहोस् र लामो खेलमा मोटो कभर निकालेर खेल्नुहोस्।"
    ),
    GamingTip(
        titleEn = "Free 5+ GB Storage Space",
        titleNe = "कम्तीमा ५ GB स्टोरेज खाली राख्नुहोस्",
        bodyEn = "Deleting unused videos and old expansion packs you don't play helps Android flash storage load match assets smoothly.",
        bodyNe = "नचाहिने भिडियो र पुराना म्याप प्याक हटाउनाले गेम स्मूथ खुल्छ।"
    ),
    GamingTip(
        titleEn = "Stable Wi-Fi / 4G Practice",
        titleNe = "स्थिर इन्टरनेट सुझाव",
        bodyEn = "Disable background cloud sync and heavy downloads before matching. Toggle Airplane mode briefly only if mobile signal gets stuck.",
        bodyNe = "खेल्नुअघि डाउनलोड र अटो-सिंक बन्द गर्नुहोस्।"
    ),
    GamingTip(
        titleEn = "Fair-Play Notice",
        titleNe = "निष्पक्ष खेल सूचना",
        bodyEn = "Never install modded APKs, config-file tweaks, or GFX/sensitivity injector tools. Those risk permanent Free Fire account bans.",
        bodyNe = "मोड APK वा फाइल परिवर्तन गर्ने टुल कहिल्यै प्रयोग नगर्नुहोस् — खाता बन्द हुन सक्छ।"
    )
)

@Composable
fun FreeFireScreen(
    uiState: TurboUiState,
    onSelectVariant: (FreeFireVariant) -> Unit,
    onLaunchGame: (FreeFireVariant) -> Unit,
    onRunPingTest: () -> Unit,
    onDeleteSession: (Int) -> Unit,
    onClearSessions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = appStrings()
    val context = LocalContext.current
    val turbo = LocalTurboColors.current
    val snap = uiState.snapshot
    val selected = uiState.preferences.selectedVariant
    val isSelectedInstalled = when (selected) {
        FreeFireVariant.STANDARD -> snap.status.freeFireInstalled
        FreeFireVariant.MAX -> snap.status.freeFireMaxInstalled
    }
    val previewBanner = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_ff_banner)
    } else null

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
                        text = s.ffHubTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = s.ffHubSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Hero Launcher Banner
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, turbo.accentBorder),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        ) {
                            AsyncImage(
                                model = R.drawable.img_ff_banner,
                                contentDescription = s.ffHubTitle,
                                placeholder = previewBanner,
                                error = previewBanner,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color(0x33000000),
                                                Color(0xCC07080B)
                                            )
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                NeonBadge(
                                    text = if (isSelectedInstalled) s.ffInstalledBadge else s.ffNotInstalledBadge,
                                    color = if (isSelectedInstalled) turbo.optimal else turbo.warning
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = selected.displayName.uppercase(),
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = "RAM ${snap.ram.availableMb} MB ${s.freeLabel} · ${"%.1f".format(snap.battery.temperatureCelsius)}°C",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFDDE2EC)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Variant Selector Chips
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                FreeFireVariant.entries.forEach { variant ->
                                    val chosen = variant == selected
                                    val installed = if (variant == FreeFireVariant.STANDARD) {
                                        snap.status.freeFireInstalled
                                    } else {
                                        snap.status.freeFireMaxInstalled
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onSelectVariant(variant) }
                                            .testTag("variant_${variant.name.lowercase()}"),
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (chosen) {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (chosen) MaterialTheme.colorScheme.primary else turbo.cardBorder
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.SportsEsports,
                                                contentDescription = null,
                                                tint = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = variant.displayName,
                                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
                                                color = if (chosen) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (installed) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .size(6.dp)
                                                        .clip(RoundedCornerShape(50))
                                                        .background(turbo.optimal)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = { onLaunchGame(selected) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("launch_free_fire_btn")
                            ) {
                                Icon(
                                    imageVector = if (isSelectedInstalled) Icons.Filled.PlayArrow else Icons.Filled.Download,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isSelectedInstalled) s.launchAndTrack else s.installFromPlayStore,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp)
                                )
                            }
                        }
                    }
                }
            }

            // Network & Honest TCP Ping Monitor
            item {
                SectionHeader(
                    title = s.pingMonitorTitle,
                    trailing = {
                        OutlinedButton(
                            onClick = { SystemShortcutsHelper.openNetworkSettings(context) },
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Filled.Router, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(snap.network.networkLabel, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
                GlowCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${snap.network.networkLabel} · ${if (snap.network.isConnected) "Online" else s.offlineLabel}",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (snap.network.isConnected) turbo.optimal else MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = if (snap.network.downstreamKbps > 0) {
                                    "Link ↓ ${snap.network.downstreamKbps / 1000} Mbps  ·  ↑ ${snap.network.upstreamKbps / 1000} Mbps"
                                } else {
                                    s.pingMonitorNote
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = onRunPingTest,
                            enabled = !uiState.isTestingPing && snap.network.isConnected,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("run_ping_test_btn")
                        ) {
                            if (uiState.isTestingPing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                            } else {
                                Icon(Icons.Filled.NetworkCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(s.runPingTest, style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp))
                            }
                        }
                    }

                    if (uiState.pingResults.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            uiState.pingResults.forEach { res ->
                                val ms = res.latencyMs
                                val pingColor = when {
                                    ms == null -> MaterialTheme.colorScheme.error
                                    ms < 75 -> turbo.optimal
                                    ms < 140 -> turbo.warning
                                    else -> MaterialTheme.colorScheme.primary
                                }
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${res.hostLabel} (${res.host})",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (ms != null) "$ms ms" else "Timeout",
                                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                                            color = pingColor
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    LinearGlowBar(
                                        progress = if (ms != null) (ms / 250f).coerceIn(0.08f, 1f) else 1f,
                                        color = pingColor,
                                        height = 5.dp
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = s.pingMonitorNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Gaming Session History (Room)
            item {
                SectionHeader(
                    title = s.sessionHistoryTitle,
                    trailing = {
                        if (uiState.sessions.isNotEmpty()) {
                            TextButton(
                                onClick = onClearSessions,
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(s.clearAll, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                )
            }

            if (uiState.sessions.isEmpty()) {
                item {
                    GlowCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Speed,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = s.noSessionsYet,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = s.noSessionsHint,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                items(uiState.sessions, key = { it.id }) { session ->
                    val dateLabel = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
                        .format(Date(session.endedAtMillis))
                    val drain = (session.startBatteryPct - session.endBatteryPct).coerceAtLeast(0)
                    GlowCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = session.gameName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "$dateLabel · ${TurboViewModel.formatDuration(session.durationSeconds)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteSession(session.id) }) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Delete session",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MiniSessionStat(Icons.Filled.BatteryStd, "-$drain%")
                            MiniSessionStat(
                                Icons.Filled.Thermostat,
                                "${"%.1f".format(session.startTempC)}→${"%.1f".format(session.endTempC)}°C"
                            )
                            MiniSessionStat(Icons.Filled.Speed, "RAM ${session.avgRamPercent.toInt()}%")
                        }
                    }
                }
            }

            // Safe Gaming Tips & Tecno Spark 8 Optimization Guide
            item {
                SectionHeader(
                    title = s.gamingTipsTitle,
                    trailing = {
                        NeonBadge(text = "KG6K", color = turbo.warning)
                    }
                )
            }

            items(SafeGamingTips) { tip ->
                GlowCard {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Filled.TipsAndUpdates,
                            contentDescription = null,
                            tint = turbo.warning,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (uiState.preferences.language == AppLanguage.NEPALI) tip.titleNe else tip.titleEn,
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (uiState.preferences.language == AppLanguage.NEPALI) tip.bodyNe else tip.bodyEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniSessionStat(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
