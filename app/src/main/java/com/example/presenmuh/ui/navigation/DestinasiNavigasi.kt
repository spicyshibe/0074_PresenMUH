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

object DestinasiAsistenList : DestinasiNavigasi {
    override val route = "asisten_list"
    override val titleRes = R.string.title_asisten_list
}

object DestinasiAsistenForm : DestinasiNavigasi {
    override val route = "asisten_form"
    override val titleRes = R.string.title_asisten_form
    const val userIdArg = "userId"
    val routeWithArgs = "$route/{$userIdArg}"
}

object DestinasiAdminRekap : DestinasiNavigasi {
    override val route = "admin_rekap"
    override val titleRes = R.string.title_admin_rekap
}

object DestinasiRekapGajiForm : DestinasiNavigasi {
    override val route = "rekap_gaji_form"
    override val titleRes = R.string.title_rekap_gaji_form
    const val gajiIdArg = "gajiId"
    val routeWithArgs = "$route/{$gajiIdArg}"
}

// === Role ASISTEN (dan monitoring ADMIN) ===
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

object DestinasiPertemuanList : DestinasiNavigasi {
    override val route = "pertemuan_list"
    override val titleRes = R.string.title_pertemuan_list
    const val jadwalIdArg = "jadwalId"
    val routeWithArgs = "$route/{$jadwalIdArg}"
}

object DestinasiPertemuanForm : DestinasiNavigasi {
    override val route = "pertemuan_form"
    override val titleRes = R.string.title_pertemuan_form
    const val jadwalIdArg = "jadwalId"
    const val pertemuanIdArg = "pertemuanId"
    val routeWithArgs = "$route/{$jadwalIdArg}/{$pertemuanIdArg}"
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
