package com.example.presenmuh.ui.navigation

import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConstants

interface DestinasiNavigasi {
    val route: String
    val titleRes: Int
}

object DestinasiLogin : DestinasiNavigasi {
    override val route = AppConstants.NavRoutes.LOGIN
    override val titleRes = R.string.title_login
}

// === Role ASDOS_INSTRUKTUR ===
object DestinasiAsdosDashboard : DestinasiNavigasi {
    override val route = AppConstants.NavRoutes.ASDOS_DASHBOARD
    override val titleRes = R.string.title_asdos_dashboard
}

object DestinasiAttendanceList : DestinasiNavigasi {
    override val route = AppConstants.NavRoutes.ATTENDANCE_LIST
    override val titleRes = R.string.title_asdos_attendance
}

object DestinasiAttendanceForm : DestinasiNavigasi {
    override val route = AppConstants.NavRoutes.ATTENDANCE_FORM
    override val titleRes = R.string.title_asdos_presensi_form
    const val presensiIdArg = AppConstants.NavRoutes.ARG_PRESENSI_ID
    val routeWithArgs = "$route/{$presensiIdArg}"
}

object DestinasiAttendanceDetail : DestinasiNavigasi {
    override val route = AppConstants.NavRoutes.ATTENDANCE_DETAIL
    override val titleRes = R.string.title_asdos_presensi_detail
    const val presensiIdArg = AppConstants.NavRoutes.ARG_PRESENSI_ID
    val routeWithArgs = "$route/{$presensiIdArg}"
}

object DestinasiProfileView : DestinasiNavigasi {
    override val route = AppConstants.NavRoutes.PROFILE_VIEW
    override val titleRes = R.string.title_asdos_profile
}

object DestinasiProfileEdit : DestinasiNavigasi {
    override val route = AppConstants.NavRoutes.PROFILE_EDIT
    override val titleRes = R.string.title_asdos_profile_edit
}

// === Role ADMIN ===
object DestinasiAdminDashboard : DestinasiNavigasi {
    override val route = AppConstants.NavRoutes.ADMIN_DASHBOARD
    override val titleRes = R.string.title_admin_dashboard
}

object DestinasiManagePengguna : DestinasiNavigasi {
    override val route = AppConstants.NavRoutes.MANAGE_PENGGUNA
    override val titleRes = R.string.title_manage_pengguna
}

object DestinasiPenggunaForm : DestinasiNavigasi {
    override val route = AppConstants.NavRoutes.PENGGUNA_FORM
    override val titleRes = R.string.title_form_pengguna
    const val userIdArg = AppConstants.NavRoutes.ARG_USER_ID
    val routeWithArgs = "$route/{$userIdArg}"
}

object DestinasiPenggunaDetail : DestinasiNavigasi {
    override val route = AppConstants.NavRoutes.PENGGUNA_DETAIL
    override val titleRes = R.string.title_detail_pengguna
    const val userIdArg = AppConstants.NavRoutes.ARG_USER_ID
    val routeWithArgs = "$route/{$userIdArg}"
}

object DestinasiManageMatakuliah : DestinasiNavigasi {
    override val route = AppConstants.NavRoutes.MANAGE_MATAKULIAH
    override val titleRes = R.string.title_manage_matakuliah
}

object DestinasiMatakuliahForm : DestinasiNavigasi {
    override val route = AppConstants.NavRoutes.MATAKULIAH_FORM
    override val titleRes = R.string.title_form_matakuliah
    const val mkIdArg = AppConstants.NavRoutes.ARG_MK_ID
    val routeWithArgs = "$route/{$mkIdArg}"
}

object DestinasiMatakuliahDetail : DestinasiNavigasi {
    override val route = AppConstants.NavRoutes.MATAKULIAH_DETAIL
    override val titleRes = R.string.title_detail_matakuliah
    const val mkIdArg = AppConstants.NavRoutes.ARG_MK_ID
    val routeWithArgs = "$route/{$mkIdArg}"
}

object DestinasiManageJadwal : DestinasiNavigasi {
    override val route = AppConstants.NavRoutes.MANAGE_JADWAL
    override val titleRes = R.string.title_manage_jadwal
}

object DestinasiJadwalForm : DestinasiNavigasi {
    override val route = AppConstants.NavRoutes.JADWAL_FORM
    override val titleRes = R.string.title_form_jadwal
    const val jadwalIdArg = AppConstants.NavRoutes.ARG_JADWAL_ID
    val routeWithArgs = "$route/{$jadwalIdArg}"
}

object DestinasiJadwalDetail : DestinasiNavigasi {
    override val route = AppConstants.NavRoutes.JADWAL_DETAIL
    override val titleRes = R.string.title_detail_jadwal
    const val jadwalIdArg = AppConstants.NavRoutes.ARG_JADWAL_ID
    val routeWithArgs = "$route/{$jadwalIdArg}"
}

object DestinasiAdminPresensi : DestinasiNavigasi {
    override val route = AppConstants.NavRoutes.ADMIN_PRESENSI
    override val titleRes = R.string.title_admin_presensi
}

object DestinasiAdminCetakGaji : DestinasiNavigasi {
    override val route = AppConstants.NavRoutes.ADMIN_CETAK_GAJI
    override val titleRes = R.string.title_cetak_gaji
}
