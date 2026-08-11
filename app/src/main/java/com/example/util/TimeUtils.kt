package com.example.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TimeUtils {

    /**
     * Parses duration string inputs like "30min", "45m", "1h", "90min", "2h", "1.5h", "1h30m", or "30".
     * Returns duration in integer minutes.
     */
    fun parseDurationMinutes(input: String): Int {
        val trimmed = input.trim().lowercase(Locale.ROOT)
        if (trimmed.isEmpty()) return 0

        try {
            // Pure numeric input e.g. "30"
            trimmed.toIntOrNull()?.let { return Math.max(0, it) }

            var totalMinutes = 0.0

            // Check for hours e.g. "1.5h" or "1h"
            val hourRegex = Regex("""([0-9]+(?:\.[0-9]+)?)\s*(?:h|hour|hours|小时)""")
            val hourMatch = hourRegex.find(trimmed)
            if (hourMatch != null) {
                val hoursVal = hourMatch.groupValues[1].toDoubleOrNull() ?: 0.0
                totalMinutes += hoursVal * 60.0
            }

            // Check for minutes e.g. "30min" or "45m"
            val minRegex = Regex("""([0-9]+)\s*(?:m|min|minute|minutes|分|分钟)""")
            val minMatch = minRegex.find(trimmed)
            if (minMatch != null) {
                val minVal = minMatch.groupValues[1].toDoubleOrNull() ?: 0.0
                totalMinutes += minVal
            }

            if (hourMatch == null && minMatch == null) {
                // Try extracting first double/int
                val numRegex = Regex("""([0-9]+(?:\.[0-9]+)?)""")
                numRegex.find(trimmed)?.groupValues?.get(1)?.toDoubleOrNull()?.let {
                    return Math.max(0, it.toInt())
                }
            }

            return Math.max(0, totalMinutes.toInt())
        } catch (e: Exception) {
            return 0
        }
    }

    /**
     * Formats duration minutes into readable string.
     * e.g. 30 -> "30min", 60 -> "1h", 75 -> "1h 15min"
     */
    fun formatMinutes(minutes: Int): String {
        if (minutes <= 0) return "0min"
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h > 0 && m > 0 -> "${h}h ${m}min"
            h > 0 -> "${h}h"
            else -> "${m}min"
        }
    }

    /**
     * Formats total seconds into stopwatch HH:MM:SS format.
     */
    fun formatStopwatchTime(totalSeconds: Long): String {
        val sec = Math.max(0L, totalSeconds)
        val hours = sec / 3600
        val mins = (sec % 3600) / 60
        val secs = sec % 60
        return String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, mins, secs)
    }

    /**
     * Formats date timestamp into readable date time string.
     */
    fun formatDateTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    /**
     * Calculates variance between estimated and actual time in minutes.
     * Returns pair of formatted variance (e.g. "+12min") and percentage string (e.g. "140%").
     */
    fun formatVarianceInfo(estimatedMinutes: Int, actualMinutes: Int): Pair<String, String> {
        val diff = actualMinutes - estimatedMinutes
        val diffStr = when {
            diff > 0 -> "+${formatMinutes(diff)}"
            diff < 0 -> "-${formatMinutes(-diff)}"
            else -> "0min"
        }

        val percentage = if (estimatedMinutes > 0) {
            val pct = (actualMinutes.toDouble() / estimatedMinutes.toDouble() * 100).toInt()
            "${pct}%"
        } else {
            "-"
        }

        return Pair(diffStr, percentage)
    }
}
