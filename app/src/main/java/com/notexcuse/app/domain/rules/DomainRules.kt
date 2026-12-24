package com.notexcuse.app.domain.rules

import com.notexcuse.app.core.Constants
import com.notexcuse.app.domain.model.AppConfiguration
import com.notexcuse.app.domain.model.AppStatus
import com.notexcuse.app.domain.model.ControlledAppState
import com.notexcuse.app.domain.model.DailyUsage
import com.notexcuse.app.domain.model.EmergencySession
import com.notexcuse.app.domain.model.SecurityEventType
import com.notexcuse.app.domain.model.TimeTamperCheckResult
import java.time.DayOfWeek
import java.time.LocalDate

object DomainRules {

    fun isValidDailyLimitMinutes(minutes: Int): Boolean = minutes in 1..1440

    fun isValidEmergencyDurationMinutes(minutes: Int): Boolean =
        minutes in Constants.MIN_EMERGENCY_MINUTES..Constants.MAX_EMERGENCY_MINUTES

    fun isFriday(dateIso: String): Boolean {
        return runCatching { LocalDate.parse(dateIso).dayOfWeek == DayOfWeek.FRIDAY }
            .getOrDefault(false)
    }

    /**
     * Users can edit an app's daily limit ONLY on Friday, ONLY once per app per Friday,
     * and NOT while a clock-tampering lockout is active.
     */
    fun canModifyDailyLimit(
        config: AppConfiguration,
        todayIso: String,
        timeTamperLocked: Boolean = false
    ): Boolean {
        if (timeTamperLocked) return false
        if (!isFriday(todayIso)) return false
        return config.lastFridayModifiedDateIso != todayIso
    }

    /**
     * Emergency access can be activated ONLY once per app per day, strictly after
     * the normal daily limit is exhausted/locked.
     */
    fun canActivateEmergency(
        usage: DailyUsage,
        session: EmergencySession
    ): Boolean {
        val normalLimitExhausted = usage.isLocked || usage.remainingSeconds <= 0L
        return normalLimitExhausted && !session.isUsed && !session.isActive
    }

    /**
     * Computes monotonic emergency elapsed seconds, surviving process death, reboot,
     * and preventing wall-clock rollback from extending an active session.
     *
     * Strategy:
     * - Same boot (nowElapsed >= startedElapsed): use monotonic elapsedRealtime delta.
     * - After reboot (nowElapsed < startedElapsed): advance from persisted accumulatedElapsedSeconds
     *   plus non-negative delta since lastCheckpointWallClockMillis (or startedAtWallClockMillis).
     * - Never allow elapsed seconds to go backwards below accumulatedElapsedSeconds.
     */
    fun calculateEmergencyElapsedSeconds(
        session: EmergencySession,
        nowWallClockMillis: Long,
        nowElapsedRealtimeMillis: Long
    ): Long {
        if (!session.isActive) return 0L
        val monotonicAvailable = session.startedAtElapsedRealtimeMillis > 0L &&
            nowElapsedRealtimeMillis >= session.startedAtElapsedRealtimeMillis

        val candidateMillis = if (monotonicAvailable) {
            nowElapsedRealtimeMillis - session.startedAtElapsedRealtimeMillis
        } else {
            val checkpoint = if (session.lastCheckpointWallClockMillis > 0L) {
                session.lastCheckpointWallClockMillis
            } else {
                session.startedAtWallClockMillis
            }
            val sinceCheckpoint = (nowWallClockMillis - checkpoint).coerceAtLeast(0L)
            (session.accumulatedElapsedSeconds * 1000L) + sinceCheckpoint
        }

        val elapsedSeconds = (candidateMillis / 1000L).coerceAtLeast(session.accumulatedElapsedSeconds)
        return elapsedSeconds.coerceAtMost(session.durationSeconds)
    }

    fun calculateEmergencyRemainingSeconds(
        session: EmergencySession,
        nowWallClockMillis: Long,
        nowElapsedRealtimeMillis: Long
    ): Long {
        if (!session.isActive) return 0L
        val elapsed = calculateEmergencyElapsedSeconds(session, nowWallClockMillis, nowElapsedRealtimeMillis)
        return (session.durationSeconds - elapsed).coerceAtLeast(0L)
    }

    /**
     * CRITICAL RULE:
     * - If selected emergency duration == 5 minutes (300s): DO NOT show the 5-minute warning.
     * - If selected emergency duration > 5 minutes (301..900s): show warning at elapsed >= 300s.
     */
    fun shouldTriggerEmergencyWarning(
        session: EmergencySession,
        elapsedSeconds: Long
    ): Boolean {
        if (!session.isActive || session.warningSent) return false
        if (session.durationSeconds <= Constants.EMERGENCY_WARNING_THRESHOLD_SECONDS) return false
        return elapsedSeconds >= Constants.EMERGENCY_WARNING_THRESHOLD_SECONDS &&
            elapsedSeconds < session.durationSeconds
    }

    fun isEmergencyExpired(
        session: EmergencySession,
        elapsedSeconds: Long
    ): Boolean {
        if (!session.isActive) return false
        return elapsedSeconds >= session.durationSeconds
    }

    fun evaluateAppStatus(
        usage: DailyUsage,
        session: EmergencySession,
        nowWallClockMillis: Long,
        nowElapsedRealtimeMillis: Long
    ): AppStatus {
        val emergencyElapsed = calculateEmergencyElapsedSeconds(
            session, nowWallClockMillis, nowElapsedRealtimeMillis
        )
        if (session.isActive && !isEmergencyExpired(session, emergencyElapsed)) {
            return AppStatus.EMERGENCY
        }
        if (usage.isLocked || usage.remainingSeconds <= 0L) {
            return AppStatus.LOCKED
        }
        val warningThreshold = (usage.dailyLimitSeconds * 0.20).toLong().coerceAtLeast(60L)
        return if (usage.remainingSeconds <= warningThreshold) AppStatus.WARNING else AppStatus.ACTIVE
    }

    fun shouldBlockApp(
        usage: DailyUsage,
        session: EmergencySession,
        nowWallClockMillis: Long,
        nowElapsedRealtimeMillis: Long
    ): Boolean {
        val status = evaluateAppStatus(usage, session, nowWallClockMillis, nowElapsedRealtimeMillis)
        return status == AppStatus.LOCKED
    }

    fun buildControlledAppState(
        config: AppConfiguration,
        usage: DailyUsage,
        session: EmergencySession,
        todayIso: String,
        nowWallClockMillis: Long,
        nowElapsedRealtimeMillis: Long,
        timeTamperLocked: Boolean = false
    ): ControlledAppState {
        val emergencyElapsed = calculateEmergencyElapsedSeconds(
            session, nowWallClockMillis, nowElapsedRealtimeMillis
        )
        val emergencyRemaining = if (session.isActive) {
            (session.durationSeconds - emergencyElapsed).coerceAtLeast(0L)
        } else 0L
        val status = evaluateAppStatus(usage, session, nowWallClockMillis, nowElapsedRealtimeMillis)
        return ControlledAppState(
            config = config,
            usage = usage,
            emergency = session,
            status = status,
            emergencyRemainingSeconds = emergencyRemaining,
            emergencyElapsedSeconds = emergencyElapsed,
            canActivateEmergency = canActivateEmergency(usage, session),
            canModifyToday = canModifyDailyLimit(config, todayIso, timeTamperLocked)
        )
    }

    /**
     * Detects suspicious clock changes, date rollback, timezone changes, or large forward jumps
     * (e.g., jumping forward to Friday) relative to the last trusted monotonic + wall-clock anchor.
     */
    fun detectTimeTampering(
        lastTrustedWallMillis: Long,
        lastTrustedElapsedMillis: Long,
        lastTrustedDateIso: String,
        lastTrustedZoneId: String,
        nowWallMillis: Long,
        nowElapsedMillis: Long,
        nowDateIso: String,
        nowZoneId: String
    ): TimeTamperCheckResult {
        if (lastTrustedWallMillis <= 0L || lastTrustedDateIso.isBlank()) {
            return TimeTamperCheckResult(tampered = false)
        }

        if (lastTrustedZoneId.isNotBlank() && lastTrustedZoneId != nowZoneId) {
            return TimeTamperCheckResult(
                tampered = true,
                eventType = SecurityEventType.TIMEZONE_CHANGED,
                reason = "Timezone changed from $lastTrustedZoneId to $nowZoneId."
            )
        }

        val lastDate = runCatching { LocalDate.parse(lastTrustedDateIso) }.getOrNull()
        val currentDate = runCatching { LocalDate.parse(nowDateIso) }.getOrNull()
        if (lastDate != null && currentDate != null && currentDate.isBefore(lastDate)) {
            return TimeTamperCheckResult(
                tampered = true,
                eventType = SecurityEventType.DATE_ROLLBACK,
                reason = "Device date moved backwards from $lastTrustedDateIso to $nowDateIso."
            )
        }

        // Same-boot drift check using monotonic elapsedRealtime
        if (lastTrustedElapsedMillis > 0L && nowElapsedMillis >= lastTrustedElapsedMillis) {
            val expectedWallMillis = lastTrustedWallMillis + (nowElapsedMillis - lastTrustedElapsedMillis)
            val drift = kotlin.math.abs(nowWallMillis - expectedWallMillis)
            if (drift > Constants.CLOCK_DRIFT_TOLERANCE_MILLIS) {
                val direction = if (nowWallMillis < expectedWallMillis) "backward" else "forward"
                val driftMinutes = (drift / 60_000L).coerceAtLeast(1L)
                return TimeTamperCheckResult(
                    tampered = true,
                    eventType = SecurityEventType.TIME_TAMPERING,
                    reason = "System clock shifted $direction by ~${driftMinutes}m."
                )
            }
        } else if (nowWallMillis + Constants.CLOCK_DRIFT_TOLERANCE_MILLIS < lastTrustedWallMillis) {
            return TimeTamperCheckResult(
                tampered = true,
                eventType = SecurityEventType.DATE_ROLLBACK,
                reason = "System clock moved backward across reboot."
            )
        }

        return TimeTamperCheckResult(tampered = false)
    }

    /**
     * Only auto-clear tamper lockout once a natural calendar day reaches or passes
     * the trusted baseline date AND the user confirms/re-syncs via automatic clock OR
     * when the trusted anchor is explicitly re-acknowledged after natural elapsed progression.
     */
    fun shouldPerformMidnightReset(lastResetDateIso: String, todayIso: String): Boolean {
        if (todayIso.isBlank()) return false
        if (lastResetDateIso.isBlank()) return true
        val last = runCatching { LocalDate.parse(lastResetDateIso) }.getOrNull() ?: return true
        val today = runCatching { LocalDate.parse(todayIso) }.getOrNull() ?: return false
        return today.isAfter(last)
    }
}
