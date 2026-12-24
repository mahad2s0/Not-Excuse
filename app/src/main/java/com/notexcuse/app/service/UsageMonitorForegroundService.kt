package com.notexcuse.app.service

import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import androidx.core.content.ContextCompat
import com.notexcuse.app.NotExcuseApplication
import com.notexcuse.app.core.Constants
import com.notexcuse.app.domain.model.AppStatus
import com.notexcuse.app.domain.model.SecurityEventType
import com.notexcuse.app.ui.blocker.BlockedAppActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class UsageMonitorForegroundService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var monitorJob: Job? = null
    private var lastTickElapsedMillis: Long = 0L
    private var lastTrackedPackage: String? = null
    private var fractionalMillisRemainder: Long = 0L
    private var tickCounter: Long = 0L
    private var lastKnownAccessibilityState: Boolean? = null
    private var lastKnownUsageAccessState: Boolean? = null
    private var lastBlockerLaunchElapsedMillis: Long = 0L

    companion object {
        private const val TICK_INTERVAL_MS = 1_000L
        private const val USAGE_EVENTS_WINDOW_MS = 60_000L
        private const val BLOCKER_DEBOUNCE_MS = 2_000L

        fun startOrRefresh(context: Context, action: String = Constants.ACTION_REFRESH_MONITOR) {
            val intent = Intent(context, UsageMonitorForegroundService::class.java).apply {
                this.action = action
            }
            runCatching {
                ContextCompat.startForegroundService(context, intent)
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        val app = applicationContext as NotExcuseApplication
        app.container.notificationHelper.createChannels()
        if (!startForegroundSafely("Monitoring your daily app limits")) {
            return
        }
        lastTickElapsedMillis = SystemClock.elapsedRealtime()
        startLoop()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val app = applicationContext as NotExcuseApplication
        when (intent?.action) {
            Constants.ACTION_MIDNIGHT_RESET -> {
                scope.launch { app.container.repository.performMidnightResetIfNeeded() }
            }
            Constants.ACTION_RECONCILE_STATE -> {
                scope.launch {
                    app.container.repository.checkAndLogTimeTampering()
                    app.container.repository.performMidnightResetIfNeeded()
                    app.container.repository.tickActiveEmergencies()
                }
            }
        }
        if (monitorJob?.isActive != true) {
            startLoop()
        }
        return START_STICKY
    }

    private fun startForegroundSafely(text: String): Boolean {
        val app = applicationContext as NotExcuseApplication
        val notification = app.container.notificationHelper.buildMonitorNotification(text)
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    Constants.NOTIFICATION_ID_MONITOR,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                startForeground(Constants.NOTIFICATION_ID_MONITOR, notification)
            }
        }.onFailure {
            stopSelf()
        }.isSuccess
    }

    private fun startLoop() {
        monitorJob?.cancel()
        monitorJob = scope.launch {
            val app = applicationContext as NotExcuseApplication
            val repo = app.container.repository
            val permissionChecker = app.container.permissionChecker
            val notificationHelper = app.container.notificationHelper

            while (isActive) {
                val nowElapsed = SystemClock.elapsedRealtime()
                val rawDeltaMs = (nowElapsed - lastTickElapsedMillis).coerceIn(0L, 5_000L)
                lastTickElapsedMillis = nowElapsed
                tickCounter++

                runCatching {
                    // Periodically verify permission health and clock tampering
                    if (tickCounter % 10L == 1L) {
                        val snapshot = permissionChecker.snapshot()
                        if (lastKnownAccessibilityState == true && !snapshot.accessibilityEnabled) {
                            repo.logSecurityEvent(
                                SecurityEventType.ACCESSIBILITY_DISABLED,
                                "Accessibility Disabled",
                                "Instant app blocking is paused until re-enabled."
                            )
                        }
                        if (lastKnownUsageAccessState == true && !snapshot.usageAccessGranted) {
                            repo.logSecurityEvent(
                                SecurityEventType.USAGE_ACCESS_REVOKED,
                                "Usage Access Revoked",
                                "Usage time tracking cannot read active apps."
                            )
                        }
                        lastKnownAccessibilityState = snapshot.accessibilityEnabled
                        lastKnownUsageAccessState = snapshot.usageAccessGranted

                        repo.checkAndLogTimeTampering()
                        repo.performMidnightResetIfNeeded()
                        repo.refreshCurrentDate()
                    }

                    // Always advance and checkpoint active emergency sessions even when screen is off
                    val expiredEmergencies = repo.tickActiveEmergencies()
                    val powerManager = getSystemService(PowerManager::class.java)
                    val isInteractive = powerManager?.isInteractive ?: true

                    val activePkg = if (isInteractive) {
                        resolveForegroundPackage()
                    } else {
                        null
                    }

                    // If an emergency just expired while that app is still open, lock immediately
                    if (expiredEmergencies.isNotEmpty() && activePkg != null) {
                        val expiredMatch = expiredEmergencies.firstOrNull { it.config.packageName == activePkg }
                        if (expiredMatch != null) {
                            launchBlockerIfAllowed(activePkg, nowElapsed)
                        }
                    }

                    if (isInteractive && activePkg != null && activePkg != packageName) {
                        val configured = repo.getControlledAppSnapshot(activePkg)
                        if (configured != null) {
                            when (configured.status) {
                                AppStatus.LOCKED -> {
                                    fractionalMillisRemainder = 0L
                                    launchBlockerIfAllowed(activePkg, nowElapsed)
                                }
                                AppStatus.EMERGENCY -> {
                                    // Emergency countdown runs independently via tickActiveEmergencies()
                                    fractionalMillisRemainder = 0L
                                }
                                AppStatus.ACTIVE, AppStatus.WARNING -> {
                                    if (activePkg == lastTrackedPackage) {
                                        fractionalMillisRemainder += rawDeltaMs
                                    } else {
                                        fractionalMillisRemainder = rawDeltaMs
                                    }
                                    val wholeSeconds = fractionalMillisRemainder / 1_000L
                                    if (wholeSeconds >= 1L) {
                                        fractionalMillisRemainder -= wholeSeconds * 1_000L
                                        val updated = repo.recordUsageIncrement(activePkg, wholeSeconds)
                                        if (updated?.status == AppStatus.LOCKED) {
                                            launchBlockerIfAllowed(activePkg, nowElapsed)
                                        }
                                    }
                                }
                            }
                        } else {
                            fractionalMillisRemainder = 0L
                        }
                    } else {
                        fractionalMillisRemainder = 0L
                    }
                    lastTrackedPackage = activePkg

                    if (tickCounter % 15L == 0L) {
                        val states = repo.getControlledAppsSnapshot()
                        val lockedCount = states.count { it.status == AppStatus.LOCKED }
                        val emergencyCount = states.count { it.status == AppStatus.EMERGENCY }
                        val summary = when {
                            states.isEmpty() -> "No apps configured yet. Open My Apps to start."
                            emergencyCount > 0 -> "$emergencyCount in emergency • $lockedCount locked"
                            lockedCount > 0 -> "Tracking ${states.size} apps • $lockedCount locked today"
                            else -> "Tracking ${states.size} apps • All within daily limits"
                        }
                        notificationHelper.updateMonitorNotification(summary)
                    }
                }

                delay(TICK_INTERVAL_MS)
            }
        }
    }

    private fun resolveForegroundPackage(): String? {
        // Prefer real-time Accessibility transition when connected
        if (AppBlockingAccessibilityService.isServiceConnected) {
            return AppBlockingAccessibilityService.currentForegroundPackage
        }

        // Fallback to UsageStatsManager UsageEvents over a 60s window
        val usm = getSystemService(UsageStatsManager::class.java) ?: return lastTrackedPackage
        val now = System.currentTimeMillis()
        val events = runCatching { usm.queryEvents(now - USAGE_EVENTS_WINDOW_MS, now) }.getOrNull()
            ?: return lastTrackedPackage

        val event = UsageEvents.Event()
        var latestResumed: String? = null
        var latestPaused: String? = null
        var latestResumedTime = 0L
        var latestPausedTime = 0L

        val resumedType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            UsageEvents.Event.ACTIVITY_RESUMED
        } else {
            @Suppress("DEPRECATION")
            UsageEvents.Event.MOVE_TO_FOREGROUND
        }
        val pausedType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            UsageEvents.Event.ACTIVITY_PAUSED
        } else {
            @Suppress("DEPRECATION")
            UsageEvents.Event.MOVE_TO_BACKGROUND
        }

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            when (event.eventType) {
                resumedType -> {
                    if (event.timeStamp >= latestResumedTime) {
                        latestResumedTime = event.timeStamp
                        latestResumed = event.packageName
                    }
                }
                pausedType -> {
                    if (event.timeStamp >= latestPausedTime) {
                        latestPausedTime = event.timeStamp
                        latestPaused = event.packageName
                    }
                }
            }
        }

        return when {
            latestResumed != null && latestResumedTime >= latestPausedTime -> {
                if (latestResumed == packageName) null else latestResumed
            }
            latestPaused != null && latestPaused == lastTrackedPackage && latestPausedTime > latestResumedTime -> {
                null
            }
            else -> lastTrackedPackage
        }
    }

    private fun launchBlockerIfAllowed(blockedPackage: String, nowElapsed: Long) {
        if (AppBlockingAccessibilityService.isBlockerVisible &&
            AppBlockingAccessibilityService.activeBlockedPackage == blockedPackage
        ) {
            return
        }
        if (nowElapsed - lastBlockerLaunchElapsedMillis < BLOCKER_DEBOUNCE_MS) {
            return
        }
        lastBlockerLaunchElapsedMillis = nowElapsed
        AppBlockingAccessibilityService.isBlockerVisible = true
        AppBlockingAccessibilityService.activeBlockedPackage = blockedPackage
        val intent = Intent(this, BlockedAppActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
            putExtra(Constants.EXTRA_BLOCKED_PACKAGE, blockedPackage)
        }
        runCatching { startActivity(intent) }
    }

    override fun onDestroy() {
        monitorJob?.cancel()
        scope.cancel()
        super.onDestroy()
    }
}
