package com.notexcuse.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.notexcuse.app.data.local.entity.AppConfigurationEntity
import com.notexcuse.app.data.local.entity.DailyUsageEntity
import com.notexcuse.app.data.local.entity.EmergencySessionEntity
import com.notexcuse.app.data.local.entity.ModificationHistoryEntity
import com.notexcuse.app.data.local.entity.SecurityEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppConfigurationDao {
    @Query("SELECT * FROM app_configurations ORDER BY appName COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<AppConfigurationEntity>>

    @Query("SELECT * FROM app_configurations ORDER BY appName COLLATE NOCASE ASC")
    suspend fun getAll(): List<AppConfigurationEntity>

    @Query("SELECT * FROM app_configurations WHERE packageName = :packageName LIMIT 1")
    fun observeByPackage(packageName: String): Flow<AppConfigurationEntity?>

    @Query("SELECT * FROM app_configurations WHERE packageName = :packageName LIMIT 1")
    suspend fun getByPackage(packageName: String): AppConfigurationEntity?

    @Query("SELECT packageName FROM app_configurations")
    suspend fun getAllPackageNames(): List<String>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: AppConfigurationEntity)

    @Update
    suspend fun update(entity: AppConfigurationEntity)
}

@Dao
interface DailyUsageDao {
    @Query("SELECT * FROM daily_usage WHERE dateIso = :dateIso")
    fun observeByDate(dateIso: String): Flow<List<DailyUsageEntity>>

    @Query("SELECT * FROM daily_usage WHERE dateIso = :dateIso")
    suspend fun getByDate(dateIso: String): List<DailyUsageEntity>

    @Query("SELECT * FROM daily_usage WHERE dateIso = :dateIso AND packageName = :packageName LIMIT 1")
    fun observeForApp(dateIso: String, packageName: String): Flow<DailyUsageEntity?>

    @Query("SELECT * FROM daily_usage WHERE dateIso = :dateIso AND packageName = :packageName LIMIT 1")
    suspend fun getForApp(dateIso: String, packageName: String): DailyUsageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DailyUsageEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(entity: DailyUsageEntity)
}

@Dao
interface EmergencySessionDao {
    @Query("SELECT * FROM emergency_sessions WHERE dateIso = :dateIso")
    fun observeByDate(dateIso: String): Flow<List<EmergencySessionEntity>>

    @Query("SELECT * FROM emergency_sessions WHERE dateIso = :dateIso")
    suspend fun getByDate(dateIso: String): List<EmergencySessionEntity>

    @Query("SELECT * FROM emergency_sessions WHERE dateIso = :dateIso AND isActive = 1")
    suspend fun getActiveByDate(dateIso: String): List<EmergencySessionEntity>

    @Query("SELECT * FROM emergency_sessions WHERE dateIso = :dateIso AND packageName = :packageName LIMIT 1")
    fun observeForApp(dateIso: String, packageName: String): Flow<EmergencySessionEntity?>

    @Query("SELECT * FROM emergency_sessions WHERE dateIso = :dateIso AND packageName = :packageName LIMIT 1")
    suspend fun getForApp(dateIso: String, packageName: String): EmergencySessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: EmergencySessionEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(entity: EmergencySessionEntity)
}

@Dao
interface ModificationHistoryDao {
    @Query("SELECT * FROM modification_history ORDER BY timestampMillis DESC LIMIT 200")
    fun observeRecent(): Flow<List<ModificationHistoryEntity>>

    @Insert
    suspend fun insert(entity: ModificationHistoryEntity)
}

@Dao
interface SecurityEventDao {
    @Query("SELECT * FROM security_events ORDER BY timestampMillis DESC LIMIT 200")
    fun observeRecent(): Flow<List<SecurityEventEntity>>

    @Insert
    suspend fun insert(entity: SecurityEventEntity)
}
