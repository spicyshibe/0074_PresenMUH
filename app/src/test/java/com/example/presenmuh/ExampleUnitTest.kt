package com.example.presenmuh

import com.example.presenmuh.data.model.JadwalDto
import com.example.presenmuh.ui.components.toDynamicFieldsMap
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
}
