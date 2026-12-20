package com.example.koperasiku.data.repository

import android.net.Uri
import com.example.koperasiku.data.api.KoperasiApiService
import com.example.koperasiku.data.api.NetworkModule
import com.example.koperasiku.data.local.*
import com.example.koperasiku.model.*
import kotlinx.coroutines.flow.Flow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.File
import java.io.IOException

class KoperasiRepository(
    private val api: KoperasiApiService,
    private val tokenDataStore: TokenDataStore,
    private val proofFileManager: ProofFileManager,
    private val reportFileManager: ReportFileManager
) {
    val sessionFlow: Flow<SessionData> = tokenDataStore.sessionFlow

    suspend fun getSession(): SessionData = tokenDataStore.getSession()

    private suspend fun <T> safeApiCall(block: suspend () -> ApiResponse<T>): Result<T> {
        return try {
            val res = block()
            if (res.success && res.data != null) {
                Result.success(res.data)
            } else if (res.success) {
                @Suppress("UNCHECKED_CAST")
                Result.success(Unit as T)
            } else {
                Result.failure(Exception(res.message.ifBlank { "Permintaan gagal diproses" }))
            }
        } catch (e: HttpException) {
            val code = e.code()
            val errorBodyMessage = runCatching {
                val raw = e.response()?.errorBody()?.string().orEmpty()
                NetworkModule.json.decodeFromString<ApiResponse<Unit>>(raw).message
            }.getOrNull()

            val fallback = when (code) {
                400, 422 -> "Data yang dimasukkan belum valid. Periksa kembali isian Anda."
                401 -> "Sesi berakhir atau kredensial tidak valid. Silakan masuk kembali."
                403 -> "Anda tidak memiliki hak akses untuk melakukan tindakan ini."
                404 -> "Data yang dicari tidak ditemukan."
                409 -> "Data duplikat terdeteksi (misalnya email atau NIK sudah terdaftar)."
                else -> "Terjadi gangguan pada server ($code). Silakan coba lagi."
            }
            Result.failure(Exception(errorBodyMessage?.takeIf { it.isNotBlank() } ?: fallback))
        } catch (_: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet Anda."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan tak terduga"))
        }
    }

    suspend fun register(req: RegisterRequest): Result<UserDto> = safeApiCall { api.register(req) }

    suspend fun login(email: String, password: String): Result<AuthTokenResponse> {
        val res = safeApiCall { api.login(LoginRequest(email.trim(), password)) }
        res.onSuccess { auth ->
            tokenDataStore.saveTokens(
                accessToken = auth.access_token,
                refreshToken = auth.refresh_token,
                role = auth.user.role,
                userId = auth.user.id,
                userName = auth.user.nama_lengkap
            )
        }
        return res
    }

    suspend fun logout() {
        val session = tokenDataStore.getSession()
        if (session.refreshToken.isNotBlank()) {
            runCatching { api.logout(LogoutRequest(session.refreshToken)) }
        }
        tokenDataStore.clearSession()
    }

    suspend fun getProfile(): Result<UserDto> = safeApiCall { api.getProfile() }
    suspend fun updateProfile(req: UpdateProfileRequest): Result<UserDto> = safeApiCall { api.updateProfile(req) }
    suspend fun changePassword(req: ChangePasswordRequest): Result<Unit> = safeApiCall { api.changePassword(req) }

    suspend fun getAnggotaList(search: String?, status: String?, page: Int = 1): Result<PaginatedData<UserDto>> =
        safeApiCall { api.getAnggotaList(search?.takeIf { it.isNotBlank() }, status?.takeIf { it.isNotBlank() }, page) }

    suspend fun getAnggotaDetail(id: Int): Result<UserDto> = safeApiCall { api.getAnggotaDetail(id) }
    suspend fun createAnggota(req: CreateAnggotaRequest): Result<UserDto> = safeApiCall { api.createAnggota(req) }
    suspend fun updateAnggota(id: Int, req: UpdateAnggotaRequest): Result<UserDto> = safeApiCall { api.updateAnggota(id, req) }
    suspend fun updateAnggotaStatus(id: Int, status: String): Result<UserDto> =
        safeApiCall { api.updateAnggotaStatus(id, UpdateStatusRequest(status)) }
    suspend fun deleteAnggota(id: Int): Result<Unit> = safeApiCall { api.deleteAnggota(id) }

    suspend fun getJenisSimpananList(search: String?, page: Int = 1): Result<PaginatedData<JenisSimpananDto>> =
        safeApiCall { api.getJenisSimpananList(search?.takeIf { it.isNotBlank() }, page) }

    suspend fun createJenisSimpanan(req: JenisSimpananRequest): Result<JenisSimpananDto> =
        safeApiCall { api.createJenisSimpanan(req) }

    suspend fun updateJenisSimpanan(id: Int, req: JenisSimpananRequest): Result<JenisSimpananDto> =
        safeApiCall { api.updateJenisSimpanan(id, req) }

    suspend fun deleteJenisSimpanan(id: Int): Result<Unit> = safeApiCall { api.deleteJenisSimpanan(id) }

    suspend fun getSimpananList(
        search: String? = null,
        jenisSimpananId: Int? = null,
        tipe: String? = null,
        tanggalMulai: String? = null,
        tanggalSelesai: String? = null,
        page: Int = 1
    ): Result<PaginatedData<SimpananDto>> = safeApiCall {
        api.getSimpananList(
            search = search?.takeIf { it.isNotBlank() },
            jenisSimpananId = jenisSimpananId,
            tipe = tipe?.takeIf { it.isNotBlank() },
            tanggalMulai = tanggalMulai?.takeIf { it.isNotBlank() },
            tanggalSelesai = tanggalSelesai?.takeIf { it.isNotBlank() },
            page = page
        )
    }

    suspend fun getSaldoSimpanan(anggotaId: Int? = null): Result<List<SaldoSimpananItem>> =
        safeApiCall { api.getSaldoSimpanan(anggotaId) }

    suspend fun saveSimpanan(
        editId: Int? = null,
        anggotaId: Int,
        jenisSimpananId: Int,
        tipe: String,
        jumlah: Double,
        tanggal: String,
        keterangan: String?,
        buktiFile: File?
    ): Result<SimpananDto> {
        val textMedia = "text/plain".toMediaTypeOrNull()
        val partAnggota = anggotaId.toString().toRequestBody(textMedia)
        val partJenis = jenisSimpananId.toString().toRequestBody(textMedia)
        val partTipe = tipe.toRequestBody(textMedia)
        val partJumlah = jumlah.toString().toRequestBody(textMedia)
        val partTanggal = tanggal.toRequestBody(textMedia)
        val partKet = keterangan?.takeIf { it.isNotBlank() }?.toRequestBody(textMedia)

        val partBukti: MultipartBody.Part? = buktiFile?.let { file ->
            val mime = if (file.extension.lowercase() == "png") "image/png" else "image/jpeg"
            val reqFile = file.asRequestBody(mime.toMediaTypeOrNull())
            MultipartBody.Part.createFormData("bukti", file.name, reqFile)
        }

        return safeApiCall {
            if (editId == null) {
                api.createSimpanan(partAnggota, partJenis, partTipe, partJumlah, partTanggal, partKet, partBukti)
            } else {
                api.updateSimpanan(editId, partAnggota, partJenis, partTipe, partJumlah, partTanggal, partKet, partBukti)
            }
        }
    }

    suspend fun deleteSimpanan(id: Int): Result<Unit> = safeApiCall { api.deleteSimpanan(id) }

    suspend fun getPinjamanList(
        search: String? = null,
        status: String? = null,
        tanggalMulai: String? = null,
        tanggalSelesai: String? = null,
        page: Int = 1
    ): Result<PaginatedData<PinjamanDto>> = safeApiCall {
        api.getPinjamanList(
            search = search?.takeIf { it.isNotBlank() },
            status = status?.takeIf { it.isNotBlank() },
            tanggalMulai = tanggalMulai?.takeIf { it.isNotBlank() },
            tanggalSelesai = tanggalSelesai?.takeIf { it.isNotBlank() },
            page = page
        )
    }

    suspend fun getPinjamanDetail(id: Int): Result<PinjamanDto> = safeApiCall { api.getPinjamanDetail(id) }
    suspend fun createPinjaman(req: CreatePinjamanRequest): Result<PinjamanDto> = safeApiCall { api.createPinjaman(req) }
    suspend fun updatePinjaman(id: Int, req: UpdatePinjamanRequest): Result<PinjamanDto> =
        safeApiCall { api.updatePinjaman(id, req) }
    suspend fun setujuiPinjaman(id: Int, bungaPersen: Double): Result<PinjamanDto> =
        safeApiCall { api.setujuiPinjaman(id, SetujuiPinjamanRequest(bungaPersen)) }
    suspend fun tolakPinjaman(id: Int, catatan: String): Result<PinjamanDto> =
        safeApiCall { api.tolakPinjaman(id, TolakPinjamanRequest(catatan)) }
    suspend fun deletePinjaman(id: Int): Result<Unit> = safeApiCall { api.deletePinjaman(id) }

    suspend fun getAngsuranList(
        search: String? = null,
        status: String? = null,
        jatuhTempoMulai: String? = null,
        jatuhTempoSelesai: String? = null,
        page: Int = 1
    ): Result<PaginatedData<AngsuranDto>> = safeApiCall {
        api.getAngsuranList(
            search = search?.takeIf { it.isNotBlank() },
            status = status?.takeIf { it.isNotBlank() },
            jatuhTempoMulai = jatuhTempoMulai?.takeIf { it.isNotBlank() },
            jatuhTempoSelesai = jatuhTempoSelesai?.takeIf { it.isNotBlank() },
            page = page
        )
    }

    suspend fun getAngsuranDetail(id: Int): Result<AngsuranDto> = safeApiCall { api.getAngsuranDetail(id) }

    suspend fun bayarAngsuran(angsuranId: Int, buktiFile: File): Result<AngsuranDto> {
        val mime = if (buktiFile.extension.lowercase() == "png") "image/png" else "image/jpeg"
        val reqFile = buktiFile.asRequestBody(mime.toMediaTypeOrNull())
        val partBukti = MultipartBody.Part.createFormData("bukti", buktiFile.name, reqFile)
        return safeApiCall { api.bayarAngsuran(angsuranId, partBukti) }
    }

    suspend fun bayarAngsuranTunai(angsuranId: Int): Result<AngsuranDto> =
        safeApiCall { api.bayarAngsuranTunai(angsuranId) }

    suspend fun verifikasiAngsuran(angsuranId: Int, aksi: String, catatan: String? = null): Result<AngsuranDto> =
        safeApiCall { api.verifikasiAngsuran(angsuranId, VerifikasiAngsuranRequest(aksi, catatan)) }

    suspend fun hapusPembayaranAngsuran(angsuranId: Int): Result<AngsuranDto> =
        safeApiCall { api.hapusPembayaranAngsuran(angsuranId) }

    suspend fun getDashboard(): Result<DashboardResponse> = safeApiCall { api.getDashboard() }

    suspend fun exportSimpananCsv(
        anggotaId: Int? = null,
        tanggalMulai: String? = null,
        tanggalSelesai: String? = null
    ): Result<SavedReportFile> {
        val rowsResult = safeApiCall {
            api.getLaporanSimpanan(anggotaId, tanggalMulai?.takeIf { it.isNotBlank() }, tanggalSelesai?.takeIf { it.isNotBlank() })
        }
        return rowsResult.map { rows ->
            val sb = StringBuilder()
            sb.appendLine("Tanggal,No Anggota,Nama Anggota,Jenis Simpanan,Tipe,Jumlah,Keterangan")
            rows.forEach { r ->
                sb.appendLine(
                    listOf(
                        r.tanggal,
                        r.no_anggota.orEmpty(),
                        r.nama_anggota.orEmpty(),
                        r.jenis_simpanan,
                        r.tipe,
                        r.jumlah.toLong().toString(),
                        r.keterangan.orEmpty()
                    ).joinToString(",") { escapeCsv(it) }
                )
            }
            reportFileManager.saveCsvReport("simpanan", sb.toString())
        }
    }

    suspend fun exportPinjamanCsv(
        tanggalMulai: String? = null,
        tanggalSelesai: String? = null
    ): Result<SavedReportFile> {
        val rowsResult = safeApiCall {
            api.getLaporanPinjaman(tanggalMulai?.takeIf { it.isNotBlank() }, tanggalSelesai?.takeIf { it.isNotBlank() })
        }
        return rowsResult.map { rows ->
            val sb = StringBuilder()
            sb.appendLine("No Pinjaman,No Anggota,Nama Anggota,Jumlah Pinjaman,Tenor Bulan,Bunga Persen,Total Tagihan,Sisa Tagihan,Status Pinjaman,Angsuran Ke,Jatuh Tempo,Status Angsuran")
            rows.forEach { r ->
                sb.appendLine(
                    listOf(
                        r.no_pinjaman,
                        r.no_anggota.orEmpty(),
                        r.nama_anggota.orEmpty(),
                        r.jumlah_pinjaman.toLong().toString(),
                        r.tenor_bulan.toString(),
                        (r.bunga_persen ?: 0.0).toString(),
                        (r.total_tagihan ?: 0.0).toLong().toString(),
                        (r.sisa_tagihan ?: 0.0).toLong().toString(),
                        r.status,
                        r.angsuran_ke?.toString().orEmpty(),
                        r.jatuh_tempo.orEmpty(),
                        r.status_angsuran.orEmpty()
                    ).joinToString(",") { escapeCsv(it) }
                )
            }
            reportFileManager.saveCsvReport("pinjaman_angsuran", sb.toString())
        }
    }

    fun listSavedReports(): List<SavedReportFile> = reportFileManager.listSavedReports()
    fun readReportContent(path: String): String = reportFileManager.readReportContent(path)
    fun deleteReport(path: String): Boolean = reportFileManager.deleteReport(path)
    fun shareReportIntent(path: String) = reportFileManager.shareReportIntent(path)

    fun createCameraTempFile(): File = proofFileManager.createCameraTempFile()
    fun prepareProofImage(uri: Uri): Result<File> = proofFileManager.prepareProofImage(uri)

    private fun escapeCsv(value: String): String {
        val safe = value.replace("\"", "\"\"")
        return "\"$safe\""
    }
}