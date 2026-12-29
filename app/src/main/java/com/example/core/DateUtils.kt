package com.example.core

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private const val ISO_PATTERN = "yyyy-MM-dd"

    fun todayIso(): String = formatIso(Calendar.getInstance())

    fun formatIso(cal: Calendar): String {
        val sdf = SimpleDateFormat(ISO_PATTERN, Locale.US)
        return sdf.format(cal.time)
    }

    fun parseIso(iso: String): Calendar {
        val cal = Calendar.getInstance()
        return try {
            val sdf = SimpleDateFormat(ISO_PATTERN, Locale.US)
            cal.time = sdf.parse(iso) ?: Date()
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal
        } catch (_: Exception) {
            cal
        }
    }

    fun addDays(iso: String, days: Int): String {
        val cal = parseIso(iso)
        cal.add(Calendar.DAY_OF_MONTH, days)
        return formatIso(cal)
    }

    fun dayOfWeekIndex1To7(iso: String): Int {
        // Maps Monday = 1 .. Sunday = 7
        val cal = parseIso(iso)
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            else -> 7
        }
    }

    fun formatDisplayDate(iso: String): String {
        val cal = parseIso(iso)
        val sdf = SimpleDateFormat("MMM d, yyyy", Locale.US)
        return sdf.format(cal.time)
    }

    fun formatShortDate(iso: String): String {
        val cal = parseIso(iso)
        val sdf = SimpleDateFormat("MMM d", Locale.US)
        return sdf.format(cal.time)
    }

    fun formatWeekday(iso: String): String {
        val cal = parseIso(iso)
        val sdf = SimpleDateFormat("EEEE", Locale.US)
        return sdf.format(cal.time)
    }

    fun formatMonthYear(year: Int, monthZeroBased: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val sdf = SimpleDateFormat("MMMM yyyy", Locale.US)
        return sdf.format(cal.time)
    }

    fun monthStartEnd(year: Int, monthZeroBased: Int): Pair<String, String> {
        val start = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val end = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, start.getActualMaximum(Calendar.DAY_OF_MONTH))
        }
        return formatIso(start) to formatIso(end)
    }

    fun buildMonthGrid(year: Int, monthZeroBased: Int): List<String?> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val firstDayMondayOffset = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            else -> 6
        }
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val cells = mutableListOf<String?>()
        repeat(firstDayMondayOffset) { cells.add(null) }
        for (d in 1..maxDay) {
            cal.set(Calendar.DAY_OF_MONTH, d)
            cells.add(formatIso(cal))
        }
        while (cells.size % 7 != 0) {
            cells.add(null)
        }
        return cells
    }

    fun yearMonthOf(iso: String): Pair<Int, Int> {
        val cal = parseIso(iso)
        return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
    }

    fun lastNDates(count: Int, endIso: String = todayIso()): List<String> {
        return (count - 1 downTo 0).map { addDays(endIso, -it) }
    }
}
