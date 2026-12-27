package com.example.koperasiku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koperasiku.data.local.SessionData
import com.example.koperasiku.data.repository.KoperasiRepository
import com.example.koperasiku.domain.InputValidators
import com.example.koperasiku.model.RegisterRequest
import com.example.koperasiku.model.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isSubmitting: Boolean = false,
    val session: SessionData = SessionData(),
    val currentUser: UserDto? = null,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap()
)

class AuthViewModel(
    private val repo: KoperasiRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.sessionFlow.collect { session ->
                _uiState.update { it.copy(session = session) }
            }
        }
    }

    fun login(email: String, password: String, onSuccess: (UserDto?) -> Unit) {
        val errors = mutableMapOf<String, String>()
        InputValidators.validateEmail(email)?.let { errors["email"] = it }
        if (password.isBlank()) errors["password"] = "Kata sandi wajib diisi"

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, fieldErrors = emptyMap(), errorMessage = null) }
            repo.login(email.trim(), password)
                .onSuccess { authResponse ->
                    val user = authResponse.user
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            currentUser = user
                        )
                    }
                    onSuccess(user)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun register(
        nama: String,
        email: String,
        noHp: String,
        alamat: String,
        password: String,
        passwordConfirmation: String,
        onSuccess: () -> Unit
    ) {
        val errors = mutableMapOf<String, String>()
        InputValidators.validateName(nama)?.let { errors["nama"] = it }
        InputValidators.validateEmail(email)?.let { errors["email"] = it }
        InputValidators.validatePhone(noHp)?.let { errors["no_hp"] = it }
        if (alamat.isBlank()) errors["alamat"] = "Alamat wajib diisi"
        InputValidators.validatePassword(password)?.let { errors["password"] = it }
        if (passwordConfirmation.isBlank()) {
            errors["password_confirmation"] = "Konfirmasi kata sandi wajib diisi"
        } else if (passwordConfirmation != password) {
            errors["password_confirmation"] = "Konfirmasi kata sandi tidak cocok"
        }

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, fieldErrors = emptyMap(), errorMessage = null) }
            repo.register(
                RegisterRequest(
                    nama_lengkap = InputValidators.normalizeName(nama),
                    email = email.trim(),
                    no_hp = noHp.trim(),
                    alamat = alamat.trim(),
                    password = password,
                    password_confirmation = passwordConfirmation
                )
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        infoMessage = "Pendaftaran berhasil, menunggu persetujuan pengurus"
                    )
                }
                onSuccess()
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit = {}) {
        viewModelScope.launch {
            repo.logout()
            _uiState.value = AuthUiState()
            onLoggedOut()
        }
    }

    fun clearFieldError(key: String) {
        _uiState.update { it.copy(fieldErrors = it.fieldErrors - key, errorMessage = null) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null, fieldErrors = emptyMap()) }
    }
}