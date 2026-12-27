package com.example.data.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * API-24 safe date helpers using YYYY-MM-DD strings.
 */
object DateUtils {
    private val isoFormat: SimpleDateFormat
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
        }

    private val shortDisplayFormat: SimpleDateFormat
        get() = SimpleDateFormat("MMM d", Locale.US)

    private val fullDisplayFormat: SimpleDateFormat
        get() = SimpleDateFormat("MMM d, yyyy", Locale.US)

    private val dayOfWeekFormat: SimpleDateFormat
        get() = SimpleDateFormat("EEE", Locale.US)

    fun todayIso(): String = isoFormat.format(Date())

    fun millisToIsoUtc(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date(millis))
    }

    fun isoToMillisUtc(iso: String): Long {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return runCatching { sdf.parse(iso)?.time }.getOrNull() ?: System.currentTimeMillis()
    }

    fun parseDate(iso: String): Date? = runCatching { isoFormat.parse(iso) }.getOrNull()

    fun formatShort(iso: String): String {
        val date = parseDate(iso) ?: return iso
        return shortDisplayFormat.format(date)
    }

    fun formatFull(iso: String): String {
        val date = parseDate(iso) ?: return iso
        return fullDisplayFormat.format(date)
    }

    fun formatRelative(iso: String): String {
        val today = todayIso()
        if (iso == today) return "Today"
        if (iso == addDays(today, -1)) return "Yesterday"
        return formatShort(iso)
    }

    fun addDays(iso: String, days: Int): String {
        val cal = Calendar.getInstance()
        val parsed = parseDate(iso)
        if (parsed != null) cal.time = parsed
        cal.add(Calendar.DAY_OF_YEAR, days)
        return isoFormat.format(cal.time)
    }

    fun dayIndexFrom(startIso: String, endIso: String): Int {
        val start = parseDate(startIso)?.time ?: return 0
        val end = parseDate(endIso)?.time ?: return 0
        return ((end - start) / 86_400_000L).toInt()
    }

    fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

    fun formatDuration(minutes: Int): String {
        if (minutes <= 0) return ""
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h > 0 && m > 0 -> "${h}h ${m}m"
            h > 0 -> "${h}h"
            else -> "${m}m"
        }
    }

    fun dayLabel(iso: String): String {
        val date = parseDate(iso) ?: return ""
        return dayOfWeekFormat.format(date)
    }

    fun normalizeIso(raw: String): String {
        val trimmed = raw.trim()
        return if (Regex("\\d{4}-\\d{2}-\\d{2}").matches(trimmed) && parseDate(trimmed) != null) {
            trimmed
        } else {
            todayIso()
        }
    }
}
