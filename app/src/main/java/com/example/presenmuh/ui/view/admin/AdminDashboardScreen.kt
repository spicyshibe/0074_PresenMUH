package com.example.presenmuh.ui.view.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.presenmuh.R
import com.example.presenmuh.ui.components.PresenTopAppBar

@Composable
fun AdminDashboardScreen(
    namaAdmin: String,
    onNavigateSiswa: () -> Unit,
    onNavigateEnrollment: () -> Unit,
    onNavigateAsisten: () -> Unit,
    onNavigateJadwal: () -> Unit,
    onNavigateRekap: () -> Unit,
    onLogout: () -> Unit
) {
    Scaffold(
        topBar = {
            PresenTopAppBar(
                title = stringResource(R.string.title_admin_dashboard),
                canNavigateBack = false,
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Selamat datang, $namaAdmin", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Peran: ADMIN • Pengelola Laboratorium", style = MaterialTheme.typography.bodySmall)
                }
            }

            AdminMenuCard("Kelola Data Siswa (CRUDS)", "Tambah, edit, hapus, dan cari data mahasiswa", Icons.Filled.School, onNavigateSiswa)
            AdminMenuCard("Enrollment Kelas Siswa", "Daftarkan siswa ke jadwal & aktivasi status NONAKTIF -> AKTIF", Icons.Filled.HowToReg, onNavigateEnrollment)
            AdminMenuCard("Kelola Akun Asisten", "Tambah user baru untuk asisten dan lihat daftar asisten", Icons.Filled.SupervisorAccount, onNavigateAsisten)
            AdminMenuCard("Monitoring Jadwal & Materi", "Pantau seluruh jadwal perkuliahan dan materi pertemuan", Icons.Filled.CalendarMonth, onNavigateJadwal)
            AdminMenuCard("Rekap Kehadiran & Gaji Asisten", "Rekap 8 pertemuan, status bayar, dan cetak PDF / CSV lokal", Icons.Filled.Assessment, onNavigateRekap)
        }
    }
}

@Composable
private fun AdminMenuCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
