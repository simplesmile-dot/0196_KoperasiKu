package com.example.koperasiku.screen

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.koperasiku.data.api.NetworkModule
import com.example.koperasiku.data.local.ProofFileManager
import com.example.koperasiku.domain.FinanceCalculator
import com.example.koperasiku.model.JenisSimpananDto
import com.example.koperasiku.model.SimpananDto
import com.example.koperasiku.model.UserDto
import com.example.koperasiku.ui1.*
import com.example.koperasiku.viewmodel.SimpananViewModel
import java.io.File
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PengurusSimpananScreen(viewModel: SimpananViewModel) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var editId by remember { mutableStateOf<Int?>(null) }
    var selectedAnggotaId by remember { mutableStateOf<Int?>(null) }
    var selectedJenisId by remember { mutableStateOf<Int?>(null) }
    var anggotaExpanded by remember { mutableStateOf(false) }
    var jenisExpanded by remember { mutableStateOf(false) }
    var filterJenisExpanded by remember { mutableStateOf(false) }
    var showFilters by remember { mutableStateOf(false) }

    var tipe by remember { mutableStateOf("setor") }
    var jumlah by remember { mutableStateOf("") }
    var tanggal by remember { mutableStateOf(FinanceCalculator.todayIsoJakarta()) }
    var keterangan by remember { mutableStateOf("") }
    var cameraTempFile by remember { mutableStateOf<File?>(null) }
    var cameraPermissionMessage by remember { mutableStateOf<String?>(null) }
    var deleteId by remember { mutableStateOf<Int?>(null) }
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

    LaunchedEffect(Unit) { viewModel.loadPengurusData() }

    LaunchedEffect(state.anggotaOptions) {
        if (editId == null && state.anggotaOptions.isNotEmpty() &&
            state.anggotaOptions.none { it.id == selectedAnggotaId }
        ) {
            selectedAnggotaId = state.anggotaOptions.first().id
        }
    }

    LaunchedEffect(state.jenisAktifOptions) {
        if (editId == null && state.jenisAktifOptions.isNotEmpty() &&
            state.jenisAktifOptions.none { it.id == selectedJenisId }
        ) {
            selectedJenisId = state.jenisAktifOptions.first().id
        }
    }

    fun resetForm() {
        editId = null
        tipe = "setor"
        jumlah = ""
        tanggal = FinanceCalculator.todayIsoJakarta()
        keterangan = ""
        viewModel.clearLocalProof()
    }

    val selectedAnggota: UserDto? = state.anggotaOptions.find { it.id == selectedAnggotaId }
    val selectedJenis: JenisSimpananDto? = (state.allJenisOptions.ifEmpty { state.jenisAktifOptions })
        .find { it.id == selectedJenisId }
    val selectedFilterJenis: JenisSimpananDto? = state.allJenisOptions.find { it.id == state.jenisSimpananFilterId }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            cameraPermissionMessage = null
            viewModel.onPickProofUri(uri)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val tmp = cameraTempFile
        if (ok && tmp != null) {
            cameraPermissionMessage = null
            viewModel.onPickProofUri(Uri.fromFile(tmp))
        }
    }

    fun startCameraCapture() {
        val file = ProofFileManager(context).createCameraTempFile()
        cameraTempFile = file
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        cameraLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraPermissionMessage = null
            startCameraCapture()
        } else {
            cameraPermissionMessage =
                "Izin kamera ditolak. Aktifkan di Setelan > Aplikasi > KoperasiKu > Perizinan."
        }
    }

    if (deleteId != null) {
        ConfirmDeleteDialog(
            message = "Hapus transaksi simpanan ini? Saldo akan dihitung ulang dan tidak boleh negatif.",
            onConfirm = {
                val id = deleteId!!
                deleteId = null
                viewModel.deleteSimpanan(id)
            },
            onDismiss = { deleteId = null }
        )
    }

    detailTrx?.let { trx ->
        val proofUrl = NetworkModule.resolveProofUrl(trx.bukti_path)
        AlertDialog(
            onDismissRequest = { detailTrx = null },
            title = { Text("Detail Transaksi Simpanan") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Anggota: ${trx.nama_anggota ?: "Anggota #${trx.anggota_id}"}")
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
                TextButton(onClick = {
                    editId = trx.id
                    selectedAnggotaId = trx.anggota_id
                    selectedJenisId = trx.jenis_simpanan_id
                    tipe = trx.tipe
                    jumlah = trx.jumlah.toLong().toString()
                    tanggal = trx.tanggal.take(10)
                    keterangan = trx.keterangan.orEmpty()
                    viewModel.clearLocalProof()
                    detailTrx = null
                }) { Text("Ubah") }
            },
            dismissButton = {
                TextButton(onClick = { detailTrx = null }) { Text("Tutup") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                if (editId == null) "Manajemen Simpanan" else "Ubah Transaksi #$editId",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                "Anggota aktif: ${state.anggotaOptions.size} • Jenis aktif: ${state.jenisAktifOptions.size}",
                style = MaterialTheme.typography.bodySmall
            )

            ExposedDropdownMenuBox(
                expanded = anggotaExpanded,
                onExpandedChange = { anggotaExpanded = !anggotaExpanded }
            ) {
                OutlinedTextField(
                    value = selectedAnggota?.let {
                        val nikLabel = it.nik?.takeIf { n -> n.isNotBlank() }?.let { n -> " • $n" } ?: ""
                        "${it.nama_lengkap}$nikLabel"
                    } ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Pilih Anggota") },
                    isError = state.fieldErrors["anggota"] != null,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = anggotaExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = anggotaExpanded,
                    onDismissRequest = { anggotaExpanded = false }
                ) {
                    state.anggotaOptions.forEach { anggota ->
                        DropdownMenuItem(
                            text = {
                                val nikLabel = anggota.nik?.takeIf { n -> n.isNotBlank() }?.let { n -> " • $n" } ?: ""
                                Text("${anggota.nama_lengkap}$nikLabel")
                            },
                            onClick = {
                                selectedAnggotaId = anggota.id
                                anggotaExpanded = false
                            }
                        )
                    }
                }
            }
            FieldErrorText(state.fieldErrors["anggota"])

            ExposedDropdownMenuBox(
                expanded = jenisExpanded,
                onExpandedChange = { jenisExpanded = !jenisExpanded }
            ) {
                OutlinedTextField(
                    value = selectedJenis?.nama ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Pilih Jenis Simpanan") },
                    isError = state.fieldErrors["jenis"] != null,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = jenisExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = jenisExpanded,
                    onDismissRequest = { jenisExpanded = false }
                ) {
                    state.jenisAktifOptions.forEach { jenis ->
                        DropdownMenuItem(
                            text = { Text(jenis.nama) },
                            onClick = {
                                selectedJenisId = jenis.id
                                jenisExpanded = false
                            }
                        )
                    }
                }
            }
            FieldErrorText(state.fieldErrors["jenis"])

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("setor" to "Setor", "tarik" to "Tarik").forEach { (code, label) ->
                    FilterChip(selected = tipe == code, onClick = { tipe = code }, label = { Text(label) })
                }
            }

            OutlinedTextField(
                value = jumlah,
                onValueChange = { input -> jumlah = input.filter { it.isDigit() || it == '.' } },
                label = { Text("Jumlah (Rp)") },
                singleLine = true,
                isError = state.fieldErrors["jumlah"] != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            FieldErrorText(state.fieldErrors["jumlah"])

            DatePickerField(
                label = "Tanggal Transaksi",
                value = tanggal,
                onValueChange = { tanggal = it },
                errorMessage = state.fieldErrors["tanggal"],
                selectableDates = pastOrTodayDates
            )

            OutlinedTextField(
                value = keterangan,
                onValueChange = { keterangan = it },
                label = { Text("Keterangan (Opsional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { galleryLauncher.launch("image/*") }) { Text("Pilih Galeri") }
                OutlinedButton(
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED

                        if (granted) {
                            startCameraCapture()
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    }
                ) { Text("Kamera") }
            }

            if (cameraPermissionMessage != null) {
                Text(cameraPermissionMessage!!, color = MaterialTheme.colorScheme.error)
            }

            state.localProofFile?.let { file ->
                AsyncImage(
                    model = file,
                    contentDescription = "Pratinjau bukti",
                    modifier = Modifier.fillMaxWidth().height(140.dp)
                )
            }

            if (state.errorMessage != null && state.items.isNotEmpty()) {
                Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error)
            }
            if (state.infoMessage != null) Text(state.infoMessage!!, color = MaterialTheme.colorScheme.primary)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        viewModel.saveSimpanan(
                            editId = editId,
                            anggotaId = selectedAnggotaId,
                            jenisSimpananId = selectedJenisId,
                            tipe = tipe,
                            jumlahText = jumlah,
                            tanggal = tanggal,
                            keterangan = keterangan,
                            onSaved = { resetForm() }
                        )
                    },
                    enabled = !state.isSubmitting,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (editId == null) "Simpan Transaksi" else "Simpan Perubahan")
                }
                if (editId != null) {
                    OutlinedButton(onClick = { resetForm() }) { Text("Batal Ubah") }
                }
            }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Riwayat Transaksi", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = { showFilters = !showFilters }) {
                    Text(if (showFilters) "Tutup Filter" else "Filter")
                }
            }

            OutlinedTextField(
                value = state.search,
                onValueChange = {
                    viewModel.updateFilters(
                        search = it,
                        jenisSimpananId = state.jenisSimpananFilterId,
                        tipe = state.tipeFilter,
                        tglMulai = state.tanggalMulai,
                        tglSelesai = state.tanggalSelesai
                    )
                    viewModel.loadPengurusData(1)
                },
                label = { Text("Cari nama anggota") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (showFilters) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ExposedDropdownMenuBox(
                        expanded = filterJenisExpanded,
                        onExpandedChange = { filterJenisExpanded = !filterJenisExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedFilterJenis?.nama ?: "Semua Jenis Simpanan",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Filter Jenis Simpanan") },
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
                                    viewModel.loadPengurusData(1)
                                }
                            )
                            state.allJenisOptions.forEach { jenis ->
                                DropdownMenuItem(
                                    text = { Text(jenis.nama) },
                                    onClick = {
                                        filterJenisExpanded = false
                                        viewModel.updateFilters(state.search, jenis.id, state.tipeFilter, state.tanggalMulai, state.tanggalSelesai)
                                        viewModel.loadPengurusData(1)
                                    }
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("" to "Semua", "setor" to "Setor", "tarik" to "Tarik").forEach { (code, label) ->
                            FilterChip(
                                selected = state.tipeFilter == code,
                                onClick = {
                                    viewModel.updateFilters(state.search, state.jenisSimpananFilterId, code, state.tanggalMulai, state.tanggalSelesai)
                                    viewModel.loadPengurusData(1)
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
                            viewModel.loadPengurusData(1)
                        },
                        allowClear = true,
                        selectableDates = pastOrTodayDates
                    )

                    DatePickerField(
                        label = "Sampai Tanggal",
                        value = state.tanggalSelesai,
                        onValueChange = {
                            viewModel.updateFilters(state.search, state.jenisSimpananFilterId, state.tipeFilter, state.tanggalMulai, it)
                            viewModel.loadPengurusData(1)
                        },
                        allowClear = true,
                        selectableDates = pastOrTodayDates
                    )
                }
            }
        }

        if (state.isLoading) {
            item { LoadingBox() }
        } else if (state.errorMessage != null && state.items.isEmpty()) {
            item {
                ErrorRetryBox(state.errorMessage!!, onRetry = { viewModel.loadPengurusData() })
            }
        } else if (state.items.isEmpty()) {
            item { EmptyStateBox("Belum ada transaksi simpanan") }
        } else {
            items(state.items, key = { it.id }) { trx ->
                Card(modifier = Modifier.fillMaxWidth().clickable { detailTrx = trx }) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${trx.nama_anggota ?: "Anggota #${trx.anggota_id}"} • ${trx.tipe.uppercase()}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                "${trx.nama_jenis ?: "-"} • ${FinanceCalculator.formatTanggal(trx.tanggal)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(FinanceCalculator.formatRupiah(trx.jumlah), style = MaterialTheme.typography.bodyMedium)
                        }
                        Row {
                            TextButton(onClick = {
                                editId = trx.id
                                selectedAnggotaId = trx.anggota_id
                                selectedJenisId = trx.jenis_simpanan_id
                                tipe = trx.tipe
                                jumlah = trx.jumlah.toLong().toString()
                                tanggal = trx.tanggal.take(10)
                                keterangan = trx.keterangan.orEmpty()
                                viewModel.clearLocalProof()
                            }) { Text("Ubah") }
                            TextButton(onClick = { deleteId = trx.id }) { Text("Hapus") }
                        }
                    }
                }
            }
            item {
                PaginationBar(
                    page = state.page,
                    totalPages = state.totalPages,
                    onPrev = { viewModel.loadPengurusData(state.page - 1) },
                    onNext = { viewModel.loadPengurusData(state.page + 1) }
                )
            }
        }
    }
}