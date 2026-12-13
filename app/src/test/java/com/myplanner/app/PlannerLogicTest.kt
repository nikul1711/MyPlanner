package com.myplanner.app

import com.myplanner.app.data.local.Schedule
import com.myplanner.app.util.DateUtils
import com.myplanner.app.util.StreakCalculator
import com.myplanner.app.util.runsOn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PlannerLogicTest {
    private val tuesday = LocalDate.of(2026, 12, 8)

    @Test
    fun streakCountsDaysInARow() {
        val done = setOf("2026-12-08", "2026-12-07", "2026-12-06", "2026-12-03")
        assertEquals(3, StreakCalculator.compute(done, tuesday))
    }

    @Test
    fun streakContinuesFromYesterdayWhenTodayIsEmpty() {
        val done = setOf("2026-12-07", "2026-12-06")
        assertEquals(2, StreakCalculator.compute(done, tuesday))
    }

    @Test
    fun streakIsZeroWhenNothingRecent() {
        assertEquals(0, StreakCalculator.compute(setOf("2026-12-01"), tuesday))
    }

    @Test
    fun weekdayBitsMatchTheDay() {
        assertEquals(1, DateUtils.weekdayBit(LocalDate.of(2026, 12, 7))) // Monday
        assertEquals(2, DateUtils.weekdayBit(tuesday))
        assertEquals(64, DateUtils.weekdayBit(LocalDate.of(2026, 12, 13))) // Sunday
    }

    @Test
    fun scheduleItemRunsOnSelectedWeekdaysOnly() {
        val item = Schedule("a", "09:00", "Walk", "", days = 1 or 2) // Monday and Tuesday
        assertTrue(item.runsOn(tuesday))
        assertFalse(item.runsOn(LocalDate.of(2026, 12, 9))) // Wednesday
    }

    @Test
    fun timeIsShownInTwelveHourFormat() {
        assertEquals("No time", DateUtils.time12(""))
        assertTrue(DateUtils.time12("18:05").startsWith("6:05"))
    }
}
