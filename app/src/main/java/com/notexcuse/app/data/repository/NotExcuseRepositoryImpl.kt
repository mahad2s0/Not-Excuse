package com.notexcuse.app.data.repository

import androidx.room.withTransaction
import com.notexcuse.app.core.Constants
import com.notexcuse.app.core.NotificationHelper
import com.notexcuse.app.core.TimeProvider
import com.notexcuse.app.data.local.db.NotExcuseDatabase
import com.notexcuse.app.data.local.entity.AppConfigurationEntity
import com.notexcuse.app.data.local.entity.DailyUsageEntity
import com.notexcuse.app.data.local.entity.EmergencySessionEntity
import com.notexcuse.app.data.local.entity.ModificationHistoryEntity
import com.notexcuse.app.data.local.entity.SecurityEventEntity
import com.notexcuse.app.data.preferences.PreferencesDataStore
import com.notexcuse.app.domain.model.ActionResult
import com.notexcuse.app.domain.model.ControlledAppState
import com.notexcuse.app.domain.model.ModificationRecord
import com.notexcuse.app.domain.model.ModificationType
import com.notexcuse.app.domain.model.SecurityEventType
import com.notexcuse.app.domain.model.SecurityLogRecord
import com.notexcuse.app.domain.model.UserPreferences
import com.notexcuse.app.domain.repository.NotExcuseRepository
import com.notexcuse.app.domain.rules.DomainRules
import com.notexcuse.app.service.DevicePolicySuspensionHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalCoroutinesApi::class)
class NotExcuseRepositoryImpl(
    private val database: NotExcuseDatabase,
    private val preferences: PreferencesDataStore,
    private val timeProvider: TimeProvider,
    private val notificationHelper: NotificationHelper,
    private val suspensionHelper: DevicePolicySuspensionHelper
) : NotExcuseRepository {

    private val configDao = database.appConfigurationDao()
    private val usageDao = database.dailyUsageDao()
    private val emergencyDao = database.emergencySessionDao()
    private val modificationDao = database.modificationHistoryDao()
    private val securityDao = database.securityEventDao()

    // Drives reactive midnight rollover so open screens switch immediately to the new date's rows.
    private val currentDateFlow = MutableStateFlow(timeProvider.currentDateIso())

    override suspend fun refreshCurrentDate() {
        val nowIso = timeProvider.currentDateIso()
        if (currentDateFlow.value != nowIso) {
            currentDateFlow.value = nowIso
        }
    }

    override fun observeControlledAppsToday(): Flow<List<ControlledAppState>> {
        return currentDateFlow.flatMapLatest { todayIso ->
            combine(
                configDao.observeAll(),
                usageDao.observeByDate(todayIso),
                emergencyDao.observeByDate(todayIso),
                preferences.preferencesFlow
            ) { configs, usages, emergencies, prefs ->
                val usageMap = usages.associateBy { it.packageName }
                val emergencyMap = emergencies.associateBy { it.packageName }
                val nowWall = timeProvider.nowWallClockMillis()
                val nowElapsed = timeProvider.nowElapsedRealtimeMillis()

                configs.map { configEntity ->
                    val config = configEntity.toDomain()
                    val usage = (usageMap[config.packageName] ?: defaultUsage(todayIso, configEntity)).toDomain()
                    val emergency = (emergencyMap[config.packageName] ?: defaultEmergency(todayIso, configEntity)).toDomain()
                    DomainRules.buildControlledAppState(
                        config = config,
                        usage = usage,
                        session = emergency,
                        todayIso = todayIso,
                        nowWallClockMillis = nowWall,
                        nowElapsedRealtimeMillis = nowElapsed,
                        timeTamperLocked = prefs.timeTamperDetected
                    )
                }
            }
        }
    }

    override fun observeControlledApp(packageName: String): Flow<ControlledAppState?> {
        return currentDateFlow.flatMapLatest { todayIso ->
            combine(
                configDao.observeByPackage(packageName),
                usageDao.observeForApp(todayIso, packageName),
                emergencyDao.observeForApp(todayIso, packageName),
                preferences.preferencesFlow
            ) { configEntity, usageEntity, emergencyEntity, prefs ->
                configEntity ?: return@combine null
                val usage = (usageEntity ?: defaultUsage(todayIso, configEntity)).toDomain()
                val emergency = (emergencyEntity ?: defaultEmergency(todayIso, configEntity)).toDomain()
                DomainRules.buildControlledAppState(
                    config = configEntity.toDomain(),
                    usage = usage,
                    session = emergency,
                    todayIso = todayIso,
                    nowWallClockMillis = timeProvider.nowWallClockMillis(),
                    nowElapsedRealtimeMillis = timeProvider.nowElapsedRealtimeMillis(),
                    timeTamperLocked = prefs.timeTamperDetected
                )
            }
        }
    }

    override fun observeModificationHistory(): Flow<List<ModificationRecord>> {
        return modificationDao.observeRecent().map { list -> list.map { it.toDomain() } }
    }

    override fun observeSecurityLogs(): Flow<List<SecurityLogRecord>> {
        return securityDao.observeRecent().map { list -> list.map { it.toDomain() } }
    }

    override fun observePreferences(): Flow<UserPreferences> = preferences.preferencesFlow

    override suspend fun getControlledAppSnapshot(packageName: String): ControlledAppState? {
        refreshCurrentDate()
        val todayIso = currentDateFlow.value
        val configEntity = configDao.getByPackage(packageName) ?: return null
        val usage = (usageDao.getForApp(todayIso, packageName) ?: defaultUsage(todayIso, configEntity)).toDomain()
        val emergency = (emergencyDao.getForApp(todayIso, packageName) ?: defaultEmergency(todayIso, configEntity)).toDomain()
        val prefs = preferences.getSnapshot()
        return DomainRules.buildControlledAppState(
            config = configEntity.toDomain(),
            usage = usage,
            session = emergency,
            todayIso = todayIso,
            nowWallClockMillis = timeProvider.nowWallClockMillis(),
            nowElapsedRealtimeMillis = timeProvider.nowElapsedRealtimeMillis(),
            timeTamperLocked = prefs.timeTamperDetected
        )
    }

    override suspend fun getControlledAppsSnapshot(): List<ControlledAppState> {
        refreshCurrentDate()
        val todayIso = currentDateFlow.value
        val configs = configDao.getAll()
        val usageMap = usageDao.getByDate(todayIso).associateBy { it.packageName }
        val emergencyMap = emergencyDao.getByDate(todayIso).associateBy { it.packageName }
        val prefs = preferences.getSnapshot()
        val nowWall = timeProvider.nowWallClockMillis()
        val nowElapsed = timeProvider.nowElapsedRealtimeMillis()
        return configs.map { configEntity ->
            val usage = (usageMap[configEntity.packageName] ?: defaultUsage(todayIso, configEntity)).toDomain()
            val emergency = (emergencyMap[configEntity.packageName] ?: defaultEmergency(todayIso, configEntity)).toDomain()
            DomainRules.buildControlledAppState(
                config = configEntity.toDomain(),
                usage = usage,
                session = emergency,
                todayIso = todayIso,
                nowWallClockMillis = nowWall,
                nowElapsedRealtimeMillis = nowElapsed,
                timeTamperLocked = prefs.timeTamperDetected
            )
        }
    }

    override suspend fun getConfiguredPackageNames(): Set<String> {
        return configDao.getAllPackageNames().toSet()
    }

    override suspend fun getLockedPackageNames(): Set<String> {
        return getControlledAppsSnapshot()
            .filter { it.status == com.notexcuse.app.domain.model.AppStatus.LOCKED }
            .map { it.config.packageName }
            .toSet()
    }

    override suspend fun configureNewApp(
        packageName: String,
        appName: String,
        dailyLimitMinutes: Int,
        emergencyDurationMinutes: Int
    ): ActionResult {
        if (!DomainRules.isValidDailyLimitMinutes(dailyLimitMinutes)) {
            return ActionResult.Error("Daily limit must be between 1 and 1440 minutes.")
        }
        if (!DomainRules.isValidEmergencyDurationMinutes(emergencyDurationMinutes)) {
            return ActionResult.Error(
                "Emergency duration must be between ${Constants.MIN_EMERGENCY_MINUTES} and ${Constants.MAX_EMERGENCY_MINUTES} minutes."
            )
        }
        refreshCurrentDate()
        val todayIso = currentDateFlow.value
        val nowWall = timeProvider.nowWallClockMillis()

        return runCatching {
            database.withTransaction {
                if (configDao.getByPackage(packageName) != null) {
                    throw IllegalStateException("This app is already configured. Limits can only be changed on Fridays.")
                }
                val config = AppConfigurationEntity(
                    packageName = packageName,
                    appName = appName,
                    dailyLimitMinutes = dailyLimitMinutes,
                    emergencyDurationMinutes = emergencyDurationMinutes,
                    createdAtMillis = nowWall,
                    lastFridayModifiedDateIso = null
                )
                configDao.insert(config)
                usageDao.upsert(defaultUsage(todayIso, config, nowWall))
                emergencyDao.upsert(defaultEmergency(todayIso, config))
                modificationDao.insert(
                    ModificationHistoryEntity(
                        packageName = packageName,
                        appName = appName,
                        type = ModificationType.INITIAL_SETUP.name,
                        previousLimitMinutes = null,
                        newLimitMinutes = dailyLimitMinutes,
                        emergencyDurationMinutes = emergencyDurationMinutes,
                        dateIso = todayIso,
                        timestampMillis = nowWall,
                        notes = "Permanent daily limit and ${emergencyDurationMinutes}m emergency duration set."
                    )
                )
            }
            ActionResult.Success("$appName added with a ${dailyLimitMinutes}m daily limit.")
        }.getOrElse { ActionResult.Error(it.message ?: "Failed to save app configuration.") }
    }

    override suspend fun modifyDailyLimitOnFriday(
        packageName: String,
        newDailyLimitMinutes: Int
    ): ActionResult {
        if (!DomainRules.isValidDailyLimitMinutes(newDailyLimitMinutes)) {
            return ActionResult.Error("Daily limit must be between 1 and 1440 minutes.")
        }
        refreshCurrentDate()
        val tampered = checkAndLogTimeTampering()
        val prefs = preferences.getSnapshot()
        if (tampered || prefs.timeTamperDetected) {
            logSecurityEvent(
                type = SecurityEventType.FRIDAY_CHANGE_BLOCKED_TAMPER,
                title = "Friday Change Blocked",
                description = "Clock tampering detected. Re-sync automatic time in Security before modifying limits.",
                packageName = packageName
            )
            return ActionResult.Error(
                "Clock change detected. Re-sync device time in Security before changing limits."
            )
        }

        val todayIso = currentDateFlow.value
        val nowWall = timeProvider.nowWallClockMillis()

        return runCatching {
            database.withTransaction {
                val existing = configDao.getByPackage(packageName)
                    ?: throw IllegalStateException("App configuration not found.")
                if (!DomainRules.canModifyDailyLimit(existing.toDomain(), todayIso, false)) {
                    val msg = if (!DomainRules.isFriday(todayIso)) {
                        "Daily limits can only be modified on Fridays."
                    } else {
                        "You already used this week's Friday change for ${existing.appName}."
                    }
                    throw IllegalStateException(msg)
                }

                val updatedConfig = existing.copy(
                    dailyLimitMinutes = newDailyLimitMinutes,
                    lastFridayModifiedDateIso = todayIso
                )
                configDao.update(updatedConfig)

                val usage = usageDao.getForApp(todayIso, packageName) ?: defaultUsage(todayIso, updatedConfig, nowWall)
                val newLimitSeconds = newDailyLimitMinutes.toLong() * 60L
                val stillLocked = usage.usedSeconds >= newLimitSeconds
                usageDao.upsert(
                    usage.copy(
                        dailyLimitSeconds = newLimitSeconds,
                        isLocked = stillLocked,
                        lastUpdatedMillis = nowWall
                    )
                )

                modificationDao.insert(
                    ModificationHistoryEntity(
                        packageName = packageName,
                        appName = existing.appName,
                        type = ModificationType.FRIDAY_LIMIT_CHANGE.name,
                        previousLimitMinutes = existing.dailyLimitMinutes,
                        newLimitMinutes = newDailyLimitMinutes,
                        emergencyDurationMinutes = existing.emergencyDurationMinutes,
                        dateIso = todayIso,
                        timestampMillis = nowWall,
                        notes = "Updated daily limit on Friday (${existing.dailyLimitMinutes}m → ${newDailyLimitMinutes}m). Emergency duration remains permanent."
                    )
                )

                if (!stillLocked && prefs.deviceOwnerSuspensionEnabled) {
                    suspensionHelper.setPackageSuspended(packageName, false)
                }
            }
            ActionResult.Success("Daily limit updated to ${newDailyLimitMinutes}m. Locked until next Friday.")
        }.getOrElse { ActionResult.Error(it.message ?: "Could not update daily limit.") }
    }

    override suspend fun activateEmergency(packageName: String): ActionResult {
        refreshCurrentDate()
        val todayIso = currentDateFlow.value
        val nowWall = timeProvider.nowWallClockMillis()
        val nowElapsed = timeProvider.nowElapsedRealtimeMillis()
        val prefs = preferences.getSnapshot()

        return runCatching {
            var appLabel = packageName
            var durationMinutes = Constants.MIN_EMERGENCY_MINUTES

            database.withTransaction {
                val config = configDao.getByPackage(packageName)
                    ?: throw IllegalStateException("App configuration not found.")
                appLabel = config.appName
                durationMinutes = config.emergencyDurationMinutes

                val usage = usageDao.getForApp(todayIso, packageName) ?: defaultUsage(todayIso, config, nowWall)
                val session = emergencyDao.getForApp(todayIso, packageName) ?: defaultEmergency(todayIso, config)

                if (!DomainRules.canActivateEmergency(usage.toDomain(), session.toDomain())) {
                    val msg = when {
                        session.isActive -> "Emergency access is already active for $appLabel."
                        session.isUsed -> "Emergency access was already used today for $appLabel."
                        else -> "Emergency access is available only after today's normal limit is exhausted."
                    }
                    throw IllegalStateException(msg)
                }

                emergencyDao.upsert(
                    session.copy(
                        isUsed = true,
                        isActive = true,
                        durationSeconds = config.emergencyDurationMinutes.toLong() * 60L,
                        startedAtWallClockMillis = nowWall,
                        startedAtElapsedRealtimeMillis = nowElapsed,
                        accumulatedElapsedSeconds = 0L,
                        lastCheckpointWallClockMillis = nowWall,
                        warningSent = false
                    )
                )

                modificationDao.insert(
                    ModificationHistoryEntity(
                        packageName = packageName,
                        appName = appLabel,
                        type = ModificationType.EMERGENCY_ACTIVATED.name,
                        previousLimitMinutes = null,
                        newLimitMinutes = null,
                        emergencyDurationMinutes = durationMinutes,
                        dateIso = todayIso,
                        timestampMillis = nowWall,
                        notes = "One-time ${durationMinutes}m emergency access started."
                    )
                )

                securityDao.insert(
                    SecurityEventEntity(
                        type = SecurityEventType.EMERGENCY_STARTED.name,
                        title = "Emergency Started: $appLabel",
                        description = "Granted one-time ${durationMinutes}m emergency access.",
                        packageName = packageName,
                        timestampMillis = nowWall
                    )
                )
            }

            if (prefs.deviceOwnerSuspensionEnabled) {
                suspensionHelper.setPackageSuspended(packageName, false)
            }

            ActionResult.Success("Emergency access started for $durationMinutes minutes.")
        }.getOrElse { ActionResult.Error(it.message ?: "Unable to start emergency access.") }
    }

    override suspend fun recordUsageIncrement(packageName: String, deltaSeconds: Long): ControlledAppState? {
        if (deltaSeconds <= 0L) return null
        val safeDelta = deltaSeconds.coerceAtMost(Constants.MAX_USAGE_INCREMENT_PER_TICK_SECONDS)
        refreshCurrentDate()
        val todayIso = currentDateFlow.value
        val nowWall = timeProvider.nowWallClockMillis()
        val nowElapsed = timeProvider.nowElapsedRealtimeMillis()
        val prefs = preferences.getSnapshot()

        var lockedNow = false
        var appNameForNotify = packageName

        val state = database.withTransaction {
            val config = configDao.getByPackage(packageName) ?: return@withTransaction null
            appNameForNotify = config.appName
            val usage = usageDao.getForApp(todayIso, packageName) ?: defaultUsage(todayIso, config, nowWall)
            val session = emergencyDao.getForApp(todayIso, packageName) ?: defaultEmergency(todayIso, config)

            // Do not double-count usage while an emergency session is running.
            if (session.isActive) {
                return@withTransaction DomainRules.buildControlledAppState(
                    config = config.toDomain(),
                    usage = usage.toDomain(),
                    session = session.toDomain(),
                    todayIso = todayIso,
                    nowWallClockMillis = nowWall,
                    nowElapsedRealtimeMillis = nowElapsed,
                    timeTamperLocked = prefs.timeTamperDetected
                )
            }

            val updatedUsed = (usage.usedSeconds + safeDelta).coerceAtLeast(0L)
            val shouldLock = updatedUsed >= usage.dailyLimitSeconds
            if (shouldLock && !usage.isLocked) {
                lockedNow = true
                securityDao.insert(
                    SecurityEventEntity(
                        type = SecurityEventType.LIMIT_LOCKED.name,
                        title = "Daily Limit Reached: ${config.appName}",
                        description = "Locked after reaching ${config.dailyLimitMinutes}m daily limit.",
                        packageName = packageName,
                        timestampMillis = nowWall
                    )
                )
            }

            val updatedUsage = usage.copy(
                usedSeconds = updatedUsed,
                isLocked = shouldLock,
                lastUpdatedMillis = nowWall
            )
            usageDao.upsert(updatedUsage)

            DomainRules.buildControlledAppState(
                config = config.toDomain(),
                usage = updatedUsage.toDomain(),
                session = session.toDomain(),
                todayIso = todayIso,
                nowWallClockMillis = nowWall,
                nowElapsedRealtimeMillis = nowElapsed,
                timeTamperLocked = prefs.timeTamperDetected
            )
        }

        if (lockedNow) {
            if (prefs.notificationsEnabled) {
                notificationHelper.postAppLocked(
                    appNameForNotify,
                    "Daily limit exhausted. Emergency access may be used once if needed."
                )
            }
            if (prefs.deviceOwnerSuspensionEnabled) {
                val suspended = suspensionHelper.setPackageSuspended(packageName, true)
                if (suspended) {
                    logSecurityEvent(
                        SecurityEventType.DEVICE_OWNER_SUSPENDED,
                        "App Suspended (Device Owner)",
                        "$appNameForNotify suspended by DevicePolicyManager.",
                        packageName
                    )
                }
            }
        }

        return state
    }

    override suspend fun tickActiveEmergencies(): List<ControlledAppState> {
        refreshCurrentDate()
        val todayIso = currentDateFlow.value
        val nowWall = timeProvider.nowWallClockMillis()
        val nowElapsed = timeProvider.nowElapsedRealtimeMillis()
        val prefs = preferences.getSnapshot()
        val activeSessions = emergencyDao.getActiveByDate(todayIso)
        if (activeSessions.isEmpty()) return emptyList()

        val expiredStates = mutableListOf<ControlledAppState>()

        for (sessionEntity in activeSessions) {
            val config = configDao.getByPackage(sessionEntity.packageName) ?: continue
            val usage = usageDao.getForApp(todayIso, sessionEntity.packageName) ?: defaultUsage(todayIso, config, nowWall)
            val elapsedSeconds = DomainRules.calculateEmergencyElapsedSeconds(
                session = sessionEntity.toDomain(),
                nowWallClockMillis = nowWall,
                nowElapsedRealtimeMillis = nowElapsed
            )

            val shouldWarn = DomainRules.shouldTriggerEmergencyWarning(sessionEntity.toDomain(), elapsedSeconds)
            val expired = DomainRules.isEmergencyExpired(sessionEntity.toDomain(), elapsedSeconds)

            if (expired) {
                emergencyDao.upsert(
                    sessionEntity.copy(
                        isActive = false,
                        isUsed = true,
                        accumulatedElapsedSeconds = sessionEntity.durationSeconds,
                        lastCheckpointWallClockMillis = nowWall,
                        warningSent = sessionEntity.warningSent
                    )
                )
                usageDao.upsert(usage.copy(isLocked = true, lastUpdatedMillis = nowWall))
                securityDao.insert(
                    SecurityEventEntity(
                        type = SecurityEventType.EMERGENCY_EXPIRED.name,
                        title = "Emergency Expired: ${config.appName}",
                        description = "One-time emergency access ended. App re-locked until midnight.",
                        packageName = config.packageName,
                        timestampMillis = nowWall
                    )
                )
                if (prefs.notificationsEnabled) {
                    notificationHelper.postAppLocked(
                        config.appName,
                        "Emergency access ended. Locked until midnight."
                    )
                }
                if (prefs.deviceOwnerSuspensionEnabled) {
                    suspensionHelper.setPackageSuspended(config.packageName, true)
                }
                expiredStates.add(
                    DomainRules.buildControlledAppState(
                        config = config.toDomain(),
                        usage = usage.copy(isLocked = true).toDomain(),
                        session = sessionEntity.copy(
                            isActive = false,
                            isUsed = true,
                            accumulatedElapsedSeconds = sessionEntity.durationSeconds,
                            lastCheckpointWallClockMillis = nowWall
                        ).toDomain(),
                        todayIso = todayIso,
                        nowWallClockMillis = nowWall,
                        nowElapsedRealtimeMillis = nowElapsed,
                        timeTamperLocked = prefs.timeTamperDetected
                    )
                )
            } else {
                // Persist monotonic checkpoint periodically so reboot + wall-clock rollback cannot extend time.
                val shouldCheckpoint = elapsedSeconds > sessionEntity.accumulatedElapsedSeconds &&
                    (elapsedSeconds - sessionEntity.accumulatedElapsedSeconds >= 5L || shouldWarn)
                if (shouldWarn || shouldCheckpoint) {
                    emergencyDao.upsert(
                        sessionEntity.copy(
                            accumulatedElapsedSeconds = elapsedSeconds,
                            lastCheckpointWallClockMillis = nowWall,
                            warningSent = sessionEntity.warningSent || shouldWarn
                        )
                    )
                }
                if (shouldWarn) {
                    val remaining = (sessionEntity.durationSeconds - elapsedSeconds).coerceAtLeast(0L)
                    securityDao.insert(
                        SecurityEventEntity(
                            type = SecurityEventType.EMERGENCY_WARNING.name,
                            title = "5-Minute Warning: ${config.appName}",
                            description = Constants.EMERGENCY_WARNING_MESSAGE,
                            packageName = config.packageName,
                            timestampMillis = nowWall
                        )
                    )
                    if (prefs.notificationsEnabled) {
                        notificationHelper.postEmergencyWarning(
                            config.appName,
                            com.notexcuse.app.core.Formatters.formatDurationCompact(remaining)
                        )
                    }
                }
            }
        }

        return expiredStates
    }

    override suspend fun performMidnightResetIfNeeded(forceReason: String?): Boolean {
        val prefs = preferences.getSnapshot()
        val nowIso = timeProvider.currentDateIso()
        val shouldReset = forceReason != null ||
            DomainRules.shouldPerformMidnightReset(prefs.lastMidnightResetDateIso, nowIso)
        if (!shouldReset) return false

        // Guard against date-rollback or forward-jump tamper resets.
        val tampered = DomainRules.detectTimeTampering(
            lastTrustedWallMillis = prefs.lastTrustedWallClockMillis,
            lastTrustedElapsedMillis = prefs.lastTrustedElapsedRealtimeMillis,
            lastTrustedDateIso = prefs.lastTrustedDateIso,
            lastTrustedZoneId = prefs.lastTrustedZoneId,
            nowWallMillis = timeProvider.nowWallClockMillis(),
            nowElapsedMillis = timeProvider.nowElapsedRealtimeMillis(),
            nowDateIso = nowIso,
            nowZoneId = timeProvider.currentZoneId().id
        )
        if (tampered.tampered && forceReason == null) {
            preferences.markTimeTamperDetected(tampered.reason)
            logSecurityEvent(
                type = tampered.eventType ?: SecurityEventType.TIME_TAMPERING,
                title = "Midnight Reset Held",
                description = "${tampered.reason} Daily counters were not cleared."
            )
            return false
        }

        val nowWall = timeProvider.nowWallClockMillis()
        val configs = configDao.getAll()
        database.withTransaction {
            for (config in configs) {
                usageDao.insertIgnore(defaultUsage(nowIso, config, nowWall))
                emergencyDao.insertIgnore(defaultEmergency(nowIso, config))
            }
            if (configs.isNotEmpty()) {
                securityDao.insert(
                    SecurityEventEntity(
                        type = SecurityEventType.MIDNIGHT_RESET.name,
                        title = "Midnight Reset Complete",
                        description = forceReason
                            ?: "Reset daily usage and emergency availability for ${configs.size} apps. Saved limits preserved.",
                        packageName = null,
                        timestampMillis = nowWall
                    )
                )
            }
        }

        if (prefs.deviceOwnerSuspensionEnabled) {
            configs.forEach { suspensionHelper.setPackageSuspended(it.packageName, false) }
        }

        preferences.setLastMidnightResetDate(nowIso)
        currentDateFlow.value = nowIso
        return true
    }

    override suspend fun checkAndLogTimeTampering(): Boolean {
        val prefs = preferences.getSnapshot()
        val nowWall = timeProvider.nowWallClockMillis()
        val nowElapsed = timeProvider.nowElapsedRealtimeMillis()
        val nowDate = timeProvider.currentDateIso()
        val nowZone = timeProvider.currentZoneId().id

        if (prefs.lastTrustedWallClockMillis <= 0L || prefs.lastTrustedDateIso.isBlank()) {
            preferences.saveTrustedClockAnchor(nowWall, nowElapsed, nowDate, nowZone)
            return false
        }

        val check = DomainRules.detectTimeTampering(
            lastTrustedWallMillis = prefs.lastTrustedWallClockMillis,
            lastTrustedElapsedMillis = prefs.lastTrustedElapsedRealtimeMillis,
            lastTrustedDateIso = prefs.lastTrustedDateIso,
            lastTrustedZoneId = prefs.lastTrustedZoneId,
            nowWallMillis = nowWall,
            nowElapsedMillis = nowElapsed,
            nowDateIso = nowDate,
            nowZoneId = nowZone
        )

        if (check.tampered) {
            // CRITICAL FIX: Do NOT overwrite the trusted anchor when tampering is detected!
            // Preserve the original trusted anchor so jumping forward to Friday or rolling back
            // cannot silently erase tamper state on the next check.
            if (!prefs.timeTamperDetected || prefs.timeTamperReason != check.reason) {
                preferences.markTimeTamperDetected(check.reason)
                logSecurityEvent(
                    type = check.eventType ?: SecurityEventType.TIME_TAMPERING,
                    title = "Clock Change Detected",
                    description = check.reason
                )
                if (prefs.tamperWarningEnabled && prefs.notificationsEnabled) {
                    notificationHelper.postSecurityAlert("Clock Change Detected", check.reason)
                }
            }
            return true
        }

        if (!prefs.timeTamperDetected) {
            preferences.saveTrustedClockAnchor(nowWall, nowElapsed, nowDate, nowZone)
        }
        return prefs.timeTamperDetected
    }

    override suspend fun acknowledgeAndResyncClockAnchor() {
        val nowWall = timeProvider.nowWallClockMillis()
        val nowElapsed = timeProvider.nowElapsedRealtimeMillis()
        val nowDate = timeProvider.currentDateIso()
        val nowZone = timeProvider.currentZoneId().id
        preferences.saveTrustedClockAnchor(nowWall, nowElapsed, nowDate, nowZone)
        currentDateFlow.value = nowDate
        logSecurityEvent(
            type = SecurityEventType.SERVICE_RESTARTED,
            title = "Clock Anchor Resynchronized",
            description = "Trusted clock baseline updated to $nowDate ($nowZone)."
        )
    }

    override suspend fun logSecurityEvent(
        type: SecurityEventType,
        title: String,
        description: String,
        packageName: String?
    ) {
        securityDao.insert(
            SecurityEventEntity(
                type = type.name,
                title = title,
                description = description,
                packageName = packageName,
                timestampMillis = timeProvider.nowWallClockMillis()
            )
        )
    }

    override suspend fun updateNotificationsEnabled(enabled: Boolean) =
        preferences.setNotificationsEnabled(enabled)

    override suspend fun updateFridayReminderEnabled(enabled: Boolean) =
        preferences.setFridayReminderEnabled(enabled)

    override suspend fun updateStrictLockScreenEnabled(enabled: Boolean) =
        preferences.setStrictLockScreenEnabled(enabled)

    override suspend fun updateTamperWarningEnabled(enabled: Boolean) =
        preferences.setTamperWarningEnabled(enabled)

    override suspend fun updateDeviceOwnerSuspensionEnabled(enabled: Boolean) =
        preferences.setDeviceOwnerSuspensionEnabled(enabled)

    override suspend fun acceptAccessibilityDisclosure() =
        preferences.setAccessibilityDisclosureAccepted(true)

    override suspend fun updateLanguageCode(code: String) =
        preferences.setLanguageCode(code)

    override suspend fun markFridayReminderSent(dateIso: String) =
        preferences.setLastFridayReminderDate(dateIso)

    private fun defaultUsage(
        dateIso: String,
        config: AppConfigurationEntity,
        nowWall: Long = timeProvider.nowWallClockMillis()
    ): DailyUsageEntity = DailyUsageEntity(
        dateIso = dateIso,
        packageName = config.packageName,
        usedSeconds = 0L,
        dailyLimitSeconds = config.dailyLimitMinutes.toLong() * 60L,
        isLocked = false,
        lastUpdatedMillis = nowWall
    )

    private fun defaultEmergency(
        dateIso: String,
        config: AppConfigurationEntity
    ): EmergencySessionEntity = EmergencySessionEntity(
        dateIso = dateIso,
        packageName = config.packageName,
        isUsed = false,
        isActive = false,
        durationSeconds = config.emergencyDurationMinutes.toLong() * 60L,
        startedAtWallClockMillis = 0L,
        startedAtElapsedRealtimeMillis = 0L,
        accumulatedElapsedSeconds = 0L,
        lastCheckpointWallClockMillis = 0L,
        warningSent = false
    )
}
