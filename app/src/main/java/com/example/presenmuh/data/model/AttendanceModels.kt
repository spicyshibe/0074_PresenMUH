package com.example.presenmuh.data.model

import com.google.gson.annotations.SerializedName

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
    @SerializedName("available_materi") val availableMateri: List<MateriOptionDto> = emptyList()
)

data class PresensiDto(
    val id: Int = 0,
    @SerializedName("id_jadwal") val idJadwal: Int = 0,
    @SerializedName("id_asisten") val idAsisten: Int = 0,
    @SerializedName("pertemuan_ke") val pertemuanKe: Int = 1,
    val tanggal: String = "",
    @SerializedName("jam_masuk") val jamMasuk: String = "",
    @SerializedName("jam_keluar") val jamKeluar: String? = null,
    @SerializedName("status_kehadiran") val statusKehadiran: String = "HADIR",
    @SerializedName("catatan_kegiatan") val catatanKegiatan: String? = null,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null,
    val matakuliah: String? = null,
    val kelas: String? = null,
    val ruangan: String? = null,
    @SerializedName("nama_asisten") val namaAsisten: String? = null,
    @SerializedName("nim_asisten") val nimAsisten: String? = null,
    @SerializedName("materi_list") val materiList: List<MateriOptionDto> = emptyList()
)

data class PresensiRequest(
    @SerializedName("id_jadwal") val idJadwal: Int? = null,
    @SerializedName("pertemuan_ke") val pertemuanKe: Int,
    val tanggal: String? = null,
    @SerializedName("jam_masuk") val jamMasuk: String? = null,
    @SerializedName("jam_keluar") val jamKeluar: String? = null,
    @SerializedName("status_kehadiran") val statusKehadiran: String = "HADIR",
    @SerializedName("catatan_kegiatan") val catatanKegiatan: String? = null,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null,
    @SerializedName("materi_ids") val materiIds: List<Int> = emptyList()
)

data class RekapPresensiLogDto(
    val id: Int = 0,
    @SerializedName("id_jadwal") val idJadwal: Int = 0,
    @SerializedName("pertemuan_ke") val pertemuanKe: Int = 1,
    val tanggal: String = "",
    @SerializedName("jam_masuk") val jamMasuk: String = "",
    @SerializedName("jam_keluar") val jamKeluar: String? = null,
    @SerializedName("status_kehadiran") val statusKehadiran: String = "HADIR",
    @SerializedName("catatan_kegiatan") val catatanKegiatan: String? = null,
    @SerializedName("materi_titles") val materiTitles: String = ""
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
    @SerializedName("email_asisten") val emailAsisten: String = "",
    @SerializedName("total_hadir") val totalHadir: Int = 0,
    @SerializedName("total_izin") val totalIzin: Int = 0,
    @SerializedName("total_sakit") val totalSakit: Int = 0,
    @SerializedName("total_sesi_terlaksana") val totalSesiTerlaksana: Int = 0,
    @SerializedName("pertemuan_dibayar") val pertemuanDibayar: Int = 0,
    @SerializedName("riwayat_presensi") val riwayatPresensi: List<RekapPresensiLogDto> = emptyList()
)

data class RekapGajiDto(
    val id: Int = 0,
    @SerializedName("id_asisten") val idAsisten: Int = 0,
    @SerializedName("id_jadwal") val idJadwal: Int = 0,
    @SerializedName("jumlah_hadir") val jumlahHadir: Int = 0,
    @SerializedName("tarif_per_pertemuan") val tarifPerPertemuan: Long = 50000L,
    val bonus: Long = 0L,
    val potongan: Long = 0L,
    @SerializedName("total_gaji") val totalGaji: Long = 0L,
    val periode: String = "",
    @SerializedName("status_pembayaran") val statusPembayaran: String = "BELUM_DIBAYAR",
    val catatan: String? = null,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null,
    @SerializedName("nama_asisten") val namaAsisten: String = "",
    @SerializedName("nim_asisten") val nimAsisten: String = "",
    @SerializedName("email_asisten") val emailAsisten: String = "",
    val matakuliah: String = "",
    val kelas: String = "",
    val hari: String = "",
    @SerializedName("target_pertemuan") val targetPertemuan: Int = 8,
    @SerializedName("raw_hadir_count") val rawHadirCount: Int = 0,
    @SerializedName("raw_sesi_count") val rawSesiCount: Int = 0
)

data class RekapGajiMutationRequest(
    @SerializedName("id_jadwal") val idJadwal: Int? = null,
    val periode: String,
    val bonus: Long = 0L,
    val potongan: Long = 0L,
    @SerializedName("status_pembayaran") val statusPembayaran: String = "BELUM_DIBAYAR",
    val catatan: String? = null,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null
)

data class UpdatePaymentStatusRequest(
    @SerializedName("status_pembayaran") val statusPembayaran: String
)
