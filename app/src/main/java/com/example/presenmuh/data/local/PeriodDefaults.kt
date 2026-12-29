package com.example.presenmuh.data.local

import java.util.Calendar
import java.util.Locale

/**
 * Provides dynamic, future-proof calendar defaults and formatting helpers so date/period
 * selectors never depend on hardcoded years.
 */
object PeriodDefaults {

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

    /**
     * Normalizes either `YYYY-MM-DD` or `dd/MM/yyyy` into canonical `YYYY-MM-DD` after strict
     * calendar validation, returning null for impossible dates (e.g. Feb 30).
     */
    fun normalizeToIsoDate(isoOrDmy: String): String? {
        val clean = isoOrDmy.trim()
        val parsed = if (clean.contains(AppConstants.Network.SLASH)) {
            val parts = clean.split(AppConstants.Network.SLASH)
            if (parts.size != 3) return null
            val d = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            val y = parts[2].toIntOrNull() ?: return null
            Triple(y, m - 1, d)
        } else {
            parseIsoDate(clean) ?: return null
        }
        val check = Calendar.getInstance().apply {
            isLenient = false
            clear()
            set(parsed.first, parsed.second, parsed.third)
        }
        return runCatching {
            check.timeInMillis
            formatIsoDate(parsed.first, parsed.second, parsed.third)
        }.getOrNull()
    }

    /**
     * Returns allowed `[minMillis, maxMillis]` attendance range dynamically anchored around
     * [referenceCal]: `ATTENDANCE_LOOKBACK_YEARS` back through `ATTENDANCE_LOOKAHEAD_YEARS` ahead.
     */
    fun attendanceDateRange(referenceCal: Calendar = Calendar.getInstance()): Pair<Long, Long> {
        val minCal = (referenceCal.clone() as Calendar).apply {
            add(Calendar.YEAR, -AppConstants.Bounds.ATTENDANCE_LOOKBACK_YEARS)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val maxCal = (referenceCal.clone() as Calendar).apply {
            add(Calendar.YEAR, AppConstants.Bounds.ATTENDANCE_LOOKAHEAD_YEARS)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        return minCal.timeInMillis to maxCal.timeInMillis
    }

    fun attendanceDateBoundsIso(referenceCal: Calendar = Calendar.getInstance()): Pair<String, String> {
        val (minMillis, maxMillis) = attendanceDateRange(referenceCal)
        val minCal = (referenceCal.clone() as Calendar).apply { timeInMillis = minMillis }
        val maxCal = (referenceCal.clone() as Calendar).apply { timeInMillis = maxMillis }
        val minIso = formatIsoDate(minCal.get(Calendar.YEAR), minCal.get(Calendar.MONTH), minCal.get(Calendar.DAY_OF_MONTH))
        val maxIso = formatIsoDate(maxCal.get(Calendar.YEAR), maxCal.get(Calendar.MONTH), maxCal.get(Calendar.DAY_OF_MONTH))
        return minIso to maxIso
    }

    fun isAttendanceDateReasonable(
        isoOrDmy: String,
        referenceCal: Calendar = Calendar.getInstance()
    ): Boolean {
        val normalizedIso = normalizeToIsoDate(isoOrDmy) ?: return false
        val (minIso, maxIso) = attendanceDateBoundsIso(referenceCal)
        return normalizedIso in minIso..maxIso
    }

    fun attendancePickerInit(
        currentIso: String,
        referenceCal: Calendar = Calendar.getInstance()
    ): Triple<Calendar, Long, Long> {
        val (minMillis, maxMillis) = attendanceDateRange(referenceCal)
        val parsed = parseIsoDate(currentIso)
        val candidate = if (parsed != null) {
            (referenceCal.clone() as Calendar).apply {
                set(parsed.first, parsed.second, parsed.third, 12, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }
        } else {
            referenceCal
        }
        val initialCal = if (candidate.timeInMillis in minMillis..maxMillis) candidate else referenceCal
        return Triple(initialCal, minMillis, maxMillis)
    }
}
