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
fun PinjamanDetailScreen(
    pinjamanId: Int,
    role: String,
    viewModel: PinjamanViewModel,
    onBack: () -> Unit,
    onProsesClick: (Int) -> Unit,
    onEditClick: (Int) -> Unit,
    onBayarAngsuranClick: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(pinjamanId) { viewModel.loadDetail(pinjamanId) }

    if (showDeleteDialog) {
        ConfirmDeleteDialog(
            message = "Hapus pinjaman ini beserta jadwal angsurannya?",
            onConfirm = {
                showDeleteDialog = false
                viewModel.deletePinjaman(pinjamanId, onDeleted = onBack)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Text("Detail Pinjaman", style = MaterialTheme.typography.headlineSmall)
            val p = state.selectedPinjaman
            if (p != null) {
                Text("No. Pinjaman: ${p.no_pinjaman}")
                Text("Status: ${p.status}")
                Text("Jumlah Pinjaman: ${FinanceCalculator.formatRupiah(p.jumlah_pinjaman)}")
                Text("Tenor: ${p.tenor_bulan} bulan • Bunga: ${p.bunga_persen ?: 0.0}%/bln")
                Text("Sisa Tagihan: ${FinanceCalculator.formatRupiah(p.sisa_tagihan ?: 0.0)}")
                if (!p.catatan_pengurus.isNullOrBlank()) {
                    Text("Catatan Pengurus: ${p.catatan_pengurus}", color = MaterialTheme.colorScheme.error)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (role == "pengurus" && p.status == "diajukan") {
                        Button(onClick = { onProsesClick(p.id) }) { Text("Proses") }
                    }
                    if (role == "anggota" && p.status == "diajukan") {
                        OutlinedButton(onClick = { onEditClick(p.id) }) { Text("Ubah") }
                    }
                    if (role == "pengurus" && (p.status == "diajukan" || p.status == "ditolak")) {
                        OutlinedButton(onClick = { showDeleteDialog = true }) { Text("Hapus") }
                    }
                    TextButton(onClick = onBack) { Text("Kembali") }
                }

                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                Text("Jadwal Angsuran", style = MaterialTheme.typography.titleMedium)
            }
        }

        val jadwal = state.selectedPinjaman?.jadwal_angsuran.orEmpty()
        items(jadwal, key = { it.id }) { ang ->
            val isOverdue = FinanceCalculator.isInstallmentOverdue(ang.jatuh_tempo, ang.status)
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Angsuran ke-${ang.angsuran_ke} • ${FinanceCalculator.formatRupiah(ang.total_tagihan)}")
                        Text("Jatuh tempo: ${FinanceCalculator.formatTanggal(ang.jatuh_tempo)}", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = if (isOverdue) "Status: ${ang.status} (TERLAMBAT)" else "Status: ${ang.status}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (role == "anggota" && ang.status == "belum_bayar") {
                        Button(onClick = { onBayarAngsuranClick(ang.id) }) { Text("Bayar") }
                    }
                }
            }
        }
    }
}