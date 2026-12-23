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

// === Role ASDOS_INSTRUKTUR ===
object DestinasiAsdosDashboard : DestinasiNavigasi {
    override val route = "asdos_dashboard"
    override val titleRes = R.string.title_asdos_dashboard
}

object DestinasiAttendanceList : DestinasiNavigasi {
    override val route = "asdos_attendance_list"
    override val titleRes = R.string.title_asdos_attendance
}

object DestinasiAttendanceForm : DestinasiNavigasi {
    override val route = "asdos_attendance_form"
    override val titleRes = R.string.title_asdos_presensi_form
    const val presensiIdArg = "presensiId"
    val routeWithArgs = "$route/{$presensiIdArg}"
}

object DestinasiAttendanceDetail : DestinasiNavigasi {
    override val route = "asdos_attendance_detail"
    override val titleRes = R.string.title_asdos_presensi_detail
    const val presensiIdArg = "presensiId"
    val routeWithArgs = "$route/{$presensiIdArg}"
}

object DestinasiProfileView : DestinasiNavigasi {
    override val route = "asdos_profile_view"
    override val titleRes = R.string.title_asdos_profile
}

object DestinasiProfileEdit : DestinasiNavigasi {
    override val route = "asdos_profile_edit"
    override val titleRes = R.string.title_asdos_profile_edit
}

// === Role ADMIN ===
object DestinasiAdminDashboard : DestinasiNavigasi {
    override val route = "admin_dashboard"
    override val titleRes = R.string.title_admin_dashboard
}

object DestinasiManagePengguna : DestinasiNavigasi {
    override val route = "admin_pengguna_list"
    override val titleRes = R.string.title_manage_pengguna
}

object DestinasiPenggunaForm : DestinasiNavigasi {
    override val route = "admin_pengguna_form"
    override val titleRes = R.string.title_form_pengguna
    const val userIdArg = "userId"
    val routeWithArgs = "$route/{$userIdArg}"
}

object DestinasiPenggunaDetail : DestinasiNavigasi {
    override val route = "admin_pengguna_detail"
    override val titleRes = R.string.title_detail_pengguna
    const val userIdArg = "userId"
    val routeWithArgs = "$route/{$userIdArg}"
}

object DestinasiManageMatakuliah : DestinasiNavigasi {
    override val route = "admin_matakuliah_list"
    override val titleRes = R.string.title_manage_matakuliah
}

object DestinasiMatakuliahForm : DestinasiNavigasi {
    override val route = "admin_matakuliah_form"
    override val titleRes = R.string.title_form_matakuliah
    const val mkIdArg = "mkId"
    val routeWithArgs = "$route/{$mkIdArg}"
}

object DestinasiMatakuliahDetail : DestinasiNavigasi {
    override val route = "admin_matakuliah_detail"
    override val titleRes = R.string.title_detail_matakuliah
    const val mkIdArg = "mkId"
    val routeWithArgs = "$route/{$mkIdArg}"
}

object DestinasiManageJadwal : DestinasiNavigasi {
    override val route = "admin_jadwal_list"
    override val titleRes = R.string.title_manage_jadwal
}

object DestinasiJadwalForm : DestinasiNavigasi {
    override val route = "admin_jadwal_form"
    override val titleRes = R.string.title_form_jadwal
    const val jadwalIdArg = "jadwalId"
    val routeWithArgs = "$route/{$jadwalIdArg}"
}

object DestinasiJadwalDetail : DestinasiNavigasi {
    override val route = "admin_jadwal_detail"
    override val titleRes = R.string.title_detail_jadwal
    const val jadwalIdArg = "jadwalId"
    val routeWithArgs = "$route/{$jadwalIdArg}"
}

object DestinasiAdminPresensi : DestinasiNavigasi {
    override val route = "admin_presensi"
    override val titleRes = R.string.title_admin_presensi
}

object DestinasiAdminCetakGaji : DestinasiNavigasi {
    override val route = "admin_cetak_gaji"
    override val titleRes = R.string.title_cetak_gaji
}
