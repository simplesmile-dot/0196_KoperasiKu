package com.example.koperasiku.model

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val nama_lengkap: String,
    val email: String,
    val no_hp: String,
    val alamat: String,
    val password: String,
    val password_confirmation: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RefreshTokenRequest(
    val refresh_token: String
)

@Serializable
data class LogoutRequest(
    val refresh_token: String
)

@Serializable
data class UserDto(
    val id: Int,
    val no_anggota: String? = null,
    val nama_lengkap: String,
    val email: String,
    val no_hp: String,
    val alamat: String? = null,
    val nik: String? = null,
    val tanggal_bergabung: String? = null,
    val role: String,
    val status: String,
    val total_saldo_simpanan: Double? = null,
    val jumlah_pinjaman_aktif: Int? = null
)

@Serializable
data class AuthTokenResponse(
    val access_token: String,
    val refresh_token: String,
    val user: UserDto
)