package com.example.presenmuh.data.local

import java.util.Locale

/**
 * Central domain, protocol, validation, and export constants shared across layers
 * so no magic strings or numbers are duplicated in UI, ViewModel, or data classes.
 */
object AppConstants {

    object Roles {
        const val ADMIN = "ADMIN"
        const val ASDOS_INSTRUKTUR = "ASDOS_INSTRUKTUR"
        val SUPPORTED = setOf(ADMIN, ASDOS_INSTRUKTUR)
    }

    object TeacherStatus {
        const val INSTRUKTUR = "INSTRUKTUR"
        const val ASISTEN = "ASISTEN"
    }

    object StatusBadge {
        const val AKTIF = "AKTIF"
        const val NONAKTIF = "NONAKTIF"
        const val HADIR = "HADIR"
        const val IZIN = "IZIN"
        const val SAKIT = "SAKIT"
        const val ALPA = "ALPA"
        const val SUDAH_DIBAYAR = "SUDAH_DIBAYAR"
        const val BELUM_DIBAYAR = "BELUM_DIBAYAR"
    }

    object ReminderRoutes {
        const val PROFILE = "profile"
        const val ATTENDANCE = "attendance"
    }

    object NavRoutes {
        const val LOGIN = "login"
        const val ASDOS_DASHBOARD = "asdos_dashboard"
        const val ATTENDANCE_LIST = "asdos_attendance_list"
        const val ATTENDANCE_FORM = "asdos_attendance_form"
        const val ATTENDANCE_DETAIL = "asdos_attendance_detail"
        const val PROFILE_VIEW = "asdos_profile_view"
        const val PROFILE_EDIT = "asdos_profile_edit"
        const val ADMIN_DASHBOARD = "admin_dashboard"
        const val MANAGE_PENGGUNA = "admin_pengguna_list"
        const val PENGGUNA_FORM = "admin_pengguna_form"
        const val PENGGUNA_DETAIL = "admin_pengguna_detail"
        const val MANAGE_MATAKULIAH = "admin_matakuliah_list"
        const val MATAKULIAH_FORM = "admin_matakuliah_form"
        const val MATAKULIAH_DETAIL = "admin_matakuliah_detail"
        const val MANAGE_JADWAL = "admin_jadwal_list"
        const val JADWAL_FORM = "admin_jadwal_form"
        const val JADWAL_DETAIL = "admin_jadwal_detail"
        const val ADMIN_PRESENSI = "admin_presensi"
        const val ADMIN_CETAK_GAJI = "admin_cetak_gaji"

        const val ARG_PRESENSI_ID = "presensiId"
        const val ARG_USER_ID = "userId"
        const val ARG_MK_ID = "mkId"
        const val ARG_JADWAL_ID = "jadwalId"
    }

    object Prefs {
        const val SECURE_PREF_NAME = "presenmuh_secure_session"
        const val FALLBACK_SUFFIX = "_fallback"
        const val SHARED_PREFS_DIR = "shared_prefs"
        const val XML_EXT = ".xml"

        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_REFRESH_TOKEN = "refresh_token"
        const val KEY_USER_ID = "user_id"
        const val KEY_USERNAME = "username"
        const val KEY_NAMA = "nama"
        const val KEY_ROLE = "role"
        const val KEY_STATUS = "status"
        const val KEY_TELEGRAM_ID = "telegram_id"
        const val KEY_FOTO_URL = "foto_profil_url"
        const val KEY_PROFILE_COMPLETED = "is_profile_completed"
        const val KEY_BASE_URL = "base_url"
    }

    object Network {
        const val SCHEME_HTTP = "http://"
        const val SCHEME_HTTPS = "https://"
        const val INVALID_USER_ID = -1
        const val HEADER_AUTHORIZATION = "Authorization"
        const val BEARER_PREFIX = "Bearer "
        const val SLASH = "/"
        const val CONTENT_TYPE_JSON = "application/json; charset=utf-8"
        const val CONTENT_TYPE_TEXT_PLAIN = "text/plain; charset=utf-8"
        const val MEDIA_PART_FOTO = "foto"
        const val MEDIA_PART_FILE = "file"
        const val IMAGE_PICKER_MIME = "image/*"
        const val IMAGE_JPEG_MIME = "image/jpeg"
        const val PHOTO_DEFAULT_NAME = "profile_photo.jpg"
        const val CSV_PICKER_MIME = "text/csv"
        val CSV_PICKER_MIMES = arrayOf("text/*", "text/csv", "application/vnd.ms-excel")
        const val DATA_URI_IMAGE_PREFIX = "data:image"
        const val DATA_URI_PREFIX = "data:"
        const val DATA_URI_BASE64_MARKER = "base64,"
        const val LOGIN_PATH_SUFFIX = "/api/auth/login"
        const val REFRESH_PATH_SUFFIX = "/api/auth/refresh-token"
        const val REFRESH_CALL_PATH = "api/auth/refresh-token"
        const val MAX_AUTH_RETRY_COUNT = 2
    }

    object Endpoints {
        const val AUTH_LOGIN = "api/auth/login"
        const val AUTH_REFRESH = "api/auth/refresh-token"
        const val AUTH_LOGOUT = "api/auth/logout"
        const val AUTH_ME = "api/auth/me"
        const val DASHBOARD_ASDOS = "api/dashboard/asdos"
        const val DASHBOARD_ADMIN = "api/dashboard/admin"
        const val TARIF_GAJI = "api/tarif-gaji"
        const val TARIF_GAJI_BY_STATUS = "api/tarif-gaji/{status}"
        const val PROFILE = "api/profile"
        const val USERS = "api/users"
        const val USER_BY_ID = "api/users/{id}"
        const val USERS_IMPORT_CSV = "api/users/import-csv"
        const val MATAKULIAH = "api/matakuliah"
        const val MATAKULIAH_BY_ID = "api/matakuliah/{id}"
        const val MATAKULIAH_IMPORT_CSV = "api/matakuliah/import-csv"
        const val JADWAL = "api/jadwal"
        const val JADWAL_BY_ID = "api/jadwal/{id}"
        const val JADWAL_IMPORT_CSV = "api/jadwal/import-csv"
        const val PRESENSI = "api/presensi"
        const val PRESENSI_BY_ID = "api/presensi/{id}"
        const val REKAP_GAJI = "api/rekap/gaji"
        const val REKAP_GAJI_CETAK = "api/rekap/gaji/cetak"
        const val REKAP_GAJI_ARSIP = "api/rekap/gaji/arsip"
        const val REKAP_GAJI_ARSIP_BY_ID = "api/rekap/gaji/{id}"
    }

    object Params {
        const val ID = "id"
        const val STATUS = "status"
        const val ROLE = "role"
        const val QUERY = "q"
        const val PAGE = "page"
        const val LIMIT = "limit"
        const val USER_ID = "userId"
        const val JADWAL_ID = "jadwalId"
        const val BULAN_AWAL = "bulanAwal"
        const val BULAN_AKHIR = "bulanAkhir"
        const val PART_FOTO = "foto"
        const val PART_NAMA = "nama"
        const val PART_TELEGRAM_ID = "telegram_id"
        const val PART_PASSWORD = "password"
        const val PART_DYNAMIC_FIELDS = "dynamic_fields"
    }

    object DynamicKeys {
        const val DESKRIPSI = "Deskripsi"
    }

    object Bounds {
        const val MIN_PASSWORD_LENGTH = 6
        const val MIN_SEMESTER = 1
        const val MAX_SEMESTER = 8
        const val DEFAULT_SEMESTER = 1
        const val MIN_SKS = 1
        const val MAX_SKS = 6
        const val DEFAULT_SKS = 2
        const val MIN_ACADEMIC_YEAR = 2000
        const val MAX_ACADEMIC_YEAR = 2199
        const val YEAR_DIGITS_LEN = 4
        const val MAX_TARIF_DIGITS = 12
        const val MAX_DESKRIPSI_LENGTH = 900
        const val DEFAULT_PAGE_SIZE = 100
        const val MAX_PAGES = 50
        const val LOOKBACK_MONTHS = 3
        const val ATTENDANCE_LOOKBACK_YEARS = 1
        const val ATTENDANCE_LOOKAHEAD_YEARS = 1
        const val PICKER_MIN_YEAR = 1970
        const val PICKER_MAX_YEAR = 2199
        const val DEFAULT_PICKER_HOUR = 8
        const val DEFAULT_PICKER_MINUTE = 0
        const val TIME_HH_MM_LEN = 5
        const val ISO_DATE_LEN = 10
        const val MONTH_GRID_COLUMNS = 3
    }

    object Format {
        val TIME_REGEX = Regex("^\\d{2}:\\d{2}$")
        val MULTI_SPACE_REGEX = Regex(" +")
        const val TIME_FORMAT = "%02d:%02d"
        const val YEAR_MONTH_FORMAT = "%04d-%02d"
        const val ISO_DATE_FORMAT = "%04d-%02d-%02d"
        const val ACADEMIC_YEAR_FORMAT = "%d/%d"
        const val ACADEMIC_YEAR_SEPARATOR = "/"
        const val DECIMAL_ZERO_SUFFIX = ",00"
        const val THOUSAND_SEPARATOR = '.'
        const val DECIMAL_COMMA = ','
        const val DIGIT_ZERO_CHAR = '0'
        const val SPACE_CHAR = ' '
        const val DESKRIPSI_ENTRY_SEPARATOR = "; "
        const val DESKRIPSI_KV_SEPARATOR = ": "
        const val EMPTY_DASH = "—"
        const val SHORT_DASH = "-"
        const val DATE_SEPARATOR = "-"
        const val TIME_SEPARATOR = ":"
        const val TIMEZONE_WIB_SUFFIX = "WIB"
        val LOCALE_INDONESIA: Locale = Locale.Builder().setLanguage("id").setRegion("ID").build()
    }

    object Export {
        const val REPORTS_DIR = "reports"
        const val FILE_PROVIDER_SUFFIX = ".fileprovider"
        const val MIME_PDF = "application/pdf"
        const val MIME_CSV = "text/csv"
        const val REPORT_PREFIX = "rekap_gaji_"
        const val REPORT_RANGE_JOINER = "_sd_"
        const val EXT_PDF = ".pdf"
        const val EXT_CSV = ".csv"
        const val CSV_DEFAULT_MATKUL = "matakuliah.csv"
        const val CSV_DEFAULT_PENGGUNA = "pengguna.csv"
        const val CSV_DEFAULT_JADWAL = "jadwal.csv"
        const val PDF_PAGE_WIDTH = 595
        const val PDF_PAGE_HEIGHT = 842
        const val PDF_START_Y = 44f
        const val PDF_BOTTOM_MARGIN = 48f
        const val PDF_LINE_STEP = 16f
        const val PDF_LEFT_X = 28f
        const val PDF_MAX_LINE_CHARS = 92
        const val PDF_TITLE_TEXT_SIZE = 11.5f
        const val PDF_BODY_TEXT_SIZE = 9f
    }

    object HttpCodes {
        const val UNAUTHORIZED = 401
        const val FORBIDDEN = 403
        const val NOT_FOUND = 404
        const val CONFLICT = 409
    }
}
