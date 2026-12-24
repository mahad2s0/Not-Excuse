package com.notexcuse.app.di

import android.content.Context
import com.notexcuse.app.core.InstalledAppsProvider
import com.notexcuse.app.core.NotificationHelper
import com.notexcuse.app.core.PermissionChecker
import com.notexcuse.app.core.SystemTimeProvider
import com.notexcuse.app.core.TimeProvider
import com.notexcuse.app.data.local.db.NotExcuseDatabase
import com.notexcuse.app.data.preferences.PreferencesDataStore
import com.notexcuse.app.data.repository.NotExcuseRepositoryImpl
import com.notexcuse.app.domain.repository.NotExcuseRepository
import com.notexcuse.app.service.DevicePolicySuspensionHelper

class AppContainer(context: Context) {
    val timeProvider: TimeProvider = SystemTimeProvider()
    val notificationHelper: NotificationHelper = NotificationHelper(context)
    val permissionChecker: PermissionChecker = PermissionChecker(context)
    val installedAppsProvider: InstalledAppsProvider = InstalledAppsProvider(context)
    val suspensionHelper: DevicePolicySuspensionHelper = DevicePolicySuspensionHelper(context)
    val preferences: PreferencesDataStore = PreferencesDataStore(context)
    val database: NotExcuseDatabase = NotExcuseDatabase.create(context)
    val repository: NotExcuseRepository = NotExcuseRepositoryImpl(
        database = database,
        preferences = preferences,
        timeProvider = timeProvider,
        notificationHelper = notificationHelper,
        suspensionHelper = suspensionHelper
    )
}
