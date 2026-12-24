package com.notexcuse.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.ListenableWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.notexcuse.app.core.Constants
import com.notexcuse.app.core.NotificationHelper
import com.notexcuse.app.core.TimeProvider
import com.notexcuse.app.domain.repository.NotExcuseRepository
import com.notexcuse.app.service.UsageMonitorForegroundService
import java.util.concurrent.TimeUnit

class MidnightResetWorker(
    appContext: Context,
    params: WorkerParameters,
    private val repository: NotExcuseRepository
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        return runCatching {
            repository.performMidnightResetIfNeeded()
            repository.refreshCurrentDate()
            WorkScheduler.scheduleNextMidnightReset(applicationContext)
            UsageMonitorForegroundService.startOrRefresh(applicationContext, Constants.ACTION_REFRESH_MONITOR)
            Result.success()
        }.getOrElse { Result.retry() }
    }
}

class FridayReminderWorker(
    appContext: Context,
    params: WorkerParameters,
    private val repository: NotExcuseRepository,
    private val notificationHelper: NotificationHelper,
    private val timeProvider: TimeProvider
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        return runCatching {
            val todayIso = timeProvider.currentDateIso()
            if (timeProvider.isFriday()) {
                val app = applicationContext as? com.notexcuse.app.NotExcuseApplication
                val snapshot = app?.container?.preferences?.getSnapshot()
                if (snapshot != null &&
                    snapshot.notificationsEnabled &&
                    snapshot.fridayReminderEnabled &&
                    snapshot.lastFridayReminderDateIso != todayIso &&
                    !snapshot.timeTamperDetected
                ) {
                    notificationHelper.postFridayReminder()
                    repository.markFridayReminderSent(todayIso)
                }
            }
            WorkScheduler.scheduleNextFridayReminder(applicationContext)
            Result.success()
        }.getOrElse { Result.retry() }
    }
}

class UsageHealthCheckWorker(
    appContext: Context,
    params: WorkerParameters,
    private val repository: NotExcuseRepository
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        return runCatching {
            repository.checkAndLogTimeTampering()
            repository.performMidnightResetIfNeeded()
            repository.tickActiveEmergencies()
            UsageMonitorForegroundService.startOrRefresh(applicationContext, Constants.ACTION_REFRESH_MONITOR)
            Result.success()
        }.getOrElse { Result.retry() }
    }
}

class NotExcuseWorkerFactory(
    private val repository: NotExcuseRepository,
    private val notificationHelper: NotificationHelper,
    private val timeProvider: TimeProvider
) : WorkerFactory() {
    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters
    ): ListenableWorker? = when (workerClassName) {
        MidnightResetWorker::class.java.name ->
            MidnightResetWorker(appContext, workerParameters, repository)
        FridayReminderWorker::class.java.name ->
            FridayReminderWorker(appContext, workerParameters, repository, notificationHelper, timeProvider)
        UsageHealthCheckWorker::class.java.name ->
            UsageHealthCheckWorker(appContext, workerParameters, repository)
        else -> null
    }
}

object WorkScheduler {
    private const val WORK_MIDNIGHT = "not_excuse_midnight_reset"
    private const val WORK_FRIDAY = "not_excuse_friday_reminder"
    private const val WORK_HEALTH = "not_excuse_health_check"

    fun scheduleAll(context: Context) {
        scheduleNextMidnightReset(context)
        scheduleNextFridayReminder(context)
        scheduleHealthCheck(context)
    }

    fun scheduleNextMidnightReset(context: Context) {
        val delayMs = com.notexcuse.app.core.SystemTimeProvider().millisUntilNextMidnight()
        val request = OneTimeWorkRequestBuilder<MidnightResetWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork(WORK_MIDNIGHT, ExistingWorkPolicy.REPLACE, request)
    }

    fun scheduleNextFridayReminder(context: Context) {
        val delayMs = com.notexcuse.app.core.SystemTimeProvider().millisUntilNextFridayMorning()
        val request = OneTimeWorkRequestBuilder<FridayReminderWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork(WORK_FRIDAY, ExistingWorkPolicy.REPLACE, request)
    }

    fun scheduleHealthCheck(context: Context) {
        val request = PeriodicWorkRequestBuilder<UsageHealthCheckWorker>(15, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(WORK_HEALTH, ExistingPeriodicWorkPolicy.KEEP, request)
    }
}
