package com.example.util

import java.util.Calendar
import java.util.Locale

data class WeeklyCountdown(
    val weekId: String,
    val formattedRemainingAr: String
)

object WeeklyChallengeTimer {

    fun currentCountdown(): WeeklyCountdown {
        val now = Calendar.getInstance()
        val weekOfYear = now.get(Calendar.WEEK_OF_YEAR)
        val year = now.get(Calendar.YEAR)
        val weekId = "$year-W$weekOfYear"

        // End of current week: next Monday 00:00:00 (or end of Sunday)
        val endOfWeek = (now.clone() as Calendar).apply {
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
            if (timeInMillis <= now.timeInMillis) {
                add(Calendar.DAY_OF_YEAR, 7)
            }
        }

        val diffMs = (endOfWeek.timeInMillis - now.timeInMillis).coerceAtLeast(0L)
        val totalSeconds = diffMs / 1000L
        val days = totalSeconds / 86400L
        val hours = (totalSeconds % 86400L) / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L

        val clock = String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        val formatted = if (days > 0) {
            "$days يوم • $clock"
        } else {
            clock
        }

        return WeeklyCountdown(weekId = weekId, formattedRemainingAr = formatted)
    }
}
