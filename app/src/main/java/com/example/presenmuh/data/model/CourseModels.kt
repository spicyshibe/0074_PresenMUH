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
    @SerializedName("target_pertemuan") val targetPertemuan: Int = 8,
    @SerializedName("tarif_per_pertemuan") val tarifPerPertemuan: Long = 50000L,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null,
    @SerializedName("nama_asisten") val namaAsisten: String? = null,
    @SerializedName("nim_asisten") val nimAsisten: String? = null,
    @SerializedName("siswa_aktif_count") val siswaAktifCount: Int = 0,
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
    @SerializedName("target_pertemuan") val targetPertemuan: Int = 8,
    @SerializedName("tarif_per_pertemuan") val tarifPerPertemuan: Long = 50000L,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null
)

data class MateriDto(
    val id: Int = 0,
    @SerializedName("id_jadwal") val idJadwal: Int = 0,
    @SerializedName("pertemuan_ke") val pertemuanKe: Int = 1,
    @SerializedName("judul_materi") val judulMateri: String = "",
    val deskripsi: String? = null,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null,
    val matakuliah: String? = null,
    val kelas: String? = null
)

data class MateriRequest(
    @SerializedName("id_jadwal") val idJadwal: Int,
    @SerializedName("pertemuan_ke") val pertemuanKe: Int,
    @SerializedName("judul_materi") val judulMateri: String,
    val deskripsi: String? = null,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null
)

data class EnrollmentDto(
    val id: Int = 0,
    @SerializedName("id_siswa") val idSiswa: Int = 0,
    @SerializedName("id_jadwal") val idJadwal: Int = 0,
    @SerializedName("tanggal_enroll") val tanggalEnroll: String = "",
    val status: String = "NONAKTIF",
    @SerializedName("catatan_enroll") val catatanEnroll: String? = null,
    @SerializedName("nama_siswa") val namaSiswa: String? = null,
    @SerializedName("nim_siswa") val nimSiswa: String? = null,
    @SerializedName("email_siswa") val emailSiswa: String? = null,
    val matakuliah: String? = null,
    val kelas: String? = null
)

data class EnrollmentCreateRequest(
    @SerializedName("id_siswa") val idSiswa: Int,
    @SerializedName("id_jadwal") val idJadwal: Int,
    @SerializedName("catatan_enroll") val catatanEnroll: String? = null
)

data class EnrollmentUpdateRequest(
    val status: String,
    @SerializedName("catatan_enroll") val catatanEnroll: String? = null
)
