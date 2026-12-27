package com.example.koperasiku.model

import kotlinx.serialization.Serializable

@Serializable
data class CreateAnggotaRequest(
    val nama_lengkap: String,
    val email: String,
    val no_hp: String,
    val alamat: String,
    val nik: String,
    val tanggal_bergabung: String,
    val password: String,
    val status: String = "aktif"
)

@Serializable
data class UpdateAnggotaRequest(
    val nama_lengkap: String,
    val email: String,
    val no_hp: String,
    val alamat: String,
    val nik: String,
    val tanggal_bergabung: String,
    val status: String
)

@Serializable
data class UpdateStatusRequest(
    val status: String
)