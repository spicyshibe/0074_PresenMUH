package com.example.presenmuh.data.local

import java.util.Calendar
import java.util.Locale

/**
 * Provides dynamic, future-proof calendar defaults and formatting helpers so date/period
 * selectors never depend on hardcoded years.
 */
object PeriodDefaults {

    val MONTH_SHORT_NAMES = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    /**
     * Returns a rolling 4-month `(bulanAwal, bulanAkhir)` pair in `YYYY-MM` ending at the
     * current month (e.g., Dec 2026 -> `"2026-09"` to `"2026-12"`, Jan 2027 -> `"2026-10"` to `"2027-01"`).
     */
    fun defaultMonthRange(calendar: Calendar = Calendar.getInstance()): Pair<String, String> {
        val endYear = calendar.get(Calendar.YEAR)
        val endMonth = calendar.get(Calendar.MONTH) + 1

        val startCal = (calendar.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, -AppConstants.Bounds.LOOKBACK_MONTHS)
        }
        val startYear = startCal.get(Calendar.YEAR)
        val startMonth = startCal.get(Calendar.MONTH) + 1

        return formatYearMonth(startYear, startMonth) to formatYearMonth(endYear, endMonth)
    }

    /**
     * Computes Indonesian academic year `"YYYY/YYYY+1"` from the active date
     * (July-December starts the new academic year; January-June belongs to the previous start year).
     */
    fun defaultAcademicYear(calendar: Calendar = Calendar.getInstance()): String {
        val year = calendar.get(Calendar.YEAR)
        val month0 = calendar.get(Calendar.MONTH)
        val startYear = if (month0 >= Calendar.JULY) year else year - 1
        return String.format(Locale.US, AppConstants.Format.ACADEMIC_YEAR_FORMAT, startYear, startYear + 1)
    }

    fun formatYearMonth(year: Int, month1To12: Int): String =
        String.format(Locale.US, AppConstants.Format.YEAR_MONTH_FORMAT, year, month1To12.coerceIn(1, 12))

    fun parseYearMonth(ym: String): Pair<Int, Int>? {
        val parts = ym.trim().split(AppConstants.Format.DATE_SEPARATOR)
        if (parts.size != 2) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (m !in 1..12) return null
        return y to m
    }

    fun formatIsoDate(year: Int, month0Based: Int, dayOfMonth: Int): String =
        String.format(Locale.US, AppConstants.Format.ISO_DATE_FORMAT, year, month0Based + 1, dayOfMonth)

    /**
     * Parses `"YYYY-MM-DD"` into `(year, month0Based, dayOfMonth)` for [android.app.DatePickerDialog].
     */
    fun parseIsoDate(iso: String): Triple<Int, Int, Int>? {
        val parts = iso.trim().take(AppConstants.Bounds.ISO_DATE_LEN).split(AppConstants.Format.DATE_SEPARATOR)
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        if (m !in 1..12 || d !in 1..31) return null
        return Triple(y, m - 1, d)
    }

    fun isoToDmy(iso: String): String {
        val clean = iso.take(AppConstants.Bounds.ISO_DATE_LEN)
        val parts = clean.split(AppConstants.Format.DATE_SEPARATOR)
        return if (parts.size == 3) {
            "${parts[2]}${AppConstants.Network.SLASH}${parts[1]}${AppConstants.Network.SLASH}${parts[0]}"
        } else {
            clean
        }
    }
}
