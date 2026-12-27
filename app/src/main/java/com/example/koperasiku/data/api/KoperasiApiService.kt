package com.example.koperasiku.data.api

import com.example.koperasiku.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*

interface KoperasiApiService {
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): ApiResponse<UserDto>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): ApiResponse<AuthTokenResponse>

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshTokenRequest): ApiResponse<AuthTokenResponse>

    @POST("auth/logout")
    suspend fun logout(@Body body: LogoutRequest): ApiResponse<Unit>

    @GET("profile")
    suspend fun getProfile(): ApiResponse<UserDto>

    @PUT("profile")
    suspend fun updateProfile(@Body body: UpdateProfileRequest): ApiResponse<UserDto>

    @PUT("profile/password")
    suspend fun changePassword(@Body body: ChangePasswordRequest): ApiResponse<Unit>

    @GET("anggota")
    suspend fun getAnggotaList(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null,
        @Query("page") page: Int = 1
    ): ApiResponse<PaginatedData<UserDto>>

    @GET("anggota/{id}")
    suspend fun getAnggotaDetail(@Path("id") id: Int): ApiResponse<UserDto>

    @POST("anggota")
    suspend fun createAnggota(@Body body: CreateAnggotaRequest): ApiResponse<UserDto>

    @PUT("anggota/{id}")
    suspend fun updateAnggota(@Path("id") id: Int, @Body body: UpdateAnggotaRequest): ApiResponse<UserDto>

    @PATCH("anggota/{id}/status")
    suspend fun updateAnggotaStatus(@Path("id") id: Int, @Body body: UpdateStatusRequest): ApiResponse<UserDto>

    @DELETE("anggota/{id}")
    suspend fun deleteAnggota(@Path("id") id: Int): ApiResponse<Unit>

    @GET("jenis-simpanan")
    suspend fun getJenisSimpananList(
        @Query("search") search: String? = null,
        @Query("page") page: Int = 1
    ): ApiResponse<PaginatedData<JenisSimpananDto>>

    @POST("jenis-simpanan")
    suspend fun createJenisSimpanan(@Body body: JenisSimpananRequest): ApiResponse<JenisSimpananDto>

    @PUT("jenis-simpanan/{id}")
    suspend fun updateJenisSimpanan(@Path("id") id: Int, @Body body: JenisSimpananRequest): ApiResponse<JenisSimpananDto>

    @DELETE("jenis-simpanan/{id}")
    suspend fun deleteJenisSimpanan(@Path("id") id: Int): ApiResponse<Unit>

    @GET("simpanan")
    suspend fun getSimpananList(
        @Query("search") search: String? = null,
        @Query("jenis_simpanan_id") jenisSimpananId: Int? = null,
        @Query("tipe") tipe: String? = null,
        @Query("tanggal_mulai") tanggalMulai: String? = null,
        @Query("tanggal_selesai") tanggalSelesai: String? = null,
        @Query("page") page: Int = 1
    ): ApiResponse<PaginatedData<SimpananDto>>

    @GET("simpanan/saldo")
    suspend fun getSaldoSimpanan(
        @Query("anggota_id") anggotaId: Int? = null
    ): ApiResponse<List<SaldoSimpananItem>>

    @Multipart
    @POST("simpanan")
    suspend fun createSimpanan(
        @Part("anggota_id") anggotaId: RequestBody,
        @Part("jenis_simpanan_id") jenisSimpananId: RequestBody,
        @Part("tipe") tipe: RequestBody,
        @Part("jumlah") jumlah: RequestBody,
        @Part("tanggal") tanggal: RequestBody,
        @Part("keterangan") keterangan: RequestBody?,
        @Part bukti: MultipartBody.Part?
    ): ApiResponse<SimpananDto>

    @Multipart
    @PUT("simpanan/{id}")
    suspend fun updateSimpanan(
        @Path("id") id: Int,
        @Part("anggota_id") anggotaId: RequestBody,
        @Part("jenis_simpanan_id") jenisSimpananId: RequestBody,
        @Part("tipe") tipe: RequestBody,
        @Part("jumlah") jumlah: RequestBody,
        @Part("tanggal") tanggal: RequestBody,
        @Part("keterangan") keterangan: RequestBody?,
        @Part bukti: MultipartBody.Part?
    ): ApiResponse<SimpananDto>

    @DELETE("simpanan/{id}")
    suspend fun deleteSimpanan(@Path("id") id: Int): ApiResponse<Unit>

    @GET("pinjaman")
    suspend fun getPinjamanList(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null,
        @Query("tanggal_mulai") tanggalMulai: String? = null,
        @Query("tanggal_selesai") tanggalSelesai: String? = null,
        @Query("page") page: Int = 1
    ): ApiResponse<PaginatedData<PinjamanDto>>

    @GET("pinjaman/{id}")
    suspend fun getPinjamanDetail(@Path("id") id: Int): ApiResponse<PinjamanDto>

    @POST("pinjaman")
    suspend fun createPinjaman(@Body body: CreatePinjamanRequest): ApiResponse<PinjamanDto>

    @PUT("pinjaman/{id}")
    suspend fun updatePinjaman(@Path("id") id: Int, @Body body: UpdatePinjamanRequest): ApiResponse<PinjamanDto>

    @PATCH("pinjaman/{id}/setujui")
    suspend fun setujuiPinjaman(@Path("id") id: Int, @Body body: SetujuiPinjamanRequest): ApiResponse<PinjamanDto>

    @PATCH("pinjaman/{id}/tolak")
    suspend fun tolakPinjaman(@Path("id") id: Int, @Body body: TolakPinjamanRequest): ApiResponse<PinjamanDto>

    @DELETE("pinjaman/{id}")
    suspend fun deletePinjaman(@Path("id") id: Int): ApiResponse<Unit>

    @GET("angsuran")
    suspend fun getAngsuranList(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null,
        @Query("jatuh_tempo_mulai") jatuhTempoMulai: String? = null,
        @Query("jatuh_tempo_selesai") jatuhTempoSelesai: String? = null,
        @Query("page") page: Int = 1
    ): ApiResponse<PaginatedData<AngsuranDto>>

    @GET("angsuran/{id}")
    suspend fun getAngsuranDetail(@Path("id") id: Int): ApiResponse<AngsuranDto>

    @Multipart
    @POST("angsuran/{id}/bayar")
    suspend fun bayarAngsuran(
        @Path("id") id: Int,
        @Part bukti: MultipartBody.Part
    ): ApiResponse<AngsuranDto>

    @POST("angsuran/{id}/tunai")
    suspend fun bayarAngsuranTunai(@Path("id") id: Int): ApiResponse<AngsuranDto>

    @PATCH("angsuran/{id}/verifikasi")
    suspend fun verifikasiAngsuran(
        @Path("id") id: Int,
        @Body body: VerifikasiAngsuranRequest
    ): ApiResponse<AngsuranDto>

    @DELETE("angsuran/{id}/pembayaran")
    suspend fun hapusPembayaranAngsuran(@Path("id") id: Int): ApiResponse<AngsuranDto>

    @GET("dashboard")
    suspend fun getDashboard(): ApiResponse<DashboardResponse>

    @GET("laporan/simpanan")
    suspend fun getLaporanSimpanan(
        @Query("anggota_id") anggotaId: Int? = null,
        @Query("tanggal_mulai") tanggalMulai: String? = null,
        @Query("tanggal_selesai") tanggalSelesai: String? = null
    ): ApiResponse<List<LaporanSimpananRow>>

    @GET("laporan/pinjaman")
    suspend fun getLaporanPinjaman(
        @Query("tanggal_mulai") tanggalMulai: String? = null,
        @Query("tanggal_selesai") tanggalSelesai: String? = null
    ): ApiResponse<List<LaporanPinjamanRow>>
}