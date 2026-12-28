package com.example.koperasiku.screen

import androidx.compose.foundation.clickable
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
import com.example.koperasiku.model.SimpananDto
import com.example.koperasiku.ui1.*
import com.example.koperasiku.viewmodel.SimpananViewModel
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnggotaSimpananScreen(viewModel: SimpananViewModel) {
    val state by viewModel.uiState.collectAsState()
    var showFilters by remember { mutableStateOf(false) }
    var filterJenisExpanded by remember { mutableStateOf(false) }
    var detailTrx by remember { mutableStateOf<SimpananDto?>(null) }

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

    LaunchedEffect(Unit) { viewModel.loadAnggotaSimpanan() }

    detailTrx?.let { trx ->
        val proofUrl = NetworkModule.resolveProofUrl(trx.bukti_path)
        AlertDialog(
            onDismissRequest = { detailTrx = null },
            title = { Text("Detail Simpanan") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Jenis: ${trx.nama_jenis ?: "-"}")
                    Text("Tipe: ${trx.tipe.uppercase()}")
                    Text("Jumlah: ${FinanceCalculator.formatRupiah(trx.jumlah)}")
                    Text("Tanggal: ${FinanceCalculator.formatTanggal(trx.tanggal)}")
                    Text("Keterangan: ${trx.keterangan?.takeIf { it.isNotBlank() } ?: "-"}")
                    if (proofUrl != null) {
                        Spacer(Modifier.height(6.dp))
                        Text("Foto Bukti:", style = MaterialTheme.typography.labelMedium)
                        AsyncImage(
                            model = proofUrl,
                            contentDescription = "Foto bukti simpanan",
                            modifier = Modifier.fillMaxWidth().height(200.dp)
                        )
                    } else {
                        Text("Foto Bukti: Tidak ada", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { detailTrx = null }) { Text("Tutup") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text("Simpanan Saya", style = MaterialTheme.typography.headlineSmall)

            if (state.saldos.isNotEmpty()) {
                Text("Ringkasan Saldo per Jenis", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.saldos.forEach { s ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${s.kode} — ${s.nama}")
                                Text(FinanceCalculator.formatRupiah(s.saldo))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Riwayat Simpanan", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = { showFilters = !showFilters }) {
                    Text(if (showFilters) "Tutup Filter" else "Filter")
                }
            }

            OutlinedTextField(
                value = state.search,
                onValueChange = {
                    viewModel.updateFilters(it, state.jenisSimpananFilterId, state.tipeFilter, state.tanggalMulai, state.tanggalSelesai)
                    viewModel.loadAnggotaSimpanan(1)
                },
                label = { Text("Cari transaksi simpanan") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (showFilters) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                    if (state.saldos.isNotEmpty()) {
                        val selectedSaldoJenis = state.saldos.find { it.jenis_simpanan_id == state.jenisSimpananFilterId }
                        ExposedDropdownMenuBox(
                            expanded = filterJenisExpanded,
                            onExpandedChange = { filterJenisExpanded = !filterJenisExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedSaldoJenis?.nama ?: "Semua Jenis Simpanan",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Jenis Simpanan") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = filterJenisExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = filterJenisExpanded,
                                onDismissRequest = { filterJenisExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Semua Jenis Simpanan") },
                                    onClick = {
                                        filterJenisExpanded = false
                                        viewModel.updateFilters(state.search, null, state.tipeFilter, state.tanggalMulai, state.tanggalSelesai)
                                        viewModel.loadAnggotaSimpanan(1)
                                    }
                                )
                                state.saldos.forEach { s ->
                                    DropdownMenuItem(
                                        text = { Text("${s.kode} — ${s.nama}") },
                                        onClick = {
                                            filterJenisExpanded = false
                                            viewModel.updateFilters(state.search, s.jenis_simpanan_id, state.tipeFilter, state.tanggalMulai, state.tanggalSelesai)
                                            viewModel.loadAnggotaSimpanan(1)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("" to "Semua", "setor" to "Setor", "tarik" to "Tarik").forEach { (code, label) ->
                            FilterChip(
                                selected = state.tipeFilter == code,
                                onClick = {
                                    viewModel.updateFilters(state.search, state.jenisSimpananFilterId, code, state.tanggalMulai, state.tanggalSelesai)
                                    viewModel.loadAnggotaSimpanan(1)
                                },
                                label = { Text(label) }
                            )
                        }
                    }

                    DatePickerField(
                        label = "Dari Tanggal",
                        value = state.tanggalMulai,
                        onValueChange = {
                            viewModel.updateFilters(state.search, state.jenisSimpananFilterId, state.tipeFilter, it, state.tanggalSelesai)
                            viewModel.loadAnggotaSimpanan(1)
                        },
                        allowClear = true,
                        selectableDates = pastOrTodayDates
                    )

                    DatePickerField(
                        label = "Sampai Tanggal",
                        value = state.tanggalSelesai,
                        onValueChange = {
                            viewModel.updateFilters(state.search, state.jenisSimpananFilterId, state.tipeFilter, state.tanggalMulai, it)
                            viewModel.loadAnggotaSimpanan(1)
                        },
                        allowClear = true,
                        selectableDates = pastOrTodayDates
                    )
                }
            }
        }

        when {
            state.isLoading -> item { LoadingBox() }
            state.errorMessage != null -> item {
                ErrorRetryBox(state.errorMessage!!, onRetry = { viewModel.loadAnggotaSimpanan() })
            }
            state.items.isEmpty() -> item { EmptyStateBox("Belum ada riwayat simpanan") }
            else -> {
                items(state.items, key = { it.id }) { trx ->
                    Card(modifier = Modifier.fillMaxWidth().clickable { detailTrx = trx }) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${trx.nama_jenis ?: "-"} (${trx.tipe.uppercase()})", style = MaterialTheme.typography.titleSmall)
                            Text("${FinanceCalculator.formatTanggal(trx.tanggal)} • ${FinanceCalculator.formatRupiah(trx.jumlah)}")
                            if (!trx.keterangan.isNullOrBlank()) {
                                Text("Ket: ${trx.keterangan}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                item {
                    PaginationBar(
                        page = state.page,
                        totalPages = state.totalPages,
                        onPrev = { viewModel.loadAnggotaSimpanan(state.page - 1) },
                        onNext = { viewModel.loadAnggotaSimpanan(state.page + 1) }
                    )
                }
            }
        }
    }
}