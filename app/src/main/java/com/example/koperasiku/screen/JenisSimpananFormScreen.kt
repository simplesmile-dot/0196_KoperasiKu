package com.example.koperasiku.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.koperasiku.ui1.*
import com.example.koperasiku.viewmodel.JenisSimpananViewModel

@Composable
fun JenisSimpananFormScreen(
    editId: Int?,
    viewModel: JenisSimpananViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val existing = state.items.find { it.id == editId }

    LaunchedEffect(editId) {
        if (editId != null && existing == null) {
            viewModel.loadList()
        }
    }

    var kode by remember(existing) { mutableStateOf(existing?.kode.orEmpty()) }
    var nama by remember(existing) { mutableStateOf(existing?.nama.orEmpty()) }
    var nominal by remember(existing) { mutableStateOf(existing?.nominal_default?.toLong()?.toString().orEmpty()) }
    var dapatDitarik by remember(existing) { mutableStateOf((existing?.dapat_ditarik ?: 0) == 1) }
    var keterangan by remember(existing) { mutableStateOf(existing?.keterangan.orEmpty()) }
    var status by remember(existing) { mutableStateOf(existing?.status ?: "aktif") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(if (editId == null) "Tambah Jenis Simpanan" else "Ubah Jenis Simpanan", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = kode,
            onValueChange = { kode = it },
            label = { Text("Kode (mis. POKOK, WAJIB)") },
            singleLine = true,
            isError = state.fieldErrors["kode"] != null,
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(state.fieldErrors["kode"])

        OutlinedTextField(
            value = nama,
            onValueChange = { nama = it },
            label = { Text("Nama Jenis Simpanan") },
            singleLine = true,
            isError = state.fieldErrors["nama"] != null,
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(state.fieldErrors["nama"])

        OutlinedTextField(
            value = nominal,
            onValueChange = { input -> nominal = input.filter { it.isDigit() || it == '.' } },
            label = { Text("Nominal Bawaan (Opsional)") },
            singleLine = true,
            isError = state.fieldErrors["nominal"] != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(state.fieldErrors["nominal"])

        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Checkbox(checked = dapatDitarik, onCheckedChange = { dapatDitarik = it })
            Text("Dapat ditarik oleh anggota")
        }

        OutlinedTextField(value = keterangan, onValueChange = { keterangan = it }, label = { Text("Keterangan") }, modifier = Modifier.fillMaxWidth())

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("aktif", "nonaktif").forEach { st ->
                FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st) })
            }
        }

        if (state.errorMessage != null) Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { viewModel.saveJenis(editId, kode, nama, nominal, dapatDitarik, keterangan, status, onBack) },
                enabled = !state.isSubmitting
            ) { Text(if (state.isSubmitting) "Menyimpan..." else "Simpan") }
            OutlinedButton(onClick = onBack) { Text("Batal") }
        }
    }
}