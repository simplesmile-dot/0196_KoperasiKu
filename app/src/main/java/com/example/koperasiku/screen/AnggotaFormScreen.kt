package com.example.koperasiku.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.koperasiku.domain.FinanceCalculator
import com.example.koperasiku.domain.InputValidators
import com.example.koperasiku.ui1.*
import com.example.koperasiku.viewmodel.AnggotaViewModel
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnggotaFormScreen(
    editId: Int?,
    viewModel: AnggotaViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val existing = if (editId != null) state.selectedAnggota else null

    var nama by remember(existing) {
        mutableStateOf(InputValidators.sanitizeName(existing?.nama_lengkap.orEmpty()))
    }
    var namaError by remember { mutableStateOf<String?>(null) }
    var email by remember(existing) { mutableStateOf(existing?.email.orEmpty()) }
    var noHp by remember(existing) {
        mutableStateOf(existing?.no_hp.orEmpty().filter { it.isDigit() })
    }
    var alamat by remember(existing) { mutableStateOf(existing?.alamat.orEmpty()) }
    var nik by remember(existing) {
        mutableStateOf(existing?.nik.orEmpty().filter { it.isDigit() }.take(16))
    }
    var tgl by remember(existing) {
        mutableStateOf(existing?.tanggal_bergabung?.take(10) ?: FinanceCalculator.todayIsoJakarta())
    }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var status by remember(existing) { mutableStateOf(existing?.status ?: "aktif") }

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            if (editId == null) "Tambah Anggota" else "Ubah Anggota",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = nama,
            onValueChange = { input ->
                val filtered = InputValidators.sanitizeName(input)
                nama = filtered
                namaError = InputValidators.validateName(filtered)
            },
            label = { Text("Nama Lengkap") },
            singleLine = true,
            isError = namaError != null || state.fieldErrors["nama"] != null,
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(namaError ?: state.fieldErrors["nama"])

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            isError = state.fieldErrors["email"] != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(state.fieldErrors["email"])

        OutlinedTextField(
            value = noHp,
            onValueChange = { input -> noHp = input.filter { it.isDigit() } },
            label = { Text("Nomor HP") },
            singleLine = true,
            isError = state.fieldErrors["no_hp"] != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(state.fieldErrors["no_hp"])

        OutlinedTextField(
            value = nik,
            onValueChange = { input -> nik = input.filter { it.isDigit() }.take(16) },
            label = { Text("NIK (16 digit)") },
            singleLine = true,
            isError = state.fieldErrors["nik"] != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(state.fieldErrors["nik"])

        OutlinedTextField(
            value = alamat,
            onValueChange = { alamat = it },
            label = { Text("Alamat") },
            isError = state.fieldErrors["alamat"] != null,
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(state.fieldErrors["alamat"])

        DatePickerField(
            label = "Tanggal Bergabung",
            value = tgl,
            onValueChange = { tgl = it },
            errorMessage = state.fieldErrors["tanggal"],
            selectableDates = pastOrTodayDates
        )

        if (editId == null) {
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Kata Sandi Awal") },
                singleLine = true,
                isError = state.fieldErrors["password"] != null,
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Filled.VisibilityOff
                            } else {
                                Icons.Filled.Visibility
                            },
                            contentDescription = if (passwordVisible) {
                                "Sembunyikan kata sandi"
                            } else {
                                "Tampilkan kata sandi"
                            }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            FieldErrorText(state.fieldErrors["password"])
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("menunggu", "aktif", "nonaktif").forEach { st ->
                FilterChip(
                    selected = status == st,
                    onClick = { status = st },
                    label = { Text(st) }
                )
            }
        }

        if (state.errorMessage != null) {
            Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    val errNama = InputValidators.validateName(nama)
                    namaError = errNama
                    if (errNama != null) return@Button

                    viewModel.saveAnggota(
                        editId = editId,
                        nama = InputValidators.normalizeName(nama),
                        email = email,
                        noHp = noHp,
                        alamat = alamat,
                        nik = nik,
                        tanggalBergabung = tgl,
                        passwordAwal = password,
                        status = status,
                        onSaved = onBack
                    )
                },
                enabled = !state.isSubmitting
            ) {
                Text("Simpan")
            }
            OutlinedButton(onClick = onBack) { Text("Batal") }
        }
    }
}