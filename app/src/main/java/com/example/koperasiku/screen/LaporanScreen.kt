package com.example.koperasiku.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.koperasiku.ui1.DatePickerField
import com.example.koperasiku.viewmodel.LaporanViewModel
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaporanScreen(
    role: String,
    viewModel: LaporanViewModel,
    onBack: () -> Unit,
    onOpenBerkas: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var tglMulai by remember { mutableStateOf("") }
    var tglSelesai by remember { mutableStateOf("") }
    var selectedAnggotaId by remember { mutableStateOf<Int?>(null) }
    var anggotaExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(role) {
        if (role == "pengurus") {
            viewModel.loadAnggotaOptions()
        }
    }

    val pastOrTodayDates = remember {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val todayUtc = LocalDate.now(ZoneOffset.UTC)
                    .atStartOfDay(ZoneOffset.UTC)
                    .toInstant()
                    .toEpochMilli()
                return utcTimeMillis <= todayUtc
            }
        }
    }

    val selectedAnggota = state.anggotaOptions.find { it.id == selectedAnggotaId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Laporan & Ekspor CSV", style = MaterialTheme.typography.headlineSmall)

        if (role == "pengurus") {
            ExposedDropdownMenuBox(
                expanded = anggotaExpanded,
                onExpandedChange = { anggotaExpanded = !anggotaExpanded }
            ) {
                OutlinedTextField(
                    value = selectedAnggota?.let { "${it.no_anggota ?: "-"} • ${it.nama_lengkap}" } ?: "Semua Anggota",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Filter Anggota (untuk Simpanan)") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = anggotaExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = anggotaExpanded,
                    onDismissRequest = { anggotaExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Semua Anggota") },
                        onClick = {
                            selectedAnggotaId = null
                            anggotaExpanded = false
                        }
                    )
                    state.anggotaOptions.forEach { anggota ->
                        DropdownMenuItem(
                            text = { Text("${anggota.no_anggota ?: "-"} • ${anggota.nama_lengkap}") },
                            onClick = {
                                selectedAnggotaId = anggota.id
                                anggotaExpanded = false
                            }
                        )
                    }
                }
            }
        }

        DatePickerField(
            label = "Tanggal Mulai",
            value = tglMulai,
            onValueChange = { tglMulai = it },
            errorMessage = null,
            allowClear = true,
            selectableDates = pastOrTodayDates
        )

        DatePickerField(
            label = "Tanggal Selesai",
            value = tglSelesai,
            onValueChange = { tglSelesai = it },
            errorMessage = null,
            allowClear = true,
            selectableDates = pastOrTodayDates
        )

        if (state.errorMessage != null) {
            Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error)
        }
        if (state.infoMessage != null) {
            Text(state.infoMessage!!, color = MaterialTheme.colorScheme.primary)
        }

        Button(
            onClick = {
                viewModel.exportSimpanan(
                    anggotaId = if (role == "pengurus") selectedAnggotaId else null,
                    tanggalMulai = tglMulai,
                    tanggalSelesai = tglSelesai
                )
            },
            enabled = !state.isExporting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (state.isExporting) "Mengekspor..." else "Ekspor CSV Simpanan")
        }

        if (role == "pengurus") {
            Button(
                onClick = { viewModel.exportPinjaman(tglMulai, tglSelesai) },
                enabled = !state.isExporting,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.isExporting) "Mengekspor..." else "Ekspor CSV Pinjaman & Angsuran")
            }
        }

        OutlinedButton(onClick = onOpenBerkas, modifier = Modifier.fillMaxWidth()) {
            Text("Lihat Berkas Tersimpan")
        }

        TextButton(onClick = onBack) { Text("Kembali") }
    }
}