package com.example.koperasiku.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.koperasiku.domain.InputValidators
import com.example.koperasiku.ui1.ErrorRetryBox
import com.example.koperasiku.ui1.FieldErrorText
import com.example.koperasiku.ui1.LoadingBox
import com.example.koperasiku.viewmodel.ProfilViewModel

@Composable
fun ProfilScreen(
    viewModel: ProfilViewModel,
    onBack: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val profile = state.profile

    var nama by remember(profile?.id) {
        mutableStateOf(InputValidators.sanitizeName(profile?.nama_lengkap.orEmpty()))
    }
    var noHp by remember(profile?.id) {
        mutableStateOf(profile?.no_hp.orEmpty().filter { it.isDigit() })
    }
    var alamat by remember(profile?.id) {
        mutableStateOf(profile?.alamat.orEmpty())
    }

    val localErrors = remember { mutableStateMapOf<String, String>() }

    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    LaunchedEffect(state.infoMessage) {
        if (state.infoMessage?.startsWith("Kata sandi diperbarui") == true) {
            oldPassword = ""
            newPassword = ""
            confirmPassword = ""
            localErrors.clear()
        }
    }

    fun errorFor(key: String): String? = localErrors[key] ?: state.fieldErrors[key]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali"
                    )
                }
                Text(
                    text = "Profil Pengguna",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            TextButton(onClick = onLogout) {
                Text("Keluar")
            }
        }

        if (state.isLoading && profile == null) {
            LoadingBox()
            return@Column
        }
        if (state.errorMessage != null && profile == null) {
            ErrorRetryBox(state.errorMessage!!, onRetry = { viewModel.loadProfile() })
            return@Column
        }

        Text("Email: ${profile?.email.orEmpty()}")
        Text("No. Anggota: ${profile?.no_anggota.orEmpty()}")
        Text("Role: ${profile?.role.orEmpty()}")

        OutlinedTextField(
            value = nama,
            onValueChange = { input ->
                val filtered = InputValidators.sanitizeName(input)
                nama = filtered
                localErrors.remove("nama")
                viewModel.clearMessages()
            },
            label = { Text("Nama Lengkap") },
            singleLine = true,
            isError = errorFor("nama") != null,
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(errorFor("nama"))

        OutlinedTextField(
            value = noHp,
            onValueChange = { input ->
                val filtered = input.filter { it.isDigit() }
                noHp = filtered
                localErrors.remove("no_hp")
                viewModel.clearMessages()
            },
            label = { Text("Nomor HP") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            isError = errorFor("no_hp") != null,
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(errorFor("no_hp"))

        OutlinedTextField(
            value = alamat,
            onValueChange = { input ->
                alamat = input
                localErrors.remove("alamat")
                viewModel.clearMessages()
            },
            label = { Text("Alamat") },
            isError = errorFor("alamat") != null,
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(errorFor("alamat"))

        if (state.errorMessage != null) {
            Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error)
        }
        if (state.infoMessage != null) {
            Text(state.infoMessage!!, color = MaterialTheme.colorScheme.primary)
        }

        Button(
            onClick = {
                localErrors.clear()
                val normalizedNama = InputValidators.normalizeName(nama)
                val namaValidation = InputValidators.validateName(normalizedNama)
                if (namaValidation != null) localErrors["nama"] = namaValidation

                val phoneValidation = InputValidators.validatePhone(noHp)
                if (phoneValidation != null) localErrors["no_hp"] = phoneValidation

                if (alamat.trim().isBlank()) localErrors["alamat"] = "Alamat wajib diisi"

                if (localErrors.isNotEmpty()) return@Button

                viewModel.saveProfile(
                    namaLengkap = normalizedNama,
                    noHp = noHp,
                    alamat = alamat.trim()
                )
            },
            enabled = !state.isSubmitting && !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Simpan Profil")
        }

        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        Text("Ganti Kata Sandi", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = oldPassword,
            onValueChange = {
                oldPassword = it
                localErrors.remove("password_lama")
                viewModel.clearMessages()
            },
            label = { Text("Kata Sandi Lama") },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = errorFor("password_lama") != null,
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (passwordVisible) "Sembunyikan kata sandi" else "Tampilkan kata sandi"
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(errorFor("password_lama"))

        OutlinedTextField(
            value = newPassword,
            onValueChange = {
                newPassword = it
                localErrors.remove("password_baru")
                localErrors.remove("konfirmasi")
                viewModel.clearMessages()
            },
            label = { Text("Kata Sandi Baru (min. 8 karakter)") },
            supportingText = { Text("Minimal 8 karakter") },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = errorFor("password_baru") != null,
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(errorFor("password_baru"))

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                localErrors.remove("konfirmasi")
                viewModel.clearMessages()
            },
            label = { Text("Konfirmasi Kata Sandi Baru") },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = errorFor("konfirmasi") != null,
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(errorFor("konfirmasi"))

        Button(
            onClick = {
                localErrors.clear()
                if (oldPassword.isBlank()) localErrors["password_lama"] = "Kata sandi lama wajib diisi"

                val passwordErr = InputValidators.validatePassword(newPassword)
                if (passwordErr != null) localErrors["password_baru"] = passwordErr

                if (confirmPassword != newPassword) localErrors["konfirmasi"] = "Konfirmasi kata sandi tidak cocok"

                if (localErrors.isNotEmpty()) return@Button

                viewModel.changePassword(
                    passwordLama = oldPassword,
                    passwordBaru = newPassword,
                    konfirmasi = confirmPassword
                )
            },
            enabled = !state.isSubmitting && !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ganti Kata Sandi")
        }
    }
}