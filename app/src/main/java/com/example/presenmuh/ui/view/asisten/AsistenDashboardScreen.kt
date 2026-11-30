package com.example.presenmuh.ui.view.asisten

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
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
fun AsistenDashboardScreen(
    namaAsisten: String,
    onNavigatePresensi: () -> Unit,
    onNavigateJadwal: () -> Unit,
    onNavigateGaji: () -> Unit,
    onLogout: () -> Unit
) {
    Scaffold(
        topBar = {
            PresenTopAppBar(
                title = stringResource(R.string.title_asisten_dashboard),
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
                        text = "Selamat datang, $namaAsisten",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Peran: ASISTEN DOSEN • Presensi & Jadwal Mengajar",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            AsistenMenuCard(
                title = "Presensi Kehadiran Saya (CRUDS)",
                subtitle = "Catat jam masuk/keluar, pilih status Hadir/Izin/Sakit, dan materi yang diajarkan",
                icon = Icons.Filled.Checklist,
                onClick = onNavigatePresensi
            )
            AsistenMenuCard(
                title = "Jadwal & Materi Perkuliahan (CRUDS)",
                subtitle = "Tambah, ubah, atau hapus jadwal praktikum serta judul materi pertemuan 1-8",
                icon = Icons.Filled.CalendarMonth,
                onClick = onNavigateJadwal
            )
            AsistenMenuCard(
                title = "Rekap Kehadiran & Honor 8 Pertemuan",
                subtitle = "Pantau total hadir, akumulasi honor 8 pertemuan, dan ekspor laporan PDF / CSV",
                icon = Icons.Filled.Assessment,
                onClick = onNavigateGaji
            )
        }
    }
}

@Composable
private fun AsistenMenuCard(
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
