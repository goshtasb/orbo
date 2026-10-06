package com.orbo.shared.format

import android.content.Context
import com.orbo.R
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** "Today", "Yesterday" or a short date, for session rows (P8, P9). Never includes content. */
fun relativeDay(context: Context, epochMs: Long, nowMs: Long = System.currentTimeMillis(), zone: ZoneId = ZoneId.systemDefault()): String {
    val day = Instant.ofEpochMilli(epochMs).atZone(zone).toLocalDate()
    val today = Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDate()
    return when (day) {
        today -> context.getString(R.string.rel_today)
        today.minusDays(1) -> context.getString(R.string.rel_yesterday)
        else -> day.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
    }
}

fun clockTime(epochMs: Long, zone: ZoneId = ZoneId.systemDefault()): String =
    Instant.ofEpochMilli(epochMs).atZone(zone).toLocalTime().format(DateTimeFormatter.ofPattern("h:mm a"))

fun isSameDay(a: Long, b: Long, zone: ZoneId = ZoneId.systemDefault()): Boolean =
    LocalDate.ofInstant(Instant.ofEpochMilli(a), zone) == LocalDate.ofInstant(Instant.ofEpochMilli(b), zone)
