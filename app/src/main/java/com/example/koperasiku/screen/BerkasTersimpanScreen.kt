package com.example.koperasiku.screen

import android.content.Intent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.koperasiku.domain.FinanceCalculator
import com.example.koperasiku.ui1.ConfirmDeleteDialog
import com.example.koperasiku.ui1.EmptyStateBox
import com.example.koperasiku.viewmodel.LaporanViewModel

@Composable
fun BerkasTersimpanScreen(
    viewModel: LaporanViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var targetDelete by remember { mutableStateOf<com.example.koperasiku.data.local.SavedReportFile?>(null) }

    LaunchedEffect(Unit) { viewModel.refreshSavedFiles() }

    if (targetDelete != null) {
        ConfirmDeleteDialog(
            message = "Hapus berkas ${targetDelete!!.name}?",
            onConfirm = {
                val f = targetDelete!!
                targetDelete = null
                viewModel.deleteFile(f)
            },
            onDismiss = { targetDelete = null }
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Berkas Tersimpan (Documents/KoperasiKu)", style = MaterialTheme.typography.titleLarge)

        if (state.savedFiles.isEmpty()) {
            EmptyStateBox("Belum ada berkas CSV tersimpan")
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.savedFiles, key = { it.path }) { file ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(file.name, style = MaterialTheme.typography.titleSmall)
                            Text("Diperbarui: ${FinanceCalculator.formatTanggal(java.time.Instant.ofEpochMilli(file.lastModifiedMillis).atZone(FinanceCalculator.JAKARTA_ZONE).toLocalDate().toString())}", style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { viewModel.openPreview(file) }) { Text("Buka") }
                                TextButton(onClick = {
                                    runCatching {
                                        val chooser = Intent.createChooser(viewModel.shareIntent(file), "Bagikan Laporan CSV")
                                        context.startActivity(chooser)
                                    }
                                }) { Text("Bagikan") }
                                TextButton(onClick = { targetDelete = file }) { Text("Hapus") }
                            }
                        }
                    }
                }
            }
        }

        if (state.selectedFile != null) {
            Card(modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Pratinjau: ${state.selectedFile!!.name}", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                        TextButton(onClick = { viewModel.closePreview() }) { Text("Tutup") }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .horizontalScroll(rememberScrollState())
                    ) {
                        Text(state.previewContent, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        OutlinedButton(onClick = onBack) { Text("Kembali") }
    }
}