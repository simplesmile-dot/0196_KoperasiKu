package com.example.koperasiku.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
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

    LaunchedEffect(angsuranId) { viewModel.loadDetail(angsuranId) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) viewModel.onPickProofUri(uri)
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val tmp = cameraTemp
        if (ok && tmp != null) viewModel.onPickProofUri(Uri.fromFile(tmp))
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Bayar Angsuran #$angsuranId", style = MaterialTheme.typography.headlineSmall)
        state.selectedAngsuran?.let { ang ->
            Text("Tagihan: ${FinanceCalculator.formatRupiah(ang.total_tagihan)}")
            Text("Jatuh Tempo: ${FinanceCalculator.formatTanggal(ang.jatuh_tempo)}")
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { galleryLauncher.launch("image/*") }) { Text("Pilih Galeri") }
            OutlinedButton(onClick = {
                val file = ProofFileManager(context).createCameraTempFile()
                cameraTemp = file
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                cameraLauncher.launch(uri)
            }) { Text("Ambil Foto") }
        }

        FieldErrorText(state.fieldErrors["bukti"])

        state.localProofFile?.let { file ->
            AsyncImage(
                model = file,
                contentDescription = "Pratinjau bukti angsuran",
                modifier = Modifier.fillMaxWidth().height(180.dp)
            )
        }

        if (state.errorMessage != null) Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { viewModel.kirimBuktiBayar(angsuranId, onDone = onBack) },
                enabled = !state.isSubmitting
            ) { Text("Kirim") }
            OutlinedButton(onClick = onBack) { Text("Batal") }
        }
    }
}
