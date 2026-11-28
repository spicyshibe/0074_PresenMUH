package com.example.presenmuh.data.model

import com.google.gson.annotations.SerializedName

data class ActiveStudentDto(
    @SerializedName("id_siswa") val idSiswa: Int = 0,
    @SerializedName("nama_siswa") val namaSiswa: String = "",
    @SerializedName("nim_siswa") val nimSiswa: String = ""
)

data class MateriOptionDto(
    val id: Int = 0,
    @SerializedName("pertemuan_ke") val pertemuanKe: Int = 1,
    @SerializedName("judul_materi") val judulMateri: String = ""
)

data class PresensiPrepareDto(
    val jadwal: JadwalDto = JadwalDto(),
    @SerializedName("next_pertemuan_ke") val nextPertemuanKe: Int = 1,
    @SerializedName("server_tanggal") val serverTanggal: String = "",
    @SerializedName("server_jam_masuk") val serverJamMasuk: String = "",
    @SerializedName("active_students") val activeStudents: List<ActiveStudentDto> = emptyList(),
    @SerializedName("available_materi") val availableMateri: List<MateriOptionDto> = emptyList()
)

data class PresensiDetailDto(
    val id: Int = 0,
    @SerializedName("id_presensi") val idPresensi: Int = 0,
    @SerializedName("id_siswa") val idSiswa: Int = 0,
    @SerializedName("status_kehadiran") val statusKehadiran: String = "HADIR",
    val keterangan: String? = null,
    @SerializedName("nama_siswa") val namaSiswa: String = "",
    @SerializedName("nim_siswa") val nimSiswa: String = ""
)

data class PresensiDto(
    val id: Int = 0,
    @SerializedName("id_jadwal") val idJadwal: Int = 0,
    @SerializedName("id_asisten") val idAsisten: Int = 0,
    @SerializedName("pertemuan_ke") val pertemuanKe: Int = 1,
    val tanggal: String = "",
    @SerializedName("jam_masuk") val jamMasuk: String = "",
    @SerializedName("catatan_kegiatan") val catatanKegiatan: String? = null,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null,
    val matakuliah: String? = null,
    val kelas: String? = null,
    @SerializedName("nama_asisten") val namaAsisten: String? = null,
    @SerializedName("hadir_count") val hadirCount: Int = 0,
    @SerializedName("izin_count") val izinCount: Int = 0,
    @SerializedName("sakit_count") val sakitCount: Int = 0,
    @SerializedName("alpa_count") val alpaCount: Int = 0,
    @SerializedName("materi_list") val materiList: List<MateriOptionDto> = emptyList(),
    val details: List<PresensiDetailDto> = emptyList()
)

data class PresensiDetailInput(
    @SerializedName("id_siswa") val idSiswa: Int,
    @SerializedName("status_kehadiran") val statusKehadiran: String,
    val keterangan: String? = null
)

data class PresensiRequest(
    @SerializedName("id_jadwal") val idJadwal: Int? = null,
    @SerializedName("pertemuan_ke") val pertemuanKe: Int,
    val tanggal: String? = null,
    @SerializedName("jam_masuk") val jamMasuk: String? = null,
    @SerializedName("catatan_kegiatan") val catatanKegiatan: String? = null,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null,
    @SerializedName("materi_ids") val materiIds: List<Int> = emptyList(),
    val details: List<PresensiDetailInput> = emptyList()
)

data class SiswaSummaryDto(
    @SerializedName("id_siswa") val idSiswa: Int = 0,
    @SerializedName("nama_siswa") val namaSiswa: String = "",
    @SerializedName("nim_siswa") val nimSiswa: String = "",
    @SerializedName("status_enrollment") val statusEnrollment: String = "NONAKTIF",
    @SerializedName("total_hadir") val totalHadir: Int = 0,
    @SerializedName("total_izin") val totalIzin: Int = 0,
    @SerializedName("total_sakit") val totalSakit: Int = 0,
    @SerializedName("total_alpa") val totalAlpa: Int = 0
)

data class RekapKehadiranDto(
    val id: Int = 0,
    val matakuliah: String = "",
    val kelas: String = "",
    val hari: String = "",
    @SerializedName("jam_mulai") val jamMulai: String = "",
    @SerializedName("jam_selesai") val jamSelesai: String = "",
    val ruangan: String = "",
    @SerializedName("target_pertemuan") val targetPertemuan: Int = 8,
    @SerializedName("id_asisten") val idAsisten: Int = 0,
    @SerializedName("nama_asisten") val namaAsisten: String = "",
    @SerializedName("nim_asisten") val nimAsisten: String = "",
    @SerializedName("total_pertemuan_terlaksana") val totalPertemuanTerlaksana: Int = 0,
    @SerializedName("siswa_summary") val siswaSummary: List<SiswaSummaryDto> = emptyList()
)

data class RekapGajiDto(
    val id: Int = 0,
    @SerializedName("id_asisten") val idAsisten: Int = 0,
    @SerializedName("id_jadwal") val idJadwal: Int = 0,
    @SerializedName("jumlah_hadir") val jumlahHadir: Int = 0,
    @SerializedName("tarif_per_pertemuan") val tarifPerPertemuan: Long = 50000L,
    @SerializedName("total_gaji") val totalGaji: Long = 0L,
    val periode: String = "",
    @SerializedName("status_pembayaran") val statusPembayaran: String = "BELUM_DIBAYAR",
    @SerializedName("nama_asisten") val namaAsisten: String = "",
    @SerializedName("nim_asisten") val nimAsisten: String = "",
    val matakuliah: String = "",
    val kelas: String = "",
    @SerializedName("target_pertemuan") val targetPertemuan: Int = 8,
    @SerializedName("raw_sesi_count") val rawSesiCount: Int = 0
)

data class UpdatePaymentStatusRequest(
    @SerializedName("status_pembayaran") val statusPembayaran: String
)

data class SiswaClassDto(
    @SerializedName("enrollment_id") val enrollmentId: Int = 0,
    @SerializedName("status_enrollment") val statusEnrollment: String = "NONAKTIF",
    @SerializedName("tanggal_enroll") val tanggalEnroll: String = "",
    @SerializedName("catatan_enroll") val catatanEnroll: String? = null,
    @SerializedName("id_jadwal") val idJadwal: Int = 0,
    val matakuliah: String = "",
    val kelas: String = "",
    val hari: String = "",
    @SerializedName("jam_mulai") val jamMulai: String = "",
    @SerializedName("jam_selesai") val jamSelesai: String = "",
    val ruangan: String = "",
    @SerializedName("target_pertemuan") val targetPertemuan: Int = 8,
    @SerializedName("nama_asisten") val namaAsisten: String = ""
)

data class SiswaAttendanceHistoryDto(
    val id: Int = 0,
    @SerializedName("status_kehadiran") val statusKehadiran: String = "HADIR",
    val keterangan: String? = null,
    @SerializedName("id_presensi") val idPresensi: Int = 0,
    @SerializedName("id_jadwal") val idJadwal: Int = 0,
    @SerializedName("pertemuan_ke") val pertemuanKe: Int = 1,
    val tanggal: String = "",
    @SerializedName("jam_masuk") val jamMasuk: String = "",
    @SerializedName("catatan_kegiatan") val catatanKegiatan: String? = null,
    val matakuliah: String = "",
    val kelas: String = "",
    @SerializedName("nama_asisten") val namaAsisten: String = ""
)
