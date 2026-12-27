package com.example.koperasiku.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.koperasiku.domain.FinanceCalculator
import com.example.koperasiku.ui1.*
import com.example.koperasiku.viewmodel.AnggotaViewModel

@Composable
fun AnggotaDetailScreen(
    anggotaId: Int,
    viewModel: AnggotaViewModel,
    onBack: () -> Unit,
    onEditClick: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(anggotaId) { viewModel.loadDetail(anggotaId) }

    if (showDeleteDialog) {
        ConfirmDeleteDialog(
            message = "Hapus anggota ini? Jika memiliki transaksi simpanan/pinjaman, sistem akan menolak dan menyarankan penonaktifan.",
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteAnggota(anggotaId, onDeleted = onBack)
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Detail Anggota", style = MaterialTheme.typography.headlineSmall)
        val u = state.selectedAnggota
        if (state.isLoading) {
            LoadingBox()
        } else if (state.errorMessage != null && u == null) {
            ErrorRetryBox(state.errorMessage!!, onRetry = { viewModel.loadDetail(anggotaId) })
        } else if (u != null) {
            Text("No. Anggota: ${u.no_anggota ?: "-"}")
            Text("Nama: ${u.nama_lengkap}")
            Text("Email: ${u.email}")
            Text("No. HP: ${u.no_hp}")
            Text("NIK: ${u.nik ?: "-"}")
            Text("Alamat: ${u.alamat ?: "-"}")
            Text("Bergabung: ${FinanceCalculator.formatTanggal(u.tanggal_bergabung)}")
            Text("Status: ${u.status}")
            Text("Total Saldo Simpanan: ${FinanceCalculator.formatRupiah(u.total_saldo_simpanan ?: 0.0)}")
            Text("Pinjaman Aktif: ${u.jumlah_pinjaman_aktif ?: 0}")

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { viewModel.updateStatus(u.id, "aktif") }, enabled = !state.isSubmitting) {
                    Text("Aktifkan")
                }
                OutlinedButton(onClick = { viewModel.updateStatus(u.id, "nonaktif") }, enabled = !state.isSubmitting) {
                    Text("Nonaktifkan")
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onEditClick(u.id) }) { Text("Ubah") }
                OutlinedButton(onClick = { showDeleteDialog = true }, enabled = !state.isSubmitting) { Text("Hapus") }
                TextButton(onClick = onBack) { Text("Kembali") }
            }

            if (state.errorMessage != null) {
                Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error)
            }
            if (state.infoMessage != null) {
                Text(state.infoMessage!!, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
