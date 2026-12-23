# Sistem Presensi & Penggajian Instruktur/Asisten Dosen (PresenMUH v3.0)

Project Akhir Mata Kuliah **Pengembangan Aplikasi Mobile (PAM) 2026**
Program Studi Teknologi Informasi, Universitas Muhammadiyah Yogyakarta

---

## Ringkasan Proyek
**PresenMUH v3.0** adalah aplikasi mobile Android berbasis **100% Jetpack Compose + Navigation Compose + MVVM** yang diselaraskan dengan **SRS v3.0** dan **34 frame prototype Figma** (palet ungu Material 3 & identitas hijau-emas UMY) dengan backend **Express.js + PostgreSQL 8 tabel (Supabase) + Supabase Storage**.

### Stack Teknologi
- **Platform Klien:** Android Native (Kotlin `2.2.10`, `minSdk 24`, `targetSdk 37`)
- **UI Framework:** 100% Jetpack Compose Material 3 (`BottomNavigation` 3 tab Asdos & 5 tab Admin)
- **Arsitektur:** MVVM + Manual DI (`ContainerApp` & `PenyediaViewModel`), tanpa Room DB
- **Navigasi:** Multi-page Navigation Compose (`DestinasiNavigasi` & `HostNavigasi`)
- **Networking & Gambar:** Retrofit 2.11 + OkHttp 4.12 (`AuthInterceptor` + `TokenAuthenticator`) + Coil Compose 2.7
- **Keamanan & Penyimpanan Lokal:** `EncryptedSharedPreferences` (AES256-GCM MasterKey), PDF A4 (`PdfDocument`) & UTF-8 CSV ke `filesDir/reports/` via `FileProvider`

---

## Fitur Utama v3.0 (2 Peran & 5 CRUDS + CSV)

| No | Modul / Fitur | Peran | Keterangan |
| :---: | :--- | :---: | :--- |
| **1** | **Autentikasi & Log Out** | Semua | Login username/password + eye toggle, refresh token otomatis, & Log Out pop-up konfirmasi (tanpa self-register) |
| **2** | **Dashboard & Profil Asdos/Instruktur** | `ASDOS_INSTRUKTUR` | Tabel Jadwal Asistensi, Kartu Pengingat 2-kondisi (lengkapi profil / H-1 jam WIB), halaman Profile (Mode Lihat + Edit Form + upload foto) |
| **3** | **Manage Presensi (CRUDS 1)** | `ASDOS_INSTRUKTUR` | Input Tanggal, MK, Materi, Jam Masuk/Keluar + validasi `jam_masuk >= jadwal.jam_masuk`, Detail, Search, Delete pop-up |
| **4** | **Manage Pengguna & CSV (CRUDS 2)** | `ADMIN` | Tambah/edit/hapus/cari pengguna (`INSTRUKTUR`/`ASISTEN`), kredensial awal sekali tampil, Detail Telegram ID, Upload CSV batch |
| **5** | **Manage Matakuliah & CSV (CRUDS 3)** | `ADMIN` | Kelola Nama Matakuliah, SMT, Tahun Ajaran, SKS, Search, Detail, Upload CSV batch |
| **6** | **Manage Jadwal & CSV (CRUDS 4)** | `ADMIN` | Kelola Hari, Mata Kuliah, Jam Masuk & Keluar, Ruangan, Instruktur & Asisten N:M, Upload CSV batch |
| **7** | **Dashboard Admin & Tarif Gaji** | `ADMIN` | Ringkasan kehadiran pengajar & penetapan nominal tarif global `INSTRUKTUR` / `ASISTEN` berkonfirmasi |
| **8** | **Pantau Presensi & Cetak Gaji (CRUDS 5)** | `ADMIN` | Pantau log presensi, Rekap Perolehan Gaji 8 kolom rentang bulan (tanpa cap 8 pertemuan), arsip cetak, & ekspor PDF/CSV |

---

## Pengujian Lokal

```bash
cd PresenMUH
JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew testDebugUnitTest assembleDebug
```

1. URL server default (`BuildConfig.BASE_URL`) diarahkan ke `https://0074-api-presen-muh-mu.vercel.app/`.
2. Ketuk ikon server di pojok kanan atas layar Login untuk beralih ke `http://10.0.2.2:3000/` (Emulator) atau `http://127.0.0.1:3000/` (USB `adb reverse`).
3. Akun demo standar setelah `npm run seed` (`PresenMUH_API`): `admin1`, `instruktur1`, `asisten1`, `asisten2`, `asistenbaru` (password `password123`).
