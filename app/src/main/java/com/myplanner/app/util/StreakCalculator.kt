package com.myplanner.app.util

import java.time.LocalDate

/** The streak is how many days in a row had at least one schedule item done. */
object StreakCalculator {
    /**
     * @param doneDates every date ("yyyy-MM-dd") that has at least one item done.
     * If today has nothing done yet, the streak still counts up to yesterday.
     */
    fun compute(doneDates: Set<String>, today: LocalDate): Int {
        var day = today
        if (day.toString() !in doneDates) day = day.minusDays(1)
        var count = 0
        while (day.toString() in doneDates) {
            count++
            day = day.minusDays(1)
        }
        return count
    }
}
