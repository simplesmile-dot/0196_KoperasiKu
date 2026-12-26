package com.example.koperasiku.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.koperasiku.domain.FinanceCalculator
import com.example.koperasiku.ui1.ErrorRetryBox
import com.example.koperasiku.ui1.LoadingBox
import com.example.koperasiku.viewmodel.DashboardViewModel

@Composable
fun AnggotaDashboardScreen(viewModel: DashboardViewModel) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(Unit) { viewModel.loadDashboard() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Dashboard Anggota", style = MaterialTheme.typography.headlineSmall)
        when {
            state.isLoading -> LoadingBox()
            state.errorMessage != null -> ErrorRetryBox(state.errorMessage!!, onRetry = { viewModel.loadDashboard() })
            state.data != null -> {
                val d = state.data!!
                MetricCard("Total Saldo Simpanan", FinanceCalculator.formatRupiah(d.total_saldo_simpanan ?: 0.0))
                MetricCard(
                    "Pinjaman Aktif (Sisa Tagihan)",
                    if ((d.pinjaman_aktif_sisa_tagihan ?: 0.0) > 0.0) {
                        FinanceCalculator.formatRupiah(d.pinjaman_aktif_sisa_tagihan ?: 0.0)
                    } else {
                        "Tidak ada pinjaman aktif"
                    }
                )
                MetricCard(
                    "Angsuran Berikutnya",
                    if (!d.angsuran_berikutnya_jatuh_tempo.isNullOrBlank()) {
                        "${FinanceCalculator.formatRupiah(d.angsuran_berikutnya_nominal ?: 0.0)} • Jatuh tempo ${FinanceCalculator.formatTanggal(d.angsuran_berikutnya_jatuh_tempo)}"
                    } else {
                        "Tidak ada angsuran berikutnya"
                    }
                )
            }
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium)
        }
    }
}