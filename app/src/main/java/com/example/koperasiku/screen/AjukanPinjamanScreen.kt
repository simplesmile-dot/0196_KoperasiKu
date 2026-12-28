package com.example.koperasiku.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(if (editId == null) "Ajukan Pinjaman" else "Ubah Pengajuan Pinjaman", style = MaterialTheme.typography.headlineSmall)
        Text("Estimasi Plafon (3x Saldo): ${FinanceCalculator.formatRupiah(plafon)}", style = MaterialTheme.typography.bodySmall)

        OutlinedTextField(
            value = jumlah,
            onValueChange = { input -> jumlah = input.filter { it.isDigit() } },
            label = { Text("Jumlah Pinjaman (Rp)") },
            singleLine = true,
            isError = state.fieldErrors["jumlah"] != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(state.fieldErrors["jumlah"])

        OutlinedTextField(
            value = tenor,
            onValueChange = { input -> tenor = input.filter { it.isDigit() } },
            label = { Text("Tenor (1 - 36 bulan)") },
            singleLine = true,
            isError = state.fieldErrors["tenor"] != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(state.fieldErrors["tenor"])

        OutlinedTextField(
            value = tujuan,
            onValueChange = { tujuan = it },
            label = { Text("Tujuan Pinjaman") },
            isError = state.fieldErrors["tujuan"] != null,
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(state.fieldErrors["tujuan"])

        if (state.errorMessage != null) Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { viewModel.submitPinjaman(editId, jumlah, tenor, tujuan, onSuccess = onBack) },
                enabled = !state.isSubmitting
            ) { Text(if (state.isSubmitting) "Mengirim..." else if (editId == null) "Ajukan" else "Simpan") }
            OutlinedButton(onClick = onBack) { Text("Batal") }
        }
    }
}