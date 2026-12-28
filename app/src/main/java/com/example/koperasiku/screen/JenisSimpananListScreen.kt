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
import com.example.koperasiku.model.JenisSimpananDto
import com.example.koperasiku.ui1.*
import com.example.koperasiku.viewmodel.JenisSimpananViewModel

@Composable
fun JenisSimpananListScreen(
    viewModel: JenisSimpananViewModel,
    onBack: () -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var targetDeleteId by remember { mutableStateOf<Int?>(null) }
    var detailItem by remember { mutableStateOf<JenisSimpananDto?>(null) }

    LaunchedEffect(Unit) { viewModel.loadList() }

    if (targetDeleteId != null) {
        ConfirmDeleteDialog(
            message = "Hapus jenis simpanan ini? Jika sudah dipakai transaksi, penghapusan akan ditolak.",
            onConfirm = {
                val id = targetDeleteId!!
                targetDeleteId = null
                viewModel.deleteJenis(id)
            },
            onDismiss = { targetDeleteId = null }
        )
    }

    detailItem?.let { item ->
        AlertDialog(
            onDismissRequest = { detailItem = null },
            title = { Text("${item.kode} — ${item.nama}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Status: ${item.status}")
                    Text("Nominal bawaan: ${item.nominal_default?.let { FinanceCalculator.formatRupiah(it) } ?: "-"}")
                    Text("Dapat ditarik: ${if (item.dapat_ditarik == 1) "Ya" else "Tidak"}")
                    Text("Keterangan: ${item.keterangan?.takeIf { it.isNotBlank() } ?: "-"}")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val editId = item.id
                    detailItem = null
                    onEditClick(editId)
                }) { Text("Ubah") }
            },
            dismissButton = {
                TextButton(onClick = { detailItem = null }) { Text("Tutup") }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Jenis Simpanan", style = MaterialTheme.typography.headlineSmall)
            Button(onClick = onAddClick) { Text("Tambah") }
        }

        OutlinedTextField(
            value = state.search,
            onValueChange = { viewModel.updateSearch(it) },
            label = { Text("Cari kode atau nama jenis simpanan") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (state.errorMessage != null && state.items.isNotEmpty()) {
            Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error)
        }
        if (state.infoMessage != null) Text(state.infoMessage!!, color = MaterialTheme.colorScheme.primary)

        when {
            state.isLoading -> LoadingBox(modifier = Modifier.weight(1f))
            state.errorMessage != null && state.items.isEmpty() -> {
                ErrorRetryBox(
                    message = state.errorMessage!!,
                    onRetry = { viewModel.loadList() },
                    modifier = Modifier.weight(1f)
                )
            }
            state.items.isEmpty() -> EmptyStateBox("Belum ada jenis simpanan", modifier = Modifier.weight(1f))
            else -> {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.items, key = { it.id }) { item ->
                        Card(modifier = Modifier.fillMaxWidth().clickable { detailItem = item }) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${item.kode} — ${item.nama} (${item.status})", style = MaterialTheme.typography.titleSmall)
                                Text("Nominal bawaan: ${item.nominal_default?.let { FinanceCalculator.formatRupiah(it) } ?: "-"}", style = MaterialTheme.typography.bodySmall)
                                Text("Dapat ditarik: ${if (item.dapat_ditarik == 1) "Ya" else "Tidak"}", style = MaterialTheme.typography.bodySmall)
                                if (!item.keterangan.isNullOrBlank()) {
                                    Text("Keterangan: ${item.keterangan}", style = MaterialTheme.typography.bodySmall)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = { onEditClick(item.id) }) { Text("Ubah") }
                                    TextButton(onClick = { targetDeleteId = item.id }) { Text("Hapus") }
                                }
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

        OutlinedButton(onClick = onBack) { Text("Kembali") }
    }
}
