package com.example.presenmuh.data.local

import com.example.presenmuh.data.model.JadwalDto

/**
 * Pure domain validation and formatting helpers shared across ViewModels, UI components,
 * and unit tests.
 */
object ValidationHelpers {

    fun isLettersAndSpacesOnly(raw: String): Boolean {
        val trimmed = raw.trim()
        return trimmed.isNotEmpty() && trimmed.all { it.isLetter() || it == AppConstants.Format.SPACE_CHAR }
    }

    fun normalizeName(raw: String): String =
        raw.trim().replace(
            AppConstants.Format.MULTI_SPACE_REGEX,
            AppConstants.Format.SPACE_CHAR.toString()
        )

    fun extractDeskripsi(dynamicFields: Map<String, String>?): String {
        if (dynamicFields.isNullOrEmpty()) return ""
        val direct = dynamicFields[AppConstants.DynamicKeys.DESKRIPSI]
            ?: dynamicFields[AppConstants.DynamicKeys.DESKRIPSI.lowercase(AppConstants.Format.LOCALE_INDONESIA)]
        if (!direct.isNullOrBlank()) return direct
        return dynamicFields.entries.joinToString(AppConstants.Format.DESKRIPSI_ENTRY_SEPARATOR) {
            "${it.key}${AppConstants.Format.DESKRIPSI_KV_SEPARATOR}${it.value}"
        }
    }

    fun buildDeskripsiDynamicFields(rawDeskripsi: String): Map<String, String> {
        val clean = rawDeskripsi.trim()
        // Empty map ensures JSON includes dynamic_fields={} so PUT clears previous server values.
        return if (clean.isEmpty()) emptyMap() else mapOf(AppConstants.DynamicKeys.DESKRIPSI to clean)
    }

    fun isDeskripsiLengthValid(rawDeskripsi: String): Boolean =
        rawDeskripsi.trim().length <= AppConstants.Bounds.MAX_DESKRIPSI_LENGTH

    fun parseAcademicYearPair(tahunAjaran: String): Pair<String, String> {
        val parts = tahunAjaran.split(AppConstants.Format.ACADEMIC_YEAR_SEPARATOR)
            .map { it.trim().filter(Char::isDigit) }
        val start = parts.getOrNull(0).orEmpty()
        val end = parts.getOrNull(1).orEmpty()
        return start to end
    }

    fun isValidAcademicYearPair(startYearStr: String, endYearStr: String): Boolean {
        if (startYearStr.length != AppConstants.Bounds.YEAR_DIGITS_LEN ||
            endYearStr.length != AppConstants.Bounds.YEAR_DIGITS_LEN
        ) {
            return false
        }
        val start = startYearStr.toIntOrNull() ?: return false
        val end = endYearStr.toIntOrNull() ?: return false
        return start in AppConstants.Bounds.MIN_ACADEMIC_YEAR..AppConstants.Bounds.MAX_ACADEMIC_YEAR &&
            end in AppConstants.Bounds.MIN_ACADEMIC_YEAR..AppConstants.Bounds.MAX_ACADEMIC_YEAR &&
            end > start
    }

    fun sanitizeTarifDigits(raw: String): String {
        val digits = raw.filter(Char::isDigit).take(AppConstants.Bounds.MAX_TARIF_DIGITS)
        if (digits.isEmpty()) return ""
        return if (digits.length > 1) {
            digits.trimStart(AppConstants.Format.DIGIT_ZERO_CHAR)
                .ifEmpty { AppConstants.Format.DIGIT_ZERO_CHAR.toString() }
        } else {
            digits
        }
    }

    fun formatGroupedInt(digits: String): String {
        if (digits.isEmpty()) return ""
        val sb = StringBuilder()
        val n = digits.length
        for (i in 0 until n) {
            if (i > 0 && (n - i) % 3 == 0) {
                sb.append(AppConstants.Format.THOUSAND_SEPARATOR)
            }
            sb.append(digits[i])
        }
        return sb.toString()
    }

    fun formatTarifWithDecimal(digits: String): String {
        if (digits.isEmpty()) return ""
        return "${formatGroupedInt(digits)}${AppConstants.Format.DECIMAL_ZERO_SUFFIX}"
    }

    fun computeCurrencyCursorMappings(digits: String): Pair<IntArray, IntArray> {
        val transformed = formatTarifWithDecimal(digits)
        val n = digits.length
        val origToTrans = IntArray(n + 1)
        val sb = StringBuilder()
        for (i in 0 until n) {
            if (i > 0 && (n - i) % 3 == 0) {
                sb.append(AppConstants.Format.THOUSAND_SEPARATOR)
            }
            origToTrans[i] = sb.length
            sb.append(digits[i])
        }
        origToTrans[n] = sb.length

        val tLen = transformed.length
        val groupedLen = sb.length
        val transToOrig = IntArray(tLen + 1)
        var digitCount = 0
        for (t in 0..tLen) {
            transToOrig[t] = digitCount
            if (t < groupedLen && transformed[t].isDigit()) {
                digitCount++
            }
        }
        return origToTrans to transToOrig
    }

    fun parseTimeToMinutes(timeStr: String): Int? {
        val parts = timeStr.trim().split(AppConstants.Format.TIME_SEPARATOR)
        if (parts.size < 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return h * 60 + m
    }

    fun timesOverlap(startA: String, endA: String, startB: String, endB: String): Boolean {
        val sA = parseTimeToMinutes(startA) ?: return false
        val eA = parseTimeToMinutes(endA) ?: return false
        val sB = parseTimeToMinutes(startB) ?: return false
        val eB = parseTimeToMinutes(endB) ?: return false
        return sA < eB && sB < eA
    }

    data class ScheduleConflict(
        val teacherName: String,
        val hari: String,
        val jamMasuk: String,
        val jamKeluar: String,
        val matakuliah: String
    )

    fun findTeacherScheduleConflict(
        editingJadwalId: Int,
        hari: String,
        jamMasuk: String,
        jamKeluar: String,
        selectedTeacherIds: Set<Int>,
        teacherNameById: Map<Int, String>,
        existingSchedules: List<JadwalDto>
    ): ScheduleConflict? {
        if (selectedTeacherIds.isEmpty()) return null
        val targetHari = hari.trim()
        for (sch in existingSchedules) {
            if (editingJadwalId > 0 && sch.id == editingJadwalId) continue
            if (!sch.hari.trim().equals(targetHari, ignoreCase = true)) continue
            if (!timesOverlap(jamMasuk, jamKeluar, sch.jamMasuk, sch.jamKeluar)) continue

            val schTeachers = buildSet {
                sch.idInstruktur?.let(::add)
                addAll(sch.asistenIds)
            }
            val collidingId = selectedTeacherIds.firstOrNull { it in schTeachers } ?: continue
            val resolvedName = teacherNameById[collidingId]
                ?: (if (sch.idInstruktur == collidingId) sch.namaInstruktur else null)
                ?: sch.asistenList.find { it.id == collidingId }?.nama
                ?: ""
            return ScheduleConflict(
                teacherName = resolvedName,
                hari = sch.hari,
                jamMasuk = sch.jamMasuk.take(AppConstants.Bounds.TIME_HH_MM_LEN),
                jamKeluar = sch.jamKeluar.take(AppConstants.Bounds.TIME_HH_MM_LEN),
                matakuliah = sch.matakuliah
            )
        }
        return null
    }

    fun findSelfAssignedScheduleConflict(selectedSchedules: List<JadwalDto>): Pair<JadwalDto, JadwalDto>? {
        for (i in selectedSchedules.indices) {
            val a = selectedSchedules[i]
            for (j in i + 1 until selectedSchedules.size) {
                val b = selectedSchedules[j]
                if (a.hari.trim().equals(b.hari.trim(), ignoreCase = true) &&
                    timesOverlap(a.jamMasuk, a.jamKeluar, b.jamMasuk, b.jamKeluar)
                ) {
                    return a to b
                }
            }
        }
        return null
    }
}
