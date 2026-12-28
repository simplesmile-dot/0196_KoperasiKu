package com.example.koperasiku.model

import kotlinx.serialization.Serializable

@Serializable
data class UpdateProfileRequest(
    val nama_lengkap: String,
    val no_hp: String,
    val alamat: String
)

@Serializable
data class ChangePasswordRequest(
    val password_lama: String,
    val password_baru: String
)