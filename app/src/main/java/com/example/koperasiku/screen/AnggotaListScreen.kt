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
import com.example.koperasiku.viewmodel.AnggotaViewModel

@Composable
fun AnggotaListScreen(
    viewModel: AnggotaViewModel,
    onAddClick: () -> Unit,
    onDetailClick: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(Unit) { viewModel.loadList() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Manajemen Anggota", style = MaterialTheme.typography.headlineSmall)
            Button(onClick = onAddClick) { Text("Tambah") }
        }

        OutlinedTextField(
            value = state.search,
            onValueChange = { viewModel.updateSearch(it) },
            label = { Text("Cari nama, no. anggota, atau email") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("" to "Semua", "menunggu" to "Menunggu", "aktif" to "Aktif", "nonaktif" to "Nonaktif").forEach { (code, label) ->
                FilterChip(
                    selected = state.statusFilter == code,
                    onClick = { viewModel.updateStatusFilter(code) },
                    label = { Text(label) }
                )
            }
        }

        when {
            state.isLoading -> LoadingBox()
            state.errorMessage != null -> ErrorRetryBox(state.errorMessage!!, onRetry = { viewModel.loadList() })
            state.items.isEmpty() -> EmptyStateBox("Belum ada data anggota")
            else -> {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.items, key = { it.id }) { member ->
                        Card(modifier = Modifier.fillMaxWidth().clickable { onDetailClick(member.id) }) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("${member.no_anggota ?: "-"} • ${member.nama_lengkap}", style = MaterialTheme.typography.titleSmall)
                                Text("${member.email} • Status: ${member.status}", style = MaterialTheme.typography.bodySmall)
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