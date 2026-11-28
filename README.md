# Sistem Presensi Asisten Dosen (PresenMUH)

Project Akhir Mata Kuliah **Pengembangan Aplikasi Mobile (PAM) 2026**
Program Studi Teknologi Informasi, Universitas Muhammadiyah Yogyakarta

---

## Ringkasan Proyek
**PresenMUH** adalah aplikasi mobile berbasis Android modern untuk mendigitalkan dan mengotomatiskan proses presensi perkuliahan/praktikum yang diampu oleh asisten dosen. Aplikasi ini mengelola pencatatan kehadiran mahasiswa secara *real-time*, penjadwalan kelas, pemetaan silabus 8 pertemuan materi, kalkulasi otomatis honorarium asisten, serta ekspor dokumen laporan ke format PDF dan CSV yang disimpan dan dibaca secara lokal.

### Stack Teknologi
- **Platform Klien:** Android Native (Kotlin)
- **UI Framework:** 100% Jetpack Compose (Material 3)
- **Arsitektur:** Model-View-ViewModel (MVVM) + Manual Dependency Injection (`ContainerApp`)
- **Navigasi:** Multi-page Navigation Compose
- **Networking:** Retrofit2 + OkHttp3 (AuthInterceptor + TokenAuthenticator)
- **Backend API:** Node.js + Express.js (Vercel ready)
- **Basis Data:** PostgreSQL / Supabase (Terpusat, Room ditiadakan)
- **Keamanan:** JSON Web Token (Access Token 15 Menit + Refresh Token 7 Hari, Password Hash Bcrypt)
- **Penyimpanan Lokal:** EncryptedSharedPreferences (Token) & Local File Storage (PDF & CSV)

---

## Status Progres Fitur (Feature Checklist)

| No | Modul / Fitur | Role Akses | Kategori | Status | Keterangan |
| :---: | :--- | :---: | :---: | :---: | :--- |
| **0** | **Dokumen SRS (IEEE Std 830 v1.0)** | Semua | Perencanaan | ✅ Selesai | SRS v1.0 lengkap (`FR/NFR/BR/DR/AC`, `T01–T10`, `Compliance 6.5`, 7 diagram PNG) |
| **1** | **Backend REST API & Skema PostgreSQL** | Server | Backend | ✅ Selesai | `PresenMUH_API` (Express, PostgreSQL/Supabase, JWT + Refresh, 5 CRUDS, Vercel ready) |
| **2** | **Otentikasi & Sesi (JWT)** | Semua | Auth | ✅ Selesai | Login, Register, Logout, Refresh Token otomatis, Konfigurasi URL Server |
| **3** | **Manajemen Data Siswa** | Admin | CRUDS 1 | ✅ Selesai | Tambah, List, Edit, Hapus, Cari Siswa + Dynamic Fields + Kelola Asisten |
| **4** | **Enrollment Siswa ke Kelas** | Admin | CRUDS 2 | ✅ Selesai | Enroll Siswa (Default `NONAKTIF`), Aktivasi, Unenroll, Search |
| **5** | **Jadwal Perkuliahan** | Asisten & Admin | CRUDS 3 | ✅ Selesai | Kelola Hari, Jam, Ruang, Tarif, Target 8 Pertemuan + Dynamic Fields |
| **6** | **Judul Materi Perkuliahan** | Asisten & Admin | CRUDS 4 | ✅ Selesai | Kelola Materi Pertemuan 1-8 per Jadwal + Dynamic Fields |
| **7** | **Presensi & Checklist Siswa** | Asisten & Admin | CRUDS 5 | ✅ Selesai | Buka Sesi Real-time (WIB) + Checklist Siswa (`AKTIF` only) + M:N Materi |
| **8** | **Otomatisasi Rekap Gaji Asisten**| Asisten & Admin | Bisnis Logika| ✅ Selesai | Hitung Otomatis maks 8 Pertemuan riil * Tarif (IDR) & Status Bayar |
| **9** | **Ekspor Laporan (PDF & CSV)** | Asisten & Admin | File Storage | ✅ Selesai | Simpan, Pratinjau, & Buka Berkas PDF / CSV Lokal via `FileProvider` |
| **10** | **Portal Jadwal & Riwayat Siswa** | Siswa | Read-Only | ✅ Selesai | Lihat Kelas Terdaftar (`AKTIF`/`NONAKTIF`) & Riwayat Presensi Pribadi |

---

## Panduan Debug di Perangkat Android Fisik

1. Jalankan server `PresenMUH_API` secara lokal (`npm run dev` pada port `3000`).
2. Aktifkan **USB Debugging** di HP Android lalu sambungkan via kabel USB, kemudian jalankan:
   ```bash
   adb reverse tcp:3000 tcp:3000
   ```
3. Jalankan aplikasi dari **Android Studio** ke perangkat HP Anda. URL server default pada `BuildConfig.BASE_URL` sudah diarahkan ke `http://127.0.0.1:3000/`.
4. Jika menggunakan **Emulator**, Wi-Fi **LAN**, atau **Vercel**, ketuk ikon server di pojok kanan atas layar Login untuk mengganti Base URL (`http://10.0.2.2:3000/` atau URL publik Anda).

---

## Struktur Repositori
- `app/`: Kode sumber aplikasi Android (100% Jetpack Compose, Navigation Compose, MVVM)
- *(Dokumen SRS `Software Requirement Specification.docx`, diagram analisis, serta backend `PresenMUH_API` disimpan terpisah di luar folder aplikasi Android)*
