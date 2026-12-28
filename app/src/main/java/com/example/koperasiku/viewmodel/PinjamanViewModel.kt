package com.example.koperasiku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koperasiku.data.repository.KoperasiRepository
import com.example.koperasiku.domain.FinanceCalculator
import com.example.koperasiku.model.CreatePinjamanRequest
import com.example.koperasiku.model.PinjamanDto
import com.example.koperasiku.model.UpdatePinjamanRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PinjamanUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val items: List<PinjamanDto> = emptyList(),
    val selectedPinjaman: PinjamanDto? = null,
    val totalSaldoAnggota: Double = 0.0,
    val isPlafonLoaded: Boolean = false,
    val prosesAnggotaSaldo: Double? = null,
    val page: Int = 1,
    val totalPages: Int = 1,
    val search: String = "",
    val statusFilter: String = "",
    val tanggalMulai: String = "",
    val tanggalSelesai: String = "",
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap()
)

class PinjamanViewModel(private val repo: KoperasiRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(PinjamanUiState())
    val uiState: StateFlow<PinjamanUiState> = _uiState.asStateFlow()

    fun loadList(page: Int = _uiState.value.page) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repo.getPinjamanList(
                search = _uiState.value.search,
                status = _uiState.value.statusFilter,
                tanggalMulai = _uiState.value.tanggalMulai,
                tanggalSelesai = _uiState.value.tanggalSelesai,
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

    fun loadPlafonInfo() {
        viewModelScope.launch {
            repo.getSaldoSimpanan().onSuccess { list ->
                val total = list.sumOf { it.saldo }
                _uiState.update { it.copy(totalSaldoAnggota = total, isPlafonLoaded = true) }
            }
        }
    }

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repo.getPinjamanDetail(id)
                .onSuccess { detail -> _uiState.update { it.copy(isLoading = false, selectedPinjaman = detail) } }
                .onFailure { err -> _uiState.update { it.copy(isLoading = false, errorMessage = err.message) } }
        }
    }

    fun loadDetailWithAnggotaSaldo(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, prosesAnggotaSaldo = null) }
            repo.getPinjamanDetail(id)
                .onSuccess { detail ->
                    val saldo = repo.getSaldoSimpanan(detail.anggota_id).getOrNull()?.sumOf { it.saldo }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedPinjaman = detail,
                            prosesAnggotaSaldo = saldo
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun updateFilters(search: String, status: String, tglMulai: String, tglSelesai: String) {
        _uiState.update {
            it.copy(
                search = search,
                statusFilter = status,
                tanggalMulai = tglMulai,
                tanggalSelesai = tglSelesai,
                page = 1
            )
        }
        loadList(1)
    }

    fun submitPinjaman(
        editId: Int?,
        jumlahText: String,
        tenorText: String,
        tujuan: String,
        onSuccess: () -> Unit
    ) {
        val errors = mutableMapOf<String, String>()
        val jumlah = jumlahText.toDoubleOrNull()
        val tenor = tenorText.toIntOrNull()
        val plafon = FinanceCalculator.calculatePlafon(_uiState.value.totalSaldoAnggota)

        if (jumlah == null || jumlah <= 0.0) {
            errors["jumlah"] = "Jumlah pinjaman harus lebih dari 0"
        } else if (_uiState.value.isPlafonLoaded && jumlah > plafon) {
            errors["jumlah"] = "Melebihi batas plafon (${FinanceCalculator.formatRupiah(plafon)})"
        }

        if (tenor == null || tenor !in 1..36) {
            errors["tenor"] = "Tenor harus antara 1 sampai 36 bulan"
        }

        if (tujuan.isBlank()) {
            errors["tujuan"] = "Tujuan pinjaman wajib diisi"
        }

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, fieldErrors = emptyMap(), errorMessage = null) }
            val res = if (editId == null) {
                repo.createPinjaman(CreatePinjamanRequest(jumlah!!, tenor!!, tujuan.trim()))
            } else {
                repo.updatePinjaman(editId, UpdatePinjamanRequest(jumlah!!, tenor!!, tujuan.trim()))
            }

            res.onSuccess {
                _uiState.update { it.copy(isSubmitting = false, infoMessage = "Pengajuan pinjaman berhasil disimpan") }
                loadList(1)
                onSuccess()
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
            }
        }
    }

    fun setujuiPinjaman(id: Int, bungaText: String, onDone: () -> Unit) {
        val bunga = bungaText.toDoubleOrNull()
        if (bunga == null || bunga < 0.0) {
            _uiState.update { it.copy(fieldErrors = mapOf("bunga" to "Bunga per bulan harus valid (0 atau lebih)")) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, fieldErrors = emptyMap(), errorMessage = null) }
            repo.setujuiPinjaman(id, bunga)
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedPinjaman = updated,
                            infoMessage = "Pinjaman disetujui dan jadwal angsuran telah dibuat"
                        )
                    }
                    loadList(_uiState.value.page)
                    onDone()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun tolakPinjaman(id: Int, catatan: String, onDone: () -> Unit) {
        if (catatan.isBlank()) {
            _uiState.update { it.copy(fieldErrors = mapOf("catatan" to "Catatan penolakan wajib diisi")) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, fieldErrors = emptyMap(), errorMessage = null) }
            repo.tolakPinjaman(id, catatan.trim())
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedPinjaman = updated,
                            infoMessage = "Pengajuan pinjaman ditolak"
                        )
                    }
                    loadList(_uiState.value.page)
                    onDone()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
                }
        }
    }

    fun deletePinjaman(id: Int, onDeleted: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repo.deletePinjaman(id)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, infoMessage = "Pinjaman berhasil dihapus") }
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