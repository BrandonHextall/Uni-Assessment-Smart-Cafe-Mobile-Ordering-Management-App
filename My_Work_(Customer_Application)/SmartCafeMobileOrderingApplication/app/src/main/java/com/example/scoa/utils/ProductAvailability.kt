package com.example.scoa.utils

import com.example.scoa.model.entity.ProductEntity
import java.util.Calendar
import java.util.TimeZone

// Sets patterns for the cafe's closing times
private val closingTimePattern = Regex(
    """Until\s+(1[0-2]|[1-9])(?::([0-5][0-9]))?\s*(am|pm)""",
    RegexOption.IGNORE_CASE
)

// When called, will check if that product is currently available for purchase
fun ProductEntity.isAvailable(now: Calendar = Calendar.getInstance(TimeZone.getTimeZone("Europe/London"))): Boolean {
    val schedule = availability.trim()
    if (schedule.equals("All day", ignoreCase = true)) return true

    // If schedule is missing or unrecognised, stop ordering
    val match = closingTimePattern.matchEntire(schedule) ?: return false
    val (hour, minute, AMPM)  = match.destructured

    // Convert cutoff and current time to minutes after midnight
    val cutoffHour = hour.toInt() % 12 + if (AMPM.equals("pm", ignoreCase = true)) 12 else 0
    val cutoff = cutoffHour * 60 + (minute.toIntOrNull() ?: 0)
    val currentTime = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

    return currentTime < cutoff
}