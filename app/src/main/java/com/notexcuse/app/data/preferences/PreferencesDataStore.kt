package com.notexcuse.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.notexcuse.app.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.notExcuseDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "not_excuse_prefs"
)

class PreferencesDataStore(private val context: Context) {

    private object Keys {
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val FRIDAY_REMINDER_ENABLED = booleanPreferencesKey("friday_reminder_enabled")
        val STRICT_LOCK_SCREEN_ENABLED = booleanPreferencesKey("strict_lock_screen_enabled")
        val TAMPER_WARNING_ENABLED = booleanPreferencesKey("tamper_warning_enabled")
        val DEVICE_OWNER_SUSPENSION_ENABLED = booleanPreferencesKey("device_owner_suspension_enabled")
        val LAST_TRUSTED_WALL_MILLIS = longPreferencesKey("last_trusted_wall_millis")
        val LAST_TRUSTED_ELAPSED_MILLIS = longPreferencesKey("last_trusted_elapsed_millis")
        val LAST_TRUSTED_DATE_ISO = stringPreferencesKey("last_trusted_date_iso")
        val LAST_TRUSTED_ZONE_ID = stringPreferencesKey("last_trusted_zone_id")
        val LAST_MIDNIGHT_RESET_DATE_ISO = stringPreferencesKey("last_midnight_reset_date_iso")
        val LAST_FRIDAY_REMINDER_DATE_ISO = stringPreferencesKey("last_friday_reminder_date_iso")
        val TIME_TAMPER_DETECTED = booleanPreferencesKey("time_tamper_detected")
        val TIME_TAMPER_REASON = stringPreferencesKey("time_tamper_reason")
        val ACCESSIBILITY_DISCLOSURE_ACCEPTED = booleanPreferencesKey("accessibility_disclosure_accepted")
        val LANGUAGE_CODE = stringPreferencesKey("app_language_code")
    }

    val preferencesFlow: Flow<UserPreferences> = context.notExcuseDataStore.data.map { prefs ->
        UserPreferences(
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            fridayReminderEnabled = prefs[Keys.FRIDAY_REMINDER_ENABLED] ?: true,
            strictLockScreenEnabled = prefs[Keys.STRICT_LOCK_SCREEN_ENABLED] ?: true,
            tamperWarningEnabled = prefs[Keys.TAMPER_WARNING_ENABLED] ?: true,
            deviceOwnerSuspensionEnabled = prefs[Keys.DEVICE_OWNER_SUSPENSION_ENABLED] ?: false,
            lastTrustedWallClockMillis = prefs[Keys.LAST_TRUSTED_WALL_MILLIS] ?: 0L,
            lastTrustedElapsedRealtimeMillis = prefs[Keys.LAST_TRUSTED_ELAPSED_MILLIS] ?: 0L,
            lastTrustedDateIso = prefs[Keys.LAST_TRUSTED_DATE_ISO] ?: "",
            lastTrustedZoneId = prefs[Keys.LAST_TRUSTED_ZONE_ID] ?: "",
            lastMidnightResetDateIso = prefs[Keys.LAST_MIDNIGHT_RESET_DATE_ISO] ?: "",
            lastFridayReminderDateIso = prefs[Keys.LAST_FRIDAY_REMINDER_DATE_ISO] ?: "",
            timeTamperDetected = prefs[Keys.TIME_TAMPER_DETECTED] ?: false,
            timeTamperReason = prefs[Keys.TIME_TAMPER_REASON] ?: "",
            accessibilityDisclosureAccepted = prefs[Keys.ACCESSIBILITY_DISCLOSURE_ACCEPTED] ?: false,
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "bn"
        )
    }

    suspend fun getSnapshot(): UserPreferences = preferencesFlow.first()

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.notExcuseDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setFridayReminderEnabled(enabled: Boolean) {
        context.notExcuseDataStore.edit { it[Keys.FRIDAY_REMINDER_ENABLED] = enabled }
    }

    suspend fun setStrictLockScreenEnabled(enabled: Boolean) {
        context.notExcuseDataStore.edit { it[Keys.STRICT_LOCK_SCREEN_ENABLED] = enabled }
    }

    suspend fun setTamperWarningEnabled(enabled: Boolean) {
        context.notExcuseDataStore.edit { it[Keys.TAMPER_WARNING_ENABLED] = enabled }
    }

    suspend fun setDeviceOwnerSuspensionEnabled(enabled: Boolean) {
        context.notExcuseDataStore.edit { it[Keys.DEVICE_OWNER_SUSPENSION_ENABLED] = enabled }
    }

    suspend fun setAccessibilityDisclosureAccepted(accepted: Boolean) {
        context.notExcuseDataStore.edit { it[Keys.ACCESSIBILITY_DISCLOSURE_ACCEPTED] = accepted }
    }

    suspend fun setLanguageCode(code: String) {
        val normalized = if (code == "en") "en" else "bn"
        context.notExcuseDataStore.edit { it[Keys.LANGUAGE_CODE] = normalized }
    }

    suspend fun saveTrustedClockAnchor(
        wallClockMillis: Long,
        elapsedRealtimeMillis: Long,
        dateIso: String,
        zoneId: String
    ) {
        context.notExcuseDataStore.edit {
            it[Keys.LAST_TRUSTED_WALL_MILLIS] = wallClockMillis
            it[Keys.LAST_TRUSTED_ELAPSED_MILLIS] = elapsedRealtimeMillis
            it[Keys.LAST_TRUSTED_DATE_ISO] = dateIso
            it[Keys.LAST_TRUSTED_ZONE_ID] = zoneId
            it[Keys.TIME_TAMPER_DETECTED] = false
            it[Keys.TIME_TAMPER_REASON] = ""
        }
    }

    suspend fun markTimeTamperDetected(reason: String) {
        context.notExcuseDataStore.edit {
            it[Keys.TIME_TAMPER_DETECTED] = true
            it[Keys.TIME_TAMPER_REASON] = reason
        }
    }

    suspend fun setLastMidnightResetDate(dateIso: String) {
        context.notExcuseDataStore.edit { it[Keys.LAST_MIDNIGHT_RESET_DATE_ISO] = dateIso }
    }

    suspend fun setLastFridayReminderDate(dateIso: String) {
        context.notExcuseDataStore.edit { it[Keys.LAST_FRIDAY_REMINDER_DATE_ISO] = dateIso }
    }
}
