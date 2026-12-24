package com.example.koperasiku.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.koperasiku.data.local.ProofFileManager
import com.example.koperasiku.domain.FinanceCalculator
import com.example.koperasiku.ui1.*
import com.example.koperasiku.viewmodel.AngsuranViewModel
import java.io.File

@Composable
fun VerifikasiAngsuranScreen(
    viewModel: AngsuranViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var catatanTolak by remember { mutableStateOf("") }
    var deletePembayaranId by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) { viewModel.loadVerifikasiList() }

    if (deletePembayaranId != null) {
        ConfirmDeleteDialog(
            message = "Hapus catatan pembayaran yang salah? Bukti akan dihapus dan status kembali menjadi belum bayar.",
            onConfirm = {
                val id = deletePembayaranId!!
                deletePembayaranId = null
                viewModel.hapusPembayaranSalah(id, onDone = {})
            },
            onDismiss = { deletePembayaranId = null }
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Verifikasi Angsuran", style = MaterialTheme.typography.headlineSmall)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("menunggu_verifikasi" to "Menunggu", "belum_bayar" to "Belum Bayar", "lunas" to "Lunas").forEach { (code, label) ->
                FilterChip(
                    selected = state.statusFilter == code,
                    onClick = { viewModel.updateSearchAndStatus(state.search, code) },
                    label = { Text(label) }
                )
            }
        }

        OutlinedTextField(
            value = catatanTolak,
            onValueChange = { catatanTolak = it },
            label = { Text("Catatan penolakan bukti (wajib jika menolak)") },
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(state.fieldErrors["catatan"])

        if (state.errorMessage != null) Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error)
        if (state.infoMessage != null) Text(state.infoMessage!!, color = MaterialTheme.colorScheme.primary)

        if (state.isLoading) {
            LoadingBox()
        } else if (state.items.isEmpty()) {
            EmptyStateBox("Tidak ada data angsuran")
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.items, key = { it.id }) { ang ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${ang.no_pinjaman ?: "-"} • Ke-${ang.angsuran_ke} • ${FinanceCalculator.formatRupiah(ang.total_tagihan)}")
                            Text("Status: ${ang.status} • Tempo: ${FinanceCalculator.formatTanggal(ang.jatuh_tempo)}", style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (ang.status == "menunggu_verifikasi") {
                                    Button(onClick = { viewModel.verifikasi(ang.id, "terima", "", onDone = {}) }, enabled = !state.isSubmitting) {
                                        Text("Terima")
                                    }
                                    OutlinedButton(onClick = { viewModel.verifikasi(ang.id, "tolak", catatanTolak, onDone = {}) }, enabled = !state.isSubmitting) {
                                        Text("Tolak")
                                    }
                                }
                                if (ang.status == "belum_bayar") {
                                    Button(onClick = { viewModel.catatTunai(ang.id, onDone = {}) }, enabled = !state.isSubmitting) {
                                        Text("Tunai")
                                    }
                                }
                                if (ang.status == "lunas" || ang.status == "menunggu_verifikasi") {
                                    TextButton(onClick = { deletePembayaranId = ang.id }) {
                                        Text("Hapus Bayar")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        OutlinedButton(onClick = onBack) { Text("Kembali") }
    }
}