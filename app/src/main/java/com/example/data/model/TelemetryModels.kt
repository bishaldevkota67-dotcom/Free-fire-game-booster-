package com.example.data.model

enum class AppLanguage(val code: String, val nativeLabel: String) {
    ENGLISH("en", "English"),
    NEPALI("ne", "नेपाली")
}

enum class ThemeMode(val key: String) {
    DARK("dark"),
    LIGHT("light"),
    SYSTEM("system")
}

enum class FreeFireVariant(val packageName: String, val displayName: String) {
    STANDARD("com.dts.freefireth", "Free Fire"),
    MAX("com.dts.freefiremax", "Free Fire MAX")
}

data class DashboardConfig(
    val showBattery: Boolean = true,
    val showRam: Boolean = true,
    val showStorage: Boolean = true,
    val showCpu: Boolean = true,
    val showNetwork: Boolean = true,
    val showSessionTimer: Boolean = true
)

data class AppPreferences(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val selectedVariant: FreeFireVariant = FreeFireVariant.STANDARD,
    val notificationsEnabled: Boolean = false,
    val autoStartTimerOnLaunch: Boolean = true,
    val dashboardConfig: DashboardConfig = DashboardConfig()
)

data class BatteryInfo(
    val percentage: Int = 0,
    val temperatureCelsius: Float = 0f,
    val voltageMv: Int = 0,
    val isCharging: Boolean = false,
    val chargeSource: String = "Battery",
    val healthStatus: String = "Unknown",
    val technology: String = "Li-ion",
    val isPowerSaveMode: Boolean = false
)

data class RamInfo(
    val totalMb: Long = 0L,
    val availableMb: Long = 0L,
    val usedMb: Long = 0L,
    val usagePercent: Float = 0f,
    val thresholdMb: Long = 0L,
    val isLowMemory: Boolean = false
)

data class StorageInfo(
    val totalGb: Float = 0f,
    val availableGb: Float = 0f,
    val usedGb: Float = 0f,
    val usagePercent: Float = 0f
)

data class CpuInfo(
    val hardwareName: String = "Unknown",
    val coreCount: Int = 0,
    val abi: String = "Unknown",
    val currentMaxMhz: Int? = null,
    val ratedMaxMhz: Int? = null,
    val usagePercent: Float? = null,
    val isUsageRestrictedByOs: Boolean = true,
    val coreFreqsMhz: List<Int> = emptyList()
)

enum class ConnectionType {
    WIFI, CELLULAR, ETHERNET, NONE
}

data class NetworkInfo(
    val isConnected: Boolean = false,
    val connectionType: ConnectionType = ConnectionType.NONE,
    val downstreamKbps: Int = 0,
    val upstreamKbps: Int = 0,
    val isUnmetered: Boolean = false,
    val networkLabel: String = "Offline"
)

data class PingResult(
    val hostLabel: String,
    val host: String,
    val latencyMs: Int?,
    val isReachable: Boolean,
    val measuredAtMillis: Long = System.currentTimeMillis()
)

data class DeviceIdentity(
    val manufacturer: String = "",
    val model: String = "",
    val deviceCode: String = "",
    val board: String = "",
    val hardware: String = "",
    val androidVersion: String = "",
    val apiLevel: Int = 0,
    val buildFingerprint: String = "",
    val securityPatch: String = "",
    val screenRefreshRateHz: Float = 60f,
    val isTargetTecnoSpark8: Boolean = false
)

data class SystemStatus(
    val thermalStatusCode: Int = 0,
    val isDndAccessGranted: Boolean = false,
    val isDndActive: Boolean = false,
    val freeFireInstalled: Boolean = false,
    val freeFireMaxInstalled: Boolean = false
)

data class TelemetrySnapshot(
    val timestampMillis: Long = System.currentTimeMillis(),
    val battery: BatteryInfo = BatteryInfo(),
    val ram: RamInfo = RamInfo(),
    val storage: StorageInfo = StorageInfo(),
    val cpu: CpuInfo = CpuInfo(),
    val network: NetworkInfo = NetworkInfo(),
    val identity: DeviceIdentity = DeviceIdentity(),
    val status: SystemStatus = SystemStatus()
) {
    val readinessScore: Int
        get() {
            var score = 100
            if (ram.usagePercent > 85f) score -= 24
            else if (ram.usagePercent > 72f) score -= 14
            else if (ram.usagePercent > 58f) score -= 6

            if (battery.temperatureCelsius >= 43f) score -= 26
            else if (battery.temperatureCelsius >= 39f) score -= 14
            else if (battery.temperatureCelsius >= 36f) score -= 6

            if (battery.percentage < 15) score -= 20
            else if (battery.percentage < 30) score -= 10

            if (storage.usagePercent > 92f) score -= 16
            else if (storage.usagePercent > 82f) score -= 8

            if (!network.isConnected) score -= 12
            if (battery.isPowerSaveMode) score -= 8
            return score.coerceIn(10, 100)
        }
}

data class OptimizationCheck(
    val key: String,
    val titleEn: String,
    val titleNe: String,
    val detailEn: String,
    val detailNe: String,
    val status: CheckStatus
)

enum class CheckStatus {
    OPTIMAL, IMPROVED, ACTION_NEEDED, INFO
}

data class BoostReport(
    val ramBeforeMb: Long,
    val ramAfterMb: Long,
    val ramReclaimedMb: Long,
    val trimmedPackagesCount: Int,
    val readinessBefore: Int,
    val readinessAfter: Int,
    val checks: List<OptimizationCheck>,
    val completedAtMillis: Long = System.currentTimeMillis()
)

data class HistoryPoint(
    val timestampMillis: Long,
    val ramPercent: Float,
    val batteryTempC: Float,
    val batteryPercent: Int,
    val pingMs: Int?
)
