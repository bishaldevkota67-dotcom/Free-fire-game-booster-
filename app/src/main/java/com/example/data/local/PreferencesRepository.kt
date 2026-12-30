package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.AppPreferences
import com.example.data.model.DashboardConfig
import com.example.data.model.FreeFireVariant
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.turboDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ff_turbo_preferences"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SELECTED_VARIANT = stringPreferencesKey("selected_variant")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val AUTO_START_TIMER = booleanPreferencesKey("auto_start_timer")
        val SHOW_BATTERY = booleanPreferencesKey("show_battery")
        val SHOW_RAM = booleanPreferencesKey("show_ram")
        val SHOW_STORAGE = booleanPreferencesKey("show_storage")
        val SHOW_CPU = booleanPreferencesKey("show_cpu")
        val SHOW_NETWORK = booleanPreferencesKey("show_network")
        val SHOW_TIMER = booleanPreferencesKey("show_timer")
    }

    val preferencesFlow: Flow<AppPreferences> = context.turboDataStore.data.map { prefs ->
        val lang = AppLanguage.entries.find { it.code == prefs[Keys.LANGUAGE] }
            ?: AppLanguage.ENGLISH
        val theme = ThemeMode.entries.find { it.key == prefs[Keys.THEME_MODE] }
            ?: ThemeMode.DARK
        val variant = FreeFireVariant.entries.find { it.packageName == prefs[Keys.SELECTED_VARIANT] }
            ?: FreeFireVariant.STANDARD

        AppPreferences(
            language = lang,
            themeMode = theme,
            selectedVariant = variant,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: false,
            autoStartTimerOnLaunch = prefs[Keys.AUTO_START_TIMER] ?: true,
            dashboardConfig = DashboardConfig(
                showBattery = prefs[Keys.SHOW_BATTERY] ?: true,
                showRam = prefs[Keys.SHOW_RAM] ?: true,
                showStorage = prefs[Keys.SHOW_STORAGE] ?: true,
                showCpu = prefs[Keys.SHOW_CPU] ?: true,
                showNetwork = prefs[Keys.SHOW_NETWORK] ?: true,
                showSessionTimer = prefs[Keys.SHOW_TIMER] ?: true
            )
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.turboDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.turboDataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setSelectedVariant(variant: FreeFireVariant) {
        context.turboDataStore.edit { it[Keys.SELECTED_VARIANT] = variant.packageName }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.turboDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setAutoStartTimer(enabled: Boolean) {
        context.turboDataStore.edit { it[Keys.AUTO_START_TIMER] = enabled }
    }

    suspend fun updateDashboardConfig(config: DashboardConfig) {
        context.turboDataStore.edit { prefs ->
            prefs[Keys.SHOW_BATTERY] = config.showBattery
            prefs[Keys.SHOW_RAM] = config.showRam
            prefs[Keys.SHOW_STORAGE] = config.showStorage
            prefs[Keys.SHOW_CPU] = config.showCpu
            prefs[Keys.SHOW_NETWORK] = config.showNetwork
            prefs[Keys.SHOW_TIMER] = config.showSessionTimer
        }
    }
}
