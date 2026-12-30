package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.launcher.SystemShortcutsHelper
import com.example.data.model.AppLanguage
import com.example.data.model.DashboardConfig
import com.example.data.model.ThemeMode
import com.example.ui.components.GlowCard
import com.example.ui.components.NeonBadge
import com.example.ui.components.SectionHeader
import com.example.ui.strings.appStrings
import com.example.ui.theme.LocalTurboColors
import com.example.ui.viewmodel.TurboUiState

@Composable
fun SettingsScreen(
    uiState: TurboUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onUpdateDashboardConfig: (DashboardConfig) -> Unit,
    onSetNotificationsEnabled: (Boolean) -> Unit,
    onSetAutoStartTimer: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = appStrings()
    val context = LocalContext.current
    val turbo = LocalTurboColors.current
    val prefs = uiState.preferences
    val cfg = prefs.dashboardConfig

    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showReleaseGuideDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onSetNotificationsEnabled(granted)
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
                Text(
                    text = s.settingsTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Language & Theme
            item {
                SectionHeader(title = s.appearanceSection)
                Spacer(modifier = Modifier.height(10.dp))
                GlowCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = s.languageLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            val selected = prefs.language == lang
                            SelectableChip(
                                label = lang.nativeLabel,
                                selected = selected,
                                testTag = "lang_${lang.code}",
                                modifier = Modifier.weight(1f),
                                onClick = { onSelectLanguage(lang) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = s.themeLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SelectableChip(
                            label = s.themeDark,
                            icon = Icons.Filled.DarkMode,
                            selected = prefs.themeMode == ThemeMode.DARK,
                            testTag = "theme_dark",
                            modifier = Modifier.weight(1f),
                            onClick = { onSelectTheme(ThemeMode.DARK) }
                        )
                        SelectableChip(
                            label = s.themeLight,
                            icon = Icons.Filled.LightMode,
                            selected = prefs.themeMode == ThemeMode.LIGHT,
                            testTag = "theme_light",
                            modifier = Modifier.weight(1f),
                            onClick = { onSelectTheme(ThemeMode.LIGHT) }
                        )
                        SelectableChip(
                            label = s.themeSystem,
                            icon = Icons.Filled.SettingsBrightness,
                            selected = prefs.themeMode == ThemeMode.SYSTEM,
                            testTag = "theme_system",
                            modifier = Modifier.weight(1f),
                            onClick = { onSelectTheme(ThemeMode.SYSTEM) }
                        )
                    }
                }
            }

            // Customizable Dashboard Cards
            item {
                SectionHeader(title = s.dashboardCustomization)
                Spacer(modifier = Modifier.height(10.dp))
                GlowCard {
                    ToggleRow(
                        title = s.showBatteryCard,
                        checked = cfg.showBattery,
                        testTag = "toggle_battery",
                        onCheckedChange = { onUpdateDashboardConfig(cfg.copy(showBattery = it)) }
                    )
                    ToggleDivider()
                    ToggleRow(
                        title = s.showRamCard,
                        checked = cfg.showRam,
                        testTag = "toggle_ram",
                        onCheckedChange = { onUpdateDashboardConfig(cfg.copy(showRam = it)) }
                    )
                    ToggleDivider()
                    ToggleRow(
                        title = s.showStorageCard,
                        checked = cfg.showStorage,
                        testTag = "toggle_storage",
                        onCheckedChange = { onUpdateDashboardConfig(cfg.copy(showStorage = it)) }
                    )
                    ToggleDivider()
                    ToggleRow(
                        title = s.showCpuCard,
                        checked = cfg.showCpu,
                        testTag = "toggle_cpu",
                        onCheckedChange = { onUpdateDashboardConfig(cfg.copy(showCpu = it)) }
                    )
                    ToggleDivider()
                    ToggleRow(
                        title = s.showNetworkCard,
                        checked = cfg.showNetwork,
                        testTag = "toggle_network",
                        onCheckedChange = { onUpdateDashboardConfig(cfg.copy(showNetwork = it)) }
                    )
                    ToggleDivider()
                    ToggleRow(
                        title = s.showTimerCard,
                        checked = cfg.showSessionTimer,
                        testTag = "toggle_timer",
                        onCheckedChange = { onUpdateDashboardConfig(cfg.copy(showSessionTimer = it)) }
                    )
                }
            }

            // Gaming Notification & Timer Controls
            item {
                SectionHeader(title = s.gamingControlsSection)
                Spacer(modifier = Modifier.height(10.dp))
                GlowCard {
                    ToggleRow(
                        title = s.sessionNotificationsLabel,
                        subtitle = s.sessionNotificationsDesc,
                        checked = prefs.notificationsEnabled,
                        testTag = "toggle_notifications",
                        onCheckedChange = { wantEnable ->
                            if (wantEnable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    onSetNotificationsEnabled(true)
                                } else {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            } else {
                                onSetNotificationsEnabled(wantEnable)
                            }
                        }
                    )
                    ToggleDivider()
                    ToggleRow(
                        title = s.autoStartTimerLabel,
                        subtitle = s.autoStartTimerDesc,
                        checked = prefs.autoStartTimerOnLaunch,
                        testTag = "toggle_auto_timer",
                        onCheckedChange = onSetAutoStartTimer
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { SystemShortcutsHelper.openAppNotificationSettings(context) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_notif_settings_btn")
                    ) {
                        Icon(Icons.Filled.Notifications, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(s.notificationSettingsBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            // About Developer & Compliance
            item {
                SectionHeader(title = s.aboutSection)
                Spacer(modifier = Modifier.height(10.dp))
                GlowCard(highlightBorder = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.ic_turbo_logo),
                            contentDescription = s.appTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.aboutDeveloperTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = s.developerRole,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        NeonBadge(text = "DEV", color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = s.targetDeviceLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = turbo.warning
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = s.appVersionLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ActionRow(
                        icon = Icons.Filled.Policy,
                        title = s.privacyPolicyTitle,
                        testTag = "privacy_policy_row",
                        onClick = { showPrivacyDialog = true }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ActionRow(
                        icon = Icons.Filled.RocketLaunch,
                        title = s.releaseGuideTitle,
                        testTag = "release_guide_row",
                        onClick = { showReleaseGuideDialog = true }
                    )
                }
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(s.privacyPolicyTitle) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = """
FF Turbo Booster (developed by Bishal Devkota) respects your privacy.

1. Data Collection & Storage
All hardware telemetry (battery, temperature, RAM, storage, CPU info), preferences, and gaming session logs are processed and stored strictly locally on your device. No personal information is collected, sold, or uploaded to any external server.

2. Permissions Used
• INTERNET / ACCESS_NETWORK_STATE: Used solely to read active Wi-Fi/Cellular status and run optional TCP latency checks to public DNS endpoints (1.1.1.1, 8.8.8.8, 1.0.0.1).
• ACCESS_NOTIFICATION_POLICY: Optional, used only when you enable Do Not Disturb focus mode.
• POST_NOTIFICATIONS: Optional on Android 13+, used only to show the active gaming session timer notification.
• Package Visibility (<queries>): Limited strictly to Free Fire (com.dts.freefireth) and Free Fire MAX (com.dts.freefiremax) to detect install status and launch the game.

3. Fair Play & Safety
FF Turbo Booster never modifies game files, never requires root, never bypasses anti-cheat systems, and never force-stops essential Android system services.

4. Contact
Developer: Bishal Devkota
                        """.trimIndent(),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text(s.close)
                }
            }
        )
    }

    if (showReleaseGuideDialog) {
        AlertDialog(
            onDismissRequest = { showReleaseGuideDialog = false },
            title = { Text(s.releaseGuideTitle) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = """
1. Upload Keystore & Signing
Generate a private upload keystore outside version control and configure release signing in Play Console (Play App Signing).

2. Build Signed Android App Bundle (AAB)
In Android Studio: Build > Generate Signed Bundle / APK > Android App Bundle, or run:
./gradlew :app:bundleRelease

3. Google Play Listing Checklist
• App title ≤ 30 characters: "FF Turbo Booster"
• Adaptive launcher icon & splash screen included
• Host the Privacy Policy URL publicly and link it in Play Console > App Content
• Complete Data Safety form (no user data collected or shared)
• Declare no root, no game modification, and no unauthorized trademarks
• Test on Tecno Spark 8 (KG6K, Android 11) and Android 13+ devices

Full guide saved in project root: PLAY_STORE_RELEASE_GUIDE.md
                        """.trimIndent(),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showReleaseGuideDialog = false }) {
                    Text(s.close)
                }
            }
        )
    }
}

@Composable
private fun SelectableChip(
    label: String,
    selected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    val turbo = LocalTurboColors.current
    val primary = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(12.dp)
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = shape,
        color = if (selected) primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, if (selected) primary else turbo.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
                color = if (selected) primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    checked: Boolean,
    testTag: String,
    subtitle: String? = null,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun ToggleDivider() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.8.dp)
}

@Composable
private fun ActionRow(
    icon: ImageVector,
    title: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
