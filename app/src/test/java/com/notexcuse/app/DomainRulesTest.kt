package com.notexcuse.app

import com.notexcuse.app.domain.model.AppConfiguration
import com.notexcuse.app.domain.model.AppStatus
import com.notexcuse.app.domain.model.DailyUsage
import com.notexcuse.app.domain.model.EmergencySession
import com.notexcuse.app.domain.model.SecurityEventType
import com.notexcuse.app.domain.rules.DomainRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainRulesTest {

    private val friday = "2026-12-25"     // Friday
    private val thursday = "2026-12-24"   // Thursday
    private val saturday = "2026-12-26"   // Saturday
    private val nextFriday = "2027-01-01" // Next Friday

    private fun sampleConfig(
        pkg: String = "com.example.youtube",
        limitMin: Int = 30,
        emergencyMin: Int = 10,
        lastFridayMod: String? = null
    ) = AppConfiguration(
        packageName = pkg,
        appName = "YouTube",
        dailyLimitMinutes = limitMin,
        emergencyDurationMinutes = emergencyMin,
        createdAtMillis = 1_000_000L,
        lastFridayModifiedDateIso = lastFridayMod
    )

    private fun sampleUsage(
        usedSeconds: Long = 0L,
        limitSeconds: Long = 1800L,
        isLocked: Boolean = false
    ) = DailyUsage(
        dateIso = friday,
        packageName = "com.example.youtube",
        usedSeconds = usedSeconds,
        dailyLimitSeconds = limitSeconds,
        isLocked = isLocked,
        lastUpdatedMillis = 1_000_000L
    )

    private fun sampleEmergency(
        durationSeconds: Long = 600L,
        isUsed: Boolean = false,
        isActive: Boolean = false,
        startedWall: Long = 0L,
        startedElapsed: Long = 0L,
        accumulatedSeconds: Long = 0L,
        checkpointWall: Long = 0L,
        warningSent: Boolean = false
    ) = EmergencySession(
        dateIso = friday,
        packageName = "com.example.youtube",
        isUsed = isUsed,
        isActive = isActive,
        durationSeconds = durationSeconds,
        startedAtWallClockMillis = startedWall,
        startedAtElapsedRealtimeMillis = startedElapsed,
        accumulatedElapsedSeconds = accumulatedSeconds,
        lastCheckpointWallClockMillis = checkpointWall,
        warningSent = warningSent
    )

    @Test
    fun `emergency duration accepts only 5 to 15 minutes inclusive`() {
        assertFalse(DomainRules.isValidEmergencyDurationMinutes(4))
        assertTrue(DomainRules.isValidEmergencyDurationMinutes(5))
        assertTrue(DomainRules.isValidEmergencyDurationMinutes(10))
        assertTrue(DomainRules.isValidEmergencyDurationMinutes(15))
        assertFalse(DomainRules.isValidEmergencyDurationMinutes(16))
    }

    @Test
    fun `daily limit validates 1 to 1440 minutes`() {
        assertFalse(DomainRules.isValidDailyLimitMinutes(0))
        assertTrue(DomainRules.isValidDailyLimitMinutes(1))
        assertTrue(DomainRules.isValidDailyLimitMinutes(1440))
        assertFalse(DomainRules.isValidDailyLimitMinutes(1441))
    }

    @Test
    fun `five minute warning skipped when selected duration is exactly 5 minutes`() {
        val fiveMin = sampleEmergency(durationSeconds = 300L, isUsed = true, isActive = true)
        assertFalse(DomainRules.shouldTriggerEmergencyWarning(fiveMin, 299L))
        assertFalse(DomainRules.shouldTriggerEmergencyWarning(fiveMin, 300L))
        assertTrue(DomainRules.isEmergencyExpired(fiveMin, 300L))
    }

    @Test
    fun `five minute warning triggers at minute 5 when duration is longer than 5 minutes`() {
        val tenMin = sampleEmergency(durationSeconds = 600L, isUsed = true, isActive = true)
        assertFalse(DomainRules.shouldTriggerEmergencyWarning(tenMin, 299L))
        assertTrue(DomainRules.shouldTriggerEmergencyWarning(tenMin, 300L))
        assertFalse(DomainRules.shouldTriggerEmergencyWarning(tenMin.copy(warningSent = true), 305L))
        assertFalse(DomainRules.shouldTriggerEmergencyWarning(tenMin, 600L))
        assertTrue(DomainRules.isEmergencyExpired(tenMin, 600L))
    }

    @Test
    fun `emergency allowed only once per day after normal limit is exhausted`() {
        val activeUsage = sampleUsage(usedSeconds = 600L, limitSeconds = 1800L, isLocked = false)
        val exhaustedUsage = sampleUsage(usedSeconds = 1800L, limitSeconds = 1800L, isLocked = true)

        assertFalse(DomainRules.canActivateEmergency(activeUsage, sampleEmergency()))
        assertTrue(DomainRules.canActivateEmergency(exhaustedUsage, sampleEmergency()))
        assertFalse(DomainRules.canActivateEmergency(exhaustedUsage, sampleEmergency(isUsed = true)))
        assertFalse(DomainRules.canActivateEmergency(exhaustedUsage, sampleEmergency(isUsed = true, isActive = true)))
    }

    @Test
    fun `monotonic countdown works on same boot and falls back safely after reboot`() {
        val session = sampleEmergency(
            durationSeconds = 600L,
            isUsed = true,
            isActive = true,
            startedWall = 1_000_000L,
            startedElapsed = 50_000L,
            accumulatedSeconds = 180L,
            checkpointWall = 1_180_000L
        )

        // Same boot: elapsedRealtime moved 240s ahead
        val sameBootElapsed = DomainRules.calculateEmergencyElapsedSeconds(
            session = session,
            nowWallClockMillis = 1_240_000L,
            nowElapsedRealtimeMillis = 290_000L
        )
        assertEquals(240L, sameBootElapsed)
        assertEquals(360L, DomainRules.calculateEmergencyRemainingSeconds(session, 1_240_000L, 290_000L))

        // After reboot: elapsedRealtime reset lower than startedElapsed -> use checkpoint + wall delta
        val afterRebootElapsed = DomainRules.calculateEmergencyElapsedSeconds(
            session = session,
            nowWallClockMillis = 1_300_000L, // +120s past checkpoint
            nowElapsedRealtimeMillis = 5_000L
        )
        assertEquals(300L, afterRebootElapsed)

        // After reboot + wall-clock rollback: cannot go backwards below persisted checkpoint (180s)
        val rollbackElapsed = DomainRules.calculateEmergencyElapsedSeconds(
            session = session,
            nowWallClockMillis = 900_000L,
            nowElapsedRealtimeMillis = 5_000L
        )
        assertEquals(180L, rollbackElapsed)
    }

    @Test
    fun `friday only limit modification locks after one edit until next friday`() {
        val config = sampleConfig(lastFridayMod = null)
        assertFalse(DomainRules.canModifyDailyLimit(config, thursday))
        assertTrue(DomainRules.canModifyDailyLimit(config, friday))
        assertFalse(DomainRules.canModifyDailyLimit(config, friday, timeTamperLocked = true))
        assertFalse(DomainRules.canModifyDailyLimit(config, saturday))

        val editedConfig = config.copy(lastFridayModifiedDateIso = friday)
        assertFalse(DomainRules.canModifyDailyLimit(editedConfig, friday))
        assertFalse(DomainRules.canModifyDailyLimit(editedConfig, saturday))
        assertTrue(DomainRules.canModifyDailyLimit(editedConfig, nextFriday))
    }

    @Test
    fun `app locking evaluates independently and unblocks only during active emergency`() {
        val lockedUsage = sampleUsage(usedSeconds = 1800L, limitSeconds = 1800L, isLocked = true)
        val openUsage = sampleUsage(usedSeconds = 300L, limitSeconds = 1800L, isLocked = false)

        assertEquals(AppStatus.LOCKED, DomainRules.evaluateAppStatus(lockedUsage, sampleEmergency(), 200_000L, 200_000L))
        assertTrue(DomainRules.shouldBlockApp(lockedUsage, sampleEmergency(), 200_000L, 200_000L))

        assertEquals(AppStatus.ACTIVE, DomainRules.evaluateAppStatus(openUsage, sampleEmergency(), 200_000L, 200_000L))
        assertFalse(DomainRules.shouldBlockApp(openUsage, sampleEmergency(), 200_000L, 200_000L))

        val activeEmergency = sampleEmergency(
            durationSeconds = 600L,
            isUsed = true,
            isActive = true,
            startedWall = 100_000L,
            startedElapsed = 100_000L
        )
        assertEquals(AppStatus.EMERGENCY, DomainRules.evaluateAppStatus(lockedUsage, activeEmergency, 200_000L, 200_000L))
        assertFalse(DomainRules.shouldBlockApp(lockedUsage, activeEmergency, 200_000L, 200_000L))

        // After emergency expires (elapsed 600s) -> re-locked
        assertEquals(AppStatus.LOCKED, DomainRules.evaluateAppStatus(lockedUsage, activeEmergency, 700_000L, 700_000L))
        assertTrue(DomainRules.shouldBlockApp(lockedUsage, activeEmergency, 700_000L, 700_000L))
    }

    @Test
    fun `time tampering detects timezone change, date rollback, and large forward clock shift`() {
        val tzResult = DomainRules.detectTimeTampering(
            lastTrustedWallMillis = 1_000_000L,
            lastTrustedElapsedMillis = 10_000L,
            lastTrustedDateIso = thursday,
            lastTrustedZoneId = "Asia/Dhaka",
            nowWallMillis = 1_010_000L,
            nowElapsedMillis = 20_000L,
            nowDateIso = thursday,
            nowZoneId = "UTC"
        )
        assertTrue(tzResult.tampered)
        assertEquals(SecurityEventType.TIMEZONE_CHANGED, tzResult.eventType)

        val rollbackResult = DomainRules.detectTimeTampering(
            lastTrustedWallMillis = 1_000_000L,
            lastTrustedElapsedMillis = 10_000L,
            lastTrustedDateIso = friday,
            lastTrustedZoneId = "Asia/Dhaka",
            nowWallMillis = 900_000L,
            nowElapsedMillis = 20_000L,
            nowDateIso = thursday,
            nowZoneId = "Asia/Dhaka"
        )
        assertTrue(rollbackResult.tampered)
        assertEquals(SecurityEventType.DATE_ROLLBACK, rollbackResult.eventType)

        val forwardJumpResult = DomainRules.detectTimeTampering(
            lastTrustedWallMillis = 1_000_000L,
            lastTrustedElapsedMillis = 10_000L,
            lastTrustedDateIso = thursday,
            lastTrustedZoneId = "Asia/Dhaka",
            nowWallMillis = 1_000_000L + 86_400_000L, // jumped forward 1 day to Friday
            nowElapsedMillis = 20_000L, // only 10s actually elapsed
            nowDateIso = friday,
            nowZoneId = "Asia/Dhaka"
        )
        assertTrue(forwardJumpResult.tampered)
        assertEquals(SecurityEventType.TIME_TAMPERING, forwardJumpResult.eventType)
    }

    @Test
    fun `midnight reset triggers only when calendar day advances`() {
        assertTrue(DomainRules.shouldPerformMidnightReset("", friday))
        assertFalse(DomainRules.shouldPerformMidnightReset(friday, friday))
        assertFalse(DomainRules.shouldPerformMidnightReset(friday, thursday))
        assertTrue(DomainRules.shouldPerformMidnightReset(thursday, friday))
    }
}
