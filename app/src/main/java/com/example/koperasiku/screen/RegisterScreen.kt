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
import com.example.koperasiku.domain.InputValidators
import com.example.koperasiku.ui1.FieldErrorText

@Composable
fun RegisterScreen(
    isSubmitting: Boolean = false,
    errorMessage: String? = null,
    infoMessage: String? = null,
    fieldErrors: Map<String, String> = emptyMap(),
    onClearFieldError: (String) -> Unit = {},
    onRegister: (
        nama: String,
        email: String,
        noHp: String,
        alamat: String,
        password: String,
        passwordConfirmation: String
    ) -> Unit,
    onBackToLogin: () -> Unit
) {
    var nama by remember { mutableStateOf("") }
    var namaError by remember { mutableStateOf<String?>(null) }
    var email by remember { mutableStateOf("") }
    var noHp by remember { mutableStateOf("") }
    var alamat by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordConfirmation by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Daftar Anggota", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = nama,
            onValueChange = { input ->
                val filtered = InputValidators.sanitizeName(input)
                nama = filtered
                namaError = InputValidators.validateName(filtered)
                onClearFieldError("nama")
            },
            label = { Text("Nama Lengkap") },
            singleLine = true,
            isError = namaError != null || fieldErrors["nama"] != null,
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(namaError ?: fieldErrors["nama"])

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                onClearFieldError("email")
            },
            label = { Text("Email") },
            singleLine = true,
            isError = fieldErrors["email"] != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(fieldErrors["email"])

        OutlinedTextField(
            value = noHp,
            onValueChange = { input ->
                noHp = input.filter { it.isDigit() }
                onClearFieldError("no_hp")
            },
            label = { Text("Nomor HP") },
            singleLine = true,
            isError = fieldErrors["no_hp"] != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(fieldErrors["no_hp"])

        OutlinedTextField(
            value = alamat,
            onValueChange = {
                alamat = it
                onClearFieldError("alamat")
            },
            label = { Text("Alamat") },
            isError = fieldErrors["alamat"] != null,
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(fieldErrors["alamat"])

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                onClearFieldError("password")
                onClearFieldError("password_confirmation")
            },
            label = { Text("Kata Sandi (min. 8 karakter)") },
            singleLine = true,
            isError = fieldErrors["password"] != null,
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
        FieldErrorText(fieldErrors["password"])

        OutlinedTextField(
            value = passwordConfirmation,
            onValueChange = {
                passwordConfirmation = it
                onClearFieldError("password_confirmation")
            },
            label = { Text("Konfirmasi Kata Sandi") },
            singleLine = true,
            isError = fieldErrors["password_confirmation"] != null,
            visualTransformation = if (passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(fieldErrors["password_confirmation"])

        if (errorMessage != null) {
            Text(errorMessage, color = MaterialTheme.colorScheme.error)
        }
        if (infoMessage != null) {
            Text(infoMessage, color = MaterialTheme.colorScheme.primary)
        }

        Button(
            onClick = {
                val errNama = InputValidators.validateName(nama)
                namaError = errNama
                if (errNama != null) return@Button

                onRegister(
                    InputValidators.normalizeName(nama),
                    email.trim(),
                    noHp,
                    alamat.trim(),
                    password,
                    passwordConfirmation
                )
            },
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isSubmitting) "Memproses..." else "Daftar")
        }

        TextButton(onClick = onBackToLogin, modifier = Modifier.fillMaxWidth()) {
            Text("Sudah punya akun? Masuk")
        }
    }
}