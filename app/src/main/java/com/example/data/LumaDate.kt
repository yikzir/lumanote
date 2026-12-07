package com.example.data

import java.util.Calendar
import java.util.Locale

data class LumaDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) : Comparable<LumaDate> {

    fun toIso(): String = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    fun dayOfWeekIndex(): Int {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
        }
        // Calendar.SUNDAY = 1 .. Calendar.SATURDAY = 7 -> return 0..6 (Sun..Sat)
        return cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
    }

    fun plusDays(days: Int): LumaDate {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            add(Calendar.DAY_OF_MONTH, days)
        }
        return LumaDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    override fun compareTo(other: LumaDate): Int = toIso().compareTo(other.toIso())

    companion object {
        val DEFAULT_DATE = LumaDate(2026, 12, 8) // Selasa, 8 Des 2026

        fun today(): LumaDate {
            val cal = Calendar.getInstance()
            return LumaDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun fromIso(iso: String): LumaDate {
            val parts = iso.split("-")
            if (parts.size != 3) return DEFAULT_DATE
            return LumaDate(
                year = parts[0].toIntOrNull() ?: 2026,
                month = parts[1].toIntOrNull() ?: 12,
                day = parts[2].toIntOrNull() ?: 8
            )
        }

        fun daysInMonth(year: Int, month: Int): Int {
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, 1)
            }
            return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        }

        fun firstDayOffsetInMonth(year: Int, month: Int): Int {
            return LumaDate(year, month, 1).dayOfWeekIndex()
        }
    }
}

data class LumaYearMonth(
    val year: Int,
    val month: Int // 1..12
) {
    fun previousMonth(): LumaYearMonth {
        return if (month == 1) LumaYearMonth(year - 1, 12) else LumaYearMonth(year, month - 1)
    }

    fun nextMonth(): LumaYearMonth {
        return if (month == 12) LumaYearMonth(year + 1, 1) else LumaYearMonth(year, month + 1)
    }

    companion object {
        val DEFAULT_MONTH = LumaYearMonth(2026, 12)

        fun current(): LumaYearMonth {
            val cal = Calendar.getInstance()
            return LumaYearMonth(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1
            )
        }
    }
}
