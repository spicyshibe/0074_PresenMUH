package com.example.presenmuh.ui.view.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.SupervisorAccount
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
    onNavigateAsisten: () -> Unit,
    onNavigateJadwal: () -> Unit,
    onNavigatePresensi: () -> Unit,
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
                    Text(
                        text = "Selamat datang, $namaAdmin",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Peran: ADMIN • Pengelola & Penggajian Asisten Dosen",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            AdminMenuCard(
                title = "Kelola Akun Asisten (CRUDS)",
                subtitle = "Tambah user asisten baru, ubah profil, hapus, dan cari asisten dosen",
                icon = Icons.Filled.SupervisorAccount,
                onClick = onNavigateAsisten
            )
            AdminMenuCard(
                title = "Jadwal Asistensi & Mata Kuliah (CRUDS)",
                subtitle = "Assign mata kuliah ke asisten, tentukan tarif per sesi, dan atur pertemuan serta materi 1-16",
                icon = Icons.Filled.CalendarMonth,
                onClick = onNavigateJadwal
            )
            AdminMenuCard(
                title = "Presensi Kehadiran Asisten (CRUDS)",
                subtitle = "Pantau seluruh catatan masuk/keluar, izin, sakit, serta berita acara asisten",
                icon = Icons.Filled.Checklist,
                onClick = onNavigatePresensi
            )
            AdminMenuCard(
                title = "Rekap Kehadiran & Gaji 8 Pertemuan",
                subtitle = "CRUDS rekap gaji otomatis, ubah status bayar, dan cetak laporan PDF / CSV",
                icon = Icons.Filled.Assessment,
                onClick = onNavigateRekap
            )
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
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
