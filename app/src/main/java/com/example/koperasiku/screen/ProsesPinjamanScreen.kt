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
fun ProsesPinjamanScreen(
    pinjamanId: Int,
    viewModel: PinjamanViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var bungaPersen by remember { mutableStateOf("1.5") }
    var catatanTolak by remember { mutableStateOf("") }

    LaunchedEffect(pinjamanId) { viewModel.loadDetailWithAnggotaSaldo(pinjamanId) }

    val pinjaman = state.selectedPinjaman
    val simulation = remember(pinjaman, bungaPersen) {
        val bungaVal = bungaPersen.toDoubleOrNull()
        if (pinjaman != null && bungaVal != null && bungaVal >= 0.0 && pinjaman.tenor_bulan in 1..36) {
            runCatching {
                FinanceCalculator.simulateFlatLoan(
                    jumlahPinjaman = pinjaman.jumlah_pinjaman,
                    tenorBulan = pinjaman.tenor_bulan,
                    bungaPersenPerBulan = bungaVal
                )
            }.getOrNull()
        } else null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Proses Pinjaman", style = MaterialTheme.typography.headlineSmall)

        when {
            state.isLoading -> LoadingBox()
            state.errorMessage != null && pinjaman == null -> {
                ErrorRetryBox(state.errorMessage!!, onRetry = { viewModel.loadDetailWithAnggotaSaldo(pinjamanId) })
            }
            pinjaman != null -> {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${pinjaman.no_pinjaman}", style = MaterialTheme.typography.titleSmall)
                        Text("Anggota: ${pinjaman.nama_anggota ?: "ID #${pinjaman.anggota_id}"}")
                        Text("Jumlah Pinjaman: ${FinanceCalculator.formatRupiah(pinjaman.jumlah_pinjaman)}")
                        Text("Tenor: ${pinjaman.tenor_bulan} bulan")
                        Text("Tujuan: ${pinjaman.tujuan}")
                        Text(
                            "Total Saldo Simpanan: ${
                                state.prosesAnggotaSaldo?.let { FinanceCalculator.formatRupiah(it) } ?: "-"
                            }",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                OutlinedTextField(
                    value = bungaPersen,
                    onValueChange = { input -> bungaPersen = input.filter { it.isDigit() || it == '.' } },
                    label = { Text("Bunga Flat (% per bulan)") },
                    singleLine = true,
                    isError = state.fieldErrors["bunga"] != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                FieldErrorText(state.fieldErrors["bunga"])

                if (simulation != null) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Simulasi Angsuran (Bunga Flat)", style = MaterialTheme.typography.labelLarge)
                            Text("Total Bunga: ${FinanceCalculator.formatRupiah(simulation.totalBunga)}")
                            Text("Total Tagihan: ${FinanceCalculator.formatRupiah(simulation.totalTagihan)}")
                            simulation.jadwal.firstOrNull()?.let { first ->
                                Text("Cicilan/bln (ke-1): ${FinanceCalculator.formatRupiah(first.totalTagihan)}")
                            }
                            if (simulation.jadwal.size > 1) {
                                val last = simulation.jadwal.last()
                                Text("Cicilan terakhir: ${FinanceCalculator.formatRupiah(last.totalTagihan)}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                Button(
                    onClick = { viewModel.setujuiPinjaman(pinjamanId, bungaPersen, onDone = onBack) },
                    enabled = !state.isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (state.isSubmitting) "Memproses..." else "Setujui & Buat Jadwal Angsuran") }

                HorizontalDivider()

                OutlinedTextField(
                    value = catatanTolak,
                    onValueChange = { catatanTolak = it },
                    label = { Text("Catatan Penolakan (Wajib jika ditolak)") },
                    isError = state.fieldErrors["catatan"] != null,
                    modifier = Modifier.fillMaxWidth()
                )
                FieldErrorText(state.fieldErrors["catatan"])
                OutlinedButton(
                    onClick = { viewModel.tolakPinjaman(pinjamanId, catatanTolak, onDone = onBack) },
                    enabled = !state.isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Tolak Pengajuan") }

                if (state.errorMessage != null) Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error)
            }
        }
        TextButton(onClick = onBack) { Text("Kembali") }
    }
}