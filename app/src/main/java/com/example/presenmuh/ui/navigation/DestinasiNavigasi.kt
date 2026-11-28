package com.example.presenmuh.ui.navigation

import com.example.presenmuh.R

interface DestinasiNavigasi {
    val route: String
    val titleRes: Int
}

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val titleRes = R.string.title_login
}

object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
    override val titleRes = R.string.title_register
}

// === Role ADMIN ===
object DestinasiAdminDashboard : DestinasiNavigasi {
    override val route = "admin_dashboard"
    override val titleRes = R.string.title_admin_dashboard
}

object DestinasiSiswaList : DestinasiNavigasi {
    override val route = "siswa_list"
    override val titleRes = R.string.title_siswa_list
}

object DestinasiSiswaForm : DestinasiNavigasi {
    override val route = "siswa_form"
    override val titleRes = R.string.title_siswa_form
    const val userIdArg = "userId"
    val routeWithArgs = "$route/{$userIdArg}"
}

object DestinasiEnrollment : DestinasiNavigasi {
    override val route = "enrollment"
    override val titleRes = R.string.title_enrollment
}

object DestinasiAsistenManage : DestinasiNavigasi {
    override val route = "asisten_manage"
    override val titleRes = R.string.title_asisten_manage
}

object DestinasiAdminRekap : DestinasiNavigasi {
    override val route = "admin_rekap"
    override val titleRes = R.string.title_admin_rekap
}

// === Role ASISTEN ===
object DestinasiAsistenDashboard : DestinasiNavigasi {
    override val route = "asisten_dashboard"
    override val titleRes = R.string.title_asisten_dashboard
}

object DestinasiJadwalList : DestinasiNavigasi {
    override val route = "jadwal_list"
    override val titleRes = R.string.title_jadwal_list
}

object DestinasiJadwalForm : DestinasiNavigasi {
    override val route = "jadwal_form"
    override val titleRes = R.string.title_jadwal_form
    const val jadwalIdArg = "jadwalId"
    val routeWithArgs = "$route/{$jadwalIdArg}"
}

object DestinasiMateriList : DestinasiNavigasi {
    override val route = "materi_list"
    override val titleRes = R.string.title_materi_list
    const val jadwalIdArg = "jadwalId"
    val routeWithArgs = "$route/{$jadwalIdArg}"
}

object DestinasiMateriForm : DestinasiNavigasi {
    override val route = "materi_form"
    override val titleRes = R.string.title_materi_form
    const val jadwalIdArg = "jadwalId"
    const val materiIdArg = "materiId"
    val routeWithArgs = "$route/{$jadwalIdArg}/{$materiIdArg}"
}

object DestinasiPresensiList : DestinasiNavigasi {
    override val route = "presensi_list"
    override val titleRes = R.string.title_presensi_list
    const val jadwalIdArg = "jadwalId"
    val routeWithArgs = "$route/{$jadwalIdArg}"
}

object DestinasiPresensiForm : DestinasiNavigasi {
    override val route = "presensi_form"
    override val titleRes = R.string.title_presensi_form
    const val jadwalIdArg = "jadwalId"
    const val presensiIdArg = "presensiId"
    val routeWithArgs = "$route/{$jadwalIdArg}/{$presensiIdArg}"
}

object DestinasiAsistenGaji : DestinasiNavigasi {
    override val route = "asisten_gaji"
    override val titleRes = R.string.title_asisten_gaji
}

// === Role SISWA ===
object DestinasiSiswaDashboard : DestinasiNavigasi {
    override val route = "siswa_dashboard"
    override val titleRes = R.string.title_siswa_dashboard
}
