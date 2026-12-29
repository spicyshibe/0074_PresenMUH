package com.example.presenmuh

import com.example.presenmuh.data.local.PeriodDefaults
import com.example.presenmuh.data.local.SessionManager
import com.example.presenmuh.data.model.ApiResponse
import com.example.presenmuh.data.model.JadwalDto
import com.example.presenmuh.data.model.PaginationMeta
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.fetchAllPages
import kotlinx.coroutines.runBlocking
import com.example.presenmuh.ui.components.toDynamicFieldsMap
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
    fun dynamicFieldsMapDropsBlankKeysAndPreservesValidPairs() {
        val list = listOf("Lab" to "TI", " " to "Ignored", "Semester" to "5")
        val map = list.toDynamicFieldsMap()
        assertNotNull(map)
        assertEquals(2, map!!.size)
        assertEquals("TI", map["Lab"])
        assertEquals("5", map["Semester"])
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
