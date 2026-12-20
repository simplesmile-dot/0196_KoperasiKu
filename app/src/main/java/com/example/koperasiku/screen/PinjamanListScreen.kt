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
fun PinjamanListScreen(
    role: String,
    viewModel: PinjamanViewModel,
    onAjukanClick: (Int?) -> Unit,
    onDetailClick: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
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
            modifier = Modifier.fillMaxWidth()
        )

        when {
            state.isLoading -> LoadingBox()
            state.errorMessage != null -> ErrorRetryBox(state.errorMessage!!, onRetry = { viewModel.loadList() })
            state.items.isEmpty() -> EmptyStateBox("Belum ada data pinjaman")
            else -> {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.items, key = { it.id }) { p ->
                        Card(modifier = Modifier.fillMaxWidth().clickable { onDetailClick(p.id) }) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${p.no_pinjaman} • ${p.status.uppercase()}", style = MaterialTheme.typography.titleSmall)
                                Text("Pokok: ${FinanceCalculator.formatRupiah(p.jumlah_pinjaman)} • Tenor: ${p.tenor_bulan} bln")
                                Text("Diajukan: ${FinanceCalculator.formatTanggal(p.tanggal_pengajuan)}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
