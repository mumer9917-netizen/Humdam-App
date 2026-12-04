package com.humdam.app

import com.humdam.app.util.QuietHoursHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.LocalTime

class QuietHoursHelperTest {

    @Test
    fun parseHHmmFallsBackCleanlyOnInvalidInput() {
        assertEquals(LocalTime.of(9, 15), QuietHoursHelper.parseHHmm("09:15", 8, 0))
        assertEquals(LocalTime.of(8, 30), QuietHoursHelper.parseHHmm("25:99", 8, 30))
        assertEquals(LocalTime.of(22, 30), QuietHoursHelper.parseHHmm(null, 22, 30))
    }

    @Test
    fun quietHoursDisabledAlwaysReturnsFalse() {
        assertFalse(
            QuietHoursHelper.isTimeWithinQuietHours(
                now = LocalTime.of(23, 30),
                startHHmm = "22:30",
                endHHmm = "07:00",
                enabled = false
            )
        )
    }

    @Test
    fun overnightQuietHoursRespectsStartInclusiveAndEndExclusive() {
        // Start boundary 22:30 -> inside
        assertTrue(
            QuietHoursHelper.isTimeWithinQuietHours(
                now = LocalTime.of(22, 30),
                startHHmm = "22:30",
                endHHmm = "07:00",
                enabled = true
            )
        )
        // Late night 02:15 -> inside
        assertTrue(
            QuietHoursHelper.isTimeWithinQuietHours(
                now = LocalTime.of(2, 15),
                startHHmm = "22:30",
                endHHmm = "07:00",
                enabled = true
            )
        )
        // End boundary 07:00 -> outside
        assertFalse(
            QuietHoursHelper.isTimeWithinQuietHours(
                now = LocalTime.of(7, 0),
                startHHmm = "22:30",
                endHHmm = "07:00",
                enabled = true
            )
        )
        // Midday 14:00 -> outside
        assertFalse(
            QuietHoursHelper.isTimeWithinQuietHours(
                now = LocalTime.of(14, 0),
                startHHmm = "22:30",
                endHHmm = "07:00",
                enabled = true
            )
        )
    }

    @Test
    fun sameDayQuietHoursRangeWorksAccurately() {
        assertTrue(
            QuietHoursHelper.isTimeWithinQuietHours(
                now = LocalTime.of(13, 30),
                startHHmm = "13:00",
                endHHmm = "15:00",
                enabled = true
            )
        )
        assertFalse(
            QuietHoursHelper.isTimeWithinQuietHours(
                now = LocalTime.of(15, 0),
                startHHmm = "13:00",
                endHHmm = "15:00",
                enabled = true
            )
        )
    }

    @Test
    fun nextScheduledOccurrenceDefersPastQuietHoursEnd() {
        val now = LocalDateTime.of(2026, 12, 2, 10, 0)
        // 23:00 falls inside 22:30..07:00 quiet hours -> deferred to 07:05
        val deferred = QuietHoursHelper.nextScheduledOccurrence(
            now = now,
            targetTimeHHmm = "23:00",
            fallbackHour = 21,
            fallbackMinute = 30,
            quietEnabled = true,
            quietStart = "22:30",
            quietEnd = "07:00"
        )
        assertEquals(LocalTime.of(7, 5), deferred.toLocalTime())
        assertTrue(deferred.isAfter(now))

        // With quiet hours off, 23:00 remains 23:00 today
        val normal = QuietHoursHelper.nextScheduledOccurrence(
            now = now,
            targetTimeHHmm = "23:00",
            fallbackHour = 21,
            fallbackMinute = 30,
            quietEnabled = false,
            quietStart = "22:30",
            quietEnd = "07:00"
        )
        assertEquals(LocalDateTime.of(2026, 12, 2, 23, 0), normal)
    }
}
