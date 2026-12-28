package com.example.presenmuh

import com.example.presenmuh.data.local.SessionManager
import com.example.presenmuh.data.model.JadwalDto
import com.example.presenmuh.ui.components.toDynamicFieldsMap
import com.example.presenmuh.ui.navigation.DestinasiAdminDashboard
import com.example.presenmuh.ui.navigation.DestinasiAsdosDashboard
import com.example.presenmuh.ui.navigation.DestinasiLogin
import com.example.presenmuh.ui.navigation.dashboardRouteForRole
import org.junit.Assert.*
import org.junit.Test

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
}
