package com.example.koperasiku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koperasiku.data.repository.KoperasiRepository
import com.example.koperasiku.model.JenisSimpananDto
import com.example.koperasiku.model.JenisSimpananRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JenisSimpananUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val items: List<JenisSimpananDto> = emptyList(),
    val page: Int = 1,
    val totalPages: Int = 1,
    val search: String = "",
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap()
)

class JenisSimpananViewModel(private val repo: KoperasiRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(JenisSimpananUiState())
    val uiState: StateFlow<JenisSimpananUiState> = _uiState.asStateFlow()

    fun loadList(page: Int = _uiState.value.page) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repo.getJenisSimpananList(_uiState.value.search, page)
                .onSuccess { paged ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            items = paged.items,
                            page = paged.page,
                            totalPages = paged.totalPages.coerceAtLeast(1)
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun updateSearch(query: String) {
        _uiState.update { it.copy(search = query, page = 1) }
        loadList(1)
    }

    fun saveJenis(
        editId: Int?,
        kode: String,
        nama: String,
        nominalDefaultText: String,
        dapatDitarik: Boolean,
        keterangan: String,
        status: String,
        onSaved: () -> Unit
    ) {
        val errors = mutableMapOf<String, String>()
        if (kode.isBlank()) errors["kode"] = "Kode jenis simpanan wajib diisi"
        if (nama.isBlank()) errors["nama"] = "Nama jenis simpanan wajib diisi"
        val nominalParsed = if (nominalDefaultText.isBlank()) null else nominalDefaultText.toDoubleOrNull()
        if (nominalDefaultText.isNotBlank() && (nominalParsed == null || nominalParsed < 0)) {
            errors["nominal"] = "Nominal bawaan harus berupa angka valid"
        }

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, fieldErrors = emptyMap(), errorMessage = null) }
            val req = JenisSimpananRequest(
                kode = kode.trim().uppercase(),
                nama = nama.trim(),
                nominal_default = nominalParsed,
                dapat_ditarik = if (dapatDitarik) 1 else 0,
                keterangan = keterangan.trim().takeIf { it.isNotBlank() },
                status = status
            )
            val res = if (editId == null) repo.createJenisSimpanan(req) else repo.updateJenisSimpanan(editId, req)
            res.onSuccess {
                _uiState.update { it.copy(isSubmitting = false, infoMessage = "Jenis simpanan tersimpan") }
                loadList(1)
                onSaved()
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
            }
        }
    }

    fun deleteJenis(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repo.deleteJenisSimpanan(id)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, infoMessage = "Jenis simpanan dihapus") }
                    loadList(_uiState.value.page)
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