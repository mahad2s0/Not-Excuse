package com.notexcuse.app.core

import android.os.SystemClock
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

interface TimeProvider {
    fun nowWallClockMillis(): Long
    fun nowElapsedRealtimeMillis(): Long
    fun currentZoneId(): ZoneId
    fun currentLocalDate(): LocalDate
    fun currentDateIso(): String
    fun isFriday(): Boolean
    fun millisUntilNextMidnight(): Long
    fun millisUntilNextFridayMorning(): Long
}

class SystemTimeProvider : TimeProvider {
    override fun nowWallClockMillis(): Long = System.currentTimeMillis()
    override fun nowElapsedRealtimeMillis(): Long = SystemClock.elapsedRealtime()
    override fun currentZoneId(): ZoneId = ZoneId.systemDefault()
    override fun currentLocalDate(): LocalDate = LocalDate.now(currentZoneId())
    override fun currentDateIso(): String = currentLocalDate().toString()
    override fun isFriday(): Boolean = currentLocalDate().dayOfWeek == DayOfWeek.FRIDAY

    override fun millisUntilNextMidnight(): Long {
        val zone = currentZoneId()
        val now = ZonedDateTime.now(zone)
        val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay(zone).plusSeconds(2)
        return ChronoUnit.MILLIS.between(now, nextMidnight).coerceAtLeast(1_000L)
    }

    override fun millisUntilNextFridayMorning(): Long {
        val zone = currentZoneId()
        val now = LocalDateTime.now(zone)
        var target = now.toLocalDate().atTime(9, 0)
        while (target.dayOfWeek != DayOfWeek.FRIDAY || !target.isAfter(now)) {
            target = target.plusDays(1)
        }
        return ChronoUnit.MILLIS.between(now.atZone(zone), target.atZone(zone)).coerceAtLeast(60_000L)
    }
}
