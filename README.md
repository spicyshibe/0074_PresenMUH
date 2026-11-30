# Sistem Presensi Asisten Dosen (PresenMUH)

Project Akhir Mata Kuliah **Pengembangan Aplikasi Mobile (PAM) 2026**
Program Studi Teknologi Informasi, Universitas Muhammadiyah Yogyakarta

---

## Ringkasan Proyek
**PresenMUH** adalah aplikasi mobile Android berbasis **100% Jetpack Compose + Navigation Compose + MVVM** untuk mendigitalkan **presensi kehadiran asisten dosen** (model absensi kantor) sekaligus mengotomatiskan perhitungan **honorarium 8 pertemuan** serta pengelolaan **jadwal** dan **judul materi perkuliahan**.

### Stack Teknologi
- **Platform Klien:** Android Native (Kotlin, `minSdk 24`, `targetSdk 37`)
- **UI Framework:** 100% Jetpack Compose (Material 3)
- **Arsitektur:** Model-View-ViewModel (MVVM) + Manual Dependency Injection (`ContainerApp` & `PenyediaViewModel`)
- **Navigasi:** Multi-page Navigation Compose (`DestinasiNavigasi` + `HostNavigasi`)
- **Networking:** Retrofit2 + OkHttp3 (`AuthInterceptor` + `TokenAuthenticator`)
- **Backend API:** Node.js + Express.js (`PresenMUH_API`, Vercel Serverless)
- **Basis Data:** PostgreSQL / Supabase (Terpusat, **tanpa Room database**)
- **Keamanan:** JWT Access Token (15 Menit) + Refresh Token Rotation (7 Hari), `EncryptedSharedPreferences`, Password Bcrypt
- **Penyimpanan Lokal:** Ekspor & Pratinjau Laporan PDF & CSV Lokal via `FileProvider`

---

## Status Progres Fitur (Checklist 2 Peran & 5 CRUDS Utama)

| No | Modul / Fitur | Role Akses | Kategori | Status | Keterangan |
| :---: | :--- | :---: | :---: | :---: | :--- |
| **1** | **Otentikasi & Sesi (JWT)** | Semua | Auth | ✅ Selesai | Login, Register (`ASISTEN`/`ADMIN`), Refresh Token otomatis, Logout, & URL Server |
| **2** | **Manajemen User Asisten** | Admin | CRUDS 1 | ✅ Selesai | Tambah user baru asisten, ubah profil, hapus, cari + `dynamic_fields` |
| **3** | **Jadwal Asistensi & Tiap Pertemuan** | Admin (Matkul) & Asisten (Pertemuan) | CRUDS 2 | ✅ Selesai | Admin kelola mata kuliah & tarif; Asisten ubah jadwal pertemuan pada matkulnya |
| **4** | **Judul Materi Perkuliahan (1–8)** | Asisten & Admin | CRUDS 3 | ✅ Selesai | Tambah, baca, ubah, hapus, cari judul materi pertemuan 1–8 per jadwal |
| **5** | **Presensi Kehadiran Asisten** | Asisten & Admin | CRUDS 4 | ✅ Selesai | Presensi check-in/out WIB (`HADIR`/`IZIN`/`SAKIT`), tautan materi & berita acara |
| **6** | **Rekap Kehadiran & Gaji 8 Pertemuan** | Admin & Asisten | CRUDS 5 | ✅ Selesai | Hitung otomatis maks 8 pertemuan `HADIR` × tarif (+ bonus/potongan) & CRUDS Admin |
| **7** | **Ekspor Laporan (PDF & CSV)** | Admin & Asisten | File Storage | ✅ Selesai | Simpan, pratinjau isi, dan buka laporan PDF / CSV lokal via `FileProvider` |

---

## Pengujian di Perangkat Android

1. URL API produksi default (`BuildConfig.BASE_URL`) pada `app/build.gradle.kts` diarahkan ke `https://0074-api-presen-muh-mu.vercel.app/`.
2. Ketuk ikon **Server** di pojok kanan atas layar Login jika ingin mengganti Base URL ke `http://127.0.0.1:3000/` (USB `adb reverse tcp:3000 tcp:3000`) atau `http://10.0.2.2:3000/` (Emulator).
3. Akun demo standar setelah menjalankan `npm run db:reset && npm run seed` di `PresenMUH_API` (password `password123`):
   - **ADMIN:** `admin1`
   - **ASISTEN:** `asisten1`, `asisten2`, atau `asisten3`
