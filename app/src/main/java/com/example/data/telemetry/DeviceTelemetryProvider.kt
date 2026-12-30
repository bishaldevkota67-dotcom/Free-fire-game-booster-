package com.example.data.telemetry

import android.app.ActivityManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.StatFs
import android.view.Display
import com.example.data.model.BatteryInfo
import com.example.data.model.BoostReport
import com.example.data.model.CheckStatus
import com.example.data.model.ConnectionType
import com.example.data.model.CpuInfo
import com.example.data.model.DeviceIdentity
import com.example.data.model.FreeFireVariant
import com.example.data.model.NetworkInfo
import com.example.data.model.OptimizationCheck
import com.example.data.model.PingResult
import com.example.data.model.RamInfo
import com.example.data.model.StorageInfo
import com.example.data.model.SystemStatus
import com.example.data.model.TelemetrySnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.RandomAccessFile
import java.net.InetSocketAddress
import java.net.Socket

class DeviceTelemetryProvider(private val context: Context) {

    private var prevCpuTotal: Long = 0L
    private var prevCpuIdle: Long = 0L
    private val cachedIdentity: DeviceIdentity by lazy { readDeviceIdentity() }
    private val cachedHardwareName: String by lazy { readCpuHardwareName() }

    fun captureSnapshot(): TelemetrySnapshot {
        return TelemetrySnapshot(
            timestampMillis = System.currentTimeMillis(),
            battery = readBatteryInfo(),
            ram = readRamInfo(),
            storage = readStorageInfo(),
            cpu = readCpuInfo(),
            network = readNetworkInfo(),
            identity = cachedIdentity,
            status = readSystemStatus()
        )
    }

    private fun readBatteryInfo(): BatteryInfo {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val percentage = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else 0

        val rawTemp = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val tempC = rawTemp / 10f
        val voltage = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val tech = intent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY) ?: "Li-ion"

        val statusInt = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = statusInt == BatteryManager.BATTERY_STATUS_CHARGING ||
            statusInt == BatteryManager.BATTERY_STATUS_FULL

        val pluggedInt = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val chargeSource = when (pluggedInt) {
            BatteryManager.BATTERY_PLUGGED_AC -> "AC Adapter"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
            else -> "Battery"
        }

        val healthInt = intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1) ?: -1
        val healthStatus = when (healthInt) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Degraded"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> "Issue Detected"
            else -> "Normal"
        }

        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isPowerSave = powerManager?.isPowerSaveMode == true

        return BatteryInfo(
            percentage = percentage.coerceIn(0, 100),
            temperatureCelsius = tempC,
            voltageMv = voltage,
            isCharging = isCharging,
            chargeSource = chargeSource,
            healthStatus = healthStatus,
            technology = tech.ifBlank { "Li-ion" },
            isPowerSaveMode = isPowerSave
        )
    }

    private fun readRamInfo(): RamInfo {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            ?: return RamInfo()
        val memInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memInfo)

        val totalMb = memInfo.totalMem / (1024L * 1024L)
        val availMb = memInfo.availMem / (1024L * 1024L)
        val usedMb = (totalMb - availMb).coerceAtLeast(0L)
        val thresholdMb = memInfo.threshold / (1024L * 1024L)
        val usagePercent = if (totalMb > 0) (usedMb.toFloat() / totalMb.toFloat()) * 100f else 0f

        return RamInfo(
            totalMb = totalMb,
            availableMb = availMb,
            usedMb = usedMb,
            usagePercent = usagePercent.coerceIn(0f, 100f),
            thresholdMb = thresholdMb,
            isLowMemory = memInfo.lowMemory
        )
    }

    private fun readStorageInfo(): StorageInfo {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val totalBytes = stat.totalBytes.toDouble()
            val availBytes = stat.availableBytes.toDouble()
            val usedBytes = (totalBytes - availBytes).coerceAtLeast(0.0)
            val gbFactor = 1024.0 * 1024.0 * 1024.0
            val pct = if (totalBytes > 0) (usedBytes / totalBytes) * 100.0 else 0.0
            StorageInfo(
                totalGb = (totalBytes / gbFactor).toFloat(),
                availableGb = (availBytes / gbFactor).toFloat(),
                usedGb = (usedBytes / gbFactor).toFloat(),
                usagePercent = pct.toFloat().coerceIn(0f, 100f)
            )
        } catch (_: Exception) {
            StorageInfo()
        }
    }

    private fun readCpuInfo(): CpuInfo {
        val cores = Runtime.getRuntime().availableProcessors()
        val abi = Build.SUPPORTED_ABIS.firstOrNull() ?: "Unknown"
        val curFreqs = mutableListOf<Int>()
        var ratedMaxKhz = 0

        for (i in 0 until cores) {
            readIntFromFile("/sys/devices/system/cpu/cpu$i/cpufreq/scaling_cur_freq")?.let {
                curFreqs.add(it / 1000)
            }
            readIntFromFile("/sys/devices/system/cpu/cpu$i/cpufreq/cpuinfo_max_freq")?.let {
                if (it > ratedMaxKhz) ratedMaxKhz = it
            }
        }

        val cpuUsage = tryReadCpuUsageFromProcStat()

        return CpuInfo(
            hardwareName = cachedHardwareName,
            coreCount = cores,
            abi = abi,
            currentMaxMhz = curFreqs.maxOrNull(),
            ratedMaxMhz = if (ratedMaxKhz > 0) ratedMaxKhz / 1000 else null,
            usagePercent = cpuUsage,
            isUsageRestrictedByOs = cpuUsage == null,
            coreFreqsMhz = curFreqs
        )
    }

    private fun tryReadCpuUsageFromProcStat(): Float? {
        return try {
            RandomAccessFile("/proc/stat", "r").use { reader ->
                val line = reader.readLine() ?: return null
                val parts = line.trim().split(Regex("\\s+"))
                if (parts.size < 5 || parts[0] != "cpu") return null
                val user = parts[1].toLong()
                val nice = parts[2].toLong()
                val sys = parts[3].toLong()
                val idle = parts[4].toLong()
                val iowait = parts.getOrNull(5)?.toLongOrNull() ?: 0L
                val irq = parts.getOrNull(6)?.toLongOrNull() ?: 0L
                val softIrq = parts.getOrNull(7)?.toLongOrNull() ?: 0L

                val idleAll = idle + iowait
                val total = user + nice + sys + idleAll + irq + softIrq

                if (prevCpuTotal == 0L) {
                    prevCpuTotal = total
                    prevCpuIdle = idleAll
                    return null
                }
                val diffTotal = total - prevCpuTotal
                val diffIdle = idleAll - prevCpuIdle
                prevCpuTotal = total
                prevCpuIdle = idleAll

                if (diffTotal <= 0L) null
                else (((diffTotal - diffIdle).toFloat() / diffTotal.toFloat()) * 100f).coerceIn(0f, 100f)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun readCpuHardwareName(): String {
        val fromProc = try {
            val file = File("/proc/cpuinfo")
            if (file.exists() && file.canRead()) {
                val lines = file.readLines()
                lines.firstOrNull {
                    it.startsWith("Hardware", ignoreCase = true) ||
                        it.startsWith("model name", ignoreCase = true)
                }?.substringAfter(":")?.trim()
            } else null
        } catch (_: Exception) {
            null
        }

        if (!fromProc.isNullOrBlank()) return fromProc

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val soc = Build.SOC_MODEL
            if (!soc.isNullOrBlank() && soc != Build.UNKNOWN) return soc
        }
        return Build.HARDWARE.ifBlank { Build.BOARD.ifBlank { "ARM Processor" } }
    }

    private fun readIntFromFile(path: String): Int? {
        return try {
            val file = File(path)
            if (!file.exists() || !file.canRead()) return null
            file.readText().trim().toIntOrNull()
        } catch (_: Exception) {
            null
        }
    }

    private fun readNetworkInfo(): NetworkInfo {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return NetworkInfo()
        val activeNetwork = cm.activeNetwork ?: return NetworkInfo()
        val caps = cm.getNetworkCapabilities(activeNetwork) ?: return NetworkInfo()

        val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val type = when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> ConnectionType.WIFI
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> ConnectionType.CELLULAR
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> ConnectionType.ETHERNET
            else -> ConnectionType.NONE
        }

        val label = when (type) {
            ConnectionType.WIFI -> "Wi-Fi"
            ConnectionType.CELLULAR -> "Mobile Data"
            ConnectionType.ETHERNET -> "Ethernet"
            ConnectionType.NONE -> "Offline"
        }

        return NetworkInfo(
            isConnected = hasInternet && type != ConnectionType.NONE,
            connectionType = type,
            downstreamKbps = caps.linkDownstreamBandwidthKbps.coerceAtLeast(0),
            upstreamKbps = caps.linkUpstreamBandwidthKbps.coerceAtLeast(0),
            isUnmetered = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED),
            networkLabel = label
        )
    }

    private fun readDeviceIdentity(): DeviceIdentity {
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val refreshRate = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.refreshRate ?: 60f
        val manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() }
        val model = Build.MODEL
        val combined = "$manufacturer $model ${Build.DEVICE}".lowercase()
        val isSpark8 = combined.contains("kg6k") || combined.contains("spark 8")

        val patch = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Build.VERSION.SECURITY_PATCH
        } else "N/A"

        return DeviceIdentity(
            manufacturer = manufacturer,
            model = model,
            deviceCode = Build.DEVICE,
            board = Build.BOARD,
            hardware = Build.HARDWARE,
            androidVersion = Build.VERSION.RELEASE ?: "Unknown",
            apiLevel = Build.VERSION.SDK_INT,
            buildFingerprint = Build.DISPLAY,
            securityPatch = patch,
            screenRefreshRateHz = refreshRate,
            isTargetTecnoSpark8 = isSpark8
        )
    }

    private fun readSystemStatus(): SystemStatus {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val thermal = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            pm?.currentThermalStatus ?: 0
        } else 0

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val dndAccess = nm?.isNotificationPolicyAccessGranted == true
        val dndActive = nm?.let {
            it.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
        } ?: false

        return SystemStatus(
            thermalStatusCode = thermal,
            isDndAccessGranted = dndAccess,
            isDndActive = dndActive,
            freeFireInstalled = isPackageInstalled(FreeFireVariant.STANDARD.packageName),
            freeFireMaxInstalled = isPackageInstalled(FreeFireVariant.MAX.packageName)
        )
    }

    private fun isPackageInstalled(packageName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(packageName, 0)
            }
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    suspend fun measurePingEndpoints(): List<PingResult> = withContext(Dispatchers.IO) {
        val targets = listOf(
            Triple("Cloudflare DNS", "1.1.1.1", 443),
            Triple("Google DNS", "8.8.8.8", 53),
            Triple("Singapore Edge", "1.0.0.1", 443)
        )
        targets.map { (label, host, port) ->
            measureTcpPing(label, host, port)
        }
    }

    private fun measureTcpPing(label: String, host: String, port: Int): PingResult {
        return try {
            val startNs = System.nanoTime()
            Socket().use { socket ->
                socket.connect(InetSocketAddress(host, port), 1800)
            }
            val elapsedMs = ((System.nanoTime() - startNs) / 1_000_000L).toInt().coerceAtLeast(1)
            PingResult(
                hostLabel = label,
                host = host,
                latencyMs = elapsedMs,
                isReachable = true
            )
        } catch (_: Exception) {
            PingResult(
                hostLabel = label,
                host = host,
                latencyMs = null,
                isReachable = false
            )
        }
    }

    suspend fun runSafeOptimization(): BoostReport = withContext(Dispatchers.Default) {
        val beforeSnap = captureSnapshot()
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager

        // Safe non-essential background process trim (never touches system apps or essential services)
        var trimmedCount = 0
        if (am != null) {
            try {
                @Suppress("DEPRECATION")
                val runningApps = am.runningAppProcesses.orEmpty()
                val pm = context.packageManager
                for (proc in runningApps) {
                    val pkg = proc.pkgList?.firstOrNull() ?: continue
                    if (pkg == context.packageName) continue
                    if (pkg == FreeFireVariant.STANDARD.packageName || pkg == FreeFireVariant.MAX.packageName) continue
                    if (proc.importance <= ActivityManager.RunningAppProcessInfo.IMPORTANCE_VISIBLE) continue

                    val isSystemApp = try {
                        val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            pm.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0))
                        } else {
                            @Suppress("DEPRECATION")
                            pm.getApplicationInfo(pkg, 0)
                        }
                        (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 ||
                            (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
                    } catch (_: Exception) {
                        true
                    }

                    if (!isSystemApp) {
                        am.killBackgroundProcesses(pkg)
                        trimmedCount++
                    }
                }
            } catch (_: Exception) {
                // Gracefully handled under strict Android 14+ restrictions
            }
        }

        // Request JVM garbage collection for this app's own heap
        Runtime.getRuntime().gc()
        Thread.sleep(350)

        val afterSnap = captureSnapshot()
        val reclaimed = (afterSnap.ram.availableMb - beforeSnap.ram.availableMb).coerceAtLeast(0L)

        val checks = buildList {
            add(
                OptimizationCheck(
                    key = "ram",
                    titleEn = "Memory Check (${afterSnap.ram.availableMb} MB free)",
                    titleNe = "मेमोरी जाँच (${afterSnap.ram.availableMb} MB खाली)",
                    detailEn = if (reclaimed > 0) {
                        "Safely freed $reclaimed MB without stopping system apps."
                    } else if (afterSnap.ram.usagePercent < 75f) {
                        "Memory headroom is healthy. Close heavy apps from Recents before gaming."
                    } else {
                        "Memory usage is high (${afterSnap.ram.usagePercent.toInt()}%). Android restricts force-stopping other apps; swipe unused apps from Recents."
                    },
                    detailNe = if (reclaimed > 0) {
                        "सिस्टम एप नरोकी सुरक्षित रूपमा $reclaimed MB खाली गरियो।"
                    } else if (afterSnap.ram.usagePercent < 75f) {
                        "मेमोरी अवस्था राम्रो छ। खेल्नुअघि भारी एपहरू रिसेन्ट्सबाट बन्द गर्नुहोस्।"
                    } else {
                        "मेमोरी प्रयोग उच्च छ (${afterSnap.ram.usagePercent.toInt()}%)। अनावश्यक एपहरू रिसेन्ट्सबाट हटाउनुहोस्।"
                    },
                    status = when {
                        reclaimed > 0 -> CheckStatus.IMPROVED
                        afterSnap.ram.usagePercent < 78f -> CheckStatus.OPTIMAL
                        else -> CheckStatus.ACTION_NEEDED
                    }
                )
            )

            add(
                OptimizationCheck(
                    key = "thermal",
                    titleEn = "Battery Temp (${"%.1f".format(afterSnap.battery.temperatureCelsius)}°C)",
                    titleNe = "ब्याट्री तापक्रम (${"%.1f".format(afterSnap.battery.temperatureCelsius)}°C)",
                    detailEn = when {
                        afterSnap.battery.temperatureCelsius >= 40f -> "Device is warm. Remove the phone case and avoid charging while playing."
                        afterSnap.battery.temperatureCelsius >= 36f -> "Slightly warm. Keep brightness moderate to prevent thermal throttling."
                        else -> "Temperature is cool and ideal for sustained gaming."
                    },
                    detailNe = when {
                        afterSnap.battery.temperatureCelsius >= 40f -> "फोन तातो छ। कभर निकाल्नुहोस् र चार्ज गर्दै नखेल्नुहोस्।"
                        afterSnap.battery.temperatureCelsius >= 36f -> "हल्का तातो छ। ब्राइटनेस मध्यम राख्नुहोस्।"
                        else -> "तापक्रम शीतल छ र गेमिङका लागि उपयुक्त छ।"
                    },
                    status = if (afterSnap.battery.temperatureCelsius < 38f) CheckStatus.OPTIMAL else CheckStatus.ACTION_NEEDED
                )
            )

            add(
                OptimizationCheck(
                    key = "storage",
                    titleEn = "Storage Headroom (${"%.1f".format(afterSnap.storage.availableGb)} GB free)",
                    titleNe = "स्टोरेज खाली (${"%.1f".format(afterSnap.storage.availableGb)} GB)",
                    detailEn = if (afterSnap.storage.availableGb >= 5f) {
                        "Sufficient free storage for smooth texture caching."
                    } else {
                        "Low free storage (< 5 GB) can cause Free Fire stutters. Clear unused media/cache in Settings."
                    },
                    detailNe = if (afterSnap.storage.availableGb >= 5f) {
                        "गेम स्मूथ चल्न पर्याप्त खाली स्टोरेज छ।"
                    } else {
                        "कम स्टोरेजले गेम अड्कन सक्छ। अनावश्यक फाइलहरू हटाउनुहोस्।"
                    },
                    status = if (afterSnap.storage.availableGb >= 5f) CheckStatus.OPTIMAL else CheckStatus.ACTION_NEEDED
                )
            )

            add(
                OptimizationCheck(
                    key = "dnd",
                    titleEn = "Focus / Do Not Disturb",
                    titleNe = "फोकस / डिस्टर्ब नगर्नुहोस्",
                    detailEn = when {
                        afterSnap.status.isDndActive -> "Do Not Disturb is active — pop-up notifications silenced."
                        afterSnap.status.isDndAccessGranted -> "Ready to toggle DND from Focus Mode before launching Free Fire."
                        else -> "Grant DND access in System Settings to silence calls and alerts while gaming."
                    },
                    detailNe = when {
                        afterSnap.status.isDndActive -> "डिस्टर्ब नगर्नुहोस् सक्रिय छ — नोटिफिकेसन रोकिएको छ।"
                        afterSnap.status.isDndAccessGranted -> "फोकस मोडबाट DND तुरुन्त खोल्न सकिन्छ।"
                        else -> "गेमिङमा कल र अलर्ट रोक्न DND अनुमति दिनुहोस्।"
                    },
                    status = if (afterSnap.status.isDndActive) CheckStatus.OPTIMAL else CheckStatus.INFO
                )
            )

            add(
                OptimizationCheck(
                    key = "network",
                    titleEn = "Network (${afterSnap.network.networkLabel})",
                    titleNe = "नेटवर्क (${afterSnap.network.networkLabel})",
                    detailEn = if (afterSnap.network.isConnected) {
                        "Connected (${if (afterSnap.network.isUnmetered) "Unmetered" else "Metered"}). Run Ping Test in Free Fire tab for live latency."
                    } else {
                        "No active internet connection detected."
                    },
                    detailNe = if (afterSnap.network.isConnected) {
                        "कनेक्टेड छ। लाइभ पिङ जाँच्न फ्री फायर ट्याब प्रयोग गर्नुहोस्।"
                    } else {
                        "इन्टरनेट कनेक्सन छैन।"
                    },
                    status = if (afterSnap.network.isConnected) CheckStatus.OPTIMAL else CheckStatus.ACTION_NEEDED
                )
            )
        }

        BoostReport(
            ramBeforeMb = beforeSnap.ram.availableMb,
            ramAfterMb = afterSnap.ram.availableMb,
            ramReclaimedMb = reclaimed,
            trimmedPackagesCount = trimmedCount,
            readinessBefore = beforeSnap.readinessScore,
            readinessAfter = afterSnap.readinessScore,
            checks = checks
        )
    }
}
