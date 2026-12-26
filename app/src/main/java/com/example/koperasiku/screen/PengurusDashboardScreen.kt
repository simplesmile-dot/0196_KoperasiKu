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
fun PengurusDashboardScreen(viewModel: DashboardViewModel) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(Unit) { viewModel.loadDashboard() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Dashboard Pengurus", style = MaterialTheme.typography.headlineSmall)
        when {
            state.isLoading -> LoadingBox()
            state.errorMessage != null -> ErrorRetryBox(state.errorMessage!!, onRetry = { viewModel.loadDashboard() })
            state.data != null -> {
                val d = state.data!!
                MetricCard("Anggota Aktif", "${d.jumlah_anggota_aktif ?: 0} orang")
                MetricCard("Total Saldo Simpanan", FinanceCalculator.formatRupiah(d.total_saldo_simpanan ?: 0.0))
                MetricCard("Pinjaman Berjalan", "${d.jumlah_pinjaman_berjalan ?: 0} pinjaman")
                MetricCard("Angsuran Menunggu Verifikasi", "${d.jumlah_angsuran_menunggu_verifikasi ?: 0} angsuran")
                MetricCard("Angsuran Terlambat", "${d.jumlah_angsuran_terlambat ?: 0} angsuran")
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