package com.notexcuse.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.notexcuse.app.domain.model.AppConfiguration
import com.notexcuse.app.domain.model.DailyUsage
import com.notexcuse.app.domain.model.EmergencySession
import com.notexcuse.app.domain.model.ModificationRecord
import com.notexcuse.app.domain.model.ModificationType
import com.notexcuse.app.domain.model.SecurityEventType
import com.notexcuse.app.domain.model.SecurityLogRecord

@Entity(tableName = "app_configurations")
data class AppConfigurationEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val dailyLimitMinutes: Int,
    val emergencyDurationMinutes: Int,
    val createdAtMillis: Long,
    val lastFridayModifiedDateIso: String? = null
) {
    fun toDomain(): AppConfiguration = AppConfiguration(
        packageName = packageName,
        appName = appName,
        dailyLimitMinutes = dailyLimitMinutes,
        emergencyDurationMinutes = emergencyDurationMinutes,
        createdAtMillis = createdAtMillis,
        lastFridayModifiedDateIso = lastFridayModifiedDateIso
    )
}

@Entity(
    tableName = "daily_usage",
    primaryKeys = ["dateIso", "packageName"]
)
data class DailyUsageEntity(
    val dateIso: String,
    val packageName: String,
    val usedSeconds: Long,
    val dailyLimitSeconds: Long,
    val isLocked: Boolean,
    val lastUpdatedMillis: Long
) {
    fun toDomain(): DailyUsage = DailyUsage(
        dateIso = dateIso,
        packageName = packageName,
        usedSeconds = usedSeconds,
        dailyLimitSeconds = dailyLimitSeconds,
        isLocked = isLocked,
        lastUpdatedMillis = lastUpdatedMillis
    )
}

@Entity(
    tableName = "emergency_sessions",
    primaryKeys = ["dateIso", "packageName"]
)
data class EmergencySessionEntity(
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
) {
    fun toDomain(): EmergencySession = EmergencySession(
        dateIso = dateIso,
        packageName = packageName,
        isUsed = isUsed,
        isActive = isActive,
        durationSeconds = durationSeconds,
        startedAtWallClockMillis = startedAtWallClockMillis,
        startedAtElapsedRealtimeMillis = startedAtElapsedRealtimeMillis,
        accumulatedElapsedSeconds = accumulatedElapsedSeconds,
        lastCheckpointWallClockMillis = lastCheckpointWallClockMillis,
        warningSent = warningSent
    )
}

@Entity(tableName = "modification_history")
data class ModificationHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val packageName: String,
    val appName: String,
    val type: String,
    val previousLimitMinutes: Int?,
    val newLimitMinutes: Int?,
    val emergencyDurationMinutes: Int?,
    val dateIso: String,
    val timestampMillis: Long,
    val notes: String
) {
    fun toDomain(): ModificationRecord = ModificationRecord(
        id = id,
        packageName = packageName,
        appName = appName,
        type = runCatching { ModificationType.valueOf(type) }.getOrDefault(ModificationType.INITIAL_SETUP),
        previousLimitMinutes = previousLimitMinutes,
        newLimitMinutes = newLimitMinutes,
        emergencyDurationMinutes = emergencyDurationMinutes,
        dateIso = dateIso,
        timestampMillis = timestampMillis,
        notes = notes
    )
}

@Entity(tableName = "security_events")
data class SecurityEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: String,
    val title: String,
    val description: String,
    val packageName: String?,
    val timestampMillis: Long
) {
    fun toDomain(): SecurityLogRecord = SecurityLogRecord(
        id = id,
        type = runCatching { SecurityEventType.valueOf(type) }.getOrDefault(SecurityEventType.SERVICE_RESTARTED),
        title = title,
        description = description,
        packageName = packageName,
        timestampMillis = timestampMillis
    )
}
