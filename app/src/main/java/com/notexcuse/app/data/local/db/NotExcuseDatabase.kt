package com.notexcuse.app.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.notexcuse.app.data.local.dao.AppConfigurationDao
import com.notexcuse.app.data.local.dao.DailyUsageDao
import com.notexcuse.app.data.local.dao.EmergencySessionDao
import com.notexcuse.app.data.local.dao.ModificationHistoryDao
import com.notexcuse.app.data.local.dao.SecurityEventDao
import com.notexcuse.app.data.local.entity.AppConfigurationEntity
import com.notexcuse.app.data.local.entity.DailyUsageEntity
import com.notexcuse.app.data.local.entity.EmergencySessionEntity
import com.notexcuse.app.data.local.entity.ModificationHistoryEntity
import com.notexcuse.app.data.local.entity.SecurityEventEntity

@Database(
    entities = [
        AppConfigurationEntity::class,
        DailyUsageEntity::class,
        EmergencySessionEntity::class,
        ModificationHistoryEntity::class,
        SecurityEventEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NotExcuseDatabase : RoomDatabase() {
    abstract fun appConfigurationDao(): AppConfigurationDao
    abstract fun dailyUsageDao(): DailyUsageDao
    abstract fun emergencySessionDao(): EmergencySessionDao
    abstract fun modificationHistoryDao(): ModificationHistoryDao
    abstract fun securityEventDao(): SecurityEventDao

    companion object {
        const val DB_NAME = "not_excuse.db"

        fun create(context: Context): NotExcuseDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                NotExcuseDatabase::class.java,
                DB_NAME
            ).build()
        }
    }
}
