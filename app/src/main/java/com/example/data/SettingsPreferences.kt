package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class AppLanguage {
    ID, EN
}

enum class ExportFormat(val extension: String) {
    TXT("txt"),
    MD("md"),
    JSON("json"),
    CSV("csv")
}

data class AppSettings(
    val userName: String = "",
    val hasPromptedName: Boolean = false,
    val hasRequestedNotifPermission: Boolean = false,
    val language: AppLanguage = AppLanguage.ID,
    val nightReminderEnabled: Boolean = true,
    val nightReminderTime: String = "21:00",
    val nightReminderCustomText: String = "",
    val dayOfReminderEnabled: Boolean = true,
    val dayOfLeadMinutes: Int = 15,
    val calendarSyncEnabled: Boolean = true,
    val soundHapticsEnabled: Boolean = true,
    val defaultExportFormat: ExportFormat = ExportFormat.TXT,
    val use24HourFormat: Boolean = true
)

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "lumanote_settings")

class SettingsPreferences(private val context: Context) {
    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val HAS_PROMPTED_NAME = booleanPreferencesKey("has_prompted_name")
        val HAS_REQUESTED_NOTIF_PERMISSION = booleanPreferencesKey("has_requested_notif_permission")
        val LANGUAGE = stringPreferencesKey("language")
        val NIGHT_REMINDER_ENABLED = booleanPreferencesKey("night_reminder_enabled")
        val NIGHT_REMINDER_TIME = stringPreferencesKey("night_reminder_time")
        val NIGHT_REMINDER_CUSTOM_TEXT = stringPreferencesKey("night_reminder_custom_text")
        val DAY_OF_REMINDER_ENABLED = booleanPreferencesKey("day_of_reminder_enabled")
        val DAY_OF_LEAD_MINUTES = intPreferencesKey("day_of_lead_minutes")
        val CALENDAR_SYNC_ENABLED = booleanPreferencesKey("calendar_sync_enabled")
        val SOUND_HAPTICS_ENABLED = booleanPreferencesKey("sound_haptics_enabled")
        val DEFAULT_EXPORT_FORMAT = stringPreferencesKey("default_export_format")
        val USE_24_HOUR_FORMAT = booleanPreferencesKey("use_24_hour_format")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            userName = prefs[Keys.USER_NAME] ?: "",
            hasPromptedName = prefs[Keys.HAS_PROMPTED_NAME] ?: false,
            hasRequestedNotifPermission = prefs[Keys.HAS_REQUESTED_NOTIF_PERMISSION] ?: false,
            language = prefs[Keys.LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
                ?: AppLanguage.ID,
            nightReminderEnabled = prefs[Keys.NIGHT_REMINDER_ENABLED] ?: true,
            nightReminderTime = prefs[Keys.NIGHT_REMINDER_TIME] ?: "21:00",
            nightReminderCustomText = prefs[Keys.NIGHT_REMINDER_CUSTOM_TEXT] ?: "",
            dayOfReminderEnabled = prefs[Keys.DAY_OF_REMINDER_ENABLED] ?: true,
            dayOfLeadMinutes = prefs[Keys.DAY_OF_LEAD_MINUTES] ?: 15,
            calendarSyncEnabled = prefs[Keys.CALENDAR_SYNC_ENABLED] ?: true,
            soundHapticsEnabled = prefs[Keys.SOUND_HAPTICS_ENABLED] ?: true,
            defaultExportFormat = prefs[Keys.DEFAULT_EXPORT_FORMAT]?.let {
                runCatching { ExportFormat.valueOf(it) }.getOrNull()
            } ?: ExportFormat.TXT,
            use24HourFormat = prefs[Keys.USE_24_HOUR_FORMAT] ?: true
        )
    }

    suspend fun markNotifPermissionRequested() {
        context.settingsDataStore.edit { it[Keys.HAS_REQUESTED_NOTIF_PERMISSION] = true }
    }

    suspend fun setUserName(name: String) {
        context.settingsDataStore.edit {
            it[Keys.USER_NAME] = name.trim()
            it[Keys.HAS_PROMPTED_NAME] = true
        }
    }

    suspend fun dismissNamePrompt() {
        context.settingsDataStore.edit { it[Keys.HAS_PROMPTED_NAME] = true }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.settingsDataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setNightReminderEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.NIGHT_REMINDER_ENABLED] = enabled }
    }

    suspend fun setNightReminderTime(time: String) {
        context.settingsDataStore.edit { it[Keys.NIGHT_REMINDER_TIME] = time }
    }

    suspend fun setNightReminderCustomText(text: String) {
        context.settingsDataStore.edit { it[Keys.NIGHT_REMINDER_CUSTOM_TEXT] = text }
    }

    suspend fun setDayOfReminderEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.DAY_OF_REMINDER_ENABLED] = enabled }
    }

    suspend fun setDayOfLeadMinutes(minutes: Int) {
        context.settingsDataStore.edit { it[Keys.DAY_OF_LEAD_MINUTES] = minutes }
    }

    suspend fun setCalendarSyncEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.CALENDAR_SYNC_ENABLED] = enabled }
    }

    suspend fun setSoundHapticsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SOUND_HAPTICS_ENABLED] = enabled }
    }

    suspend fun setDefaultExportFormat(format: ExportFormat) {
        context.settingsDataStore.edit { it[Keys.DEFAULT_EXPORT_FORMAT] = format.name }
    }

    suspend fun setUse24HourFormat(use24Hour: Boolean) {
        context.settingsDataStore.edit { it[Keys.USE_24_HOUR_FORMAT] = use24Hour }
    }
}
