package com.example.koperasiku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koperasiku.data.repository.KoperasiRepository
import com.example.koperasiku.model.CreateAnggotaRequest
import com.example.koperasiku.model.UpdateAnggotaRequest
import com.example.koperasiku.model.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.koperasiku.domain.InputValidators

data class AnggotaUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val items: List<UserDto> = emptyList(),
    val selectedAnggota: UserDto? = null,
    val page: Int = 1,
    val totalPages: Int = 1,
    val search: String = "",
    val statusFilter: String = "",
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap()
)

class AnggotaViewModel(private val repo: KoperasiRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(AnggotaUiState())
    val uiState: StateFlow<AnggotaUiState> = _uiState.asStateFlow()

    fun loadList(page: Int = _uiState.value.page) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repo.getAnggotaList(
                search = _uiState.value.search,
                status = _uiState.value.statusFilter,
                page = page
            ).onSuccess { paged ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        items = paged.items,
                        page = paged.page,
                        totalPages = paged.totalPages.coerceAtLeast(1)
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
            }
        }
    }

    fun updateSearch(query: String) {
        _uiState.update { it.copy(search = query, page = 1) }
        loadList(1)
    }

    fun updateStatusFilter(status: String) {
        _uiState.update { it.copy(statusFilter = status, page = 1) }
        loadList(1)
    }

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repo.getAnggotaDetail(id)
                .onSuccess { user -> _uiState.update { it.copy(isLoading = false, selectedAnggota = user) } }
                .onFailure { err -> _uiState.update { it.copy(isLoading = false, errorMessage = err.message) } }
        }
    }

    fun saveAnggota(
        editId: Int?,
        nama: String,
        email: String,
        noHp: String,
        alamat: String,
        nik: String,
        tanggalBergabung: String,
        passwordAwal: String,
        status: String,
        onSaved: () -> Unit
    ) {
        val errors = mutableMapOf<String, String>()
        InputValidators.validateName(nama)?.let { errors["nama"] = it }
        InputValidators.validateEmail(email)?.let { errors["email"] = it }
        InputValidators.validatePhone(noHp)?.let { errors["no_hp"] = it }
        InputValidators.validateNik(nik)?.let { errors["nik"] = it }

        if (tanggalBergabung.isBlank()) errors["tanggal"] = "Tanggal bergabung wajib diisi"
        if (editId == null) {
            InputValidators.validatePassword(passwordAwal)?.let { errors["password"] = it }
        }

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        val normalizedNama = InputValidators.normalizeName(nama)

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, fieldErrors = emptyMap(), errorMessage = null) }
            val result = if (editId == null) {
                repo.createAnggota(
                    CreateAnggotaRequest(
                        nama_lengkap = normalizedNama,
                        email = email.trim(),
                        no_hp = noHp.trim(),
                        alamat = alamat.trim(),
                        nik = nik.trim(),
                        tanggal_bergabung = tanggalBergabung.trim(),
                        password = passwordAwal,
                        status = status
                    )
                )
            } else {
                repo.updateAnggota(
                    editId,
                    UpdateAnggotaRequest(
                        nama_lengkap = normalizedNama,
                        email = email.trim(),
                        no_hp = noHp.trim(),
                        alamat = alamat.trim(),
                        nik = nik.trim(),
                        tanggal_bergabung = tanggalBergabung.trim(),
                        status = status
                    )
                )
            }

            result.onSuccess {
                _uiState.update { it.copy(isSubmitting = false, infoMessage = "Data anggota tersimpan") }
                loadList(1)
                onSaved()
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
            }
        }
    }

    fun updateStatus(id: Int, status: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repo.updateAnggotaStatus(id, status)
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedAnggota = updated,
                            infoMessage = "Status akun diperbarui menjadi $status"
                        )
                    }
                    loadList(_uiState.value.page)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun deleteAnggota(id: Int, onDeleted: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repo.deleteAnggota(id)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, infoMessage = "Anggota berhasil dihapus") }
                    loadList(1)
                    onDeleted()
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