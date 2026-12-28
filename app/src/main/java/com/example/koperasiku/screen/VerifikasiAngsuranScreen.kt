package com.example.koperasiku.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.koperasiku.data.api.NetworkModule
import com.example.koperasiku.domain.FinanceCalculator
import com.example.koperasiku.model.AngsuranDto
import com.example.koperasiku.ui1.*
import com.example.koperasiku.viewmodel.AngsuranViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerifikasiAngsuranScreen(
    viewModel: AngsuranViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showDateFilter by remember { mutableStateOf(false) }
    var deletePembayaranId by remember { mutableStateOf<Int?>(null) }
    var detailAngsuran by remember { mutableStateOf<AngsuranDto?>(null) }
    var catatanTolakDialog by remember { mutableStateOf("") }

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

    detailAngsuran?.let { ang ->
        val proofUrl = NetworkModule.resolveProofUrl(ang.bukti_path)
        val isOverdue = FinanceCalculator.isInstallmentOverdue(ang.jatuh_tempo, ang.status)
        AlertDialog(
            onDismissRequest = { detailAngsuran = null },
            title = { Text("Detail Angsuran Ke-${ang.angsuran_ke}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("No. Pinjaman: ${ang.no_pinjaman ?: "-"}")
                    Text("Anggota: ${ang.nama_anggota ?: "-"}")
                    Text("Total Tagihan: ${FinanceCalculator.formatRupiah(ang.total_tagihan)}")
                    Text("Pokok: ${FinanceCalculator.formatRupiah(ang.jumlah_pokok)} • Bunga: ${FinanceCalculator.formatRupiah(ang.jumlah_bunga)}", style = MaterialTheme.typography.bodySmall)
                    Text("Jatuh Tempo: ${FinanceCalculator.formatTanggal(ang.jatuh_tempo)}")
                    Text(
                        text = if (isOverdue) "Status: ${ang.status} (TERLAMBAT)" else "Status: ${ang.status}",
                        color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                    if (!ang.metode.isNullOrBlank()) Text("Metode: ${ang.metode}")
                    if (!ang.tanggal_bayar.isNullOrBlank()) Text("Tanggal Bayar: ${FinanceCalculator.formatTanggal(ang.tanggal_bayar)}")
                    if (!ang.catatan_verifikasi.isNullOrBlank()) {
                        Text("Catatan Verifikasi: ${ang.catatan_verifikasi}", color = MaterialTheme.colorScheme.error)
                    }

                    if (proofUrl != null) {
                        Spacer(Modifier.height(6.dp))
                        Text("Foto Bukti Pembayaran:", style = MaterialTheme.typography.labelMedium)
                        AsyncImage(
                            model = proofUrl,
                            contentDescription = "Foto bukti pembayaran",
                            modifier = Modifier.fillMaxWidth().height(220.dp)
                        )
                    } else {
                        Text("Foto Bukti: Tidak ada", style = MaterialTheme.typography.bodySmall)
                    }

                    if (ang.status == "menunggu_verifikasi") {
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = catatanTolakDialog,
                            onValueChange = { catatanTolakDialog = it },
                            label = { Text("Catatan penolakan (wajib jika ditolak)") },
                            isError = state.fieldErrors["catatan"] != null,
                            modifier = Modifier.fillMaxWidth()
                        )
                        FieldErrorText(state.fieldErrors["catatan"])
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    viewModel.verifikasi(ang.id, "terima", "", onDone = {
                                        detailAngsuran = null
                                        catatanTolakDialog = ""
                                    })
                                },
                                enabled = !state.isSubmitting
                            ) { Text("Terima") }
                            OutlinedButton(
                                onClick = {
                                    viewModel.verifikasi(ang.id, "tolak", catatanTolakDialog, onDone = {
                                        detailAngsuran = null
                                        catatanTolakDialog = ""
                                    })
                                },
                                enabled = !state.isSubmitting
                            ) { Text("Tolak") }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    detailAngsuran = null
                    catatanTolakDialog = ""
                }) { Text("Tutup") }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Verifikasi Angsuran", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = state.search,
            onValueChange = { viewModel.updateSearchAndStatus(it, state.statusFilter) },
            label = { Text("Cari no. pinjaman atau nama anggota") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "" to "Semua",
                "menunggu_verifikasi" to "Menunggu",
                "belum_bayar" to "Belum Bayar",
                "lunas" to "Lunas"
            ).forEach { (code, label) ->
                FilterChip(
                    selected = state.statusFilter == code,
                    onClick = { viewModel.updateSearchAndStatus(state.search, code) },
                    label = { Text(label) }
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = { showDateFilter = !showDateFilter }) {
                Text(if (showDateFilter) "Sembunyikan Filter Jatuh Tempo" else "Filter Jatuh Tempo")
            }
        }

        if (showDateFilter) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DatePickerField(
                    label = "Jatuh Tempo Dari",
                    value = state.jatuhTempoMulai,
                    onValueChange = {
                        viewModel.updateFilters(state.search, state.statusFilter, it, state.jatuhTempoSelesai)
                    },
                    allowClear = true
                )
                DatePickerField(
                    label = "Jatuh Tempo Sampai",
                    value = state.jatuhTempoSelesai,
                    onValueChange = {
                        viewModel.updateFilters(state.search, state.statusFilter, state.jatuhTempoMulai, it)
                    },
                    allowClear = true
                )
            }
        }

        if (state.errorMessage != null && state.items.isNotEmpty()) {
            Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error)
        }
        if (state.infoMessage != null) Text(state.infoMessage!!, color = MaterialTheme.colorScheme.primary)

        when {
            state.isLoading -> LoadingBox(modifier = Modifier.weight(1f))
            state.errorMessage != null && state.items.isEmpty() -> {
                ErrorRetryBox(
                    state.errorMessage!!,
                    onRetry = { viewModel.loadVerifikasiList() },
                    modifier = Modifier.weight(1f)
                )
            }
            state.items.isEmpty() -> EmptyStateBox("Tidak ada data angsuran", modifier = Modifier.weight(1f))
            else -> {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.items, key = { it.id }) { ang ->
                        val isOverdue = FinanceCalculator.isInstallmentOverdue(ang.jatuh_tempo, ang.status)
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable {
                                viewModel.clearMessages()
                                catatanTolakDialog = ""
                                detailAngsuran = ang
                            }
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    "${ang.no_pinjaman ?: "-"} • Ke-${ang.angsuran_ke} • ${FinanceCalculator.formatRupiah(ang.total_tagihan)}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                if (!ang.nama_anggota.isNullOrBlank()) {
                                    Text("Anggota: ${ang.nama_anggota}", style = MaterialTheme.typography.bodySmall)
                                }
                                Text(
                                    text = if (isOverdue) {
                                        "Status: ${ang.status} (TERLAMBAT) • Tempo: ${FinanceCalculator.formatTanggal(ang.jatuh_tempo)}"
                                    } else {
                                        "Status: ${ang.status} • Tempo: ${FinanceCalculator.formatTanggal(ang.jatuh_tempo)}"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                                )
                                if (!ang.tanggal_bayar.isNullOrBlank()) {
                                    Text(
                                        "Bayar: ${FinanceCalculator.formatTanggal(ang.tanggal_bayar)} (${ang.metode ?: "-"})",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (ang.status == "menunggu_verifikasi") {
                                        Button(onClick = {
                                            viewModel.clearMessages()
                                            catatanTolakDialog = ""
                                            detailAngsuran = ang
                                        }) {
                                            Text("Lihat Bukti & Verifikasi")
                                        }
                                    }
                                    if (ang.status == "belum_bayar") {
                                        Button(
                                            onClick = { viewModel.catatTunai(ang.id, onDone = {}) },
                                            enabled = !state.isSubmitting
                                        ) {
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
                PaginationBar(
                    page = state.page,
                    totalPages = state.totalPages,
                    onPrev = { viewModel.loadVerifikasiList(state.page - 1) },
                    onNext = { viewModel.loadVerifikasiList(state.page + 1) }
                )
            }
        }

        OutlinedButton(onClick = onBack) { Text("Kembali") }
    }
}