package com.example.koperasiku.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.koperasiku.domain.FinanceCalculator
import com.example.koperasiku.ui1.ConfirmDeleteDialog
import com.example.koperasiku.ui1.EmptyStateBox
import com.example.koperasiku.ui1.FieldErrorText
import com.example.koperasiku.viewmodel.LaporanViewModel
import com.example.koperasiku.viewmodel.ProfilViewModel

@Composable
fun LainnyaPengurusScreen(
    onOpenJenisSimpanan: () -> Unit,
    onOpenVerifikasiAngsuran: () -> Unit,
    onOpenLaporan: () -> Unit,
    onOpenBerkas: () -> Unit,
    onOpenProfil: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Menu Lainnya (Pengurus)", style = MaterialTheme.typography.headlineSmall)
        Button(onClick = onOpenJenisSimpanan, modifier = Modifier.fillMaxWidth()) { Text("Jenis Simpanan") }
        Button(onClick = onOpenVerifikasiAngsuran, modifier = Modifier.fillMaxWidth()) { Text("Verifikasi Angsuran") }
        Button(onClick = onOpenLaporan, modifier = Modifier.fillMaxWidth()) { Text("Laporan & Ekspor CSV") }
        Button(onClick = onOpenBerkas, modifier = Modifier.fillMaxWidth()) { Text("Berkas Tersimpan") }
        OutlinedButton(onClick = onOpenProfil, modifier = Modifier.fillMaxWidth()) { Text("Profil & Ganti Kata Sandi") }
    }
}