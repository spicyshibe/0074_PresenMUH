package com.example.presenmuh.data.model

import com.example.presenmuh.data.local.AppConstants
import com.google.gson.annotations.SerializedName

data class AsdosScheduleDto(
    val id: Int = 0,
    @SerializedName("id_matakuliah") val idMatakuliah: Int = 0,
    val hari: String = "",
    @SerializedName("jam_masuk") val jamMasuk: String = "",
    @SerializedName("jam_keluar") val jamKeluar: String = "",
    val kelas: String? = null,
    val ruangan: String = "",
    val matakuliah: String = "",
    val semester: Int = 1,
    @SerializedName("tahun_ajaran") val tahunAjaran: String = "",
    val sks: Int = 2,
    @SerializedName("peran_di_kelas") val peranDiKelas: String = AppConstants.TeacherStatus.ASISTEN,
    @SerializedName("sudah_presensi_hari_ini") val sudahPresensiHariIni: Boolean = false
)

data class ReminderDto(
    val type: String = "",
    val title: String = "",
    val message: String = "",
    @SerializedName("action_label") val actionLabel: String = "",
    @SerializedName("action_route") val actionRoute: String = "",
    @SerializedName("jadwal_id") val jadwalId: Int? = null,
    val matakuliah: String? = null,
    @SerializedName("jam_masuk") val jamMasuk: String? = null
)

data class AsdosDashboardData(
    val schedules: List<AsdosScheduleDto> = emptyList(),
    val reminder: ReminderDto? = null
)

data class TarifGajiDto(
    val id: Int = 0,
    @SerializedName("status_pengajar") val statusPengajar: String = "",
    @SerializedName("nominal_per_pertemuan") val nominalPerPertemuan: Long = 0L,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class UpdateTarifRequest(
    @SerializedName("nominal_per_pertemuan") val nominalPerPertemuan: Long
)

data class AdminAttendanceSummaryDto(
    @SerializedName("id_user") val idUser: Int = 0,
    val nama: String = "",
    val status: String? = null,
    @SerializedName("id_jadwal") val idJadwal: Int = 0,
    val matakuliah: String = "",
    val kelas: String = AppConstants.Format.SHORT_DASH,
    @SerializedName("total_kehadiran") val totalKehadiran: Int = 0
)

data class AdminDashboardData(
    @SerializedName("attendance_summary") val attendanceSummary: List<AdminAttendanceSummaryDto> = emptyList(),
    @SerializedName("tarif_gaji") val tarifGaji: List<TarifGajiDto> = emptyList()
)

data class PresensiDto(
    val id: Int = 0,
    @SerializedName("id_jadwal") val idJadwal: Int = 0,
    @SerializedName("id_user") val idUser: Int = 0,
    val tanggal: String = "",
    val materi: String = "",
    @SerializedName("jam_masuk") val jamMasuk: String = "",
    @SerializedName("jam_keluar") val jamKeluar: String = "",
    val matakuliah: String = "",
    val semester: Int = 1,
    @SerializedName("tahun_ajaran") val tahunAjaran: String = "",
    @SerializedName("hari_jadwal") val hariJadwal: String = "",
    @SerializedName("jadwal_jam_masuk") val jadwalJamMasuk: String = "",
    @SerializedName("jadwal_jam_keluar") val jadwalJamKeluar: String = "",
    val kelas: String? = null,
    val ruangan: String = "",
    val nama: String = "",
    val username: String = "",
    val status: String? = null,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null
)

data class PresensiRequest(
    @SerializedName("id_jadwal") val idJadwal: Int,
    val tanggal: String,
    val materi: String,
    @SerializedName("jam_masuk") val jamMasuk: String,
    @SerializedName("jam_keluar") val jamKeluar: String,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null
)

data class RekapGajiRowDto(
    @SerializedName("id_user") val idUser: Int = 0,
    val nama: String = "",
    @SerializedName("status_pengajar") val statusPengajar: String = "",
    @SerializedName("id_jadwal") val idJadwal: Int = 0,
    val matakuliah: String = "",
    val semester: Int = 1,
    @SerializedName("tahun_ajaran") val tahunAjaran: String = "",
    val tanggal: String = "",
    @SerializedName("total_kehadiran") val totalKehadiran: Int = 0,
    @SerializedName("tarif_per_pertemuan") val tarifPerPertemuan: Long = 0L,
    @SerializedName("total_gaji") val totalGaji: Long = 0L
)

data class RekapGajiMetaDto(
    @SerializedName("bulan_awal") val bulanAwal: String = "",
    @SerializedName("bulan_akhir") val bulanAkhir: String = "",
    @SerializedName("total_rows") val totalRows: Int = 0,
    @SerializedName("grand_total_gaji") val grandTotalGaji: Long = 0L
)

data class CetakGajiRequest(
    @SerializedName("bulan_awal") val bulanAwal: String,
    @SerializedName("bulan_akhir") val bulanAkhir: String,
    val q: String? = null,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null
)

data class RekapArsipDto(
    val id: Int = 0,
    @SerializedName("id_user") val idUser: Int = 0,
    @SerializedName("id_jadwal") val idJadwal: Int = 0,
    val nama: String = "",
    val matakuliah: String = "",
    val semester: Int = 1,
    @SerializedName("tahun_ajaran") val tahunAjaran: String = "",
    @SerializedName("status_pengajar") val statusPengajar: String = "",
    @SerializedName("bulan_awal") val bulanAwal: String = "",
    @SerializedName("bulan_akhir") val bulanAkhir: String = "",
    @SerializedName("tanggal_rekap") val tanggalRekap: String = "",
    @SerializedName("total_kehadiran") val totalKehadiran: Int = 0,
    @SerializedName("tarif_saat_cetak") val tarifSaatCetak: Long = 0L,
    @SerializedName("total_gaji") val totalGaji: Long = 0L,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null,
    @SerializedName("printed_at") val printedAt: String = ""
)
