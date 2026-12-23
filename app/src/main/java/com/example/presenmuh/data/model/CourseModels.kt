package com.example.presenmuh.data.model

import com.google.gson.annotations.SerializedName

data class MatakuliahDto(
    val id: Int = 0,
    @SerializedName("nama_matakuliah") val namaMatakuliah: String = "",
    val semester: Int = 1,
    @SerializedName("tahun_ajaran") val tahunAjaran: String = "",
    val sks: Int = 2,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null
)

data class MatakuliahRequest(
    @SerializedName("nama_matakuliah") val namaMatakuliah: String,
    val semester: Int,
    @SerializedName("tahun_ajaran") val tahunAjaran: String,
    val sks: Int,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null
)

data class TeacherMiniDto(
    val id: Int = 0,
    val nama: String = "",
    val username: String = ""
)

data class JadwalDto(
    val id: Int = 0,
    @SerializedName("id_matakuliah") val idMatakuliah: Int = 0,
    val matakuliah: String = "",
    val semester: Int = 1,
    @SerializedName("tahun_ajaran") val tahunAjaran: String = "",
    val sks: Int = 2,
    val hari: String = "",
    @SerializedName("jam_masuk") val jamMasuk: String = "",
    @SerializedName("jam_keluar") val jamKeluar: String = "",
    val kelas: String? = null,
    val ruangan: String = "",
    @SerializedName("id_instruktur") val idInstruktur: Int? = null,
    @SerializedName("nama_instruktur") val namaInstruktur: String? = null,
    @SerializedName("asisten_ids") val asistenIds: List<Int> = emptyList(),
    @SerializedName("nama_asisten") val namaAsisten: String = "",
    @SerializedName("asisten_list") val asistenList: List<TeacherMiniDto> = emptyList(),
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null
)

data class JadwalRequest(
    @SerializedName("id_matakuliah") val idMatakuliah: Int,
    val hari: String,
    @SerializedName("jam_masuk") val jamMasuk: String,
    @SerializedName("jam_keluar") val jamKeluar: String,
    val kelas: String? = null,
    val ruangan: String,
    @SerializedName("id_instruktur") val idInstruktur: Int? = null,
    @SerializedName("asisten_ids") val asistenIds: List<Int> = emptyList(),
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null
)
