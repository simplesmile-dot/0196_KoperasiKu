package com.example.koperasiku.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.koperasiku.domain.FinanceCalculator
import com.example.koperasiku.ui1.*
import com.example.koperasiku.viewmodel.PinjamanViewModel

@Composable
fun ProsesPinjamanScreen(
    pinjamanId: Int,
    viewModel: PinjamanViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var bungaPersen by remember { mutableStateOf("1.5") }
    var catatanTolak by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Proses Pinjaman #$pinjamanId", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(value = bungaPersen, onValueChange = { bungaPersen = it }, label = { Text("Bunga Flat (% per bulan)") }, modifier = Modifier.fillMaxWidth())
        FieldErrorText(state.fieldErrors["bunga"])
        Button(
            onClick = { viewModel.setujuiPinjaman(pinjamanId, bungaPersen, onDone = onBack) },
            enabled = !state.isSubmitting,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Setujui & Buat Jadwal Angsuran") }

        HorizontalDivider()

        OutlinedTextField(value = catatanTolak, onValueChange = { catatanTolak = it }, label = { Text("Catatan Penolakan (Wajib jika ditolak)") }, modifier = Modifier.fillMaxWidth())
        FieldErrorText(state.fieldErrors["catatan"])
        OutlinedButton(
            onClick = { viewModel.tolakPinjaman(pinjamanId, catatanTolak, onDone = onBack) },
            enabled = !state.isSubmitting,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Tolak Pengajuan") }

        if (state.errorMessage != null) Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error)
        TextButton(onClick = onBack) { Text("Kembali") }
    }
}