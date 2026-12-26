package com.example.koperasiku.viewmodel

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.koperasiku.data.local.SavedReportFile
import com.example.koperasiku.data.repository.KoperasiRepository
import com.example.koperasiku.model.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LaporanUiState(
    val isExporting: Boolean = false,
    val anggotaOptions: List<UserDto> = emptyList(),
    val savedFiles: List<SavedReportFile> = emptyList(),
    val selectedFile: SavedReportFile? = null,
    val previewContent: String = "",
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class LaporanViewModel(private val repo: KoperasiRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(LaporanUiState())
    val uiState: StateFlow<LaporanUiState> = _uiState.asStateFlow()

    fun loadAnggotaOptions() {
        viewModelScope.launch {
            val collected = mutableListOf<UserDto>()
            var currentPage = 1
            while (currentPage <= 20) {
                val res = repo.getAnggotaList(search = null, status = null, page = currentPage).getOrNull() ?: break
                collected.addAll(res.items)
                if (currentPage >= res.totalPages) break
                currentPage++
            }
            _uiState.update { it.copy(anggotaOptions = collected) }
        }
    }

    fun refreshSavedFiles() {
        _uiState.update { it.copy(savedFiles = repo.listSavedReports()) }
    }

    fun exportSimpanan(anggotaId: Int?, tanggalMulai: String, tanggalSelesai: String) {
        if (tanggalMulai.isNotBlank() && tanggalSelesai.isNotBlank() && tanggalMulai > tanggalSelesai) {
            _uiState.update { it.copy(errorMessage = "Tanggal mulai tidak boleh melebihi tanggal selesai") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true, errorMessage = null, infoMessage = null) }
            repo.exportSimpananCsv(anggotaId, tanggalMulai, tanggalSelesai)
                .onSuccess { saved ->
                    _uiState.update {
                        it.copy(
                            isExporting = false,
                            savedFiles = repo.listSavedReports(),
                            infoMessage = "Berhasil diekspor ke Documents/KoperasiKu/${saved.name}"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isExporting = false, errorMessage = err.message) }
                }
        }
    }

    fun exportPinjaman(tanggalMulai: String, tanggalSelesai: String) {
        if (tanggalMulai.isNotBlank() && tanggalSelesai.isNotBlank() && tanggalMulai > tanggalSelesai) {
            _uiState.update { it.copy(errorMessage = "Tanggal mulai tidak boleh melebihi tanggal selesai") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true, errorMessage = null, infoMessage = null) }
            repo.exportPinjamanCsv(tanggalMulai, tanggalSelesai)
                .onSuccess { saved ->
                    _uiState.update {
                        it.copy(
                            isExporting = false,
                            savedFiles = repo.listSavedReports(),
                            infoMessage = "Berhasil diekspor ke Documents/KoperasiKu/${saved.name}"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isExporting = false, errorMessage = err.message) }
                }
        }
    }

    fun openPreview(file: SavedReportFile) {
        val content = repo.readReportContent(file.path)
        _uiState.update { it.copy(selectedFile = file, previewContent = content) }
    }

    fun closePreview() {
        _uiState.update { it.copy(selectedFile = null, previewContent = "") }
    }

    fun deleteFile(file: SavedReportFile) {
        repo.deleteReport(file.path)
        val stillOpen = _uiState.value.selectedFile?.path == file.path
        _uiState.update {
            it.copy(
                savedFiles = repo.listSavedReports(),
                selectedFile = if (stillOpen) null else it.selectedFile,
                previewContent = if (stillOpen) "" else it.previewContent,
                infoMessage = "Berkas ${file.name} dihapus"
            )
        }
    }

    fun shareIntent(file: SavedReportFile): Intent = repo.shareReportIntent(file.path)

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
    }
}