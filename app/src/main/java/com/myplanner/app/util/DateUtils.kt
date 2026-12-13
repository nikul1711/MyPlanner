package com.myplanner.app.util

import com.myplanner.app.data.models.Schedule
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

/** Small helpers for dates and times. Dates are stored as "yyyy-MM-dd" text, times as "HH:mm". */
object DateUtils {
    val WEEKDAYS = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    /** All seven weekday bits set. */
    const val ALL_DAYS = 127

    fun newId(): String = UUID.randomUUID().toString()

    fun today(): LocalDate = LocalDate.now()

    fun greeting(hour: Int = LocalTime.now().hour): String =
        when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }

    fun fullDate(date: LocalDate): String = date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))

    fun shortDate(iso: String): String =
        runCatching { LocalDate.parse(iso).format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())) }.getOrDefault(iso)

    /** "06:30" -> "6:30 am". An empty time becomes "No time". */
    fun time12(hhmm: String): String {
        if (hhmm.isBlank()) return "No time"
        return runCatching { LocalTime.parse(hhmm).format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())) }
            .getOrDefault(hhmm)
    }

    fun parseTime(hhmm: String): Pair<Int, Int> {
        val t = runCatching { LocalTime.parse(hhmm) }.getOrDefault(LocalTime.of(9, 0))
        return t.hour to t.minute
    }

    fun formatTime(hour: Int, minute: Int): String = "%02d:%02d".format(hour, minute)

    /** The bit for a weekday: Monday = 1, Tuesday = 2, ... Sunday = 64. */
    fun weekdayBit(date: LocalDate): Int = 1 shl (date.dayOfWeek.value - 1)
}

/** True when this schedule item repeats on the weekday of [date]. */
fun Schedule.runsOn(date: LocalDate): Boolean = (days and DateUtils.weekdayBit(date)) != 0
