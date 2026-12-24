package com.notexcuse.app.domain.model

enum class AppStatus {
    ACTIVE,
    WARNING,
    EMERGENCY,
    LOCKED
}

enum class ModificationType {
    INITIAL_SETUP,
    FRIDAY_LIMIT_CHANGE,
    EMERGENCY_ACTIVATED,
    MIDNIGHT_RESET
}

enum class SecurityEventType {
    TIME_TAMPERING,
    DATE_ROLLBACK,
    TIMEZONE_CHANGED,
    ACCESSIBILITY_DISABLED,
    USAGE_ACCESS_REVOKED,
    SERVICE_RESTARTED,
    REBOOT_RECOVERY,
    LIMIT_LOCKED,
    EMERGENCY_STARTED,
    EMERGENCY_WARNING,
    EMERGENCY_EXPIRED,
    MIDNIGHT_RESET,
    FRIDAY_CHANGE_BLOCKED_TAMPER,
    DEVICE_OWNER_SUSPENDED,
    DEVICE_OWNER_UNSUSPENDED
}

data class AppConfiguration(
    val packageName: String,
    val appName: String,
    val dailyLimitMinutes: Int,
    val emergencyDurationMinutes: Int,
    val createdAtMillis: Long,
    val lastFridayModifiedDateIso: String? = null
) {
    val dailyLimitSeconds: Long get() = dailyLimitMinutes.toLong() * 60L
    val emergencyDurationSeconds: Long get() = emergencyDurationMinutes.toLong() * 60L
}

data class DailyUsage(
    val dateIso: String,
    val packageName: String,
    val usedSeconds: Long,
    val dailyLimitSeconds: Long,
    val isLocked: Boolean,
    val lastUpdatedMillis: Long
) {
    val remainingSeconds: Long get() = (dailyLimitSeconds - usedSeconds).coerceAtLeast(0L)
}

data class EmergencySession(
    val dateIso: String,
    val packageName: String,
    val isUsed: Boolean,
    val isActive: Boolean,
    val durationSeconds: Long,
    val startedAtWallClockMillis: Long,
    val startedAtElapsedRealtimeMillis: Long,
    val accumulatedElapsedSeconds: Long = 0L,
    val lastCheckpointWallClockMillis: Long = 0L,
    val warningSent: Boolean = false
)

data class ControlledAppState(
    val config: AppConfiguration,
    val usage: DailyUsage,
    val emergency: EmergencySession,
    val status: AppStatus,
    val emergencyRemainingSeconds: Long,
    val emergencyElapsedSeconds: Long,
    val canActivateEmergency: Boolean,
    val canModifyToday: Boolean
)

data class ModificationRecord(
    val id: Long,
    val packageName: String,
    val appName: String,
    val type: ModificationType,
    val previousLimitMinutes: Int?,
    val newLimitMinutes: Int?,
    val emergencyDurationMinutes: Int?,
    val dateIso: String,
    val timestampMillis: Long,
    val notes: String
)

data class SecurityLogRecord(
    val id: Long,
    val type: SecurityEventType,
    val title: String,
    val description: String,
    val packageName: String?,
    val timestampMillis: Long
)

data class UserPreferences(
    val notificationsEnabled: Boolean = true,
    val fridayReminderEnabled: Boolean = true,
    val strictLockScreenEnabled: Boolean = true,
    val tamperWarningEnabled: Boolean = true,
    val deviceOwnerSuspensionEnabled: Boolean = false,
    val lastTrustedWallClockMillis: Long = 0L,
    val lastTrustedElapsedRealtimeMillis: Long = 0L,
    val lastTrustedDateIso: String = "",
    val lastTrustedZoneId: String = "",
    val lastMidnightResetDateIso: String = "",
    val lastFridayReminderDateIso: String = "",
    val timeTamperDetected: Boolean = false,
    val timeTamperReason: String = "",
    val accessibilityDisclosureAccepted: Boolean = false,
    val languageCode: String = "bn"
)

data class TimeTamperCheckResult(
    val tampered: Boolean,
    val eventType: SecurityEventType? = null,
    val reason: String = ""
)

sealed interface ActionResult {
    data class Success(val message: String) : ActionResult
    data class Error(val message: String) : ActionResult
}
