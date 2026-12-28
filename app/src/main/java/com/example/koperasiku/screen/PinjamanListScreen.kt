package com.example.koperasiku.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.koperasiku.domain.FinanceCalculator
import com.example.koperasiku.ui1.*
import com.example.koperasiku.viewmodel.PinjamanViewModel
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PinjamanListScreen(
    role: String,
    viewModel: PinjamanViewModel,
    onAjukanClick: (Int?) -> Unit,
    onDetailClick: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showDateFilter by remember { mutableStateOf(false) }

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

    LaunchedEffect(Unit) { viewModel.loadList() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Pinjaman", style = MaterialTheme.typography.headlineSmall)
            if (role == "anggota") {
                Button(onClick = { onAjukanClick(null) }) { Text("Ajukan") }
            }
        }

        OutlinedTextField(
            value = state.search,
            onValueChange = { viewModel.updateFilters(it, state.statusFilter, state.tanggalMulai, state.tanggalSelesai) },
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
                "diajukan" to "Diajukan",
                "disetujui" to "Disetujui",
                "ditolak" to "Ditolak",
                "lunas" to "Lunas"
            ).forEach { (code, label) ->
                FilterChip(
                    selected = state.statusFilter == code,
                    onClick = { viewModel.updateFilters(state.search, code, state.tanggalMulai, state.tanggalSelesai) },
                    label = { Text(label) }
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = { showDateFilter = !showDateFilter }) {
                Text(if (showDateFilter) "Sembunyikan Filter Periode" else "Filter Periode")
            }
        }

        if (showDateFilter) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DatePickerField(
                    label = "Pengajuan Dari",
                    value = state.tanggalMulai,
                    onValueChange = { viewModel.updateFilters(state.search, state.statusFilter, it, state.tanggalSelesai) },
                    allowClear = true,
                    selectableDates = pastOrTodayDates
                )
                DatePickerField(
                    label = "Pengajuan Sampai",
                    value = state.tanggalSelesai,
                    onValueChange = { viewModel.updateFilters(state.search, state.statusFilter, state.tanggalMulai, it) },
                    allowClear = true,
                    selectableDates = pastOrTodayDates
                )
            }
        }

        when {
            state.isLoading -> LoadingBox(modifier = Modifier.weight(1f))
            state.errorMessage != null -> ErrorRetryBox(
                state.errorMessage!!,
                onRetry = { viewModel.loadList() },
                modifier = Modifier.weight(1f)
            )
            state.items.isEmpty() -> EmptyStateBox("Belum ada data pinjaman", modifier = Modifier.weight(1f))
            else -> {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.items, key = { it.id }) { p ->
                        Card(modifier = Modifier.fillMaxWidth().clickable { onDetailClick(p.id) }) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${p.no_pinjaman} • ${p.status.uppercase()}", style = MaterialTheme.typography.titleSmall)
                                if (!p.nama_anggota.isNullOrBlank()) {
                                    Text("Anggota: ${p.nama_anggota}", style = MaterialTheme.typography.bodySmall)
                                }
                                Text("Pokok: ${FinanceCalculator.formatRupiah(p.jumlah_pinjaman)} • Tenor: ${p.tenor_bulan} bln")
                                Text("Diajukan: ${FinanceCalculator.formatTanggal(p.tanggal_pengajuan)}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                PaginationBar(
                    page = state.page,
                    totalPages = state.totalPages,
                    onPrev = { viewModel.loadList(state.page - 1) },
                    onNext = { viewModel.loadList(state.page + 1) }
                )
            }
        }
    }
}
