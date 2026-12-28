package com.example.koperasiku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koperasiku.data.repository.KoperasiRepository
import com.example.koperasiku.domain.InputValidators
import com.example.koperasiku.model.ChangePasswordRequest
import com.example.koperasiku.model.UpdateProfileRequest
import com.example.koperasiku.model.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfilUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val profile: UserDto? = null,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap()
)

class ProfilViewModel(private val repo: KoperasiRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfilUiState())
    val uiState: StateFlow<ProfilUiState> = _uiState.asStateFlow()

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repo.getProfile()
                .onSuccess { user -> _uiState.update { it.copy(isLoading = false, profile = user) } }
                .onFailure { err -> _uiState.update { it.copy(isLoading = false, errorMessage = err.message) } }
        }
    }

    fun saveProfile(namaLengkap: String, noHp: String, alamat: String) {
        val errors = mutableMapOf<String, String>()
        InputValidators.validateName(namaLengkap)?.let { errors["nama"] = it }
        InputValidators.validatePhone(noHp)?.let { errors["no_hp"] = it }
        if (alamat.isBlank()) errors["alamat"] = "Alamat wajib diisi"

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        val normalizedNama = InputValidators.normalizeName(namaLengkap)
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, fieldErrors = emptyMap(), errorMessage = null) }
            repo.updateProfile(UpdateProfileRequest(normalizedNama, noHp.trim(), alamat.trim()))
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            profile = updated,
                            infoMessage = "Profil berhasil diperbarui"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun changePassword(passwordLama: String, passwordBaru: String, konfirmasi: String) {
        val errors = mutableMapOf<String, String>()
        if (passwordLama.isBlank()) errors["password_lama"] = "Kata sandi lama wajib diisi"

        val passwordErr = InputValidators.validatePassword(passwordBaru)
        if (passwordErr != null) errors["password_baru"] = passwordErr

        if (konfirmasi != passwordBaru) errors["konfirmasi"] = "Konfirmasi kata sandi tidak cocok"

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, fieldErrors = emptyMap(), errorMessage = null) }
            repo.changePassword(ChangePasswordRequest(passwordLama, passwordBaru))
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            infoMessage = "Kata sandi diperbarui. Sesi lama telah dicabut."
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null, fieldErrors = emptyMap()) }
    }
}