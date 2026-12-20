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
fun AjukanPinjamanScreen(
    editId: Int?,
    viewModel: PinjamanViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val existing = if (editId != null) state.selectedPinjaman else null

    var jumlah by remember(existing) { mutableStateOf(existing?.jumlah_pinjaman?.toLong()?.toString().orEmpty()) }
    var tenor by remember(existing) { mutableStateOf(existing?.tenor_bulan?.toString().orEmpty()) }
    var tujuan by remember(existing) { mutableStateOf(existing?.tujuan.orEmpty()) }

    LaunchedEffect(Unit) { viewModel.loadPlafonInfo() }

    val plafon = FinanceCalculator.calculatePlafon(state.totalSaldoAnggota)

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(if (editId == null) "Ajukan Pinjaman" else "Ubah Pengajuan Pinjaman", style = MaterialTheme.typography.headlineSmall)
        Text("Estimasi Plafon (3x Saldo): ${FinanceCalculator.formatRupiah(plafon)}", style = MaterialTheme.typography.bodySmall)

        OutlinedTextField(value = jumlah, onValueChange = { jumlah = it }, label = { Text("Jumlah Pinjaman (Rp)") }, modifier = Modifier.fillMaxWidth())
        FieldErrorText(state.fieldErrors["jumlah"])

        OutlinedTextField(value = tenor, onValueChange = { tenor = it }, label = { Text("Tenor (1 - 36 bulan)") }, modifier = Modifier.fillMaxWidth())
        FieldErrorText(state.fieldErrors["tenor"])

        OutlinedTextField(value = tujuan, onValueChange = { tujuan = it }, label = { Text("Tujuan Pinjaman") }, modifier = Modifier.fillMaxWidth())
        FieldErrorText(state.fieldErrors["tujuan"])

        if (state.errorMessage != null) Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { viewModel.submitPinjaman(editId, jumlah, tenor, tujuan, onSuccess = onBack) },
                enabled = !state.isSubmitting
            ) { Text("Ajukan") }
            OutlinedButton(onClick = onBack) { Text("Batal") }
        }
    }
}