package com.notexcuse.app.domain.repository

import com.notexcuse.app.domain.model.ActionResult
import com.notexcuse.app.domain.model.ControlledAppState
import com.notexcuse.app.domain.model.ModificationRecord
import com.notexcuse.app.domain.model.SecurityEventType
import com.notexcuse.app.domain.model.SecurityLogRecord
import com.notexcuse.app.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface NotExcuseRepository {
    fun observeControlledAppsToday(): Flow<List<ControlledAppState>>
    fun observeControlledApp(packageName: String): Flow<ControlledAppState?>
    fun observeModificationHistory(): Flow<List<ModificationRecord>>
    fun observeSecurityLogs(): Flow<List<SecurityLogRecord>>
    fun observePreferences(): Flow<UserPreferences>

    suspend fun getControlledAppSnapshot(packageName: String): ControlledAppState?
    suspend fun getControlledAppsSnapshot(): List<ControlledAppState>
    suspend fun getConfiguredPackageNames(): Set<String>
    suspend fun getLockedPackageNames(): Set<String>

    suspend fun configureNewApp(
        packageName: String,
        appName: String,
        dailyLimitMinutes: Int,
        emergencyDurationMinutes: Int
    ): ActionResult

    suspend fun modifyDailyLimitOnFriday(
        packageName: String,
        newDailyLimitMinutes: Int
    ): ActionResult

    suspend fun activateEmergency(packageName: String): ActionResult

    suspend fun recordUsageIncrement(packageName: String, deltaSeconds: Long): ControlledAppState?

    suspend fun tickActiveEmergencies(): List<ControlledAppState>

    suspend fun performMidnightResetIfNeeded(forceReason: String? = null): Boolean

    suspend fun checkAndLogTimeTampering(): Boolean

    suspend fun acknowledgeAndResyncClockAnchor()

    suspend fun logSecurityEvent(
        type: SecurityEventType,
        title: String,
        description: String,
        packageName: String? = null
    )

    suspend fun updateNotificationsEnabled(enabled: Boolean)
    suspend fun updateFridayReminderEnabled(enabled: Boolean)
    suspend fun updateStrictLockScreenEnabled(enabled: Boolean)
    suspend fun updateTamperWarningEnabled(enabled: Boolean)
    suspend fun updateDeviceOwnerSuspensionEnabled(enabled: Boolean)
    suspend fun acceptAccessibilityDisclosure()
    suspend fun updateLanguageCode(code: String)
    suspend fun markFridayReminderSent(dateIso: String)
    suspend fun refreshCurrentDate()
}
