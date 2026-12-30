package com.example.data.launcher

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.FreeFireVariant

object SystemShortcutsHelper {

    private const val CHANNEL_ID = "ff_turbo_session_channel"
    private const val SESSION_NOTIFICATION_ID = 7001

    fun launchGame(context: Context, variant: FreeFireVariant): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(variant.packageName)
        return if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            safeStart(context, launchIntent)
        } else {
            openPlayStoreForGame(context, variant.packageName)
            false
        }
    }

    fun openPlayStoreForGame(context: Context, packageName: String) {
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (!safeStart(context, marketIntent)) {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            safeStart(context, webIntent)
        }
    }

    fun openDisplaySettings(context: Context) {
        safeStart(context, Intent(Settings.ACTION_DISPLAY_SETTINGS))
    }

    fun openSoundSettings(context: Context) {
        safeStart(context, Intent(Settings.ACTION_SOUND_SETTINGS))
    }

    fun openBatterySettings(context: Context) {
        if (!safeStart(context, Intent(Intent.ACTION_POWER_USAGE_SUMMARY))) {
            safeStart(context, Intent(Settings.ACTION_SETTINGS))
        }
    }

    fun openStorageSettings(context: Context) {
        if (!safeStart(context, Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS))) {
            safeStart(context, Intent(Settings.ACTION_SETTINGS))
        }
    }

    fun openNetworkSettings(context: Context) {
        if (!safeStart(context, Intent(Settings.ACTION_WIRELESS_SETTINGS))) {
            safeStart(context, Intent(Settings.ACTION_WIFI_SETTINGS))
        }
    }

    fun openDndAccessSettings(context: Context) {
        if (!safeStart(context, Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))) {
            safeStart(context, Intent(Settings.ACTION_SOUND_SETTINGS))
        }
    }

    fun toggleDnd(context: Context): Boolean {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return false
        if (!nm.isNotificationPolicyAccessGranted) {
            openDndAccessSettings(context)
            return false
        }
        return try {
            val currentlyActive = nm.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
            nm.setInterruptionFilter(
                if (currentlyActive) {
                    NotificationManager.INTERRUPTION_FILTER_ALL
                } else {
                    NotificationManager.INTERRUPTION_FILTER_PRIORITY
                }
            )
            true
        } catch (_: Exception) {
            openDndAccessSettings(context)
            false
        }
    }

    fun openDeveloperOrSystemSettings(context: Context) {
        if (!safeStart(context, Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))) {
            safeStart(context, Intent(Settings.ACTION_DEVICE_INFO_SETTINGS))
        }
    }

    fun openAppNotificationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
        if (!safeStart(context, intent)) {
            safeStart(context, Intent(Settings.ACTION_SETTINGS))
        }
    }

    fun openRunningAppsOrAppList(context: Context) {
        if (!safeStart(context, Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS))) {
            safeStart(context, Intent(Settings.ACTION_SETTINGS))
        }
    }

    private fun safeStart(context: Context, intent: Intent): Boolean {
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun showSessionNotification(
        context: Context,
        title: String,
        content: String
    ) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Gaming Session Status",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Displays active gaming session timer status while playing."
                setShowBadge(false)
            }
            nm.createNotificationChannel(channel)
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val piFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getActivity(context, 0, openIntent, piFlags)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(content)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .build()

        try {
            nm.notify(SESSION_NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Ignored when POST_NOTIFICATIONS is not granted on Android 13+
        }
    }

    fun cancelSessionNotification(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        nm.cancel(SESSION_NOTIFICATION_ID)
    }
}
