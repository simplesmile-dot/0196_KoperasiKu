package com.example.koperasiku.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koperasiku.data.repository.KoperasiRepository
import com.example.koperasiku.domain.FinanceCalculator
import com.example.koperasiku.model.JenisSimpananDto
import com.example.koperasiku.model.SaldoSimpananItem
import com.example.koperasiku.model.SimpananDto
import com.example.koperasiku.model.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class SimpananUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val items: List<SimpananDto> = emptyList(),
    val saldos: List<SaldoSimpananItem> = emptyList(),
    val anggotaOptions: List<UserDto> = emptyList(),
    val jenisAktifOptions: List<JenisSimpananDto> = emptyList(),
    val allJenisOptions: List<JenisSimpananDto> = emptyList(),
    val page: Int = 1,
    val totalPages: Int = 1,
    val search: String = "",
    val jenisSimpananFilterId: Int? = null,
    val tipeFilter: String = "",
    val tanggalMulai: String = "",
    val tanggalSelesai: String = "",
    val localProofFile: File? = null,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap()
)

class SimpananViewModel(private val repo: KoperasiRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(SimpananUiState())
    val uiState: StateFlow<SimpananUiState> = _uiState.asStateFlow()

    private suspend fun fetchAllActiveAnggota(): List<UserDto> {
        val collected = mutableListOf<UserDto>()
        var currentPage = 1
        while (currentPage <= 20) {
            val res = repo.getAnggotaList(search = null, status = "aktif", page = currentPage).getOrNull() ?: break
            collected.addAll(res.items)
            if (currentPage >= res.totalPages) break
            currentPage++
        }
        return collected
    }

    private suspend fun fetchAllJenisSimpanan(): List<JenisSimpananDto> {
        val collected = mutableListOf<JenisSimpananDto>()
        var currentPage = 1
        while (currentPage <= 20) {
            val res = repo.getJenisSimpananList(search = null, page = currentPage).getOrNull() ?: break
            collected.addAll(res.items)
            if (currentPage >= res.totalPages) break
            currentPage++
        }
        return collected
    }

    fun loadPengurusData(page: Int = _uiState.value.page) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val anggotaList = fetchAllActiveAnggota()
            val jenisList = fetchAllJenisSimpanan()
            val trxRes = repo.getSimpananList(
                search = _uiState.value.search,
                jenisSimpananId = _uiState.value.jenisSimpananFilterId,
                tipe = _uiState.value.tipeFilter,
                tanggalMulai = _uiState.value.tanggalMulai,
                tanggalSelesai = _uiState.value.tanggalSelesai,
                page = page
            )

            _uiState.update {
                it.copy(
                    anggotaOptions = anggotaList,
                    allJenisOptions = jenisList,
                    jenisAktifOptions = jenisList.filter { j -> j.status == "aktif" }
                )
            }
            trxRes.onSuccess { paged ->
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

    fun loadAnggotaSimpanan(page: Int = _uiState.value.page) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repo.getSaldoSimpanan().onSuccess { list -> _uiState.update { it.copy(saldos = list) } }
            repo.getSimpananList(
                search = _uiState.value.search,
                jenisSimpananId = _uiState.value.jenisSimpananFilterId,
                tipe = _uiState.value.tipeFilter,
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

    fun updateFilters(
        search: String,
        jenisSimpananId: Int?,
        tipe: String,
        tglMulai: String,
        tglSelesai: String
    ) {
        _uiState.update {
            it.copy(
                search = search,
                jenisSimpananFilterId = jenisSimpananId,
                tipeFilter = tipe,
                tanggalMulai = tglMulai,
                tanggalSelesai = tglSelesai,
                page = 1
            )
        }
    }

    fun onPickProofUri(uri: Uri) {
        repo.prepareProofImage(uri)
            .onSuccess { file -> _uiState.update { it.copy(localProofFile = file, errorMessage = null) } }
            .onFailure { err -> _uiState.update { it.copy(errorMessage = err.message) } }
    }

    fun clearLocalProof() {
        _uiState.update { it.copy(localProofFile = null) }
    }

    fun saveSimpanan(
        editId: Int?,
        anggotaId: Int?,
        jenisSimpananId: Int?,
        tipe: String,
        jumlahText: String,
        tanggal: String,
        keterangan: String,
        onSaved: () -> Unit
    ) {
        val errors = mutableMapOf<String, String>()
        if (anggotaId == null || anggotaId <= 0) errors["anggota"] = "Anggota wajib dipilih"
        if (jenisSimpananId == null || jenisSimpananId <= 0) errors["jenis"] = "Jenis simpanan wajib dipilih"
        val jumlah = jumlahText.toDoubleOrNull()
        if (jumlah == null || jumlah <= 0.0) errors["jumlah"] = "Jumlah harus lebih dari 0"
        val tglFinal = tanggal.ifBlank { FinanceCalculator.todayIsoJakarta() }

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, fieldErrors = emptyMap(), errorMessage = null) }
            repo.saveSimpanan(
                editId = editId,
                anggotaId = anggotaId!!,
                jenisSimpananId = jenisSimpananId!!,
                tipe = tipe,
                jumlah = jumlah!!,
                tanggal = tglFinal,
                keterangan = keterangan,
                buktiFile = _uiState.value.localProofFile
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        localProofFile = null,
                        infoMessage = "Transaksi simpanan tersimpan"
                    )
                }
                loadPengurusData(1)
                onSaved()
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message) }
            }
        }
    }

    fun deleteSimpanan(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repo.deleteSimpanan(id)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, infoMessage = "Transaksi simpanan dihapus") }
                    loadPengurusData(_uiState.value.page)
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