package com.example.presenmuh.data.model

import com.google.gson.annotations.SerializedName

data class JadwalDto(
    val id: Int = 0,
    @SerializedName("id_asisten") val idAsisten: Int = 0,
    val matakuliah: String = "",
    val kelas: String = "",
    val hari: String = "",
    @SerializedName("jam_mulai") val jamMulai: String = "",
    @SerializedName("jam_selesai") val jamSelesai: String = "",
    val ruangan: String = "",
    @SerializedName("target_pertemuan") val targetPertemuan: Int = 16,
    @SerializedName("tarif_per_pertemuan") val tarifPerPertemuan: Long = 50000L,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null,
    @SerializedName("nama_asisten") val namaAsisten: String? = null,
    @SerializedName("nim_asisten") val nimAsisten: String? = null,
    @SerializedName("pertemuan_count") val pertemuanCount: Int = 0,
    @SerializedName("hadir_count") val hadirCount: Int = 0,
    @SerializedName("sesi_terlaksana_count") val sesiTerlaksanaCount: Int = 0
)

data class JadwalRequest(
    @SerializedName("id_asisten") val idAsisten: Int? = null,
    val matakuliah: String,
    val kelas: String,
    val hari: String,
    @SerializedName("jam_mulai") val jamMulai: String,
    @SerializedName("jam_selesai") val jamSelesai: String,
    val ruangan: String,
    @SerializedName("target_pertemuan") val targetPertemuan: Int = 16,
    @SerializedName("tarif_per_pertemuan") val tarifPerPertemuan: Long = 50000L,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null
)

data class JadwalPertemuanDto(
    val id: Int = 0,
    @SerializedName("id_jadwal") val idJadwal: Int = 0,
    @SerializedName("pertemuan_ke") val pertemuanKe: Int = 1,
    val hari: String = "",
    @SerializedName("tanggal_pertemuan") val tanggalPertemuan: String = "",
    @SerializedName("jam_mulai") val jamMulai: String = "",
    @SerializedName("jam_selesai") val jamSelesai: String = "",
    val ruangan: String = "",
    @SerializedName("judul_materi") val judulMateri: String = "",
    @SerializedName("deskripsi_materi") val deskripsiMateri: String? = null,
    @SerializedName("catatan_perubahan") val catatanPerubahan: String? = null,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null,
    val matakuliah: String? = null,
    val kelas: String? = null,
    @SerializedName("status_presensi") val statusPresensi: String? = null
)

data class JadwalPertemuanMutationRequest(
    @SerializedName("pertemuan_ke") val pertemuanKe: Int? = null,
    val hari: String,
    @SerializedName("tanggal_pertemuan") val tanggalPertemuan: String? = null,
    @SerializedName("jam_mulai") val jamMulai: String,
    @SerializedName("jam_selesai") val jamSelesai: String,
    val ruangan: String,
    @SerializedName("judul_materi") val judulMateri: String,
    @SerializedName("deskripsi_materi") val deskripsiMateri: String? = null,
    @SerializedName("catatan_perubahan") val catatanPerubahan: String? = null,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null
)
