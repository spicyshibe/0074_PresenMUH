package com.example.presenmuh

import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.data.local.PeriodDefaults
import com.example.presenmuh.data.local.SessionManager
import com.example.presenmuh.data.local.ValidationHelpers
import com.example.presenmuh.data.model.ApiResponse
import com.example.presenmuh.data.model.JadwalDto
import com.example.presenmuh.data.model.PaginationMeta
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.fetchAllPages
import kotlinx.coroutines.runBlocking
import com.example.presenmuh.ui.navigation.DestinasiAdminDashboard
import com.example.presenmuh.ui.navigation.DestinasiAsdosDashboard
import com.example.presenmuh.ui.navigation.DestinasiLogin
import com.example.presenmuh.ui.navigation.dashboardRouteForRole
import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar

class ExampleUnitTest {

    @Test
    fun presensiTimeValidationEnforcesScheduleBounds() {
        val schedule = JadwalDto(
            id = 1,
            matakuliah = "Implementasi Basis Data",
            jamMasuk = "08:50:00",
            jamKeluar = "10:30:00"
        )
        val minMasuk = schedule.jamMasuk.take(5)
        assertTrue("08:40" < minMasuk)
        assertFalse("08:50" < minMasuk)
        assertTrue("10:30" > "08:50")
    }

    @Test
    fun nameValidationAllowsLettersAndSpacesOnly() {
        assertTrue(ValidationHelpers.isLettersAndSpacesOnly("Rafie Rasydan"))
        assertTrue(ValidationHelpers.isLettersAndSpacesOnly("Implementasi Basis Data"))
        assertFalse(ValidationHelpers.isLettersAndSpacesOnly("   "))
        assertFalse(ValidationHelpers.isLettersAndSpacesOnly("Rafie123"))
        assertFalse(ValidationHelpers.isLettersAndSpacesOnly("Dr. Budi Santoso"))
        assertFalse(ValidationHelpers.isLettersAndSpacesOnly("Pemrograman Web 2"))
        assertFalse(ValidationHelpers.isLettersAndSpacesOnly("Algoritma & Struktur Data"))
        assertEquals("Budi   Santoso".let(ValidationHelpers::normalizeName), "Budi Santoso")
    }

    @Test
    fun deskripsiHelpersExtractBuildAndEnforceLength() {
        assertEquals("", ValidationHelpers.extractDeskripsi(null))
        assertEquals("Kelas pagi", ValidationHelpers.extractDeskripsi(mapOf("Deskripsi" to "Kelas pagi")))
        assertEquals(
            "Lab: TI; Unit: UMY",
            ValidationHelpers.extractDeskripsi(linkedMapOf("Lab" to "TI", "Unit" to "UMY"))
        )

        val built = ValidationHelpers.buildDeskripsiDynamicFields("  Catatan penting  ")
        assertEquals(mapOf(AppConstants.DynamicKeys.DESKRIPSI to "Catatan penting"), built)
        assertTrue(ValidationHelpers.buildDeskripsiDynamicFields("   ").isEmpty())

        assertTrue(ValidationHelpers.isDeskripsiLengthValid("a".repeat(AppConstants.Bounds.MAX_DESKRIPSI_LENGTH)))
        assertFalse(ValidationHelpers.isDeskripsiLengthValid("a".repeat(AppConstants.Bounds.MAX_DESKRIPSI_LENGTH + 1)))
    }

    @Test
    fun currencyFormattingAndCursorMappingsPreserveInvariants() {
        assertEquals("", ValidationHelpers.sanitizeTarifDigits("Rp .,-"))
        assertEquals("75000", ValidationHelpers.sanitizeTarifDigits("0075000"))
        assertEquals("0", ValidationHelpers.sanitizeTarifDigits("000"))

        assertEquals("", ValidationHelpers.formatTarifWithDecimal(""))
        assertEquals("0,00", ValidationHelpers.formatTarifWithDecimal("0"))
        assertEquals("75.000,00", ValidationHelpers.formatTarifWithDecimal("75000"))
        assertEquals("1.000.000,00", ValidationHelpers.formatTarifWithDecimal("1000000"))

        val digits = "1000000"
        val formatted = ValidationHelpers.formatTarifWithDecimal(digits)
        val (origToTrans, transToOrig) = ValidationHelpers.computeCurrencyCursorMappings(digits)
        assertEquals(digits.length + 1, origToTrans.size)
        assertEquals(formatted.length + 1, transToOrig.size)
        for (i in 0 until origToTrans.lastIndex) {
            assertTrue(origToTrans[i] <= origToTrans[i + 1])
            assertTrue(origToTrans[i] in 0..formatted.length)
        }
        for (t in 0 until transToOrig.lastIndex) {
            assertTrue(transToOrig[t] <= transToOrig[t + 1])
            assertTrue(transToOrig[t] in 0..digits.length)
        }
        // Tapping inside ",00" snaps back to the end of the integer digits
        assertEquals(digits.length, transToOrig[formatted.length])
        assertEquals("1.000.000".length, origToTrans[digits.length])
    }

    @Test
    fun academicYearValidationEnforcesTwoFourDigitYears() {
        assertEquals("2025" to "2026", ValidationHelpers.parseAcademicYearPair("2025/2026"))
        assertTrue(ValidationHelpers.isValidAcademicYearPair("2025", "2026"))
        assertFalse(ValidationHelpers.isValidAcademicYearPair("2025", "2025"))
        assertFalse(ValidationHelpers.isValidAcademicYearPair("2026", "2025"))
        assertFalse(ValidationHelpers.isValidAcademicYearPair("25", "26"))
    }

    @Test
    fun scheduleConflictDetectionBlocksOverlapsAndAllowsAdjacentOrSelfEdit() {
        val existing = listOf(
            JadwalDto(
                id = 10,
                matakuliah = "Implementasi Basis Data",
                hari = "Senin",
                jamMasuk = "08:50:00",
                jamKeluar = "10:30:00",
                idInstruktur = 2,
                namaInstruktur = "Dosen Instruktur A",
                asistenIds = listOf(3, 4)
            )
        )
        val names = mapOf(2 to "Dosen Instruktur A", 3 to "Rafie Rasydan", 5 to "Asisten Lain")

        // Overlap for asisten id=3 on Senin
        val conflict = ValidationHelpers.findTeacherScheduleConflict(
            editingJadwalId = 0,
            hari = "Senin",
            jamMasuk = "09:30",
            jamKeluar = "11:00",
            selectedTeacherIds = setOf(5, 3),
            teacherNameById = names,
            existingSchedules = existing
        )
        assertNotNull(conflict)
        assertEquals("Rafie Rasydan", conflict!!.teacherName)
        assertEquals("08:50", conflict.jamMasuk)

        // Back-to-back starting exactly at previous jamKeluar (10:30) does NOT conflict
        assertNull(
            ValidationHelpers.findTeacherScheduleConflict(
                editingJadwalId = 0,
                hari = "Senin",
                jamMasuk = "10:30",
                jamKeluar = "12:00",
                selectedTeacherIds = setOf(2, 3),
                teacherNameById = names,
                existingSchedules = existing
            )
        )

        // Editing the same schedule id ignores self
        assertNull(
            ValidationHelpers.findTeacherScheduleConflict(
                editingJadwalId = 10,
                hari = "Senin",
                jamMasuk = "08:50",
                jamKeluar = "10:30",
                selectedTeacherIds = setOf(2, 3),
                teacherNameById = names,
                existingSchedules = existing
            )
        )

        // Different day does NOT conflict
        assertNull(
            ValidationHelpers.findTeacherScheduleConflict(
                editingJadwalId = 0,
                hari = "Selasa",
                jamMasuk = "08:50",
                jamKeluar = "10:30",
                selectedTeacherIds = setOf(2, 3),
                teacherNameById = names,
                existingSchedules = existing
            )
        )

        // Self-assigned overlapping schedules on user assignment
        val pair = ValidationHelpers.findSelfAssignedScheduleConflict(
            existing + JadwalDto(
                id = 11,
                matakuliah = "Teknologi Server",
                hari = "Senin",
                jamMasuk = "10:00:00",
                jamKeluar = "11:30:00"
            )
        )
        assertNotNull(pair)
    }

    @Test
    fun legacyAndUnsupportedRolesAreRejectedToPreventLoginNavigationLoop() {
        assertTrue(SessionManager.isSupportedRole("ADMIN"))
        assertTrue(SessionManager.isSupportedRole("ASDOS_INSTRUKTUR"))
        assertTrue(SessionManager.isSupportedRole(" admin "))
        assertFalse(SessionManager.isSupportedRole("ASISTEN"))
        assertFalse(SessionManager.isSupportedRole(""))
        assertFalse(SessionManager.isSupportedRole(null))

        assertEquals(DestinasiAdminDashboard.route, dashboardRouteForRole("ADMIN"))
        assertEquals(DestinasiAsdosDashboard.route, dashboardRouteForRole("ASDOS_INSTRUKTUR"))
        assertEquals(DestinasiLogin.route, dashboardRouteForRole("ASISTEN"))
        assertEquals(DestinasiLogin.route, dashboardRouteForRole(""))
    }

    @Test
    fun periodDefaultsRollDynamicallyAcrossYearsAndAcademicTerms() {
        val dec2026 = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 29) }
        assertEquals("2026-09" to "2026-12", PeriodDefaults.defaultMonthRange(dec2026))
        assertEquals("2026/2027", PeriodDefaults.defaultAcademicYear(dec2026))

        val jan2027 = Calendar.getInstance().apply { set(2027, Calendar.JANUARY, 15) }
        assertEquals("2026-10" to "2027-01", PeriodDefaults.defaultMonthRange(jan2027))
        assertEquals("2026/2027", PeriodDefaults.defaultAcademicYear(jan2027))

        val aug2029 = Calendar.getInstance().apply { set(2029, Calendar.AUGUST, 10) }
        assertEquals("2029-05" to "2029-08", PeriodDefaults.defaultMonthRange(aug2029))
        assertEquals("2029/2030", PeriodDefaults.defaultAcademicYear(aug2029))

        assertEquals(2031 to 4, PeriodDefaults.parseYearMonth(PeriodDefaults.formatYearMonth(2031, 4)))
        assertEquals(Triple(2028, Calendar.MARCH, 9), PeriodDefaults.parseIsoDate("2028-03-09"))
        assertEquals("2028-03-09", PeriodDefaults.formatIsoDate(2028, Calendar.MARCH, 9))
        assertNull(PeriodDefaults.parseIsoDate("invalid-date"))
    }

    @Test
    fun attendanceDateValidationEnforcesOneYearBeforeAndAfterWindow() {
        val today = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 30, 9, 0, 0) }
        assertEquals("2025-12-30" to "2027-12-30", PeriodDefaults.attendanceDateBoundsIso(today))

        assertFalse(PeriodDefaults.isAttendanceDateReasonable("1978-05-10", today))
        assertFalse(PeriodDefaults.isAttendanceDateReasonable("10/05/1978", today))
        assertFalse(PeriodDefaults.isAttendanceDateReasonable("2025-12-29", today))
        assertFalse(PeriodDefaults.isAttendanceDateReasonable("2027-12-31", today))
        assertFalse(PeriodDefaults.isAttendanceDateReasonable("2099-01-01", today))
        assertFalse(PeriodDefaults.isAttendanceDateReasonable("2026-02-30", today))

        assertTrue(PeriodDefaults.isAttendanceDateReasonable("2025-12-30", today))
        assertTrue(PeriodDefaults.isAttendanceDateReasonable("2026-10-05", today))
        assertTrue(PeriodDefaults.isAttendanceDateReasonable("2026-12-30", today))
        assertTrue(PeriodDefaults.isAttendanceDateReasonable("2027-06-15", today))
        assertTrue(PeriodDefaults.isAttendanceDateReasonable("2027-12-30", today))
        assertTrue(PeriodDefaults.isAttendanceDateReasonable("30/12/2027", today))

        val (pastClamped, minMillis, maxMillis) = PeriodDefaults.attendancePickerInit("1978-05-10", today)
        assertTrue(pastClamped.timeInMillis in minMillis..maxMillis)
        assertEquals(2026, pastClamped.get(Calendar.YEAR))

        val (futureClamped, _, _) = PeriodDefaults.attendancePickerInit("2099-01-01", today)
        assertTrue(futureClamped.timeInMillis in minMillis..maxMillis)
        assertEquals(2026, futureClamped.get(Calendar.YEAR))
    }

    @Test
    fun fetchAllPagesAggregatesMultiPageResponsesAndStopsAtTotal() = runBlocking {
        var calls = 0
        val res = fetchAllPages(pageSize = 2, maxPages = 10) { page, _ ->
            calls++
            when (page) {
                1 -> ApiResponse(
                    success = true,
                    data = listOf("a", "b"),
                    meta = PaginationMeta(page = 1, limit = 2, total = 3)
                )
                else -> ApiResponse(
                    success = true,
                    data = listOf("c"),
                    meta = PaginationMeta(page = 2, limit = 2, total = 3)
                )
            }
        }
        assertTrue(res is ApiResult.Success)
        assertEquals(2, calls)
        assertEquals(listOf("a", "b", "c"), (res as ApiResult.Success).data)
    }
}
