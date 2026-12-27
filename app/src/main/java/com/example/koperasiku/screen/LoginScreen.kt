package com.example.koperasiku.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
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
import com.example.koperasiku.model.UserDto
import com.example.koperasiku.ui1.FieldErrorText
import com.example.koperasiku.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: (UserDto?) -> Unit,
    onNavigateToRegister: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    var email by remember(state.currentUser) {
        mutableStateOf(state.currentUser?.email.orEmpty())
    }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Masuk KoperasiKu", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                if (state.errorMessage != null || state.fieldErrors.isNotEmpty()) {
                    viewModel.clearMessages()
                }
            },
            label = { Text("Email") },
            singleLine = true,
            isError = state.fieldErrors["email"] != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        FieldErrorText(state.fieldErrors["email"])

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                if (state.errorMessage != null || state.fieldErrors.isNotEmpty()) {
                    viewModel.clearMessages()
                }
            },
            label = { Text("Kata Sandi") },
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

        if (state.errorMessage != null) {
            Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error)
        }
        if (state.infoMessage != null) {
            Text(state.infoMessage!!, color = MaterialTheme.colorScheme.primary)
        }

        Button(
            onClick = {
                viewModel.login(email = email, password = password) { user ->
                    onLoginSuccess(user)
                }
            },
            enabled = !state.isSubmitting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (state.isSubmitting) "Memproses..." else "Masuk")
        }

        TextButton(
            onClick = onNavigateToRegister,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Belum punya akun? Daftar Anggota")
        }
    }
}