package com.example.koperasiku.screen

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
            title = if (role == "anggota") "Batalkan Pengajuan" else "Konfirmasi Hapus",
            message = if (role == "anggota") {
                "Batalkan pengajuan pinjaman ini?"
            } else {
                "Hapus pinjaman ini beserta jadwal angsurannya?"
            },
            confirmLabel = if (role == "anggota") "Batalkan" else "Hapus",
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
            when {
                state.isLoading -> LoadingBox()
                state.errorMessage != null && p == null -> {
                    ErrorRetryBox(state.errorMessage!!, onRetry = { viewModel.loadDetail(pinjamanId) })
                }
                p != null -> {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("No. Pinjaman: ${p.no_pinjaman}", style = MaterialTheme.typography.titleSmall)
                        if (!p.nama_anggota.isNullOrBlank()) {
                            Text("Anggota: ${p.nama_anggota}")
                        }
                        Text("Status: ${p.status.uppercase()}")
                        Text("Tanggal Pengajuan: ${FinanceCalculator.formatTanggal(p.tanggal_pengajuan)}")
                        if (!p.tanggal_persetujuan.isNullOrBlank()) {
                            Text("Tanggal Persetujuan: ${FinanceCalculator.formatTanggal(p.tanggal_persetujuan)}")
                        }
                        Text("Tujuan: ${p.tujuan}")
                        Text("Jumlah Pinjaman: ${FinanceCalculator.formatRupiah(p.jumlah_pinjaman)}")
                        Text("Tenor: ${p.tenor_bulan} bulan • Bunga: ${p.bunga_persen ?: 0.0}%/bln")
                        if (p.total_bunga != null) {
                            Text("Total Bunga: ${FinanceCalculator.formatRupiah(p.total_bunga)}")
                        }
                        if (p.total_tagihan != null) {
                            Text("Total Tagihan: ${FinanceCalculator.formatRupiah(p.total_tagihan)}")
                        }
                        Text("Sisa Tagihan: ${FinanceCalculator.formatRupiah(p.sisa_tagihan ?: 0.0)}")
                        if (!p.catatan_pengurus.isNullOrBlank()) {
                            Text("Catatan Pengurus: ${p.catatan_pengurus}", color = MaterialTheme.colorScheme.error)
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (role == "pengurus" && p.status == "diajukan") {
                            Button(onClick = { onProsesClick(p.id) }) { Text("Proses") }
                        }
                        if (role == "anggota" && p.status == "diajukan") {
                            OutlinedButton(onClick = { onEditClick(p.id) }) { Text("Ubah") }
                            OutlinedButton(
                                onClick = { showDeleteDialog = true },
                                enabled = !state.isSubmitting
                            ) { Text("Batalkan") }
                        }
                        if (role == "pengurus" && (p.status == "diajukan" || p.status == "ditolak")) {
                            OutlinedButton(
                                onClick = { showDeleteDialog = true },
                                enabled = !state.isSubmitting
                            ) { Text("Hapus") }
                        }
                        TextButton(onClick = onBack) { Text("Kembali") }
                    }

                    if (state.errorMessage != null) {
                        Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error)
                    }

                    HorizontalDivider(Modifier.padding(vertical = 8.dp))
                    Text("Jadwal Angsuran", style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        val jadwal = state.selectedPinjaman?.jadwal_angsuran.orEmpty()
        if (state.selectedPinjaman != null && jadwal.isEmpty()) {
            item { EmptyStateBox("Belum ada jadwal angsuran") }
        }
        items(jadwal, key = { it.id }) { ang ->
            val isOverdue = FinanceCalculator.isInstallmentOverdue(ang.jatuh_tempo, ang.status)
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Angsuran ke-${ang.angsuran_ke} • ${FinanceCalculator.formatRupiah(ang.total_tagihan)}")
                        Text(
                            "Pokok: ${FinanceCalculator.formatRupiah(ang.jumlah_pokok)} • Bunga: ${FinanceCalculator.formatRupiah(ang.jumlah_bunga)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text("Jatuh tempo: ${FinanceCalculator.formatTanggal(ang.jatuh_tempo)}", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = if (isOverdue) "Status: ${ang.status} (TERLAMBAT)" else "Status: ${ang.status}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
                        if (!ang.tanggal_bayar.isNullOrBlank()) {
                            Text(
                                "Dibayar: ${FinanceCalculator.formatTanggal(ang.tanggal_bayar)} (${ang.metode ?: "-"})",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (!ang.catatan_verifikasi.isNullOrBlank()) {
                            Text(
                                "Catatan verifikasi: ${ang.catatan_verifikasi}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    if (role == "anggota" && ang.status == "belum_bayar") {
                        Button(onClick = { onBayarAngsuranClick(ang.id) }) { Text("Bayar") }
                    }
                }
            }
        }
    }
}