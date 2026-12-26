package com.example.koperasiku.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koperasiku.data.repository.KoperasiRepository
import com.example.koperasiku.model.AngsuranDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class AngsuranUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val items: List<AngsuranDto> = emptyList(),
    val selectedAngsuran: AngsuranDto? = null,
    val page: Int = 1,
    val totalPages: Int = 1,
    val search: String = "",
    val statusFilter: String = "menunggu_verifikasi",
    val jatuhTempoMulai: String = "",
    val jatuhTempoSelesai: String = "",
    val localProofFile: File? = null,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap()
)

class AngsuranViewModel(private val repo: KoperasiRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(AngsuranUiState())
    val uiState: StateFlow<AngsuranUiState> = _uiState.asStateFlow()

    fun loadVerifikasiList(page: Int = _uiState.value.page) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repo.getAngsuranList(
                search = _uiState.value.search,
                status = _uiState.value.statusFilter,
                jatuhTempoMulai = _uiState.value.jatuhTempoMulai,
                jatuhTempoSelesai = _uiState.value.jatuhTempoSelesai,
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

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repo.getAngsuranDetail(id)
                .onSuccess { ang -> _uiState.update { it.copy(isLoading = false, selectedAngsuran = ang) } }
                .onFailure { err -> _uiState.update { it.copy(isLoading = false, errorMessage = err.message) } }
        }
    }

    fun updateFilters(
        search: String,
        status: String,
        jatuhTempoMulai: String,
        jatuhTempoSelesai: String
    ) {
        _uiState.update {
            it.copy(
                search = search,
                statusFilter = status,
                jatuhTempoMulai = jatuhTempoMulai,
                jatuhTempoSelesai = jatuhTempoSelesai,
                page = 1
            )
        }
        loadVerifikasiList(1)
    }

    fun updateSearchAndStatus(search: String, status: String) {
        updateFilters(
            search = search,
            status = status,
            jatuhTempoMulai = _uiState.value.jatuhTempoMulai,
            jatuhTempoSelesai = _uiState.value.jatuhTempoSelesai
        )
    }

    fun onPickProofUri(uri: Uri) {
        repo.prepareProofImage(uri)
            .onSuccess { file -> _uiState.update { it.copy(localProofFile = file, errorMessage = null) } }
            .onFailure { err -> _uiState.update { it.copy(errorMessage = err.message) } }
    }

    fun kirimBuktiBayar(angsuranId: Int, onDone: () -> Unit) {
        val file = _uiState.value.localProofFile
        if (file == null) {
            _uiState.update { it.copy(fieldErrors = mapOf("bukti" to "Foto bukti pembayaran wajib dipilih")) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, fieldErrors = emptyMap(), errorMessage = null) }
            repo.bayarAngsuran(angsuranId, file)
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedAngsuran = updated,
                            localProofFile = null,
                            infoMessage = "Bukti pembayaran terkirim. Menunggu verifikasi Pengurus."
                        )
                    }
                    onDone()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun catatTunai(angsuranId: Int, onDone: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repo.bayarAngsuranTunai(angsuranId)
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedAngsuran = updated,
                            infoMessage = "Pembayaran tunai dicatat dan berstatus lunas"
                        )
                    }
                    loadVerifikasiList(_uiState.value.page)
                    onDone()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun verifikasi(angsuranId: Int, aksi: String, catatan: String, onDone: () -> Unit) {
        if (aksi == "tolak" && catatan.isBlank()) {
            _uiState.update { it.copy(fieldErrors = mapOf("catatan" to "Catatan penolakan bukti wajib diisi")) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, fieldErrors = emptyMap(), errorMessage = null) }
            repo.verifikasiAngsuran(angsuranId, aksi, catatan.trim().takeIf { it.isNotBlank() })
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedAngsuran = updated,
                            infoMessage = if (aksi == "terima") "Angsuran diverifikasi lunas" else "Bukti ditolak, status kembali belum bayar"
                        )
                    }
                    loadVerifikasiList(_uiState.value.page)
                    onDone()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun hapusPembayaranSalah(angsuranId: Int, onDone: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repo.hapusPembayaranAngsuran(angsuranId)
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedAngsuran = updated,
                            infoMessage = "Catatan pembayaran dihapus, status kembali belum bayar"
                        )
                    }
                    loadVerifikasiList(_uiState.value.page)
                    onDone()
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