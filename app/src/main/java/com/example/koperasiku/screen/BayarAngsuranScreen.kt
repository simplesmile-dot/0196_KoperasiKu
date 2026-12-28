package com.example.koperasiku.screen

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.koperasiku.data.local.ProofFileManager
import com.example.koperasiku.domain.FinanceCalculator
import com.example.koperasiku.ui1.*
import com.example.koperasiku.viewmodel.AngsuranViewModel
import java.io.File

@Composable
fun BayarAngsuranScreen(
    angsuranId: Int,
    viewModel: AngsuranViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var cameraTemp by remember { mutableStateOf<File?>(null) }
    var cameraPermissionMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(angsuranId) { viewModel.loadDetail(angsuranId) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            cameraPermissionMessage = null
            viewModel.onPickProofUri(uri)
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val tmp = cameraTemp
        if (ok && tmp != null) {
            cameraPermissionMessage = null
            viewModel.onPickProofUri(Uri.fromFile(tmp))
        }
    }

    fun startCameraCapture() {
        val file = ProofFileManager(context).createCameraTempFile()
        cameraTemp = file
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Bayar Angsuran #$angsuranId", style = MaterialTheme.typography.headlineSmall)

        when {
            state.isLoading -> LoadingBox()
            state.errorMessage != null && state.selectedAngsuran == null -> {
                ErrorRetryBox(state.errorMessage!!, onRetry = { viewModel.loadDetail(angsuranId) })
            }
            else -> {
                state.selectedAngsuran?.let { ang ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("No. Pinjaman: ${ang.no_pinjaman ?: "-"}")
                            Text("Angsuran ke-${ang.angsuran_ke}")
                            Text("Tagihan: ${FinanceCalculator.formatRupiah(ang.total_tagihan)}")
                            Text("Jatuh Tempo: ${FinanceCalculator.formatTanggal(ang.jatuh_tempo)}")
                            if (!ang.catatan_verifikasi.isNullOrBlank()) {
                                Text(
                                    "Catatan penolakan sebelumnya: ${ang.catatan_verifikasi}",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { galleryLauncher.launch("image/*") }) { Text("Pilih Galeri") }
                    OutlinedButton(onClick = {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            startCameraCapture()
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    }) { Text("Ambil Foto") }
                }

                if (cameraPermissionMessage != null) {
                    Text(cameraPermissionMessage!!, color = MaterialTheme.colorScheme.error)
                }

                FieldErrorText(state.fieldErrors["bukti"])

                state.localProofFile?.let { file ->
                    AsyncImage(
                        model = file,
                        contentDescription = "Pratinjau bukti angsuran",
                        modifier = Modifier.fillMaxWidth().height(200.dp)
                    )
                }

                if (state.errorMessage != null) Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.kirimBuktiBayar(angsuranId, onDone = onBack) },
                        enabled = !state.isSubmitting
                    ) { Text(if (state.isSubmitting) "Mengirim..." else "Kirim") }
                    OutlinedButton(onClick = onBack) { Text("Batal") }
                }
            }
        }
    }
}
